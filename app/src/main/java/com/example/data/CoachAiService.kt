package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CoachAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class CoachChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val doodleBitmap: Bitmap? = null,
    val isStreaming: Boolean = false,
)

class CoachAiService {

    private val exerciseListSchema = Schema.obj(
        properties = mapOf(
            "exercises" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Fresh, creative exercise name"),
                        "focusArea" to Schema.enumeration(
                            values = listOf(
                                "FULL_BODY", "CHEST_TRICEPS", "BACK_BICEPS",
                                "LEGS_GLUTES", "SHOULDERS_ABS", "CARDIO_HIIT", "MOBILITY"
                            )
                        ),
                        "equipment" to Schema.string(description = "Bodyweight or equipment required"),
                        "setsReps" to Schema.string(description = "Recommended sets x reps or hold time"),
                        "whyTryIt" to Schema.string(description = "One motivating sentence on why athletes love it"),
                        "cue" to Schema.string(description = "One crisp coaching form cue"),
                        "difficulty" to Schema.string(description = "Beginner, Intermediate, or Advanced")
                    )
                ),
                description = "Exactly 4 fresh exercise suggestions"
            )
        )
    )

    private val coachSystemInstruction = content {
        text(
            "You are the FitPro Performance Coach, a knowledgeable, concise, practical strength & calisthenics coach. " +
                "Keep answers direct, structured, and easy to scan (3-6 crisp sentences or brief bullet cues). " +
                "Focus on biomechanics, progressive overload, calisthenics fundamentals, smart hydration intervals, and protein-rich recovery nutrition. " +
                "Avoid childish slang or excessive exclamation marks. If the user attaches a movement sketch or form diagram, analyze it thoughtfully and offer clear technical cues."
        )
    }

    private fun buildExerciseConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = exerciseListSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun buildChatConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 1024
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryExerciseModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildExerciseConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackExerciseModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildExerciseConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildChatConfig(ThinkingLevel.LOW),
            systemInstruction = coachSystemInstruction
        )
    }

    private val fallbackChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildChatConfig(ThinkingLevel.MINIMAL),
            systemInstruction = coachSystemInstruction
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun suggestNewExercises(
        focusArea: FocusArea,
        equipment: String,
        rankName: String,
    ): Result<List<ExerciseSuggestion>> {
        val prompt = "Suggest 4 exciting, fresh, non-boring exercises athletes should try today. " +
            "Focus area: ${focusArea.label}. Equipment available: $equipment. Athlete rank level: $rankName. " +
            "Mix in calisthenics progressions or athletic movement variations."

        return try {
            val rawJson = runWithFallback(primaryExerciseModel, fallbackExerciseModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty exercise list."))
            }
            val arr = JSONObject(rawJson).getJSONArray("exercises")
            val parsed = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ExerciseSuggestion(
                    name = o.optString("name", "Athletic Exercise"),
                    focusArea = FocusArea.fromName(o.optString("focusArea", focusArea.name)),
                    equipment = o.optString("equipment", equipment),
                    setsReps = o.optString("setsReps", "3 × 10"),
                    whyTryIt = o.optString("whyTryIt", "Fresh stimulus for athletic strength."),
                    cue = o.optString("cue", "Control the tempo and brace your core."),
                    difficulty = o.optString("difficulty", "Intermediate")
                )
            }
            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Exercise suggestion timed out", e)
            Result.failure(IllegalStateException("AI timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to suggest exercises", e)
            Result.failure(e)
        }
    }

    suspend fun streamCoachReply(
        history: List<CoachChatMessage>,
        userText: String,
        doodleBitmap: Bitmap?,
        onPartialText: (String) -> Unit
    ): Result<String> {
        val chatHistory: List<Content> = history.takeLast(8).mapNotNull { msg ->
            if (msg.text.isBlank()) null
            else content(role = if (msg.fromUser) "user" else "model") { text(msg.text) }
        }
        val userPayload = content("user") {
            if (doodleBitmap != null) {
                image(doodleBitmap)
            }
            text(userText.ifBlank { "Please review this movement sketch and share form feedback or training cues." })
        }

        return try {
            val fullText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                val chat = model.startChat(history = chatHistory)
                val acc = StringBuilder()
                chat.sendMessageStream(userPayload).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        onPartialText(acc.toString())
                    }
                }
                acc.toString()
            }
            if (fullText.isBlank()) {
                Result.failure(IllegalStateException("Coach returned an empty reply."))
            } else {
                Result.success(fullText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Coach chat timed out", e)
            Result.failure(IllegalStateException("Coach reply timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Coach chat failed", e)
            Result.failure(e)
        }
    }
}

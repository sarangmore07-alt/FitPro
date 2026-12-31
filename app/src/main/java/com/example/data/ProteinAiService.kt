package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ProteinAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class ProteinAiService {
    private val dishSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Creative appetizing high-protein dish name"),
            "mealType" to Schema.enumeration(
                values = listOf("BREAKFAST", "LUNCH", "SNACK", "DINNER"),
                description = "Meal category"
            ),
            "proteinGrams" to Schema.integer(description = "Grams of protein per serving"),
            "calories" to Schema.integer(description = "Total calories per serving"),
            "carbsGrams" to Schema.integer(description = "Grams of carbohydrates"),
            "fatGrams" to Schema.integer(description = "Grams of fat"),
            "prepMinutes" to Schema.integer(description = "Total prep time in minutes"),
            "tag" to Schema.string(description = "Short 2-3 word label like Try New or Post-Workout"),
            "description" to Schema.string(description = "One-sentence pitch explaining why it fuels the user's training"),
            "ingredients" to Schema.array(
                items = Schema.string(),
                description = "4 to 6 concrete ingredients with quantities"
            ),
            "steps" to Schema.array(
                items = Schema.string(),
                description = "3 to 4 crisp cooking steps"
            )
        )
    )

    private val dietPlanSchema = Schema.obj(
        properties = mapOf(
            "planTitle" to Schema.string(description = "Short energetic title for today's diet plan"),
            "dailyProteinTotalG" to Schema.integer(description = "Sum of protein across the 4 dishes"),
            "dailyCaloriesTotal" to Schema.integer(description = "Sum of calories across the 4 dishes"),
            "hydrationTip" to Schema.string(description = "One concise water-break hydration tip"),
            "tryNewChallenge" to Schema.string(description = "Encouraging 1-sentence challenge inviting the user to try a new high-protein dish today"),
            "dishes" to Schema.array(
                items = dishSchema,
                description = "Exactly 4 dishes: Breakfast, Lunch, Snack, and Dinner, with bold varied global cuisines"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = dietPlanSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateDietPlan(
        goal: FitnessGoal,
        dietPreference: DietPreference,
        proteinGoalG: Long,
        waterGoalMl: Long,
        todayFocus: String,
        cravingOrCuisine: String = ""
    ): Result<AiDietPlan> {
        val prompt = buildString {
            append("Design a bold, delicious, practical 1-day high-protein fitness diet plan. ")
            append("User fitness goal: ${goal.label} (${goal.proteinMultiplierNote}). ")
            append("Dietary preference: ${dietPreference.label}. Strictly obey this dietary rule! ")
            append("Target daily protein: approximately ${proteinGoalG}g total across 4 dishes (BREAKFAST, LUNCH, SNACK, DINNER). ")
            append("Target daily water intake: ${waterGoalMl}ml. ")
            append("Today's workout focus: $todayFocus. ")
            if (cravingOrCuisine.isNotBlank()) {
                append("Flavor/cuisine request to try: $cravingOrCuisine. ")
            }
            append("Encourage trying NEW, exciting high-protein dishes from global cuisines (e.g., Indian, Mediterranean, Korean, Mexican, Japanese, Middle Eastern) rather than plain boiled chicken and rice. ")
            append("Make ingredients realistic and prep steps quick and actionable.")
        }

        return try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty diet plan."))
            }

            val root = JSONObject(jsonString)
            val dishesJson = root.getJSONArray("dishes")
            val dishes = (0 until dishesJson.length()).map { idx ->
                val obj = dishesJson.getJSONObject(idx)
                val ingredientsArr = obj.optJSONArray("ingredients")
                val stepsArr = obj.optJSONArray("steps")
                AiDishSuggestion(
                    name = obj.optString("name", "High-Protein Power Bowl").take(95),
                    mealType = MealType.fromName(obj.optString("mealType", "LUNCH")),
                    proteinGrams = obj.optInt("proteinGrams", 35).coerceIn(1, 200),
                    calories = obj.optInt("calories", 480).coerceIn(10, 3000),
                    carbsGrams = obj.optInt("carbsGrams", 35).coerceIn(0, 400),
                    fatGrams = obj.optInt("fatGrams", 14).coerceIn(0, 200),
                    prepMinutes = obj.optInt("prepMinutes", 20).coerceIn(1, 300),
                    tag = obj.optString("tag", "Try New").take(55),
                    description = obj.optString("description", "").take(480),
                    ingredients = if (ingredientsArr != null) {
                        (0 until ingredientsArr.length()).map { ingredientsArr.getString(it) }.take(30)
                    } else emptyList(),
                    steps = if (stepsArr != null) {
                        (0 until stepsArr.length()).map { stepsArr.getString(it) }.take(20)
                    } else emptyList(),
                )
            }

            val plan = AiDietPlan(
                planTitle = root.optString("planTitle", "Today's High-Protein Fuel Plan"),
                dailyProteinTotalG = root.optInt("dailyProteinTotalG", dishes.sumOf { it.proteinGrams }),
                dailyCaloriesTotal = root.optInt("dailyCaloriesTotal", dishes.sumOf { it.calories }),
                hydrationTip = root.optString("hydrationTip", "Take a 250ml water break between every major lift set."),
                tryNewChallenge = root.optString("tryNewChallenge", "Pick one new high-protein dish below to cook today!"),
                dishes = dishes
            )
            Result.success(plan)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Diet plan generation timed out", e)
            Result.failure(IllegalStateException("AI request timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate diet plan via Firebase AI Logic", e)
            Result.failure(e)
        }
    }
}

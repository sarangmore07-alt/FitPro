package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.RankApexColor
import com.example.ui.theme.RankBronzeColor
import com.example.ui.theme.RankGoldColor
import com.example.ui.theme.RankRookieColor
import com.example.ui.theme.RankSilverColor
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AvatarGender(val label: String, val badgeLabel: String) {
    MALE("Male", "Men"),
    FEMALE("Female", "Women");

    companion object {
        fun fromName(raw: String?): AvatarGender =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MALE
    }
}

enum class RankTier(
    val displayName: String,
    val titleBadge: String,
    val minXp: Long,
    val nextXp: Long,
    val color: Color,
    @param:DrawableRes val maleAvatarRes: Int,
    @param:DrawableRes val femaleAvatarRes: Int,
    val perksSummary: String,
    val metallicOverlayAlpha: Float = 0f,
) {
    ROOKIE(
        displayName = "Starter",
        titleBadge = "TIER 1",
        minXp = 0L,
        nextXp = 100L,
        color = RankRookieColor,
        maleAvatarRes = R.drawable.img_fitpro_male_skinny_1798685889576,
        femaleAvatarRes = R.drawable.img_human_female_base_1798685140706,
        perksSummary = "Day-1 skinny baseline. Build momentum with consistent daily workouts."
    ),
    BRONZE(
        displayName = "Bronze",
        titleBadge = "TIER 2",
        minXp = 100L,
        nextXp = 300L,
        color = RankBronzeColor,
        maleAvatarRes = R.drawable.img_fitpro_male_lean_1798685904865,
        femaleAvatarRes = R.drawable.img_human_female_athletic_1798685143371,
        perksSummary = "Lean frame emerging with stronger posture and early muscle tone."
    ),
    SILVER(
        displayName = "Silver",
        titleBadge = "TIER 3",
        minXp = 300L,
        nextXp = 700L,
        color = RankSilverColor,
        maleAvatarRes = R.drawable.img_fitpro_male_athletic_1798685904863,
        femaleAvatarRes = R.drawable.img_human_female_athletic_1798685143371,
        perksSummary = "Athletic physique taking shape with defined shoulders and arms.",
        metallicOverlayAlpha = 0.08f
    ),
    GOLD(
        displayName = "Gold",
        titleBadge = "TIER 4",
        minXp = 700L,
        nextXp = 1400L,
        color = RankGoldColor,
        maleAvatarRes = R.drawable.img_fitpro_male_athletic_1798685904863,
        femaleAvatarRes = R.drawable.img_human_female_peak_1798685145091,
        perksSummary = "Strong athletic conditioning backed by hydration and protein discipline.",
        metallicOverlayAlpha = 0.12f
    ),
    APEX(
        displayName = "Pro",
        titleBadge = "PRO TIER",
        minXp = 1400L,
        nextXp = 2500L,
        color = RankApexColor,
        maleAvatarRes = R.drawable.img_fitpro_male_pro_1798685905997,
        femaleAvatarRes = R.drawable.img_human_female_peak_1798685145091,
        perksSummary = "Peak pro muscular physique earned through relentless daily execution."
    );

    @DrawableRes
    fun avatarResFor(gender: AvatarGender): Int = when (gender) {
        AvatarGender.MALE -> maleAvatarRes
        AvatarGender.FEMALE -> femaleAvatarRes
    }

    companion object {
        fun fromName(raw: String?): RankTier =
            entries.firstOrNull { it.name == raw } ?: ROOKIE

        fun fromXp(xp: Long): RankTier =
            entries.lastOrNull { xp >= it.minXp } ?: ROOKIE
    }
}

enum class FitnessGoal(val label: String, val proteinMultiplierNote: String) {
    MUSCLE_GAIN("Muscle Gain", "High protein & slight surplus"),
    LEAN_CUT("Lean Cut", "Maximum protein, lower calories"),
    STRENGTH("Strength", "Power & heavy recovery fuel"),
    ENDURANCE("Endurance", "Balanced protein & clean carbs");

    companion object {
        fun fromName(raw: String?): FitnessGoal =
            entries.firstOrNull { it.name == raw } ?: MUSCLE_GAIN
    }
}

enum class DietPreference(val label: String) {
    OMNIVORE("High-Protein All"),
    EGGETARIAN("Eggetarian"),
    VEGETARIAN("Vegetarian"),
    PESCATARIAN("Pescatarian"),
    VEGAN("Vegan");

    companion object {
        fun fromName(raw: String?): DietPreference =
            entries.firstOrNull { it.name == raw } ?: OMNIVORE
    }
}

enum class FocusArea(val label: String, val shortLabel: String) {
    FULL_BODY("Full Body", "Full"),
    CHEST_TRICEPS("Chest & Triceps", "Push"),
    BACK_BICEPS("Back & Biceps", "Pull"),
    LEGS_GLUTES("Legs & Glutes", "Legs"),
    SHOULDERS_ABS("Shoulders & Core", "Core"),
    CARDIO_HIIT("Cardio & HIIT", "HIIT"),
    MOBILITY("Mobility & Recovery", "Flow");

    companion object {
        fun fromName(raw: String?): FocusArea =
            entries.firstOrNull { it.name == raw } ?: FULL_BODY
    }
}

enum class EffortLevel(val label: String, val bonusXp: Long) {
    LIGHT("Light", 10L),
    MODERATE("Moderate", 25L),
    HARD("Hard", 40L),
    BEAST("Max", 60L);

    companion object {
        fun fromName(raw: String?): EffortLevel =
            entries.firstOrNull { it.name == raw } ?: MODERATE
    }
}

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    SNACK("Snack"),
    DINNER("Dinner");

    companion object {
        fun fromName(raw: String?): MealType =
            entries.firstOrNull { it.name == raw } ?: LUNCH
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val athleteId: String = "",
    val displayName: String = "Athlete",
    val email: String = "",
    val xp: Long = 0L,
    val rankTier: String = RankTier.ROOKIE.name,
    val currentStreak: Long = 0L,
    val longestStreak: Long = 0L,
    val totalWorkouts: Long = 0L,
    val totalWaterMl: Long = 0L,
    val lastWorkoutDate: String = "",
    val dailyWaterGoalMl: Long = 3000L,
    val dailyProteinGoalG: Long = 140L,
    val fitnessGoal: String = FitnessGoal.MUSCLE_GAIN.name,
    val dietPreference: String = DietPreference.OMNIVORE.name,
    val avatarGender: String = AvatarGender.MALE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val tier: RankTier get() = RankTier.fromXp(xp)
    val goal: FitnessGoal get() = FitnessGoal.fromName(fitnessGoal)
    val diet: DietPreference get() = DietPreference.fromName(dietPreference)
    val gender: AvatarGender get() = AvatarGender.fromName(avatarGender)

    val progressToNextRank: Float
        get() {
            val current = tier
            if (current == RankTier.APEX) {
                return ((xp - current.minXp).coerceAtLeast(0L).toFloat() /
                    (current.nextXp - current.minXp).toFloat()).coerceIn(0f, 1f)
            }
            val span = (current.nextXp - current.minXp).coerceAtLeast(1L)
            return ((xp - current.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

    val xpToNextRank: Long
        get() = (tier.nextXp - xp).coerceAtLeast(0L)
}

@Keep
@IgnoreExtraProperties
data class ExerciseEntry(
    val name: String = "",
    val sets: Long = 3L,
    val reps: Long = 10L,
    val weightKg: Double = 0.0,
)

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = DateUtils.todayKey(),
    val title: String = "",
    val focusArea: String = FocusArea.FULL_BODY.name,
    val durationMinutes: Long = 45L,
    val caloriesBurned: Long = 300L,
    val waterBreaksCount: Long = 2L,
    val waterDuringWorkoutMl: Long = 500L,
    val effortLevel: String = EffortLevel.MODERATE.name,
    val exercises: List<ExerciseEntry> = emptyList(),
    val notes: String = "",
    val xpAwarded: Long = 50L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val focus: FocusArea get() = FocusArea.fromName(focusArea)
    val effort: EffortLevel get() = EffortLevel.fromName(effortLevel)
}

@Keep
@IgnoreExtraProperties
data class WaterLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = DateUtils.todayKey(),
    val amountMl: Long = 250L,
    val note: String = "",
    val duringWorkout: Boolean = false,
    val loggedAtMillis: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedDish(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val mealType: String = MealType.LUNCH.name,
    val proteinGrams: Long = 30L,
    val calories: Long = 450L,
    val carbsGrams: Long = 35L,
    val fatGrams: Long = 14L,
    val prepMinutes: Long = 20L,
    val tag: String = "High Protein",
    val description: String = "",
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val dateConsumed: String = "",
    val tried: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val meal: MealType get() = MealType.fromName(mealType)
}

data class AiDishSuggestion(
    val name: String,
    val mealType: MealType,
    val proteinGrams: Int,
    val calories: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val prepMinutes: Int,
    val tag: String,
    val description: String,
    val ingredients: List<String>,
    val steps: List<String>,
)

data class AiDietPlan(
    val planTitle: String,
    val dailyProteinTotalG: Int,
    val dailyCaloriesTotal: Int,
    val hydrationTip: String,
    val tryNewChallenge: String,
    val dishes: List<AiDishSuggestion>,
)

fun generateAthleteId(uid: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray())
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    val part1 = (0..3).map { chars[(digest[it].toInt() and 0xFF) % chars.length] }.joinToString("")
    val part2 = (4..7).map { chars[(digest[it].toInt() and 0xFF) % chars.length] }.joinToString("")
    return "FP-$part1-$part2"
}

fun calculateWorkoutXp(
    durationMinutes: Long,
    effort: EffortLevel,
    waterBreaksCount: Long,
    exerciseCount: Int
): Long {
    val base = 35L
    val durationBonus = (durationMinutes / 10L).coerceIn(0L, 45L)
    val hydrationBonus = (waterBreaksCount * 5L).coerceIn(0L, 25L)
    val exerciseBonus = (exerciseCount * 6L).coerceIn(0L, 36L)
    return (base + effort.bonusXp + durationBonus + hydrationBonus + exerciseBonus).coerceIn(25L, 250L)
}

object DateUtils {
    private val keyFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dayLabelFormat get() = SimpleDateFormat("EEE", Locale.US)
    private val dayNumFormat get() = SimpleDateFormat("d", Locale.US)
    private val displayFormat get() = SimpleDateFormat("EEE, MMM d", Locale.US)
    private val timeFormat get() = SimpleDateFormat("h:mm a", Locale.US)

    fun todayKey(): String = keyFormat.format(Date())

    fun parseKey(key: String): Date? = runCatching { keyFormat.parse(key) }.getOrNull()

    fun formatDisplayDate(key: String): String {
        val today = todayKey()
        if (key == today) return "Today"
        val yesterday = offsetDateKey(today, -1)
        if (key == yesterday) return "Yesterday"
        val date = parseKey(key) ?: return key
        return displayFormat.format(date)
    }

    fun formatDayOfWeekShort(key: String): String {
        val date = parseKey(key) ?: return ""
        return dayLabelFormat.format(date).uppercase(Locale.US)
    }

    fun formatDayNumber(key: String): String {
        val date = parseKey(key) ?: return ""
        return dayNumFormat.format(date)
    }

    fun formatTime(millis: Long): String = timeFormat.format(Date(millis))

    fun offsetDateKey(baseKey: String, daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.time = parseKey(baseKey) ?: Date()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return keyFormat.format(cal.time)
    }

    fun lastNDaysKeys(count: Int = 7): List<String> {
        val today = todayKey()
        return (-(count - 1)..0).map { offsetDateKey(today, it) }
    }

    fun computeStreak(workoutDates: Set<String>): Pair<Long, Long> {
        if (workoutDates.isEmpty()) return 0L to 0L
        val sorted = workoutDates.sorted()
        var longest = 1L
        var run = 1L
        for (i in 1 until sorted.size) {
            if (offsetDateKey(sorted[i - 1], 1) == sorted[i]) {
                run++
                if (run > longest) longest = run
            } else {
                run = 1L
            }
        }
        val today = todayKey()
        val yesterday = offsetDateKey(today, -1)
        var current = 0L
        var cursor = when {
            workoutDates.contains(today) -> today
            workoutDates.contains(yesterday) -> yesterday
            else -> null
        }
        while (cursor != null && workoutDates.contains(cursor)) {
            current++
            cursor = offsetDateKey(cursor, -1)
        }
        return current to longest
    }
}

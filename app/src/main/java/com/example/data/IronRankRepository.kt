package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class IronRankRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to sync your FitPro data.")
    }

    private fun handleStreamError(error: Throwable, uid: String, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    suspend fun ensureUserProfile(initialGender: AvatarGender = AvatarGender.MALE): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val displayName = user?.displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(60)
                    ?: user?.email?.substringBefore("@")?.take(60)
                    ?: "Athlete"
                val email = user?.email.orEmpty().take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "athleteId" to generateAthleteId(uid),
                    "displayName" to displayName,
                    "email" to email,
                    "xp" to 0L,
                    "rankTier" to RankTier.ROOKIE.name,
                    "currentStreak" to 0L,
                    "longestStreak" to 0L,
                    "totalWorkouts" to 0L,
                    "totalWaterMl" to 0L,
                    "lastWorkoutDate" to "",
                    "dailyWaterGoalMl" to 3000L,
                    "dailyProteinGoalG" to 140L,
                    "fitnessGoal" to FitnessGoal.MUSCLE_GAIN.name,
                    "dietPreference" to DietPreference.OMNIVORE.name,
                    "avatarGender" to initialGender.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun updateProfilePreferences(
        displayName: String? = null,
        fitnessGoal: FitnessGoal? = null,
        dietPreference: DietPreference? = null,
        dailyWaterGoalMl: Long? = null,
        dailyProteinGoalG: Long? = null,
        avatarGender: AvatarGender? = null,
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["displayName"] = it.take(60) }
            fitnessGoal?.let { updates["fitnessGoal"] = it.name }
            dietPreference?.let { updates["dietPreference"] = it.name }
            dailyWaterGoalMl?.let { updates["dailyWaterGoalMl"] = it.coerceIn(500L, 10000L) }
            dailyProteinGoalG?.let { updates["dailyProteinGoalG"] = it.coerceIn(30L, 400L) }
            avatarGender?.let { updates["avatarGender"] = it.name }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeWorkouts(uid: String): Flow<List<WorkoutLog>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$uid/workouts"
        emitAll(
            db.collection("users").document(uid).collection("workouts")
                .orderBy("date", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkoutLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveWorkout(
        existingId: String?,
        date: String,
        title: String,
        focusArea: FocusArea,
        durationMinutes: Long,
        caloriesBurned: Long,
        waterBreaksCount: Long,
        waterDuringWorkoutMl: Long,
        effortLevel: EffortLevel,
        exercises: List<ExerciseEntry>,
        notes: String,
        currentWorkouts: List<WorkoutLog>,
    ): Result<Long> {
        var docPath = "users/unknown/workouts"
        return try {
            val uid = requireUserId()
            val trimmedTitle = title.trim().ifEmpty { "${focusArea.label} Session" }.take(80)
            val safeDuration = durationMinutes.coerceIn(1L, 480L)
            val safeCalories = caloriesBurned.coerceIn(0L, 5000L)
            val safeBreaks = waterBreaksCount.coerceIn(0L, 50L)
            val safeWaterMl = waterDuringWorkoutMl.coerceIn(0L, 10000L)
            val safeNotes = notes.trim().take(600)
            val safeExercises = exercises
                .filter { it.name.isNotBlank() }
                .take(30)
                .map {
                    mapOf(
                        "name" to it.name.trim().take(60),
                        "sets" to it.sets.coerceIn(1L, 50L),
                        "reps" to it.reps.coerceIn(1L, 200L),
                        "weightKg" to it.weightKg.coerceIn(0.0, 500.0)
                    )
                }
            val xp = calculateWorkoutXp(safeDuration, effortLevel, safeBreaks, safeExercises.size)
            val colRef = db.collection("users").document(uid).collection("workouts")
            val isEdit = !existingId.isNullOrBlank()
            val docRef = if (isEdit) colRef.document(existingId) else colRef.document()
            docPath = docRef.path

            val existingLog = if (isEdit) currentWorkouts.firstOrNull { it.id == existingId } else null

            if (isEdit && existingLog != null) {
                docRef.update(
                    mapOf(
                        "date" to date,
                        "title" to trimmedTitle,
                        "focusArea" to focusArea.name,
                        "durationMinutes" to safeDuration,
                        "caloriesBurned" to safeCalories,
                        "waterBreaksCount" to safeBreaks,
                        "waterDuringWorkoutMl" to safeWaterMl,
                        "effortLevel" to effortLevel.name,
                        "exercises" to safeExercises,
                        "notes" to safeNotes,
                        "xpAwarded" to xp,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "date" to date,
                        "title" to trimmedTitle,
                        "focusArea" to focusArea.name,
                        "durationMinutes" to safeDuration,
                        "caloriesBurned" to safeCalories,
                        "waterBreaksCount" to safeBreaks,
                        "waterDuringWorkoutMl" to safeWaterMl,
                        "effortLevel" to effortLevel.name,
                        "exercises" to safeExercises,
                        "notes" to safeNotes,
                        "xpAwarded" to xp,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Recompute profile XP, rankTier, streak, and workout totals from updated list
            val updatedList = if (isEdit && existingLog != null) {
                currentWorkouts.map {
                    if (it.id == existingId) it.copy(date = date, xpAwarded = xp) else it
                }
            } else {
                currentWorkouts + WorkoutLog(id = docRef.id, userId = uid, date = date, xpAwarded = xp)
            }
            recomputeProfileStats(uid, updatedList)

            // Also log workout water intake into waterLogs on NEW workout if >= 50ml
            if (!isEdit && safeWaterMl >= 50L) {
                addWaterLog(
                    date = date,
                    amountMl = safeWaterMl.coerceAtMost(2000L),
                    note = "Workout breaks ($safeBreaks)",
                    duringWorkout = true,
                    incrementProfileTotal = true
                )
            }

            val xpDelta = if (existingLog != null) xp - existingLog.xpAwarded else xp
            Result.success(xpDelta)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkout(workoutId: String, currentWorkouts: List<WorkoutLog>): Result<Unit> {
        var docPath = "users/unknown/workouts/$workoutId"
        return try {
            val uid = requireUserId()
            require(workoutId.isNotBlank()) { "Workout ID required" }
            val docRef = db.collection("users").document(uid).collection("workouts").document(workoutId)
            docPath = docRef.path
            docRef.delete().await()
            recomputeProfileStats(uid, currentWorkouts.filterNot { it.id == workoutId })
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun recomputeProfileStats(uid: String, workouts: List<WorkoutLog>) {
        val totalXp = workouts.sumOf { it.xpAwarded }.coerceIn(0L, 1_000_000L)
        val tier = RankTier.fromXp(totalXp)
        val dateSet = workouts.map { it.date }.toSet()
        val (currentStreak, longestStreak) = DateUtils.computeStreak(dateSet)
        val lastDate = workouts.maxByOrNull { it.date }?.date.orEmpty()
        db.collection("users").document(uid).update(
            mapOf(
                "xp" to totalXp,
                "rankTier" to tier.name,
                "currentStreak" to currentStreak,
                "longestStreak" to longestStreak.coerceAtLeast(currentStreak),
                "totalWorkouts" to workouts.size.toLong(),
                "lastWorkoutDate" to lastDate,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    fun observeWaterLogs(uid: String): Flow<List<WaterLog>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$uid/waterLogs"
        emitAll(
            db.collection("users").document(uid).collection("waterLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WaterLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.loggedAtMillis }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun addWaterLog(
        date: String,
        amountMl: Long,
        note: String,
        duringWorkout: Boolean,
        incrementProfileTotal: Boolean = true,
    ): Result<Unit> {
        var docPath = "users/unknown/waterLogs"
        return try {
            val uid = requireUserId()
            val safeAmount = amountMl.coerceIn(50L, 2000L)
            val docRef = db.collection("users").document(uid).collection("waterLogs").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "date" to date,
                    "amountMl" to safeAmount,
                    "note" to note.trim().take(120),
                    "duringWorkout" to duringWorkout,
                    "loggedAtMillis" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (incrementProfileTotal) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "totalWaterMl" to FieldValue.increment(safeAmount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWaterLog(logId: String): Result<Unit> {
        var docPath = "users/unknown/waterLogs/$logId"
        return try {
            val uid = requireUserId()
            require(logId.isNotBlank()) { "Water log ID required" }
            val docRef = db.collection("users").document(uid).collection("waterLogs").document(logId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeSavedDishes(uid: String): Flow<List<SavedDish>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$uid/savedDishes"
        emitAll(
            db.collection("users").document(uid).collection("savedDishes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedDish::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveDish(dish: AiDishSuggestion, triedToday: Boolean): Result<Unit> {
        var docPath = "users/unknown/savedDishes"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("savedDishes").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to dish.name.trim().take(100),
                    "mealType" to dish.mealType.name,
                    "proteinGrams" to dish.proteinGrams.toLong().coerceIn(1L, 200L),
                    "calories" to dish.calories.toLong().coerceIn(10L, 3000L),
                    "carbsGrams" to dish.carbsGrams.toLong().coerceIn(0L, 400L),
                    "fatGrams" to dish.fatGrams.toLong().coerceIn(0L, 200L),
                    "prepMinutes" to dish.prepMinutes.toLong().coerceIn(1L, 300L),
                    "tag" to dish.tag.trim().take(60),
                    "description" to dish.description.trim().take(500),
                    "ingredients" to dish.ingredients.take(30),
                    "steps" to dish.steps.take(20),
                    "dateConsumed" to if (triedToday) DateUtils.todayKey() else "",
                    "tried" to triedToday,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markDishTriedToday(dishId: String): Result<Unit> {
        var docPath = "users/unknown/savedDishes/$dishId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("savedDishes").document(dishId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "tried" to true,
                    "dateConsumed" to DateUtils.todayKey(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteDish(dishId: String): Result<Unit> {
        var docPath = "users/unknown/savedDishes/$dishId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("savedDishes").document(dishId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}

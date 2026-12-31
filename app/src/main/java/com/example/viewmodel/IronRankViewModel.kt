package com.example.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiDietPlan
import com.example.data.AiDishSuggestion
import com.example.data.AvatarGender
import com.example.data.CoachAiService
import com.example.data.CoachChatMessage
import com.example.data.DateUtils
import com.example.data.DietPreference
import com.example.data.EffortLevel
import com.example.data.ExerciseEntry
import com.example.data.ExerciseSuggestion
import com.example.data.FitnessGoal
import com.example.data.FocusArea
import com.example.data.IronRankRepository
import com.example.data.ProteinAiService
import com.example.data.SavedDish
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WaterLog
import com.example.data.WorkoutLog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AiPlanState {
    data object Idle : AiPlanState
    data object Loading : AiPlanState
    data class Success(val plan: AiDietPlan) : AiPlanState
    data class Error(val message: String) : AiPlanState
}

sealed interface ExerciseSuggestState {
    data object Idle : ExerciseSuggestState
    data object Loading : ExerciseSuggestState
    data class Success(val items: List<ExerciseSuggestion>) : ExerciseSuggestState
    data class Error(val message: String) : ExerciseSuggestState
}

data class WaterTimerState(
    val durationSeconds: Int = 60,
    val remainingSeconds: Int = 60,
    val isRunning: Boolean = false,
    val completedCountSession: Int = 0,
)

class IronRankViewModel(
    private val uid: String,
    private val repository: IronRankRepository,
    private val initialGender: AvatarGender = AvatarGender.MALE,
    private val aiService: ProteinAiService = ProteinAiService(),
    private val coachService: CoachAiService = CoachAiService(),
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _selectedDate = MutableStateFlow(DateUtils.todayKey())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _aiPlanState = MutableStateFlow<AiPlanState>(AiPlanState.Idle)
    val aiPlanState: StateFlow<AiPlanState> = _aiPlanState.asStateFlow()

    private val _exerciseSuggestState = MutableStateFlow<ExerciseSuggestState>(ExerciseSuggestState.Idle)
    val exerciseSuggestState: StateFlow<ExerciseSuggestState> = _exerciseSuggestState.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            CoachChatMessage(
                id = "welcome",
                fromUser = false,
                text = "Ready when you are. Ask about progressive overload, calisthenics form, hydration timing, or attach a quick movement sketch for coaching feedback."
            )
        )
    )
    val chatMessages: StateFlow<List<CoachChatMessage>> = _chatMessages.asStateFlow()

    private val _masteredSteps = MutableStateFlow<Set<String>>(emptySet())
    val masteredSteps: StateFlow<Set<String>> = _masteredSteps.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _timerState = MutableStateFlow(WaterTimerState())
    val timerState: StateFlow<WaterTimerState> = _timerState.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _timerFinishedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 2)
    val timerFinishedEvents: SharedFlow<Unit> = _timerFinishedEvents.asSharedFlow()

    private var timerJob: Job? = null

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(uid)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> handleFlowError(error, "Failed to load athlete profile.") { emit(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val workoutsState: StateFlow<UiState<List<WorkoutLog>>> = repository.observeWorkouts(uid)
        .map<List<WorkoutLog>, UiState<List<WorkoutLog>>> { UiState.Success(it) }
        .catch { error -> handleFlowError(error, "Failed to load workout register.") { emit(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val waterLogsState: StateFlow<UiState<List<WaterLog>>> = repository.observeWaterLogs(uid)
        .map<List<WaterLog>, UiState<List<WaterLog>>> { UiState.Success(it) }
        .catch { error -> handleFlowError(error, "Failed to load water logs.") { emit(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val savedDishesState: StateFlow<UiState<List<SavedDish>>> = repository.observeSavedDishes(uid)
        .map<List<SavedDish>, UiState<List<SavedDish>>> { UiState.Success(it) }
        .catch { error -> handleFlowError(error, "Failed to load saved dishes.") { emit(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(initialGender)
                .onFailure { _events.tryEmit(it.message ?: "Could not initialize profile.") }
        }
    }

    private suspend fun <T> handleFlowError(
        error: Throwable,
        fallbackMessage: String,
        emitState: suspend (UiState<T>) -> Unit
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        emitState(UiState.Error(rootError.message ?: fallbackMessage))
    }

    fun selectDate(dateKey: String) {
        _selectedDate.value = dateKey
    }

    fun toggleCalisthenicsStep(stepKey: String) {
        val current = _masteredSteps.value
        _masteredSteps.value = if (stepKey in current) current - stepKey else current + stepKey
    }

    fun saveWorkout(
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
        onComplete: () -> Unit = {}
    ) {
        val currentList = (workoutsState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            _isSaving.value = true
            repository.saveWorkout(
                existingId = existingId,
                date = date,
                title = title,
                focusArea = focusArea,
                durationMinutes = durationMinutes,
                caloriesBurned = caloriesBurned,
                waterBreaksCount = waterBreaksCount,
                waterDuringWorkoutMl = waterDuringWorkoutMl,
                effortLevel = effortLevel,
                exercises = exercises,
                notes = notes,
                currentWorkouts = currentList
            ).onSuccess { xpDelta ->
                val msg = if (existingId != null) {
                    "Workout updated!"
                } else {
                    "Workout registered! +$xpDelta XP earned"
                }
                _events.tryEmit(msg)
                onComplete()
            }.onFailure {
                _events.tryEmit(it.message ?: "Failed to save workout.")
            }
            _isSaving.value = false
        }
    }

    fun deleteWorkout(workoutId: String) {
        val currentList = (workoutsState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            repository.deleteWorkout(workoutId, currentList)
                .onSuccess { _events.tryEmit("Workout removed from register.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to delete workout.") }
        }
    }

    fun logWaterBreak(amountMl: Long, duringWorkout: Boolean, note: String = "") {
        val label = note.ifBlank { if (duringWorkout) "Workout water break" else "Daily hydration" }
        viewModelScope.launch {
            repository.addWaterLog(
                date = DateUtils.todayKey(),
                amountMl = amountMl,
                note = label,
                duringWorkout = duringWorkout
            ).onSuccess {
                _events.tryEmit("+${amountMl}ml water logged!")
            }.onFailure {
                _events.tryEmit(it.message ?: "Failed to log water break.")
            }
        }
    }

    fun deleteWaterLog(logId: String) {
        viewModelScope.launch {
            repository.deleteWaterLog(logId)
                .onSuccess { _events.tryEmit("Water log removed.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to remove water log.") }
        }
    }

    fun updateGoals(
        displayName: String? = null,
        fitnessGoal: FitnessGoal? = null,
        dietPreference: DietPreference? = null,
        dailyWaterGoalMl: Long? = null,
        dailyProteinGoalG: Long? = null,
        avatarGender: AvatarGender? = null,
    ) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                displayName = displayName,
                fitnessGoal = fitnessGoal,
                dietPreference = dietPreference,
                dailyWaterGoalMl = dailyWaterGoalMl,
                dailyProteinGoalG = dailyProteinGoalG,
                avatarGender = avatarGender
            ).onSuccess {
                _events.tryEmit("Preferences updated!")
            }.onFailure {
                _events.tryEmit(it.message ?: "Failed to update preferences.")
            }
        }
    }

    fun updateAvatarGender(gender: AvatarGender) {
        viewModelScope.launch {
            repository.updateProfilePreferences(avatarGender = gender)
                .onSuccess {
                    val msg = if (gender == AvatarGender.MALE) {
                        "Switched to Men athlete profile"
                    } else {
                        "Switched to Women athlete profile"
                    }
                    _events.tryEmit(msg)
                }
                .onFailure {
                    _events.tryEmit(it.message ?: "Could not update character.")
                }
        }
    }

    fun generateAiDietPlan(
        goal: FitnessGoal,
        dietPreference: DietPreference,
        proteinGoalG: Long,
        waterGoalMl: Long,
        cravingOrCuisine: String,
    ) {
        val todayKey = DateUtils.todayKey()
        val todayWorkout = (workoutsState.value as? UiState.Success)?.data
            ?.firstOrNull { it.date == todayKey }
        val focusDescription = todayWorkout?.let { "${it.focus.label} (${it.durationMinutes} min, ${it.effort.label})" }
            ?: "General strength & muscle recovery"

        viewModelScope.launch {
            _aiPlanState.value = AiPlanState.Loading
            aiService.generateDietPlan(
                goal = goal,
                dietPreference = dietPreference,
                proteinGoalG = proteinGoalG,
                waterGoalMl = waterGoalMl,
                todayFocus = focusDescription,
                cravingOrCuisine = cravingOrCuisine.trim()
            ).onSuccess { plan ->
                _aiPlanState.value = AiPlanState.Success(plan)
                repository.updateProfilePreferences(
                    fitnessGoal = goal,
                    dietPreference = dietPreference
                )
            }.onFailure { error ->
                _aiPlanState.value = AiPlanState.Error(
                    error.message ?: "Could not generate diet plan right now."
                )
            }
        }
    }

    fun generateNewExercises(focusArea: FocusArea, equipment: String) {
        val profile = (profileState.value as? UiState.Success)?.data
        val rankName = profile?.tier?.displayName ?: "Rookie"
        viewModelScope.launch {
            _exerciseSuggestState.value = ExerciseSuggestState.Loading
            coachService.suggestNewExercises(
                focusArea = focusArea,
                equipment = equipment,
                rankName = rankName
            ).onSuccess { list ->
                _exerciseSuggestState.value = ExerciseSuggestState.Success(list)
            }.onFailure { err ->
                _exerciseSuggestState.value = ExerciseSuggestState.Error(
                    err.message ?: "Could not fetch exercise ideas right now."
                )
            }
        }
    }

    fun sendCoachMessage(text: String, doodleBitmap: Bitmap?) {
        if (text.isBlank() && doodleBitmap == null) return
        val userMsg = CoachChatMessage(
            id = UUID.randomUUID().toString(),
            fromUser = true,
            text = text,
            doodleBitmap = doodleBitmap
        )
        val replyId = UUID.randomUUID().toString()
        val placeholderReply = CoachChatMessage(
            id = replyId,
            fromUser = false,
            text = "",
            isStreaming = true
        )
        val priorHistory = _chatMessages.value
        _chatError.value = null
        _isChatSending.value = true
        _chatMessages.value = priorHistory + userMsg + placeholderReply

        viewModelScope.launch {
            coachService.streamCoachReply(
                history = priorHistory,
                userText = text,
                doodleBitmap = doodleBitmap,
                onPartialText = { partial ->
                    _chatMessages.value = _chatMessages.value.map {
                        if (it.id == replyId) it.copy(text = partial, isStreaming = true) else it
                    }
                }
            ).onSuccess { full ->
                _chatMessages.value = _chatMessages.value.map {
                    if (it.id == replyId) it.copy(text = full, isStreaming = false) else it
                }
            }.onFailure { err ->
                _chatMessages.value = _chatMessages.value.filterNot { it.id == replyId }
                _chatError.value = err.message ?: "Coach could not respond right now. Please retry."
            }
            _isChatSending.value = false
        }
    }

    fun saveOrLogDish(dish: AiDishSuggestion, triedToday: Boolean) {
        viewModelScope.launch {
            repository.saveDish(dish, triedToday)
                .onSuccess {
                    val msg = if (triedToday) {
                        "Logged ${dish.proteinGrams}g protein from ${dish.name}!"
                    } else {
                        "Saved ${dish.name} to your dish box."
                    }
                    _events.tryEmit(msg)
                }
                .onFailure {
                    _events.tryEmit(it.message ?: "Could not save dish.")
                }
        }
    }

    fun markDishTriedToday(dish: SavedDish) {
        viewModelScope.launch {
            repository.markDishTriedToday(dish.id)
                .onSuccess { _events.tryEmit("Logged +${dish.proteinGrams}g protein today!") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to update dish.") }
        }
    }

    fun deleteDish(dishId: String) {
        viewModelScope.launch {
            repository.deleteDish(dishId)
                .onSuccess { _events.tryEmit("Dish removed.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to remove dish.") }
        }
    }

    fun setTimerPreset(seconds: Int) {
        timerJob?.cancel()
        _timerState.value = _timerState.value.copy(
            durationSeconds = seconds,
            remainingSeconds = seconds,
            isRunning = false
        )
    }

    fun toggleTimer() {
        val current = _timerState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _timerState.value = current.copy(isRunning = false)
            return
        }
        val startFrom = if (current.remainingSeconds <= 0) current.durationSeconds else current.remainingSeconds
        _timerState.value = current.copy(remainingSeconds = startFrom, isRunning = true)
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = startFrom
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                _timerState.value = _timerState.value.copy(remainingSeconds = remaining)
            }
            _timerState.value = _timerState.value.copy(
                isRunning = false,
                completedCountSession = _timerState.value.completedCountSession + 1
            )
            _timerFinishedEvents.tryEmit(Unit)
            _events.tryEmit("Water break complete! Take a sip & hit your next set.")
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        val current = _timerState.value
        _timerState.value = current.copy(
            remainingSeconds = current.durationSeconds,
            isRunning = false
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

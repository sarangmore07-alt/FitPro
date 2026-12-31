package com.example.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalDining
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.SportsGymnastics
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.AvatarGender
import com.example.data.DateUtils
import com.example.data.FocusArea
import com.example.data.IronRankRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.screens.CoachDoodleChatScreen
import com.example.ui.screens.FuelHubScreen
import com.example.ui.screens.FuelSection
import com.example.ui.screens.HomeRankScreen
import com.example.ui.screens.TrainCalisthenicsScreen
import com.example.ui.screens.WorkoutRegisterScreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnVoltLime
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime
import com.example.viewmodel.IronRankViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    RANK("Rank", Icons.Rounded.MilitaryTech, Icons.Outlined.MilitaryTech, "nav_rank"),
    LOG("Log", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_log"),
    TRAIN("Train", Icons.Rounded.SportsGymnastics, Icons.Outlined.SportsGymnastics, "nav_train"),
    FUEL("Fuel", Icons.Rounded.LocalDining, Icons.Outlined.LocalDining, "nav_fuel"),
    CHAT("Chat", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chat"),
}

@Composable
fun IronRankApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var checkedAutoSignIn by remember { mutableStateOf(false) }
    var pendingGender by remember { mutableStateOf(AvatarGender.MALE) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (!checkedAutoSignIn && currentUser == null) {
            checkedAutoSignIn = true
            // Let MainActivity commit its initial SurfaceSyncGroup frame before launching Credential Manager IPC
            delay(650L)
            if (currentUser == null) {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = CredentialManager.create(context),
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                    onUnauthenticated = {},
                    scope = scope
                )
            }
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            selectedGender = pendingGender,
            onSelectGender = { pendingGender = it },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedIronRankShell(
                uid = user.uid,
                initialGender = pendingGender,
                onSignOut = {
                    signOut(
                        credentialManager = CredentialManager.create(context),
                        scope = scope,
                        onSignOutComplete = { currentUser = null }
                    )
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedIronRankShell(
    uid: String,
    initialGender: AvatarGender,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val vm: IronRankViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                IronRankViewModel(
                    uid = uid,
                    repository = IronRankRepository(context.applicationContext),
                    initialGender = initialGender
                )
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val workoutsState by vm.workoutsState.collectAsStateWithLifecycle()
    val waterLogsState by vm.waterLogsState.collectAsStateWithLifecycle()
    val savedDishesState by vm.savedDishesState.collectAsStateWithLifecycle()
    val selectedDate by vm.selectedDate.collectAsStateWithLifecycle()
    val aiPlanState by vm.aiPlanState.collectAsStateWithLifecycle()
    val exerciseSuggestState by vm.exerciseSuggestState.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val masteredSteps by vm.masteredSteps.collectAsStateWithLifecycle()
    val isChatSending by vm.isChatSending.collectAsStateWithLifecycle()
    val chatError by vm.chatError.collectAsStateWithLifecycle()
    val timerState by vm.timerState.collectAsStateWithLifecycle()
    val isSaving by vm.isSaving.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableStateOf(AppTab.RANK) }
    var fuelSection by remember { mutableStateOf(FuelSection.HYDRATION) }
    var workoutEditorTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(vm) {
        vm.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(vm) {
        vm.timerFinishedEvents.collect {
            triggerHaptic(context)
        }
    }

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile(userId = uid)
    val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
    val waterLogs = (waterLogsState as? UiState.Success)?.data.orEmpty()
    val savedDishes = (savedDishesState as? UiState.Success)?.data.orEmpty()

    val todayKey = DateUtils.todayKey()
    val todayWorkoutDone = workouts.any { it.date == todayKey }
    val todayWaterMl = waterLogs.filter { it.date == todayKey }.sumOf { it.amountMl }
    val todayProteinG = savedDishes.filter { it.dateConsumed == todayKey }.sumOf { it.proteinGrams }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 700.dp

        val screenContent: @Composable () -> Unit = {
            if (profileState is UiState.Loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VoltLime)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                ) {
                    when (currentTab) {
                        AppTab.RANK -> HomeRankScreen(
                            profile = profile,
                            todayWorkoutDone = todayWorkoutDone,
                            todayWaterMl = todayWaterMl,
                            todayProteinG = todayProteinG,
                            onQuickLogWorkout = {
                                vm.selectDate(todayKey)
                                workoutEditorTrigger++
                                currentTab = AppTab.LOG
                            },
                            onQuickAddWater = { ml ->
                                vm.logWaterBreak(ml, duringWorkout = false, note = "Quick hydration")
                            },
                            onOpenDiet = {
                                fuelSection = FuelSection.NUTRITION
                                currentTab = AppTab.FUEL
                            },
                            onOpenWater = {
                                fuelSection = FuelSection.HYDRATION
                                currentTab = AppTab.FUEL
                            },
                            onCopiedAthleteId = {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Athlete ID copied")
                                }
                            },
                            onUpdateGender = { vm.updateAvatarGender(it) },
                            onSignOut = onSignOut
                        )
                        AppTab.LOG -> WorkoutRegisterScreen(
                            selectedDate = selectedDate,
                            workouts = workouts,
                            isSaving = isSaving,
                            openEditorTrigger = workoutEditorTrigger,
                            onConsumeEditorTrigger = { workoutEditorTrigger = 0 },
                            onSelectDate = { vm.selectDate(it) },
                            onSaveWorkout = { id, date, title, focus, dur, cal, breaks, waterMl, effort, exs, notes, done ->
                                vm.saveWorkout(
                                    id, date, title, focus, dur, cal, breaks, waterMl, effort, exs, notes, done
                                )
                            },
                            onDeleteWorkout = { vm.deleteWorkout(it) }
                        )
                        AppTab.TRAIN -> TrainCalisthenicsScreen(
                            profile = profile,
                            masteredSteps = masteredSteps,
                            onToggleStep = { vm.toggleCalisthenicsStep(it) },
                            exerciseSuggestState = exerciseSuggestState,
                            onGenerateNewExercises = { focus, eq -> vm.generateNewExercises(focus, eq) },
                            onOpenDoodleChat = { initialPrompt ->
                                currentTab = AppTab.CHAT
                                if (initialPrompt.isNotBlank()) {
                                    vm.sendCoachMessage(initialPrompt, null)
                                }
                            },
                            onQuickLogSuggested = { exName, focus ->
                                vm.selectDate(todayKey)
                                vm.saveWorkout(
                                    existingId = null,
                                    date = todayKey,
                                    title = exName,
                                    focusArea = focus,
                                    durationMinutes = 30L,
                                    caloriesBurned = 220L,
                                    waterBreaksCount = 2L,
                                    waterDuringWorkoutMl = 400L,
                                    effortLevel = com.example.data.EffortLevel.MODERATE,
                                    exercises = listOf(
                                        com.example.data.ExerciseEntry(name = exName, sets = 3L, reps = 10L, weightKg = 0.0)
                                    ),
                                    notes = "Added from Exercise Library"
                                )
                            }
                        )
                        AppTab.FUEL -> FuelHubScreen(
                            selectedSection = fuelSection,
                            onSelectSection = { fuelSection = it },
                            profile = profile,
                            waterLogs = waterLogs,
                            savedDishes = savedDishes,
                            timerState = timerState,
                            aiPlanState = aiPlanState,
                            onLogWater = { ml, during, note -> vm.logWaterBreak(ml, during, note) },
                            onDeleteWaterLog = { vm.deleteWaterLog(it) },
                            onUpdateWaterGoal = { goal -> vm.updateGoals(dailyWaterGoalMl = goal) },
                            onSetTimerPreset = { vm.setTimerPreset(it) },
                            onToggleTimer = { vm.toggleTimer() },
                            onResetTimer = { vm.resetTimer() },
                            onGeneratePlan = { goal, diet, prot, water, hint ->
                                vm.generateAiDietPlan(goal, diet, prot, water, hint)
                            },
                            onSaveDish = { dish, tried -> vm.saveOrLogDish(dish, tried) },
                            onMarkTriedToday = { vm.markDishTriedToday(it) },
                            onDeleteDish = { vm.deleteDish(it) }
                        )
                        AppTab.CHAT -> CoachDoodleChatScreen(
                            messages = chatMessages,
                            isSending = isChatSending,
                            errorMessage = chatError,
                            onSendMessage = { text, bitmap -> vm.sendCoachMessage(text, bitmap) },
                            onBack = { currentTab = AppTab.RANK },
                            isEmbeddedTab = true
                        )
                    }
                }
            }
        }

        if (isExpanded) {
            Scaffold(
                containerColor = ObsidianBg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(containerColor = ObsidianSurface) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = OnVoltLime,
                                    selectedTextColor = VoltLime,
                                    indicatorColor = VoltLime,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                        screenContent()
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = ObsidianBg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(containerColor = ObsidianSurface) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnVoltLime,
                                    selectedTextColor = VoltLime,
                                    indicatorColor = VoltLime,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    screenContent()
                }
            }
        }
    }
}

private fun triggerHaptic(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(260L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(260L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(260L)
            }
        }
    }
}

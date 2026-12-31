package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateUtils
import com.example.data.EffortLevel
import com.example.data.ExerciseEntry
import com.example.data.FocusArea
import com.example.data.WorkoutLog
import com.example.data.calculateWorkoutXp
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.IronCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberProtein
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.OnVoltLime
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime

@Composable
fun WorkoutRegisterScreen(
    selectedDate: String,
    workouts: List<WorkoutLog>,
    isSaving: Boolean,
    openEditorTrigger: Int,
    onConsumeEditorTrigger: () -> Unit = {},
    onSelectDate: (String) -> Unit,
    onSaveWorkout: (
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
        onComplete: () -> Unit
    ) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val weekDates = remember { DateUtils.lastNDaysKeys(7) }
    val workoutDates = remember(workouts) { workouts.map { it.date }.toSet() }
    val dayWorkouts = remember(workouts, selectedDate) { workouts.filter { it.date == selectedDate } }

    var showEditor by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<WorkoutLog?>(null) }

    LaunchedEffect(openEditorTrigger) {
        if (openEditorTrigger > 0) {
            editingWorkout = null
            showEditor = true
            onConsumeEditorTrigger()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DAILY REGISTER",
                        style = MaterialTheme.typography.labelMedium,
                        color = VoltLime
                    )
                    Text(
                        text = "Workout Log",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Button(
                    onClick = {
                        editingWorkout = null
                        showEditor = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = OnVoltLime
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_workout_register_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Log Day", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // 7-Day Date Strip
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(weekDates) { key ->
                    val isSelected = key == selectedDate
                    val hasWorkout = workoutDates.contains(key)
                    Column(
                        modifier = Modifier
                            .width(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) VoltLime else ObsidianSurface)
                            .border(
                                width = 1.dp,
                                color = when {
                                    isSelected -> VoltLime
                                    hasWorkout -> VoltLime.copy(alpha = 0.45f)
                                    else -> ObsidianOutline
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectDate(key) }
                            .padding(vertical = 10.dp)
                            .testTag("date_chip_$key"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = DateUtils.formatDayOfWeekShort(key),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) OnVoltLime else TextSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = DateUtils.formatDayNumber(key),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) OnVoltLime else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        hasWorkout && isSelected -> OnVoltLime
                                        hasWorkout -> VoltLime
                                        else -> Color.Transparent
                                    }
                                )
                        )
                    }
                }
            }
        }

        // Selected Day Register Entries
        item {
            SectionHeader(
                title = DateUtils.formatDisplayDate(selectedDate),
                subtitle = if (dayWorkouts.isEmpty()) "No session logged for this date"
                else "${dayWorkouts.size} ${if (dayWorkouts.size == 1) "session" else "sessions"} • +${dayWorkouts.sumOf { it.xpAwarded }} XP"
            )
        }

        if (dayWorkouts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.FitnessCenter,
                    tint = VoltLime,
                    title = "Log today's training session",
                    subtitle = "Record exercises, sets, reps, duration, and water breaks to advance your rank."
                )
            }
        } else {
            items(dayWorkouts, key = { it.id }) { workout ->
                WorkoutEntryCard(
                    workout = workout,
                    onEdit = {
                        editingWorkout = workout
                        showEditor = true
                    },
                    onDelete = { onDeleteWorkout(workout.id) }
                )
            }
        }

        // Full History Section
        val pastWorkouts = workouts.filter { it.date != selectedDate }
        if (pastWorkouts.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                SectionHeader(
                    title = "Recent History",
                    subtitle = "${pastWorkouts.size} previous ${if (pastWorkouts.size == 1) "session" else "sessions"}"
                )
            }
            items(pastWorkouts, key = { "hist_${it.id}" }) { workout ->
                WorkoutEntryCard(
                    workout = workout,
                    showDateLabel = true,
                    onEdit = {
                        editingWorkout = workout
                        showEditor = true
                    },
                    onDelete = { onDeleteWorkout(workout.id) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showEditor) {
        WorkoutEditorSheet(
            initialDate = editingWorkout?.date ?: selectedDate,
            existing = editingWorkout,
            isSaving = isSaving,
            onDismiss = {
                showEditor = false
                editingWorkout = null
            },
            onSave = { existingId, date, title, focus, dur, cal, breaks, waterMl, effort, exList, notes ->
                onSaveWorkout(
                    existingId, date, title, focus, dur, cal, breaks, waterMl, effort, exList, notes
                ) {
                    showEditor = false
                    editingWorkout = null
                }
            }
        )
    }
}

@Composable
private fun WorkoutEntryCard(
    workout: WorkoutLog,
    showDateLabel: Boolean = false,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    IronCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workout_card_${workout.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = VoltLime.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = workout.focus.shortLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = VoltLime,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (showDateLabel) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = DateUtils.formatDisplayDate(workout.date),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "+${workout.xpAwarded} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberProtein
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = workout.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.cd_edit),
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MiniMeta(Icons.Rounded.Timer, "${workout.durationMinutes}m", VoltLime)
                MiniMeta(Icons.Rounded.LocalFireDepartment, "${workout.caloriesBurned} kcal", AmberProtein)
                MiniMeta(Icons.Rounded.WaterDrop, "${workout.waterBreaksCount} breaks (${workout.waterDuringWorkoutMl}ml)", HydroCyan)
            }

            if (workout.exercises.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurfaceHigh)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    workout.exercises.forEach { ex ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = ex.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            val weightStr = if (ex.weightKg > 0) " @ ${ex.weightKg.toInt()}kg" else ""
                            Text(
                                text = "${ex.sets} × ${ex.reps}$weightStr",
                                style = MaterialTheme.typography.labelSmall,
                                color = VoltLime
                            )
                        }
                    }
                }
            }

            if (workout.notes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = workout.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun MiniMeta(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WorkoutEditorSheet(
    initialDate: String,
    existing: WorkoutLog?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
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
        notes: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var focusArea by remember { mutableStateOf(existing?.focus ?: FocusArea.FULL_BODY) }
    var effort by remember { mutableStateOf(existing?.effort ?: EffortLevel.MODERATE) }
    var durationText by remember { mutableStateOf((existing?.durationMinutes ?: 45L).toString()) }
    var caloriesText by remember { mutableStateOf((existing?.caloriesBurned ?: 320L).toString()) }
    var waterBreaksText by remember { mutableStateOf((existing?.waterBreaksCount ?: 3L).toString()) }
    var waterMlText by remember { mutableStateOf((existing?.waterDuringWorkoutMl ?: 600L).toString()) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }

    val exercises = remember {
        mutableStateListOf<ExerciseEntry>().apply {
            if (existing != null && existing.exercises.isNotEmpty()) addAll(existing.exercises)
            else add(ExerciseEntry(name = "", sets = 3, reps = 10, weightKg = 0.0))
        }
    }

    val previewXp = calculateWorkoutXp(
        durationMinutes = durationText.toLongOrNull() ?: 45L,
        effort = effort,
        waterBreaksCount = waterBreaksText.toLongOrNull() ?: 0L,
        exerciseCount = exercises.count { it.name.isNotBlank() }
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (existing == null) "REGISTER WORKOUT" else "EDIT WORKOUT",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = DateUtils.formatDisplayDate(initialDate),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Surface(
                    color = VoltLime.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = VoltLime, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("+$previewXp XP", style = MaterialTheme.typography.labelLarge, color = VoltLime)
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(80) },
                label = { Text("Workout title (e.g. Push Day Strength)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("workout_title_input")
            )

            Text("Focus Area", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FocusArea.entries.forEach { area ->
                    FilterChip(
                        selected = focusArea == area,
                        onClick = { focusArea = area },
                        label = { Text(area.shortLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VoltLime,
                            selectedLabelColor = OnVoltLime
                        )
                    )
                }
            }

            Text("Effort Level", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EffortLevel.entries.forEach { level ->
                    FilterChip(
                        selected = effort == level,
                        onClick = { effort = level },
                        label = { Text(level.label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberProtein,
                            selectedLabelColor = ObsidianBg
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Minutes") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { caloriesText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Calories") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = waterBreaksText,
                    onValueChange = { waterBreaksText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Water breaks") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = waterMlText,
                    onValueChange = { waterMlText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Water (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Dynamic Exercise Register Rows
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Exercises Done", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                OutlinedButton(
                    onClick = {
                        if (exercises.size < 20) {
                            exercises.add(ExerciseEntry("", 3, 10, 0.0))
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Exercise")
                }
            }

            exercises.forEachIndexed { idx, ex ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceHigh)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = ex.name,
                            onValueChange = { exercises[idx] = ex.copy(name = it.take(60)) },
                            label = { Text("Exercise ${idx + 1}") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        if (exercises.size > 1) {
                            IconButton(onClick = { exercises.removeAt(idx) }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_delete),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = if (ex.sets > 0L) ex.sets.toString() else "",
                            onValueChange = {
                                val parsed = it.filter(Char::isDigit).take(2).toLongOrNull() ?: 0L
                                exercises[idx] = ex.copy(sets = parsed)
                            },
                            label = { Text("Sets") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = if (ex.reps > 0L) ex.reps.toString() else "",
                            onValueChange = {
                                val parsed = it.filter(Char::isDigit).take(3).toLongOrNull() ?: 0L
                                exercises[idx] = ex.copy(reps = parsed)
                            },
                            label = { Text("Reps") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = if (ex.weightKg > 0) ex.weightKg.toInt().toString() else "",
                            onValueChange = {
                                exercises[idx] = ex.copy(weightKg = it.filter(Char::isDigit).take(3).toDoubleOrNull() ?: 0.0)
                            },
                            label = { Text("kg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(600) },
                label = { Text("Session notes (optional)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val sanitizedExercises = exercises.map {
                        it.copy(
                            sets = it.sets.coerceIn(1L, 50L),
                            reps = it.reps.coerceIn(1L, 200L)
                        )
                    }
                    onSave(
                        existing?.id,
                        initialDate,
                        title,
                        focusArea,
                        (durationText.toLongOrNull() ?: 45L).coerceIn(1L, 480L),
                        (caloriesText.toLongOrNull() ?: 300L).coerceIn(0L, 5000L),
                        (waterBreaksText.toLongOrNull() ?: 2L).coerceIn(0L, 50L),
                        (waterMlText.toLongOrNull() ?: 500L).coerceIn(0L, 10000L),
                        effort,
                        sanitizedExercises,
                        notes
                    )
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = OnVoltLime
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_workout_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = OnVoltLime, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (existing == null) "Save Session (+$previewXp XP)" else "Update Session",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

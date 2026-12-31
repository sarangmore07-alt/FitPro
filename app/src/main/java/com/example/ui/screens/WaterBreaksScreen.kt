package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateUtils
import com.example.data.WaterLog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HydrationWaveTank
import com.example.ui.components.IronCard
import com.example.ui.components.RestTimerRing
import com.example.ui.components.SectionHeader
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.OnHydroCyan
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.WaterTimerState

@Composable
fun WaterBreaksScreen(
    dailyGoalMl: Long,
    waterLogs: List<WaterLog>,
    timerState: WaterTimerState,
    onLogWater: (amountMl: Long, duringWorkout: Boolean, note: String) -> Unit,
    onDeleteLog: (String) -> Unit,
    onUpdateGoal: (Long) -> Unit,
    onSetTimerPreset: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayKey = DateUtils.todayKey()
    val todayLogs = remember(waterLogs, todayKey) { waterLogs.filter { it.date == todayKey } }
    val todayTotalMl = remember(todayLogs) { todayLogs.sumOf { it.amountMl } }
    val todayBreaks = remember(todayLogs) { todayLogs.count { it.duringWorkout } }

    var duringWorkoutMode by remember { mutableStateOf(true) }
    var showGoalDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HYDRATION",
                        style = MaterialTheme.typography.labelMedium,
                        color = HydroCyan
                    )
                    Text(
                        text = "Water Breaks",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = { showGoalDialog = true },
                    modifier = Modifier.testTag("water_goal_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Adjust daily water goal",
                        tint = HydroCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Animated Liquid Wave Tank Card
        item {
            IronCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = HydroCyan.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HydrationWaveTank(
                        currentMl = todayTotalMl,
                        goalMl = dailyGoalMl
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianSurfaceHigh)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = HydroCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Tag as workout water break",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$todayBreaks ${if (todayBreaks == 1) "break" else "breaks"} logged today",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Switch(
                            checked = duringWorkoutMode,
                            onCheckedChange = { duringWorkoutMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnHydroCyan,
                                checkedTrackColor = HydroCyan
                            )
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(200L, 350L, 500L, 750L).forEach { ml ->
                            Surface(
                                color = HydroCyan.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, HydroCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        onLogWater(
                                            ml,
                                            duringWorkoutMode,
                                            if (duringWorkoutMode) "Set water break" else "Hydration check-in"
                                        )
                                    }
                                    .testTag("water_add_${ml}_button")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "+$ml",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = HydroCyan
                                    )
                                    Text(
                                        text = "ml",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Rest & Water Break Countdown Timer
        item {
            IronCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SectionHeader(
                        title = "Rest & Water Timer",
                        subtitle = "Interval pacing • ${timerState.completedCountSession} ${if (timerState.completedCountSession == 1) "break" else "breaks"} completed"
                    )
                    Spacer(Modifier.height(14.dp))
                    RestTimerRing(
                        remainingSeconds = timerState.remainingSeconds,
                        totalSeconds = timerState.durationSeconds,
                        isRunning = timerState.isRunning,
                        accentColor = HydroCyan
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(30 to "30s", 60 to "1m", 90 to "90s", 120 to "2m").forEach { (sec, label) ->
                            FilterChip(
                                selected = timerState.durationSeconds == sec,
                                onClick = { onSetTimerPreset(sec) },
                                label = { Text(label, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HydroCyan,
                                    selectedLabelColor = OnHydroCyan
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onToggleTimer,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HydroCyan,
                                contentColor = OnHydroCyan
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("water_timer_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (timerState.isRunning) "Pause Break" else "Start Break",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        OutlinedButton(
                            onClick = onResetTimer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("water_timer_reset_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer", modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Today's Water Break Log
        item {
            SectionHeader(
                title = "Today's Logs",
                subtitle = "${todayLogs.size} ${if (todayLogs.size == 1) "entry" else "entries"}"
            )
        }

        if (todayLogs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.LocalDrink,
                    tint = HydroCyan,
                    title = "No water breaks logged yet",
                    subtitle = "Tap one of the quick-add amounts above each time you hydrate during or after training."
                )
            }
        } else {
            items(todayLogs, key = { it.id }) { log ->
                IronCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(HydroCyan.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = HydroCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${log.amountMl} ml",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (log.duringWorkout) {
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        color = HydroCyan.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "WORKOUT BREAK",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = HydroCyan,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${log.note.ifBlank { "Hydration" }} • ${DateUtils.formatTime(log.loggedAtMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = { onDeleteLog(log.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete),
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showGoalDialog) {
        WaterGoalDialog(
            currentGoalMl = dailyGoalMl,
            onDismiss = { showGoalDialog = false },
            onSave = {
                onUpdateGoal(it)
                showGoalDialog = false
            }
        )
    }
}

@Composable
private fun WaterGoalDialog(
    currentGoalMl: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    var input by remember { mutableStateOf(currentGoalMl.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = { Text("Daily Water Goal (ml)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Set your daily hydration target (500–10000 ml).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter(Char::isDigit).take(5) },
                    label = { Text("Goal in ml") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave((input.toLongOrNull() ?: 3000L).coerceIn(500L, 10000L)) },
                colors = ButtonDefaults.buttonColors(containerColor = HydroCyan, contentColor = OnHydroCyan)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

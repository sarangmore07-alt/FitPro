package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CalisthenicsCatalog
import com.example.data.CalisthenicsSkill
import com.example.data.ExerciseSuggestion
import com.example.data.FocusArea
import com.example.data.UserProfile
import com.example.ui.components.AthleticChatDoodleBackdrop
import com.example.ui.components.CalisthenicsStickDiagram
import com.example.ui.components.IronCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberProtein
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.OnVoltLime
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime
import com.example.viewmodel.ExerciseSuggestState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainCalisthenicsScreen(
    profile: UserProfile,
    masteredSteps: Set<String>,
    onToggleStep: (String) -> Unit,
    exerciseSuggestState: ExerciseSuggestState,
    onGenerateNewExercises: (FocusArea, String) -> Unit,
    onOpenDoodleChat: (initialPrompt: String) -> Unit,
    onQuickLogSuggested: (String, FocusArea) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFocus by remember { mutableStateOf(FocusArea.FULL_BODY) }
    var selectedEquipment by remember { mutableStateOf("Bodyweight") }
    var expandedSkillId by remember { mutableStateOf<String?>("pushup") }

    val displayedSuggestions: List<ExerciseSuggestion> = remember(exerciseSuggestState, selectedFocus) {
        when (exerciseSuggestState) {
            is ExerciseSuggestState.Success -> exerciseSuggestState.items
            else -> CalisthenicsCatalog.starterExerciseSuggestions.filter {
                selectedFocus == FocusArea.FULL_BODY || it.focusArea == selectedFocus
            }.ifEmpty { CalisthenicsCatalog.starterExerciseSuggestions }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Text(
                text = "COACH & SKILLS",
                style = MaterialTheme.typography.labelMedium,
                color = VoltLime
            )
            Text(
                text = "Train & Calisthenics",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Athletic Doodle Chat Banner
        item {
            IronCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDoodleChat("") }
                    .testTag("open_doodle_chat_card"),
                borderColor = VoltLime.copy(alpha = 0.55f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(146.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    VoltLime.copy(alpha = 0.16f),
                                    HydroCyan.copy(alpha = 0.10f),
                                    ObsidianSurface
                                )
                            )
                        )
                ) {
                    AthleticChatDoodleBackdrop(modifier = Modifier.fillMaxSize())
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = VoltLime.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Gesture, contentDescription = null, tint = VoltLime, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("PERFORMANCE COACH", style = MaterialTheme.typography.labelSmall, color = VoltLime)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Form Review & Programming",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Open the Chat tab anytime for movement cues or sketch feedback.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(VoltLime),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = "Open Coach Chat",
                                tint = OnVoltLime,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // Discover New Exercises Section
        item {
            SectionHeader(
                title = "Try New Exercises",
                subtitle = "Fresh athlete moves tailored to your focus & equipment"
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FocusArea.entries.forEach { area ->
                    FilterChip(
                        selected = selectedFocus == area,
                        onClick = { selectedFocus = area },
                        label = { Text(area.shortLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VoltLime,
                            selectedLabelColor = OnVoltLime
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Bodyweight", "Dumbbells", "Full Gym").forEach { eq ->
                    FilterChip(
                        selected = selectedEquipment == eq,
                        onClick = { selectedEquipment = eq },
                        label = { Text(eq, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HydroCyan,
                            selectedLabelColor = ObsidianBg
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { onGenerateNewExercises(selectedFocus, selectedEquipment) },
                enabled = exerciseSuggestState !is ExerciseSuggestState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = OnVoltLime
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("suggest_new_exercises_button")
            ) {
                if (exerciseSuggestState is ExerciseSuggestState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = OnVoltLime, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Finding fresh athlete exercises...")
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Suggest New ${selectedFocus.shortLabel} Exercises",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
            if (exerciseSuggestState is ExerciseSuggestState.Error) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = exerciseSuggestState.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        items(displayedSuggestions) { ex ->
            ExerciseSuggestionCard(
                exercise = ex,
                onAddToWorkout = { onQuickLogSuggested(ex.name, ex.focusArea) },
                onAskCoach = {
                    onOpenDoodleChat("Teach me how to perform ${ex.name} (${ex.setsReps}) with clean form!")
                }
            )
        }

        // Calisthenics Foundations Academy
        item {
            Spacer(Modifier.height(6.dp))
            SectionHeader(
                title = "Calisthenics 101",
                subtitle = "Master the 6 bodyweight pillars step by step"
            )
        }

        items(CalisthenicsCatalog.foundations, key = { it.id }) { skill ->
            val isExpanded = expandedSkillId == skill.id
            CalisthenicsLessonCard(
                skill = skill,
                expanded = isExpanded,
                masteredSteps = masteredSteps,
                onToggleExpand = {
                    expandedSkillId = if (isExpanded) null else skill.id
                },
                onToggleStep = onToggleStep,
                onAskCoach = {
                    onOpenDoodleChat("Help me progress my ${skill.name} from beginner to clean strict reps.")
                }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ExerciseSuggestionCard(
    exercise: ExerciseSuggestion,
    onAddToWorkout: () -> Unit,
    onAskCoach: () -> Unit
) {
    IronCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = ObsidianOutline
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = VoltLime.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = exercise.focusArea.shortLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = VoltLime,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = exercise.difficulty,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberProtein
                    )
                }
                Text(
                    text = exercise.setsReps,
                    style = MaterialTheme.typography.labelLarge,
                    color = HydroCyan
                )
            }
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = exercise.whyTryIt,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianSurfaceHigh)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = VoltLime, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Cue: ${exercise.cue}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAskCoach,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Ask Coach", maxLines = 1)
                }
                Button(
                    onClick = onAddToWorkout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = OnVoltLime
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Quick Log", maxLines = 1, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun CalisthenicsLessonCard(
    skill: CalisthenicsSkill,
    expanded: Boolean,
    masteredSteps: Set<String>,
    onToggleExpand: () -> Unit,
    onToggleStep: (String) -> Unit,
    onAskCoach: () -> Unit
) {
    val accent = when (skill.id) {
        "pushup" -> VoltLime
        "pullup" -> HydroCyan
        "squat" -> AmberProtein
        "plank" -> SuccessGreen
        "dips" -> VoltLime
        else -> HydroCyan
    }

    IronCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (expanded) accent.copy(alpha = 0.6f) else ObsidianOutline
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CalisthenicsStickDiagram(
                    skillId = skill.id,
                    accentColor = accent,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = skill.name.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = skill.difficulty,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = skill.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${skill.targetMuscles} • Goal: ${skill.starterGoal}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse lesson" else "Expand lesson",
                    tint = TextSecondary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Progression Ladder (tap to check off)",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        skill.progressions.forEachIndexed { idx, step ->
                            val key = "${skill.id}_$idx"
                            val checked = masteredSteps.contains(key)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (checked) accent.copy(alpha = 0.14f) else ObsidianSurfaceHigh)
                                    .clickable { onToggleStep(key) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (checked) accent else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${idx + 1}. $step",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (checked) MaterialTheme.colorScheme.onSurface else TextSecondary
                                )
                            }
                        }
                    }

                    Text("Perfect Form Cues", style = MaterialTheme.typography.labelLarge, color = VoltLime)
                    skill.formCues.forEach { cue ->
                        Text("• $cue", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AmberProtein.copy(alpha = 0.12f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AmberProtein, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Avoid: ${skill.commonMistake}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberProtein
                        )
                    }

                    Text(
                        text = "Breathing: ${skill.breathingTip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = HydroCyan
                    )

                    OutlinedButton(
                        onClick = onAskCoach,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Ask Coach About ${skill.name}")
                    }
                }
            }
        }
    }
}

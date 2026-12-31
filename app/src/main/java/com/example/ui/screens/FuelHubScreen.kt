package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiDishSuggestion
import com.example.data.DietPreference
import com.example.data.FitnessGoal
import com.example.data.SavedDish
import com.example.data.UserProfile
import com.example.data.WaterLog
import com.example.ui.theme.AmberProtein
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAmberProtein
import com.example.ui.theme.OnHydroCyan
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AiPlanState
import com.example.viewmodel.WaterTimerState

enum class FuelSection(val label: String) {
    HYDRATION("Hydration"),
    NUTRITION("Nutrition")
}

@Composable
fun FuelHubScreen(
    selectedSection: FuelSection,
    onSelectSection: (FuelSection) -> Unit,
    profile: UserProfile,
    waterLogs: List<WaterLog>,
    savedDishes: List<SavedDish>,
    timerState: WaterTimerState,
    aiPlanState: AiPlanState,
    onLogWater: (amountMl: Long, duringWorkout: Boolean, note: String) -> Unit,
    onDeleteWaterLog: (String) -> Unit,
    onUpdateWaterGoal: (Long) -> Unit,
    onSetTimerPreset: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onGeneratePlan: (FitnessGoal, DietPreference, Long, Long, String) -> Unit,
    onSaveDish: (AiDishSuggestion, triedToday: Boolean) -> Unit,
    onMarkTriedToday: (SavedDish) -> Unit,
    onDeleteDish: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Segmented switcher between Hydration and Nutrition
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianOutline.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FuelSection.entries.forEach { section ->
                val selected = selectedSection == section
                val activeColor = if (section == FuelSection.HYDRATION) HydroCyan else AmberProtein
                val activeContent = if (section == FuelSection.HYDRATION) OnHydroCyan else OnAmberProtein
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) activeColor else Color.Transparent)
                        .clickable { onSelectSection(section) }
                        .testTag("fuel_tab_${section.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (section == FuelSection.HYDRATION) Icons.Rounded.WaterDrop else Icons.Rounded.LocalDining,
                        contentDescription = null,
                        tint = if (selected) activeContent else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = section.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) activeContent else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        AnimatedContent(
            targetState = selectedSection,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "fuel_section_swap",
            modifier = Modifier.weight(1f)
        ) { section ->
            when (section) {
                FuelSection.HYDRATION -> WaterBreaksScreen(
                    dailyGoalMl = profile.dailyWaterGoalMl,
                    waterLogs = waterLogs,
                    timerState = timerState,
                    onLogWater = onLogWater,
                    onDeleteLog = onDeleteWaterLog,
                    onUpdateGoal = onUpdateWaterGoal,
                    onSetTimerPreset = onSetTimerPreset,
                    onToggleTimer = onToggleTimer,
                    onResetTimer = onResetTimer
                )
                FuelSection.NUTRITION -> DietPlanScreen(
                    profile = profile,
                    savedDishes = savedDishes,
                    aiPlanState = aiPlanState,
                    onGeneratePlan = onGeneratePlan,
                    onSaveDish = onSaveDish,
                    onMarkTriedToday = onMarkTriedToday,
                    onDeleteDish = onDeleteDish
                )
            }
        }
    }
}

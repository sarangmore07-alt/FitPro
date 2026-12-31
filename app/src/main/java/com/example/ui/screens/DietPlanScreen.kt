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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AiDishSuggestion
import com.example.data.CuratedDishes
import com.example.data.DateUtils
import com.example.data.DietPreference
import com.example.data.FitnessGoal
import com.example.data.SavedDish
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.IronCard
import com.example.ui.components.MacroBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberProtein
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.OnAmberProtein
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime
import com.example.viewmodel.AiPlanState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DietPlanScreen(
    profile: UserProfile,
    savedDishes: List<SavedDish>,
    aiPlanState: AiPlanState,
    onGeneratePlan: (FitnessGoal, DietPreference, Long, Long, String) -> Unit,
    onSaveDish: (AiDishSuggestion, triedToday: Boolean) -> Unit,
    onMarkTriedToday: (SavedDish) -> Unit,
    onDeleteDish: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayKey = DateUtils.todayKey()
    val todayProteinG = remember(savedDishes, todayKey) {
        savedDishes.filter { it.dateConsumed == todayKey }.sumOf { it.proteinGrams }
    }
    var selectedGoal by remember(profile.fitnessGoal) { mutableStateOf(profile.goal) }
    var selectedDiet by remember(profile.dietPreference) { mutableStateOf(profile.diet) }
    var cuisineHint by remember { mutableStateOf("") }
    var inspectedDish by remember { mutableStateOf<AiDishSuggestion?>(null) }

    val tryNewPicks = remember(selectedDiet) { CuratedDishes.forPreference(selectedDiet) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Daily Protein Tracker
        item {
            Text(
                text = "PROTEIN FUEL",
                style = MaterialTheme.typography.labelMedium,
                color = AmberProtein
            )
            Text(
                text = "Diet & New Dishes",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(10.dp))
            IronCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = AmberProtein.copy(alpha = 0.45f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Today's Protein Intake",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$todayProteinG g of ${profile.dailyProteinGoalG} g target",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "${((todayProteinG.toFloat() / profile.dailyProteinGoalG.coerceAtLeast(1L)) * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AmberProtein
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (todayProteinG.toFloat() / profile.dailyProteinGoalG.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                        color = AmberProtein,
                        trackColor = ObsidianOutline,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50.dp))
                    )
                }
            }
        }

        // AI Diet Plan Generator Card
        item {
            IronCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = VoltLime.copy(alpha = 0.35f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(AmberProtein.copy(alpha = 0.12f), ObsidianSurface)
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = VoltLime, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "PERSONALIZED AI DIET PLAN",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = VoltLime
                        )
                    }
                    Text(
                        text = "Get a custom 4-meal high-protein plan tailored to today's workout with exciting new dishes to try.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FitnessGoal.entries.forEach { goal ->
                            FilterChip(
                                selected = selectedGoal == goal,
                                onClick = { selectedGoal = goal },
                                label = { Text(goal.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VoltLime,
                                    selectedLabelColor = ObsidianBg
                                )
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DietPreference.entries.forEach { pref ->
                            FilterChip(
                                selected = selectedDiet == pref,
                                onClick = { selectedDiet = pref },
                                label = { Text(pref.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberProtein,
                                    selectedLabelColor = OnAmberProtein
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = cuisineHint,
                        onValueChange = { cuisineHint = it.take(60) },
                        label = { Text("Try a cuisine or craving (optional)") },
                        placeholder = { Text("e.g. Spicy Indian, Korean, Mediterranean") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onGeneratePlan(
                                selectedGoal,
                                selectedDiet,
                                profile.dailyProteinGoalG,
                                profile.dailyWaterGoalMl,
                                cuisineHint
                            )
                        },
                        enabled = aiPlanState !is AiPlanState.Loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberProtein,
                            contentColor = OnAmberProtein
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("generate_ai_diet_button")
                    ) {
                        if (aiPlanState is AiPlanState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = OnAmberProtein,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Crafting high-protein dishes...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Generate Today's Diet Plan",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    when (aiPlanState) {
                        is AiPlanState.Error -> {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = aiPlanState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        is AiPlanState.Success -> {
                            val plan = aiPlanState.plan
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ObsidianSurfaceHigh)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = plan.planTitle.uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VoltLime
                                )
                                Text(
                                    text = "Total: ${plan.dailyProteinTotalG}g protein • ${plan.dailyCaloriesTotal} kcal",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AmberProtein
                                )
                                Text(
                                    text = "Challenge: ${plan.tryNewChallenge}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = HydroCyan, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = plan.hydrationTip,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = HydroCyan
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                plan.dishes.forEach { dish ->
                                    DishRowCard(
                                        dish = dish,
                                        onClick = { inspectedDish = dish },
                                        onLogToday = { onSaveDish(dish, true) }
                                    )
                                }
                            }
                        }
                        else -> {}
                    }
                }
            }
        }

        // Try New High-Protein Dishes Carousel
        item {
            SectionHeader(
                title = "High-Protein Picks",
                subtitle = "Rotating meals matched to ${selectedDiet.label}"
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(tryNewPicks) { dish ->
                    IronCard(
                        modifier = Modifier
                            .width(232.dp)
                            .clickable { inspectedDish = dish },
                        borderColor = AmberProtein.copy(alpha = 0.35f)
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
                                Surface(
                                    color = AmberProtein.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = dish.mealType.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberProtein,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "${dish.proteinGrams}g P",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = VoltLime
                                )
                            }
                            Text(
                                text = dish.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.height(40.dp)
                            )
                            Text(
                                text = dish.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${dish.prepMinutes}m • ${dish.calories} kcal", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved & Tried Dishes
        item {
            SectionHeader(
                title = "Your Dish Log",
                subtitle = "${savedDishes.size} saved ${if (savedDishes.size == 1) "dish" else "dishes"}"
            )
        }

        if (savedDishes.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.RestaurantMenu,
                    tint = AmberProtein,
                    title = "No dishes saved yet",
                    subtitle = "Tap any high-protein dish above or generate an AI diet plan to track what you try."
                )
            }
        } else {
            items(savedDishes, key = { it.id }) { dish ->
                val eatenToday = dish.dateConsumed == todayKey
                IronCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${dish.proteinGrams}g Protein",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberProtein
                                )
                                if (eatenToday) {
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "• EATEN TODAY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen
                                    )
                                }
                            }
                            Text(
                                text = dish.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${dish.meal.label} • ${dish.calories} kcal • ${dish.prepMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (!eatenToday) {
                            IconButton(onClick = { onMarkTriedToday(dish) }) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Mark eaten today",
                                    tint = VoltLime,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteDish(dish.id) }) {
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

    inspectedDish?.let { dish ->
        DishDetailSheet(
            dish = dish,
            onDismiss = { inspectedDish = null },
            onSave = {
                onSaveDish(dish, false)
                inspectedDish = null
            },
            onLogToday = {
                onSaveDish(dish, true)
                inspectedDish = null
            }
        )
    }
}

@Composable
private fun DishRowCard(
    dish: AiDishSuggestion,
    onClick: () -> Unit,
    onLogToday: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianOutline.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${dish.mealType.label.uppercase()} • ${dish.proteinGrams}g P • ${dish.calories} kcal",
                style = MaterialTheme.typography.labelSmall,
                color = AmberProtein
            )
            Text(
                text = dish.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onLogToday) {
            Icon(
                imageVector = Icons.Rounded.LocalDining,
                contentDescription = "Log eaten today",
                tint = VoltLime,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DishDetailSheet(
    dish: AiDishSuggestion,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onLogToday: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = AmberProtein.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(
                    text = "${dish.mealType.label.uppercase()} • ${dish.tag}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberProtein,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Text(
                text = dish.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = dish.description,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroBadge("PROTEIN", "${dish.proteinGrams}g", AmberProtein, Modifier.weight(1f))
                MacroBadge("CARBS", "${dish.carbsGrams}g", HydroCyan, Modifier.weight(1f))
                MacroBadge("FAT", "${dish.fatGrams}g", VoltLime, Modifier.weight(1f))
                MacroBadge("KCAL", "${dish.calories}", TextSecondary, Modifier.weight(1f))
            }

            Text("Ingredients", style = MaterialTheme.typography.titleMedium, color = VoltLime)
            dish.ingredients.forEach { ing ->
                Text("• $ing", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }

            Text("Steps (${dish.prepMinutes} min)", style = MaterialTheme.typography.titleMedium, color = AmberProtein)
            dish.steps.forEachIndexed { idx, step ->
                Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSave,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Dish")
                }
                Button(
                    onClick = onLogToday,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberProtein,
                        contentColor = OnAmberProtein
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Log Meal")
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.AvatarGender
import com.example.data.RankTier
import com.example.data.UserProfile
import com.example.ui.components.AthleteIdPill
import com.example.ui.components.CircularStatRing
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

@Composable
fun HomeRankScreen(
    profile: UserProfile,
    todayWorkoutDone: Boolean,
    todayWaterMl: Long,
    todayProteinG: Long,
    onQuickLogWorkout: () -> Unit,
    onQuickAddWater: (Long) -> Unit,
    onOpenDiet: () -> Unit,
    onOpenWater: () -> Unit,
    onCopiedAthleteId: () -> Unit,
    onUpdateGender: (AvatarGender) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val currentTier = profile.tier
    val selectedGender = profile.gender
    var previewTier by remember(currentTier) { mutableStateOf(currentTier) }
    val isUnlocked = previewTier.ordinal <= currentTier.ordinal

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: Greeting + Athlete ID + Sign Out
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val headerContext = LocalContext.current
                        val badgeRequest = remember(headerContext) {
                            ImageRequest.Builder(headerContext)
                                .data(R.drawable.fitpro_logo_1798685745691)
                                .size(96, 96)
                                .crossfade(true)
                                .build()
                        }
                        val badgePreviewPainter = if (LocalInspectionMode.current) {
                            painterResource(id = R.drawable.fitpro_logo_1798685745691)
                        } else null
                        AsyncImage(
                            model = badgeRequest,
                            contentDescription = stringResource(R.string.app_name),
                            placeholder = badgePreviewPainter,
                            error = badgePreviewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(0.75.dp, VoltLime.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        )
                        Text(
                            text = "FITPRO",
                            style = MaterialTheme.typography.labelMedium,
                            color = VoltLime
                        )
                    }
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.cd_sign_out),
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AthleteIdPill(
                    athleteId = profile.athleteId.ifBlank { "FP-SYNC" },
                    accentColor = currentTier.color,
                    onCopy = {
                        clipboard.setText(AnnotatedString(profile.athleteId))
                        onCopiedAthleteId()
                    }
                )
                Surface(
                    color = AmberProtein.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.border(
                        1.dp,
                        AmberProtein.copy(alpha = 0.4f),
                        RoundedCornerShape(50.dp)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = AmberProtein,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${profile.currentStreak}d Streak",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberProtein
                        )
                    }
                }
            }
        }

        // Hero 3D Muscular Character Stage
        item {
            IronCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = previewTier.color.copy(alpha = 0.55f),
                backgroundColor = ObsidianSurface
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    previewTier.color.copy(alpha = 0.24f),
                                    ObsidianSurface,
                                    ObsidianBg
                                ),
                                radius = 720f
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top rank badge & lock/active state
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = previewTier.color.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier.border(
                                    1.dp,
                                    previewTier.color.copy(alpha = 0.6f),
                                    RoundedCornerShape(50.dp)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Rounded.Bolt else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = previewTier.color,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "${previewTier.titleBadge} • ${previewTier.displayName.uppercase()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = previewTier.color
                                    )
                                }
                            }
                            Text(
                                text = "${profile.xp} XP",
                                style = MaterialTheme.typography.titleLarge,
                                color = VoltLime
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        // Boy (Male) / Girl (Female) Character Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianBg.copy(alpha = 0.72f))
                                .border(1.dp, ObsidianOutline.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AvatarGender.entries.forEach { option ->
                                val active = selectedGender == option
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) previewTier.color else Color.Transparent)
                                        .clickable {
                                            if (option != selectedGender) onUpdateGender(option)
                                        }
                                        .testTag("home_gender_${option.name.lowercase()}"),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (option == AvatarGender.MALE) Icons.Rounded.Male else Icons.Rounded.Female,
                                        contentDescription = null,
                                        tint = if (active) ObsidianBg else TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = option.badgeLabel,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (active) ObsidianBg else TextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // 3D Character Portrait with Canvas Aura Ring
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.84f)
                                .aspectRatio(3f / 3.45f)
                                .clip(RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            previewTier.color.copy(alpha = 0.28f),
                                            Color.Transparent
                                        )
                                    ),
                                    radius = size.minDimension * 0.56f,
                                    center = Offset(size.width / 2f, size.height * 0.48f)
                                )
                                drawArc(
                                    color = previewTier.color.copy(alpha = 0.35f),
                                    startAngle = 160f,
                                    sweepAngle = 220f,
                                    useCenter = false,
                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }

                            AnimatedContent(
                                targetState = previewTier to selectedGender,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "rank_character_swap"
                            ) { (tier, gender) ->
                                val avatarRes = tier.avatarResFor(gender)
                                val previewPainter = if (LocalInspectionMode.current) {
                                    painterResource(avatarRes)
                                } else null
                                val context = LocalContext.current
                                val heroRequest = remember(context, avatarRes) {
                                    ImageRequest.Builder(context)
                                        .data(avatarRes)
                                        .size(640, 857)
                                        .crossfade(true)
                                        .build()
                                }
                                Box(modifier = Modifier.fillMaxSize()) {
                                    AsyncImage(
                                        model = heroRequest,
                                        contentDescription = stringResource(R.string.cd_rank_character),
                                        placeholder = previewPainter,
                                        error = previewPainter,
                                        contentScale = ContentScale.Crop,
                                        alignment = Alignment.TopCenter,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (tier.metallicOverlayAlpha > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            tier.color.copy(alpha = tier.metallicOverlayAlpha * 0.45f),
                                                            Color.Transparent,
                                                            tier.color.copy(alpha = tier.metallicOverlayAlpha * 0.35f)
                                                        )
                                                    )
                                                )
                                        )
                                    }
                                    // Bottom vignette blend
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(78.dp)
                                            .align(Alignment.BottomCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.92f))
                                                )
                                            )
                                    )
                                }
                            }

                            if (!isUnlocked) {
                                Surface(
                                    color = ObsidianBg.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(50.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 14.dp)
                                        .border(1.dp, previewTier.color.copy(alpha = 0.6f), RoundedCornerShape(50.dp))
                                ) {
                                    Text(
                                        text = "Unlocks at ${previewTier.minXp} XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = previewTier.color,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = previewTier.perksSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 2
                        )

                        Spacer(Modifier.height(12.dp))

                        // XP Progress to next rank
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (currentTier == RankTier.APEX) "Peak Rank Achieved"
                                    else "Next: ${RankTier.entries[currentTier.ordinal + 1].displayName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (currentTier == RankTier.APEX) "MAX TIER"
                                    else "${profile.xpToNextRank} XP to evolve",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VoltLime
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { profile.progressToNextRank },
                                color = currentTier.color,
                                trackColor = ObsidianOutline,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50.dp))
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        Button(
                            onClick = onQuickLogWorkout,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VoltLime,
                                contentColor = OnVoltLime
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("home_log_workout_button")
                        ) {
                            Icon(
                                imageVector = if (todayWorkoutDone) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (todayWorkoutDone) "Log Another Session" else "Log Today's Workout",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // Rank Evolution Ladder
        item {
            SectionHeader(
                title = "Progression Tiers",
                subtitle = "Tap any tier to preview athlete conditioning"
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(RankTier.entries) { tier ->
                    val unlocked = tier.ordinal <= currentTier.ordinal
                    val selected = tier == previewTier
                    RankTierMiniCard(
                        tier = tier,
                        gender = selectedGender,
                        unlocked = unlocked,
                        selected = selected,
                        onClick = { previewTier = tier }
                    )
                }
            }
        }

        // Today's Summary Trifecta
        item {
            SectionHeader(
                title = "Today's Snapshot",
                subtitle = "Consistency across training, water & protein builds rank faster"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IronCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenWater)
                        .testTag("home_water_summary_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularStatRing(
                            progress = todayWaterMl.toFloat() / profile.dailyWaterGoalMl.coerceAtLeast(1L),
                            color = HydroCyan,
                            valueText = "${(todayWaterMl / 100) / 10.0}L",
                            labelText = "WATER",
                            ringSize = 78.dp,
                            strokeWidth = 7.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Goal ${profile.dailyWaterGoalMl}ml",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                IronCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenDiet)
                        .testTag("home_protein_summary_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularStatRing(
                            progress = todayProteinG.toFloat() / profile.dailyProteinGoalG.coerceAtLeast(1L),
                            color = AmberProtein,
                            valueText = "${todayProteinG}g",
                            labelText = "PROTEIN",
                            ringSize = 78.dp,
                            strokeWidth = 7.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Goal ${profile.dailyProteinGoalG}g",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                IronCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularStatRing(
                            progress = if (todayWorkoutDone) 1f else 0.1f,
                            color = if (todayWorkoutDone) SuccessGreen else VoltLime,
                            valueText = "${profile.totalWorkouts}",
                            labelText = "SESSIONS",
                            ringSize = 78.dp,
                            strokeWidth = 7.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (todayWorkoutDone) "Done today" else "Log today",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (todayWorkoutDone) SuccessGreen else TextSecondary
                        )
                    }
                }
            }
        }

        // Quick Actions Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = HydroCyan.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, HydroCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .clickable { onQuickAddWater(250L) }
                        .testTag("home_quick_water_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = HydroCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "+250ml Water",
                            style = MaterialTheme.typography.labelLarge,
                            color = HydroCyan
                        )
                    }
                }

                Surface(
                    color = AmberProtein.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, AmberProtein.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenDiet)
                        .testTag("home_new_dish_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalDining,
                            contentDescription = null,
                            tint = AmberProtein,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Nutrition",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberProtein,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Lifetime stats footer
        item {
            IronCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LifetimeStat("BEST STREAK", "${profile.longestStreak}d", AmberProtein)
                    LifetimeStat("LIFETIME WATER", "${profile.totalWaterMl / 1000}L", HydroCyan)
                    LifetimeStat("WORKOUTS", "${profile.totalWorkouts}", VoltLime)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LifetimeStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun RankTierMiniCard(
    tier: RankTier,
    gender: AvatarGender,
    unlocked: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val avatarRes = tier.avatarResFor(gender)
    val thumbRequest = remember(context, avatarRes) {
        ImageRequest.Builder(context)
            .data(avatarRes)
            .size(192, 192)
            .crossfade(true)
            .build()
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(avatarRes) else null
    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) ObsidianSurfaceHigh else ObsidianSurface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) tier.color else ObsidianOutline.copy(alpha = 0.7f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("rank_tier_${tier.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianBg)
        ) {
            AsyncImage(
                model = thumbRequest,
                contentDescription = tier.displayName,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
            if (tier.metallicOverlayAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(tier.color.copy(alpha = tier.metallicOverlayAlpha))
                )
            }
            if (!unlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg.copy(alpha = 0.58f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = tier.color,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = tier.displayName.substringBefore(" "),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) tier.color else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Text(
            text = "${tier.minXp} XP",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

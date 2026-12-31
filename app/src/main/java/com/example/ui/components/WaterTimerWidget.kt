package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.HydroCyanDark
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun HydrationWaveTank(
    currentMl: Long,
    goalMl: Long,
    modifier: Modifier = Modifier,
    tankSize: Dp = 200.dp
) {
    val fraction = (currentMl.toFloat() / goalMl.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 90f),
        label = "water_fill"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "wave_phase")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_shift"
    )

    Box(
        modifier = modifier.size(tankSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = (size.minDimension / 2f) - 10.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)

            // Base circle
            drawCircle(
                color = ObsidianSurfaceHigh,
                radius = radius,
                center = center
            )

            // Clipped wave fill
            val clipCircle = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        center.x - radius,
                        center.y - radius,
                        center.x + radius,
                        center.y + radius
                    )
                )
            }
            clipPath(clipCircle) {
                val waterTopY = center.y + radius - (radius * 2f * animatedFill)
                val amp = if (animatedFill in 0.02f..0.98f) 9.dp.toPx() else 2.dp.toPx()

                // Back wave
                val backPath = Path().apply {
                    moveTo(center.x - radius, center.y + radius)
                    val steps = 40
                    for (i in 0..steps) {
                        val x = center.x - radius + (2f * radius * i / steps)
                        val y = waterTopY + sin((i.toFloat() / steps) * 2f * PI + phase + 1.2f).toFloat() * amp
                        lineTo(x, y)
                    }
                    lineTo(center.x + radius, center.y + radius)
                    close()
                }
                drawPath(backPath, color = HydroCyanDark.copy(alpha = 0.45f))

                // Front wave
                val frontPath = Path().apply {
                    moveTo(center.x - radius, center.y + radius)
                    val steps = 40
                    for (i in 0..steps) {
                        val x = center.x - radius + (2f * radius * i / steps)
                        val y = waterTopY + sin((i.toFloat() / steps) * 2f * PI + phase).toFloat() * amp
                        lineTo(x, y)
                    }
                    lineTo(center.x + radius, center.y + radius)
                    close()
                }
                drawPath(
                    frontPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            HydroCyan.copy(alpha = 0.72f),
                            HydroCyanDark.copy(alpha = 0.85f)
                        ),
                        startY = waterTopY,
                        endY = center.y + radius
                    )
                )
            }

            // Outer ring
            drawCircle(
                color = ObsidianOutline,
                radius = radius + 6.dp.toPx(),
                center = center,
                style = Stroke(width = 4.dp.toPx())
            )
            drawArc(
                color = HydroCyan,
                startAngle = -90f,
                sweepAngle = 360f * animatedFill,
                useCenter = false,
                topLeft = Offset(
                    center.x - radius - 6.dp.toPx(),
                    center.y - radius - 6.dp.toPx()
                ),
                size = Size((radius + 6.dp.toPx()) * 2f, (radius + 6.dp.toPx()) * 2f),
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${currentMl}ml",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Text(
                text = "of ${goalMl}ml • ${(fraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
fun RestTimerRing(
    remainingSeconds: Int,
    totalSeconds: Int,
    isRunning: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    ringSize: Dp = 156.dp
) {
    val fraction = (remainingSeconds.toFloat() / totalSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 300),
        label = "timer_ring"
    )
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timeLabel = "%d:%02d".format(mins, secs)

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = ObsidianOutline.copy(alpha = 0.65f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = if (isRunning) accentColor else accentColor.copy(alpha = 0.65f),
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (isRunning) "RESTING" else "BREAK READY",
                style = MaterialTheme.typography.labelSmall,
                color = if (isRunning) accentColor else TextSecondary
            )
        }
    }
}

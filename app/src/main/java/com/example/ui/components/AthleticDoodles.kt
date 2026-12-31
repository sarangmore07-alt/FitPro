package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberProtein
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime

data class DoodleStroke(
    val color: Color,
    val points: List<Offset>,
    val strokeWidthPx: Float = 7f
)

/**
 * Subtle hand-drawn gym chalk doodles rendered behind the chat or header for an authentic athletic vibe.
 */
@Composable
fun AthleticChatDoodleBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val chalkVolt = VoltLime.copy(alpha = 0.08f)
        val chalkCyan = HydroCyan.copy(alpha = 0.07f)
        val chalkWhite = TextPrimary.copy(alpha = 0.055f)
        val chalkAmber = AmberProtein.copy(alpha = 0.07f)

        val w = size.width
        val h = size.height

        // Subtle architectural grid lines & minimal technical markers
        val lineCol = TextPrimary.copy(alpha = 0.03f)
        val accentCol = VoltLime.copy(alpha = 0.045f)
        val gridStep = 64.dp.toPx()
        var gx = gridStep
        while (gx < w) {
            drawLine(lineCol, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            gx += gridStep
        }
        var gy = gridStep
        while (gy < h) {
            drawLine(lineCol, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            gy += gridStep
        }

        // Minimal barbell schematic (top-right)
        val bx = w * 0.78f
        val by = h * 0.16f
        drawLine(accentCol, Offset(bx - 42f, by), Offset(bx + 42f, by), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(accentCol, Offset(bx - 28f, by - 16f), Offset(bx - 28f, by + 16f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(accentCol, Offset(bx + 28f, by - 16f), Offset(bx + 28f, by + 16f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(accentCol, Offset(bx - 39f, by - 10f), Offset(bx - 39f, by + 10f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(accentCol, Offset(bx + 39f, by - 10f), Offset(bx + 39f, by + 10f), strokeWidth = 4f, cap = StrokeCap.Round)

        // Minimal biomechanical crosshair nodes
        val nodes = listOf(
            Offset(w * 0.18f, h * 0.28f),
            Offset(w * 0.82f, h * 0.68f),
        )
        nodes.forEach { p ->
            drawCircle(HydroCyan.copy(alpha = 0.045f), radius = 14f, center = p, style = Stroke(width = 1.5f))
            drawLine(lineCol, Offset(p.x - 20f, p.y), Offset(p.x + 20f, p.y), strokeWidth = 1.5f)
            drawLine(lineCol, Offset(p.x, p.y - 20f), Offset(p.x, p.y + 20f), strokeWidth = 1.5f)
        }
    }
}

/**
 * Interactive finger-draw chalkboard doodle canvas used inside Coach Chat.
 */
@Composable
fun InteractiveDoodlePad(
    strokes: List<DoodleStroke>,
    selectedColor: Color,
    onSelectColor: (Color) -> Unit,
    onStrokeAdded: (DoodleStroke) -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    onSizeChanged: (Int, Int) -> Unit,
    activePoints: List<Offset>,
    onDragStart: (Offset) -> Unit,
    onDragUpdate: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = listOf(VoltLime, HydroCyan, AmberProtein, TextPrimary)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0E141E))
            .border(1.dp, ObsidianOutline, RoundedCornerShape(18.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "FORM SKETCH PAD",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                palette.forEach { col ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectColor(col) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (selectedColor == col) 22.dp else 16.dp)
                                .clip(CircleShape)
                                .background(col)
                                .border(
                                    width = if (selectedColor == col) 2.dp else 0.dp,
                                    color = Color.White,
                                    shape = CircleShape
                                )
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onUndo, enabled = strokes.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Undo stroke",
                        tint = if (strokes.isNotEmpty()) TextPrimary else TextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onClear, enabled = strokes.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear doodle",
                        tint = if (strokes.isNotEmpty()) AmberProtein else TextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A0F16))
                .border(1.dp, ObsidianOutline.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { onSizeChanged(it.width, it.height) }
                    .pointerInput(selectedColor) {
                        detectDragGestures(
                            onDragStart = { offset -> onDragStart(offset) },
                            onDrag = { change, _ ->
                                change.consume()
                                onDragUpdate(change.position)
                            },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() }
                        )
                    }
            ) {
                // Subtle dot grid
                val step = 28.dp.toPx()
                var gx = step
                while (gx < size.width) {
                    var gy = step
                    while (gy < size.height) {
                        drawCircle(TextPrimary.copy(alpha = 0.06f), radius = 1.5f, center = Offset(gx, gy))
                        gy += step
                    }
                    gx += step
                }

                // Committed strokes
                strokes.forEach { stroke ->
                    drawStrokePath(stroke.points, stroke.color, stroke.strokeWidthPx)
                }
                // Live stroke
                if (activePoints.isNotEmpty()) {
                    drawStrokePath(activePoints, selectedColor, 7f)
                }
            }

            if (strokes.isEmpty() && activePoints.isEmpty()) {
                Text(
                    text = "Sketch a movement angle or posture note to attach to your message",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStrokePath(
    points: List<Offset>,
    color: Color,
    width: Float
) {
    if (points.size == 1) {
        drawCircle(color = color, radius = width / 2f, center = points.first())
        return
    }
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val mid = Offset((prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
            quadraticTo(prev.x, prev.y, mid.x, mid.y)
        }
        lineTo(points.last().x, points.last().y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/**
 * Hand-drawn chalk stick-figure diagrams illustrating basic calisthenics form!
 */
@Composable
fun CalisthenicsStickDiagram(
    skillId: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0F16))
            .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
    ) {
        val w = size.width
        val h = size.height
        val line = accentColor
        val floor = TextSecondary.copy(alpha = 0.35f)
        val sw = 4.5f

        when (skillId) {
            "pushup" -> {
                // Ground line
                drawLine(floor, Offset(w * 0.1f, h * 0.78f), Offset(w * 0.9f, h * 0.78f), 3f, cap = StrokeCap.Round)
                // Plank body
                drawLine(line, Offset(w * 0.2f, h * 0.76f), Offset(w * 0.72f, h * 0.48f), sw, cap = StrokeCap.Round)
                // Head
                drawCircle(line, radius = h * 0.08f, center = Offset(w * 0.79f, h * 0.42f), style = Stroke(sw))
                // Arms straight down
                drawLine(line, Offset(w * 0.68f, h * 0.50f), Offset(w * 0.70f, h * 0.77f), sw, cap = StrokeCap.Round)
                // Up/down cue arrow
                drawLine(AmberProtein, Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.46f), 3f, cap = StrokeCap.Round)
            }
            "pullup" -> {
                // Pull-up bar
                drawLine(floor, Offset(w * 0.18f, h * 0.22f), Offset(w * 0.82f, h * 0.22f), 5f, cap = StrokeCap.Round)
                // Head near bar
                drawCircle(line, radius = h * 0.08f, center = Offset(w * 0.5f, h * 0.38f), style = Stroke(sw))
                // Arms gripping bar
                drawLine(line, Offset(w * 0.34f, h * 0.22f), Offset(w * 0.41f, h * 0.44f), sw, cap = StrokeCap.Round)
                drawLine(line, Offset(w * 0.66f, h * 0.22f), Offset(w * 0.59f, h * 0.44f), sw, cap = StrokeCap.Round)
                drawLine(line, Offset(w * 0.41f, h * 0.44f), Offset(w * 0.59f, h * 0.44f), sw, cap = StrokeCap.Round)
                // Torso & legs
                drawLine(line, Offset(w * 0.5f, h * 0.44f), Offset(w * 0.5f, h * 0.66f), sw, cap = StrokeCap.Round)
                drawLine(line, Offset(w * 0.5f, h * 0.66f), Offset(w * 0.43f, h * 0.86f), sw, cap = StrokeCap.Round)
                drawLine(line, Offset(w * 0.5f, h * 0.66f), Offset(w * 0.57f, h * 0.86f), sw, cap = StrokeCap.Round)
            }
            "squat" -> {
                drawLine(floor, Offset(w * 0.12f, h * 0.84f), Offset(w * 0.88f, h * 0.84f), 3f, cap = StrokeCap.Round)
                // Head
                drawCircle(line, radius = h * 0.08f, center = Offset(w * 0.46f, h * 0.28f), style = Stroke(sw))
                // Torso angled forward slightly
                drawLine(line, Offset(w * 0.44f, h * 0.36f), Offset(w * 0.36f, h * 0.60f), sw, cap = StrokeCap.Round)
                // Arms out front for balance
                drawLine(line, Offset(w * 0.43f, h * 0.42f), Offset(w * 0.68f, h * 0.42f), sw, cap = StrokeCap.Round)
                // Thigh parallel & shin vertical
                drawLine(line, Offset(w * 0.36f, h * 0.60f), Offset(w * 0.60f, h * 0.62f), sw, cap = StrokeCap.Round)
                drawLine(line, Offset(w * 0.60f, h * 0.62f), Offset(w * 0.58f, h * 0.84f), sw, cap = StrokeCap.Round)
            }
            "plank" -> {
                drawLine(floor, Offset(w * 0.1f, h * 0.76f), Offset(w * 0.9f, h * 0.76f), 3f, cap = StrokeCap.Round)
                // Straight line heels to shoulders
                drawLine(line, Offset(w * 0.18f, h * 0.74f), Offset(w * 0.72f, h * 0.56f), sw, cap = StrokeCap.Round)
                drawCircle(line, radius = h * 0.08f, center = Offset(w * 0.80f, h * 0.53f), style = Stroke(sw))
                // Forearm brace
                drawLine(line, Offset(w * 0.70f, h * 0.57f), Offset(w * 0.68f, h * 0.75f), sw, cap = StrokeCap.Round)
                drawLine(line, Offset(w * 0.68f, h * 0.75f), Offset(w * 0.80f, h * 0.75f), sw, cap = StrokeCap.Round)
                // Core tension bracket
                drawLine(HydroCyan, Offset(w * 0.38f, h * 0.45f), Offset(w * 0.55f, h * 0.40f), 3f, cap = StrokeCap.Round)
            }
            "dips" -> {
                // Parallel bars
                drawLine(floor, Offset(w * 0.2f, h * 0.58f), Offset(w * 0.8f, h * 0.58f), 4f, cap = StrokeCap.Round)
                drawCircle(line, radius = h * 0.08f, center = Offset(w * 0.50f, h * 0.24f), style = Stroke(sw))
                // Arms straight locked on bar
                drawLine(line, Offset(w * 0.42f, h * 0.36f), Offset(w * 0.38f, h * 0.58f), sw, cap = StrokeCap.Round)
                drawLine(line, Offset(w * 0.58f, h * 0.36f), Offset(w * 0.62f, h * 0.58f), sw, cap = StrokeCap.Round)
                drawLine(line, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.48f, h * 0.62f), sw, cap = StrokeCap.Round)
                drawLine(line, Offset(w * 0.48f, h * 0.62f), Offset(w * 0.44f, h * 0.82f), sw, cap = StrokeCap.Round)
                drawLine(line, Offset(w * 0.48f, h * 0.62f), Offset(w * 0.56f, h * 0.82f), sw, cap = StrokeCap.Round)
            }
            else -> {
                // L-Sit
                drawLine(floor, Offset(w * 0.14f, h * 0.78f), Offset(w * 0.86f, h * 0.78f), 3f, cap = StrokeCap.Round)
                drawCircle(line, radius = h * 0.08f, center = Offset(w * 0.36f, h * 0.28f), style = Stroke(sw))
                drawLine(line, Offset(w * 0.36f, h * 0.36f), Offset(w * 0.36f, h * 0.58f), sw, cap = StrokeCap.Round)
                // Arms straight down lifting body
                drawLine(line, Offset(w * 0.36f, h * 0.44f), Offset(w * 0.44f, h * 0.77f), sw, cap = StrokeCap.Round)
                // Legs straight out at 90 degrees
                drawLine(line, Offset(w * 0.36f, h * 0.58f), Offset(w * 0.78f, h * 0.58f), sw, cap = StrokeCap.Round)
            }
        }
    }
}

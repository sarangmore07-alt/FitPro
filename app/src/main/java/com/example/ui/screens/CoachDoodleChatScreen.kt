package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CoachChatMessage
import com.example.ui.components.AthleticChatDoodleBackdrop
import com.example.ui.components.DoodleStroke
import com.example.ui.components.InteractiveDoodlePad
import com.example.ui.theme.AmberProtein
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.OnVoltLime
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime

@Composable
fun CoachDoodleChatScreen(
    messages: List<CoachChatMessage>,
    isSending: Boolean,
    errorMessage: String?,
    onSendMessage: (String, Bitmap?) -> Unit,
    onBack: () -> Unit,
    isEmbeddedTab: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (!isEmbeddedTab) {
        BackHandler(onBack = onBack)
    }

    var inputText by remember { mutableStateOf("") }
    var showDoodlePad by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableStateOf(VoltLime) }
    val strokes = remember { mutableStateListOf<DoodleStroke>() }
    val activePoints = remember { mutableStateListOf<Offset>() }
    var padWidth by remember { mutableIntStateOf(600) }
    var padHeight by remember { mutableIntStateOf(300) }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val quickPrompts = listOf(
        "Suggest 2 chest exercises",
        "First pull-up progression",
        "5-minute core finisher",
        "Hydration break timing"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .then(
                if (isEmbeddedTab) Modifier else Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
            )
            .imePadding()
    ) {
        // Subtle technical athletic backdrop
        AthleticChatDoodleBackdrop(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianSurface.copy(alpha = 0.94f))
                    .border(width = 0.5.dp, color = ObsidianOutline)
                    .padding(horizontal = if (isEmbeddedTab) 16.dp else 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isEmbeddedTab) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(VoltLime),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = OnVoltLime,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PERFORMANCE COACH",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Form • Calisthenics • Programming",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = { showDoodlePad = !showDoodlePad },
                    modifier = Modifier.testTag("toggle_doodle_pad_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Gesture,
                        contentDescription = "Toggle form sketch pad",
                        tint = if (showDoodlePad || strokes.isNotEmpty()) VoltLime else TextSecondary
                    )
                }
            }

            // Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(msg)
                }
                if (errorMessage != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Quick chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickPrompts) { prompt ->
                    Surface(
                        color = ObsidianSurfaceHigh.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .border(1.dp, ObsidianOutline, RoundedCornerShape(50.dp))
                            .clickable(enabled = !isSending) {
                                onSendMessage(prompt, null)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Expandable Chalk Doodle Pad
            AnimatedVisibility(visible = showDoodlePad) {
                InteractiveDoodlePad(
                    strokes = strokes,
                    selectedColor = selectedColor,
                    onSelectColor = { selectedColor = it },
                    onStrokeAdded = { strokes.add(it) },
                    onUndo = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    onClear = {
                        strokes.clear()
                        activePoints.clear()
                    },
                    onSizeChanged = { w, h ->
                        if (w > 0 && h > 0) {
                            padWidth = w
                            padHeight = h
                        }
                    },
                    activePoints = activePoints,
                    onDragStart = { offset ->
                        activePoints.clear()
                        activePoints.add(offset)
                    },
                    onDragUpdate = { offset ->
                        activePoints.add(offset)
                    },
                    onDragEnd = {
                        if (activePoints.isNotEmpty()) {
                            strokes.add(DoodleStroke(selectedColor, activePoints.toList()))
                            activePoints.clear()
                        }
                    },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            // Composer bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianSurface.copy(alpha = 0.95f))
                    .border(width = 0.5.dp, color = ObsidianOutline)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it.take(400) },
                    placeholder = {
                        Text(
                            if (strokes.isNotEmpty()) "Describe your movement sketch..."
                            else "Ask about training, form, or recovery..."
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )
                Spacer(Modifier.width(8.dp))
                val canSend = !isSending && (inputText.isNotBlank() || strokes.isNotEmpty())
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (canSend) VoltLime else ObsidianOutline)
                        .clickable(enabled = canSend) {
                            val bmp = if (strokes.isNotEmpty()) {
                                renderDoodleToBitmap(strokes.toList(), padWidth, padHeight)
                            } else null
                            onSendMessage(inputText.trim(), bmp)
                            inputText = ""
                            strokes.clear()
                            activePoints.clear()
                            showDoodlePad = false
                        }
                        .testTag("chat_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = OnVoltLime,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = if (canSend) OnVoltLime else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: CoachChatMessage) {
    val align = if (message.fromUser) Alignment.CenterEnd else Alignment.CenterStart
    val bubbleColor = if (message.fromUser) VoltLime else ObsidianSurfaceHigh
    val textColor = if (message.fromUser) OnVoltLime else TextPrimary
    val borderColor = if (message.fromUser) VoltLime else HydroCyan.copy(alpha = 0.25f)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = align
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (message.fromUser) 18.dp else 4.dp,
                        bottomEnd = if (message.fromUser) 4.dp else 18.dp
                    )
                )
                .background(bubbleColor)
                .border(
                    1.dp,
                    borderColor,
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (message.fromUser) 18.dp else 4.dp,
                        bottomEnd = if (message.fromUser) 4.dp else 18.dp
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (message.doodleBitmap != null) {
                Image(
                    bitmap = message.doodleBitmap.asImageBitmap(),
                    contentDescription = "Attached movement sketch",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0A0F16))
                        .border(1.dp, AmberProtein.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                )
            }
            if (message.text.isNotBlank()) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )
            } else if (message.isStreaming) {
                Text(
                    text = "Thinking...",
                    style = MaterialTheme.typography.bodySmall,
                    color = HydroCyan
                )
            }
        }
    }
}

private fun renderDoodleToBitmap(
    strokes: List<DoodleStroke>,
    srcWidth: Int,
    srcHeight: Int
): Bitmap {
    val targetW = 600
    val safeW = srcWidth.coerceAtLeast(1)
    val safeH = srcHeight.coerceAtLeast(1)
    val targetH = ((safeH.toFloat() / safeW.toFloat()) * targetW).toInt().coerceIn(220, 500)
    val scaleX = targetW.toFloat() / safeW.toFloat()
    val scaleY = targetH.toFloat() / safeH.toFloat()

    val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(android.graphics.Color.parseColor("#0A0F16"))

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    strokes.forEach { stroke ->
        paint.color = stroke.color.toArgb()
        paint.strokeWidth = stroke.strokeWidthPx * ((scaleX + scaleY) / 2f)
        val pts = stroke.points
        if (pts.size == 1) {
            canvas.drawPoint(pts[0].x * scaleX, pts[0].y * scaleY, paint)
        } else if (pts.size > 1) {
            val path = AndroidPath().apply {
                moveTo(pts[0].x * scaleX, pts[0].y * scaleY)
                for (i in 1 until pts.size) {
                    lineTo(pts[i].x * scaleX, pts[i].y * scaleY)
                }
            }
            canvas.drawPath(path, paint)
        }
    }
    return bitmap
}

package com.feder.compose.video

import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Кружок-видеосообщение как в Telegram:
 * - В чате: 200dp, autoplay muted
 * - Тап: расширяется до 280dp IN PLACE, ринг + звук
 * - Ещё тап: сворачивается обратно, mute
 * - Drag по рингу: перемотка
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun RoundVideoNote(
    videoUrl: String,
    token: String,
    isMine: Boolean,
    time: String,
    msgStatus: String,
    isVisible: Boolean = true,
    onLongPress: (() -> Unit)? = null,
    onTranscribe: (() -> Unit)? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null
) {
    val player = rememberFederVideoPlayer()
    val roundBringIntoView = remember { BringIntoViewRequester() }
    val roundDensity = androidx.compose.ui.platform.LocalDensity.current
    val roundBarExtra = with(roundDensity) { 96.dp.toPx() }
    var expanded by remember { mutableStateOf(false) }

    val fullVideoUrl = remember(videoUrl, token) {
        val fileName = videoUrl.substringAfterLast("/")
        "http://2.26.71.102:8018/videos/$fileName?token=$token"
    }

    LaunchedEffect(fullVideoUrl) { player.prepare(fullVideoUrl) }
    LaunchedEffect(isVisible, player.isPrepared) {
        if (player.isPrepared) {
            if (isVisible) { player.setMuted(!expanded); player.play() } else player.pause()
        }
    }
    LaunchedEffect(expanded) {
        if (player.isPrepared) {
            player.setMuted(!expanded)
            if (expanded) {
                player.seekTo(0)
                if (!player.isPlaying) player.play()
            }
        }
    }

    // FIX_AUTOCOLLAPSE_V1: после окончания проигрывания кружок сворачивается обратно (как в Telegram)
    DisposableEffect(player) {
        player.onCompleted = {
            expanded = false
            player.seekTo(0)
        }
        onDispose { player.onCompleted = null }
    }

    val sizeDp by animateDpAsState(
        targetValue = if (expanded) (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp - 32).dp else 200.dp,
        animationSpec = tween(250),
        label = "roundSize"
    )
    val ringWidth = 4.dp
    val scope = rememberCoroutineScope()
    var tick by remember { mutableStateOf(0) }
    var isSeeking by remember { mutableStateOf(false) }
    var seekOverride by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(player) {
        while (true) {
            if (!isSeeking) tick = player.position
            delay(50)
        }
    }
    LaunchedEffect(expanded) { onExpandedChange?.invoke(expanded) }
    LaunchedEffect(expanded) {
        if (expanded) {
            roundBringIntoView.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, 100000f, with(roundDensity) { sizeDp.toPx() } + roundBarExtra))
            androidx.compose.runtime.snapshotFlow { sizeDp }.collect { roundBringIntoView.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, 100000f, with(roundDensity) { sizeDp.toPx() } + roundBarExtra)) }
        }
    }
    val curPos = seekOverride ?: tick
    val progress = if (player.duration > 0) (curPos.toFloat() / player.duration.toFloat()).coerceIn(0f, 1f) else 0f
    val durationSec = player.duration / 1000

    Box(
        modifier = Modifier.fillMaxWidth()
            .bringIntoViewRequester(roundBringIntoView)
            .pointerInput(Unit) {
            detectTapGestures(
                onTap = { off ->
                    if (expanded) {
                        val dx = off.x - size.width / 2f
                        val dy = off.y - size.height / 2f
                        val inside = kotlin.math.sqrt(dx * dx + dy * dy) <= size.height / 2f
                        if (inside) {
                            if (player.isPlaying) player.pause() else { player.setMuted(false); player.play() }
                        } else {
                            expanded = false
                        }
                    } else {
                        expanded = true
                        player.setMuted(false)
                        player.play()
                    }
                },
                onLongPress = { onLongPress?.invoke() }
            )
        },
        contentAlignment = if (expanded) Alignment.Center else if (isMine) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(modifier = Modifier.size(sizeDp), contentAlignment = Alignment.Center) {
            // FIX_A_TXT_V2: только буква →A без зелёного круга, слева снизу, только в свёрнутом виде
            if (!expanded) {
                Text(
                    "→A",
                    color = Color(0xFF34C759),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-56).dp, y = 8.dp)
                        .pointerInput(Unit) { detectTapGestures(onTap = { onTranscribe?.invoke() }) }
                )
            }
        // Видео
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color.Black)
        ) {
            VideoSurface(
                modifier = Modifier.fillMaxSize(),
                onSurfaceReady = { holder -> player.attachSurface(holder) },
                onSurfaceDestroyed = { player.detachSurface() }
            )
        }

        // Прогресс-ринг ПОВЕРХ видео на краю круга (как Telegram)
        if (expanded) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = ringWidth.toPx()
                val radius = (size.minDimension - strokeW) / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                val topLeft = Offset(center.x - radius, center.y - radius)
                val arcSize = Size(radius * 2, radius * 2)
                // Фон ринга
                drawArc(Color.White.copy(alpha = 0.3f), -90f, 360f, false, topLeft, arcSize, style = Stroke(strokeW, cap = StrokeCap.Round))
                // Прогресс
                if (progress > 0f) {
                    drawArc(Color.White, -90f, 360f * progress, false, topLeft, arcSize, style = Stroke(strokeW, cap = StrokeCap.Round))
                    val angle = Math.toRadians((-90f + 360f * progress).toDouble())
                    val cx = center.x + radius * cos(angle).toFloat()
                    val cy = center.y + radius * sin(angle).toFloat()
                    drawCircle(Color.White, strokeW * 2f, Offset(cx, cy))
                }
            }
        }

        // Drag по рингу = перемотка (только expanded)
        if (expanded) {
            val density = LocalDensity.current
            val ringRadiusPx = with(density) { sizeDp.toPx() } / 2f
            Box(
                modifier = Modifier.fillMaxSize().pointerInput(player.duration) {
                    var lastSeekAt = 0L
                    detectDragGestures(
                        onDragStart = { pos ->
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val dx = pos.x - center.x
                            val dy = pos.y - center.y
                            val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                            if (dist > ringRadiusPx * 0.55f) {
                                isSeeking = true
                                seekOverride = player.position
                            }
                        },
                        onDragEnd = {
                            if (isSeeking) {
                                seekOverride?.let { player.seekTo(it) }
                                isSeeking = false
                                scope.launch { delay(250); seekOverride = null }
                            }
                        },
                        onDragCancel = {
                            isSeeking = false
                            seekOverride = null
                        }
                    ) { change, _ ->
                        if (isSeeking) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val dx = change.position.x - center.x
                            val dy = change.position.y - center.y
                            var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                            if (angle < 0) angle += 360f
                            val target = (angle / 360f * player.duration).toInt()
                            seekOverride = target
                            val now = System.currentTimeMillis()
                            if (now - lastSeekAt > 120) {
                                player.seekTo(target)
                                lastSeekAt = now
                            }
                            change.consume()
                        }
                    }
                }
            )
        }

        // Duration badge (collapsed)
        if (!expanded && durationSec > 0) {
            Text(
                "%d:%02d".format(durationSec / 60, durationSec % 60),
                color = Color.White, fontSize = 12.sp,
                modifier = Modifier.align(Alignment.BottomStart)
                    .offset(x = (-20).dp, y = 8.dp).padding(bottom = 10.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        // Position / duration (expanded)
        if (expanded && player.isPrepared && player.duration > 0) {
            val posSec = player.position / 1000
            Text(
                "%d:%02d".format(posSec / 60, posSec % 60),
                color = Color.White, fontSize = 12.sp,
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = 2.dp)
            )
        }

        // Timestamp (expanded)
        if (expanded) {
            Text(
                time + (if (isMine) " ✓✓" else ""),
                color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 2.dp)
            )
        }
        }
        Box(
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = 20.dp, y = 8.dp)
                .clip(CircleShape).background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(time, color = Color.White, fontSize = 11.sp)
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = if (msgStatus == "read") Icons.Filled.DoneAll else Icons.Filled.Done,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

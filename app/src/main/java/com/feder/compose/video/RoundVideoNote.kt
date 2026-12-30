package com.feder.compose.video

import androidx.compose.runtime.DisposableEffect
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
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

object RoundExpandState {
    var expanded by androidx.compose.runtime.mutableStateOf(false)
}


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
    onExpandedChange: ((Boolean) -> Unit)? = null,
    msgId: Long = 0L
) {
    val player = rememberFederVideoPlayer()
    val roundBringIntoView = remember { BringIntoViewRequester() }
    val roundDensity = androidx.compose.ui.platform.LocalDensity.current
    val roundBarExtra = with(roundDensity) { 96.dp.toPx() }
    var expanded by remember { mutableStateOf(false) }

    DisposableEffect(Unit) { onDispose { RoundExpandState.expanded = false } }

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
    LaunchedEffect(player.isPlaying, player.position, player.duration) {
        if (msgId > 0L) {
            val sender = if (isMine) "You" else "Video"
            com.feder.compose.audio.VoicePlayer.setVideoState(msgId, videoUrl, sender, time, player.isPlaying, player.position, player.duration)
        }
    }
    DisposableEffect(videoUrl) { onDispose { if (msgId > 0L) com.feder.compose.audio.VoicePlayer.clearVideoState() } }
    LaunchedEffect(expanded) { onExpandedChange?.invoke(expanded); RoundExpandState.expanded = expanded }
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
            .padding(bottom = 24.dp)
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
            Box(
                modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color.Black)
            ) {
                VideoSurface(
                    modifier = Modifier.fillMaxSize(),
                    onSurfaceReady = { holder -> player.attachSurface(holder) },
                    onSurfaceDestroyed = { player.detachSurface() }
                )
            }
            if (expanded) {
                Canvas(modifier = Modifier.fillMaxSize().pointerInput(player.duration) {
                    var lastSeekAt = 0L
                    val ringR = minOf(size.width, size.height) / 2f
                    detectDragGestures(
                        onDragStart = { pos ->
                            val c = Offset(size.width / 2f, size.height / 2f)
                            val dx = pos.x - c.x; val dy = pos.y - c.y
                            if (kotlin.math.sqrt(dx * dx + dy * dy) > ringR * 0.5f) { isSeeking = true; seekOverride = player.position }
                        },
                        onDragEnd = {
                            if (isSeeking) {
                                seekOverride?.let { player.seekTo(it) }
                                isSeeking = false
                                scope.launch { kotlinx.coroutines.delay(250); seekOverride = null }
                            }
                        },
                        onDragCancel = { isSeeking = false; seekOverride = null }
                    ) { change, _ ->
                        if (isSeeking) {
                            val c = Offset(size.width / 2f, size.height / 2f)
                            var ang = Math.toDegrees(atan2((change.position.y - c.y).toDouble(), (change.position.x - c.x).toDouble())).toFloat() + 90f
                            if (ang < 0) ang += 360f
                            val target = (ang / 360f * player.duration).toInt()
                            seekOverride = target
                            val now = System.currentTimeMillis()
                            if (now - lastSeekAt > 120) { player.seekTo(target); lastSeekAt = now }
                            change.consume()
                        }
                    }
                }) {
                    val strokeW = 5.dp.toPx()
                    val radius = (minOf(size.width, size.height) - strokeW) / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val topLeft = Offset(center.x - radius, center.y - radius)
                    val arcSize = Size(radius * 2, radius * 2)
                    drawArc(Color.White.copy(alpha = 0.3f), -90f, 360f, false, topLeft, arcSize, style = Stroke(strokeW, cap = StrokeCap.Round))
                    if (progress > 0f) {
                        drawArc(Color.White, -90f, 360f * progress, false, topLeft, arcSize, style = Stroke(strokeW, cap = StrokeCap.Round))
                        val a = Math.toRadians((-90f + 360f * progress).toDouble())
                        drawCircle(Color.White, strokeW * 2f, Offset(center.x + radius * cos(a).toFloat(), center.y + radius * sin(a).toFloat()))
                    }
                }
            }
            if (!player.isPlaying) {
                Box(modifier = Modifier.align(Alignment.Center).size(52.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, "play", tint = Color.White, modifier = Modifier.size(30.dp))
                }
            }
            Row(
                modifier = Modifier.align(Alignment.BottomStart).offset(y = 26.dp).width(sizeDp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!expanded) {
                        Text(
                            "→A",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 6.dp)
                                .pointerInput(Unit) { detectTapGestures(onTap = { onTranscribe?.invoke() }) }
                        )
                    }
                    Box(modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.55f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(String.format("%d:%02d", durationSec / 60, durationSec % 60), color = Color.White, fontSize = 11.sp)
                    }
                }
                Box(modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.55f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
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
    }
}

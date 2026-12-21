package com.feder.compose.video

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Кружок-видеосообщение как в Telegram:
 * - В чате: маленький круг 80dp, autoplay muted, duration badge
 * - Тап → раскрывается большой (280dp) с прогресс-рингом и перемоткой
 */
@Composable
fun RoundVideoNote(
    videoUrl: String,
    token: String,
    isMine: Boolean,
    time: String,
    msgStatus: String,
    isVisible: Boolean = true,
    onLongPress: (() -> Unit)? = null
) {
    val player = rememberFederVideoPlayer()
    var expanded by remember { mutableStateOf(false) }

    val fullVideoUrl = remember(videoUrl, token) {
        val clean = videoUrl.trim().trim('"')
        if (clean.startsWith("http")) clean.replace(":8014/", ":8012/") + "?token=$token"
        else "http://2.26.71.102:8012/" + clean.trimStart('/') + "?token=$token"
    }

    LaunchedEffect(fullVideoUrl) { player.prepare(fullVideoUrl) }
    LaunchedEffect(isVisible, player.isPrepared) {
        if (player.isPrepared) {
            if (isVisible) { player.setMuted(true); player.play() } else player.pause()
        }
    }

    val durationSec = player.duration / 1000

    // ═══ МАЛЕНЬКИЙ КРУЖОК В ЧАТЕ (80dp) ═══
    Box(
        modifier = Modifier
            .size(200.dp)
            .clip(CircleShape)
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { expanded = true },
                    onLongPress = { onLongPress?.invoke() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        VideoSurface(
            modifier = Modifier.fillMaxSize(),
            onSurfaceReady = { holder -> player.attachSurface(holder) },
            onSurfaceDestroyed = { player.detachSurface() }
        )
        // Duration badge внизу
        if (durationSec > 0) {
            Text(
                "%d:%02d".format(durationSec / 60, durationSec % 60),
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }

    // ═══ РАСКРЫТЫЙ ПЛЕЕР (по тапу) ═══
    if (expanded) {
        Dialog(
            onDismissRequest = { expanded = false; player.setMuted(true) },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f))
                    .pointerInput(Unit) { detectTapGestures(onTap = { expanded = false; player.setMuted(true) }) },
                contentAlignment = Alignment.Center
            ) {
                val sizeDp = 280.dp
                val ringWidth = 4.dp
                val progress = if (player.duration > 0) (player.position.toFloat() / player.duration.toFloat()).coerceIn(0f, 1f) else 0f

                // Размьючиваем при раскрытии
                LaunchedEffect(Unit) { player.setMuted(false); if (!player.isPlaying) player.play() }

                Box(
                    modifier = Modifier.size(sizeDp + 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Круговой прогресс-ринг
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = ringWidth.toPx()
                        val diameter = size.minDimension - strokeW
                        val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
                        val arcSize = Size(diameter, diameter)
                        drawArc(Color.White.copy(alpha = 0.25f), -90f, 360f, false, topLeft, arcSize, style = Stroke(strokeW, cap = StrokeCap.Round))
                        if (progress > 0f) {
                            drawArc(Color.White, -90f, 360f * progress, false, topLeft, arcSize, style = Stroke(strokeW, cap = StrokeCap.Round))
                            val angle = Math.toRadians((-90f + 360f * progress).toDouble())
                            val cx = size.width / 2 + (diameter / 2) * cos(angle).toFloat()
                            val cy = size.height / 2 + (diameter / 2) * sin(angle).toFloat()
                            drawCircle(Color.White, strokeW * 1.8f, Offset(cx, cy))
                        }
                    }

                    // Видео
                    Box(
                        modifier = Modifier.size(sizeDp).clip(CircleShape).background(Color.Black)
                            .pointerInput(Unit) {
                                detectTapGestures(onTap = { if (player.isPrepared) player.toggle() })
                            }
                    ) {
                        VideoSurface(
                            modifier = Modifier.fillMaxSize(),
                            onSurfaceReady = { holder -> player.attachSurface(holder) },
                            onSurfaceDestroyed = { player.detachSurface() }
                        )
                    }

                    // Drag по рингу = перемотка
                    Box(
                        modifier = Modifier.fillMaxSize().pointerInput(player.duration) {
                            detectDragGestures { change, _ ->
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val dx = change.position.x - center.x
                                val dy = change.position.y - center.y
                                val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                                val ringRadius = (sizeDp.toPx() + 20.dp.toPx()) / 2f
                                if (dist > ringRadius * 0.7f) {
                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                    if (angle < 0) angle += 360f
                                    player.seekTo((angle / 360f * player.duration).toInt())
                                    change.consume()
                                }
                            }
                        }
                    )

                    // Время внизу
                    val posSec = player.position / 1000
                    Text(
                        "%d:%02d / %d:%02d".format(posSec / 60, posSec % 60, durationSec / 60, durationSec % 60),
                        color = Color.White, fontSize = 13.sp,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 0.dp)
                    )
                }

                // Timestamp + status под кружком
                Text(
                    time + if (isMine) " ✓✓" else "",
                    color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 60.dp)
                )
            }
        }
    }
}

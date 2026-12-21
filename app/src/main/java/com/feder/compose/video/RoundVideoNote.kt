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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Кружок-видеосообщение как в Telegram:
 * - В чате: круг 260dp с видео
 * - Круговой прогресс-ринг вокруг (белый)
 * - Тап = play/pause
 * - Drag по рингу = перемотка
 * - Внизу: время + timestamp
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
    val ctx = LocalContext.current
    val player = rememberFederVideoPlayer()

    val fullVideoUrl = remember(videoUrl, token) {
        val fileName = videoUrl.substringAfterLast("/")
        "http://2.26.71.102:8018/videos/$fileName?token=$token"
    }

    LaunchedEffect(fullVideoUrl) { player.prepare(fullVideoUrl) }
    LaunchedEffect(isVisible, player.isPrepared) {
        if (player.isPrepared) {
            if (isVisible) player.play() else player.pause()
        }
    }

    val progress = if (player.duration > 0) (player.position.toFloat() / player.duration.toFloat()).coerceIn(0f, 1f) else 0f
    val sizeDp = 260.dp
    val ringWidth = 4.dp

    Box(
        modifier = Modifier.size(sizeDp + 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Круговой прогресс-ринг
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = ringWidth.toPx()
            val diameter = size.minDimension - strokeW
            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
            val arcSize = Size(diameter, diameter)

            // Фон ринга (полупрозрачный)
            drawArc(
                color = Color.White.copy(alpha = 0.25f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            // Прогресс (белый)
            if (progress > 0f) {
                drawArc(
                    color = Color.White,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                // Точка-ползунок на конце прогресса
                val angle = Math.toRadians((-90f + 360f * progress).toDouble())
                val cx = size.width / 2 + (diameter / 2) * cos(angle).toFloat()
                val cy = size.height / 2 + (diameter / 2) * sin(angle).toFloat()
                drawCircle(color = Color.White, radius = strokeW * 1.8f, center = Offset(cx, cy))
            }
        }

        // Видео внутри круга
        Box(
            modifier = Modifier
                .size(sizeDp)
                .clip(CircleShape)
                .background(Color.Black)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { if (player.isPrepared) player.toggle() },
                        onLongPress = { onLongPress?.invoke() }
                    )
                }
        ) {
            VideoSurface(
                modifier = Modifier.fillMaxSize(),
                onSurfaceReady = { holder -> player.attachSurface(holder) },
                onSurfaceDestroyed = { player.detachSurface() }
            )
        }

        // Drag по рингу для перемотки
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(player.duration) {
                    detectDragGestures { change, _ ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val pos = change.position
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                        val ringRadius = (sizeDp.toPx() + 16.dp.toPx()) / 2f
                        // Только если drag возле ринга (не в центре видео)
                        if (dist > ringRadius * 0.75f) {
                            var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                            if (angle < 0) angle += 360f
                            val seekPos = (angle / 360f * player.duration).toInt()
                            player.seekTo(seekPos)
                            change.consume()
                        }
                    }
                }
        )

        // Время внизу слева
        if (player.isPrepared && player.duration > 0) {
            val posSec = player.position / 1000
            val durSec = player.duration / 1000
            Text(
                "%d:%02d".format(posSec / 60, posSec % 60),
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 24.dp, bottom = 4.dp)
            )
        }

        // Timestamp внизу справа
        Text(
            time,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 24.dp, bottom = 4.dp)
        )
    }
}

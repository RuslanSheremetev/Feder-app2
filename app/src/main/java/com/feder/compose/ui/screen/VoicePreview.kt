package com.feder.compose.ui.screen

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.io.File
import java.nio.ByteBuffer

@Composable
fun VoicePreviewSheet(file: File, onDismiss: () -> Unit, onSend: (File) -> Unit) {
    var player by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    var playing by remember { mutableStateOf(false) }
    var durMs by remember { mutableStateOf(0L) }
    var posMs by remember { mutableStateOf(0L) }

    LaunchedEffect(file) {
        val p = android.media.MediaPlayer()
        try {
            p.setDataSource(file.absolutePath)
            p.prepare()
            durMs = p.duration.toLong()
            player = p
        } catch (e: Exception) {
            android.util.Log.e("VoicePreview", "prepare: ${e.message}")
        }
    }
    DisposableEffect(file) { onDispose { player?.release() } }

    LaunchedEffect(playing) {
        val p = player ?: return@LaunchedEffect
        if (playing) {
            p.seekTo(0)
            p.start()
            while (playing) {
                posMs = p.currentPosition.toLong()
                if (!p.isPlaying) { playing = false; posMs = 0L }
                delay(100)
            }
        } else {
            p.pause()
        }
    }

    // Waveform полоски (как при записи)
    val bars = remember(file.name) {
        val rnd = java.util.Random(file.name.hashCode().toLong())
        List(40) { 3 + rnd.nextInt(20) }
    }
    val waveColor = Color.White.copy(alpha = 0.9f)
    val shownMs = if (playing) posMs else durMs

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 🗑 Удалить
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).clickable {
                player?.release()
                file.delete()
                onDismiss()
            },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Delete, "delete",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(Modifier.width(8.dp))

        // Узкая капсула как текстовое сообщение
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                // Waveform на всю ширину
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    bars.forEach { h ->
                        Box(
                            Modifier
                                .width(3.dp)
                                .height(h.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(waveColor)
                        )
                    }
                }
                // Play + таймер поверх waveform (справа внизу)
                Row(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier.size(24.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                            .clickable { playing = !playing },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            "play", tint = Color.White, modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        "%d:%02d".format(shownMs / 60000, (shownMs / 1000) % 60),
                        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.width(8.dp))

        // ➤ Отправить
        Box(
            modifier = Modifier.size(46.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable {
                    player?.release()
                    onSend(file)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Send, "send", tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

fun trimM4a(src: File, startMs: Long, endMs: Long): File {
    val out = File(src.parentFile, "trim_" + System.currentTimeMillis() + ".m4a")
    val ex = MediaExtractor()
    var mx: MediaMuxer? = null
    try {
        ex.setDataSource(src.absolutePath)
        val track = (0 until ex.trackCount).first {
            ex.getTrackFormat(it).getString(MediaFormat.KEY_MIME)
                ?.startsWith("audio/") == true
        }
        ex.selectTrack(track)
        mx = MediaMuxer(out.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val idx = mx.addTrack(ex.getTrackFormat(track))
        mx.start()
        ex.seekTo(startMs * 1000, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
        val buf = ByteBuffer.allocate(64 * 1024)
        val info = MediaCodec.BufferInfo()
        while (true) {
            val n = ex.readSampleData(buf, 0)
            if (n < 0) break
            val t = ex.sampleTime
            if (t > endMs * 1000) break
            if (t >= startMs * 1000) {
                info.set(0, n, t - startMs * 1000, ex.sampleFlags)
                mx.writeSampleData(idx, buf, info)
            }
            ex.advance()
        }
        mx.stop()
    } catch (e: Exception) {
        android.util.Log.e("VoicePreview", "trim: ${e.message}")
        return src
    } finally {
        ex.release()
        try { mx?.release() } catch (_: Exception) {}
    }
    return if (out.exists() && out.length() > 0) out else src
}

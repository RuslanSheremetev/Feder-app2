package com.feder.compose.ui.screen

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.io.File
import java.nio.ByteBuffer

@Composable
fun VoicePreviewSheet(file: File, onDismiss: () -> Unit, onSend: (File) -> Unit) {
    var player by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    var playing by remember { mutableStateOf(false) }
    var durMs by remember { mutableStateOf(0L) }
    var posMs by remember { mutableStateOf(0L) }
    var startS by remember { mutableStateOf(0f) }
    var endS by remember { mutableStateOf(0f) }
    LaunchedEffect(file) {
        val p = android.media.MediaPlayer()
        try {
            p.setDataSource(file.absolutePath)
            p.prepare()
            durMs = p.duration.toLong()
            endS = durMs / 1000f
            player = p
        } catch (e: Exception) {
            android.util.Log.e("VoicePreview", "prepare: ${e.message}")
        }
    }
    DisposableEffect(file) { onDispose { player?.release() } }
    LaunchedEffect(playing) {
        val p = player ?: return@LaunchedEffect
        if (playing) {
            p.seekTo(startS.toInt() * 1000)
            p.start()
        } else p.pause()
        while (playing) {
            posMs = p.currentPosition.toLong()
            if (p.currentPosition >= endS.toInt() * 1000) {
                p.pause()
                playing = false
            }
            delay(100)
        }
    }
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Voice preview", color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            IconButton(onClick = { playing = !playing }) {
                Icon(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    "play",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                "%d:%02d / %d:%02d".format(
                    posMs / 60000, (posMs / 1000) % 60,
                    durMs / 60000, (durMs / 1000) % 60
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text("Start: ${startS.toInt()}s", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Slider(
            value = startS,
            onValueChange = { startS = it.coerceAtMost(endS) },
            valueRange = 0f..(durMs / 1000f).coerceAtLeast(1f)
        )
        Text("End: ${endS.toInt()}s", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Slider(
            value = endS,
            onValueChange = { endS = it.coerceAtLeast(startS) },
            valueRange = 0f..(durMs / 1000f).coerceAtLeast(1f)
        )
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            IconButton(onClick = { file.delete(); onDismiss() }) {
                Icon(Icons.Filled.Delete, "delete", tint = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = {
                val full = startS <= 0.01f && endS >= durMs / 1000f - 0.5f
                val out = if (full) file else trimM4a(
                    file, startS.toLong() * 1000, endS.toLong() * 1000
                )
                onSend(out)
            }) { Text("Send") }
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

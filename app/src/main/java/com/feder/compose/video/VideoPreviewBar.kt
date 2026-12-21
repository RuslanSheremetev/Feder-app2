package com.feder.compose.video

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

/**
 * Превью записанного кружка: полоска кадров видео (как в Telegram).
 * Trash слева, кадры в центре, Send справа.
 */
@Composable
fun VideoPreviewBar(
    file: File,
    onDismiss: () -> Unit,
    onSend: (File) -> Unit
) {
    val ctx = LocalContext.current
    var frames by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var durationMs by remember { mutableStateOf(0L) }

    LaunchedEffect(file) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(file.absolutePath)
                val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                durationMs = dur
                val frameCount = 8
                val bitmaps = mutableListOf<Bitmap>()
                for (i in 0 until frameCount) {
                    val timeUs = (dur * 1000L * i) / frameCount
                    val bmp = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    if (bmp != null) {
                        // Scale down to thumbnail
                        val scaled = Bitmap.createScaledBitmap(bmp, 80, 80, true)
                        bitmaps.add(scaled)
                        if (scaled != bmp) bmp.recycle()
                    }
                }
                frames = bitmaps
            } catch (e: Exception) {
                android.util.Log.e("VideoPreviewBar", "frame extract: ${e.message}")
            } finally {
                retriever.release()
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF2C2C2E),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Trash
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Delete, "delete", tint = Color.White, modifier = Modifier.size(24.dp))
            }

            // Frame strip
            LazyRow(
                modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(8.dp)),
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                items(frames.size) { i ->
                    Image(
                        bitmap = frames[i].asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Duration
            val sec = (durationMs / 1000).toInt()
            Text(
                "%d:%02d".format(sec / 60, sec % 60),
                color = Color.White,
                fontSize = 13.sp
            )

            Spacer(Modifier.width(8.dp))

            // Send
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF339DFF)).let { m ->
                    m.then(Modifier.background(Color(0xFF339DFF), CircleShape))
                },
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = { onSend(file) }) {
                    Icon(Icons.Filled.Send, "send", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

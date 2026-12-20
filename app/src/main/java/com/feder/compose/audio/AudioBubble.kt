package com.feder.compose.audio

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import kotlinx.coroutines.launch

@androidx.compose.foundation.ExperimentalFoundationApi
@Composable
fun AudioBubble(
    audioUrl: String,
    token: String,
    isMine: Boolean,
    time: String,
    msgStatus: String,
    onLongClick: () -> Unit = {},
    msgId: Long = 0L,
    senderLabel: String = "",
    chainProvider: () -> List<Long> = { emptyList() }
) {
    val cleanUrl = audioUrl.trim().trim('"')
    val fullUrl = if (cleanUrl.startsWith("http")) {
        cleanUrl.replace(":8014/", ":8012/") + "?token=$token"
    } else {
        "http://2.26.71.102:8012/" + cleanUrl.trimStart('/') + "?token=$token"
    }

    val activeId = if (msgId != 0L) msgId else audioUrl.hashCode().toLong()
    val isThis = VoicePlayer.currentId == activeId
    val isPlaying = isThis && VoicePlayer.isPlaying
    val positionMs = if (isThis) VoicePlayer.positionMs else 0
    val durationMs = if (isThis) VoicePlayer.durationMs else 0

    val scope = rememberCoroutineScope()
    var transcript by remember(activeId) { mutableStateOf(TranscribeApi.cached(activeId)) }
    var transcribing by remember(activeId) { mutableStateOf(false) }
    var transcriptError by remember(activeId) { mutableStateOf<String?>(null) }

    fun togglePlay() {
        if (isThis && isPlaying) {
            VoicePlayer.toggle()
        } else {
            val chain = chainProvider()
            if (chain.isNotEmpty()) {
                VoicePlayer.setChain(chain)
            }
            VoicePlayer.play(activeId, fullUrl, senderLabel.ifEmpty { if (isMine) "You" else "Voice" }, time)
        }
    }

    fun requestTranscript() {
        if (transcript != null || transcribing) return
        transcribing = true
        transcriptError = null
        scope.launch {
            try {
                transcript = TranscribeApi.transcribe(activeId, fullUrl)
            } catch (e: Exception) {
                transcriptError = e.message ?: "ошибка"
            } finally {
                transcribing = false
            }
        }
    }

    fun fmt(ms: Int): String {
        val s = ms / 1000
        return "%d:%02d".format(s / 60, s % 60)
    }

    Row(
        modifier = Modifier
            .combinedClickable(onClick = { togglePlay() }, onLongClick = onLongClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape)
                .background(if (isMine) Color.White.copy(alpha = 0.25f) else Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                "play",
                tint = if (isMine) Color.White else Color(0xFF339DFF),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.width(IntrinsicSize.Max)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val progress = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f
                Canvas(Modifier.width(110.dp).height(26.dp)) {
                    val bars = 28
                    val barW = size.width / bars
                    val gap = 1.5f
                    val seed = audioUrl.hashCode()
                    for (i in 0 until bars) {
                        val h = ((kotlin.math.abs(seed xor (i * 7919)) % 60) + 30) / 100f
                        val barH = size.height * h
                        val x = i * barW
                        val yTop = (size.height - barH) / 2
                        val paint = if ((i.toFloat() / bars) <= progress)
                            Color(0xFF339DFF) else Color.White.copy(alpha = 0.55f)
                        drawLine(
                            color = paint,
                            start = Offset(x, yTop),
                            end = Offset(x, yTop + barH),
                            strokeWidth = barW - gap,
                            cap = StrokeCap.Round
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(width = 32.dp, height = 26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (transcript != null) Color(0xFF4CAF50).copy(alpha = 0.35f)
                            else if (isMine) Color.White.copy(alpha = 0.35f)
                            else Color(0xFF339DFF).copy(alpha = 0.25f)
                        )
                        .clickable { requestTranscript() },
                    contentAlignment = Alignment.Center
                ) {
                    if (transcribing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = if (isMine) Color.White else Color(0xFF339DFF),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            if (transcript != null) "✓A" else "→A",
                            color = if (isMine) Color.White else Color(0xFF339DFF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (durationMs > 0) fmt(positionMs) else "0:00",
                    color = if (isMine) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
                if (durationMs == 0) {
                    Spacer(Modifier.width(3.dp))
                    Box(Modifier.size(5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.9f)))
                }
                Spacer(Modifier.weight(1f))
                Text(
                    time,
                    color = if (isMine) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
                if (isMine) {
                    Spacer(Modifier.width(3.dp))
                    Icon(
                        imageVector = if (msgStatus == "read" || msgStatus == "received") Icons.Filled.DoneAll else Icons.Filled.Done,
                        contentDescription = null,
                        tint = if (msgStatus == "read") Color(0xFF4CAF50) else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            if (transcript != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    transcript!!,
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 13.sp,
                    modifier = Modifier.widthIn(max = 240.dp)
                )
            }
            if (transcriptError != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Не удалось распознать",
                    color = Color(0xFFFF8A80),
                    fontSize = 10.sp,
                    modifier = Modifier.widthIn(max = 240.dp)
                )
            }
        }
    }
}

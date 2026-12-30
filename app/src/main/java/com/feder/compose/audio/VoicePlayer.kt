package com.feder.compose.audio

import android.media.MediaPlayer
import android.util.Log
import android.media.PlaybackParams
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import com.google.gson.Gson

/** Единый плеер голосовых: один MediaPlayer на весь чат, состояние для пузырьков и верхнего бара. */
object VoicePlayer {
    var currentId by mutableStateOf<Long?>(null); private set
    var currentUrl by mutableStateOf<String?>(null); private set
    var senderLabel by mutableStateOf(""); private set
    var timeLabel by mutableStateOf(""); private set
    var isPlaying by mutableStateOf(false); private set
    var positionMs by mutableStateOf(0); private set
    var durationMs by mutableStateOf(0); private set
    var speed by mutableStateOf(1f); private set

    private var mp: MediaPlayer? = null
    private var ticker: Job? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val logClient = OkHttpClient()
    private val gson = Gson()
    private fun logRemote(message: String) {
        try {
            val json = gson.toJson(mapOf("log" to message))
            val body = json.toRequestBody("application/json".toMediaType())
            logClient.newCall(Request.Builder().url("http://2.26.71.102:8002/api/logs").post(body).build()).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) { response.close() }
            })
        } catch (_: Exception) {}
    }

    fun play(id: Long, url: String, sender: String, time: String) {
        logRemote("play id=$id url=$url")
        if (currentId == id && mp != null) { toggle(); return }
        releaseInternal()
        currentId = id; currentUrl = url; senderLabel = sender; timeLabel = time
        positionMs = 0; durationMs = 0
        val p = MediaPlayer()
        mp = p
        try {
            Log.d("VoicePlayer", "Loading URL: $url")
            p.setDataSource(url)
            p.setOnPreparedListener {
                Log.d("VoicePlayer", "Prepared id=$id dur=${it.duration}")
                logRemote("prepared id=$id dur=${it.duration}")
                durationMs = it.duration
                runCatching { it.playbackParams = PlaybackParams().setSpeed(speed) }
                it.start(); isPlaying = true; startTicker()
            }
            p.setOnCompletionListener {
                logRemote("completion id=$id")
                stopTicker()
                val nxt = VoiceChain.next()
                if (nxt != null) {
                    logRemote("chain next id=${nxt.id} url=${nxt.fullUrl}")
                    positionMs = 0; durationMs = 0
                    play(nxt.id, nxt.fullUrl, nxt.sender, nxt.time)
                } else {
                    logRemote("chain end")
                    stop()
                }
            }
            p.setOnErrorListener { _, what, extra ->
                logRemote("error id=$id what=$what extra=$extra url=$url")
                stop(); true
            }
            p.prepareAsync()
        } catch (e: Exception) {
            logRemote("play exception id=$id msg=${e.message}")
            stop()
        }
    }

    fun toggle() {
        val p = mp ?: return
        if (isPlaying) { runCatching { p.pause() }; isPlaying = false; stopTicker() }
        else { runCatching { p.start() }; isPlaying = true; startTicker() }
    }

    fun stop() {
        releaseInternal()
        VoiceChain.clear()
        currentId = null; currentUrl = null
        isPlaying = false; positionMs = 0; durationMs = 0
    }

    fun seekTo(ms: Int) {
        val p = mp ?: return
        runCatching { p.seekTo(ms.coerceIn(0, durationMs)) }
        positionMs = ms.coerceIn(0, durationMs)
    }

    fun cycleSpeed() {
        speed = when (speed) { 1f -> 1.5f; 1.5f -> 2f; 2f -> 0.5f; else -> 1f }
        val p = mp ?: return
        if (isPlaying) runCatching { p.playbackParams = PlaybackParams().setSpeed(speed) }
    }

    fun speedLabel(): String = when (speed) { 1.5f -> "1.5X"; 2f -> "2X"; 0.5f -> "0.5X"; else -> "1X" }

    private fun releaseInternal() {
        stopTicker()
        mp?.let { runCatching { it.stop() }; runCatching { it.release() } }
        mp = null
    }

    private fun startTicker() {
        stopTicker()
        ticker = scope.launch {
            while (isActive) { positionMs = mp?.currentPosition ?: 0; delay(120) }
        }
    }

    private fun stopTicker() { ticker?.cancel(); ticker = null }


    /** Установить состояние для видео (кружок). Останавливает аудио если играло другое. */
    fun setVideoState(id: Long, url: String, sender: String, time: String, isPlaying: Boolean, positionMs: Int, durationMs: Int) {
        if (currentId != id && mp != null) { releaseInternal(); VoiceChain.clear() }
        currentId = id; currentUrl = url; senderLabel = sender; timeLabel = time
        this.isPlaying = isPlaying; this.positionMs = positionMs; this.durationMs = durationMs
    }

    /** Сбросить видео-состояние (только если это видео, не аудио). */
    fun clearVideoState() {
        if (mp == null) { currentId = null; currentUrl = null; senderLabel = ""; timeLabel = ""; isPlaying = false; positionMs = 0; durationMs = 0 }
    }
}

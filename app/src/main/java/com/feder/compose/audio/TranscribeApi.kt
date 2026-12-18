package com.feder.compose.audio

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object TranscribeApi {
    private val cache = ConcurrentHashMap<Long, String>()
    private val client = OkHttpClient.Builder()
        .callTimeout(180, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .build()

    fun cached(id: Long): String? = cache[id]

    suspend fun transcribe(id: Long, fullUrl: String): String = withContext(Dispatchers.IO) {
        cache[id]?.let { return@withContext it }
        val enc = java.net.URLEncoder.encode(fullUrl, "UTF-8")
        val req = Request.Builder()
            .url("http://2.26.71.102:8017/api/transcribe?url=$enc")
            .build()
        val resp = client.newCall(req).execute()
        val body = resp.body?.string() ?: "{}"
        resp.close()
        val obj = JSONObject(body)
        if (obj.has("error")) throw IllegalStateException(obj.optString("error", "error"))
        val text = obj.optString("text", "").trim()
        if (text.isEmpty()) throw IllegalStateException("пустой ответ")
        cache[id] = text
        text
    }
}

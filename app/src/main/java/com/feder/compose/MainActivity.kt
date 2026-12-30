@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
package com.feder.compose
import com.feder.compose.ui.screen.ProfileSettingsScreen
import androidx.compose.material.icons.filled.PushPin
import com.feder.compose.ui.screen.NewChannelScreen
import com.feder.compose.ui.screen.ChannelDetailsScreen
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.zIndex
import com.feder.compose.ui.components.GroupAvatar
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.runtime.rememberCoroutineScope
import com.feder.compose.stories.StoryApi
import com.feder.compose.stories.StoryPicker
import com.feder.compose.ui.screen.StoryCameraScreen
import com.feder.compose.ui.components.MediaPickSheet
import com.feder.compose.stories.StoryViewer
import androidx.compose.runtime.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.*
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.foundation.layout.wrapContentSize

import android.os.Bundle
import android.content.Context
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.feder.compose.ui.screen.LoginScreen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.MarkChatRead
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.AndroidViewModel
import android.app.Application
import androidx.lifecycle.viewModelScope
import com.feder.compose.data.FederDatabase
import com.feder.compose.repository.ChatRepository
import com.feder.compose.ui.screen.NewGroupScreen
import com.feder.compose.ui.screen.GroupDetailsScreen
import com.feder.compose.ui.screen.GroupInfoScreen
import com.feder.compose.ui.screen.GroupEditScreen
import com.feder.compose.ui.screen.GroupMembersScreen
import com.feder.compose.ui.screen.AddMembersScreen
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.feder.compose.ui.theme.*
import com.feder.compose.ui.theme.LocalDarkTheme
import com.feder.compose.ui.theme.updateThemeColors
import com.feder.compose.ui.theme.ThemeController
import com.feder.compose.ui.screen.ContactsScreen
import com.feder.compose.R
import com.feder.compose.ui.screen.SettingsScreen
import com.feder.compose.ui.screen.ContactProfileScreen
import com.feder.compose.ui.screen.TelegramContactProfile
import com.feder.compose.ui.screen.ChatScreen
import com.feder.compose.ui.screen.MyProfileScreen
import com.feder.compose.ui.components.FederChatsIcon
import com.feder.compose.ui.components.FederContactsIcon
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers

data class LoginRequest(val username: String, val password: String)
data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String,
    val username: String
)
data class ChatItem(
    val username: String,
    val name: String,
    @SerializedName("unread_count") val unread: Int = 0,
    val createdBy: String? = null,
    @SerializedName("avatar_color") val avatarColor: String = "#339dff",
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    val online: Boolean = false,
    @SerializedName("is_pinned") val isPinned: Boolean = false,
    @SerializedName("is_muted") val isMuted: Boolean = false,
    @SerializedName("last_seen") val lastSeen: Long? = null,
    @SerializedName("lastMessage") val lastMessage: String? = null,
    @SerializedName("last_from") val lastFrom: String? = null,
    // FIX_LASTPHOTO_CLIENT_V1: последнее фото в чате
    @SerializedName("lastImageUrl") val lastImageUrl: String? = null,
    @SerializedName("lastImageCount") val lastImageCount: Int = 0,
    val timestamp: String? = null,
    @SerializedName("time") val timeVal: Long = 0,
    @SerializedName("is_group") val isGroup: Boolean = false,
    @SerializedName("group_type") val groupType: String? = null,
    @SerializedName("type") val chatType: String? = null
)


fun formatChatTime(timeVal: Long, timestamp: String?): String {
    try {
        var epoch = if (timeVal > 0L) timeVal else 0L
        if (epoch <= 0L && !timestamp.isNullOrBlank()) {
            val formats = listOf(
                "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd HH:mm", "yyyy-MM-dd'T'HH:mm", "yyyy-MM-dd HH:mm:ss.SSS"
            )
            for (f in formats) {
                try {
                    val d = java.text.SimpleDateFormat(f, java.util.Locale.US).parse(timestamp)
                    if (d != null) { epoch = d.time / 1000L; break }
                } catch (e: Exception) {}
            }
        }
        if (epoch <= 0L && !timestamp.isNullOrBlank()) {
            epoch = timestamp.trim().toLongOrNull() ?: 0L
        }
        val hhmm = {
            val ts = timestamp ?: ""
            if (ts.contains(" ") || ts.contains("T")) {
                ts.split(" ", "T").getOrNull(1)?.take(5) ?: ""
            } else ""
        }
        if (epoch <= 0L) return hhmm()
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = epoch * 1000L }
        if (cal.get(java.util.Calendar.YEAR) < 2000) return java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(java.util.Date(epoch * 1000L))
        val msgDate = java.util.Date(epoch * 1000L)
        val calMsg = java.util.Calendar.getInstance().apply { time = msgDate }
        val calToday = java.util.Calendar.getInstance()
        val sameDay = calMsg.get(java.util.Calendar.YEAR) == calToday.get(java.util.Calendar.YEAR) &&
                      calMsg.get(java.util.Calendar.DAY_OF_YEAR) == calToday.get(java.util.Calendar.DAY_OF_YEAR)
        val diffDays = ((calToday.timeInMillis - calMsg.timeInMillis) / (1000L * 60 * 60 * 24)).toInt()
        val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.US)
        val dayFormat = java.text.SimpleDateFormat("EEE", java.util.Locale.US)
        val dateFormat = java.text.SimpleDateFormat("MMM dd", java.util.Locale.US)
        return when {
            sameDay -> sdf.format(msgDate)
            diffDays in 1..6 -> dayFormat.format(msgDate)
            else -> dateFormat.format(msgDate)
        }
    } catch (e: Exception) {
        return timestamp?.takeLast(5) ?: ""
    }
}

fun formatTimestamp(timestamp: String?): String {
    if (timestamp.isNullOrEmpty()) return ""
    return try {
        val epoch = timestamp.toLongOrNull()
        if (epoch != null && epoch > 1000000000) {
            val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.US)
            sdf.format(java.util.Date(epoch * 1000))
        } else {
            val parts = timestamp.split(" ")
            if (parts.size >= 2) {
                val time = parts[1].split(":")
                if (time.size >= 2) {
                    val hour = time.getOrNull(0)?.padStart(2, '0') ?: "00"
                    val minute = time[1]
                    "$hour:$minute"
                } else timestamp.takeLast(5)
            } else timestamp.takeLast(5)
        }
    } catch (e: Exception) { timestamp.takeLast(5) }
}

class ChatViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("feder_prefs", Context.MODE_PRIVATE)
    fun shareContact(toUser: String, contactName: String, contactPhones: String, contactAvatar: String) {
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val conn = java.net.URL("http://2.26.71.102:8002/api/chat/send").openConnection() as java.net.HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                val json = "{\"from\":\"demo\",\"to\":\"$toUser\",\"text\":\"\",\"message_type\":\"contact\",\"contact_name\":\"$contactName\",\"contact_phones\":\"$contactPhones\",\"contact_avatar\":\"$contactAvatar\"}"
                conn.outputStream.write(json.toByteArray())
                conn.responseCode
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    var selectedChat by mutableStateOf<String?>(null)
    var isChatSelectionMode by mutableStateOf(false)
    var pinnedChats by mutableStateOf(setOf<String>())
    fun loadPins() {
        val u = currentUsername
        if (u.isEmpty()) return
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val resp = client.newCall(Request.Builder().url("$server/api/chat/pins?user=$u").build()).execute()
                val arr = org.json.JSONObject(resp.body?.string() ?: "{}").optJSONArray("pins")
                val s = mutableSetOf<String>()
                if (arr != null) for (i in 0 until arr.length()) s.add(arr.optString(i))
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { pinnedChats = s }
            } catch (_: Exception) {}
        }
    }
    var selectedChats by mutableStateOf<Set<String>>(emptySet())
    var selectedProfile by mutableStateOf<String?>(null)
    var profileMediaUrls by mutableStateOf<List<String>>(emptyList())
    var profileMessages by mutableStateOf<List<com.feder.compose.ui.screen.MsgItem>>(emptyList())
    var showSavedProfile by mutableStateOf(false)
    private val client = OkHttpClient()
    
    private fun logWs(message: String) {
        try {
            val logJson = gson.toJson(mapOf("log" to message))
            val logBody = logJson.toRequestBody("application/json".toMediaType())
            client.newCall(Request.Builder().url("$server/api/logs").post(logBody).build()).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) { response.close() }
            })
        } catch (_: Exception) {}
    }
    private val gson = Gson()
    var serverIp by mutableStateOf(prefs.getString("server_ip", "2.26.71.102") ?: "2.26.71.102")
    private val server get() = "http://$serverIp:8004"
    var authError by mutableStateOf<String?>(null)
    var authLoading by mutableStateOf(false)
    private var loginUser = prefs.getString("username", "") ?: ""
    private var loginPass = prefs.getString("password", "") ?: ""
    private var database: FederDatabase? = null
    var repository: ChatRepository? = null
    var linkPreviewRepository: com.feder.compose.repository.LinkPreviewRepository? = null
    // Канал обновлений реакций (message_id -> reactions_json)
    private val _reactionUpdates = kotlinx.coroutines.flow.MutableSharedFlow<Pair<Long, String>>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST
    )
    val reactionUpdates: kotlinx.coroutines.flow.SharedFlow<Pair<Long, String>> = _reactionUpdates
    
    fun initDatabase(context: android.content.Context) {
        if (database == null) {
            database = FederDatabase.getInstance(context)
            repository = ChatRepository(database!!.messageDao(), database!!.chatDao())
            linkPreviewRepository = com.feder.compose.repository.LinkPreviewRepository(database!!.linkPreviewDao())
        }
    }
    var token by mutableStateOf(prefs.getString("token", "") ?: "")
    var currentUsername by mutableStateOf(prefs.getString("username", "") ?: "")
    var wsManager: ProWebSocket? = null
    var chats by mutableStateOf<List<ChatItem>>(emptyList())
    var myPhone by mutableStateOf<String?>(prefs.getString("my_phone", null))
    var myName by mutableStateOf<String?>(prefs.getString("my_name", null))
    var myBio by mutableStateOf(prefs.getString("my_bio", "") ?: "")
    var myAvatarUrl by mutableStateOf<String?>(
        prefs.getString("my_avatar_url", null)
    )
    var lastMsgStatuses by mutableStateOf<Map<String, String>>(emptyMap())
    // === GROUP_CACHE_V1 ===
    val groupMembersCache = androidx.compose.runtime.mutableStateMapOf<String, List<String>>()
    val groupInfoCache = androidx.compose.runtime.mutableStateMapOf<String, org.json.JSONObject>()
    // === /GROUP_CACHE_V1 ===
    // FEATURE_CHAT_MUTES: список замьюченных юзеров
    var mutedUsers by mutableStateOf<Set<String>>(emptySet())

    // FEATURE_CHAT_MUTES_D2: обновление значка из ChatScreen
    fun setMute(username: String, muted: Boolean) {
        if (username == "saved_messages") return
        mutedUsers = if (muted) mutedUsers + username else mutedUsers - username
        chats = chats.map { chat ->
            if (chat.username == username) chat.copy(isMuted = muted) else chat
        }
        // Сохраняем на сервер
        val token = this.token
        val json = org.json.JSONObject().apply {
            put("to_user", username)
            put("muted", muted)
        }
        val body = json.toString().toRequestBody("application/json".toMediaType())
        val req = okhttp3.Request.Builder()
            .url("http://2.26.71.102:8002/api/mute")
            .addHeader("Authorization", "Bearer $token")
            .post(body).build()
        okhttp3.OkHttpClient().newCall(req).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) { response.close() }
        })
    }
    var isLoading by mutableStateOf(true)
    var isRefreshing by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var selectedTab by mutableIntStateOf(0)
    var showNewGroup by mutableStateOf(false)
    var showNewChannel by mutableStateOf(false)
    var showGroupDetails by mutableStateOf(false)
    var pendingGroupMembers by mutableStateOf<List<ChatItem>>(emptyList())
    var channelStep by mutableStateOf(1)
    var channelData by mutableStateOf<Pair<String, Boolean>?>(null)
    var showGroupInfo by mutableStateOf<String?>(null)
    var showGroupEdit by mutableStateOf<String?>(null)
    var showAddMembers by mutableStateOf<String?>(null)
  var showGroupMembers by mutableStateOf<String?>(null)
    var groupReloadCounter by mutableIntStateOf(0)
    var showStories by mutableStateOf(false)
    var storiesFeed by mutableStateOf<List<StoryApi.StoryUser>>(emptyList())
    var storyTapCenter by mutableStateOf(androidx.compose.ui.geometry.Offset.Zero)
    var storyTapRadius by mutableStateOf(34f)
    var storyUserIndex by mutableIntStateOf(-1)
    var isUploadingStory by mutableStateOf(false)
    var isSearchVisible by mutableStateOf(false)
    var searchQuery by mutableStateOf("")
    
    // ⚡ derivedStateOf — Compose не пересчитывает filter каждый рендер, только при изменении chats/searchQuery
    val filteredChats: List<ChatItem> by androidx.compose.runtime.derivedStateOf {
        val base = if (searchQuery.isEmpty()) chats
        else chats.filter { it.name.contains(searchQuery, ignoreCase = true) }
        base.sortedWith(compareByDescending<ChatItem> { it.isPinned || it.username in pinnedChats }.thenByDescending { it.timestamp })
    }
    
    fun loadProfileMedia(username: String) {
        logWs("ProfileMedia: CALLED for $username")
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val httpClient = okhttp3.OkHttpClient()
                var tok = token
                try {
                    val authJson = gson.toJson(mapOf("username" to currentUsername, "password" to loginPass))
                    val authBody = authJson.toRequestBody("application/json".toMediaType())
                    val authResp = httpClient.newCall(
                        okhttp3.Request.Builder().url("$server/api/login").post(authBody).build()
                    ).execute()
                    val freshToken = com.google.gson.JsonParser.parseString(authResp.body?.string() ?: "")
                        .asJsonObject.get("access_token")?.asString ?: ""
                    authResp.close()
                    if (freshToken.isNotEmpty()) tok = freshToken
                } catch (_: Exception) {}
                val resp = httpClient.newCall(
                    okhttp3.Request.Builder()
                        .url("$server/api/messages/$username?user=$currentUsername")
                        .header("Authorization", "Bearer $tok")
                        .build()
                ).execute()
                val body = resp.body?.string() ?: "[]"
                resp.close()
                logWs("ProfileMedia: HTTP ${resp.code} body_len=${body.length}")
                val type = object : com.google.gson.reflect.TypeToken<List<com.feder.compose.ui.screen.MsgItem>>() {}.type
                logWs("ProfileMedia: PARSING")
                val messages: List<com.feder.compose.ui.screen.MsgItem> = gson.fromJson(body, type) ?: emptyList()
                logWs("ProfileMedia: PARSED ${messages.size}")
                val urls = messages.flatMap { it.imageUrls }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .reversed()
logWs("ProfileMedia: URLS=${urls.size}")
                profileMediaUrls = urls
                profileMessages = messages
            } catch (e: Exception) {
                logWs("ProfileMedia FAIL: ${e.javaClass.simpleName}: ${e.message}\n${e.stackTraceToString().take(600)}")
                profileMediaUrls = emptyList()
            }
        }
    }

    init { 
        loginAndLoad()
    }

    var wsStatus by mutableStateOf("")

    private var wsConnected = false
    private fun connectWebSocket() {
        if (wsConnected) return
        wsConnected = true
        try {
            val logJson = gson.toJson(mapOf("log" to "WS_MAIN: connectWebSocket called, token=${token.take(20)}"))
            val logBody = logJson.toRequestBody("application/json".toMediaType())
            client.newCall(Request.Builder().url("$server/api/logs").post(logBody).build()).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) { response.close() }
            })
        } catch (_: Exception) {}
        if (wsManager == null) {
            
            wsManager = ProWebSocket()
            
        }
        val ws = wsManager!!
        ws.onMessage = { json ->
            try {
                val obj = com.google.gson.JsonParser.parseString(json).asJsonObject
                val type = obj.get("type")?.asString ?: ""
                if (type == "reaction") {
                    val mid = obj.get("message_id")?.asLong ?: 0L
                    val rxArr = obj.get("reactions")?.asJsonArray
                    if (mid > 0L && rxArr != null) {
                        val rxStr = rxArr.toString()
                        android.util.Log.d("MainActivity", "WS REACTION: mid=$mid rx=$rxStr")
                        _reactionUpdates.tryEmit(Pair(mid, rxStr))
                        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                            try { repository?.updateReactions(mid, rxStr) } catch (_: Exception) {}
                        }
                    }
                } else if (type == "user_online" || type == "user_offline") {
                    val username = obj.get("username")?.asString
                    val isOnline = type == "user_online"
                    if (username != null) {
                        chats = chats.map { chat ->
                            if (chat.username == username) chat.copy(online = isOnline) else chat
                        }
                    }
                } else {
                    val sender = obj.get("from_user")?.asString ?: "unknown"
                    val msgText = obj.get("text")?.asString ?: ""
                    val timeVal = try {
                    (obj.get("time")?.asString?.toLongOrNull() ?: obj.get("time")?.asLong ?: (System.currentTimeMillis() / 1000)) ?: (System.currentTimeMillis() / 1000)
                } catch (e: Exception) {
                    System.currentTimeMillis() / 1000
                }
                    val msgId = obj.get("id")?.asInt ?: 0
                    val wsType = obj.get("message_type")?.takeIf { !it.isJsonNull }?.asString ?: ""
                    val wsImgsRaw = obj.get("image_urls")?.takeIf { !it.isJsonNull }?.asString ?: ""
                    val wsFirstImg = wsImgsRaw.trim().trim('[', ']', '"', ' ').substringBefore(",").trim().trim('"').substringAfterLast('/')
                    val wsPreviewText = if (msgText.isNotEmpty()) msgText else if (wsType == "sticker") "Sticker" else ""
                    val wsPreviewImg = if (msgText.isNotEmpty() || wsType == "sticker") "" else wsFirstImg
                    val wsPreviewCount = if (wsPreviewImg.isNotEmpty()) 1 else 0
                    val peer = if (sender == currentUsername) (obj.get("to_user")?.takeIf { !it.isJsonNull }?.asString ?: sender) else sender
                    val updatedChats = chats.map { chat ->
                        if (chat.username == peer) {
                            chat.copy(
                                lastMessage = wsPreviewText,
                                lastImageUrl = wsPreviewImg,
                                lastImageCount = wsPreviewCount,
                                lastFrom = sender,
                                timestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date((timeVal ?: System.currentTimeMillis() / 1000) * 1000)),
                                unread = if (selectedChat != peer) chat.unread + 1 else chat.unread
                            )
                        } else chat
                    }
                    chats = updatedChats.sortedByDescending { it.timestamp }
                    lastMsgStatuses = lastMsgStatuses + (peer to "sent")
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                        repository?.let { repo ->
                            repo.saveMessage(
                                com.feder.compose.data.entity.MessageEntity(
                                    id = msgId.toLong(),
                                    fromUser = sender,
                                    toUser = currentUsername,
                                    text = msgText,
                                    timeVal = timeVal,
                                    isRead = selectedChat == sender
                                )
                            )
                            repo.updateLastMessage(sender, msgText, timeVal)
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "WS message parse error: ${e.message}")
            }
        }
        if (token.isNotEmpty()) { ws.connect(currentUsername, token) } else { android.util.Log.e("WS_MAIN", "Token is empty, cannot connect") }
        
        try {
            val logJson = gson.toJson(mapOf("log" to "WS_MAIN: ws.connect called, token=${token.take(20)}"))
            val logBody = logJson.toRequestBody("application/json".toMediaType())
            client.newCall(Request.Builder().url("$server/api/logs").post(logBody).build()).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) { response.close() }
            })
        } catch (_: Exception) {}
    }
    fun login(u: String, p: String, s: String) {
        serverIp = s.ifBlank { "2.26.71.102" }; loginUser = u; loginPass = p
        authError = null; authLoading = true
        prefs.edit().putString("server_ip", serverIp).putString("username", u).putString("password", p).apply()
        loginAndLoad()
    }
    fun register(u: String, p: String, s: String) {
        serverIp = s.ifBlank { "2.26.71.102" }
        authLoading = true; authError = null
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val json = gson.toJson(mapOf("username" to u, "password" to p, "name" to u))
                val resp = client.newCall(Request.Builder().url("$server/api/register")
                    .post(json.toRequestBody("application/json".toMediaType())).build()).execute()
                val body = resp.body?.string() ?: ""
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    if (resp.isSuccessful) { login(u, p, serverIp) }
                    else { authLoading = false; authError = org.json.JSONObject(body).optString("error", "register failed") }
                }
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { authLoading = false; authError = "Сервер недоступен" }
            }
        }
    }
    fun loginAndLoad() {
        if (loginUser.isEmpty()) return
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            // 1. Загружаем из Room (работает оффлайн)
            repository?.let { repo ->
                val cachedChats = repo.getChats()
                if (cachedChats.isNotEmpty() && !wsListApplied) {
                    val mapped = cachedChats.map { entity ->
                        ChatItem(
                            username = entity.username,
                            name = entity.name,
                            unread = entity.unread,
                            avatarColor = entity.avatarColor ?: "#FF6B6B",
                            avatarUrl = entity.avatarUrl,
                            online = entity.online,
                            isMuted = entity.isMuted,
                            lastSeen = entity.lastSeen ?: 0L,
                            lastMessage = entity.lastMessage,
                            timestamp = entity.lastTime?.toString() ?: "",
                            timeVal = entity.lastTime ?: 0L,
                            isGroup = entity.isGroup,
                            groupType = entity.groupType.ifEmpty { if (entity.username.startsWith("channel:")) "channel" else if (entity.username.startsWith("group:")) "group" else if (entity.isGroup) "group" else "" }
                        )
                    }.map { chat ->
                        if (chat.isGroup && !chat.username.startsWith("channel:") && !chat.username.startsWith("group:")) {
                            chat.copy(username = "group:${chat.username}")
                        } else chat
                    }.sortedWith(compareByDescending<ChatItem> { it.isPinned || it.username in pinnedChats }.thenByDescending { it.timestamp })
                    // Saved Messages — всегда первым
                    val saved = mapped.filter { it.username == "saved_messages" }
                    val rest = mapped.filter { it.username != "saved_messages" }
                    chats = saved + rest
                    // Загружаем статусы последних сообщений
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                        repository?.let { repo ->
                            val statuses = mutableMapOf<String, String>()
                            chats.forEach { chat ->
                                val msgs = repo.getMessages(currentUsername, chat.username)
                                if (msgs.isNotEmpty()) {
                                    val last = msgs.last()
                                    statuses[chat.username] = if (last.isRead) "read" else "sent"
                                }
                            }
                            lastMsgStatuses = statuses
                        }
                    }
                    logWs("ROOM_APPLIED: " + chats.joinToString(",") { it.username })
                    isLoading = false
                }
            }
            // 2. Пробуем обновить с сервера
            try {
                withContext(Dispatchers.IO) {
                    val json = gson.toJson(LoginRequest(loginUser, loginPass))
                    val body = json.toRequestBody("application/json".toMediaType())
                    val request = Request.Builder().url("$server/api/login").post(body).build()
                    val response = client.newCall(request).execute()
                    val rawBody = response.body?.string() ?: ""
                    val lr = gson.fromJson(rawBody, LoginResponse::class.java)
                    token = lr.accessToken
                    val canon = org.json.JSONObject(rawBody).optString("username", loginUser)
                    if (canon.isNotEmpty() && canon != currentUsername) {
                        // Смена аккаунта — чистим локальный кэш
                        database?.clearAllTables()
                        chats = emptyList()
                        pinnedChats = emptySet()
                    }
                    currentUsername = canon
                    loginUser = canon
                    prefs.edit().putString("token", token).putString("username", canon).apply()
                    authLoading = false
                }
                connectWebSocket()
                loadChats()
                loadMyProfile()
            } catch (e: Exception) { 
                if (chats.isEmpty()) error = "Сервер недоступен"
                isLoading = false 
            }
        }
    }
    private var chatsWsManager: ProWebSocket? = null
    private var wsListApplied = false
    
    private fun loadChats() {
        android.util.Log.d("LOADCHATS", "=== loadChats() called, token=${token.take(10)}, chats.size=${chats.size} ===")
        // HTTP чатов + историй сразу (убирает мигание бейджей и колец)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = "$server/api/chats?user=${currentUsername}"
                val req = okhttp3.Request.Builder().url(url)
                    .addHeader("Authorization", "Bearer $token").build()
                val resp = okhttp3.OkHttpClient().newCall(req).execute()
                val body = resp.body?.string() ?: "[]"
                val typeToken = object : com.google.gson.reflect.TypeToken<List<ChatItem>>() {}.type
                val loadedChats = gson.fromJson<List<ChatItem>>(body, typeToken)
                val feed = try {
                    com.feder.compose.stories.StoryApi.fetchFeed(currentUsername, token)
                } catch (e: Exception) { emptyList() }
                withContext(Dispatchers.Main) {
                    wsListApplied = true
                    chats = loadedChats.map { it.copy(isMuted = it.username in mutedUsers) }
                    if (feed.isNotEmpty()) storiesFeed = feed
                    isLoading = false
                    android.util.Log.d("LOADCHATS", "HTTP applied: ${chats.size} chats, stories: ${storiesFeed.size}")
                    syncAllMessages()  // Автозагрузка сообщений для всех чатов
                }
            } catch (e: Exception) {
                android.util.Log.e("LOADCHATS", "HTTP failed: ${e.message}")
            }
        }
        // Загружаем из Room
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            repository?.let { repo ->
                val cachedChats = repo.getChats()
                android.util.Log.d("LOADCHATS", "Room cachedChats.size=${cachedChats.size}")
                if (cachedChats.isNotEmpty() && !wsListApplied) {
                    chats = cachedChats.map { entity ->
                        ChatItem(
                            username = entity.username,
                            name = entity.name,
                            unread = entity.unread,
                            avatarColor = entity.avatarColor ?: "#FF6B6B",
                            avatarUrl = entity.avatarUrl,
                            online = entity.online,
                            isMuted = entity.isMuted,
                            lastSeen = entity.lastSeen ?: 0L,
                            lastMessage = entity.lastMessage,
                            timestamp = entity.lastTime?.toString() ?: "",
                            isGroup = entity.isGroup,
                            groupType = if (entity.username.startsWith("channel:")) "channel" else if (entity.username.startsWith("group:")) "group" else if (entity.isGroup) "group" else ""
                        )
                    }
                    // FIX: добавляем префикс если isGroup но username без префикса
                    chats = chats.map { chat ->
                        if (chat.isGroup && !chat.username.startsWith("channel:") && !chat.username.startsWith("group:")) {
                            chat.copy(username = "group:${chat.username}")
                        } else chat
                    }
                    isLoading = false
                }
            }
        }
        
        // Подключаемся к 8008 для списка чатов
        if (chatsWsManager == null) {
            chatsWsManager = ProWebSocket()
        }
        val chatsWs = chatsWsManager!!
        
        // HTTP-fallback если WS не ответил за 3 сек
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            kotlinx.coroutines.delay(3000)
            if (!wsListApplied) {
                android.util.Log.d("LOADCHATS", "WS timeout — HTTP fallback")
                try {
                    val url = "$server/api/chats?user=${currentUsername}"
                    val req = okhttp3.Request.Builder().url(url)
                        .addHeader("Authorization", "Bearer $token").build()
                    val resp = okhttp3.OkHttpClient().newCall(req).execute()
                    val body = resp.body?.string() ?: "[]"
                    val typeToken = object : com.google.gson.reflect.TypeToken<List<ChatItem>>() {}.type
                    val loadedChats = gson.fromJson<List<ChatItem>>(body, typeToken)
                    wsListApplied = true
                    chats = loadedChats.map { it.copy(isMuted = it.username in mutedUsers) }
                    isLoading = false
                    android.util.Log.d("LOADCHATS", "HTTP fallback applied: ${chats.size} chats")
                } catch (e: Exception) {
                    android.util.Log.e("LOADCHATS", "HTTP fallback failed: ${e.message}")
                }
            }
        }

        chatsWs.onMessage = { json ->
            try {
                val obj = com.google.gson.JsonParser.parseString(json).asJsonObject
                val type = obj.get("type")?.asString ?: ""
                logWs("CHATSWS_RAW_B64: " + android.util.Base64.encodeToString(json.take(800).toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP))
                
                if (type == "chats_list") {
                    val data = obj?.getAsJsonArray("data") ?: com.google.gson.JsonArray()
                    val typeToken = object : com.google.gson.reflect.TypeToken<List<ChatItem>>() {}.type
                    val loadedChats = gson.fromJson<List<ChatItem>>(data, typeToken).map { it.copy(createdBy = it.createdBy ?: "", groupType = it.groupType ?: "", chatType = it.chatType ?: "", isGroup = it.isGroup == true) }
                    wsListApplied = true
                    chats = loadedChats.map { it.copy(groupType = if (it.chatType == "channel" || it.groupType == "channel" || it.username.startsWith("channel:")) "channel" else if (it.chatType == "group" || it.isGroup || it.username.startsWith("group:")) "group" else it.groupType) }
                    // Синхронизируем локальные пины с сервером
                    pinnedChats = loadedChats.filter { it.isPinned }.map { it.username }.toSet()
                    logWs("CHATS_APPLIED: " + chats.joinToString(",") { it.username + "=" + it.groupType })
                    isLoading = false
                    // === PREFETCH_GROUP_MEMBERS_V1 ===
                    // Один раз грузим участников всех групп в кэш.
                    // GroupInfoScreen потом рендерит мгновенно из памяти (как Contacts).
                    viewModelScope.launch(Dispatchers.IO) {
                        loadedChats.filter { it.isGroup }.forEach { chat ->
                            val gname = chat.username.removePrefix("channel:").removePrefix("group:")
                            try {
                                val url = "http://2.26.71.102:8002/api/group/info?name=" +
                                    java.net.URLEncoder.encode(gname, "UTF-8")
                                val req = okhttp3.Request.Builder().url(url)
                                    .addHeader("Authorization", "Bearer $token").build()
                                val resp = okhttp3.OkHttpClient().newCall(req).execute()
                                val body = resp.body?.string() ?: "{}"
                                val json = org.json.JSONObject(body)
                                val arr = json.optJSONArray("members") ?: org.json.JSONArray()
                                val list = mutableListOf<String>()
                                for (i in 0 until arr.length()) list.add(arr.getString(i))
                                groupMembersCache[gname] = list
                                groupInfoCache[gname] = json
                            } catch (_: Exception) {}
                        }
                    }
                    // === /PREFETCH_GROUP_MEMBERS_V1 ===
                    
                    // Сохраняем в Room (в корутине)
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                        repository?.let { repo ->
                            val chatEntities = loadedChats.map { chat ->
                                com.feder.compose.data.entity.ChatEntity(
                                    username = chat.username,
                                    name = chat.name,
                                    avatarUrl = chat.avatarUrl,
                                    avatarColor = chat.avatarColor,
                                    lastMessage = chat.lastMessage,
                                    lastTime = chat.timestamp?.toLongOrNull() ?: chat.timeVal ?: (System.currentTimeMillis() / 1000),
                                    unread = chat.unread,
                                    isMuted = chat.isMuted,
                                    online = chat.online,
                                    lastSeen = chat.lastSeen,
                                    isGroup = chat.isGroup,
                                    groupType = chat.groupType ?: ""
                                )
                            }
                            repo.saveChats(chatEntities)
                        }
                    }
                }
                
                if (type == "chat_update") {
                    val username = obj.get("username")?.asString ?: ""
                    val lastMessage = obj.get("lastMessage")?.asString ?: ""
                    val timeVal = obj.get("time")?.asLong ?: System.currentTimeMillis() / 1000
                    
                    chats = chats.map { chat ->
                        if (chat.username == username) {
                            chat.copy(
                                lastMessage = lastMessage,
                                timestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date((timeVal ?: System.currentTimeMillis() / 1000) * 1000))
                            )
                        } else chat
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ChatsWS", "Parse error: ${e.message}")
                logWs("CHATS_PARSE_ERROR: ${e.javaClass.simpleName}: ${e.message}")
            }
        }
        
        if (token.isNotEmpty()) {
            try {
                android.util.Log.d("LOADCHATS", "Connecting to WS 8008...")
                chatsWs.connect(currentUsername, token, "2.26.71.102", 8008)
            } catch (e: Exception) {
                android.util.Log.e("ChatsWS", "Cannot connect to 8008: ${e.message}")
                isLoading = false
            }
            // HTTP: всегда обновляем время чатов через REST (WS не даёт time для групп/saved)
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                kotlinx.coroutines.delay(3000)
                android.util.Log.d("LOADCHATS", "HTTP refresh: updating chat times...")
                try {
                    withContext(kotlinx.coroutines.Dispatchers.IO) {
                        val req = okhttp3.Request.Builder()
                            .url("$server/api/chats?user=${currentUsername}")
                            .addHeader("Authorization", "Bearer $token").build()
                        val resp = client.newCall(req).execute()
                        val body = resp.body?.string() ?: "[]"
                        android.util.Log.d("LOADCHATS", "HTTP refresh response len=${body.length}")
                        val typeToken = object : com.google.gson.reflect.TypeToken<List<ChatItem>>() {}.type
                        val httpChats = gson.fromJson<List<ChatItem>>(body, typeToken) ?: emptyList()
                        if (httpChats.isNotEmpty()) {
                            // Сохраняем в Room
                            repository?.let { repo ->
                                httpChats.forEach { chat ->
                                    repo.saveChat(
                                        com.feder.compose.data.entity.ChatEntity(
                                            username = chat.username,
                                            name = chat.name,
                                            avatarUrl = chat.avatarUrl,
                                            avatarColor = chat.avatarColor,
                                            lastMessage = chat.lastMessage,
                                            lastTime = chat.timeVal,
                                            unread = chat.unread,
                                            isMuted = chat.isMuted,
                                            online = chat.online,
                                            lastSeen = chat.lastSeen,
                                            isGroup = chat.isGroup,
                                            groupType = chat.groupType ?: ""
                                        )
                                    )
                                }
                            }
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                if (chats.isEmpty()) {
                                    chats = httpChats.map { it.copy(isMuted = it.username in mutedUsers) }
                                } else {
                                    // Обновляем время существующих чатов из HTTP
                                    val httpMap = httpChats.associateBy { it.username }
                                    chats = chats.map { existing ->
                                        val fresh = httpMap[existing.username]
                                        if (fresh != null && fresh.timeVal > 0 && fresh.timeVal >= existing.timeVal) {
                                            existing.copy(timeVal = fresh.timeVal, timestamp = fresh.timestamp, lastMessage = fresh.lastMessage ?: "", lastImageUrl = fresh.lastImageUrl ?: "", lastImageCount = fresh.lastImageCount, lastFrom = fresh.lastFrom ?: existing.lastFrom)
                                        } else existing
                                    }
                                    // Добавляем новые чаты которых нет в WS
                                    val existingNames = chats.map { it.username }.toSet()
                                    val newChats = httpChats.filter { it.username !in existingNames }
                                    if (newChats.isNotEmpty()) {
                                        chats = chats + newChats.map { it.copy(isMuted = it.username in mutedUsers) }
                                    }
                                }
                                isLoading = false
                                android.util.Log.d("LOADCHATS", "HTTP refresh done: ${httpChats.size} chats, times updated")
                            }
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("LOADCHATS", "HTTP refresh failed: ${e.message}")
                }
            }
        } else {
            android.util.Log.e("LOADCHATS", "Token is EMPTY, cannot connect to 8008")
            isLoading = false
        }
    }


    fun sendLogToServer(message: String) {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val json = org.json.JSONObject().apply { put("log", message) }
                val request = okhttp3.Request.Builder()
                    .url("$server/api/logs")
                    .post(json.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                client.newCall(request).execute().close()
            } catch (_: Exception) {}
        }
    }

    fun updateProfileField(field: String, value: String) {
    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
        try {
            val json = org.json.JSONObject().apply { put("user", currentUsername); put(field, value) }
            val req = okhttp3.Request.Builder().url("$server/api/user/update").addHeader("Authorization", "Bearer $token").put(json.toString().toRequestBody("application/json".toMediaType())).build()
            val resp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { client.newCall(req).execute() }
            resp.close()
            loadMyProfile(); loadChats()
        } catch (e: Exception) { android.util.Log.e("FederVM", "updateProfileField: ${e.message}") }
    }
}

fun loadMyProfile() {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            try {
                val request = okhttp3.Request.Builder()
                    .url("$server/api/user/${currentUsername}")
                    .header("Authorization", "Bearer $token")
                    .build()
                val response = withContext(Dispatchers.IO) { client.newCall(request).execute() }
                val body = response.body?.string()
                response.close()
                if (body != null) {
                    val json = org.json.JSONObject(body)
                    myPhone = json.optString("phone", null)
                    myName = json.optString("name", null)
                    myAvatarUrl = json.optString("avatar_url", null)
                    myBio = json.optString("bio", "")
                    prefs.edit().putString("my_phone", myPhone ?: "").putString("my_bio", myBio).putString("my_name", myName ?: "").apply()
                    myAvatarUrl?.let { url ->
                        prefs.edit().putString("my_avatar_url", url).apply()
                    }
                    sendLogToServer("FederAvatar: loadMyProfile response: $body")
                    android.util.Log.d("FederVM", "loadMyProfile: avatarUrl=$myAvatarUrl")
                }
            } catch (e: Exception) {
                android.util.Log.e("FederVM", "loadMyProfile: ${e.message}")
            }
        }
    }

    fun logout() {
        // Полный сброс сессии
        prefs.edit().remove("token").remove("username").remove("password").apply()
        token = ""
        currentUsername = ""
        loginUser = ""
        loginPass = ""
        chats = emptyList()
        pinnedChats = emptySet()
        selectedChat = null
        showSavedProfile = false
        isLoading = false
        error = null
        wsManager?.close()
        chatsWsManager?.close()
        wsManager = null
        chatsWsManager = null
        android.util.Log.d("LOGOUT", "Session cleared, back to login")
    }


    // ═══ АВТОСИНХРОНИЗАЦИЯ СООБЩЕНИЙ ═══
    // После загрузки списка чатов — подгружаем последние сообщения для каждого
    // чтобы при входе с нового устройства всё было на месте (аудио, кружки, стикеры, реакции)
    private fun syncAllMessages() {
        if (chats.isEmpty() || token.isEmpty()) return
        android.util.Log.d("SYNC", "=== syncAllMessages: ${chats.size} chats ===")
        viewModelScope.launch(Dispatchers.IO) {
            val httpClient = okhttp3.OkHttpClient()
            var totalSaved = 0
            // Ограничиваем синхронизацию первыми 30 чатами, чтобы не спамить сервер
            val chatsToSync = chats.take(30)
            for (chat in chatsToSync) {
                try {
                    val url = "$server/api/messages/${chat.username}?user=$currentUsername"
                    val req = okhttp3.Request.Builder().url(url)
                        .addHeader("Authorization", "Bearer $token").build()
                    val resp = httpClient.newCall(req).execute()
                    val body = resp.body?.string() ?: "[]"
                    resp.close()
                    val type = object : com.google.gson.reflect.TypeToken<List<com.feder.compose.ui.screen.MsgItem>>() {}.type
                    val messages: List<com.feder.compose.ui.screen.MsgItem> = gson.fromJson(body, type) ?: emptyList()
                    if (messages.isNotEmpty()) {
                        val entities = messages.map { msg ->
                            // imageUrls: List<String> → JSON-строка
                            val imageUrlsJson = try {
                                if (msg.imageUrls.isNotEmpty()) gson.toJson(msg.imageUrls) else null
                            } catch (_: Exception) { null }
                            // reactions: List<Reaction> → JSON-строка
                            val reactionsJson = try {
                                if (msg.reactions.isNotEmpty()) gson.toJson(msg.reactions) else null
                            } catch (_: Exception) { null }
                            // time: String (epoch) → Long
                            val timeVal = msg.time.toLongOrNull() ?: msg.timeVal
                            com.feder.compose.data.entity.MessageEntity(
                                id = msg.id,
                                fromUser = msg.from,
                                toUser = msg.to,
                                text = msg.text,
                                timeVal = timeVal,
                                isRead = msg.status == "read",
                                messageType = msg.messageType,
                                stickerId = msg.stickerId?.takeIf { it.isNotEmpty() },
                                stickerText = msg.stickerText?.takeIf { it.isNotEmpty() },
                                isStarred = false,
                                posX = msg.posX.takeIf { it != 0f },
                                posY = msg.posY.takeIf { it != 0f },
                                imageUrls = imageUrlsJson,
                                reactionsJson = reactionsJson
                            )
                        }
                        repository?.saveMessages(entities)
                        totalSaved += entities.size
                        android.util.Log.d("SYNC", "  ${chat.username}: ${entities.size} msgs saved")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SYNC", "  ${chat.username}: failed — ${e.message}")
                }
            }
            android.util.Log.d("SYNC", "=== Total saved: $totalSaved messages ===")
        }
    }

    fun refresh() { isLoading = true; error = null; if (token.isEmpty()) loginAndLoad() else loadChats() }
    fun pullRefresh() {
        isRefreshing = true
        android.util.Log.d("Feder", "Pull refresh triggered")
        if (token.isEmpty()) loginAndLoad() else {
            loadChats()
            loadMyProfile()
        }
        isRefreshing = false
    }
    fun markChatRead(username: String) {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            repository?.markRead(username)
            // Отправляем read на сервер через HTTP
            try {
                withContext(Dispatchers.IO) {
                    val request = Request.Builder()
                        .url("$server/api/mark_read/$username")
                        .header("Authorization", "Bearer $token")
                        .post("".toRequestBody("application/json".toMediaType()))
                        .build()
                    client.newCall(request).execute().close()
                }
            } catch (_: Exception) { }
            chats = chats.map { chat ->
                if (chat.username == username) chat.copy(unread = 0) else chat
            }
        }
    }

    fun deleteChat(username: String) {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            // 1. Мгновенно убираем из UI
            chats = chats.filter { it.username != username }

            // 2. Удаляем из Room
            try {
                withContext(Dispatchers.IO) {
                    repository?.deleteConversation(username, currentUsername)
                }
            } catch (_: Exception) { }

            // 3. Просим сервер удалить (для нас)
            try {
                withContext(Dispatchers.IO) {
                    // Если это группа (username в формате "group:ИМЯ" или isGroup) →
                    // удаляем через /api/group/leave, чтобы убрать из group_members
                    val isGroupChat = username.startsWith("group:") ||
                        chats.none { it.username == username } == false &&
                        chats.firstOrNull { it.username == username }?.isGroup == true

                    if (isGroupChat) {
                        val groupName = if (username.startsWith("channel:") || username.startsWith("group:")) username.removePrefix("channel:").removePrefix("group:") else username
                        val body = "{\"name\":\"$groupName\",\"user\":\"${currentUsername}\"}"
                        val request = Request.Builder()
                            .url("$server/api/group/leave")
                            .header("Authorization", "Bearer $token")
                            .post(body.toRequestBody("application/json".toMediaType()))
                            .build()
                        client.newCall(request).execute().close()
                    } else {
                        val body = "{\"to_user\":\"$username\",\"mode\":\"me\"}"
                        val request = Request.Builder()
                            .url("$server/api/chat/delete")
                            .header("Authorization", "Bearer $token")
                            .post(body.toRequestBody("application/json".toMediaType()))
                            .build()
                        client.newCall(request).execute().close()
                    }
                }
            } catch (_: Exception) { }
        }
    }
fun uploadAvatar(input: java.io.InputStream) {
        sendLogToServer("FederAvatar: uploadAvatar called")
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            try {
                val me = currentUsername
                val uploaded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    FederFileUploader.uploadPhoto(input, "avatar_$me.jpg", token, me)
                }
                input.close()
                sendLogToServer("FederAvatar: uploaded=$uploaded")
                if (uploaded == null) { android.util.Log.e("FederVM", "avatar upload null"); return@launch }
                val full = when {
                    uploaded.startsWith("http") -> uploaded
                    uploaded.startsWith("/") -> "http://2.26.71.102:8012$uploaded"
                    else -> "http://2.26.71.102:8012/uploads/$uploaded"
                }
                val json = org.json.JSONObject().apply {
                    put("username", me); put("user", me)
                    put("avatar_url", full); put("avatar", full)
                }
                val req = okhttp3.Request.Builder()
                    .url("http://2.26.71.102:8002/api/user/update")
                    .addHeader("Authorization", "Bearer $token")
                    .put(json.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                val resp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { client.newCall(req).execute() }
                val code = resp.code
                val rb = resp.body?.string() ?: ""
                resp.close()
                sendLogToServer("FederAvatar: PUT response: code=$code body=$rb")
                android.util.Log.d("FederVM", "avatar update: $code $rb")
                if (code == 200) {
                    myAvatarUrl = full
                    prefs.edit().putString("my_avatar_url", full).apply()
                    // Обновляем также в списке чатов (для нижней аватарки в навбаре)
                    chats = chats.map { 
                        if (it.username == me) it.copy(avatarUrl = full) else it 
                    }
                    sendLogToServer("FederAvatar: myAvatarUrl updated to: $full")
                    android.util.Log.d("FederVM", "avatar updated: $full")
                }
                pullRefresh()
            } catch (e: Exception) {
                android.util.Log.e("FederVM", "uploadAvatar: ${e.message}")
            }
        }
    }

fun setGroupAvatarViaOkHttp(name: String, avatarUri: android.net.Uri, context: android.content.Context) {
    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
        try {
            sendLogToServer("GroupAvatar: change start, name=$name")
            val uploaded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val src = context.contentResolver.openInputStream(avatarUri) ?: return@withContext null
                val orig = android.graphics.BitmapFactory.decodeStream(src); src.close()
                if (orig == null) return@withContext null
                val max = 512
                val scale = minOf(1f, max.toFloat() / maxOf(orig.width, orig.height))
                val bmp = if (scale < 1f) android.graphics.Bitmap.createScaledBitmap(orig, (orig.width*scale).toInt().coerceAtLeast(1), (orig.height*scale).toInt().coerceAtLeast(1), true) else orig
                val bos = java.io.ByteArrayOutputStream()
                bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, bos)
                if (bmp != orig) bmp.recycle(); orig.recycle()
                FederFileUploader.uploadPhoto(java.io.ByteArrayInputStream(bos.toByteArray()), "group_avatar_${name}.jpg", token, name)
            }
            sendLogToServer("GroupAvatar: change uploaded=$uploaded")
            if (uploaded != null) {
                val fullUrl = when {
                    uploaded.startsWith("http") -> uploaded
                    uploaded.startsWith("/") -> "http://2.26.71.102:8012$uploaded"
                    else -> "http://2.26.71.102:8012/uploads/$uploaded"
                }
                val json = org.json.JSONObject().apply { put("name", name); put("user", currentUsername); put("avatar_url", fullUrl) }
                val req = okhttp3.Request.Builder().url("http://2.26.71.102:8002/api/group/set_avatar").addHeader("Authorization", "Bearer $token").post(json.toString().toRequestBody("application/json".toMediaType())).build()
                val resp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { client.newCall(req).execute() }
                sendLogToServer("GroupAvatar: change set_avatar code=${resp.code}"); resp.close()
                chats = chats.map { if (it.username == name) it.copy(avatarUrl = fullUrl) else it }
            }
        } catch (e: Exception) { sendLogToServer("GroupAvatar: change failed: ${e.message}") }
    }
}

fun createGroupViaOkHttp(name: String, members: List<String>, avatarUri: android.net.Uri? = null, context: android.content.Context? = null, onCreated: ((Int?) -> Unit)? = null) {
    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
        try {
            val json = org.json.JSONObject().apply {
                put("created_by", currentUsername)
                put("name", name)
                put("members", org.json.JSONArray(members))
            }
            val body = okhttp3.RequestBody.create(
                "application/json".toMediaType(),
                json.toString()
            )
            val req = okhttp3.Request.Builder()
                .url("http://2.26.71.102:8002/api/group/create")
                .addHeader("Authorization", "Bearer $token")
                .post(body)
                .build()
            val resp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                client.newCall(req).execute()
            }
            val ok = resp.isSuccessful
            val respBody = resp.body?.string() ?: ""
            resp.close()
            if (ok) {
                showNewGroup = false
                showGroupDetails = false
                val groupId = try {
                    org.json.JSONObject(respBody).optInt("group_id", -1).takeIf { it > 0 }
                } catch (e: Exception) { null }
                android.util.Log.d("FederVM", "Group created: $name, id=$groupId")
                onCreated?.invoke(groupId)
                // === GROUP_AVATAR_UPLOAD_V3 (sync like uploadAvatar) ===
                if (avatarUri != null) {
                    sendLogToServer("GroupAvatar: start upload, uri=$avatarUri")
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                        try {
                            sendLogToServer("GroupAvatar: decoding+compressing bitmap...")
                            val uploaded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                val src = context?.contentResolver?.openInputStream(avatarUri)
                                if (src == null) { sendLogToServer("GroupAvatar: ERROR stream is null!"); return@withContext null }
                                val orig = android.graphics.BitmapFactory.decodeStream(src)
                                src.close()
                                if (orig == null) { sendLogToServer("GroupAvatar: ERROR decode null"); return@withContext null }
                                val max = 512
                                val scale = minOf(1f, max.toFloat() / maxOf(orig.width, orig.height))
                                val bmp = if (scale < 1f) android.graphics.Bitmap.createScaledBitmap(orig, (orig.width*scale).toInt().coerceAtLeast(1), (orig.height*scale).toInt().coerceAtLeast(1), true) else orig
                                val bos = java.io.ByteArrayOutputStream()
                                bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, bos)
                                if (bmp != orig) bmp.recycle()
                                orig.recycle()
                                val bytes = bos.toByteArray()
                                sendLogToServer("GroupAvatar: compressed size=${bytes.size}")
                                FederFileUploader.uploadPhoto(java.io.ByteArrayInputStream(bytes), "group_avatar_${name}.jpg", token, name)
                            }
                            sendLogToServer("GroupAvatar: uploadPhoto returned=$uploaded")
                            if (uploaded != null) {
                                val fullUrl = when {
                                    uploaded.startsWith("http") -> uploaded
                                    uploaded.startsWith("/") -> "http://2.26.71.102:8012$uploaded"
                                    else -> "http://2.26.71.102:8012/uploads/$uploaded"
                                }
                                val json = org.json.JSONObject().apply {
                                    put("name", name)
                                    put("user", currentUsername)
                                    put("avatar_url", fullUrl)
                                }
                                val req = okhttp3.Request.Builder()
                                    .url("http://2.26.71.102:8002/api/group/set_avatar")
                                    .addHeader("Authorization", "Bearer $token")
                                    .post(json.toString().toRequestBody("application/json".toMediaType()))
                                    .build()
                                val resp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    client.newCall(req).execute()
                                }
                                val code = resp.code
                                resp.close()
                                sendLogToServer("GroupAvatar: set_avatar response code=$code")
                                chats = chats.map { if (it.username == name) it.copy(avatarUrl = fullUrl) else it }
                            }
                        } catch (e: Exception) {
                            sendLogToServer("GroupAvatar: upload failed: ${e.message}")
                        }
                    }
                }
                // === /GROUP_AVATAR_UPLOAD_V3 ===
            } else {
                android.util.Log.e("FederVM", "Group create failed: $respBody")
                onCreated?.invoke(null)
            }
        } catch (e: Exception) {
            android.util.Log.e("FederVM", "createGroup: ${e.message}")
        }
    }
}

}

class MainActivity : ComponentActivity() {
    private fun scheduleSync() {
        val request = androidx.work.PeriodicWorkRequestBuilder<SyncWorker>(15, java.util.concurrent.TimeUnit.MINUTES)
            .build()
        androidx.work.WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "sync_work",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
    private val server = "http://2.26.71.102:8002"
    private val client = OkHttpClient()

    private fun logToDb(message: String) {
        try {
            val logJson = """{"log":"$message"}"""
            val body = logJson.toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$server/api/logs")
                .post(body)
                .build()
            client.newCall(request).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) { response.close() }
            })
        } catch (_: Exception) {}
    }

    private val permissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (!allGranted) {
            android.widget.Toast.makeText(this, "Нужны разрешения для фото", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun requestMediaPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            permissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.READ_MEDIA_VIDEO
                )
            )
        } else {
            permissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                )
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        logToDb("MAIN_ACTIVITY_CREATED")
        scheduleSync()
        // Запрашиваем разрешения при первом входе
        requestMediaPermissions()
        try {
        window.statusBarColor = android.graphics.Color.parseColor("#131313")
            // Прозрачные бары для Android 11+
            setContent {
        val prefs = this@MainActivity.getSharedPreferences("feder_theme", Context.MODE_PRIVATE)
        var isDarkMode by remember { mutableStateOf(prefs.getBoolean("dark_mode", true)) }
        CompositionLocalProvider(
            LocalDarkTheme provides ThemeController(
                isDark = isDarkMode,
                onToggle = { val newValue = !isDarkMode; isDarkMode = newValue; com.feder.compose.ui.theme.updateThemeColors(newValue); prefs.edit().putBoolean("dark_mode", newValue).apply() }
            )
        ) {
            FederTheme(darkTheme = isDarkMode) {
                FederApp()
            }
        }
    }
        }
        catch (e: Exception) { Toast.makeText(this, "Ошибка запуска", Toast.LENGTH_LONG).show() }
    }
}

@Composable
fun FederApp() {
    var profileSubOpen by remember { mutableStateOf(false) }
    val viewModel: ChatViewModel = viewModel()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    if (viewModel.token.isEmpty()) {
        LoginScreen(
            initialServer = viewModel.serverIp,
            error = viewModel.authError,
            loading = viewModel.authLoading,
            onLogin = { s, u, p -> viewModel.login(u, p, s) },
            onRegister = { s, u, p -> viewModel.register(u, p, s) },
            onQr = { }
        )
        return
    }
    LaunchedEffect(Unit) {
        val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val callback = object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                viewModel.pullRefresh()
            }
        }
        cm.registerDefaultNetworkCallback(callback)
    }
    LaunchedEffect(Unit) { viewModel.initDatabase(context) }
    // ─── FEATURE_CHAT_MUTES: загрузка mute-списка ───
    LaunchedEffect(viewModel.token) {
        if (viewModel.token.isNotEmpty()) {
            try {
                val url = "http://2.26.71.102:8002/api/mute/list?user=${viewModel.currentUsername}"
                val req = okhttp3.Request.Builder().url(url)
                    .addHeader("Authorization", "Bearer ${viewModel.token}")
                    .build()
                val resp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    okhttp3.OkHttpClient().newCall(req).execute()
                }
                val body = resp.body?.string() ?: "{}"
                val json = org.json.JSONObject(body)
                val arr = json.optJSONArray("mutes")
                if (arr != null) {
                    val mutedSet = mutableSetOf<String>()
                    for (i in 0 until arr.length()) mutedSet.add(arr.optString(i))
                    viewModel.mutedUsers = mutedSet
                    viewModel.chats = viewModel.chats.map { chat ->
                        chat.copy(isMuted = chat.username in mutedSet)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("MUTE", "load list: ${e.message}")
            }
        }
    }
    LaunchedEffect(viewModel.token) {
        if (viewModel.token.isNotEmpty()) {
            viewModel.storiesFeed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                StoryApi.fetchFeed(viewModel.currentUsername, viewModel.token)
            }
        }
    }

    var showStorySheet by remember { mutableStateOf(false) }
    var showStoryCamera by remember { mutableStateOf(false) }
    var storySheetFull by remember { mutableStateOf(false) }
    val storyCtx = LocalContext.current
    if (showStoryCamera) {
        Box(Modifier.fillMaxSize().zIndex(1f)) {
            StoryCameraScreen(
                onBack = { showStoryCamera = false },
                onOpenGallery = { showStoryCamera = false; storySheetFull = true; showStorySheet = true }
            )
        }
    }
    if (showStorySheet) {
        MediaPickSheet(
            initialFull = storySheetFull,
            onDismiss = { showStorySheet = false; storySheetFull = false; viewModel.isUploadingStory = false },
            onPick = { uri ->
                showStorySheet = false
                viewModel.isUploadingStory = true
                kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    val result = StoryPicker.uploadUri(storyCtx, uri, viewModel.currentUsername, viewModel.token)
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        viewModel.isUploadingStory = false
                        if (result is StoryPicker.Result.Success) {
                            viewModel.storiesFeed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                StoryApi.fetchFeed(viewModel.currentUsername, viewModel.token)
                            }
                        }
                    }
                }
            }
        )
    }
    val storyPicker = StoryPicker.rememberStoryPicker(
        user = viewModel.currentUsername,
        token = viewModel.token,
        onResult = { result ->
            viewModel.isUploadingStory = false
            when (result) {
                is StoryPicker.Result.Success -> {
                    android.util.Log.d("Feder", "Story uploaded: ${result.filename}")
                    kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) {
                        viewModel.storiesFeed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            StoryApi.fetchFeed(viewModel.currentUsername, viewModel.token)
                        }
                    }
                }
                is StoryPicker.Result.Error -> {
                    android.util.Log.e("Feder", "Upload error: ${result.message}")
                }
            }
        }
    )
    LaunchedEffect(viewModel.selectedProfile) {
        viewModel.selectedProfile?.let { uname ->
            if (uname != "saved_messages") {
                viewModel.loadProfileMedia(uname)
            } else {
                viewModel.profileMediaUrls = emptyList()
                viewModel.profileMessages = emptyList()
            }
        }
    }
    LaunchedEffect(viewModel.showSavedProfile) {
        if (viewModel.showSavedProfile) {
            viewModel.loadProfileMedia(viewModel.currentUsername)
        }
    }
    LaunchedEffect(viewModel.wsStatus) {
        if (viewModel.wsStatus.isNotEmpty()) {
            Toast.makeText(context, "WS: ${viewModel.wsStatus}", Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(viewModel.error) { viewModel.error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() } }
    LaunchedEffect(com.feder.compose.ui.screen.openChatRequest) {
        com.feder.compose.ui.screen.openChatRequest?.let { uname ->
            viewModel.selectedChat = uname
            com.feder.compose.ui.screen.openChatRequest = null
        }
    }
    
    // Если открыт чат или настройки — показываем без шапки
    if (viewModel.selectedChat != null || viewModel.selectedProfile != null || viewModel.showSavedProfile || viewModel.showNewGroup || viewModel.showNewChannel || viewModel.showGroupDetails || viewModel.showGroupInfo != null || viewModel.showAddMembers != null || viewModel.showGroupMembers != null) {
        Box(Modifier.fillMaxSize().background(Background)) {
            when {
                viewModel.showAddMembers != null -> {
                    AddMembersScreen(
                        groupName = viewModel.showAddMembers!!.removePrefix("channel:").removePrefix("group:"),
                        existingMembers = emptyList(),
                        contacts = viewModel.chats.filter {
                            it.username != viewModel.currentUsername && it.username != "123" && it.username != "saved_messages"
                        },
                        myUsername = viewModel.currentUsername,
                        token = viewModel.token,
                        onBack = { viewModel.showAddMembers = null; viewModel.showGroupInfo = null },
                        onAdded = {
                            viewModel.showAddMembers = null
                            viewModel.showGroupInfo = viewModel.selectedChat
                            viewModel.groupReloadCounter += 1
                        }
                    )
                }
                viewModel.showGroupEdit != null -> {
                    GroupEditScreen(
                        groupName = viewModel.showGroupEdit!!.removePrefix("channel:").removePrefix("group:"),
                        myUsername = viewModel.currentUsername,
                        token = viewModel.token,
                        onBack = { viewModel.showGroupEdit = null },
                        onSaved = { viewModel.showGroupEdit = null; viewModel.groupReloadCounter++ }
                    )
                }
                viewModel.showGroupInfo != null -> {
                    val ctxForGroupAvatar = androidx.compose.ui.platform.LocalContext.current.applicationContext
                    GroupInfoScreen(
                            onSetAvatar = { uri -> viewModel.setGroupAvatarViaOkHttp(viewModel.showGroupInfo ?: "", uri, ctxForGroupAvatar) },
                        groupName = viewModel.showGroupInfo!!.removePrefix("channel:").removePrefix("group:"),
                        myUsername = viewModel.currentUsername,
                        token = viewModel.token,
                        reloadKey = viewModel.groupReloadCounter,
                        onBack = { viewModel.showGroupInfo = null },
                        onMembersChanged = { viewModel.showGroupInfo = null },
                        onAddMembers = {
                            viewModel.showAddMembers = viewModel.showGroupInfo
                            viewModel.showGroupInfo = null
                        },
                        onMemberClick = { username ->
                            viewModel.selectedProfile = username
                            viewModel.showGroupInfo = null
                        },
                        onMessage = {
                            viewModel.selectedChat = viewModel.showGroupInfo
                            viewModel.showGroupInfo = null
                        },
                        isMuted = false,
                        onMuteToggle = { /* TODO mute toggle */ },
                        onVideoCall = { /* TODO video call */ },
                        onMemberLongClick = { /* handled inline in GroupInfoScreen */ },
                        onEdit = { viewModel.showGroupEdit = viewModel.showGroupInfo; viewModel.showGroupInfo = null },
                        onOpenMembers = {
                            viewModel.showGroupMembers = viewModel.showGroupInfo
                            viewModel.showGroupInfo = null
                        },
                        groupMembersCache = viewModel.groupMembersCache,
                        groupInfoCache = viewModel.groupInfoCache
                    )
                }
                viewModel.showGroupMembers != null -> {
                    val gName = viewModel.showGroupMembers!!.removePrefix("channel:").removePrefix("group:")
                    GroupMembersScreen(
                        groupName = gName,
                        myUsername = viewModel.currentUsername,
                        token = viewModel.token,
                        onBack = { viewModel.showGroupMembers = null },
                        onAddMembers = {
                            viewModel.showAddMembers = viewModel.showGroupMembers
                            viewModel.showGroupMembers = null
                        },
                        onMemberClick = { username ->
                            viewModel.selectedProfile = username
                            viewModel.showGroupMembers = null
                        },
                        onMemberLongClick = { /* handled */ },
                        members = viewModel.groupMembersCache?.get(gName) ?: emptyList(),
                        ownerName = "",
                        isOwner = true
                    )
                }
                viewModel.showNewChannel -> {
                    val appCtxForChannel = androidx.compose.ui.platform.LocalContext.current.applicationContext
                    if (viewModel.channelStep == 2) {
                    com.feder.compose.ui.screen.CreateChannelScreen(
                        onBack = { viewModel.channelStep = 1 },
                        onNext = { name, isPrivate, avatarUri ->
                            viewModel.showNewChannel = false
                            viewModel.channelStep = 0
                            viewModel.sendLogToServer("ChannelCreate: name=$name avatarUri=$avatarUri")
                            viewModel.createGroupViaOkHttp("channel:$name", viewModel.pendingGroupMembers.map { it.username }, avatarUri, context = appCtxForChannel) { groupId ->
                                val uname = "channel:$name"
                                val addLocal = {
                                    if (viewModel.chats.none { it.username == uname }) {
                                        viewModel.chats.firstOrNull()?.let { base ->
                                            viewModel.chats = viewModel.chats + base.copy(
                                                username = uname, name = name, isGroup = true,
                                                groupType = "channel", chatType = "channel", avatarUrl = ""
                                            )
                                        }
                                    }
                                }
                                addLocal()
                                viewModel.selectedChat = uname
                                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                                    repeat(40) {
                                        kotlinx.coroutines.delay(500)
                                        viewModel.pullRefresh()
                                        val server = viewModel.chats.find { it.name == name && it.username != uname && (it.username.startsWith("channel:") || it.chatType == "channel") }
                                        if (server != null) {
                                            viewModel.chats = viewModel.chats.filter { it.username != uname }
                                            viewModel.selectedChat = server.username
                                            return@launch
                                        }
                                        addLocal()
                                    }
                                }
                            }
                        }
                    )
                    } else {
                        NewChannelScreen(
                            contacts = viewModel.chats.filter {
                                it.username != viewModel.currentUsername && it.username != "123" && it.username != "saved_messages" &&
                                    !it.isGroup && !it.username.startsWith("group:") && !it.username.startsWith("channel:") &&
                                    it.chatType != "channel" && it.groupType != "channel" && it.groupType != "group"
                            },
                            myUsername = viewModel.currentUsername,
                            onBack = { viewModel.showNewChannel = false; viewModel.channelStep = 0 },
                            onContinue = { subs ->
                                viewModel.pendingGroupMembers = subs
                                viewModel.channelStep = 2
                            }
                        )
                    }
                }
                viewModel.showNewGroup -> {
                    NewGroupScreen(
                        contacts = viewModel.chats.filter {
                            it.username != viewModel.currentUsername && it.username != "123" && it.username != "saved_messages" &&
                                !it.isGroup && !it.username.startsWith("group:") && !it.username.startsWith("channel:") &&
                                it.chatType != "channel" && it.groupType != "channel" && it.groupType != "group"
                        },
                        myUsername = viewModel.currentUsername,
                        onBack = { viewModel.showNewGroup = false },
                        onContinue = { members ->
                            viewModel.pendingGroupMembers = members
                            viewModel.showNewGroup = false
                            viewModel.showGroupDetails = true
                        }
                    )
                }
                viewModel.showGroupDetails -> {
                    val appCtxForGroup = androidx.compose.ui.platform.LocalContext.current.applicationContext
                    GroupDetailsScreen(
                        members = viewModel.pendingGroupMembers,
                        myUsername = viewModel.currentUsername,
                        onBack = { viewModel.showGroupDetails = false },
                        onCreate = { name, members, avatarUri ->
                            viewModel.showGroupDetails = false
                            viewModel.showNewGroup = false
                            viewModel.pendingGroupMembers = emptyList()
                            viewModel.createGroupViaOkHttp(name, members, avatarUri, context = appCtxForGroup) { groupId ->
                                val uname = "group:$name"
                                val addLocal = {
                                    if (viewModel.chats.none { it.username == uname }) {
                                        viewModel.chats.firstOrNull()?.let { base ->
                                            viewModel.chats = viewModel.chats + base.copy(
                                                username = uname, name = name, isGroup = true,
                                                groupType = "group", chatType = "group", avatarUrl = ""
                                            )
                                        }
                                    }
                                }
                                addLocal()
                                viewModel.selectedChat = uname
                                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                                    repeat(40) {
                                        kotlinx.coroutines.delay(500)
                                        viewModel.pullRefresh()
                                        val server = viewModel.chats.find { it.name == name && it.isGroup && it.username != uname }
                                        if (server != null) {
                                            viewModel.chats = viewModel.chats.filter { it.username != uname }
                                            viewModel.selectedChat = server.username
                                            return@launch
                                        }
                                        addLocal()
                                    }
                                }
                            }
                        }
                    )
                }
                                viewModel.showSavedProfile -> {
                    com.feder.compose.ui.screen.SavedMessagesProfile(
                        onBack = { viewModel.showSavedProfile = false },
                        mediaUrls = viewModel.profileMediaUrls,
                        messages = viewModel.profileMessages,
                        myUsername = viewModel.currentUsername
                    )
                }
                viewModel.selectedProfile != null -> {
                    val prof = viewModel.chats.find { it.username == viewModel.selectedProfile }
                    TelegramContactProfile(
                        contactName = prof?.name ?: (viewModel.selectedProfile ?: ""),
                        contactUsername = viewModel.selectedProfile ?: "",
                        onBack = { viewModel.selectedProfile = null },
                        avatarUrl = prof?.avatarUrl,
                        phone = "",
                        bio = "",
                        lastSeen = if (prof?.online == true) "online" else "last seen recently",
                        mediaUrls = viewModel.profileMediaUrls,
                        messages = viewModel.profileMessages,
                        token = viewModel.token,
                        linkPreviewRepo = viewModel.linkPreviewRepository,
                        isMuted = prof?.isMuted ?: false,
                        onMessage = {
                            viewModel.selectedChat = viewModel.selectedProfile
                            viewModel.selectedProfile = null
                        },
                        onShareContact = {
                            val target = viewModel.selectedProfile ?: ""
                            val cName = prof?.name ?: target
                            val cAvatar = prof?.avatarUrl ?: ""
                            val cPhones = "Main:+7 (962) 259-98-21|Work:+7 (962) 259-98-21"
                            viewModel.selectedChat = target
                            viewModel.selectedProfile = null
                            viewModel.shareContact(target, cName, cPhones, cAvatar)
                        }
                    )
                }
                viewModel.selectedChat != null -> {
                    val selectedChatItem = viewModel.chats.find { it.username == viewModel.selectedChat }
                    val displayName = selectedChatItem?.name?.removePrefix("channel:") ?: ""
                    ChatScreen(
                    chatName = displayName,
                    chatUsername = viewModel.selectedChat ?: "",
                    myUsername = viewModel.currentUsername,
                    token = viewModel.token,
                    avatarUrl = selectedChatItem?.avatarUrl,
                    lastSeen = selectedChatItem?.lastSeen ?: 0,
                    isOnline = selectedChatItem?.online ?: false,
                    isGroup = selectedChatItem?.isGroup ?: false,
                    groupType = selectedChatItem?.groupType ?: "",
                    createdBy = selectedChatItem?.createdBy ?: "",
                    allChats = viewModel.chats,
                    wsManager = viewModel.wsManager,
                    repository = viewModel.repository,
                    linkPreviewRepo = viewModel.linkPreviewRepository,
                    reactionUpdates = viewModel.reactionUpdates,
                    onMuteChanged = { user, muted -> viewModel.setMute(user, muted) },
                    onBack = { viewModel.selectedChat = null },
                    onGroupInfoClick = { viewModel.showGroupInfo = viewModel.selectedChat },
                    onMessageSent = { username, text ->
                        viewModel.chats = viewModel.chats.map { chat ->
                            if (chat.username == username) chat.copy(
                                lastMessage = text,
                                timestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date())
                            ) else chat
                        }
                    },
                    onProfileClick = {
                        val targetUser = viewModel.selectedChat
                        viewModel.selectedProfile = targetUser
                        viewModel.selectedChat = null
                        targetUser?.let { viewModel.loadProfileMedia(it) }
                    },
                    onSavedProfileClick = { viewModel.showSavedProfile = true }
                )
                }
            }
        }
        return
    }
    
    Scaffold(
        containerColor = Background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            // Скрываем шапку для Profile (tab 2) — там своя шапка внутри MyProfileScreen
            // === HIDE_TOPBAR_WHEN_OVERLAY_V1 ===
            // Скрываем также, когда открыт профиль/группа/чат/доп. экран —
            // у них свой плавающий хедер
            val hideTopBar =
                
                viewModel.selectedTab == 3 ||
                viewModel.selectedTab == 2 ||
                viewModel.selectedProfile != null ||
                viewModel.showGroupInfo != null ||
                viewModel.showAddMembers != null ||
                viewModel.showNewGroup || viewModel.showNewChannel ||
                viewModel.showSavedProfile
            AnimatedVisibility(visible = !hideTopBar, enter = fadeIn(tween(200)) + expandVertically(tween(200)), exit = fadeOut(tween(200)) + shrinkVertically(tween(200))) {
            val pinCtx = LocalContext.current
            LaunchedEffect(viewModel.currentUsername) { viewModel.loadPins() }
            var showMoreMenu by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().background(Surface).padding(horizontal = if (viewModel.isChatSelectionMode || (viewModel.selectedTab == 1 && viewModel.isSearchVisible)) 4.dp else 16.dp, vertical = 6.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (viewModel.selectedTab == 0 && !viewModel.isChatSelectionMode) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { viewModel.showStories = !viewModel.showStories }) {
                    if (viewModel.showStories) {
                        // Круг убран по запросу
                    } else {
                        // ─── Аватарки авторов историй (0..3) ───
                        val feed = viewModel.storiesFeed.take(3)
                        if (feed.isNotEmpty()) {
                            val visible = feed.size
                            val slot = 28.dp
                            val overlap = 14.dp   // насколько перекрываются
                            val totalWidth = slot + overlap * (visible - 1).coerceAtLeast(0)
                            Box(Modifier.width(totalWidth).height(slot)) {
                                // рисуем справа налево, чтобы левый был ПОВЕРХ
                                feed.reversed().forEachIndexed { idx, user ->
                                    val z = (visible - idx).toFloat()
                                    val xOffset = overlap * (visible - 1 - idx)
                                    val hasUnread = user.stories.any { !it.viewed }
                                    val ringColor = if (hasUnread) Color(0xFF2AABEE) else Color(0xFF555555)
                                    val avatarFullUrl = if (user.avatarUrl.startsWith("http")) user.avatarUrl
                                        else "http://2.26.71.102:8010" + user.avatarUrl
                                    Box(
                                        modifier = Modifier
                                            .size(slot)
                                            .offset(x = xOffset)
                                            .zIndex(z)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface)
                                            .drawWithContent { drawContent(); drawStoryRing(user.stories.map { it.viewed }, androidx.compose.ui.graphics.Color(0xFF2AABEE), androidx.compose.ui.graphics.Color(0xFF555555), 2.dp.toPx()) }
                                            .padding(1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(avatarFullUrl)
                                                .crossfade(false)
                                                .build(),
                                            contentDescription = user.username,
                                            modifier = Modifier.size(slot - 4.dp).clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }
                if (!(viewModel.selectedTab == 1 && viewModel.isSearchVisible) && !viewModel.isChatSelectionMode) Spacer(Modifier.width(12.dp))
                if (viewModel.selectedTab == 1 && viewModel.isSearchVisible) {
                    IconButton(onClick = {
                        viewModel.isSearchVisible = false
                        viewModel.searchQuery = ""
                    }, modifier = Modifier.padding(0.dp)) {
                        Icon(Icons.Filled.ArrowBack, "back", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                            .background(SurfaceContainerHigh)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        androidx.compose.foundation.text.BasicTextField(
                            value = viewModel.searchQuery,
                            onValueChange = { viewModel.searchQuery = it },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 16.sp),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF339DFF)),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                androidx.compose.foundation.layout.Box {
                                    if (viewModel.searchQuery.isEmpty()) {
                                        androidx.compose.material3.Text("Search contacts...", color = Color(0xFF6B7280), fontSize = 16.sp)
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = {
                        viewModel.isSearchVisible = false
                        viewModel.searchQuery = ""
                    }) {
                        Icon(Icons.Filled.Search, "search", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                } else {
                    if (viewModel.selectedTab == 3) {
                        IconButton(onClick = { viewModel.selectedTab = 0 }) {
                            Icon(Icons.Filled.ArrowBack, "back", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Text("Settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f).wrapContentWidth(Alignment.CenterHorizontally))
                    } else {
                    if (viewModel.isChatSelectionMode) {
                            IconButton(onClick = { viewModel.isChatSelectionMode = false; viewModel.selectedChats = emptySet() }) { Icon(Icons.Filled.Close, "close", tint = Color(0xFFA8C7FA), modifier = Modifier.size(24.dp)) }
                            Spacer(Modifier.width(4.dp))
                            Text("${viewModel.selectedChats.size}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { /* mute */ }) { Icon(Icons.Filled.VolumeUp, "mute", tint = Color.White, modifier = Modifier.size(24.dp)) }
                            IconButton(onClick = { /* archive */ }) { Icon(Icons.Filled.Archive, "archive", tint = Color.White, modifier = Modifier.size(24.dp)) }
                            IconButton(onClick = { /* delete */ }) { Icon(painter = painterResource(R.drawable.ic_delete_outline), contentDescription = "delete", tint = Color.White, modifier = Modifier.size(20.dp)) }
                            IconButton(onClick = { showMoreMenu = true }) { Icon(Icons.Filled.MoreVert, "menu", tint = Color.White, modifier = Modifier.size(24.dp)) }
                        } else {
                            Text(if (viewModel.selectedTab == 1) "Contacts" else "Feder", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f).wrapContentWidth(if (viewModel.selectedTab == 1) Alignment.CenterHorizontally else Alignment.Start).clickable { viewModel.showStories = false })
                            IconButton(onClick = {
                                viewModel.isSearchVisible = !viewModel.isSearchVisible
                                if (!viewModel.isSearchVisible) viewModel.searchQuery = ""
                            }) {
                                Icon(Icons.Filled.Search, "search", tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
                Box(Modifier.align(Alignment.CenterVertically)) {
                    if (viewModel.selectedTab != 1 && viewModel.selectedTab != 3 && !viewModel.isChatSelectionMode) {
                        Icon(Icons.Filled.MoreVert, "menu", tint = Color.White, modifier = Modifier.padding(start = 16.dp, end = 6.dp).size(24.dp).clickable { showMoreMenu = true })
                    }
                    if (showMoreMenu) {
                        Popup(alignment = Alignment.TopEnd, onDismissRequest = { showMoreMenu = false }, properties = PopupProperties(focusable = true)) {
                            Surface(modifier = Modifier.padding(top = 8.dp, end = 16.dp).width(IntrinsicSize.Max), shape = RoundedCornerShape(16.dp), color = SurfaceContainerHigh, shadowElevation = 8.dp, border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))) {
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    if (viewModel.isChatSelectionMode) {
                                        Row(modifier = Modifier.fillMaxWidth().clickable { val sel = viewModel.selectedChats; val prev = viewModel.pinnedChats; val allP = sel.isNotEmpty() && sel.all { u -> u in prev }; viewModel.pinnedChats = if (allP) prev - sel else prev + sel;  kotlin.concurrent.thread { val u = viewModel.currentUsername; val added = viewModel.pinnedChats - prev; val removed = prev - viewModel.pinnedChats; (added.map { it to 1 } + removed.map { it to 0 }).forEach { (ch, pv) -> try { val chatName = if (ch.startsWith("group:") || ch.startsWith("channel:")) ch else ch
val conn = java.net.URL("http://2.26.71.102:8002/api/chat/pin_chat?user=" + u + "&chat=" + chatName + "&pinned=" + pv).openConnection() as java.net.HttpURLConnection; conn.requestMethod = "GET"; conn.responseCode; conn.disconnect() } catch (_: Exception) {} } }; showMoreMenu = false; viewModel.isChatSelectionMode = false; viewModel.selectedChats = emptySet() }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.PushPin, "Pin", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text(if (viewModel.selectedChats.isNotEmpty() && viewModel.selectedChats.all { it in viewModel.pinnedChats }) "Unpin" else "Pin", color = OnSurface, fontSize = 14.sp) }
                                        Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false; /* add to folder */ }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.DriveFileMove, "Add to folder", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("Add to folder", color = OnSurface, fontSize = 14.sp) }
                                        Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false; /* mark as read */ }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.MarkChatRead, "Mark as read", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("Mark as read", color = OnSurface, fontSize = 14.sp) }
                                        Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false; /* delete from cache */ }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.CleaningServices, "Delete from cache", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("Delete from cache", color = OnSurface, fontSize = 14.sp) }
                                    } else {
                                    Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false; viewModel.showNewGroup = true }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.GroupAdd, "New Group", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("New Group", color = OnSurface, fontSize = 14.sp) }
                                    Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false; viewModel.showNewChannel = true }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Campaign, "New Channel", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("New Channel", color = OnSurface, fontSize = 14.sp) }
                                    Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Lock, "New Secret Chat", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("New Secret Chat", color = OnSurface, fontSize = 14.sp) }
                                    Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Notifications, "Notifications", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("Notifications", color = OnSurface, fontSize = 14.sp) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                viewModel.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Primary) }
                viewModel.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(viewModel.error!!, color = Error, fontSize = 14.sp)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { viewModel.refresh() }, colors = ButtonDefaults.buttonColors(containerColor = Primary)) { Text("Повторить", color = OnPrimary) }
                    }
                }
                else -> {
                    // Анимированный переход между табами (slide)
                    AnimatedContent(
                        targetState = viewModel.selectedTab,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                        },
                        label = "tab_slide"
                    ) { targetTab ->
                    // Если выбраны Contacts или Settings — показываем их
                    if (targetTab == 1) {
                        ContactsScreen(contacts = viewModel.chats.filter { it.username != viewModel.currentUsername && it.username != "123" && it.username != "saved_messages" && !it.isGroup }, onBack = { viewModel.selectedTab = 0 }, onContactClick = { username -> viewModel.selectedChat = username; viewModel.markChatRead(username) }, onNewGroup = { viewModel.showNewGroup = true }, onNewChannel = { viewModel.showNewChannel = true }, isSearchVisible = viewModel.isSearchVisible, searchQuery = viewModel.searchQuery, onSearchChange = { viewModel.searchQuery = it }, onToggleSearch = { viewModel.isSearchVisible = !viewModel.isSearchVisible })
                    } else if (targetTab == 2) {
                        MyProfileScreen(
                            username = viewModel.currentUsername,
                            displayName = viewModel.myName ?: viewModel.chats.find { it.username == viewModel.currentUsername }?.name ?: viewModel.currentUsername,
                            phone = viewModel.myPhone ?: "",
                            bio = viewModel.myBio,
                            avatarUrl = viewModel.myAvatarUrl,
                            onSetPhoto = { input -> viewModel.uploadAvatar(input) },
                            onEditInfo = { },
                            onSubScreenChanged = { profileSubOpen = it },
                            onSaveField = { f, v -> viewModel.updateProfileField(f, v) },
                            onSettings = { viewModel.selectedTab = 3 },
                            onAddPost = { },
                            onBack = { viewModel.selectedTab = 0 }
                        )
                    } else if (targetTab == 3) {
                        ProfileSettingsScreen(onBack = { viewModel.selectedTab = 0 }, onAccount = { viewModel.selectedTab = 2 }, avatarUrl = viewModel.myAvatarUrl, displayName = viewModel.myName ?: viewModel.chats.find { it.username == viewModel.currentUsername }?.name ?: viewModel.currentUsername, phone = viewModel.myPhone ?: "", username = viewModel.currentUsername)
                    } else {
                    if (viewModel.isRefreshing) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.padding(top = 16.dp).align(androidx.compose.ui.Alignment.TopCenter),
                            color = Primary,
                            strokeWidth = 2.dp
                        )
                    }
                    val lazyListState = rememberLazyListState()
                val view = LocalView.current
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(
                                connection = object : NestedScrollConnection {
                                    var accDown = 0f
                                    var accUp = 0f
                                    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                                        if (viewModel.showStories && available.y < -0.5f) {
                                            accUp += available.y
                                            if (accUp < -120f) {
                                                view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                                                viewModel.showStories = false
                                                accUp = 0f
                                            }
                                            return available
                                        }
                                        if (!viewModel.showStories && available.y > 0.5f) {
                                            val atTop = lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset == 0
                                            if (atTop) {
                                                accDown += available.y
                                                accUp = 0f
                                                if (accDown > 30f) {
                                                    view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                                                    viewModel.showStories = true
                                                    accDown = 0f
                                                }
                                                return available
                                            }
                                        }
                                        return Offset.Zero
                                    }
                                    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                                        if (available.y > 0.5f) {
                                            val atTop = lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset == 0
                                            if (atTop) {
                                                accDown += available.y
                                                accUp = 0f
                                                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                                                    try {
                                                        val json = org.json.JSONObject().apply { put("log", "StoryGesture: accDown=$accDown showStories=${viewModel.showStories}") }
                                                        val request = okhttp3.Request.Builder()
                                                            .url("http://2.26.71.102:8002/api/logs")
                                                            .post(json.toString().toRequestBody("application/json".toMediaType()))
                                                            .build()
                                                        okhttp3.OkHttpClient().newCall(request).execute().close()
                                                    } catch (_: Exception) {}
                                                }
                                                if (accDown > 30f && !viewModel.showStories) { view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS); viewModel.showStories = true; accDown = 0f }
                                                if (accDown > 320f) { viewModel.pullRefresh(); accDown = 0f }
                                            } else {
                                                accDown = 0f
                                            }
                                        } else if (available.y < -0.5f) {
                                            accDown = 0f
                                            accUp += available.y
                                            // закрытие историй теперь в onPreScroll — работает в любой позиции списка
                                        }
                                        return Offset.Zero
                                    }
                                }
                            ),
                        contentPadding = PaddingValues(bottom = 72.dp)
                    ) {
                        item { Spacer(Modifier.height(64.dp)) }

                        
            // Stories Block
            item {
            AnimatedVisibility(
                visible = viewModel.showStories && viewModel.selectedTab == 0 && !viewModel.isChatSelectionMode,
                enter = fadeIn(tween(220)) + expandVertically(tween(280)),
                exit = fadeOut(tween(160)) + shrinkVertically(tween(240))
            ) {
                Column {

                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // My Story fallback: своя аватарка с бейджем, если меня нет в feed
                            val me = viewModel.currentUsername
                            if (viewModel.storiesFeed.none { it.username == me }) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box {
                                        Box(
                                            modifier = Modifier.size(68.dp).clip(CircleShape).border(2.dp, Color(0xFF555555), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val myAv = viewModel.myAvatarUrl
                                            if (myAv != null) {
                                                AsyncImage(
                                                    model = if (myAv.startsWith("http")) myAv else "http://2.26.71.102:8010$myAv",
                                                    contentDescription = me,
                                                    modifier = Modifier.size(60.dp).clip(CircleShape),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Icon(Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(30.dp))
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                                .border(2.dp, Color(0xFF000000), CircleShape)
                                                .clickable { showStoryCamera = true },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(me, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            // Contact stories (из API) — STAGGER_STORIES_V1
                            viewModel.storiesFeed.forEachIndexed { idx, user ->
                                val hasUnread = user.stories.any { !it.viewed }
                                val ringColor = if (hasUnread) Color(0xFF2AABEE) else Color(0xFF555555)
                                val avatarFullUrl = if (user.avatarUrl.startsWith("http")) user.avatarUrl
                                    else "http://2.26.71.102:8010" + user.avatarUrl

                                // STAGGER: появление с задержкой idx * 70ms
                                var visible by remember(user.username, viewModel.showStories) {
                                    mutableStateOf(false)
                                }
                                LaunchedEffect(user.username, viewModel.showStories) {
                                    if (viewModel.showStories) {
                                        kotlinx.coroutines.delay(idx * 150L)
                                        visible = true
                                    } else {
                                        visible = false
                                    }
                                }
                                val staggerAlpha by animateFloatAsState(
                                    targetValue = if (visible) 1f else 0f,
                                    animationSpec = tween(durationMillis = 220),
                                    label = "story_alpha_${user.username}"
                                )
                                val staggerOffsetY by animateFloatAsState(
                                    targetValue = if (visible) 0f else -100f,
                                    animationSpec = tween(durationMillis = 260),
                                    label = "story_y_${user.username}"
                                )
                                val staggerScale by animateFloatAsState(
                                    targetValue = if (visible) 1f else 0.5f,
                                    animationSpec = tween(durationMillis = 260),
                                    label = "story_scale_${user.username}"
                                )

                                var ringRect by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .alpha(staggerAlpha)
                                        .offset(y = staggerOffsetY.dp)
                                        .scale(staggerScale)
                                        .onGloballyPositioned { ringRect = it.boundsInRoot() }
                                        .clickable {
                                            viewModel.storyTapCenter = ringRect.center
                                            viewModel.storyTapRadius = ringRect.width / 2f
                                            viewModel.storyUserIndex = idx
                                        }
                                ) {
                                    Box {
                                    Box(
                                        modifier = Modifier.size(68.dp).clip(CircleShape).drawWithContent { drawContent(); drawStoryRing(user.stories.map { it.viewed }, androidx.compose.ui.graphics.Color(0xFF2AABEE), androidx.compose.ui.graphics.Color(0xFF555555), 2.dp.toPx()) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(avatarFullUrl)
                                                .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                                                .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                                                .build(),
                                            contentDescription = user.username,
                                            modifier = Modifier.size(60.dp).clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    if (user.username == viewModel.currentUsername) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                                .border(2.dp, Color(0xFF000000), CircleShape)
                                                .clickable { showStoryCamera = true },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (viewModel.isUploadingStory) {
                                                androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(12.dp), color = Color.White, strokeWidth = 2.dp)
                                            } else {
                                                Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(user.username, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
            }
            }

                        // Список чатов
                                                // Поиск — появляется по нажатию на лупу
                        item {
                            AnimatedVisibility(
                                visible = viewModel.isSearchVisible,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 8.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    color = SurfaceContainerHigh
                                ) {
                                    Row(
                                        modifier = Modifier.height(40.dp).padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Search, "search", tint = Outline, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        BasicTextField(
                                            value = viewModel.searchQuery,
                                            onValueChange = { viewModel.searchQuery = it },
                                            singleLine = true,
                                            textStyle = TextStyle(color = OnSurface, fontSize = 14.sp),
                                            cursorBrush = SolidColor(Primary),
                                            modifier = Modifier.weight(1f),
                                            decorationBox = { innerTextField ->
                                                Box {
                                                    if (viewModel.searchQuery.isEmpty()) {
                                                        Text("Search chats...", color = Outline, fontSize = 14.sp)
                                                    }
                                                    innerTextField()
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        items(viewModel.filteredChats, key = { it.username }) { chat ->
                            val avColor = try { 
    if (chat.avatarColor.isNotEmpty() && chat.avatarColor.startsWith("#")) Color(android.graphics.Color.parseColor(chat.avatarColor)) else Primary 
} catch (e: Exception) { Primary }
                            val lastMsg = chat.lastMessage ?: ""
                            val time = formatChatTime(chat.timeVal, chat.timestamp)
                            
                            var showDeleteDialog by remember { mutableStateOf(false) }
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    // Saved Messages нельзя удалить свайпом
                                    if (chat.username == "saved_messages") return@rememberSwipeToDismissBoxState false
                                    when (value) {
                                        SwipeToDismissBoxValue.EndToStart -> {
                                            showDeleteDialog = true
                                            false  // откатываем свайп, показываем диалог
                                        }
                                        SwipeToDismissBoxValue.StartToEnd -> {
                                            viewModel.markChatRead(chat.username)
                                            false  // откатываем (не удаляем)
                                        }
                                        else -> false
                                    }
                                }
                            )
                            Box(modifier = Modifier.animateItemPlacement(
                                animationSpec = tween(durationMillis = 500)
                            )) {
                            SwipeToDismissBox(
                                state = dismissState,
                                // allow both directions
                                backgroundContent = {
                                    // Не показываем фон для Saved Messages
                                    if (chat.username != "saved_messages") {
                                        Box(
                                            Modifier
                                                .fillMaxSize()
                                                .background(
                                                    if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd)
                                                        Color(0xFF4CAF50)
                                                    else
                                                        Color(0xFFE53935)
                                                ),
                                            contentAlignment = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd)
                                                Alignment.CenterStart
                                            else
                                                Alignment.CenterEnd
                                        ) {
                                            if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                                                Icon(Icons.Filled.Check, "Read", tint = Color.White, modifier = Modifier.padding(start = 24.dp).size(24.dp))
                                            } else {
                                                Icon(Icons.Filled.Delete, "Delete", tint = Color.White, modifier = Modifier.padding(end = 24.dp).size(24.dp))
                                            }
                                        }
                                    }
                                }
                                ) {

                            Row(
                                modifier = Modifier.fillMaxWidth().background(if (viewModel.isChatSelectionMode && chat.username in viewModel.selectedChats) Color(0xFF16334E) else Background).combinedClickable(
                                    onClick = {
                                        if (viewModel.isChatSelectionMode) {
                                            val cur = viewModel.selectedChats.toMutableSet()
                                            if (chat.username in cur) cur.remove(chat.username) else cur.add(chat.username)
                                            viewModel.selectedChats = cur
                                            if (cur.isEmpty()) viewModel.isChatSelectionMode = false
                                        } else {
                                            viewModel.selectedChat = chat.username
                                            viewModel.markChatRead(chat.username)
                                        }
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.isChatSelectionMode = true
                                        viewModel.selectedChats = setOf(chat.username)
                                        
                                    }
                                ).padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Аватар + онлайн-точка
                                Box(Modifier.size(56.dp).clickable {
                                // Аватарка → диалог (включая Saved Messages)
                                viewModel.selectedChat = chat.username; viewModel.markChatRead(chat.username)
                            }) {
                                    if (chat.username == "saved_messages" || chat.name == "Saved Messages") {
                                        // Saved Messages: синий круг с белой закладкой
                                        Box(Modifier.size(56.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(Color(0xFF5EA8FF), Color(0xFF339DFF)))), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Bookmark, "saved", tint = Color.White, modifier = Modifier.size(28.dp))
                                        }
                                    } else if (!chat.avatarUrl.isNullOrEmpty()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current).data(
                                                when {
                                                    chat.avatarUrl.startsWith("http") -> chat.avatarUrl
                                                    chat.avatarUrl.startsWith("/") -> "http://2.26.71.102:8010${chat.avatarUrl}"
                                                    else -> "http://2.26.71.102:8010/avatars/${chat.username}/avatar.jpg"
                                                }
                                            )
                                                .crossfade(false)
                                                .placeholder(android.graphics.drawable.ColorDrawable(0xFF353534.toInt()))
                                                .error(android.graphics.drawable.ColorDrawable(0xFF353534.toInt()))
                                                .build(),
                                            contentDescription = chat.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFF1E1E1E))
                                        )
                                    } else {
if (chat.isGroup) {
    GroupAvatar(size = 56.dp)
} else {
                                            Box(Modifier.size(56.dp).clip(CircleShape).background(avColor.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                                Text(chat.name.removePrefix("channel:").removePrefix("group:").take(1).uppercase(), color = avColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                            }
}

                                    }
                                    SelectionCheckBadge(selected = chat.username in viewModel.selectedChats, modifier = Modifier.size(24.dp).align(Alignment.BottomEnd).offset(x = 2.dp, y = 2.dp))
                                    if (chat.username !in viewModel.selectedChats && chat.online && chat.username != viewModel.currentUsername) {
                                        Box(Modifier.size(12.dp).clip(CircleShape).background(Color(0xFF41B35D)).align(Alignment.BottomEnd).offset(x = 2.dp, y = 2.dp))
                                    }
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Text(chat.name.removePrefix("channel:").removePrefix("group:"), color = OnSurface, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            if (chat.isMuted) {
                                                Spacer(Modifier.width(4.dp))
                                                Icon(Icons.Filled.VolumeOff, "muted", tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                        if (time.isNotEmpty()) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                val status = viewModel.lastMsgStatuses[chat.username] ?: "sent"
                                                if (chat.username != "saved_messages" && (chat.lastFrom == viewModel.currentUsername || (chat.isGroup && chat.lastFrom == null))) {
                                                    Icon(
                                                        if (status == "read") Icons.Filled.DoneAll else Icons.Filled.Done,
                                                        "status",
                                                        tint = if (status == "read") Color(0xFF4CAF50) else OnSurfaceVariant,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(Modifier.width(2.dp))
                                                }
                                                if (chat.isPinned || chat.username in viewModel.pinnedChats) {
                                                    Surface(shape = RoundedCornerShape(50), color = Color(0xFF2A3540)) {
                                                        Row(Modifier.padding(horizontal = 6.dp, vertical = 1.dp), verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Filled.PushPin, "pinned", tint = if (chat.unread > 0) Primary else OnSurfaceVariant, modifier = Modifier.size(13.dp).rotate(45f))
                                                            Spacer(Modifier.width(3.dp))
                                                            Text(time, color = if (chat.unread > 0) Primary else OnSurfaceVariant, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                                        }
                                                    }
                                                } else {
                                                    Text(time, color = if (chat.unread > 0) Primary else OnSurfaceVariant, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                                }
                                            }
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        // FIX_CHATROW_TG_V1: как в Telegram — тип последнего сообщения
                                        val hasImg = !chat.lastImageUrl.isNullOrEmpty()
                                        val isAudio = hasImg && chat.lastImageUrl!!.endsWith(".m4a", true)
                                        val isVideo = hasImg && chat.lastImageUrl!!.endsWith(".mp4", true)
                                        val isPhoto = hasImg && !isAudio && !isVideo
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f, fill = false)) {
                                            // Мини-превью или иконка типа — СЛЕВА от текста
                                            if (isPhoto) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(Color(0xFF1E1E1E)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    AsyncImage(
                                                        model = ImageRequest.Builder(LocalContext.current)
                                                            .data("http://2.26.71.102:8012/uploads/${chat.lastImageUrl}")
                                                            .crossfade(false)
                                                            .build(),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                                Spacer(Modifier.width(6.dp))
                                            } else if (isAudio) {
                                                Icon(
                                                    imageVector = Icons.Filled.Mic,
                                                    contentDescription = null,
                                                    tint = Secondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                            } else if (isVideo) {
                                                Icon(
                                                    imageVector = Icons.Filled.PlayArrow,
                                                    contentDescription = null,
                                                    tint = Secondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                            }
                                            
                                            // Текст: если есть lastMsg — текст. Иначе — "Фото"/"N фото"/"Голосовое"/"Видео"
                                            val displayText = when {
                                                lastMsg.endsWith(".png") -> "Sticker"
                                                lastMsg.isNotEmpty() -> lastMsg
                                                isPhoto && chat.lastImageCount > 1 -> "${chat.lastImageCount} фото"
                                                isPhoto -> "Фото"
                                                isAudio -> "Voice message"
                                                isVideo -> "Видео"
                                                else -> ""
                                            }
                                            if (displayText.isNotEmpty()) {
                                                Text(
                                                    displayText,
                                                    color = if (chat.unread > 0) OnSurface else Secondary,
                                                    fontSize = 14.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                            }
                                        }
                                        
                                        if (chat.unread > 0) {
                                            Spacer(Modifier.width(8.dp))
                                            Box(Modifier.size(22.dp).clip(CircleShape).background(PrimaryContainer), contentAlignment = Alignment.Center) {
                                                Text(chat.unread.toString(), color = OnPrimaryContainer, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                            }

                            }

                            if (showDeleteDialog) {
                                val deleteTitle = when {
                                    chat.username.startsWith("channel:") -> "Delete channel?"
                                    chat.isGroup || chat.username.startsWith("group:") -> "Delete group?"
                                    else -> "Delete chat?"
                                }
                                val deleteText = when {
                                    chat.username.startsWith("channel:") -> "Delete this channel?"
                                    chat.isGroup || chat.username.startsWith("group:") -> "Delete this group?"
                                    else -> "Delete this chat?"
                                }
                                AlertDialog(
                                    onDismissRequest = { showDeleteDialog = false },
                                    title = { Text(deleteTitle) },
                                    text = { Text(deleteText) },
                                    confirmButton = {
                                        TextButton(onClick = {
                                            viewModel.deleteChat(chat.username)
                                            showDeleteDialog = false
                                        }) {
                                            Text("Delete", color = Color(0xFFE53935))
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showDeleteDialog = false }) {
                                            Text("Cancel")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                    }
            }

            }
            // Bottom menu overlay (скрываем на настройках и вложенных экранах)
            val hideBottomBar = viewModel.selectedTab == 3 || profileSubOpen ||
                viewModel.selectedProfile != null ||
                viewModel.showGroupInfo != null ||
                viewModel.showAddMembers != null ||
                viewModel.showNewGroup || viewModel.showNewChannel ||
                viewModel.showSavedProfile
            if (!hideBottomBar)
            Box(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(horizontal = 16.dp).navigationBarsPadding().padding(bottom = 8.dp)) {
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = Color(0xFF1E1E1E), shadowElevation = 14.dp, tonalElevation = 0.dp, border = BorderStroke(0.3.dp, Color(0xFF404752).copy(alpha = 0.12f))) {
                    Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        listOf("Chats" to FederChatsIcon, "Contacts" to FederContactsIcon, "Profile" to Icons.Outlined.Person, "Settings" to Icons.Filled.Settings).forEachIndexed { i, (label, icon) ->
                            val selected = viewModel.selectedTab == i
                            Column(Modifier.weight(1f).fillMaxHeight().background(if (selected) Color(0xFF2E3A47) else Color.Transparent, androidx.compose.foundation.shape.RoundedCornerShape(50)).padding(horizontal = 6.dp, vertical = 2.dp).clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { viewModel.showStories = false; viewModel.selectedTab = i; viewModel.isSearchVisible = false; viewModel.searchQuery = "" }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                if (i == 2) {
                                    // Profile tab — круглая аватарка (как в Telegram)
                                    val meUsername = viewModel.currentUsername
                                    val meAvatar = remember(meUsername, viewModel.chats, viewModel.myAvatarUrl) {
                                        viewModel.myAvatarUrl ?: viewModel.chats.find { it.username == meUsername }?.avatarUrl
                                    }
                                    val avatarFullUrl = when {
                                        meAvatar.isNullOrEmpty() -> "http://2.26.71.102:8010/avatars/$meUsername/avatar.jpg"
                                        meAvatar.startsWith("http") -> meAvatar
                                        meAvatar.startsWith("/") -> "http://2.26.71.102:8010$meAvatar"
                                        else -> "http://2.26.71.102:8010/avatars/$meUsername/avatar.jpg"
                                    }
                                    Box(
                                        modifier = Modifier
                                            // FIX_BOTTOM_NAV_V1: аватар тоже уменьшен
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = if (selected) 1.5.dp else 0.dp,
                                                color = if (selected) Color(0xFFA1C9FF) else Color.Transparent,
                                                shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (avatarFullUrl != null) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                                                    .data(avatarFullUrl)
                                                    .crossfade(false)
                                                    .build(),
                                                contentDescription = "Profile",
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                                            )
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            // FIX_BOTTOM_NAV_V1: уменьшено чтобы не выходило за панель
                                            .size(26.dp)
                                            .background(color = if (selected) Color(0xFFA1C9FF) else Color.Transparent, shape = androidx.compose.foundation.shape.RoundedCornerShape(50)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (i == 3) {
            // Settings — своя Material Symbols иконка (как в HTML варианте 3)
            Icon(
                painter = painterResource(R.drawable.ic_settings_symbols),
                contentDescription = label,
                tint = if (selected) Color(0xFF00325A) else Color(0xFFC0C7D4),
                modifier = Modifier.size(20.dp)
            )
        } else if (i == 0) {
            // Chats — бейдж поверх иконки (родитель БЕЗ clip)
            Icon(icon, label, tint = if (selected) Color(0xFF00325A) else Color(0xFFC0C7D4), modifier = Modifier.size(20.dp))
            val totalUnread = viewModel.chats.sumOf { it.unread }
            if (totalUnread > 0) {
// === BADGE_CENTER_FIX_V2 ===
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .offset(x = 5.dp, y = (-5).dp)
                        .clip(CircleShape)
                        .background(Color(0xFF339DFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (totalUnread > 99) "99+" else totalUnread.toString(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        style = androidx.compose.ui.text.TextStyle(
                            lineHeight = 9.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1,
                        modifier = Modifier.wrapContentSize(Alignment.Center)
                    )
                }
// === /BADGE_CENTER_FIX_V2 ===
            }
        } else {
            Icon(icon, label, tint = if (selected) Color(0xFF00325A) else Color(0xFFC0C7D4), modifier = Modifier.size(20.dp))
        }
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold, color = if (selected) Color(0xFFA1C9FF) else Color(0xFFC0C7D4))
                            }
                        }
                    }
                }
        }
            }

}
    

    // Story Viewer overlay (circular reveal из кружка)
    if (viewModel.storyUserIndex >= 0 && viewModel.storyUserIndex < viewModel.storiesFeed.size) {
        val reveal = remember { androidx.compose.animation.core.Animatable(0f) }
        val revealScope = rememberCoroutineScope()
        LaunchedEffect(Unit) {
            reveal.animateTo(1f, androidx.compose.animation.core.tween(480, easing = androidx.compose.animation.core.CubicBezierEasing(0.3f, 0f, 0.4f, 1f)))
        }
        Box(Modifier.fillMaxSize().zIndex(100f).drawWithContent {
            val ctr = viewModel.storyTapCenter
            val maxR = kotlin.math.hypot(maxOf(ctr.x, size.width - ctr.x), maxOf(ctr.y, size.height - ctr.y))
            val r = androidx.compose.ui.util.lerp(viewModel.storyTapRadius, maxR, reveal.value).coerceAtLeast(0f)
            val path = androidx.compose.ui.graphics.Path()
            path.addOval(androidx.compose.ui.geometry.Rect(ctr, r))
            clipPath(path) { this@drawWithContent.drawContent() }
        }) {
            StoryViewer(
                users = viewModel.storiesFeed,
                startUserIndex = viewModel.storyUserIndex,
                myUsername = viewModel.currentUsername,
                token = viewModel.token,
                onClose = {
                    revealScope.launch {
                        reveal.animateTo(0f, androidx.compose.animation.core.tween(320, easing = androidx.compose.animation.core.CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)))
                        viewModel.storyUserIndex = -1
                    }
                }
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStoryRing(
    viewed: List<Boolean>,
    unviewed: androidx.compose.ui.graphics.Color,
    viewedColor: androidx.compose.ui.graphics.Color,
    thicknessPx: Float
) {
    val n = viewed.size.coerceAtLeast(1)
    val gap = if (n > 1) 8f else 0f
    val seg = (360f - gap * n) / n
    val d = size.minDimension
    val inset = thicknessPx / 2f
    val arcSize = androidx.compose.ui.geometry.Size(d - thicknessPx, d - thicknessPx)
    val tl = androidx.compose.ui.geometry.Offset(inset, inset)
    for (i in 0 until n) {
        val start = -90f + i * (seg + gap)
        val col = if (i < viewed.size && viewed[i]) viewedColor else unviewed
        drawArc(
            color = col, startAngle = start, sweepAngle = seg, useCenter = false,
            topLeft = tl, size = arcSize,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = thicknessPx, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
    }
}

@Composable
fun MenuRow(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, text, tint = OnSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, color = OnSurface, fontSize = 14.sp)
    }
}

@Composable
fun SelectionCheckBadge(selected: Boolean, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    val draw = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    val circle = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
    val erase = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    val present = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(selected) }
    androidx.compose.runtime.LaunchedEffect(selected) {
        if (selected) {
            present.value = true
            circle.snapTo(1f)
            erase.snapTo(0f)
            draw.snapTo(0f)
            draw.animateTo(1f, androidx.compose.animation.core.tween(260, easing = androidx.compose.animation.core.LinearOutSlowInEasing))
        } else if (present.value) {
            circle.animateTo(0f, androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            erase.animateTo(1f, androidx.compose.animation.core.tween(200, easing = androidx.compose.animation.core.LinearOutSlowInEasing))
            present.value = false
        }
    }
    if (present.value) {
        androidx.compose.foundation.Canvas(modifier) {
            val u = size.minDimension / 24f
            val c = circle.value
            if (c > 0f) drawCircle(color = androidx.compose.ui.graphics.Color(0xFFA8C7FA).copy(alpha = c), radius = (size.minDimension / 2f) * (0.7f + 0.3f * c))
            clipRect(top = erase.value * size.height, left = 0f, right = size.width, bottom = size.height) {
                val path = androidx.compose.ui.graphics.Path()
                path.moveTo(5.8f * u, 12.2f * u)
                path.lineTo(10f * u, 16.4f * u)
                path.lineTo(18.2f * u, 7.6f * u)
                val pm = androidx.compose.ui.graphics.PathMeasure()
                pm.setPath(path, false)
                val dst = androidx.compose.ui.graphics.Path()
                pm.getSegment(0f, pm.length * draw.value, dst, true)
                drawPath(dst, color = androidx.compose.ui.graphics.Color(0xFF16334E), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.2f * u, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
            }
        }
    }
}

package com.feder.compose.ui.screen
import com.feder.compose.ui.icons.FederIcons
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.material.icons.filled.Pause
import com.feder.compose.SelectionCheckBadge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow

import com.feder.compose.ui.components.FederContactsIcon
import com.feder.compose.R
import androidx.activity.compose.BackHandler
import com.feder.compose.ChatItem
import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.input.pointer.positionChange
import kotlinx.coroutines.withTimeout
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import android.provider.MediaStore
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.window.Popup
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.feder.compose.video.VideoBubble
import com.feder.compose.ui.components.LinkPreviewCard
import com.feder.compose.ui.components.extractFirstUrl
import com.feder.compose.repository.LinkPreviewRepository
import coil.request.ImageRequest
import coil.imageLoader
import com.feder.compose.ProWebSocket
import com.feder.compose.PhotoUploader
import com.feder.compose.ui.theme.*
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect



// ══════════════════════════════════════════════════════════════════
// Remote logger → FederHttpClient.sendLog() → /api/logs → ws_logs
// ══════════════════════════════════════════════════════════════════
private val rlogClient by lazy { com.feder.compose.FederHttpClient() }

fun rlog(tag: String, message: String) {
    // ❌ ОТКЛЮЧЕНО: HTTP POST + новый Thread на каждый вызов тормозили UI
    // Для отладки — раскомментировать:
    android.util.Log.d(tag, message)
    // Thread { try { rlogClient.sendLog("[$tag] $message") } catch (_: Exception) {} }.start()
}



private val loggerClient: okhttp3.OkHttpClient by lazy {
    okhttp3.OkHttpClient.Builder().build()
}



// FIX_HERO_CLOSE_V1: fullScreenPhoto должен быть state, иначе закрытие не триггерит рекомпозицию
val brokenMediaIds = androidx.compose.runtime.mutableStateListOf<Long>()
var fullScreenPhoto by mutableStateOf<String?>(null)
var showAttachCamera by mutableStateOf(false)
var fullScreenCaption by mutableStateOf<String?>(null)
// FIX_HERO_STEP1: координаты миниатюры фото для hero-анимации
var photoSourceX by mutableStateOf(0f)
var photoSourceY by mutableStateOf(0f)
var photoSourceW by mutableStateOf(0f)
var photoSourceH by mutableStateOf(0f)
var uploadingPhotos: Boolean = false
var openChatRequest by mutableStateOf<String?>(null)
    var pinnedMessages by mutableStateOf<List<MsgItem>>(emptyList())
    var currentPinIndex by mutableStateOf(0)
    var showPinnedList by mutableStateOf(false)
    var showPinDialog by mutableStateOf(false)
    var pinForBoth by mutableStateOf(false)
    var pendingPinMsg by mutableStateOf<MsgItem?>(null)

data class Reaction(
    val emoji: String = "",
    val count: Int = 0,
    val users: List<String> = emptyList(),
    val me: Boolean = false
)


// FIX: десериализатор image_urls (принимает строку и массив)
class ImageUrlsAdapter : com.google.gson.JsonDeserializer<List<String>> {
    override fun deserialize(json: com.google.gson.JsonElement?, typeOfT: java.lang.reflect.Type?, context: com.google.gson.JsonDeserializationContext?): List<String> {
        if (json == null || json.isJsonNull) return emptyList()
        if (json.isJsonArray) return json.asJsonArray.mapNotNull { if (it.isJsonPrimitive) it.asString else null }.filter { it.isNotBlank() && it != "[]" && it != "null" && (it.contains("/") || it.contains(".")) }
        if (json.isJsonPrimitive) {
            val s = json.asString
            if (s.isBlank()) return emptyList()
            return s.split(",").map { it.trim() }.filter { it.isNotBlank() && it != "[]" && it != "null" && (it.contains("/") || it.contains(".")) }
        }
        return emptyList()
    }
}

data class MsgItem(
    @com.google.gson.annotations.SerializedName(value = "from_user", alternate = ["from"])
    val from: String = "unknown",
    val to: String = "unknown",
    val text: String = "",
    val time: String = "",
    var status: String = "sent",
    val timeVal: Long = 0L,
    val id: Long = 0L,
    var posX: Float = 0f,
    var posY: Float = 0f,
    val imageUrl: String? = null,
    @com.google.gson.annotations.SerializedName(value = "image_urls", alternate = ["imageUrls"])
    @com.google.gson.annotations.JsonAdapter(ImageUrlsAdapter::class)
    val imageUrls: List<String> = emptyList(),
    val replyToStoryId: Int = 0,
    val replyToStoryFilename: String? = null,
    val replyToStoryAuthor: String? = null,
    val forwardedFrom: String? = null,
    val forwardedText: String? = null,
    val forwardedName: String? = null,
    val reactions: List<Reaction> = emptyList(),
    @com.google.gson.annotations.SerializedName("message_type")
    val messageType: String = "text",
    @com.google.gson.annotations.SerializedName("edited")
    val edited: Boolean = false,
    @com.google.gson.annotations.SerializedName("is_pinned")
    val isPinned: Boolean = false,
    @com.google.gson.annotations.SerializedName("sticker_id")
    val stickerId: String? = null,
    @com.google.gson.annotations.SerializedName("sticker_text")
    val stickerText: String? = null,
    @com.google.gson.annotations.SerializedName("contact_name")
    val contactName: String? = null,
    @com.google.gson.annotations.SerializedName("contact_phones")
    val contactPhones: String? = null,
    @com.google.gson.annotations.SerializedName("contact_avatar")
    val contactAvatar: String? = null,
    @com.google.gson.annotations.SerializedName("contact_username") val contactUsername: String? = null
)

@Composable
fun AttachNavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onClick() }.padding(horizontal = 6.dp, vertical = 0.dp)) {
        Box(Modifier.size(26.dp).clip(CircleShape).background(if (active) Primary.copy(alpha = 0.25f) else Color.Transparent), contentAlignment = Alignment.Center) {
            Icon(icon, label, tint = if (active) Primary else OnSurfaceVariant, modifier = Modifier.size(16.dp))
        }
        Text(label, color = if (active) Primary else OnSurfaceVariant, fontSize = 10.sp, lineHeight = 10.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium)
    }
}

@Composable
fun AttachOption(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, selected: Boolean = false, onClick: () -> Unit = {}) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon, label,
            tint = if (selected) Primary else OnSurfaceVariant,
            modifier = Modifier.size(28.dp).clickable(onClick = onClick)
        )
        Spacer(Modifier.height(4.dp))
        Text(label, color = if (selected) Primary else OnSurfaceVariant, fontSize = 12.sp)
    }
}


@Composable
fun MenuAction(icon: androidx.compose.ui.graphics.vector.ImageVector?, text: String, textColor: Color = OnSurface, indent: Boolean = false, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 10.dp).padding(start = if (indent) 24.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, text, tint = Primary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
        }
        Text(text, color = textColor, fontSize = 16.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChannelPostBubble(
    msg: MsgItem,
    time: String,
    myUsername: String,
    token: String = "",
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onPhotoClick: (() -> Unit)? = null,
    onForward: (() -> Unit)? = null,
    selectionMode: Boolean = false,
    isSelected: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 0.dp, end = 0.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.Bottom // Выравниваем по низу
    ) {
        // Карточка поста (суженная)
        Card(
            modifier = Modifier
                .weight(1f)
                .padding(end = 4.dp)
                .clickable { onClick?.invoke() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Уменьшенная картинка (не на весь экран, ограничиваем высоту)
                val firstImg = msg.imageUrls?.firstOrNull()
                if (!firstImg.isNullOrEmpty()) {
                    val chTok = if (token.isNotEmpty()) "?token=" + token else ""
                    val chUrl = when {
                        firstImg.startsWith("http") -> if (token.isNotEmpty() && !firstImg.contains("token=")) firstImg + (if (firstImg.contains("?")) "&" else "?") + "token=" + token else firstImg
                        firstImg.startsWith("content://") || firstImg.startsWith("file://") -> firstImg
                        firstImg.startsWith("/uploads/") -> "http://2.26.71.102:8014" + firstImg + chTok
                        firstImg.startsWith("/") -> "http://2.26.71.102:8014" + firstImg + chTok
                        else -> "http://2.26.71.102:8014/uploads/" + firstImg + chTok
                    }
                    coil.compose.AsyncImage(
                        model = chUrl,
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .clickable { onPhotoClick?.invoke() }
                    )
                }
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick?.invoke() }
                    .padding(12.dp)) {
                    if (!msg.text.isNullOrEmpty()) {
                        Text(
                            text = msg.text,
                            color = Color.White,
                            fontSize = 15.sp,
                            lineHeight = 20.sp
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    if (!msg.reactions.isNullOrEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            msg.reactions.forEach { r ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Primary
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ReactionEmoji(r.emoji, 18.dp)
                                        Spacer(Modifier.width(4.dp))
                                        Text(r.count.toString(), color = Color.White, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    // Нижняя панель (без стрелочки, она сбоку)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("0 comments", color = Color.Gray, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("0", color = Color.Gray, fontSize = 12.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(time, color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Кнопка "Переслать" (кружочек сбоку, как в Telegram)
        IconButton(
            onClick = { onForward?.invoke() },
            modifier = Modifier
                .size(32.dp)
                .background(Color(0xFF339DFF).copy(alpha = 0.8f), RoundedCornerShape(50))
                .padding(bottom = 8.dp)
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Forward,
                contentDescription = "Forward",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun MessageBubble(msg: MsgItem, text: String, time: String, isMine: Boolean, token: String = "", position: Int = 3, isGroup: Boolean = false, isChannel: Boolean = false, onClick: (() -> Unit)? = null, onLongClick: (() -> Unit)? = null, onPositioned: ((androidx.compose.ui.geometry.Offset) -> Unit)? = null, isHighlighted: Boolean = false, highlightAlpha: Float = 0f,
    onTapWithCoords: ((androidx.compose.ui.geometry.Offset) -> Unit)? = null, selectionMode: Boolean = false, selectedMessages: Set<String> = emptySet(), allChats: List<ChatItem> = emptyList(), myUsername: String = "", linkPreviewRepo: LinkPreviewRepository? = null, onYouTubeClick: (String) -> Unit = {},
onPhotoRectReady: ((androidx.compose.ui.geometry.Rect) -> Unit)? = null, onReactionToggle: ((Long, String) -> Unit)? = null, onForward: (() -> Unit)? = null, messages: List<MsgItem> = emptyList()) {

    // ═══ Контакт? Рисуем карточку и ВЫХОДИМ ═══
    if (msg.messageType == "contact" && !msg.contactName.isNullOrEmpty()) {
        com.feder.compose.ui.components.ContactBubble(
            contactName = msg.contactName,
            contactPhones = msg.contactPhones ?: "",
            contactAvatar = msg.contactAvatar,
            contactUsername = msg.contactUsername,
            time = time,
            isMine = isMine,
            status = msg.status,
            onClick = { val cu = msg.contactUsername; if (!cu.isNullOrEmpty()) openChatRequest = cu else onClick?.invoke() }
        )
        return
    }

    // ═══ Стикер? Рисуем матрёшку + текст и ВЫХОДИМ ═══
    if (msg.messageType == "sticker" && !msg.stickerId.isNullOrEmpty()) {
        com.feder.compose.ui.components.StickerMessage(
            stickerId = msg.stickerId,
            stickerText = msg.stickerText,
            time = time,
            isMine = isMine,
            status = msg.status,
            onClick = { onClick?.invoke() },
            onLongClick = { onLongClick?.invoke() }
        )
        return
    }

    // ═══ Канал? Рисуем пост и ВЫХОДИМ ═══
    if (isChannel) {
        ChannelPostBubble(msg, time, myUsername, token = token, onClick, onLongClick, onPhotoClick = { fullScreenPhoto = msg.imageUrls?.firstOrNull(); fullScreenCaption = msg.text }, onForward = onForward, selectionMode, selectedMessages.contains(msg.id.toString()))
        return
    }

    // ═══ Кружок (video_note)? Без пузыря в обычном режиме, С пузырём в selection ═══
    val firstUrlCheck = msg.imageUrls.firstOrNull() ?: msg.imageUrl?.takeIf { it.isNotEmpty() }
    val isVideoNoteEarly = msg.messageType == "video_note" || (firstUrlCheck != null && firstUrlCheck.contains("round_"))
    if (isVideoNoteEarly && firstUrlCheck != null) {
        val isSelected = selectedMessages.contains(msg.id.toString())
        Row(
            Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
                if (selectionMode) { onLongClick?.invoke() }
            },
            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
            }
            // Selection mode — кружок без пузыря (галочку даёт строка списка)
            com.feder.compose.video.RoundVideoNote(
                videoUrl = firstUrlCheck,
                token = token,
                isMine = isMine,
                time = time,
                msgStatus = msg.status,
                isVisible = true,
                onLongPress = { onLongClick?.invoke() },
                msgId = msg.id
            )
        }
        return
    }

    // FIX_HERO_STEP3_V4: локальный Rect тапнутого фото
    var lastPhotoRect by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    val topRadius = when (position) { 0 -> 20.dp; 1 -> 4.dp; 2 -> 4.dp; else -> 20.dp }
    val bottomRadius = when (position) { 0 -> 4.dp; 1 -> 4.dp; 2 -> 20.dp; else -> 20.dp }
    val vertPad = when (position) { 0 -> 8.dp; 1 -> 1.dp; 2 -> 1.dp; else -> 8.dp }
    val ts = if (isMine) 20.dp else topRadius
    val te = if (isMine) topRadius else 20.dp
    val bs = if (isMine) 20.dp else bottomRadius
    val be = if (isMine) bottomRadius else 20.dp
    Row(
        Modifier.onGloballyPositioned { coords -> onPositioned?.invoke(coords.positionInWindow()); msg.posY = coords.positionInWindow().y; msg.posX = coords.positionInWindow().x }.fillMaxWidth().padding(top = vertPad),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (isGroup && !isMine && (position == 0 || position == 3)) {
            coil.compose.AsyncImage(
                model = "http://2.26.71.102:8010/avatars/${msg.from}/avatar.jpg",
                contentDescription = null,
                modifier = Modifier.size(32.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(8.dp))
        } else if (isGroup && !isMine) {
            Spacer(Modifier.width(40.dp))
        }

        // Получаем Vibrator ОДИН раз вне лямбды
        val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
        val screenWidthDp = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.toFloat()
        // Динамический размер фото через Coil painter
        val density = androidx.compose.ui.platform.LocalDensity.current
        val firstUrl = msg.imageUrls.firstOrNull() ?: msg.imageUrl?.takeIf { it.isNotEmpty() }
        val fullUrl = if (firstUrl != null) {
            if (firstUrl.startsWith("content://") || firstUrl.startsWith("file://")) firstUrl
            else if (firstUrl.contains("?")) firstUrl
            else if (firstUrl.startsWith("http")) "$firstUrl?token=$token"
            else "http://2.26.71.102:8014/uploads/$firstUrl?token=$token"
        } else null
        val measurePainter = if (fullUrl != null)
            coil.compose.rememberAsyncImagePainter(model = fullUrl) else null
        val painterState = measurePainter?.state
        // removed rlog for perf
        val painterSuccess = painterState as? coil.compose.AsyncImagePainter.State.Success
        val computedSize = remember(painterSuccess, msg.id) {
            val drawable = painterSuccess?.result?.drawable
            if (drawable != null) {
                val w = drawable.intrinsicWidth.toFloat()
                val h = drawable.intrinsicHeight.toFloat()
                if (w > 0 && h > 0) {
                    val ratio = w / h
                    val maxW = 280f
                    val maxH = 720f
                    var newW: Float
                    var newH: Float
                    when {
                        ratio >= 2.0f -> { newW = maxW; newH = maxW / ratio }
                        ratio >= 1.0f -> { newW = maxW * 0.95f; newH = newW / ratio }
                        ratio >= 0.8f -> { newW = 260f; newH = 260f }
                        ratio >= 0.5f -> { newW = 240f; newH = 240f / ratio }
                        else -> { newW = 220f; newH = 220f / ratio }
                    }
                    if (newH > maxH) { newH = maxH; newW = maxH * ratio }
                    // removed rlog for perf
                    newW to newH
                } else 200f to 200f
            } else 200f to 200f
        }
        val photoWidth = computedSize.first.dp
        val photoHeight = computedSize.second.dp
        var imageAspectRatio by remember { mutableStateOf<Float?>(null) }
        val firstImageOrAudioUrl = msg.imageUrls.firstOrNull() ?: msg.imageUrl?.takeIf { it.isNotEmpty() }
val isAudioMsg = firstImageOrAudioUrl != null && (firstImageOrAudioUrl.contains(".m4a") || firstImageOrAudioUrl.contains("audio_") || firstImageOrAudioUrl.contains(".mp3"))
val isVideoNoteMsg = msg.messageType == "video_note" || (firstImageOrAudioUrl != null && firstImageOrAudioUrl.contains("round_"))
Box(Modifier.then(when { isAudioMsg || isVideoNoteMsg -> Modifier.wrapContentWidth(); msg.imageUrls.isNotEmpty() || !msg.imageUrl.isNullOrEmpty() -> Modifier.width(280.dp); else -> Modifier.width(androidx.compose.foundation.layout.IntrinsicSize.Max).widthIn(max = 280.dp) }).then(if (onClick != null) Modifier.pointerInput(msg.id) {
            detectTapGestures(
                onTap = { localOffset ->
                    onTapWithCoords?.invoke(localOffset)
                    onClick?.invoke()
                },
                onLongPress = { localOffset ->
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    onTapWithCoords?.invoke(localOffset)
                    onLongClick?.invoke()
                }
            )
        } else Modifier).then(if (isHighlighted && highlightAlpha > 0f) Modifier.background(Color(0xFF339DFF).copy(alpha = 0.35f * highlightAlpha), RoundedCornerShape(ts, te, be, bs)) else Modifier).clip(RoundedCornerShape(ts, te, be, bs)).then(if (isVideoNoteMsg) Modifier else Modifier.background(
            Brush.verticalGradient(
                colors = if (isMine) listOf(Color(0xFF5EA8FF), Color(0xFF339DFF))
                         else listOf(Color(0xFF3A3A48), Color(0xFF2A2A38))
            )
        )).then(if (isHighlighted && highlightAlpha > 0f) Modifier.background(Color(0xFF339DFF).copy(alpha = 0.35f * highlightAlpha), RoundedCornerShape(ts, te, be, bs)) else Modifier)) {
            Column(Modifier.widthIn(max = 280.dp).then(if (isAudioMsg) Modifier else Modifier).padding(if (isVideoNoteMsg) 0.dp else if (msg.imageUrls.isNotEmpty() || !msg.imageUrl.isNullOrEmpty()) 2.dp else 1.dp)) {
                        // ═══ Reply to story preview ═══
                        // ─── Forwarded from плашка (внутри bubble) ───
                        if (!msg.forwardedFrom.isNullOrEmpty()) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
                                Text(
                                    "Forwarded from",
                                    color = if (isMine) Color.White.copy(alpha = 0.75f) else OnSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                                            .data("http://2.26.71.102:8010/avatars/" + (msg.forwardedFrom ?: "") + "/avatar.jpg")
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Avatar",
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                        modifier = Modifier.size(18.dp).clip(CircleShape).background(if (isMine) Color.White.copy(alpha = 0.3f) else Primary.copy(alpha = 0.3f))
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        msg.forwardedName ?: msg.forwardedFrom ?: "",
                                        color = if (isMine) Color.White else OnSurface,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                if (!msg.forwardedText.isNullOrEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth()) {
                                        Text(
                                            msg.forwardedText.take(200),
                                            color = if (isMine) Color.White.copy(alpha = 0.9f) else OnSurface,
                                            fontSize = 13.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(end = 50.dp) // Отступ, чтобы текст не наезжал на время
                                        )
                                        // Время в правом нижнем углу
                                        Row(
                                            modifier = Modifier.align(Alignment.BottomEnd),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                try {
                                                    java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(msg.time.toLong() * 1000))
                                                } catch (e: Exception) { msg.time ?: "" },
                                                fontSize = 11.sp,
                                                color = if (isMine) Color.White.copy(alpha = 0.7f) else OnSurfaceVariant
                                            )
                                            if (isMine) {
                                                Spacer(Modifier.width(2.dp))
                                                Icon(
                                                    imageVector = if ((msg.status == "read")) Icons.Filled.DoneAll else Icons.Filled.Done,
                                                    contentDescription = null,
                                                    tint = if ((msg.status == "read")) Color(0xFF4CAF50) else Color.White.copy(alpha = 0.7f),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (!isAudioMsg && msg.replyToStoryId > 0 && !msg.replyToStoryFilename.isNullOrEmpty()) {
                            Row(
                                Modifier
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isMine) Color.Black.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.12f))
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                coil.compose.AsyncImage(
                                    model = "http://2.26.71.102:8020/stories/${msg.replyToStoryFilename}",
                                    contentDescription = "story",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(6.dp))
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                androidx.compose.material3.Text(
                                    "Ответ на story",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                androidx.compose.material3.Text(
                                    msg.replyToStoryAuthor ?: "",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                        }
                // removed rlog for perf
                // ═══ ПРОВЕРКА: это документ/файл, а не медиа? ═══
                val firstUrl = msg.imageUrls.firstOrNull() ?: msg.imageUrl
                val cleanUrl = firstUrl?.substringBefore("?")?.lowercase() ?: ""
                val isDocument = cleanUrl.isNotEmpty() && !listOf(
                    ".jpg", ".jpeg", ".png", ".webp", ".gif",
                    ".mp4", ".mkv", ".webm",
                    ".mp3", ".m4a", ".ogg", ".wav"
                ).any { cleanUrl.endsWith(it) }
                
                if (isDocument) {
                    var showFileMenu by remember { mutableStateOf(false) }
var showMoreMenu by remember { mutableStateOf(false) }
                    val fileName = firstUrl?.substringAfterLast("/")?.substringBefore("?")?.takeIf { it.isNotBlank() } ?: "Unknown File"
                    if (msg.status == "pending") {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp).widthIn(max = 240.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.size(40.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f)),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                androidx.compose.material3.CircularProgressIndicator(color = androidx.compose.ui.graphics.Color.White, strokeWidth = 2.dp, modifier = androidx.compose.ui.Modifier.size(22.dp))
                            }
                            androidx.compose.foundation.layout.Spacer(androidx.compose.ui.Modifier.width(12.dp))
                            androidx.compose.material3.Text("Загрузка…", color = if (isMine) androidx.compose.ui.graphics.Color.White else androidx.compose.material3.MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                        }
                    } else {
                    val (fileIcon, iconColor) = getFileIconAndColor(fileName)
                    
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp).widthIn(max = 260.dp).clickable {
                            // Поглощаем тап по карточке файла: меню не открывается.
                            // (Открытие файла по тапу — следующим шагом)
                        },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.size(40.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f)),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            androidx.compose.material3.Icon(fileIcon, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White, modifier = androidx.compose.ui.Modifier.size(24.dp))
                        }
                        androidx.compose.foundation.layout.Spacer(androidx.compose.ui.Modifier.width(12.dp))
                        androidx.compose.foundation.layout.Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                            androidx.compose.material3.Text(
                                text = fileName,
                                color = if (isMine) androidx.compose.ui.graphics.Color.White else androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            androidx.compose.material3.Text(
                                text = "File",
                                color = if (isMine) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f) else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        androidx.compose.material3.IconButton(
                            onClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                onClick?.invoke()
                            },
                            modifier = androidx.compose.ui.Modifier.size(32.dp)
                        ) {
                            androidx.compose.material3.Icon(
                                androidx.compose.material.icons.Icons.Filled.MoreVert,
                                contentDescription = "Menu",
                                tint = if (isMine) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f) else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = androidx.compose.ui.Modifier.size(20.dp)
                            )
                        }
                        if (showFileMenu) {
                            androidx.compose.material3.DropdownMenu(
                                expanded = showFileMenu,
                                onDismissRequest = { showFileMenu = false }
                            ) {
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { androidx.compose.material3.Text("Reply") },
                                    onClick = { showFileMenu = false; onLongClick?.invoke() }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { androidx.compose.material3.Text("Copy") },
                                    onClick = { showFileMenu = false }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { androidx.compose.material3.Text("Forward") },
                                    onClick = { showFileMenu = false }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { androidx.compose.material3.Text("Delete") },
                                    onClick = { showFileMenu = false; onLongClick?.invoke() }
                                )
                            }
                        }
                    }
                                    }
                } else if (msg.imageUrls != null && msg.imageUrls.isNotEmpty()) {
                    val firstUrl = msg.imageUrls.first()
                    android.util.Log.d("DEBUG_MEDIA", "firstUrl = $firstUrl")
                    val isAudio = firstUrl.contains(".m4a") || firstUrl.contains("audio_") || firstUrl.contains(".mp3")
                    val isVideoNote = msg.messageType == "video_note" || firstUrl.contains("round_")
                    val isVideo = !isVideoNote && (firstUrl.contains(".mp4") || firstUrl.contains("video_") || firstUrl.contains(".webm"))
                    
                    if (isAudio) {
                        Box {
                            com.feder.compose.audio.AudioBubble(
                            msgId = msg.id,
                            senderLabel = msg.from,
                            audioUrl = firstUrl,
                            token = token,
                            isMine = isMine,
                            time = time,
                            msgStatus = msg.status,
                            onLongClick = { haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress); onClick?.invoke() },
                            chainProvider = {
                                val audioKeys = listOf(".m4a", "audio_", ".mp3")
                                val list = messages
                                    .filter { m: MsgItem -> m.from == msg.from && (m.imageUrls.firstOrNull()?.let { u -> audioKeys.any { u.contains(it) } } ?: false) }
                                    .sortedBy { m: MsgItem -> m.timeVal }
                                    .map { m: MsgItem -> val u = (m.imageUrls.firstOrNull() ?: "").trim().trim('"'); val full = if (u.startsWith("LOCAL:")) u.removePrefix("LOCAL:") else "http://2.26.71.102:8002/audio/" + u.substringAfterLast('/') + "?token=$token"; com.feder.compose.audio.VoiceChain.Track(m.id, full, m.from, m.time) }
                                android.util.Log.d("CHAIN", "tracks=" + list.size + " for msg=" + msg.id + " from=" + msg.from)
                                list
                            }
                        )
                            if (selectionMode) {
                                Box(Modifier.matchParentSize().clickable { onClick?.invoke() })
                            }
                        }
                    } else if (isVideoNote) {
                        com.feder.compose.video.RoundVideoNote(
                            videoUrl = firstUrl,
                            token = token,
                            isMine = isMine,
                            time = time,
                            msgStatus = msg.status,
                            isVisible = true,
                            onLongPress = { haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress); onClick?.invoke() },
                            msgId = msg.id
                        )
                    } else if (isVideo) {
                        com.feder.compose.video.VideoBubble(
                            videoUrl = firstUrl,
                            token = token,
                            isMine = isMine,
                            time = time,
                            msgStatus = msg.status,
                            thumbUrl = null,
                            isVisible = true,
                            onLongPress = { haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress); onClick?.invoke() }
                        )
                    } else {
                        Column(Modifier.fillMaxWidth()) {
                        msg.imageUrls.forEachIndexed { index, url ->
                            Box {
                                if (uploadingPhotos && msg.status == "pending") {
                                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                                    }
                                }
                                AsyncImage(
                                    imageLoader = LocalContext.current.imageLoader,
                                    placeholder = null,  // показываем только когда загрузилось
                                    model = ImageRequest.Builder(LocalContext.current).data(
                                        if (url.startsWith("content://") || url.startsWith("file://")) url
                                        else if (url.contains("?")) url 
                                        else if (url.startsWith("http")) "$url?token=$token" 
                                        else "http://2.26.71.102:8014/uploads/$url?token=$token"
                                    )
                                        .size(360, 480)
                                        .crossfade(false)
                                        .diskCacheKey(url + "_msg_" + msg.id)
                                        .memoryCacheKey(url + "_msg_" + msg.id)
                                        .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                                        .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                                        .build(),
                                    contentDescription = "photo",
                                    modifier = Modifier
                                        .sizeIn(maxWidth = 280.dp, maxHeight = 600.dp)
                                        .aspectRatio(if (imageAspectRatio != null && imageAspectRatio!! > 0.05f) imageAspectRatio!! else 0.75f)
                                        // FIX_HERO_STEP3_V4: сохраняем в ЛОКАЛЬНЫЙ state
                                        .onGloballyPositioned { coords ->
                                            val pos = coords.positionInWindow()
                                            val size = coords.size
                                            lastPhotoRect = androidx.compose.ui.geometry.Rect(
                                                pos.x,
                                                pos.y,
                                                pos.x + size.width,
                                                pos.y + size.height
                                            )
                                        }
                                        .combinedClickable(
                                            onClick = {
                                                // FIX_SELECT_PHOTO_V2: в режиме выбора — toggle, иначе — открыть фото
                                                if (selectionMode) {
                                                    onClick?.invoke()
                                                } else {
                                                    // FIX_HERO_STEP3_V4: передаём координаты ЭТОГО фото
                                                    lastPhotoRect?.let { r -> onPhotoRectReady?.invoke(r) }
                                                    fullScreenPhoto = if (url.startsWith("content://") || url.startsWith("file://")) url else if (url.contains("?")) url else if (url.startsWith("http")) "$url?token=$token" else "http://2.26.71.102:8012/uploads/$url?token=$token"
                                                }
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                                onClick?.invoke()
                                            }
                                        )
                                        .then(if (msg.imageUrls.size > 1) Modifier.aspectRatio(1f) else Modifier)
                                        .clip(RoundedCornerShape(ts, te, be, bs))
                                        .border(0.5.dp, androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.08f), RoundedCornerShape(if (index == 0) 16.dp else 8.dp)),
                                    contentScale = ContentScale.FillWidth,
                                    onError = {
                                        android.util.Log.d("ChatScreen", "IMG_ERR msg=${msg.id} url=$url err=${it.result.throwable}")
                                        if (!brokenMediaIds.contains(msg.id)) brokenMediaIds.add(msg.id)
                                    },
                                    onSuccess = {
                                        if (brokenMediaIds.contains(msg.id)) brokenMediaIds.remove(msg.id)
                                    }
                                )
                                if (index == msg.imageUrls.lastIndex && msg.reactions.isEmpty()) {
                                    Surface(
                                        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = SurfaceContainerHigh
                                    ) {
                                        Row(Modifier.padding(horizontal = 5.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                            if (msg.isPinned) { Icon(androidx.compose.material.icons.Icons.Filled.PushPin, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(14.dp).padding(end = 2.dp)) }
                                            Text(time, color = Color.White, fontSize = 11.sp, maxLines = 1, softWrap = false)
                                            if (isMine) {
                                                Spacer(Modifier.width(1.dp))
                                                val checkText = when (msg.status) {
                                                    "read" -> "✓✓"
                                                    "received" -> "✓"
                                                    else -> "✓"
                                                }
                                                val checkColor = when (msg.status) { "read" -> Color(0xFF4CAF50); else -> Color.White }
                                                Icon(imageVector = if (checkText.contains("✓✓")) Icons.Filled.DoneAll else Icons.Filled.Done, contentDescription = null, tint = checkColor, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            if (index < (msg.imageUrls.lastIndex ?: 0)) Spacer(Modifier.height(2.dp))
                        }
                        // Подпись (текст) под фото (только для обычных, не пересланных)
                        if (msg.text.isNotEmpty() && msg.forwardedFrom.isNullOrEmpty()) {
                            Text(
                                msg.text,
                                color = if (isMine) OnPrimaryContainer else OnSurfaceVariant,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        // ─── Link Preview ───
                        if (msg.text.isNotEmpty() && linkPreviewRepo != null) {
                            val firstUrl = extractFirstUrl(msg.text)
                            if (firstUrl != null) {
                                Spacer(Modifier.height(4.dp))
                                LinkPreviewCard(
                                    url = firstUrl,
                                    token = token,
                                    isMine = isMine,
                                    time = time,
                                    msgStatus = msg.status,
                                    repository = linkPreviewRepo,
                                    onYouTubeClick = onYouTubeClick
                                )
                            }
                        }
                    }
                    }  // end else (photo)
                } else if (msg.imageUrl != null) {
                    Box {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(if (msg.imageUrl?.startsWith("content://") == true || msg.imageUrl?.startsWith("file://") == true) msg.imageUrl else if (msg.imageUrl?.startsWith("http") == true) "${msg.imageUrl}?token=$token" else "http://2.26.71.102:8012/uploads/${msg.imageUrl}?token=$token")
                            .size(360, 480)
                            .crossfade(false)
                            .diskCacheKey((msg.imageUrl ?: "").substringBefore("?"))
                            .memoryCacheKey((msg.imageUrl ?: "").substringBefore("?"))
                            .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                            .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                            .build(),
                            contentDescription = "photo",
                            modifier = Modifier.width(photoWidth).height(photoHeight).clip(RoundedCornerShape(ts, te, be, bs)).border(0.1.dp, OutlineVariant.copy(alpha = 0.04f), RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        if (time.isNotEmpty() && msg.reactions.isEmpty()) {
                            Surface(
                                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceContainerHigh
                            ) {
                                Row(Modifier.padding(horizontal = 5.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (msg.isPinned) { Icon(androidx.compose.material.icons.Icons.Filled.PushPin, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(14.dp).padding(end = 2.dp)) }
                                    Text(time, color = Color.White, fontSize = 11.sp, maxLines = 1, softWrap = false)
                                    if (isMine) {
                                        Spacer(Modifier.width(1.dp))
                                        val checkText = when (msg.status) {
                                            "read" -> "✓✓"
                                            "received" -> "✓"
                                            else -> "✓"
                                        }
                                        val checkColor = when (msg.status) { "read" -> Color(0xFF4CAF50); else -> Color.White }
                                        Icon(imageVector = if (checkText.contains("✓✓")) Icons.Filled.DoneAll else Icons.Filled.Done, contentDescription = null, tint = checkColor, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            if (msg.imageUrls.isEmpty() && msg.imageUrl == null) {
                Row(
                    Modifier.padding(horizontal = 6.dp, vertical = 3.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (text.isNotEmpty()) {
                        Text(
                            text,
                            color = if (isMine) Color.White else OnSurface,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    // Скрыть время, если есть link preview (оно уже внутри карточки)
                    val hasLinkPreview = linkPreviewRepo != null && extractFirstUrl(text) != null
                    if (time.isNotEmpty() && msg.reactions.isEmpty() && !hasLinkPreview && msg.forwardedFrom.isNullOrEmpty()) {
                        Spacer(Modifier.width(6.dp))
                        Row(modifier = Modifier.align(Alignment.Bottom).offset(y = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (msg.isPinned) { Icon(androidx.compose.material.icons.Icons.Filled.PushPin, null, tint = if (isMine) Color.White.copy(alpha = 0.5f) else OnSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(14.dp).padding(end = 2.dp)) }
                            Text(time, color = if (isMine) Color.White.copy(alpha = 0.7f) else OnSurfaceVariant, fontSize = 10.sp, maxLines = 1, softWrap = false)
                            if (isMine) {
                                Spacer(Modifier.width(2.dp))
                                val checkText = when (msg.status) {
                                    "pending" -> "✓"
                                    "sent" -> "✓"
                                    "received" -> "✓"
                                    "read" -> "✓✓"
                                    else -> "✓"
                                }
                                val checkColor = when (msg.status) {
                                    "read" -> Color(0xFF4CAF50)
                                    else -> Color.White.copy(alpha = 0.7f)
                                }
                                Icon(imageVector = if (checkText.contains("✓✓")) Icons.Filled.DoneAll else Icons.Filled.Done, contentDescription = null, tint = checkColor, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                // ─── Link Preview (для обычного текста) ───
                if (text.isNotEmpty() && linkPreviewRepo != null) {
                    val firstUrl = extractFirstUrl(text)
                    if (firstUrl != null) {
                        Spacer(Modifier.height(4.dp))
                        LinkPreviewCard(
                            url = firstUrl,
                            token = token,
                            isMine = isMine,
                            time = time,
                            msgStatus = msg.status,
                            repository = linkPreviewRepo,
                            onYouTubeClick = onYouTubeClick
                        )
                    }
                }
            }
            if (msg.reactions.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    msg.reactions.forEach { r ->
                        ReactionPill(r = r, allChats = allChats, myUsername = myUsername, onClick = { onReactionToggle?.invoke(msg.id, r.emoji) }, onLongClick = { })
                        Spacer(Modifier.width(4.dp))
                    }
                    // Если фото-сообщение — время справа в этом же ряду
                    if (time.isNotEmpty() && msg.forwardedFrom.isNullOrEmpty()) {
                        Spacer(Modifier.weight(1f))
                        Text(if (msg.edited) "$time (изменено)" else time, color = if (isMine) Color.White.copy(alpha = 0.7f) else OnSurfaceVariant, fontSize = 10.sp, maxLines = 1, softWrap = false)
                        if (isMine) {
                            Spacer(Modifier.width(2.dp))
                            val checkText = when (msg.status) {
                                "pending" -> "✓"
                                "sent" -> "✓"
                                "received" -> "✓"
                                "read" -> "✓✓"
                                else -> "✓"
                            }
                            val checkColor = when (msg.status) { "read" -> Color(0xFF4CAF50); else -> Color.White }
                            Icon(imageVector = if (checkText.contains("✓✓")) Icons.Filled.DoneAll else Icons.Filled.Done, contentDescription = null, tint = checkColor, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            }
            }
        }
}
@Composable
fun MiniAvatar(url: String?, username: String) {
    val bg = remember(username) {
        val palette = listOf(
            Color(0xFF339DFF), Color(0xFFE17076),
            Color(0xFF7BC862), Color(0xFFE5CA77),
            Color(0xFFA695E7), Color(0xFFEE7AAE)
        )
        palette[kotlin.math.abs(username.hashCode()) % palette.size]
    }
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrBlank()) {
            Text(
                text = username.take(1).uppercase(),
                fontSize = 9.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        } else {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(if (url.startsWith("/")) "http://2.26.71.102:8010$url" else url)
                    .crossfade(false)
                    .build(),
                contentDescription = username,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MenuRow(text: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color(0xFFD1D5DB), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = text, fontSize = 17.sp, fontWeight = FontWeight.Medium, color = Color(0xFFD1D5DB), lineHeight = 17.sp)
    }
}

@OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class
)

@Composable
fun ReplySwipeBox(msgId: Long, onReply: () -> Unit, content: @Composable () -> Unit) {
    val offset = remember(msgId) { mutableStateOf(0f) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val maxPx = with(density) { 80.dp.toPx() }
    val triggerPx = with(density) { 56.dp.toPx() }
    val slidePx = with(density) { 64.dp.toPx() }
    val progress = (-offset.value / maxPx).coerceIn(0f, 1f)
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val returnJob = remember(msgId) { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val crossed = remember(msgId) { mutableStateOf(false) }
    Box(Modifier.clipToBounds()) {
        if (progress > 0f) {
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).size(32.dp).graphicsLayer { translationX = (1f - progress) * slidePx; alpha = (progress * 1.6f).coerceIn(0f, 1f) }.clip(CircleShape).background(Color.White.copy(alpha = 0.22f * progress)), contentAlignment = Alignment.Center) {
                Icon(painter = painterResource(R.drawable.ic_reply_tg), contentDescription = "reply", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
        Box(Modifier.graphicsLayer { translationX = offset.value }.pointerInput(msgId) {
            detectHorizontalDragGestures(onDragStart = { returnJob.value?.cancel() }, onDragEnd = {
                if (-offset.value > triggerPx) onReply()
                crossed.value = false
                val from = offset.value
                returnJob.value = scope.launch { androidx.compose.animation.core.Animatable(from).animateTo(0f, androidx.compose.animation.core.spring(dampingRatio = 0.85f, stiffness = 420f)) { offset.value = value } }
            }) { _, d ->
                offset.value = (offset.value + d).coerceIn(-maxPx, 0f)
                val now = -offset.value > triggerPx
                if (now && !crossed.value) { crossed.value = true; haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress) } else if (!now && crossed.value) { crossed.value = false }
            }
        }) { content() }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(chatName: String, chatUsername: String, myUsername: String, token: String, avatarUrl: String? = null, lastSeen: Long = 0, isOnline: Boolean = false, isGroup: Boolean = false, groupType: String = "", createdBy: String = "", allChats: List<ChatItem> = emptyList(), wsManager: ProWebSocket? = null, repository: com.feder.compose.repository.ChatRepository? = null, linkPreviewRepo: com.feder.compose.repository.LinkPreviewRepository? = null, onBack: () -> Unit, onProfileClick: () -> Unit = {}, onSavedProfileClick: () -> Unit = {},
    onGroupInfoClick: () -> Unit = {}, onMessageSent: ((String, String) -> Unit)? = null, reactionUpdates: kotlinx.coroutines.flow.SharedFlow<Pair<Long, String>>? = null, onMuteChanged: (String, Boolean) -> Unit = { _, _ -> }, onShareContact: ((String, String, String, String) -> Unit)? = null) {
    // === CHANNEL_ADMIN_FIX ===
    // FIX: fallback для старого Room-кэша без префикса
    val actualChatUsername = chatUsername.removePrefix("channel:").removePrefix("group:")
    val isChannel = groupType == "channel" || actualChatUsername.startsWith("channel:")
    val isGroupChat = isGroup || groupType == "group" || groupType == "channel" || actualChatUsername.startsWith("group:") || actualChatUsername.startsWith("channel:")
    android.util.Log.d("CHANNEL_DEBUG", "chatUsername=$chatUsername groupType=$groupType isChannel=$isChannel isGroupChat=$isGroupChat isGroup=$isGroup")
    // Пока считаем всех админами (потом уточним через created_by)
    val isChannelAdmin = (createdBy == myUsername || createdBy.isEmpty())
    // === END CHANNEL_ADMIN_FIX ===

    val context = LocalContext.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    // Берем реальный токен из SharedPreferences
    val prefs = context.getSharedPreferences("feder_prefs", android.content.Context.MODE_PRIVATE)
    val effectiveToken = prefs.getString("access_token", "") ?: token

    // ─── Системный back (свайп от края + кнопка назад) ───
    androidx.activity.compose.BackHandler(enabled = true) {
        onBack()
    }

    val scope = rememberCoroutineScope()
    var showContactPicker by remember { mutableStateOf(false) }
    var showLocationPicker by remember { mutableStateOf(false) }
    // ─── FEATURE_CHAT_MUTES ───
    var isMuted by remember { mutableStateOf(false) }
    LaunchedEffect(chatUsername) {
        try {
            val url = "http://2.26.71.102:8002/api/mute/list?user=$myUsername"
            val req = okhttp3.Request.Builder().url(url)
                .addHeader("Authorization", "Bearer $effectiveToken").build()
            val resp = withContext(kotlinx.coroutines.Dispatchers.IO) {
                okhttp3.OkHttpClient().newCall(req).execute()
            }
            val body = resp.body?.string() ?: "{}"
            val json = org.json.JSONObject(body)
            val arr = json.optJSONArray("mutes")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    if (arr.optString(i) == chatUsername) { isMuted = true; break }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("MUTE", "load: ${e.message}")
        }
    }
    var messages by remember { mutableStateOf<List<MsgItem>>(emptyList()) }

    // ═══ Запись голосовых сообщений ═══
    val audioRecorder = remember { com.feder.compose.AudioRecorder(context.applicationContext) }
    val videoRecorder = remember { com.feder.compose.VideoRecorder(context.applicationContext) }
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    val videoPreviewView = remember { androidx.camera.view.PreviewView(context.applicationContext).apply { scaleType = androidx.camera.view.PreviewView.ScaleType.FILL_CENTER } }
    var pendingVideoStart by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordMode by remember { mutableStateOf(0) } // 0=audio, 1=round
    val isRecordingState = rememberUpdatedState(isRecording)
    var pinToast by remember { mutableStateOf<String?>(null) } // PIN_TOAST_V2
    val prevPinnedIdsRef = remember(chatUsername) { mutableStateOf<Set<Long>?>(null) }
    var pinsSynced by remember(chatUsername) { mutableStateOf(false) }
    LaunchedEffect(pinnedMessages) {
        val cur = pinnedMessages.map { it.id }.toSet()
        val prev = prevPinnedIdsRef.value
        if (prev != null && pinsSynced) {
            val added = cur - prev
            val removed = prev - cur
            if (added.isNotEmpty()) pinToast = "Message pinned."
            else if (removed.isNotEmpty()) pinToast = "Message unpinned."
        }
        prevPinnedIdsRef.value = cur
    }
    var recordLocked by remember { mutableStateOf(false) }
    var recordTimeSec by remember { mutableStateOf(0) }
    var recordAmplitude by remember { mutableStateOf(0f) }
    var recordOffsetX by remember { mutableStateOf(0f) }
    var recordDragY by remember { mutableStateOf(0f) }
    var recordReleasedBeforeStart by remember { mutableStateOf(false) }
    var voicePreviewFile by remember { mutableStateOf<java.io.File?>(null) }
    var lockedPreviewFile by remember { mutableStateOf<java.io.File?>(null) }
    val recHaptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val recordPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        android.util.Log.d("ChatScreen", "PERMISSION callback granted=$granted")
        if (granted) {
            if (recordMode == 1) {
                // Video: PreviewView уже в дереве, стартуем через LaunchedEffect
                pendingVideoStart = true
                recHaptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
            } else {
                val f = audioRecorder.start()
                recHaptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                android.util.Log.d("ChatScreen", "AUDIO start file=${f?.absolutePath}")
                if (f != null) {
                    if (recordReleasedBeforeStart) {
                        audioRecorder.cancel()
                        recordReleasedBeforeStart = false
                    } else {
                        isRecording = true
                        recordTimeSec = 0
                        recordOffsetX = 0f
                        recordDragY = 0f
                    }
                }
            }
        }
    }
    val cameraPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            // CAMERA granted, теперь запросим RECORD_AUDIO для звука в видео
            recordPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
        }
    }
    // Старт видеозаписи когда PreviewView готов
    LaunchedEffect(pendingVideoStart) {
        if (pendingVideoStart) {
            pendingVideoStart = false
            val f = videoRecorder.start(lifecycleOwner, videoPreviewView)
            android.util.Log.d("ChatScreen", "VIDEO start file=${f?.absolutePath}")
            if (f != null) {
                if (recordReleasedBeforeStart) {
                    videoRecorder.cancel()
                    recordReleasedBeforeStart = false
                } else {
                    isRecording = true
                    recordTimeSec = 0
                    recordOffsetX = 0f
                    recordDragY = 0f
                }
            }
        }
    }
    // Таймер + амплитуда
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (isRecording) {
                kotlinx.coroutines.delay(100L)
                recordTimeSec = if (recordMode == 1) videoRecorder.durationSec else audioRecorder.durationSec
                recordAmplitude = if (recordMode == 1) 0f else (audioRecorder.getAmplitude().toFloat() / 32767f).coerceIn(0f, 1f)
            }
        }
    }
    // Анимация пульсации и свечения
    val audioPulse = rememberInfiniteTransition()
    val audioPulseScale by audioPulse.animateFloat(
        initialValue = 1f, targetValue = if (isRecording) 1.15f else 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse)
    )
    val audioGlowAlpha by audioPulse.animateFloat(
        initialValue = 0.25f, targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse)
    )
    // ═══ /Запись голосовых ═══

    // === Приём реакций из WS через ViewModel (SharedFlow) ===
    if (reactionUpdates != null) {
        LaunchedEffect(reactionUpdates) {
            reactionUpdates.collect { pair ->
                val (mid, rxStr) = pair
                android.util.Log.d("ChatScreen", "REACTION_UPDATE: mid=$mid rx=$rxStr")
                val newList = try {
                    val arr = org.json.JSONArray(rxStr)
                    val list = mutableListOf<Reaction>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val users = mutableListOf<String>()
                        val ua = o.optJSONArray("users")
                        if (ua != null) for (j in 0 until ua.length()) users.add(ua.getString(j))
                        list.add(Reaction(
                            emoji = o.optString("emoji", ""),
                            count = o.optInt("count", 0),
                            users = users,
                            me = users.contains(myUsername)
                        ))
                    }
                    list
                } catch (e: Exception) { emptyList() }
                messages = messages.map { m -> if (m.id == mid) m.copy(reactions = newList) else m }
            }
        }
    }
    var inputText by remember { mutableStateOf("") }
    var selectedMessage by remember { mutableStateOf<MsgItem?>(null) }
    val config = androidx.compose.ui.platform.LocalConfiguration.current
    val screenWidthDp = config.screenWidthDp
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteForAll by remember { mutableStateOf(false) }
    var messageToDelete by remember { mutableStateOf<MsgItem?>(null) }
    var menuAbsOffset by remember { mutableStateOf<androidx.compose.ui.geometry.Offset?>(null) }
    var lazyColumnOffset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var selectedMessageOffset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var clickedMsgOffset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var editMessage by remember { mutableStateOf<MsgItem?>(null) }
    var selectionMode by remember { mutableStateOf(false) }
    var highlightedMessageId by remember { mutableStateOf<Long?>(null) }
    val highlightPhase by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (highlightedMessageId != null) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = if (highlightedMessageId != null) 220 else 900,
            easing = if (highlightedMessageId != null) androidx.compose.animation.core.LinearEasing else androidx.compose.animation.core.FastOutSlowInEasing
        ),
    )
    LaunchedEffect(highlightedMessageId) {
        if (highlightedMessageId != null) {
            kotlinx.coroutines.delay(1400)
            highlightedMessageId = null
        }
    }
    var selectedMessages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var prevSelCount by remember { mutableStateOf(0) }
    LaunchedEffect(selectedMessages.size) {
        if (selectionMode && selectedMessages.isEmpty() && prevSelCount > 0) selectionMode = false
        prevSelCount = selectedMessages.size
    }

    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var replyMessage by remember { mutableStateOf<MsgItem?>(null) }
    var expandInput by remember { mutableStateOf(false) }
    var forwardContacts by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var showForward by remember { mutableStateOf(false) }
    var showChannelForwardSheet by remember { mutableStateOf(false) }
    var forwardTargets by remember { mutableStateOf<Set<String>>(emptySet()) }
    var channelForwardExpanded by remember { mutableStateOf(false) }
    var channelForwardPost by remember { mutableStateOf<MsgItem?>(null) }
    var channelForwardComment by remember { mutableStateOf("") }
    var showDeleteSub by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var preloading by remember { mutableStateOf(false) }
    var isFirstNewMessage by remember { mutableStateOf(true) }
    // token passed from MainActivity
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = Int.MAX_VALUE)
    val gson = remember { Gson() }
    var wsStatus by remember { mutableStateOf("") }
    val ws = wsManager ?: remember(token) { ProWebSocket() }
    LaunchedEffect(token, ws) {
        if (token.isNotEmpty() && wsManager == null) { ws.connect(myUsername, token) }
    }
    android.util.Log.d("WS_CHAT", "ws=$ws wsManager=$wsManager")
    val httpClient = remember { OkHttpClient() }
    
    fun logToDb(message: String) {
        try {
            val logJson = gson.toJson(mapOf("log" to message))
            val logBody = logJson.toRequestBody("application/json".toMediaType())
            httpClient.newCall(Request.Builder().url("http://2.26.71.102:8002/api/logs").post(logBody).build()).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) { response.close() }
            })
        } catch (_: Exception) {}
    }
    var showAttachSheet by remember { mutableStateOf(false) }
    var showMiniApps by remember { mutableStateOf(false) }
    var showEmojiSheet by remember { mutableStateOf(false) }
    var emojiExpanded by remember { mutableStateOf(false) }
    var attachExpanded by remember { mutableStateOf(false) }
    var selectedPhotos by remember { mutableStateOf<Set<android.net.Uri>>(emptySet()) }
    var isSending by remember { mutableStateOf(false) }
    var showFilePicker by remember { mutableStateOf(false) }
    LaunchedEffect(showAttachSheet) { if (showAttachSheet) { selectedPhotos = emptySet(); showContactPicker = false; showFilePicker = false } }
    var viewerUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val camContext = androidx.compose.ui.platform.LocalContext.current
    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            val f = java.io.File(camContext.cacheDir, "feder_cam_" + System.currentTimeMillis() + ".jpg")
            f.outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, it) }
            val u = android.net.Uri.fromFile(f)
            selectedPhotos = selectedPhotos + u
            viewerUri = u
        }
    }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotos = selectedPhotos + uri
            // Меню остаётся открытым до нажатия Send

        }
    }

    // File picker — тот же Set, что фото
    val addPickedFiles: (List<android.net.Uri>) -> Unit = { uris ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}
            }
            val chatUser = actualChatUsername; val user = myUsername; val t = token
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                val urls = mutableListOf<String>()
                for (uri in uris) {
                    try {
                        val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
                        val ext = when {
                            mime.contains("pdf") -> "pdf"
                            mime.contains("word") -> "docx"
                            mime.contains("excel") -> "xlsx"
                            mime.contains("zip") -> "zip"
                            mime.contains("text") -> "txt"
                            mime.contains("image/png") -> "png"
                            mime.contains("image/") -> "jpg"
                            mime.contains("video/") -> "mp4"
                            mime.contains("audio/") -> "mp3"
                            else -> "bin"
                        }
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            val uploaded = PhotoUploader.uploadPhoto(input, "file.$ext", t, chatUser)
                            if (uploaded != null) {
                                val full = if (uploaded.startsWith("http")) uploaded else "http://2.26.71.102:8014/uploads/$uploaded"
                                urls.add(full)
                            }
                        }
                    } catch (e: Exception) { android.util.Log.e("FILE_SEND", "fail", e) }
                }
                if (urls.isNotEmpty()) {
                    try {
                        val sendJson = gson.toJson(mapOf("to" to chatUser, "text" to "", "image_urls" to urls))
                        val body = sendJson.toRequestBody("application/json".toMediaType())
                        val req = okhttp3.Request.Builder().url("http://2.26.71.102:8002/api/chat/send").addHeader("Authorization", "Bearer $t").post(body).build()
                        httpClient.newCall(req).execute().close()
                    } catch (e: Exception) { android.util.Log.e("FILE_SEND", "send fail", e) }
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        for (u in urls) {
                            messages = messages + MsgItem(user, chatUser, "", java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()), "sent", System.currentTimeMillis() / 1000, id = System.currentTimeMillis(), imageUrls = listOf(u))
                        }
                        showAttachSheet = false
                        selectedPhotos = emptySet()
                    }
                } else {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { showAttachSheet = false }
                }
            }
            android.util.Log.d("ChatScreen", "Files picked: ${uris.size}")
        }
    }
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> addPickedFiles(uris) }
    val federFolderContract = remember {
        object : androidx.activity.result.contract.ActivityResultContract<Array<String>, List<android.net.Uri>>() {
            override fun createIntent(context: android.content.Context, input: Array<String>): android.content.Intent {
                val i = android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(android.content.Intent.CATEGORY_OPENABLE)
                    .setType(if (input.isNotEmpty()) input[0] else "*/*")
                    .putExtra(android.content.Intent.EXTRA_ALLOW_MULTIPLE, true)
                if (input.size > 1 && input[1].isNotEmpty()) {
                    i.putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI, android.net.Uri.parse(input[1]))
                }
                return i
            }
            override fun parseResult(resultCode: Int, intent: android.content.Intent?): List<android.net.Uri> {
                if (resultCode != android.app.Activity.RESULT_OK || intent == null) return emptyList()
                val out = mutableListOf<android.net.Uri>()
                val clip = intent.clipData
                if (clip != null && clip.itemCount > 0) {
                    for (k in 0 until clip.itemCount) out.add(clip.getItemAt(k).uri)
                } else {
                    intent.data?.let { out.add(it) }
                }
                return out
            }
        }
    }
    val federFolderPicker = rememberLauncherForActivityResult(federFolderContract) { uris -> addPickedFiles(uris) }
    var forwardSearch by remember { mutableStateOf("") }
    var forwardSelected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var forwardMultiSelect by remember { mutableStateOf(false) }
    var forwardMessage by remember { mutableStateOf("") }
    var youtubeVideoId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(messages) {
        pinnedMessages = messages.filter { it.isPinned }
        currentPinIndex = 0
    }


        LaunchedEffect(selectedMessage) {
        selectedMessage?.let {
            clickedMsgOffset = selectedMessageOffset
            android.util.Log.d("ChatScreen", "OFFSET: x=${selectedMessageOffset.x.toInt()} y=${selectedMessageOffset.y.toInt()}")
        }
    }

    val msgPositions = remember { mutableMapOf<Long, androidx.compose.ui.geometry.Offset>() }
    val msgSizesGlobal = remember { mutableMapOf<Long, androidx.compose.ui.unit.IntSize>() }

    // derivedStateOf — не дёргает recomposition если значение не изменилось
    val dateInHeader = androidx.compose.runtime.derivedStateOf {
        if (!listState.isScrollInProgress) ""
        else {
            val idx = listState.firstVisibleItemIndex
            if (messages.isNotEmpty() && idx < messages.size)
                formatHeaderDate(messages[idx].timeVal)
            else ""
        }
    }
    
    // Функция для получения даты из timeVal
    fun formatLastSeen(timestamp: Long): String {
        val now = System.currentTimeMillis() / 1000
        val diff = now - timestamp
        return when {
            diff < 60 -> "just now"
            diff < 3600 -> "${diff / 60} min ago"
            diff < 86400 -> "${diff / 3600} h ago"
            diff < 172800 -> "yesterday"
            diff < 604800 -> "${diff / 86400} d ago"
            diff < 2592000 -> "${diff / 604800} wk ago"
            else -> "long ago"
        }
    }


    var internalToken = token

    fun saveMsgPosition(msg: MsgItem) {
        if (msg.id > 0 && msg.posY > 0f) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val json = """{"id":${msg.id},"x":${msg.posX},"y":${msg.posY}}"""
                    val body = json.toRequestBody("application/json".toMediaType())
                    httpClient.newCall(Request.Builder().url("http://2.26.71.102:8002/api/message_pos").header("Authorization", "Bearer ${internalToken.ifEmpty { token }}").post(body).build()).execute().close()
                } catch (_: Exception) {}
            }
        }
    }
    LaunchedEffect(chatUsername) {
        rlog("ChatScreen", "OPEN chat=$chatUsername me=$myUsername")
        repository?.markRead(actualChatUsername)

        withContext(Dispatchers.IO) {
            var loadedFromRoom = false

            repository?.let { repo ->
                val cachedMessages = repo.getMessages(myUsername, actualChatUsername)
                rlog("ChatScreen", "ROOM read: ${cachedMessages.size} msgs")
                if (cachedMessages.isNotEmpty()) {
                    loadedFromRoom = true
                    val list = cachedMessages.map { entity ->
                        MsgItem(
                            imageUrls = try {
                                if (!entity.imageUrls.isNullOrBlank()) {
                                    if (entity.imageUrls.startsWith("[")) {
                                        gson.fromJson(entity.imageUrls, object : com.google.gson.reflect.TypeToken<List<String>>() {}.type) ?: emptyList()
                                    } else {
                                        entity.imageUrls.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                    }
                                } else emptyList()
                            } catch (_: Exception) { emptyList() },
                            from = entity.fromUser ?: "unknown",
                            to = entity.toUser ?: "unknown",
                            text = entity.text ?: "",
                            time = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                                .format(java.util.Date(entity.timeVal * 1000)),
                            status = if (entity.isRead) "read" else "sent",
                            timeVal = entity.timeVal,
                            id = entity.id,
                            posX = entity.posX ?: 0f,
                            posY = entity.posY ?: 0f,
                            messageType = entity.messageType,
                            stickerId = entity.stickerId,
                            stickerText = entity.stickerText,
                            reactions = try {
                                val json = entity.reactionsJson
                                if (!json.isNullOrBlank()) {
                                    val arr = org.json.JSONArray(json)
                                    val list = mutableListOf<Reaction>()
                                    for (i in 0 until arr.length()) {
                                        val o = arr.getJSONObject(i)
                                        val users = mutableListOf<String>()
                                        val ua = o.optJSONArray("users")
                                        if (ua != null) for (j in 0 until ua.length()) users.add(ua.getString(j))
                                        list.add(Reaction(
                                            emoji = o.optString("emoji", ""),
                                            count = o.optInt("count", 0),
                                            users = users,
                                            me = users.contains(myUsername)
                                        ))
                                    }
                                    list
                                } else emptyList()
                            } catch (e: Exception) { emptyList() }
                        )
                    }
                    withContext(Dispatchers.Main) {
                        messages = list.map { rm ->
                            val cur = messages.find { it.id == rm.id }
                            if (cur != null && cur.reactions.isNotEmpty()) rm.copy(reactions = cur.reactions) else rm
                        }
                    }
                    rlog("ChatScreen", "ROOM applied: ${list.size} msgs")
                }
            }

            // ВСЕГДА грузим с API, даже если есть Room-кэш
            run {
                try {
                    // ВСЕГДА логинимся заново — токен из MainActivity может быть просрочен
                    try {
                        val authJson = gson.toJson(mapOf("username" to myUsername, "password" to myUsername))
                        val authBody = authJson.toRequestBody("application/json".toMediaType())
                        val authResp = httpClient.newCall(Request.Builder()
                            .url("http://2.26.71.102:8002/api/login").post(authBody).build()).execute()
                        val freshToken = JsonParser.parseString(authResp.body?.string() ?: "")
                            .asJsonObject.get("access_token")?.asString ?: ""
                        if (freshToken.isNotEmpty()) {
                            internalToken = freshToken
                            rlog("ChatScreen", "RELOGIN ok token_len=${freshToken.length}")
                        } else {
                            rlog("ChatScreen", "RELOGIN empty token")
                        }
                    } catch (e: Exception) {
                        rlog("ChatScreen", "RELOGIN fail: ${e.message}")
                    }
                    rlog("ChatScreen", "API request /api/messages/$actualChatUsername")
                    val msgResp = httpClient.newCall(Request.Builder()
                        .url(if (isGroupChat) "http://2.26.71.102:8002/api/group/messages?name=${actualChatUsername.removePrefix("channel:").removePrefix("group:")}" else "http://2.26.71.102:8002/api/messages/$actualChatUsername?user=$myUsername")
                        .header("Authorization", "Bearer ${internalToken.ifEmpty { token }}").build()).execute()
                    val body = msgResp.body?.string() ?: "[]"
                    rlog("ChatScreen", "API response code=${msgResp.code} body_len=${body.length}")
                    val type = object : com.google.gson.reflect.TypeToken<List<MsgItem>>() {}.type
                    val loaded = gson.fromJson<List<MsgItem>>(body, type)
                    android.util.Log.d("CHAT_LOAD", "loaded ${loaded.size} msgs, first=${loaded.firstOrNull()?.messageType}")
                    rlog("ChatScreen", "JSON parsed: ${loaded.size} msgs")
                    val withPhotosCount = loaded.count { it.imageUrls.isNotEmpty() || it.imageUrl != null }
                    rlog("ChatScreen", "JSON_WITH_PHOTOS: $withPhotosCount / ${loaded.size}")
                    loaded.filter { it.imageUrls.isNotEmpty() }.take(3).forEach { m ->
                        rlog("ChatScreen", "JSON_PHOTO id=${m.id} urls=${m.imageUrls}")
                    }

                    rlog("ChatScreen", "BEFORE_MAP loaded.size=${loaded.size}")
                    rlog("ChatScreen", "BEFORE_MAP loaded.size=${loaded.size}")
                    val rxMap = try {
                        val ids = loaded.joinToString(",") { it.id.toString() }
                        val rxResp = httpClient.newCall(Request.Builder()
                            .url("http://2.26.71.102:8002/api/reactions?ids=$ids")
                            .header("Authorization", "Bearer ${internalToken.ifEmpty { token }}").build()).execute()
                        val rxBody = rxResp.body?.string() ?: "{}"
                        rxResp.close()
                        val rxObj = com.google.gson.JsonParser.parseString(rxBody).asJsonObject
                        val m = HashMap<Long, List<Reaction>>()
                        for (e in rxObj.entrySet()) {
                            val mid = e.key.toLongOrNull() ?: continue
                            val rows = e.value.asJsonArray.map { it.asJsonObject }
                            m[mid] = rows.groupBy { it.get("emoji")?.asString ?: "" }.map { (emo, list) ->
                                Reaction(emoji = emo, count = list.size, users = list.map { it.get("user")?.asString ?: "" }, me = list.any { it.get("user")?.asString == myUsername })
                            }
                        }
                        m
                    } catch (e: Exception) { emptyMap<Long, List<Reaction>>() }
                    val apiList = try {
                        loaded.reversed().mapIndexed { idx, msg ->
                            try {
                                val urls = msg.imageUrls ?: emptyList()
                                val timeStr = try {
                                    java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                                        .format(java.util.Date(msg.time.toLong() * 1000))
                                } catch (e: Exception) { msg.time ?: "" }
                                msg.copy(
                                    status = msg.status?.ifEmpty { "sent" } ?: "sent",
                                    imageUrls = urls,
                                    text = msg.text ?: "",
                                    timeVal = try { msg.time.toLong() } catch (e: Exception) { 0L },
                                    time = timeStr,
                                    reactions = rxMap[msg.id] ?: (msg.reactions ?: emptyList()),
                                            replyToStoryId = msg.replyToStoryId,
                                            replyToStoryFilename = msg.replyToStoryFilename,
                                            replyToStoryAuthor = msg.replyToStoryAuthor,
                                )
                            } catch (e: Exception) {
                                rlog("ChatScreen", "MAP_ITEM_FAIL idx=$idx id=${msg.id} err=${e.message}")
                                MsgItem(
                                    id = msg.id,
                                    from = msg.from ?: "unknown",
                                    to = msg.to ?: "unknown",
                                    text = msg.text ?: "",
                                    timeVal = 0L,
                                    time = "",
                                    status = "sent",
                                    imageUrls = emptyList(),
                                    posX = 0f,
                                    posY = 0f
                                )
                            }
                        }
                    } catch (e: Exception) {
                        rlog("ChatScreen", "MAP_FAIL: ${e.message}")
                        emptyList()
                    }
                    rlog("ChatScreen", "AFTER_MAP apiList.size=${apiList.size}")
                    val apiWithPhotos = apiList.count { it.imageUrls.isNotEmpty() }
                    rlog("ChatScreen", "AFTER_MAP_PHOTOS: $apiWithPhotos / ${apiList.size}")
                    // Мержим: Room-кэш + API, убираем дубли по id
                    // withContext убран — LaunchedEffect уже на Main
                    val mergedMap = LinkedHashMap<Long, MsgItem>()
                    messages.forEach { mergedMap[it.id] = it }
                    apiList.forEach { mergedMap[it.id] = it }
                    val merged = mergedMap.values.sortedBy { it.timeVal }
                    rlog("ChatScreen", "MERGE done: total=${merged.size} (room+api)")
                    rlog("ChatScreen", "BEFORE_ASSIGN merged.size=${merged.size}")
                    messages = merged
                    // Пересчитываем плашку пина ПОСЛЕ merge (API даёт isPinned, room — нет)
                    pinnedMessages = merged.filter { it.isPinned }
                    pinsSynced = true
                    prevPinnedIdsRef.value = pinnedMessages.map { it.id }.toSet()
                    currentPinIndex = 0
                    rlog("ChatScreen", "AFTER_ASSIGN messages.size=${messages.size} pinned=${pinnedMessages.size}")

                    repository?.let { r ->
                        r.saveMessages(apiList.map { m ->
                            com.feder.compose.data.entity.MessageEntity(
                                id = m.id,
                                fromUser = m.from,
                                toUser = m.to,
                                text = m.text,
                                timeVal = m.timeVal,
                                imageUrls = m.imageUrls.joinToString(","),
                                isRead = m.status == "read",
                                messageType = m.messageType,
                                stickerId = m.stickerId,
                                stickerText = m.stickerText
                            )
                        })
                    }

                    httpClient.newCall(Request.Builder()
                        .url("http://2.26.71.102:8002/api/mark_read/$actualChatUsername")
                        .header("Authorization", "Bearer ${internalToken.ifEmpty { token }}")
                        .post(RequestBody.create("application/json".toMediaType(), "")).build()
                    ).enqueue(object : okhttp3.Callback {
                        override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
                        override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) { response.close() }
                    })
                } catch (e: Exception) {
                    android.util.Log.e("ChatScreen", "API load error: ${e.message}")
                }
            }
        }

        // Preload последних 10 фото — ПАРАЛЛЕЛЬНО
        val photosToLoad = withContext(Dispatchers.Main) {
            messages.flatMap { it.imageUrls }
                .filter { it.isNotBlank() && !it.startsWith("content://") && !it.startsWith("file://") && !it.startsWith("uploading_") }
                .distinct()
                .takeLast(10)
        }
        if (photosToLoad.isNotEmpty()) {
            withContext(Dispatchers.Main) { preloading = true }
            val ctx = context.applicationContext
            withContext(Dispatchers.IO) {
                photosToLoad.map { url ->
                    async {
                        val fullUrl = if (url.startsWith("http")) {
                            if (url.startsWith("content://") || url.startsWith("file://")) url
                            else if (url.contains("?")) url else "$url?token=${internalToken.ifEmpty { token }}"
                        } else "http://2.26.71.102:8014/uploads/$url?token=${internalToken.ifEmpty { token }}"
                        try {
                            val cacheKey = fullUrl.substringBefore("?")
                            val req = ImageRequest.Builder(ctx)
                                .data(fullUrl)
                                .memoryCacheKey(cacheKey)
                                .diskCacheKey(cacheKey)
                                .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                                .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                                .build()
                            val result = ctx.imageLoader.execute(req)
                            rlog("Preload", "loaded $cacheKey success=${result is coil.request.SuccessResult}")
                        } catch (e: Exception) {
                            android.util.Log.e("Preload", "fail $url: ${e.message}")
                        }
                    }
                }.awaitAll()
            }
            // Даём Coil время записать в память
            kotlinx.coroutines.delay(100)
            withContext(Dispatchers.Main) { preloading = false }
        }

        withContext(Dispatchers.Main) {
            isLoading = false
        }
    }
    // === WS_ONMESSAGE_V1 ===
    ws.onMessage = { json ->
        try {
            val obj = com.google.gson.JsonParser.parseString(json).asJsonObject
            val type = obj.get("type")?.asString ?: ""
            if (type == "message") {
                val fromUser = obj.get("from")?.asString ?: ""
                val toUser = obj.get("to")?.asString ?: ""
                val text = obj.get("text")?.asString ?: ""
                val timeVal = try { obj.get("time")?.asLong ?: (System.currentTimeMillis() / 1000) } catch (_: Exception) { System.currentTimeMillis() / 1000 }
                val msgId = try { obj.get("id")?.asLong ?: System.currentTimeMillis() } catch (_: Exception) { System.currentTimeMillis() }
                val urls: List<String> = try {
                    val arr = obj.getAsJsonArray("imageUrls")
                    if (arr == null) emptyList() else arr.map { it.asString }.filter { it.isNotBlank() }
                } catch (_: Exception) { emptyList() }

                // К какому чату относится?
                val isForThisChat = when {
                    actualChatUsername.startsWith("group:") -> toUser == actualChatUsername.removePrefix("channel:").removePrefix("group:")
                    else -> fromUser == actualChatUsername
                }

                if (isForThisChat && fromUser != myUsername) {
                    val timeStr = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                        .format(java.util.Date(timeVal * 1000))
                    val newMsg = MsgItem(
                        from = fromUser,
                        to = toUser,
                        text = text,
                        time = timeStr,
                        status = "received",
                        timeVal = timeVal,
                        id = msgId,
                        imageUrls = urls
                    )
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        if (messages.none { it.id == newMsg.id && it.id > 0 }) {
                            messages = messages + newMsg
                        }
                    }
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            repository?.saveMessage(
                                com.feder.compose.data.entity.MessageEntity(
                                    id = msgId,
                                    fromUser = fromUser,
                                    toUser = toUser,
                                    text = text,
                                    timeVal = timeVal,
                                    imageUrls = "",
                                    messageType = "text",
                                    isRead = false
                                )
                            )
                        } catch (_: Exception) {}
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ChatScreen", "WS onMessage error: ${e.message}")
        }
    }
    // === /WS_ONMESSAGE_V1 ===

        LaunchedEffect(internalToken) {
        if (internalToken.isEmpty()) return@LaunchedEffect
        // ws уже подключен из ViewModel
    }

    // Обновляем дату в шапке при прокрутке
            // dateInHeader теперь derivedStateOf — не нужен LaunchedEffect
            // При открытии чата — мгновенно вниз к ПОСЛЕДНЕМУ элементу LazyColumn
    LaunchedEffect(chatUsername) {
        kotlinx.coroutines.delay(100)
        val total = listState.layoutInfo.totalItemsCount
        kotlinx.coroutines.delay(120)
                val total2 = listState.layoutInfo.totalItemsCount
                if (total2 > 0) listState.scrollToItem(total2 - 1)
    }


    
    
    // Автоскролл вниз при новом сообщении (как в Telegram)
    LaunchedEffect(messages.size, messages.lastOrNull()?.id) {
        if (messages.isEmpty()) return@LaunchedEffect
        kotlinx.coroutines.delay(50)
        val total = listState.layoutInfo.totalItemsCount
        if (total > 0) {
            try {
                listState.animateScrollToItem(total - 1)
            } catch (e: Exception) {
                android.util.Log.e("ChatScreen", "autoscroll: ${e.message}")
            }
        }
    }
    
    // Загрузка реакций при открытии чата / обновлении сообщений
    LaunchedEffect(messages.size) {
        if (messages.isEmpty()) return@LaunchedEffect
        val ids = messages.takeLast(50).mapNotNull { it.id.takeIf { id -> id > 0 } }
        if (ids.isEmpty()) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            try {
                val reqJson = gson.toJson(mapOf("ids" to ids))
                val reqBody = reqJson.toRequestBody("application/json".toMediaType())
                val resp = httpClient.newCall(
                    Request.Builder()
                        .url("http://2.26.71.102:8016/api/reactions/batch")
                        .header("Authorization", "Bearer ${internalToken.ifEmpty { token }}")
                        .post(reqBody).build()
                ).execute()
                val respText = resp.body?.string() ?: "{}"
                resp.close()
                android.util.Log.d("ChatScreen", "BATCH_RESP: ${respText.take(200)}")
                val obj = org.json.JSONObject(respText)
                val updated = messages.map { m ->
                    val arr = obj.optJSONArray(m.id.toString())
                    if (arr != null) {
                        val list = mutableListOf<Reaction>()
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            val users = mutableListOf<String>()
                            val ua = o.optJSONArray("users")
                            if (ua != null) for (j in 0 until ua.length()) users.add(ua.getString(j))
                            list.add(Reaction(
                                emoji = o.optString("emoji", ""),
                                count = o.optInt("count", 0),
                                users = users,
                                me = users.contains(myUsername)
                            ))
                        }
                        m.copy(reactions = list)
                    } else m
                }
                // Сохраняем reactions в Room
                withContext(Dispatchers.IO) {
                    updated.forEach { m ->
                        if (m.reactions.isNotEmpty()) {
                            try {
                                val arr = org.json.JSONArray()
                                m.reactions.forEach { r ->
                                    val o = org.json.JSONObject()
                                    o.put("emoji", r.emoji)
                                    o.put("count", r.count)
                                    val ua = org.json.JSONArray()
                                    r.users.forEach { ua.put(it) }
                                    o.put("users", ua)
                                    arr.put(o)
                                }
                                repository?.saveMessage(com.feder.compose.data.entity.MessageEntity(
                                    id = m.id,
                                    fromUser = m.from,
                                    toUser = m.to,
                                    text = m.text,
                                    timeVal = m.timeVal,
                                    imageUrls = m.imageUrls.joinToString(","),
                                    messageType = m.messageType,
                                    isRead = m.status == "read",
                                    reactionsJson = arr.toString()
                                ))
                            } catch (_: Exception) {}
                        }
                    }
                }
                withContext(Dispatchers.Main) { messages = updated }
            } catch (e: Exception) {
                android.util.Log.e("ChatScreen", "BATCH_ERR: ${e.message}")
            }
        }
    }

// === REACTIONS API ===
    fun toggleReactionApi(messageId: Long, emoji: String) {
        // Мгновенно обновляем UI
        messages = messages.map { m ->
            if (m.id == messageId) {
                val existing = m.reactions.find { it.emoji == emoji && it.me }
                if (existing != null) {
                    m.copy(reactions = m.reactions.filter { it != existing })
                } else {
                    m.copy(reactions = m.reactions + Reaction(emoji = emoji, count = 1, users = listOf(myUsername), me = true))
                }
            } else m
        }
        // Отправка на сервер (как было)
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Перелогин (чтобы получить свежий токен для реакции)
                var reactionToken = internalToken
                try {
                    val authJson = gson.toJson(mapOf("username" to myUsername, "password" to myUsername))
                    val authBody = authJson.toRequestBody("application/json".toMediaType())
                    val authResp = httpClient.newCall(
                        Request.Builder()
                            .url("http://2.26.71.102:8002/api/login")
                            .post(authBody).build()
                    ).execute()
                    val freshToken = JsonParser.parseString(authResp.body?.string() ?: "")
                        .asJsonObject.get("access_token")?.asString ?: ""
                    if (freshToken.isNotEmpty()) {
                        internalToken = freshToken
                        reactionToken = freshToken
                        android.util.Log.d("ChatScreen", "REACTION_RELOGIN ok")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ChatScreen", "REACTION_RELOGIN fail: ${e.message}")
                }

                val json = gson.toJson(mapOf("message_id" to messageId, "emoji" to emoji))
                val body = json.toRequestBody("application/json".toMediaType())
                val resp = httpClient.newCall(
                    Request.Builder()
                        .url("http://2.26.71.102:8016/api/reaction/toggle")
                        .header("Authorization", "Bearer ${reactionToken.ifEmpty { token }}")
                        .post(body).build()
                ).execute()
                val respText = resp.body?.string() ?: ""
                resp.close()
                android.util.Log.d("ChatScreen", "TOGGLE_RESULT: $respText")
            } catch (e: Exception) {
                android.util.Log.e("ChatScreen", "TOGGLE_ERROR: ${e.message}")
            }
        }
    }
    // === END REACTIONS API ===

    fun sendMessage() {
        // === EDIT_MESSAGE ===
        if (editMessage != null) {
            val msgId = editMessage!!.id
            val newText = inputText.trim()
            if (newText.isEmpty()) return

            // Обновляем локально сразу
            messages = messages.map { if (it.id == msgId) it.copy(text = newText) else it }

            // Отправляем на сервер
            kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val body = gson.toJson(mapOf("id" to msgId, "text" to newText))
                    val req = okhttp3.Request.Builder()
                        .url("http://2.26.71.102:8002/api/chat/edit")
                        .addHeader("Authorization", "Bearer ${internalToken.ifEmpty { token }}")
                        .post(body.toRequestBody("application/json".toMediaType()))
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        android.util.Log.d("ChatScreen", "edit resp: ${resp.body?.string()}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ChatScreen", "edit error: ${e.message}")
                }
            }

            editMessage = null
            inputText = ""
            return
        }
        // === END EDIT_MESSAGE ===


        if (isSending) {
                        return
        }
        isSending = true
        
        // Отправка фото (все выбранные)
        if (selectedPhotos.isNotEmpty()) {
            showAttachSheet = false
            attachExpanded = false
            val uris = selectedPhotos.toList()  // ВСЕ выбранные
            val caption = inputText.trim()       // ← подпись к фото
            selectedPhotos = emptySet()
            uploadingPhotos = true

            // Создаём пузырь для каждого фото сразу (с локальными Uri как превью)
            val tempIds = uris.map { uri ->
                val tempId = System.currentTimeMillis() + uri.hashCode().toLong()
                val localUriStr = uri.toString()
                messages = messages + MsgItem(
                    myUsername, actualChatUsername, caption,     // ← текст!
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                    "pending", System.currentTimeMillis() / 1000,
                    id = tempId, imageUrls = listOf(localUriStr)
                )
                tempId to uri
            }

            // Скролл вниз после добавления всех пузырей
            scope.launch {
                kotlinx.coroutines.delay(100)
                val total = listState.layoutInfo.totalItemsCount
                kotlinx.coroutines.delay(120)
                val total2 = listState.layoutInfo.totalItemsCount
                if (total2 > 0) listState.scrollToItem(total2 - 1)
            }

            // Загружаем все фото ПАРАЛЛЕЛЬНО
            CoroutineScope(Dispatchers.IO).launch {
                val uploadResults = tempIds.map { (tempId, uri) ->
                    async {
                        val uploadedUrl = try {
                            val input = context.applicationContext.contentResolver.openInputStream(uri)
                            if (input != null) {
                                val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
                                val ext = when {
                                    mime.contains("pdf") -> "pdf"
                                    mime.contains("word") -> "docx"
                                    mime.contains("excel") -> "xlsx"
                                    mime.contains("zip") -> "zip"
                                    mime.contains("text") -> "txt"
                                    mime.contains("image/png") -> "png"
                                    mime.contains("image/gif") -> "gif"
                                    mime.contains("image/") -> "jpg"
                                    mime.contains("video/") -> "mp4"
                                    mime.contains("audio/") -> "mp3"
                                    else -> "bin"
                                }
                                PhotoUploader.uploadPhoto(input, "file.$ext", token, actualChatUsername)
                            } else null
                        } catch (e: Exception) { null }
                        tempId to uploadedUrl
                    }
                }.awaitAll()

                // Собираем все URL
                val serverUrls = mutableListOf<String>()
                uploadResults.forEach { (tempId, uploadedUrl) ->
                    if (uploadedUrl != null) {
                        val fullUrl = if (uploadedUrl.startsWith("http")) uploadedUrl
                                      else "http://2.26.71.102:8014/uploads/$uploadedUrl"
                        serverUrls.add(fullUrl)

                        // Обновляем UI
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            val newList = ArrayList<MsgItem>(messages.size)
                            for (m in messages) {
                                if (m.id == tempId) {
                                    newList.add(m.copy(imageUrls = listOf(fullUrl), status = "sent"))
                                } else newList.add(m)
                            }
                            messages = newList
                        }
                    } else {
                        // Ошибка загрузки
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            messages = messages.map { m ->
                                if (m.id == tempId) m.copy(status = "error") else m
                            }.toList()
                        }
                    }
                }

                // Отправляем ОДНО сообщение со всеми URL на сервер
                if (serverUrls.isNotEmpty()) {
                    try {
                        val sendJson = gson.toJson(mapOf(
                            "to" to actualChatUsername, "text" to caption,
                            "image_urls" to serverUrls
                        ))
                        val sendBody = sendJson.toRequestBody("application/json".toMediaType())
                        val resp = httpClient.newCall(
                            Request.Builder()
                                .url(if (isGroupChat || isChannel) "http://2.26.71.102:8002/api/group/send" else "http://2.26.71.102:8002/api/chat/send")
                                .header("Authorization", "Bearer ${internalToken.ifEmpty { token }}")
                                .post(sendBody).build()
                        ).execute()
                        val respText = resp.body?.string() ?: ""
                        resp.close()
                        val serverId = try {
                            org.json.JSONObject(respText).optLong("id", 0L)
                        } catch (_: Exception) { 0L }

                        // Сохраняем в Room: одно сообщение со всеми URL
                        try {
                            repository?.saveMessage(com.feder.compose.data.entity.MessageEntity(
                                id = serverId,
                                fromUser = myUsername,
                                toUser = actualChatUsername,
                                text = caption,        // ← подпись
                                timeVal = System.currentTimeMillis() / 1000,
                                imageUrls = serverUrls.joinToString(","),
                                messageType = "image",
                                isRead = false
                            ))
                        } catch (_: Exception) {}

                        // Заменяем в UI: слить все пузыри в один с serverUrls
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            val firstTempId = uploadResults.firstOrNull()?.first ?: 0L
                            val newList = ArrayList<MsgItem>(messages.size)
                            var merged = false
                            for (m in messages) {
                                if (m.id == firstTempId && !merged) {
                                    newList.add(m.copy(
                                        id = serverId,
                                        text = caption,        // ← подпись
                                        imageUrls = serverUrls,
                                        status = "sent"
                                    ))
                                    merged = true
                                } else if (m.id in tempIds.map { it.first }) {
                                    // Пропускаем дубли
                                } else {
                                    newList.add(m)
                                }
                            }
                            messages = newList
                        }

                        // Удаляем временные записи из Room (если они там были)
                        tempIds.forEach { (tid, _) ->
                            try { repository?.deleteMessage(tid) } catch (_: Exception) {}
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("ChatScreen", "send multi: ${e.message}")
                    }
                }

                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    uploadingPhotos = false
                    isSending = false
                    inputText = ""     // ← очищаем поле ввода
                    scope.launch {
                        kotlinx.coroutines.delay(80)
                        val total = listState.layoutInfo.totalItemsCount
                        kotlinx.coroutines.delay(120)
                val total2 = listState.layoutInfo.totalItemsCount
                if (total2 > 0) listState.scrollToItem(total2 - 1)
                    }
                }
            }
            return
        }

        // Отправка текста через WebSocket
        if (selectedPhotos.isEmpty() && inputText.isNotBlank()) {
            val txt = inputText.trim()
            val txtId = System.currentTimeMillis()
            val msgJson = gson.toJson(mapOf(
                "type" to "message",
                "text" to txt,
                "to" to chatUsername
            ))
            wsManager?.send(msgJson)
            android.util.Log.d("ChatScreen", "WS_SEND: $msgJson")
            onMessageSent?.invoke(chatUsername, txt)
            val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val newMsg = MsgItem(myUsername, chatUsername, txt, now, "pending", System.currentTimeMillis() / 1000, id = txtId)
            messages = messages + newMsg
            // Сохраняем в Room
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    repository?.saveMessage(com.feder.compose.data.entity.MessageEntity(
                        id = txtId,
                        fromUser = myUsername,
                        toUser = actualChatUsername,
                        text = txt,
                        timeVal = System.currentTimeMillis() / 1000,
                        imageUrls = null,
                        isRead = false
                    ))
                } catch (e: Exception) {
                    android.util.Log.e("ChatScreen", "save text: ${e.message}")
                }
            }
            inputText = ""
            isSending = false
            return
        }
        
        
        val text = inputText.trim()
        if (text.isEmpty()) return
        if (editMessage != null) {
            wsManager?.send(gson.toJson(mapOf("type" to "edit", "text" to text, "to" to chatUsername)))
            editMessage = null
            inputText = ""
            return
        }
        val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val txtId = System.currentTimeMillis()
        val newMsg = MsgItem(myUsername, chatUsername, text, now, "pending", System.currentTimeMillis() / 1000, id = txtId, imageUrls = emptyList())
        messages = messages + newMsg
        inputText = ""
        // Автоскролл вниз
        scope.launch {
            kotlinx.coroutines.delay(50)
            kotlinx.coroutines.delay(80)
                val total = listState.layoutInfo.totalItemsCount
                kotlinx.coroutines.delay(120)
                val total2 = listState.layoutInfo.totalItemsCount
                if (total2 > 0) listState.scrollToItem(total2 - 1)
        }

        // Сохраняем в Room
        CoroutineScope(Dispatchers.IO).launch {
            try {
                repository?.saveMessage(com.feder.compose.data.entity.MessageEntity(
                    id = txtId,
                    fromUser = myUsername,
                    toUser = actualChatUsername,
                    text = text,
                    timeVal = System.currentTimeMillis() / 1000,
                    imageUrls = null,
                    isRead = false
                ))
            } catch (e: Exception) {
                android.util.Log.e("ChatScreen", "save text: ${e.message}")
            }
        }

        wsManager?.send(gson.toJson(mapOf("type" to "message", "text" to text, "to" to chatUsername)))
        inputText = ""
        isSending = false
    }


    Box(modifier = Modifier.fillMaxSize().imePadding().pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val ev = awaitPointerEvent()
            val ch = ev.changes.firstOrNull() ?: continue
            // Drag tracking: влево = cancel, вверх = lock
            if (ch.pressed && isRecordingState.value && !recordLocked) {
                val d = ch.positionChange()
                recordOffsetX += d.x
                recordDragY += d.y
                if (recordDragY < -120f) {
                    recordLocked = true
                    recordOffsetX = 0f
                    recordDragY = 0f
                    recHaptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                }
            }
            if (!ch.pressed) recordDragY = 0f
            if (!ch.pressed && isRecordingState.value && !recordLocked) {
                if (recordOffsetX < -100f) {
                    if (recordMode == 1) videoRecorder.cancel() else audioRecorder.cancel()
                } else {
                    val result = if (recordMode == 1) videoRecorder.stop() else audioRecorder.stop()
                    recHaptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    if (result != null) {
                        val (file, _) = result
                        val localId = System.currentTimeMillis()
                        val now = localId / 1000
                        val nowStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                        messages = messages + MsgItem(myUsername, chatUsername, "", nowStr, "pending", now, id = localId, imageUrls = listOf("LOCAL:" + file.absolutePath))
                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            val isVideoNote = recordMode == 1
                            val url = try {
                                if (isVideoNote) com.feder.compose.VideoUploader.uploadVideo(file.inputStream(), file.name, token, chatUsername)
                                else com.feder.compose.AudioUploader.uploadAudio(file.inputStream(), file.name, token, chatUsername)
                            } catch (e: Exception) { null }
                            if (url != null && isVideoNote) {
                                repository?.saveMessage(com.feder.compose.data.entity.MessageEntity(id = localId, fromUser = myUsername, toUser = actualChatUsername, text = "", timeVal = now, imageUrls = url, messageType = "video_note", isRead = false))
                            }
                            if (url != null && isVideoNote) {
                                wsManager?.send(gson.toJson(mapOf("type" to "message", "text" to "", "to" to chatUsername, "image_urls" to listOf(url), "message_type" to "video_note")))
                            }
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                if (url != null) messages = messages.map { if (it.id == localId) it.copy(status = "sent", imageUrls = listOf(url)) else it }
                                file.delete()
                            }
                        }
                    }
                }
                isRecording = false
                recordLocked = false
                recordOffsetX = 0f
            }
        }
    }
}) {
        // Фон чата (картинка из assets)
        coil.compose.AsyncImage(
            model = "file:///android_asset/chat_background.jpg",
            contentDescription = "chat background",
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Затемняющий слой (чтобы сообщения читались)
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)))
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Surface(color = Surface, shadowElevation = 2.dp) {
            if (selectionMode) {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectionMode = false; selectedMessages = emptySet() }) { Icon(Icons.Filled.Close, "close", tint = Primary, modifier = Modifier.size(24.dp)) }
                    Text("${selectedMessages.size} selected", color = OnSurface, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 8.dp))
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = {
                        if (selectedMessages.isNotEmpty()) {
                            showForward = true
                            forwardSelected = emptySet()
                        }
                    }) { Icon(painter = painterResource(R.drawable.ic_forward_outline), contentDescription = "forward", tint = Color.White, modifier = Modifier.size(24.dp)) }
                    IconButton(onClick = {
                        if (selectedMessages.isEmpty()) return@IconButton
                        val ids = selectedMessages.toList()
                        // FIX_DELETE_ROOM + FIX_SUSPEND_DELETE: чистим Room в корутине
                        // (deleteMessage — suspend, нельзя звать из onClick напрямую)
                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                ids.forEach { idStr ->
                                    idStr.toLongOrNull()?.let { numericId ->
                                        repository?.deleteMessage(numericId)
                                    }
                                }
                            } catch (_: Exception) {}
                        }

                        // Локально убрать
                        messages = messages.filter { it.id.toString() !in selectedMessages }
                        // Отправить на сервер
                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            ids.forEach { idStr ->
                                try {
                                    val idLong = idStr.toLongOrNull() ?: return@forEach
                                    val body = org.json.JSONObject().apply {
                                        put("id", idLong)
                                        put("forAll", true)      // FIX_FORALL_TRUE: массовое удаление = у всех
                                        put("user", myUsername)
                                    }
                                    val conn = java.net.URL("http://2.26.71.102:8002/api/chat/delete").openConnection() as java.net.HttpURLConnection
                                    conn.requestMethod = "POST"
                                    conn.setRequestProperty("Content-Type", "application/json")
                                    if (token.isNotEmpty()) conn.setRequestProperty("Authorization", "Bearer $token")
                                    conn.doOutput = true
                                    conn.outputStream.use { it.write(body.toString().toByteArray()) }
                                    conn.responseCode
                                    conn.disconnect()
                                } catch (e: Exception) {
                                    android.util.Log.e("ChatScreen", "delete fail: ${e.message}")
                                }
                            }
                        }
                        // Выход из режима выбора
                        selectedMessages = emptySet()
                        selectionMode = false
                    }) { Icon(painter = painterResource(R.drawable.ic_delete_outline), contentDescription = "delete", tint = Color.White, modifier = Modifier.size(24.dp)) }
                }
            } else {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (searchMode) { searchMode = false; searchQuery = "" } else onBack() }) { Icon(Icons.Filled.ArrowBack, "back", tint = OnSurfaceVariant, modifier = Modifier.size(24.dp)) }
                    if (searchMode) {
                        Spacer(Modifier.width(8.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = OnSurface, fontSize = 16.sp),
                            cursorBrush = SolidColor(Primary),
                            modifier = Modifier.weight(1f).padding(vertical = 4.dp).clip(RoundedCornerShape(20.dp)).background(SurfaceContainerHigh).padding(horizontal = 12.dp, vertical = 6.dp),
                            decorationBox = { innerTextField ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Search, null, tint = Outline, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    if (searchQuery.isEmpty()) Text("Search messages...", color = Outline, fontSize = 16.sp)
                                    innerTextField()
                                }
                            }
                        )
                    } else {
                        Box(Modifier.size(40.dp).clip(CircleShape).clickable {
            if (chatUsername == "saved_messages") onSavedProfileClick()
            else if (chatUsername.startsWith("group:")) onGroupInfoClick()
            else onProfileClick()
        }) {
                            if (chatUsername == "saved_messages") {
                                // Saved Messages — синий круг с белой закладкой
                                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF339DFF)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Bookmark, "saved", tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            } else if (!avatarUrl.isNullOrEmpty()) {
                                AsyncImage(model = ImageRequest.Builder(LocalContext.current).data(if (avatarUrl?.startsWith("/") == true) "http://2.26.71.102:8010$avatarUrl" else avatarUrl).crossfade(false).diskCachePolicy(coil.request.CachePolicy.ENABLED).memoryCachePolicy(coil.request.CachePolicy.ENABLED).build(), contentDescription = chatName, modifier = Modifier.size(40.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                            } else {
// === CHAT_HEADER_GROUP_AVATAR ===
                                if (isGroup) {
                                    com.feder.compose.ui.components.GroupAvatar(size = 40.dp)
                                } else {
                                    Box(Modifier.size(40.dp).clip(CircleShape).background(Primary.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                        Text(chatName.take(1).uppercase(), color = Primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
// === /CHAT_HEADER_GROUP_AVATAR ===
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (chatUsername == "saved_messages") "Saved Messages" else chatName, color = OnSurface, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (isMuted) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Filled.VolumeOff, "muted", tint = OutlineVariant, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (chatUsername != "saved_messages") {
                                if (!isGroup) {
                            Text(
                                    when {
                                        isOnline -> "online"
                                        lastSeen > 0 -> formatLastSeen(lastSeen)
                                        else -> "offline"
                                    },
                                    color = if (isOnline) Color(0xFF41B35D) else OnSurfaceVariant, fontSize = 11.sp
                                )
                        }
                            }
                        }
                        if (chatUsername != myUsername && chatUsername != "saved_messages" && !isGroup && !chatUsername.startsWith("group:")) {
                            IconButton(onClick = { }) { Icon(imageVector = FederIcons.AudioCall, contentDescription = "call", tint = OnSurfaceVariant, modifier = Modifier.size(24.dp)) }
                        }
                    }
                    var showMoreMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showMoreMenu = true }) { Icon(Icons.Filled.MoreVert, "more", tint = OnSurfaceVariant, modifier = Modifier.size(24.dp)) }
                        if (showMoreMenu) {
                            Popup(
                                alignment = Alignment.TopEnd,
                                onDismissRequest = { showMoreMenu = false },
                                properties = PopupProperties(focusable = true)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .padding(top = 8.dp, end = 16.dp)
                                        .width(IntrinsicSize.Max),
                                    shape = RoundedCornerShape(16.dp),
                                    color = SurfaceContainerHigh,
                                    shadowElevation = 8.dp,
                                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))
                                ) {
                                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false; searchMode = true }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Search, "Search", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("Search", color = OnSurface, fontSize = 14.sp) }
                                        Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { Icon(FederIcons.VideoCall, "Video Call", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("Video Call", color = OnSurface, fontSize = 14.sp) }
                                        if (chatUsername != "saved_messages") Row(modifier = Modifier.fillMaxWidth().clickable {
                                            showMoreMenu = false
                                            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                try {
                                                    val json = org.json.JSONObject().apply {
                                                        put("user_from", myUsername)
                                                        put("to_user", chatUsername)
                                                        put("muted", !isMuted)
                                                    }
                                                    val req = okhttp3.Request.Builder()
                                                        .url("http://2.26.71.102:8002/api/mute")
                                                        .addHeader("Authorization", "Bearer $effectiveToken")
                                                        .post(json.toString().toRequestBody("application/json".toMediaType()))
                                                        .build()
                                                    withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                        okhttp3.OkHttpClient().newCall(req).execute()
                                                    }
                                                    isMuted = !isMuted
                                                    onMuteChanged(chatUsername, isMuted)
                                                } catch (e: Exception) {
                                                    android.util.Log.e("MUTE", "set: ${e.message}")
                                                }
                                            }
                                        }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { Icon(if (isMuted) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff, "Mute", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text(if (isMuted) "Unmute" else "Mute", color = OnSurface, fontSize = 14.sp) }
                                        Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Wallpaper, "Change Wallpaper", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("Change Wallpaper", color = OnSurface, fontSize = 14.sp) }
                                        Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.DeleteSweep, "Clear History", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("Clear History", color = OnSurface, fontSize = 14.sp) }
                                        Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Delete, "Delete Chat", tint = OnSurfaceVariant, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp)); Text("Delete Chat", color = OnSurface, fontSize = 14.sp) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
                }

            if (isLoading || preloading) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Primary) }
            else {
                val grouped = remember(messages) { messages.groupBy { formatHeaderDate(it.timeVal) } }
                val msgIndexMap = remember(messages) { messages.withIndex().associate { (i, m) -> m.id to i } }
                val msgToLazyIndex = remember(messages) {
                    val map = HashMap<Long, Int>()
                    var pos = 1 // 0 = Spacer
                    grouped.forEach { (date, msgs) ->
                        if (date.isNotEmpty()) pos++ // stickyHeader
                        msgs.forEach { m -> map[m.id] = pos++ }
                    }
                    map
                }
                Column(modifier = Modifier.weight(1f)) {
                // ─── Плеер-бар во всю ширину, как пин-плашка ───
                if (com.feder.compose.audio.VoicePlayer.currentId != null && pinnedMessages.isEmpty()) {
                    val vp = com.feder.compose.audio.VoicePlayer
                    val swipeOffset = remember(vp.currentId) { mutableStateOf(0f) }
                    Column(
                        Modifier.fillMaxWidth()
                            .graphicsLayer { translationX = swipeOffset.value }
                            .pointerInput(vp.currentId) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (swipeOffset.value < -120f) vp.stop()
                                        swipeOffset.value = 0f
                                    }
                                ) { _, dragAmount ->
                                    swipeOffset.value = (swipeOffset.value + dragAmount).coerceAtMost(0f)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Background)
                    ) {
                        val playT by animateFloatAsState(targetValue = if (vp.isPlaying) 1f else 0f, animationSpec = tween(220), label = "playT")
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(26.dp).graphicsLayer { rotationZ = 90f * playT }.clickable { vp.toggle() }) { Icon(Icons.Filled.PlayArrow, "play", tint = Color(0xFF339DFF), modifier = Modifier.matchParentSize().alpha(1f - playT)); Icon(Icons.Filled.Pause, "stop", tint = Color(0xFF339DFF), modifier = Modifier.matchParentSize().alpha(playT)) } // TG_SLIM
                            Spacer(Modifier.width(8.dp))
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Text(vp.senderLabel.ifEmpty { "Voice" }, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Spacer(Modifier.width(6.dp))
                                Text(vp.timeLabel, color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp, maxLines = 1)
                            }
                            Text(vp.speedLabel(), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { vp.cycleSpeed() }.padding(horizontal = 4.dp))
                        }
                        val dur = vp.durationMs.coerceAtLeast(1)
                        val frac = (vp.positionMs.toFloat() / dur).coerceIn(0f, 1f)
                        Box(Modifier.fillMaxWidth().height(2.5.dp).background(Color.White.copy(alpha = 0.15f)).pointerInput(vp.currentId) {
                            detectTapGestures { off -> vp.seekTo((off.x / size.width * dur).toInt()) }
                        }) {
                            Box(Modifier.fillMaxWidth(frac).height(2.5.dp).background(Color(0xFF339DFF)))
                        }
                    }
                }
                if (showPinnedList) {
                    PinnedMessagesScreen(
                        pinnedMessages = pinnedMessages,
                        token = token,
                        myUsername = myUsername,
                        onBack = { showPinnedList = false },
                        onUnpinAll = {
                            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                try {
                                    pinnedMessages.forEach { msg ->
                                        val json = org.json.JSONObject().apply { put("id", msg.id); put("pinned", false) }
                                        val req = okhttp3.Request.Builder().url("http://2.26.71.102:8002/api/chat/pin")
                                            .addHeader("Authorization", "Bearer $token")
                                            .addHeader("Content-Type", "application/json")
                                            .post(json.toString().toRequestBody("application/json".toMediaType())).build()
                                        okhttp3.OkHttpClient().newCall(req).execute().close()
                                    }
                                } catch (e: Exception) { android.util.Log.e("PIN", "unpin all fail", e) }
                            }
                            messages = messages.map { it.copy(isPinned = false) }
                            pinnedMessages = emptyList()
                            showPinnedList = false
                        }
                    )
                }
                if (pinnedMessages.isNotEmpty()) {
                    val curPin = pinnedMessages.getOrNull(currentPinIndex)
                    val pinSwipe = remember { mutableStateOf(0f) }
                    Surface(
                        color = Background,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                            .graphicsLayer { translationX = pinSwipe.value }
                            .pointerInput(curPin?.id) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (pinSwipe.value < -120f) {
                                            if (curPin != null) {
                                                val mId = curPin.id
                                                messages = messages.map { if (it.id == mId) it.copy(isPinned = false) else it }
                                                pinnedMessages = pinnedMessages.filter { it.id != mId }
                                                if (currentPinIndex >= pinnedMessages.size) currentPinIndex = maxOf(0, pinnedMessages.size - 1)
                                                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                    try {
                                                        val json = org.json.JSONObject().apply { put("id", mId); put("pinned", false) }
                                                        val req = okhttp3.Request.Builder().url("http://2.26.71.102:8002/api/chat/pin")
                                                            .addHeader("Authorization", "Bearer $token")
                                                            .addHeader("Content-Type", "application/json")
                                                            .post(json.toString().toRequestBody("application/json".toMediaType())).build()
                                                        okhttp3.OkHttpClient().newCall(req).execute().close()
                                                    } catch (e: Exception) { android.util.Log.e("PIN", "unpin fail", e) }
                                                }
                                            }
                                            pinSwipe.value = 0f
                                        } else {
                                            pinSwipe.value = 0f
                                        }
                                    }
                                ) { _, d -> pinSwipe.value = (pinSwipe.value + d).coerceAtMost(0f) }
                            }
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                            .background(Background)
                            .clickable {
                                if (curPin != null) {
                                    val lazyIdx = msgToLazyIndex[curPin.id] ?: -1
                                    if (lazyIdx >= 0) {
                                        scope.launch { listState.animateScrollToItem(lazyIdx) }
                                        highlightedMessageId = curPin.id
                                    }
                                    currentPinIndex = (currentPinIndex + 1) % pinnedMessages.size
                                }
                            }
                    ) {
                        Column(Modifier.fillMaxWidth()) {
Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Column(Modifier.height(28.dp).width(3.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) { repeat(pinnedMessages.size) { Box(Modifier.fillMaxWidth().weight(1f).clip(androidx.compose.foundation.shape.RoundedCornerShape(1.5.dp)).background(Primary)) } }
                            Spacer(Modifier.width(10.dp))
                            Text(curPin?.text?.takeIf { it.isNotEmpty() } ?: "Media", color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            Icon(androidx.compose.material.icons.Icons.Filled.PushPin, "pinned messages", tint = OnSurfaceVariant, modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = 45f }.clickable { showPinnedList = true })
                        }
                            androidx.compose.animation.AnimatedVisibility(
                                visible = com.feder.compose.audio.VoicePlayer.currentId != null,
                                enter = androidx.compose.animation.expandVertically(tween(250)) + androidx.compose.animation.fadeIn(tween(250)),
                                exit = androidx.compose.animation.shrinkVertically(tween(250)) + androidx.compose.animation.fadeOut(tween(250))) {
                                val vp = com.feder.compose.audio.VoicePlayer
                                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(26.dp).graphicsLayer { rotationZ = 90f * (if (vp.isPlaying) 1f else 0f) }.clickable { vp.toggle() }) {
                                        Icon(Icons.Filled.PlayArrow, "play", tint = Color(0xFF339DFF), modifier = Modifier.matchParentSize().alpha(if (vp.isPlaying) 0f else 1f))
                                        Icon(Icons.Filled.Pause, "stop", tint = Color(0xFF339DFF), modifier = Modifier.matchParentSize().alpha(if (vp.isPlaying) 1f else 0f))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    val dur = vp.durationMs.coerceAtLeast(1)
                                    val frac = (vp.positionMs.toFloat() / dur).coerceIn(0f, 1f)
                                    Box(Modifier.weight(1f).height(2.5.dp).background(Color.White.copy(alpha = 0.3f)).pointerInput(vp.currentId) {
                                        detectTapGestures { off -> vp.seekTo((off.x / size.width * dur).toInt()) }
                                    }) {
                                        Box(Modifier.fillMaxWidth(frac).height(2.5.dp).background(Color(0xFF339DFF)))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(vp.timeLabel, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                LazyColumn(Modifier.fillMaxWidth().weight(1f), state = listState, contentPadding = PaddingValues(bottom = 12.dp)) {
                    item { Spacer(Modifier.height(16.dp)) }
                    // Для каждой даты вычисляем, находится ли она между выделенными сообщениями
                    var firstSelectedIndex = -1
                    var lastSelectedIndex = -1
                    if (selectionMode && selectedMessages.isNotEmpty()) {
                        val allMessages = grouped.values.flatten()
                        for (i in allMessages.indices) {
                            if (selectedMessages.contains(allMessages[i].id.toString())) {
                                if (firstSelectedIndex == -1) firstSelectedIndex = i
                                lastSelectedIndex = i
                            }
                        }
                    }
                    var currentGlobalIndex = -1

                    grouped.forEach { (date, msgs) ->
                        val startIdx = currentGlobalIndex + 1
                        currentGlobalIndex += msgs.size
                        val endIdx = currentGlobalIndex
                        val isBetweenSelected = selectionMode && firstSelectedIndex != -1 &&
                            startIdx > firstSelectedIndex && endIdx < lastSelectedIndex

                        if (date.isNotEmpty()) {
                            stickyHeader(key = "header_$date") {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(if (isBetweenSelected) Color(0xFF339DFF).copy(alpha = 0.15f) else Color.Transparent)
                                        .padding(top = 10.dp, bottom = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(shape = RoundedCornerShape(12.dp), color = SurfaceContainerHigh, shadowElevation = 2.dp) {
                                        Text(date, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            }
                        }
                        items(
                            msgs.filterNot { m -> m.id in brokenMediaIds && m.imageUrls.isNotEmpty() },
                            key = { it.id },
                            contentType = { msg ->
                                when {
                                    msg.imageUrls.isNotEmpty() -> "photo"
                                    msg.imageUrl != null -> "photo"
                                    msg.replyToStoryId > 0 -> "story"
                                    !msg.forwardedFrom.isNullOrEmpty() -> "forwarded"
                                    else -> "text"
                                }
                            }
                        ) { msg ->
                            val index = msgIndexMap[msg.id] ?: -1
                            val isMine = msg.from == myUsername
                        val prevMsg = if (index > 0) messages[index - 1] else null
                        val sameAsPrev = prevMsg != null && prevMsg.from == msg.from && kotlin.math.abs((msg.timeVal ?: 0) - (prevMsg.timeVal ?: 0)) < 300 && 
                            kotlin.math.abs(msg.timeVal - prevMsg.timeVal) < 300
                        val nextMsg = if (index < messages.size - 1) messages[index + 1] else null
                        val sameAsNext = nextMsg != null && nextMsg.from == msg.from && kotlin.math.abs((nextMsg.timeVal ?: 0) - (msg.timeVal ?: 0)) < 300
                        val position = when { sameAsPrev && sameAsNext -> 1; sameAsPrev && !sameAsNext -> 2; !sameAsPrev && sameAsNext -> 0; else -> 3 }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (selectionMode && selectedMessages.contains(msg.id.toString())) Color(0xFF339DFF).copy(alpha = 0.12f) else Color.Transparent)
                                .padding(horizontal = 16.dp)
                        ) {
                            AnimatedVisibility(
            visible = selectionMode,
            enter = slideInHorizontally(animationSpec = tween(240, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { -it * 2 } + expandHorizontally(animationSpec = tween(240), expandFrom = Alignment.Start) + fadeIn(animationSpec = tween(240)),
            exit = slideOutHorizontally(animationSpec = tween(200, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { -it * 2 } + shrinkHorizontally(animationSpec = tween(200), shrinkTowards = Alignment.Start) + fadeOut(animationSpec = tween(200))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                                SelectionCheckBadge(
                                    selected = selectedMessages.contains(msg.id.toString()),
                                    modifier = Modifier.size(20.dp).clickable {
                                        if (selectedMessages.contains(msg.id.toString())) {
                                            selectedMessages = selectedMessages - msg.id.toString()
                                        } else {
                                            selectedMessages = selectedMessages + msg.id.toString()
                                        }
                                    }
                                )
                                Spacer(Modifier.width(8.dp))
                            }
        }
                            Box(modifier = Modifier.weight(1f)
                                .onGloballyPositioned { coords ->
                                    // FIX_TAPCOORDS: сохраняем и позицию, и размер
                                    msgPositions[msg.id] = coords.positionInWindow()
                                    msgSizesGlobal[msg.id] = coords.size
                                }
                            ) {
                                ReplySwipeBox(msgId = msg.id, onReply = { replyMessage = msg }) {
MessageBubble(
                            msg,
                            if (msg.forwardedFrom.isNullOrEmpty()) msg.text else "",
                            msg.time.takeLast(8).take(5),
                            isMine,
                            token = token,
                            position = position,
                            isGroup = isGroupChat, isChannel = isChannel,
                            isHighlighted = highlightedMessageId == msg.id || msg.isPinned, highlightAlpha = if (highlightedMessageId == msg.id) highlightPhase else (if (msg.isPinned) 0.3f else 0f),
                            selectionMode = selectionMode, selectedMessages = selectedMessages,
                            allChats = allChats, myUsername = myUsername,
                            linkPreviewRepo = linkPreviewRepo,
                            onYouTubeClick = { vid -> youtubeVideoId = vid },
                            onForward = { channelForwardPost = msg; showChannelForwardSheet = true },
                            messages = messages,
                            onReactionToggle = { msgId, emoji ->
                                val hadMe = messages.find { it.id == msgId }?.reactions?.any { it.emoji == emoji && it.me } == true
                                // 1. Мгновенно обновляем локальный список
                                messages = messages.map { m ->
                                    if (m.id == msgId) {
                                        val existing = m.reactions.find { it.emoji == emoji && it.me }
                                        if (existing != null) {
                                            m.copy(reactions = m.reactions.filter { it != existing })
                                        } else {
                                            m.copy(reactions = m.reactions + Reaction(emoji = emoji, count = 1, users = listOf(myUsername), me = true))
                                        }
                                    } else m
                                }
                                // 2. Отправляем на сервер
                                CoroutineScope(Dispatchers.IO).launch {
                                    try {
                                        val reqJson = gson.toJson(mapOf("message_id" to msgId, "emoji" to (if (hadMe) "" else emoji), "from" to myUsername))
                                        val reqBody = reqJson.toRequestBody("application/json".toMediaType())
                                        httpClient.newCall(
                                            Request.Builder()
                                                .url("http://2.26.71.102:8002/api/reactions/toggle")
                                                .header("Authorization", "Bearer ${internalToken.ifEmpty { token }}")
                                                .post(reqBody).build()
                                        ).execute().close()
                                    } catch (e: Exception) {
                                        android.util.Log.e("ChatScreen", "Reaction send error", e)
                                    }
                                }
                            },
                            onPositioned = { pos -> msg.posX = pos.x; msg.posY = pos.y },  // НЕ трогаем selectedMessageOffset!
                            onClick = {
                                    if (selectionMode) {
                                        if (selectedMessages.contains(msg.id.toString())) {
                                            selectedMessages = selectedMessages - msg.id.toString()
                                        } else {
                                            selectedMessages = selectedMessages + msg.id.toString()
                                        }
                                    } else {
                                        val savedPos = msgPositions[msg.id]
                                        val realX = if (isMine) (0f) else (savedPos?.x?.takeIf { it > 0f } ?: msg.posX.takeIf { it > 0f } ?: 16f)
                                        val realY = savedPos?.y?.takeIf { it > 0f } ?: msg.posY.takeIf { it > 0f } ?: 300f
                                        selectedMessageOffset = androidx.compose.ui.geometry.Offset(realX, realY)
                                        selectedMessage = msg
                                    }
                                },
                            onLongClick = { haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress); selectionMode = true; selectedMessages = selectedMessages + msg.id.toString() },
                            onTapWithCoords = { localOffset ->
                                
                                // onClick уже вычислил координаты
                            
                            },
                            // FIX_HERO_STEP3_V4: сохраняем координаты тапнутого фото в top-level
                            onPhotoRectReady = { rect ->
                                photoSourceX = rect.left
                                photoSourceY = rect.top
                                photoSourceW = rect.width
                                photoSourceH = rect.height
                            }
                        )
}
                            }
                        }
                    }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                    item { Spacer(Modifier.height(60.dp)) }
                }
                    // Scrim (вуаль) при выделении

                }


            }


        }

        // Forward screen
        if (showForward && selectedMessages.isNotEmpty()) {
            val haptic = LocalHapticFeedback.current
            var forwardSearchMode by remember { mutableStateOf(false) }
            BackHandler { if (forwardSearchMode) { forwardSearchMode = false; forwardSearch = "" } else { showForward = false; forwardMultiSelect = false; forwardSelected = emptySet() } }
            Column(
                modifier = Modifier.fillMaxSize().background(Background)
            ) {
                // Header
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (forwardSearchMode) {
                        IconButton(onClick = { forwardSearchMode = false; forwardSearch = "" }) {
                            Icon(Icons.Filled.ArrowBack, "back", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Box(Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(50.dp)).background(SurfaceContainerHigh).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                            BasicTextField(
                                value = forwardSearch,
                                onValueChange = { forwardSearch = it },
                                singleLine = true,
                                textStyle = TextStyle(color = OnSurface, fontSize = 16.sp),
                                cursorBrush = SolidColor(Primary),
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { innerTextField ->
                                    if (forwardSearch.isEmpty()) Text("Search chats...", color = Outline, fontSize = 16.sp)
                                    innerTextField()
                                }
                            )
                        }
                        IconButton(onClick = { forwardSearchMode = false; forwardSearch = "" }) {
                            Icon(Icons.Filled.Search, "search", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    } else {
                        IconButton(onClick = { showForward = false; forwardMultiSelect = false; forwardSelected = emptySet() }) {
                            Icon(Icons.Filled.ArrowBack, "back", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Text("Forward message", color = OnSurface, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                        IconButton(onClick = { forwardSearchMode = true }) {
                            Icon(Icons.Filled.Search, "search", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                }
                
                if (forwardSelected.isNotEmpty()) {
                    androidx.compose.foundation.lazy.LazyRow(modifier = Modifier.padding(horizontal = 16.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                        items(forwardSelected.toList(), key = { it }) { uname ->
                            val c = allChats.find { it.username == uname }
                            if (c != null) {
                                Surface(shape = RoundedCornerShape(16.dp), color = SurfaceContainerHigh, modifier = Modifier.clickable { forwardSelected = forwardSelected - uname }) {
                                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(20.dp).clip(CircleShape).background(Primary.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                            if (!c.avatarUrl.isNullOrEmpty()) {
                                                AsyncImage(model = ImageRequest.Builder(LocalContext.current).data(if (c.avatarUrl.startsWith("/")) "http://2.26.71.102:8002${c.avatarUrl}" else c.avatarUrl).build(), contentDescription = null, modifier = Modifier.size(20.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                            } else {
                                                Text(c.name.take(1), color = Primary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        Text(c.name, color = OnSurface, fontSize = 13.sp)
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.Filled.Close, "remove", tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Recipients", color = OnSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(Modifier.height(8.dp))
                
                // Chat list for forward
                LazyColumn(modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
                    .onGloballyPositioned { coords -> lazyColumnOffset = coords.positionInWindow() }
                ) {
                    items(allChats.filter { it.username != myUsername && it.username != "123" && (forwardSearch.isEmpty() || it.name.contains(forwardSearch, ignoreCase = true) || it.username.contains(forwardSearch, ignoreCase = true)) }, key = { it.username }) { contact ->
                        val name = contact.name
                        val avatar = contact.avatarUrl ?: ""
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp).combinedClickable(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val uname = contact.username
                                if (forwardMultiSelect) {
                                    // Мультивыбор — toggle
                                    forwardSelected = if (forwardSelected.contains(uname)) forwardSelected - uname else forwardSelected + uname
                                } else {
                                    // Одиночный выбор — сразу отправить одному
                                    forwardSelected = setOf(uname)
                                    forwardMultiSelect = true  // для показа чекбокса в момент отправки
                                }
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val uname = contact.username
                                forwardMultiSelect = true
                                forwardSelected = forwardSelected + uname
                            }
                        ), verticalAlignment = Alignment.CenterVertically) {
                            
                            Box(contentAlignment = Alignment.Center) {
                                Box(Modifier.size(40.dp).clip(CircleShape).background(Primary.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                    if (avatar.isNotEmpty()) {
                                        AsyncImage(model = ImageRequest.Builder(LocalContext.current).data(if (avatar.startsWith("/")) "http://2.26.71.102:8002$avatar" else avatar).crossfade(false).diskCachePolicy(coil.request.CachePolicy.ENABLED).memoryCachePolicy(coil.request.CachePolicy.ENABLED).build(), contentDescription = name, modifier = Modifier.size(40.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                    } else {
                                        Text(name.take(1), color = Primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (forwardSelected.contains(contact.username)) {
                                    Box(Modifier.align(androidx.compose.ui.Alignment.BottomEnd).size(18.dp).clip(CircleShape).background(Color(0xFF339DFF)), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Check, contentDescription = "selected", tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(name, color = OnSurface, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Spacer(Modifier.size(24.dp))
                        }
                    }
                }

                // ─── Плашка + поле ввода (в стиле чата) ───
                if (forwardSelected.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        color = SurfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(painter = painterResource(R.drawable.ic_forward_outline), contentDescription = "fwd", tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                forwardSelected.size.toString() + " " + pluralMessages(forwardSelected.size) + " переслать",
                                color = OnSurfaceVariant, fontSize = 13.sp
                            )
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { showForward = false; forwardSelected = emptySet() }, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Filled.Close, "close", tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    color = SurfaceContainerHigh,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        IconButton(onClick = { showAttachSheet = true; showContactPicker = false; showFilePicker = false }, modifier = Modifier.size(40.dp)) {
                            Icon(painter = painterResource(R.drawable.ic_attach_clip), contentDescription = "attach", tint = OnSurfaceVariant, modifier = Modifier.size(24.dp))
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            BasicTextField(
                                value = forwardMessage,
                                onValueChange = { forwardMessage = it },
                                singleLine = false,
                                maxLines = 4,
                                textStyle = TextStyle(color = OnSurface, fontSize = 14.sp),
                                cursorBrush = SolidColor(Primary),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).padding(end = 4.dp).heightIn(max = 80.dp),
                                decorationBox = { innerTextField ->
                                    if (forwardMessage.isEmpty()) Text("Message", color = OnSurfaceVariant, fontSize = 14.sp)
                                    innerTextField()
                                }
                            )
                        }
                        IconButton(onClick = { showEmojiSheet = true }, modifier = Modifier.size(40.dp)) {
                            Icon(imageVector = FederIcons.Stickers, contentDescription = "sticker", tint = OnSurfaceVariant, modifier = Modifier.size(32.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF339DFF))
                                .clickable {
                                    if (forwardSelected.isNotEmpty()) {
                                        val recipients = forwardSelected.toList()
                                        val text = forwardMessage
                                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                            recipients.forEach { to ->
                                                try {
                                                    val origMsg = messages.firstOrNull { it.id.toString() == selectedMessages.firstOrNull() } ?: messages.firstOrNull()
                                                    val body = org.json.JSONObject().apply {
                                                        put("from", myUsername)
                                                        put("to", to)
                                                        put("text", text)
                                                        put("forwarded", true)
                                                        put("forwardedFrom", origMsg?.from ?: "")
                                                        put("forwardedName", origMsg?.from ?: "")
                                                        put("forwardedText", origMsg?.text ?: "")
                                                        // Переслать медиа (фото/видео/аудио)
                                                        if (origMsg?.imageUrls?.isNotEmpty() == true) {
                                                            put("imageUrls", org.json.JSONArray(origMsg.imageUrls))
                                                        }
                                                    }
                                                    val conn = java.net.URL("http://2.26.71.102:8002/api/chat/send").openConnection() as java.net.HttpURLConnection
                                                    conn.requestMethod = "POST"
                                                    conn.setRequestProperty("Content-Type", "application/json")
                                                    if (token.isNotEmpty()) conn.setRequestProperty("Authorization", "Bearer $token")
                                                    conn.doOutput = true
                                                    conn.outputStream.use { it.write(body.toString().toByteArray()) }
                                                    conn.responseCode
                                                    conn.disconnect()
                                                } catch (e: Exception) {
                                                    android.util.Log.e("ChatScreen", "forward fail: ${e.message}")
                                                }
                                            }
                                        }
                                        forwardMessage = ""
                                        forwardSelected = emptySet()
                                        selectedMessages = emptySet()
                                        selectionMode = false
                                        showForward = false
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Send, "send", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }
                
            }
        }
        
        // Message action menu - Popup near message
        if (selectedMessage != null && !showForward) {
            Popup(
                onDismissRequest = { selectedMessage = null; showDeleteSub = false },
                offset = androidx.compose.ui.unit.IntOffset(
                    x = 0, // Popup на весь экран, позиция меню задается внутри Box
                    y = selectedMessageOffset.y.toInt()
                ),
            ) {
                // FIX_MENU_WIDTH: Box — прозрачный фон-клик, внутри Column без fillMaxWidth
                Box(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(horizontal = 16.dp)
                        .clickable { selectedMessage = null; showDeleteSub = false },
                    contentAlignment = if (selectedMessage?.from == myUsername) Alignment.TopEnd else Alignment.TopStart
                ) {
                val isMine = selectedMessage?.from == myUsername
                Column(
                    modifier = Modifier,
                        
                    
                ) {
                        var showAllReactions by remember { mutableStateOf(false) }
                    val cornerRadius by animateDpAsState(if (showAllReactions) 20.dp else 50.dp, animationSpec = spring(dampingRatio = 0.8f, stiffness = 200f))
                    Surface(modifier = Modifier.wrapContentWidth(), shape = RoundedCornerShape(cornerRadius), color = SurfaceContainerHigh, shadowElevation = 16.dp, border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))) {
                        val allReactions = listOf("👍", "❤️", "😂", "🔥", "😮", "😢", "🙏", "🤔", "🤯", "🎉", "💯", "✅")
                        Column {
                            if (!showAllReactions) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    allReactions.take(6).forEach { emoji ->
                                        Box(Modifier.size(30.dp).clip(CircleShape).clickable { val mid = selectedMessage?.id ?: 0L; if (mid > 0L) toggleReactionApi(mid, emoji); selectedMessage = null }, contentAlignment = Alignment.Center) { ReactionEmoji(emoji, 22.dp) }
                                    }
                                    Box(Modifier.size(30.dp).clip(CircleShape).background(SurfaceContainerHigh).clickable { showAllReactions = true }, contentAlignment = Alignment.Center) {
                                        Text("›", color = OnSurfaceVariant, fontSize = 16.sp)
                                    }
                                }
                            } else {
                                Surface(shape = RoundedCornerShape(16.dp), color = SurfaceContainerLow, border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {

                                    allReactions.chunked(6).forEach { row ->
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                            row.forEach { emoji ->
                                                Box(Modifier.size(40.dp).clip(CircleShape).clickable { val mid = selectedMessage?.id ?: 0L; if (mid > 0L) toggleReactionApi(mid, emoji); selectedMessage = null }, contentAlignment = Alignment.Center) { ReactionEmoji(emoji, 24.dp) }
                                            }
                                            repeat(6 - row.size) { Spacer(Modifier.size(40.dp)) }
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }
                    if (!showAllReactions) {
                    Spacer(Modifier.height(12.dp))
                    Surface(modifier = Modifier.align(if (selectedMessage?.from == myUsername) Alignment.End else Alignment.Start), shape = RoundedCornerShape(16.dp), color = SurfaceContainerLow, shadowElevation = 16.dp, border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))) {
                        Column(Modifier.width(220.dp)) {
                                                        // Pin / Unpin
                            
                            Row(Modifier.fillMaxWidth().clickable { replyMessage = selectedMessage; selectedMessage = null }.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(painter = painterResource(R.drawable.ic_reply_outline), contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(12.dp)); Text("Reply", color = OnSurface, fontSize = 16.sp)
                            }
                            if (selectedMessage?.from == myUsername && (!isChannel || isChannelAdmin)) {
                                Row(Modifier.fillMaxWidth().clickable { editMessage = selectedMessage; inputText = selectedMessage?.text ?: ""; selectedMessage = null }.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(painter = painterResource(R.drawable.ic_edit_outline), contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(12.dp)); Text("Edit", color = OnSurface, fontSize = 16.sp)
                                }
                            }
                            Row(Modifier.fillMaxWidth().clickable { val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager; cm.setPrimaryClip(android.content.ClipData.newPlainText("msg", selectedMessage!!.text)); android.util.Log.d("ChatScreen", "Copied"); selectedMessage = null }.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(painter = painterResource(R.drawable.ic_copy_outline), contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(12.dp)); Text("Copy", color = OnSurface, fontSize = 16.sp)
                            }
                            Row(Modifier.fillMaxWidth().clickable {
                                // Forward из popup: добавить текущее сообщение в selectedMessages
                                selectedMessage?.let { m ->
                                    selectedMessages = selectedMessages + m.id.toString()
                                }
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                selectionMode = true
                                showForward = true
                                forwardSelected = emptySet()
                                selectedMessage = null
                            }.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(painter = painterResource(R.drawable.ic_forward_outline), contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(12.dp)); Text("Forward", color = OnSurface, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth().clickable {
                                selectedMessage?.let { m ->
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    selectionMode = true
                                    selectedMessages = setOf(m.id.toString())
                                }
                                selectedMessage = null
                            }.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(painter = painterResource(R.drawable.ic_check_circle), contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(12.dp)); Text("Select", color = OnSurface, fontSize = 16.sp)
                            }
                            // Pin / Unpin Row
                            if (selectedMessage != null) {
                                val isP = selectedMessage!!.isPinned
                                val msgId = selectedMessage!!.id
                                Row(Modifier.fillMaxWidth().clickable {
                                    if (isP) {
                                        messages = messages.map { if (it.id == msgId) it.copy(isPinned = false) else it }
                                        pinnedMessages = pinnedMessages.filter { it.id != msgId }
                                        if (currentPinIndex >= pinnedMessages.size) currentPinIndex = maxOf(0, pinnedMessages.size - 1)
                                        selectedMessage = null
                                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                            try {
                                                val json = org.json.JSONObject().apply { put("id", msgId); put("pinned", false); put("user", myUsername); put("for_both", true) }
                                                val req = okhttp3.Request.Builder().url("http://2.26.71.102:8002/api/chat/pin")
                                                    .addHeader("Authorization", "Bearer $token")
                                                    .addHeader("Content-Type", "application/json")
                                                    .post(json.toString().toRequestBody("application/json".toMediaType())).build()
                                                okhttp3.OkHttpClient().newCall(req).execute().close()
                                            } catch (e: Exception) { android.util.Log.e("PIN", "unpin fail", e) }
                                        }
                                    } else {
                                        pendingPinMsg = selectedMessage
                                        pinForBoth = false
                                        showPinDialog = true
                                        selectedMessage = null
                                    }
                                }.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(androidx.compose.material.icons.Icons.Filled.PushPin, null, tint = if (isP) Primary else OnSurface, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Text(if (isP) "Unpin" else "Pin", color = OnSurface, fontSize = 16.sp)
                                }
                            }
                            // Delete Row
                            Row(Modifier.fillMaxWidth().clickable {
                                messageToDelete = selectedMessage
                                deleteForAll = false
                                showDeleteDialog = true
                                selectedMessage = null
                                showDeleteSub = false
                            }.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(painter = painterResource(R.drawable.ic_delete_outline), contentDescription = null, tint = Error, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("Delete", color = Error, fontSize = 16.sp)
                            }
                            if (false && showDeleteSub) {
                                Column {
                                    // ─── Delete for me: пометить в БД + локально скрыть ───
                                    Row(Modifier.fillMaxWidth().clickable {
                                        val m = selectedMessage
                                        messages = messages.filter { it != m }
                                        selectedMessage = null
                                        showDeleteSub = false
                                        if (m != null && m.id > 0) {
                                            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                try {
                                                    val body = org.json.JSONObject().apply {
                                                        put("id", m.id)
                                                        put("forAll", false)
                                                        put("user", myUsername)
                                                    }
                                                    val conn = java.net.URL("http://2.26.71.102:8002/api/chat/delete").openConnection() as java.net.HttpURLConnection
                                                    conn.requestMethod = "POST"
                                                    conn.setRequestProperty("Content-Type", "application/json")
                                                    if (token.isNotEmpty()) conn.setRequestProperty("Authorization", "Bearer $token")
                                                    conn.doOutput = true
                                                    conn.outputStream.use { it.write(body.toString().toByteArray()) }
                                                    conn.responseCode
                                                    conn.disconnect()
                                                } catch (e: Exception) {
                                                    android.util.Log.e("ChatScreen", "delete for me fail: ${e.message}")
                                                }
                                            }
                                        }
                                    }.padding(horizontal = 16.dp, vertical = 12.dp).padding(start = 32.dp)) { Text("Delete for me", color = OnSurface, fontSize = 14.sp) }

                                    // ─── Delete for all: только для своих сообщений ───
                                    if (selectedMessage?.from == myUsername) {
                                        Row(Modifier.fillMaxWidth().clickable {
                                            val m = selectedMessage
                                            messages = messages.filter { it != m }
                                            selectedMessage = null
                                            showDeleteSub = false
                                            if (m != null && m.id > 0) {
                                                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                    try {
                                                        val body = org.json.JSONObject().apply {
                                                            put("id", m.id)
                                                            put("forAll", true)
                                                            put("user", myUsername)
                                                        }
                                                        val conn = java.net.URL("http://2.26.71.102:8002/api/chat/delete").openConnection() as java.net.HttpURLConnection
                                                        conn.requestMethod = "POST"
                                                        conn.setRequestProperty("Content-Type", "application/json")
                                                        if (token.isNotEmpty()) conn.setRequestProperty("Authorization", "Bearer $token")
                                                        conn.doOutput = true
                                                        conn.outputStream.use { it.write(body.toString().toByteArray()) }
                                                        conn.responseCode
                                                        conn.disconnect()
                                                    } catch (e: Exception) {
                                                        android.util.Log.e("ChatScreen", "delete for all fail: ${e.message}")
                                                    }
                                                }
                                            }
                                        }.padding(horizontal = 16.dp, vertical = 12.dp).padding(start = 32.dp)) { Text("Delete for all", color = Error, fontSize = 14.sp) }
                                    }
                                }
                            }
                        
        }
                    }
                    }
                }
            }
        }
                }
        // Attach Sheet
        if (showMiniApps) {
            com.feder.compose.miniapps.MiniAppsOverlay(token = token, myUsername = myUsername, onClose = { showMiniApps = false })
        }
        if (showAttachSheet) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).clickable { showAttachSheet = false; selectedPhotos = emptySet() })
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (attachExpanded) Modifier.fillMaxHeight() else Modifier.height(520.dp))
                    .align(Alignment.BottomCenter)
                    .background(SurfaceContainerLow, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .padding(start = 0.dp, top = 0.dp, end = 0.dp, bottom = 16.dp)
                    
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount < -50) attachExpanded = true
                            if (dragAmount > 50 && attachExpanded) attachExpanded = false
                        }
                    }
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount < -50) attachExpanded = true
                                if (dragAmount > 50 && attachExpanded) attachExpanded = false
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(OnSurfaceVariant.copy(alpha = 0.5f))
                    )
                }
                // Selected photos preview
                if (selectedPhotos.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        selectedPhotos.forEach { uri ->
                            Box(modifier = Modifier.size(48.dp)) {
                                val mime = context.contentResolver.getType(uri)
                                val isImg = mime?.startsWith("image/") == true
                                if (isImg) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "selected",
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(SurfaceContainerHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Description, "file", tint = OnSurfaceVariant, modifier = Modifier.size(24.dp))
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .align(Alignment.TopEnd)
                                        .background(PrimaryContainer, CircleShape)
                                        .clickable { 
                                            selectedPhotos = selectedPhotos - uri
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Close, null, tint = OnPrimaryContainer, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                val context = LocalContext.current
                val photos = remember { mutableStateListOf<android.net.Uri>() }
                LaunchedEffect(Unit) {
                    val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    val projection = arrayOf(MediaStore.Images.Media._ID)
                    context.contentResolver.query(uri, projection, null, null, "${MediaStore.Images.Media.DATE_ADDED} DESC")?.use { cursor ->
                        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                        while (cursor.moveToNext()) {
                            val id = cursor.getLong(idCol)
                            val contentUri = android.net.Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString())
                            photos.add(contentUri)
                        }
                    }
                }
                // Gallery grid (только если НЕ выбраны контакты)
                if (!showContactPicker && !showFilePicker) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp).then(if (attachExpanded) Modifier.weight(1f) else Modifier.heightIn(max = 500.dp)).background(Color.Transparent)) {
                    LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(12.dp)).pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount < -50) attachExpanded = true
                            if (dragAmount > 50 && attachExpanded) attachExpanded = false
                        }
                    }, horizontalArrangement = Arrangement.spacedBy(0.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    item {
                        Box(modifier = Modifier.aspectRatio(1f).background(Color(0xFF2A2A2A)).clickable { showAttachSheet = false; showMiniApps = true }) {
                            Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.Extension, "miniapps", tint = Color.White, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.height(4.dp))
                                Text("Mini Apps", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                    item {
                        Box(modifier = Modifier.aspectRatio(1f).background(Color(0xFF2A2A2A)).clickable { com.feder.compose.ui.screen.showAttachCamera = true }) {
                            Icon(Icons.Filled.PhotoCamera, "camera", tint = Color.White, modifier = Modifier.size(32.dp).align(Alignment.Center))
                        }
                    }
                    items(photos.size, key = { i -> photos[i].hashCode() }) { i ->
                        Box(modifier = Modifier.aspectRatio(1f).pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { viewerUri = photos[i] },
                                onLongPress = {
                                    val uri = photos[i]
                                    selectedPhotos = if (uri in selectedPhotos) selectedPhotos - uri else selectedPhotos + uri
                                }
                            )
                        }) {
                            AsyncImage(
                                model = photos[i],
                                contentDescription = "photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            if (photos[i] in selectedPhotos) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .background(PrimaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Check, null, tint = OnPrimaryContainer, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    }
                    Spacer(Modifier.height(16.dp))
                }
                } // закрываем if (!showContactPicker && !showFilePicker)

                if (showContactPicker) {
                    // === КОНТАКТЫ (внутри той же шторки) ===
                    var contactSearch by remember { mutableStateOf("") }
                    var contactsList by remember { mutableStateOf<List<Triple<String, Pair<String,String>, String>>>(emptyList()) }
                    var isLoading by remember { mutableStateOf(true) }

                    androidx.compose.runtime.LaunchedEffect(Unit) {
                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val req = okhttp3.Request.Builder()
                                    .url("http://2.26.71.102:8002/api/users")
                                    .build()
                                val client = okhttp3.OkHttpClient()
                                client.newCall(req).execute().use { resp ->
                                    val jsonStr = resp.body?.string() ?: "[]"
                                    val arr = org.json.JSONArray(jsonStr)
                                    val list = mutableListOf<Triple<String, Pair<String,String>, String>>()
                                    for (i in 0 until arr.length()) {
                                        val o = arr.getJSONObject(i)
                                        val uname = o.optString("username", "")
                                        val name = o.optString("name", uname)
                                        val phone = o.optString("phone", "")
                                        val avatar = o.optString("avatar_url", "")
                                        if (uname != myUsername && uname != "123" && !uname.startsWith("channel:") && !uname.startsWith("group:") && phone.isNotEmpty()) {
                                            list.add(Triple(uname, Pair(name, phone), avatar))
                                        }
                                    }
                                    contactsList = list
                                }
                            } catch (e: Exception) { android.util.Log.e("CONTACTS", "load users fail", e) }
                            isLoading = false
                        }
                    }


                    Column(modifier = Modifier.fillMaxWidth().then(if (attachExpanded) Modifier.heightIn(max = 500.dp) else Modifier.weight(1f)).clip(RoundedCornerShape(16.dp)).background(Color.Transparent).padding(vertical = 4.dp)) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = contactSearch,
                        onValueChange = { contactSearch = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = androidx.compose.ui.graphics.Color.White, fontSize = 16.sp),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(androidx.compose.ui.graphics.Color(0xFF339DFF)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp)).background(androidx.compose.ui.graphics.Color(0xFF1E1E1E)).padding(horizontal = 12.dp, vertical = 6.dp),
                        decorationBox = { innerTextField ->
                            androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.Search, null, tint = androidx.compose.ui.graphics.Color.Gray, modifier = androidx.compose.ui.Modifier.size(20.dp))
                                androidx.compose.foundation.layout.Spacer(androidx.compose.ui.Modifier.width(8.dp))
                                if (contactSearch.isEmpty()) androidx.compose.material3.Text("Search contacts", color = androidx.compose.ui.graphics.Color.Gray, fontSize = 16.sp)
                                innerTextField()
                            }
                        }
                    )

                    if (isLoading) {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            androidx.compose.material3.CircularProgressIndicator()
                        }
                    } else {
                        val filtered = contactsList.filter {
                            it.second.first.contains(contactSearch, true) || it.first.contains(contactSearch, true)
                        }
                        androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxWidth().then(if (attachExpanded) Modifier.heightIn(max = 500.dp) else Modifier.weight(1f))) {
                            items(filtered) { c ->
                                val uname = c.first
                                val name = c.second.first
                                val phone = c.second.second
                                val avatar = c.third
                                Row(
                                    Modifier.fillMaxWidth().clickable {
                                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                            try {
                                                val req = org.json.JSONObject()
                                                req.put("from", myUsername)
                                                req.put("to", chatUsername.removePrefix("channel:").removePrefix("group:"))
                                                req.put("text", "")
                                                req.put("message_type", "contact")
                                                req.put("contact_name", name)
                                                req.put("contact_phones", phone)
                                                req.put("contact_avatar", avatar)
                                                req.put("contact_username", uname)

                                                val client = okhttp3.OkHttpClient()
                                                val body = okhttp3.RequestBody.create(
                                                    "application/json".toMediaType(),
                                                    req.toString()
                                                )
                                                val request = okhttp3.Request.Builder()
                                                    .url(if (isGroupChat || isChannel) "http://2.26.71.102:8002/api/group/send" else "http://2.26.71.102:8002/api/chat/send")
                                                    .post(body)
                                                    .build()
                                                val resp = client.newCall(request).execute()
                                                val ok = resp.isSuccessful
                                                resp.close()
                                                if (ok) {
                                                    val nowStr = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
                                                    messages = messages + MsgItem(
                                                        from = myUsername,
                                                        to = chatUsername,
                                                        text = "",
                                                        time = nowStr,
                                                        status = "sent",
                                                        id = System.currentTimeMillis(),
                                                        messageType = "contact",
                                                        contactName = name,
                                                        contactPhones = phone,
                                                        contactAvatar = avatar,
                                                        contactUsername = uname
                                                    )
                                                }
                                            } catch (e: Exception) { android.util.Log.e("CONTACTS", "send contact fail", e) }
                                        }
                                        showContactPicker = false
                                        // Закрываем шторку
                                        showAttachSheet = false
                                    }.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val avatarLink = if (avatar.isNotEmpty()) {
                                        if (avatar.startsWith("http")) avatar else "http://2.26.71.102:8010" + avatar
                                    } else {
                                        "http://2.26.71.102:8010/avatars/$uname/avatar.jpg"
                                    }
                                    coil.compose.AsyncImage(
                                        model = avatarLink,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(Modifier.width(16.dp))
                                    Column {
                                        Text(name, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = Color(0xFFE6EDF3))
                                        Text(phone, fontSize = 14.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                    }
                    Spacer(Modifier.height(16.dp))
                } // закрываем if (showContactPicker)

                if (showFilePicker) {
                    // === ФАЙЛЫ (Telegram-style шторка) ===
                    var recentFiles by remember { mutableStateOf<List<Triple<android.net.Uri, String, Long>>>(emptyList()) }
                    LaunchedEffect(Unit) {
                        val list = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            val out = mutableListOf<Triple<android.net.Uri, String, Long>>()
                            try {
                                val base = if (android.os.Build.VERSION.SDK_INT >= 29) android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI else android.provider.MediaStore.Files.getContentUri("external")
                                val proj = arrayOf(android.provider.MediaStore.MediaColumns._ID, android.provider.MediaStore.MediaColumns.DISPLAY_NAME, android.provider.MediaStore.MediaColumns.SIZE)
                                val sel = if (android.os.Build.VERSION.SDK_INT >= 29) null else android.provider.MediaStore.MediaColumns.DATA + " LIKE '%Download%'"
                                context.contentResolver.query(base, proj, sel, null, android.provider.MediaStore.MediaColumns.DATE_ADDED + " DESC")?.use { cur ->
                                    val idC = cur.getColumnIndexOrThrow(android.provider.MediaStore.MediaColumns._ID)
                                    val nameC = cur.getColumnIndexOrThrow(android.provider.MediaStore.MediaColumns.DISPLAY_NAME)
                                    val sizeC = cur.getColumnIndexOrThrow(android.provider.MediaStore.MediaColumns.SIZE)
                                    while (cur.moveToNext() && out.size < 8) {
                                        val name = cur.getString(nameC) ?: continue
                                        out.add(Triple(android.content.ContentUris.withAppendedId(base, cur.getLong(idC)), name, cur.getLong(sizeC)))
                                    }
                                }
                            } catch (e: Exception) { android.util.Log.e("FILES", "recent query fail", e) }
                            out
                        }
                        recentFiles = list
                    }
                    fun fmtFileSize(b: Long): String = when {
                        b < 1024 -> "$b B"
                        b < 1048576 -> String.format(java.util.Locale.US, "%.1f KB", b / 1024.0)
                        else -> String.format(java.util.Locale.US, "%.1f MB", b / 1048576.0)
                    }
                    fun fileIcon(name: String): Pair<androidx.compose.ui.graphics.vector.ImageVector, Color> {
                        val n = name.lowercase()
                        return when {
                            n.endsWith(".pdf") -> Pair(Icons.Filled.PictureAsPdf, Color(0xFFE57373))
                            n.endsWith(".doc") || n.endsWith(".docx") || n.endsWith(".txt") || n.endsWith(".rtf") -> Pair(Icons.Filled.Description, Color(0xFF64B5F6))
                            n.endsWith(".zip") || n.endsWith(".rar") || n.endsWith(".7z") -> Pair(Icons.Filled.FolderZip, Color(0xFFFFB74D))
                            n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp") -> Pair(Icons.Filled.Image, Color(0xFF81C784))
                            n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".ogg") || n.endsWith(".wav") -> Pair(Icons.Filled.AudioFile, Color(0xFFBA68C8))
                            n.endsWith(".mp4") || n.endsWith(".mkv") || n.endsWith(".webm") -> Pair(Icons.Filled.VideoFile, Color(0xFF4DD0E1))
                            else -> Pair(Icons.Filled.InsertDriveFile, Color(0xFF81C784))
                        }
                    }
                    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.Transparent)) {
                        Row(modifier = Modifier.fillMaxWidth().clickable {
                            filePicker.launch(arrayOf("*/*"))
                        }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0xFF4CAF50)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Dns, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Internal Storage", color = Color(0xFFE6EDF3), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text("Browse your file system", color = Color.Gray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().clickable {
                            val init = android.provider.DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Android/data/" + context.packageName + "/files").toString()
                            federFolderPicker.launch(arrayOf("*/*", init))
                        }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFB39DDB)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Folder, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Feder", color = Color(0xFFE6EDF3), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text("Browse the app's folder", color = Color.Gray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().clickable {
                            filePicker.launch(arrayOf("image/*"))
                        }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFE5C07B)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.PermMedia, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Gallery", color = Color(0xFFE6EDF3), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text("To send images without compression", color = Color.Gray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(16.dp)).background(Color.Transparent).padding(vertical = 4.dp)) {
                        Text("Recent files", color = Primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                        if (recentFiles.isEmpty()) {
                            Text("No recent files", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        } else {
                            androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                items(recentFiles) { f ->
                                    Row(modifier = Modifier.fillMaxWidth().clickable {
                                        selectedPhotos = selectedPhotos + f.first
                                        showFilePicker = false
                                        showAttachSheet = false
                                        sendMessage()
                                    }.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        val ic = fileIcon(f.second)
                                        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(ic.second), contentAlignment = Alignment.Center) {
                                            Icon(ic.first, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(Modifier.width(16.dp))
                                        Column {
                                            Text(f.second, color = Color(0xFFE6EDF3), fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(fmtFileSize(f.third), color = Color.Gray, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                } // закрываем if (showFilePicker)



                if (selectedPhotos.isNotEmpty()) Spacer(Modifier.height(80.dp))


            }
        }
        if (viewerUri != null) {
            Box(Modifier.fillMaxSize().background(Color.Black).clickable { viewerUri = null }) {
                AsyncImage(model = viewerUri, contentDescription = "photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                IconButton(onClick = { viewerUri = null }, modifier = Modifier.align(Alignment.TopStart).padding(12.dp)) {
                    Icon(Icons.Filled.Close, "close", tint = Color.White, modifier = Modifier.size(28.dp))
                }
                IconButton(onClick = {
                    val u = viewerUri!!
                    selectedPhotos = if (u in selectedPhotos) selectedPhotos - u else selectedPhotos + u
                    viewerUri = null
                }, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)) {
                    Icon(if (viewerUri in selectedPhotos) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked, "select", tint = Primary, modifier = Modifier.size(28.dp))
                }
            }
        }
        // Emoji Sheet

        

        // ─── YouTube fullscreen player ───
        youtubeVideoId?.let { vid ->
            com.feder.compose.video.FullscreenYouTubePlayer(
                videoId = vid,
                onClose = { youtubeVideoId = null }
            )
        }

        if (showChannelForwardSheet) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)).clickable { showChannelForwardSheet = false; forwardTargets = emptySet(); channelForwardExpanded = false }) {
                Column(
                    Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                        .then(if (channelForwardExpanded) Modifier.fillMaxHeight() else Modifier.fillMaxHeight(0.75f))
                        .background(Color(0xFF1C1B1B), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .clickable(enabled = false) {}
                ) {
                    // Drag handle
                    Box(Modifier.fillMaxWidth().height(28.dp).pointerInput(Unit) {
                        detectVerticalDragGestures { _, drag ->
                            if (drag < -50f && !channelForwardExpanded) channelForwardExpanded = true
                            else if (drag > 50f && channelForwardExpanded) channelForwardExpanded = false
                        }
                    }, contentAlignment = Alignment.Center) {
                        Box(Modifier.width(38.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF555555)))
                    }

                    // Search
                    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF2A2A2A)).padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Search, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Search contacts", color = Color.Gray, fontSize = 16.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    // Сетка аватарок (как в Telegram): 4 в ряд, обводка при выборе
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(allChats.filter { it.username != myUsername && it.username != "123" && it.username != chatUsername }.distinctBy { it.username }, key = { it.username }) { c ->
                            val sel = c.username in forwardTargets
                            val avCol = runCatching { android.graphics.Color.parseColor(c.avatarColor) }.getOrDefault(0xFF339DFF.toInt())
                            Column(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                                    forwardTargets = if (sel) forwardTargets - c.username else forwardTargets + c.username
                                },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .then(if (sel) Modifier.border(3.dp, Color(0xFF339DFF), CircleShape) else Modifier)
                                        .clip(CircleShape)
                                        .background(Color(avCol)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!c.avatarUrl.isNullOrEmpty()) {
                                        coil.compose.AsyncImage(
                                            model = if (c.avatarUrl.startsWith("http")) c.avatarUrl else "http://2.26.71.102:8010" + c.avatarUrl,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Text(c.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    c.name,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                    // Строка отправки: комментарий + самолётик (как в Telegram)
                    if (forwardTargets.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(24.dp),
                            color = Color(0xFF2A2A2A)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.weight(1f)) {
                                    if (channelForwardComment.isEmpty()) {
                                        Text("Comment...", color = Color.Gray, fontSize = 15.sp)
                                    }
                                    androidx.compose.foundation.text.BasicTextField(
                                        value = channelForwardComment,
                                        onValueChange = { channelForwardComment = it },
                                        singleLine = true,
                                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF339DFF)).clickable {
                                        val post = channelForwardPost
                                        val targets = forwardTargets.toList()
                                        if (post != null && targets.isNotEmpty()) {
                                            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                targets.forEach { to ->
                                                    try {
                                                        val body = org.json.JSONObject().apply {
                                                            put("from", myUsername)
                                                            put("to", to)
                                                            put("text", channelForwardComment.ifEmpty { post.text ?: "" })
                                                            put("forwarded", true)
                                                            put("forwardedFrom", post.from ?: "")
                                                            put("forwardedName", post.from ?: "")
                                                            put("forwardedText", post.text ?: "")
                                                        }
                                                        val conn = java.net.URL("http://2.26.71.102:8002/api/chat/send").openConnection() as java.net.HttpURLConnection
                                                        conn.requestMethod = "POST"
                                                        conn.setRequestProperty("Content-Type", "application/json")
                                                        if (token.isNotEmpty()) conn.setRequestProperty("Authorization", "Bearer $token")
                                                        conn.doOutput = true
                                                        conn.outputStream.use { it.write(body.toString().toByteArray()) }
                                                        conn.responseCode
                                                        conn.disconnect()
                                                    } catch (e: Exception) {
                                                        android.util.Log.e("ChatScreen", "channel forward fail: ${e.message}")
                                                    }
                                                }
                                            }
                                            showChannelForwardSheet = false
                                            forwardTargets = emptySet()
                                            channelForwardExpanded = false
                                            channelForwardComment = ""
                                            channelForwardPost = null
                                        }
                                    },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Send, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showEmojiSheet) {
            com.feder.compose.ui.components.StickerSheet(
                onDismiss = { showEmojiSheet = false; emojiExpanded = false },
                onStickerClick = { sticker ->
                    // Отправляем стикер на сервер
                    scope.launch {
                        try {
                            val client = okhttp3.OkHttpClient()
                            android.util.Log.d("STICKER", "Sending: ${sticker.id}"); val json = org.json.JSONObject().apply {
                                put("to_user", chatUsername)
                                put("from_user", myUsername)
                                put("sticker_id", sticker.id)
                                put("sticker_text", sticker.text ?: "")
                            }
                            val body = json.toString()
                                .toRequestBody("application/json".toMediaType())
                            val req = okhttp3.Request.Builder()
                                .url("http://2.26.71.102:8002/api/stickers/send")
                                .addHeader("Authorization", "Bearer $effectiveToken")
                                .post(body)
                                .build()
                            val resp = withContext(Dispatchers.IO) {
                                client.newCall(req).execute()
                            }
                            android.util.Log.d("STICKER", "sent: ${resp.code}")
                            val respBody = resp.body?.string() ?: ""
                            val srvId = try { org.json.JSONObject(respBody).optLong("id", 0L) } catch (_: Exception) { 0L }
                            val msgId = if (srvId > 0) srvId else System.currentTimeMillis()
                            // Оптимистично добавляем в чат
                            val newMsg = MsgItem(
                                from = myUsername,
                                to = chatUsername,
                                text = sticker.text,
                                time = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()),
                                status = "sent",
                                id = msgId,
                                messageType = "sticker",
                                stickerId = sticker.id,
                                stickerText = sticker.text,
                            )
                            messages = messages + newMsg
                            val stId = sticker.id; val stText = sticker.text ?: ""
                            withContext(Dispatchers.IO) {
                                repository?.saveMessage(com.feder.compose.data.entity.MessageEntity(id = msgId, fromUser = myUsername, toUser = actualChatUsername, text = stText, timeVal = System.currentTimeMillis()/1000, messageType = "sticker", stickerId = stId, stickerText = stText, isRead = false))
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("STICKER", "error: ${e.message}")
                        }
                    }
                    showEmojiSheet = false
                }
            )
        }
        val pf = voicePreviewFile
        if (pf != null) {
            // Inline preview (legacy, kept for compatibility)
            voicePreviewFile = null
        }
        // Дата в овале — под шапкой по центру
        // ═══ INLINE VOICE PREVIEW (locked mode) ═══
        val lpf = lockedPreviewFile
        if (lpf != null && !isRecording) {
            Box(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 4.dp).imePadding().navigationBarsPadding().padding(bottom = 8.dp)) {
                if (lpf.name.endsWith(".mp4")) {
                    com.feder.compose.video.VideoPreviewBar(file = lpf, onDismiss = { lockedPreviewFile = null; lpf.delete() }, onSend = { vidFile ->
                        lockedPreviewFile = null
                        val localId = System.currentTimeMillis()
                        val now = localId / 1000
                        val nowStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                        messages = messages + MsgItem(myUsername, chatUsername, "", nowStr, "pending", now, id = localId, imageUrls = listOf("LOCAL:" + vidFile.absolutePath), messageType = "video_note")
                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            val url = try { com.feder.compose.VideoUploader.uploadVideo(vidFile.inputStream(), vidFile.name, token, chatUsername) } catch (e: Exception) { null }
                            if (url != null) {
                                repository?.saveMessage(com.feder.compose.data.entity.MessageEntity(id = localId, fromUser = myUsername, toUser = actualChatUsername, text = "", timeVal = now, imageUrls = url, messageType = "video_note", isRead = false))
                                wsManager?.send(gson.toJson(mapOf("type" to "message", "text" to "", "to" to chatUsername, "image_urls" to listOf(url), "message_type" to "video_note")))
                            }
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                if (url != null) messages = messages.map { if (it.id == localId) it.copy(status = "sent", imageUrls = listOf(url)) else it }
                                vidFile.delete()
                            }
                        }
                    })
                } else {
                Surface(shape = RoundedCornerShape(24.dp), color = SurfaceContainerHigh, shadowElevation = 4.dp, border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))) {
                    VoicePreviewSheet(file = lpf, onDismiss = { lockedPreviewFile = null; lpf.delete() }, onSend = { trimmed ->
                        lockedPreviewFile = null
                        val localId = System.currentTimeMillis()
                        val now = localId / 1000
                        val nowStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                        messages = messages + MsgItem(myUsername, chatUsername, "", nowStr, "pending", now, id = localId, imageUrls = listOf("LOCAL:" + trimmed.absolutePath))
                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            val isVid = trimmed.name.endsWith(".mp4")
                            val url = try {
                                if (isVid) com.feder.compose.VideoUploader.uploadVideo(trimmed.inputStream(), trimmed.name, token, chatUsername)
                                else com.feder.compose.AudioUploader.uploadAudio(trimmed.inputStream(), trimmed.name, token, chatUsername)
                            } catch (e: Exception) { null }
                            if (url != null) {
                                repository?.saveMessage(com.feder.compose.data.entity.MessageEntity(id = localId, fromUser = myUsername, toUser = actualChatUsername, text = "", timeVal = now, imageUrls = url, messageType = if (isVid) "video_note" else "audio", isRead = false))
                            }
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                if (url != null) messages = messages.map { if (it.id == localId) it.copy(status = "sent", imageUrls = listOf(url)) else it }
                                trimmed.delete()
                            }
                        }
                    })
                }
                }
            }
        }
        // Поле ввода поверх сообщений
        // PIN_TOAST_V2: снакбар в стиле Telegram
        if (pinToast != null) {
            LaunchedEffect(pinToast) { kotlinx.coroutines.delay(2500); pinToast = null }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 76.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xE6222B34))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PushPin, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(14.dp))
                    Text(pinToast!!, color = Color.White, fontSize = 16.sp)
                }
            }
        }

        if (!showForward && lockedPreviewFile == null && !selectionMode) {
            if (isRecording) {
                // Тёмный фон ТОЛЬКО при записи кружка, не при аудио
                if (recordMode == 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.95f))
                    )
                }
                // ═══ КРУГЛОЕ ПРЕВЬЮ КАМЕРЫ (режим кружка) ═══
                if (recordMode == 1) {
                    val _cfg = androidx.compose.ui.platform.LocalConfiguration.current
                    val roundSize = (_cfg.screenWidthDp - 12).dp
                    Box(
                        modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(roundSize)
                                .clip(CircleShape)
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.ui.viewinterop.AndroidView(
                                factory = { videoPreviewView },
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                            // FIX_REC_RING_V1: белое кольцо прогресса записи (как в Telegram, заполняется за 60с)
                            val recProgress = (recordTimeSec / 60f).coerceIn(0f, 1f)
                            androidx.compose.foundation.Canvas(modifier = Modifier.size(roundSize)) {
                                val strokeW = 5.dp.toPx()
                                val radius = (size.minDimension - strokeW) / 2f
                                val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                                val topLeft = androidx.compose.ui.geometry.Offset(center.x - radius, center.y - radius)
                                val arcSize = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
                                drawArc(Color.White.copy(alpha = 0.25f), -90f, 360f, false, topLeft, arcSize, style = androidx.compose.ui.graphics.drawscope.Stroke(strokeW, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                                if (recProgress > 0f) {
                                    drawArc(Color.White, -90f, 360f * recProgress, false, topLeft, arcSize, style = androidx.compose.ui.graphics.drawscope.Stroke(strokeW, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                                    val angle = Math.toRadians((-90f + 360f * recProgress).toDouble())
                                    drawCircle(Color.White, strokeW * 1.6f, androidx.compose.ui.geometry.Offset(
                                        center.x + radius * kotlin.math.cos(angle).toFloat(),
                                        center.y + radius * kotlin.math.sin(angle).toFloat()))
                                }
                            }
                        }
                    }
                }
                // ═══ ПАНЕЛЬ ЗАПИСИ (Telegram-style) ═══
                Box(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 4.dp).imePadding().navigationBarsPadding().padding(bottom = 8.dp)) {
                    // Lock floating сверху справа (как в Telegram)
                    Box(modifier = Modifier.align(Alignment.TopEnd).padding(end = 8.dp).offset(y = (-44).dp).clickable {
                        recordLocked = !recordLocked
                        recordOffsetX = 0f
                        recordDragY = 0f
                        recHaptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    }) {
                        Surface(shape = CircleShape, color = if (recordLocked) Primary else SurfaceContainerHigh, shadowElevation = 2.dp, modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(if (recordLocked) Icons.Filled.Lock else Icons.Filled.LockOpen, "lock", tint = if (recordLocked) Color.White else OnSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    // Панель записи — во всю ширину как input bar
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(48.dp))
                        Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp), color = SurfaceContainerHigh, shadowElevation = 4.dp, border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))) {
                            Row(Modifier.padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                // Красная точка (пульсирует)
                                Box(Modifier.size(10.dp).clip(CircleShape).background(Color.Red.copy(alpha = audioGlowAlpha)))
                                Spacer(Modifier.width(8.dp))
                                // Таймер
                                Text(
                                    "%d:%02d".format(recordTimeSec / 60, recordTimeSec % 60),
                                    color = OnSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium
                                )
                                Spacer(Modifier.width(16.dp))
                                // Slide to cancel
                                Text(
                                    if (recordOffsetX < -100f) "Release to cancel" else "◀ Slide to cancel",
                                    color = if (recordOffsetX < -100f) Color.Red else OnSurfaceVariant,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        // Mic кнопка (большая, пульсирует) или Stop
                        if (recordLocked) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(Primary).clickable {
                                    val result = if (recordMode == 1) videoRecorder.stop() else audioRecorder.stop()
                                    isRecording = false
                                    recordLocked = false
                                    if (result != null) { lockedPreviewFile = result.first }
                                },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Stop, "stop", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        } else {
                            Box(
                                modifier = Modifier.size(48.dp).graphicsLayer {
                                    scaleX = audioPulseScale; scaleY = audioPulseScale
                                }.clip(CircleShape).background(Primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(if (recordMode == 1) FederIcons.VideoCall else Icons.Filled.Mic, "mic", tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                }
            } else {
            Box(modifier = Modifier.fillMaxWidth().then(if (expandInput) Modifier.fillMaxHeight() else Modifier).align(if (expandInput) Alignment.TopCenter else Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 4.dp).imePadding().navigationBarsPadding().padding(bottom = if (expandInput) 16.dp else 8.dp)) {
            if (showAttachSheet && selectedPhotos.isEmpty()) {
                Surface(modifier = Modifier.fillMaxWidth(), color = SurfaceContainerHigh, shape = RoundedCornerShape(24.dp), shadowElevation = 4.dp, border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))) {
                    Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        AttachNavItem(Icons.Filled.Image, "Gallery", !showContactPicker && !showFilePicker) { showContactPicker = false; showFilePicker = false }
                        AttachNavItem(Icons.Filled.Description, "File", showFilePicker) { showContactPicker = false; showFilePicker = true }
                        AttachNavItem(Icons.Filled.LocationOn, "Location", false) { }
                        AttachNavItem(FederContactsIcon, "Contact", showContactPicker) { showFilePicker = false; showContactPicker = true }
                    }
                }
            }
            if (!showAttachSheet || selectedPhotos.isNotEmpty()) {
            Surface(shape = RoundedCornerShape(24.dp), color = SurfaceContainerHigh, shadowElevation = 4.dp, border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))) {
                Column {
                    if (editMessage != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                            color = SurfaceContainerHigh,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Image, "media", tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Tap to add media", color = OnSurfaceVariant, fontSize = 12.sp)
                                    }
                                    IconButton(onClick = { editMessage = null; inputText = "" }, modifier = Modifier.size(20.dp)) {
                                        Icon(Icons.Filled.Close, "close", tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    editMessage?.text?.take(80) ?: "",
                                    color = OnSurface,
                                    fontSize = 14.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                    if (replyMessage != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                            color = SurfaceContainerHigh,
                            shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(Modifier.width(3.dp).height(40.dp).background(replyMessage?.from?.hashCode()?.let { Color.hsl((it % 360).toFloat(), 0.7f, 0.6f) } ?: Primary, RoundedCornerShape(2.dp)))
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        replyMessage?.from ?: "",
                                        color = replyMessage?.from?.hashCode()?.let { Color.hsl((it % 360).toFloat(), 0.7f, 0.6f) } ?: Primary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        replyMessage?.text?.take(80) ?: "",
                                        color = OnSurfaceVariant,
                                        fontSize = 13.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { replyMessage = null }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Filled.Close, "close", tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    if (selectionMode && selectedMessages.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(shape = RoundedCornerShape(50), color = Surface, modifier = Modifier.weight(1f).clickable {
                                val first = messages.firstOrNull { it.id.toString() in selectedMessages }
                                if (first != null) { replyMessage = first; selectionMode = false; selectedMessages = emptySet() }
                            }) {
                                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Reply", color = OnSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.Filled.Reply, "reply", tint = OnSurface, modifier = Modifier.size(18.dp))
                                }
                            }
                            Surface(shape = RoundedCornerShape(50), color = Surface, modifier = Modifier.weight(1f).clickable {
                                showForward = true; forwardSelected = emptySet()
                            }) {
                                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Forward, "forward", tint = OnSurface, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Forward", color = OnSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().then(if (expandInput) Modifier.fillMaxHeight() else Modifier).padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.Bottom) {
                    IconButton(onClick = { showAttachSheet = !showAttachSheet; showContactPicker = false; showFilePicker = false; selectedPhotos = emptySet() }, modifier = Modifier.size(40.dp)) {
                        Icon(painter = painterResource(R.drawable.ic_attach_clip), contentDescription = "attach", tint = OnSurfaceVariant, modifier = Modifier.size(24.dp))
                    }
                    Box(modifier = Modifier.weight(1f).then(if (expandInput) Modifier.fillMaxHeight() else Modifier)) {
                        BasicTextField(value = inputText, onValueChange = {
                                if (isChannel && !isChannelAdmin) return@BasicTextField
                                inputText = it }, singleLine = false, maxLines = if (expandInput) Int.MAX_VALUE else 4,
                            textStyle = TextStyle(color = OnSurface, fontSize = 14.sp), cursorBrush = SolidColor(Primary),
                            modifier = Modifier.fillMaxWidth().then(if (expandInput) Modifier.fillMaxHeight() else Modifier).padding(vertical = 6.dp).padding(end = 4.dp).heightIn(max = if (expandInput) 1000.dp else 80.dp).alpha(if (isChannel && !isChannelAdmin) 0.5f else 1f),
                            decorationBox = { innerTextField ->
                                if (inputText.isEmpty()) Text("Message", color = OnSurfaceVariant, fontSize = 14.sp)
                                innerTextField()
                            })
                        if (inputText.contains("\n")) {
                            IconButton(
                                onClick = { expandInput = !expandInput },
                                modifier = Modifier.align(Alignment.TopEnd).size(28.dp)
                            ) {
                                Icon(if (expandInput) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowUp,
                                    "expand", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    if (!inputText.contains("\n")) {
                        IconButton(onClick = { showEmojiSheet = true }, modifier = Modifier.size(40.dp)) {
                            Icon(imageVector = FederIcons.Stickers, contentDescription = "sticker", tint = OnSurfaceVariant, modifier = Modifier.size(32.dp))
                        }
                    }
                    if (inputText.contains("\n")) {
                        IconButton(onClick = { expandInput = !expandInput }, modifier = Modifier.size(32.dp)) {
                            Icon(if (expandInput) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowUp, "expand", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(if (isRecording) (72 * audioPulseScale).dp else 40.dp)
                            .drawBehind {
                                if (isRecording) {
                                    drawCircle(
                                        color = Primary.copy(alpha = audioGlowAlpha * 0.45f),
                                        radius = size.minDimension / 2 * 1.35f
                                    )
                                    drawCircle(
                                        color = Primary.copy(alpha = audioGlowAlpha * 0.22f),
                                        radius = size.minDimension / 2 * 1.7f
                                    )
                                }
                            }
                            .graphicsLayer {
                                scaleX = if (isRecording) audioPulseScale else 1f
                                scaleY = if (isRecording) audioPulseScale else 1f
                            }
                            .clip(CircleShape)
                            .background(if (isRecording) Primary else PrimaryContainer)
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    val startTime = System.currentTimeMillis()
                                    var isLong = false
                                    var totalDx = 0f
                                    var totalDy = 0f
                                    // Ждём отпускания, отслеживаем движение
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val ch = ev.changes.firstOrNull() ?: break
                                        if (ch.pressed) {
                                            val delta = ch.positionChange()
                                            totalDx += delta.x
                                            totalDy += delta.y
                                            if (isRecordingState.value) {
                                                recordOffsetX = totalDx
                                                // Drag up > 80px → auto lock
                                                if (totalDy < -80f && !recordLocked) {
                                                    recordLocked = true
                                                    recordOffsetX = 0f
                                                    recHaptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                                }
                                            }
                                            // Long-press сработал?
                                            if (!isLong && !isRecordingState.value && System.currentTimeMillis() - startTime >= 400) {
                                                isLong = true
                                                android.util.Log.d("ChatScreen", "LONG-PRESS — request RECORD_AUDIO")
                                                if (recordMode == 1) {
                        cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                    } else {
                        recordPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                    }
                                            }
                                        } else {
                                            // ОТПУСТИЛИ
                                            val elapsed = System.currentTimeMillis() - startTime
                                            android.util.Log.d("ChatScreen", "RELEASE isRec=${isRecordingState.value} isLong=$isLong elapsed=$elapsed offset=$recordOffsetX")
                                            if (isRecordingState.value && !recordLocked) {
                                                // Мы записывали — отправить или отменить
                                                if (recordOffsetX < -100f) {
                                                    audioRecorder.cancel()
                                                    android.util.Log.d("ChatScreen", "CANCEL")
                                                } else {
                                                    val result = audioRecorder.stop()
                                                    recHaptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                                    android.util.Log.d("ChatScreen", "AUDIO stop result=${result?.first?.absolutePath} dur=${result?.second}")
                                                    if (result != null) {
                                                        val (file, _) = result
                                                        val localId = System.currentTimeMillis()
                                                        val now = localId / 1000
                                                        val nowStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                                                        messages = messages + MsgItem(myUsername, chatUsername, "", nowStr, "pending", now, id = localId, imageUrls = listOf("LOCAL:" + file.absolutePath))
                                                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                            android.util.Log.d("ChatScreen", "UPLOAD start file=${file.name} size=${file.length()}")
                                                            val url = try { com.feder.compose.AudioUploader.uploadAudio(file.inputStream(), file.name, token, chatUsername) } catch (e: Exception) { null }
                                                            android.util.Log.d("ChatScreen", "UPLOAD done url=$url")

                                                            // Сохраняем в Room, чтобы сообщение не исчезало после перезахода
                                                            if (url != null) {
                                                                val isMedia = listOf(".jpg", ".jpeg", ".png", ".webp", ".gif", ".mp4", ".mkv", ".webm", ".mp3", ".m4a", ".ogg", ".wav")
                                                                    .any { url.lowercase().endsWith(it) }
                                                                val finalType = if (isMedia) "image" else "file"
                                                                
                                                                repository?.saveMessage(com.feder.compose.data.entity.MessageEntity(
                                                                    id = localId,
                                                                    fromUser = myUsername,
                                                                    toUser = actualChatUsername,
                                                                    text = "",
                                                                    timeVal = now,
                                                                    imageUrls = url,
                                                                    messageType = finalType,
                                                                    isRead = false
                                                                ))
                                                            }

                                                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                                if (url != null) messages = messages.map { if (it.id == localId) it.copy(status = "sent", imageUrls = listOf(url)) else it }
                                                                file.delete()
                                                            }
                                                        }
                                                    }
                                                }
                                                isRecording = false
                                                recordOffsetX = 0f
                                            } else {
                                                // Не записывали (лаунчер ещё не вернул) — это был tap ИЛИ быстрый long-press
                                                if (!isLong && elapsed < 500) {
                                                    // Обычный tap
                                                    if (inputText.isNotEmpty() || selectedPhotos.isNotEmpty()) {
                                                        sendMessage()
                                                    } else {
                                                        recordMode = if (recordMode == 0) 1 else 0
                                                    }
                                                } else if (isLong && !isRecordingState.value) {
                                                    // Long-press, но запись ещё не стартовала.
                                                    // Отменяем: помечаем что нужно остановить сразу после старта
                                                    recordReleasedBeforeStart = true
                                                    android.util.Log.d("ChatScreen", "Long-press but record not yet started — schedule cancel")
                                                    scope.launch {
                                                        kotlinx.coroutines.delay(300)
                                                        if (isRecordingState.value) {
                                                            audioRecorder.cancel()
                                                            isRecording = false
                                                            recordOffsetX = 0f
                                                        }
                                                    }
                                                }
                                            }
                                            break
                                        }
                                        ch.consume()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            when {
                                isRecording -> if (recordMode == 1) FederIcons.VideoCall else Icons.Filled.Mic
                                inputText.isNotEmpty() || selectedPhotos.isNotEmpty() -> Icons.Filled.Send
                                recordMode == 1 -> Icons.Filled.PhotoCamera
                                else -> Icons.Filled.Mic
                            },
                            "send",
                            tint = if (isRecording) Color.White else OnPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                }
            }
            }
        }
            }
        }
        
        // ─── ДИАЛОГ ПОДТВЕРЖДЕНИЯ УДАЛЕНИЯ ───
        if (showDeleteDialog && messageToDelete != null) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showDeleteDialog = false; messageToDelete = null },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                title = { Text("Delete message?") },
                text = {
                    Column {
                        Text("Are you sure you want to delete this message?")
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { deleteForAll = !deleteForAll },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.Checkbox(
                                checked = deleteForAll,
                                onCheckedChange = { deleteForAll = it }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Delete for everyone", color = OnSurface)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val m = messageToDelete
                        if (m != null) {
                            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                try {
                                    val body = org.json.JSONObject().apply {
                                        put("id", m.id)
                                        put("forAll", deleteForAll)
                                        put("user", myUsername)
                                    }
                                    val conn = java.net.URL("http://2.26.71.102:8002/api/chat/delete").openConnection() as java.net.HttpURLConnection
                                    conn.requestMethod = "POST"
                                    conn.setRequestProperty("Content-Type", "application/json")
                                    if (token.isNotEmpty()) conn.setRequestProperty("Authorization", "Bearer $token")
                                    conn.doOutput = true
                                    conn.outputStream.use { it.write(body.toString().toByteArray()) }
                                    conn.responseCode
                                    conn.disconnect()
                                } catch (e: Exception) {
                                    android.util.Log.e("ChatScreen", "delete fail: ${e.message}")
                                }
                                try { repository?.deleteMessage(m.id) } catch (_: Exception) {}
                            }
                            // Локальное удаление
                            messages = messages.filter { it.id != m.id }
                        }
                        showDeleteDialog = false
                        messageToDelete = null
                        deleteForAll = false
                    }) { Text("Delete", color = Error) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false; messageToDelete = null }) { Text("Cancel") }
                }
            )
        }

        // Кнопка прокрутки вниз
        // Полноэкранный просмотр
        // FIX_VIEWER_IN_CHAT: заменяем на Telegram-style PhotoViewer
        if (showAttachCamera) { Box(Modifier.fillMaxSize().zIndex(300f)) { com.feder.compose.ui.components.CameraPreviewScreen(onClose = { showAttachCamera = false }) } }
        if (fullScreenPhoto != null) {
            com.feder.compose.ui.components.PhotoViewer(
                urls = listOf(fullScreenPhoto!!),
                initialIndex = 0,
                senderName = chatName,
                timeText = "",
                caption = fullScreenCaption ?: "",
                onClose = { fullScreenPhoto = null },
                onEdit = { /* TODO */ },
                onShare = { /* TODO */ },
                onMore = { /* TODO */ },
                // FIX_HERO_STEP1: координаты миниатюры фото
                sourceX = photoSourceX,
                sourceY = photoSourceY,
                sourceWidth = photoSourceW,
                sourceHeight = photoSourceH
            )
        }

        if (fullScreenPhoto == null) {
        AnimatedVisibility(
            visible = (listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index?.let { it < listState.layoutInfo.totalItemsCount - 2 } ?: false) && !showAttachSheet && !showEmojiSheet && !selectionMode && !com.feder.compose.video.RoundExpandState.expanded,
            modifier = Modifier.padding(end = 20.dp, bottom = 80.dp).align(Alignment.BottomEnd),
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            FloatingActionButton(
                onClick = { scope.launch {
                    kotlinx.coroutines.delay(50)
                    val total = listState.layoutInfo.totalItemsCount
                    if (total > 0) listState.animateScrollToItem(total - 1)
                } },
                containerColor = SurfaceContainerHigh,
                contentColor = Primary,
                modifier = Modifier.size(40.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Filled.KeyboardArrowDown, "scroll down", modifier = Modifier.size(24.dp))
            }
        }
        }

        
    }

    // ─── Диалог Pin message ───
    if (showPinDialog && pendingPinMsg != null) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false; pendingPinMsg = null },
            title = { Text("Pin message", color = Color.White) },
            text = {
                Column {
                    Text("Do you want to pin this message to the top of the chat?", color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Checkbox(
                            checked = pinForBoth,
                            onCheckedChange = { pinForBoth = it },
                            colors = androidx.compose.material3.CheckboxDefaults.colors(checkedColor = Primary, uncheckedColor = Color.White.copy(alpha = 0.6f))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Also pin for $chatName", color = Color.White)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val msg = pendingPinMsg!!
                    val msgId = msg.id
                    messages = messages.map { if (it.id == msgId) it.copy(isPinned = true) else it }
                    pinnedMessages = pinnedMessages + msg
                    currentPinIndex = pinnedMessages.size - 1
                    showPinDialog = false
                    pendingPinMsg = null
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            val json = org.json.JSONObject().apply {
                                put("id", msgId)
                                put("pinned", true)
                                put("user", myUsername)
                                put("for_both", pinForBoth)
                            }
                            val req = okhttp3.Request.Builder().url("http://2.26.71.102:8002/api/chat/pin")
                                .addHeader("Authorization", "Bearer $token")
                                .addHeader("Content-Type", "application/json")
                                .post(json.toString().toRequestBody("application/json".toMediaType())).build()
                            okhttp3.OkHttpClient().newCall(req).execute().close()
                        } catch (e: Exception) {
                            android.util.Log.e("PIN", "pin fail", e)
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                messages = messages.map { if (it.id == msgId) it.copy(isPinned = false) else it }
                                pinnedMessages = pinnedMessages.filter { it.id != msgId }
                            }
                        }
                    }
                }) { Text("Pin", color = Primary) }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false; pendingPinMsg = null }) { Text("Cancel", color = Color.White.copy(alpha = 0.7f)) }
            }
        )
    }
}


@Composable
fun ReactionEmoji(emoji: String, sizeDp: androidx.compose.ui.unit.Dp = 18.dp) {
    var pop by remember(emoji) { mutableStateOf(0.4f) }
    LaunchedEffect(emoji) { pop = 1f }
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = pop,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.55f, stiffness = 380f),
        label = "rxpop"
    )
    val live = rememberInfiniteTransition(label = "rxlive")
    val pulse by live.animateFloat(0.92f, 1.12f, infiniteRepeatable(tween(420, delayMillis = (emoji.hashCode() and 511)), RepeatMode.Reverse), label = "pulse")
    val wig by live.animateFloat(-7f, 7f, infiniteRepeatable(tween(280, delayMillis = (emoji.hashCode() and 255)), RepeatMode.Reverse), label = "wig")
    Text(
        emoji,
        fontSize = (sizeDp.value * 0.8f).sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.size(sizeDp).wrapContentSize(Alignment.Center).graphicsLayer(scaleX = scale * pulse, scaleY = scale * pulse, rotationZ = wig)
    )
}


@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ReactionPill(r: Reaction, allChats: List<ChatItem> = emptyList(), myUsername: String = "", onClick: () -> Unit, onLongClick: () -> Unit) {
    val bc = if (r.me) Primary else OutlineVariant.copy(alpha = 0.4f)
    val bg = if (r.me) Primary.copy(alpha = 0.12f) else SurfaceContainerHigh
    Surface(shape = RoundedCornerShape(50), color = if (r.me) Primary.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.12f),
        modifier = Modifier.height(26.dp).combinedClickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null, onClick = onClick, onLongClick = onLongClick)) {
        Row(Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            // Мини-аватарки тех, кто поставил реакцию (до 3, слева)
            if (r.users.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    r.users.take(3).forEach { uname ->
                        val chat = allChats.find { it.username == uname }
                        val avatarUrl = chat?.avatarUrl?.takeIf { it.isNotBlank() }
                            ?: "http://2.26.71.102:8010/avatars/$uname/avatar.jpg"
                        MiniAvatar(url = avatarUrl, username = uname)
                    }
                }
                Spacer(Modifier.width(2.dp))
            }
            ReactionEmoji(r.emoji, 18.dp)
            if (r.count > 1) {
                Text(r.count.toString(), fontSize = 11.sp, fontWeight = FontWeight.Medium,
                    color = if (r.me) Primary else OnSurfaceVariant)
            }
        }
    }
}










private fun pluralMessages(n: Int): String {
    val mod10 = n % 10
    val mod100 = n % 100
    return when {
        mod10 == 1 && mod100 != 11 -> "сообщение"
        mod10 in 2..4 && (mod100 !in 12..14) -> "сообщения"
        else -> "сообщений"
    }
}

// ─── Top-level helper для dateInHeader (вне Composable) ───

@Composable
fun PinnedMessagesScreen(
    pinnedMessages: List<MsgItem>,
    token: String,
    myUsername: String,
    onBack: () -> Unit,
    onUnpinAll: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onBack, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(Modifier.fillMaxSize()) {
        coil.compose.AsyncImage(model = "file:///android_asset/chat_background.jpg", contentDescription = "chat background", contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.4f)))
        
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clickable { onBack() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.ArrowBack, "back", tint = OnSurface, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Surface(shape = RoundedCornerShape(20.dp), color = SurfaceContainerHigh) {
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.PushPin, "pinned", tint = OnSurface, modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = 45f })
                            Spacer(Modifier.width(8.dp))
                            Text(pinnedMessages.size.toString() + " Pinned Messages", color = OnSurface, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                val grouped = pinnedMessages.groupBy { formatHeaderDate(it.timeVal) }
                androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxSize().weight(1f), contentPadding = PaddingValues(bottom = 24.dp)) {
                    grouped.forEach { (date, msgs) ->
                        item(key = "d_" + date) {
                            Box(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp), contentAlignment = Alignment.Center) {
                                Surface(shape = RoundedCornerShape(12.dp), color = SurfaceContainerHigh, shadowElevation = 2.dp) {
                                    Text(date, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                                }
                            }
                        }
                        items(msgs, key = { "m_" + it.id }) { msg ->
                            val mine = msg.from == myUsername
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp)) {
                                Box(Modifier.weight(1f)) {
                                    MessageBubble(msg, if (msg.text.isNotEmpty()) msg.text else "Media", msg.time.takeLast(8).take(5), mine, token = token, position = 3, isGroup = false, isChannel = false, myUsername = myUsername, messages = pinnedMessages)
                                }
                            }
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp), contentAlignment = Alignment.Center) {
                    Surface(shape = RoundedCornerShape(24.dp), color = SurfaceContainerHigh, modifier = Modifier.clickable { onUnpinAll() }) {
                        Row(Modifier.padding(horizontal = 32.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Delete, "unpin all", tint = OnSurface, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Unpin all Messages", color = OnSurface, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private fun formatHeaderDate(timeVal: Long): String {
    if (timeVal == 0L) return ""
    val msgDate = java.util.Date(timeVal * 1000)
    val today = java.util.Calendar.getInstance()
    val msgCal = java.util.Calendar.getInstance().apply { time = msgDate }
    val sdf = SimpleDateFormat("d MMMM", java.util.Locale("en"))
    val sdfYear = SimpleDateFormat("d MMMM yyyy", java.util.Locale("en"))
    return when {
        today.get(java.util.Calendar.DAY_OF_YEAR) == msgCal.get(java.util.Calendar.DAY_OF_YEAR) &&
        today.get(java.util.Calendar.YEAR) == msgCal.get(java.util.Calendar.YEAR) -> "Today"
        today.get(java.util.Calendar.DAY_OF_YEAR) - 1 == msgCal.get(java.util.Calendar.DAY_OF_YEAR) &&
        today.get(java.util.Calendar.YEAR) == msgCal.get(java.util.Calendar.YEAR) -> "Yesterday"
        today.get(java.util.Calendar.YEAR) == msgCal.get(java.util.Calendar.YEAR) -> sdf.format(msgDate)
        else -> sdfYear.format(msgDate)
    }
}
// ═══ Helper: Определение иконки и цвета по расширению файла (Top-Level) ═══
fun getFileIconAndColor(name: String): Pair<androidx.compose.ui.graphics.vector.ImageVector, androidx.compose.ui.graphics.Color> {
    val n = name.lowercase()
    return when {
        n.endsWith(".pdf") -> Pair(androidx.compose.material.icons.Icons.Filled.PictureAsPdf, androidx.compose.ui.graphics.Color(0xFFE57373))
        n.endsWith(".doc") || n.endsWith(".docx") || n.endsWith(".txt") || n.endsWith(".rtf") || n.endsWith(".md") -> Pair(androidx.compose.material.icons.Icons.Filled.Description, androidx.compose.ui.graphics.Color(0xFF64B5F6))
        n.endsWith(".zip") || n.endsWith(".rar") || n.endsWith(".7z") || n.endsWith(".gz") || n.endsWith(".tar") || n.endsWith(".apk") -> Pair(androidx.compose.material.icons.Icons.Filled.FolderZip, androidx.compose.ui.graphics.Color(0xFFFFB74D))
        n.endsWith(".json") || n.endsWith(".xml") || n.endsWith(".csv") || n.endsWith(".sql") -> Pair(androidx.compose.material.icons.Icons.Filled.Code, androidx.compose.ui.graphics.Color(0xFF81C784))
        n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp") || n.endsWith(".gif") -> Pair(androidx.compose.material.icons.Icons.Filled.Image, androidx.compose.ui.graphics.Color(0xFF81C784))
        n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".ogg") || n.endsWith(".wav") -> Pair(androidx.compose.material.icons.Icons.Filled.AudioFile, androidx.compose.ui.graphics.Color(0xFFBA68C8))
        n.endsWith(".mp4") || n.endsWith(".mkv") || n.endsWith(".webm") -> Pair(androidx.compose.material.icons.Icons.Filled.VideoFile, androidx.compose.ui.graphics.Color(0xFF4DD0E1))
        else -> Pair(androidx.compose.material.icons.Icons.Filled.InsertDriveFile, androidx.compose.ui.graphics.Color(0xFF81C784))
    }
}



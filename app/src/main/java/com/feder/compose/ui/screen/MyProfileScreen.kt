package com.feder.compose.ui.screen
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.material.icons.filled.Info
import com.feder.compose.ui.components.MediaPickSheet
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.LaunchedEffect
import android.provider.MediaStore
import androidx.compose.foundation.lazy.grid.GridCells
import com.feder.compose.R
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material3.TextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.ui.draw.alpha

private val Bg            = Color(0xFF131313)
private val CardBg        = Color(0xFF1F1F1F)
private val TextMain      = Color(0xFFE5E2E1)
private val TextSub       = Color(0xFF8A919E)
private val Accent        = Color(0xFFA1C9FF)
private val AccentDeep    = Color(0xFF00325A)
private val Online        = Color(0xFF41B35D)
private val Blue          = Color(0xFF339DFF)

@OptIn(ExperimentalMaterial3Api::class)
internal fun Modifier.swipeBack(onBack: () -> Unit): Modifier = this.pointerInput(Unit) {
    var acc = 0f
    detectHorizontalDragGestures(
        onDragStart = { acc = 0f },
        onHorizontalDrag = { change: androidx.compose.ui.input.pointer.PointerInputChange, dx: Float ->
            acc += dx
            if (acc > 240f) { onBack(); acc = -1e6f }
        },
        onDragEnd = { acc = 0f }
    )
}

@Composable
fun MyProfileScreen(
    username: String = "",
    displayName: String = "Demo User",
    phone: String = "",
    bio: String = "",
    avatarUrl: String? = null,
    onEditInfo: () -> Unit = {},
    onSetPhoto: (java.io.InputStream) -> Unit = {},
    onSettings: () -> Unit = {},
    onAddPost: () -> Unit = {},
    onBack: () -> Unit = {},
    onSubScreenChanged: (Boolean) -> Unit = {},
    onSaveField: (String, String) -> Unit = { _, _ -> }
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var photoExpanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val phT by animateFloatAsState(targetValue = if (photoExpanded) 1f else 0f, animationSpec = tween(280), label = "phT")
    val hDp = 120.dp + 220.dp * phT
    val wDp = 120.dp + (LocalConfiguration.current.screenWidthDp.dp - 120.dp) * phT
    val cornerDp = 60.dp * (1f - phT)
    val density = LocalDensity.current
    val scrollDp = scrollState.value / density.density
    val btnT = ((scrollDp - 140f) / 60f).coerceIn(0f, 1f)
    val hdrT = ((scrollDp - 40f) / 60f).coerceIn(0f, 1f)
    val tabsPinned = scrollDp > 300f
    val avatarContext = androidx.compose.ui.platform.LocalContext.current
    var showPhotoSheet by remember { mutableStateOf(false) }
    val sheetCtx = LocalContext.current
    var showEditInfo by remember { mutableStateOf(false) }
    var menuBio by remember { mutableStateOf(false) }
    var editField by remember { mutableStateOf("") }
    var editText by remember { mutableStateOf("") }
    var showFieldDialog by remember { mutableStateOf(false) }
    val clip = LocalClipboardManager.current
    if (showFieldDialog) {
        AlertDialog(onDismissRequest = { showFieldDialog = false },
            confirmButton = { TextButton(onClick = { onSaveField(editField, editText); showFieldDialog = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showFieldDialog = false }) { Text("Cancel") } },
            title = { Text(if (editField == "phone") "Replace number" else "Change username") },
            text = { TextField(value = editText, onValueChange = { editText = it }, singleLine = true, colors = androidx.compose.material3.TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, disabledContainerColor = Color.Transparent, focusedIndicatorColor = Color(0xFF5EB5F7), unfocusedIndicatorColor = Color(0xFF5EB5F7).copy(alpha = 0.4f), cursorColor = Color(0xFF5EB5F7), focusedTextColor = Color.White, unfocusedTextColor = Color.White)) })
    }
    var showSettings by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(showEditInfo, showSettings) { onSubScreenChanged(showEditInfo || showSettings) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { onSubScreenChanged(false) } }
    val permissionLauncher = rememberLauncherForActivityResult(RequestPermission()) { granted ->
        if (granted) showPhotoSheet = true
    }
    val avatarPicker = rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) avatarContext.contentResolver.openInputStream(uri)?.let { onSetPhoto(it) }
    }
    
    
    var photoUris by remember { mutableStateOf<List<android.net.Uri>>(emptyList()) }
    val ctx = LocalContext.current
    LaunchedEffect(Unit) {
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Images.Media._ID)
        ctx.contentResolver.query(uri, projection, null, null, "${MediaStore.Images.Media.DATE_ADDED} DESC")?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val contentUri = android.net.Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString())
                photoUris = photoUris + contentUri
            }
        }
    }
    if (showSettings) {
        ProfileSettingsScreen(
            onBack = { showSettings = false },
            onAccount = { showSettings = false; showEditInfo = true },
            avatarUrl = avatarUrl,
            displayName = displayName,
            phone = phone,
            username = username
        )
        return
    }
    if (showPhotoSheet) {
        MediaPickSheet(onDismiss = { showPhotoSheet = false }, onPick = { uri -> sheetCtx.contentResolver.openInputStream(uri)?.let { onSetPhoto(it) }; showPhotoSheet = false })
    }
    if (showEditInfo) {
        EditInfoScreen(onBack = { showEditInfo = false }, displayName = displayName, phone = phone, username = username, bioValue = bio, onSaveField = onSaveField)
        return
    }
    val tabs = listOf("Posts", "Archived Posts")

    val avatarFullUrl = when {
        avatarUrl.isNullOrEmpty() -> {
                    android.util.Log.d("MyProfile", "avatarUrl is null/empty, using default")
                    "http://2.26.71.102:8010/avatars/$username/avatar.jpg"
                }
        avatarUrl.startsWith("http") -> {
                    android.util.Log.d("MyProfile", "avatarUrl is http: $avatarUrl")
                    avatarUrl
                }
        avatarUrl.startsWith("/") -> {
                    android.util.Log.d("MyProfile", "avatarUrl is relative: $avatarUrl -> http://2.26.71.102:8010$avatarUrl")
                    "http://2.26.71.102:8010$avatarUrl"
                }
        else -> "http://2.26.71.102:8010/avatars/$username/avatar.jpg"
    }

    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxSize().background(Bg).pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                if (change.position.x < 30.dp.toPx() && dragAmount.x > 100.dp.toPx()) {
                    onBack()
                }
            }
        }
    ) {
            Box(Modifier.align(Alignment.TopCenter).zIndex(9f).statusBarsPadding().padding(top = 56.dp)) {
                AnimatedVisibility(visible = tabsPinned, enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { -it / 2 }, exit = fadeOut(tween(150))) {
            Row(
                Modifier.fillMaxWidth().background(Bg).padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, title ->
                    val active = selectedTab == idx
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (active) Accent else CardBg,
                        modifier = Modifier.clickable { selectedTab = idx }
                    ) {
                        Text(
                            title,
                            color = if (active) AccentDeep else Color(0xFFC0C7D4),
                            fontSize = 14.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                        )
                    }
                }
            }
                }
            }
        // ─── Скроллируемая часть ───
        Column(
            Modifier.fillMaxSize().nestedScroll(connection = object : NestedScrollConnection {
                var accDown = 0f
                var accUp = 0f
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (photoExpanded && available.y < -0.5f) {
                        accUp += available.y
                        if (accUp < -120f) { photoExpanded = false; accUp = 0f }
                        return available
                    }
                    if (!photoExpanded && available.y > 0.5f && scrollState.value == 0) {
                        accDown += available.y
                        accUp = 0f
                        if (accDown > 30f) { photoExpanded = true; accDown = 0f }
                        return available
                    }
                    return Offset.Zero
                }
                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    if (available.y > 0.5f && scrollState.value == 0 && !photoExpanded) {
                        accDown += available.y
                        if (accDown > 30f) { photoExpanded = true; accDown = 0f }
                    } else if (available.y < -0.5f) {
                        accDown = 0f
                        accUp += available.y
                        if (photoExpanded && accUp < -120f) { photoExpanded = false; accUp = 0f }
                    }
                    return Offset.Zero
                }
            }).verticalScroll(scrollState).navigationBarsPadding().padding(bottom = 200.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            // ─── Аватар + имя + статус ───
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(avatarFullUrl).crossfade(false).build(),
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.width(wDp).height(hDp).clip(RoundedCornerShape(cornerDp))
                )
                if (phT > 0.6f) {
                    Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99000000)))))
                    Column(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = 16.dp, bottom = 76.dp)) {
                        Text(displayName, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("online", color = Accent, fontSize = 14.sp)
                        }
                    }
                    Row(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileActionButton(icon = Icons.Filled.PhotoCamera, label = "Set Photo", bg = Color(0x991F1F1F), modifier = Modifier.weight(1f), onClick = { if (androidx.core.content.ContextCompat.checkSelfPermission(avatarContext, android.Manifest.permission.READ_MEDIA_IMAGES) == android.content.pm.PackageManager.PERMISSION_GRANTED) showPhotoSheet = true else permissionLauncher.launch(android.Manifest.permission.READ_MEDIA_IMAGES) })
                        ProfileActionButton(icon = Icons.Filled.Edit, label = "Edit Info", bg = Color(0x991F1F1F), modifier = Modifier.weight(1f), onClick = { showEditInfo = true })
                        ProfileActionButton(iconPainter = painterResource(R.drawable.ic_settings_symbols), label = "Settings", bg = Color(0x991F1F1F), modifier = Modifier.weight(1f), onClick = { showSettings = true })
                    }
                }
            }
            if (phT < 0.4f) {
                Spacer(Modifier.height(6.dp))
                Text(displayName, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("online", color = Accent, fontSize = 14.sp)
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(64.dp * (1f - btnT)).alpha(1f - btnT).clipToBounds(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileActionButton(
                        icon = Icons.Filled.PhotoCamera,
                        label = "Set Photo",
                        modifier = Modifier.weight(1f),
                        onClick = { 
                            if (androidx.core.content.ContextCompat.checkSelfPermission(
                                    avatarContext,
                                    android.Manifest.permission.READ_MEDIA_IMAGES
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                            ) {
                                showPhotoSheet = true
                            } else {
                                permissionLauncher.launch(android.Manifest.permission.READ_MEDIA_IMAGES)
                            }
                        }
                    )
                    ProfileActionButton(
                        icon = Icons.Filled.Edit,
                        label = "Edit Info",
                        modifier = Modifier.weight(1f),
                        onClick = { showEditInfo = true }
                    )
                    ProfileActionButton(
                        iconPainter = painterResource(R.drawable.ic_settings_symbols),
                        label = "Settings",
                        modifier = Modifier.weight(1f),
                        onClick = { showSettings = true }
                    )
                }
            } 

            Spacer(Modifier.height(6.dp))

            // ─── Инфо-карточка ───
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = CardBg
            ) {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp)) {
                    if (phone.isNotEmpty()) {
                        ProfileInfoRow(value = phone, label = "Mobile", editLabel = "Replace number", editIcon = Icons.Filled.SimCard, onEdit = { editField = "phone"; editText = phone; showFieldDialog = true })
                        val shownBio = bio.ifBlank { if (username.isEmpty()) "Feder dev" else "" }
                        if (shownBio.isNotBlank()) {
                            Box {
                                Column(Modifier.fillMaxWidth().clickable { menuBio = true }) {
                                    Text(shownBio, color = Color.White, fontSize = 16.sp, modifier = Modifier.padding(vertical = 2.dp))
                                    Text("Bio", color = Color(0xFF7D8B99), fontSize = 13.sp, modifier = Modifier.padding(bottom = 2.dp))
                                }
                                RowMenu(expanded = menuBio, onDismiss = { menuBio = false }) {
                                    DropdownMenuItem(text = { Text("Copy", color = Color.White) }, leadingIcon = { Icon(Icons.Filled.ContentCopy, null, tint = Color.White) }, onClick = { clip.setText(AnnotatedString(shownBio)); menuBio = false })
                                    DropdownMenuItem(text = { Text("Edit bio", color = Color.White) }, leadingIcon = { Icon(Icons.Filled.Edit, null, tint = Color.White) }, onClick = { menuBio = false; showEditInfo = true })
                                }
                            }
                        }
                    }
                    ProfileInfoRow(value = "@$username", label = "Username", editLabel = "Change username", onEdit = { editField = "username"; editText = username; showFieldDialog = true })
                }
            }

            Spacer(Modifier.height(6.dp))

            // ─── Табы Posts / Archived Posts ───
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, title ->
                    val active = selectedTab == idx
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (active) Accent else CardBg,
                        modifier = Modifier.clickable { selectedTab = idx }
                    ) {
                        Text(
                            title,
                            color = if (active) AccentDeep else Color(0xFFC0C7D4),
                            fontSize = 14.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // ─── Пустой контент ───
            Text("No posts yet…", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Text(
                "Publish photos and videos to display on\nyour profile page",
                color = TextSub,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 40.dp)
            )

            Spacer(Modifier.height(4.dp))

            // ─── Add a post ───
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Blue,
                modifier = Modifier.clickable(onClick = onAddPost),
                shadowElevation = 6.dp
            ) {
                Row(
                    Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.PhotoCamera, "Add", tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Add a post", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(6.dp))
        }

        // ─── Top bar: QR слева, More справа ───
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(androidx.compose.ui.Alignment.TopCenter)
                .zIndex(10f)
                .statusBarsPadding()
                .padding(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clickable { /* QR */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.QrCode, "QR", tint = TextMain, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.alpha(hdrT)) {
                Text(displayName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("online", color = Accent, fontSize = 12.sp)
            }
            Spacer(Modifier.weight(1f))
            var showMoreMenu by remember { mutableStateOf(false) }
            Box(
                Modifier
                    .size(40.dp)
                    .clickable { showMoreMenu = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MoreVert, "More", tint = TextMain, modifier = Modifier.size(20.dp))
            }
            if (showMoreMenu) {
                androidx.compose.ui.window.Popup(
                    alignment = Alignment.TopEnd,
                    onDismissRequest = { showMoreMenu = false },
                    properties = androidx.compose.ui.window.PopupProperties(focusable = true)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF2A2A2A),
                        shadowElevation = 8.dp,
                        modifier = Modifier.padding(top = 8.dp, end = 16.dp).width(IntrinsicSize.Max)
                    ) {
                        Column(Modifier.padding(vertical = 8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Palette, "Change profile color", tint = Color(0xFF8A919E), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("Change profile color", color = Color(0xFFE5E2E1), fontSize = 14.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AlternateEmail, "Change username", tint = Color(0xFF8A919E), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("Change username", color = Color(0xFFE5E2E1), fontSize = 14.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth().clickable { showMoreMenu = false }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Link, "Copy link to profile", tint = Color(0xFF8A919E), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("Copy link to profile", color = Color(0xFFE5E2E1), fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconPainter: androidx.compose.ui.graphics.painter.Painter? = null,
    label: String,
    modifier: Modifier = Modifier,
    bg: Color = CardBg,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bg
    ) {
        Column(
            Modifier.padding(vertical = 5.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (iconPainter != null) {
                Icon(iconPainter, label, tint = TextMain, modifier = Modifier.size(22.dp))
            } else if (icon != null) {
                Icon(icon, label, tint = TextMain, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(2.dp))
            Text(label, color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun RowMenu(expanded: Boolean, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    if (expanded) {
        androidx.compose.ui.window.Popup(
            alignment = Alignment.BottomStart,
            offset = androidx.compose.ui.unit.IntOffset(0, 4),
            onDismissRequest = onDismiss,
            properties = androidx.compose.ui.window.PopupProperties(focusable = true)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1E262E),
                shadowElevation = 12.dp,
                tonalElevation = 0.dp
            ) {
                Column(Modifier.width(240.dp).padding(vertical = 8.dp)) { content() }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(value: String, label: String, editLabel: String = "Edit", editIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Filled.Edit, onEdit: (() -> Unit)? = null) {
    var expanded by remember { mutableStateOf(false) }
    val clip = LocalClipboardManager.current
    Box {
        Column(Modifier.fillMaxWidth().clickable { expanded = true }) {
            Text(value, color = Color.White, fontSize = 16.sp, modifier = Modifier.padding(vertical = 2.dp))
            Text(label, color = Color(0xFF7D8B99), fontSize = 13.sp, modifier = Modifier.padding(bottom = 2.dp))
        }
        RowMenu(expanded = expanded, onDismiss = { expanded = false }) {
            DropdownMenuItem(text = { Text("Copy", color = Color.White) }, leadingIcon = { Icon(Icons.Filled.ContentCopy, null, tint = Color.White) }, onClick = { clip.setText(AnnotatedString(value)); expanded = false })
            if (onEdit != null) DropdownMenuItem(text = { Text(editLabel, color = Color.White) }, leadingIcon = { Icon(editIcon, null, tint = Color.White) }, onClick = { expanded = false; onEdit() })
        }
    }
}

@Composable
fun EditInfoScreen(onBack: () -> Unit = {}, displayName: String = "", phone: String = "", username: String = "", bioValue: String = "", onSaveField: (String, String) -> Unit = { _, _ -> }) {
    val card = Color(0xFF1F1F1F)
    val blue = Color(0xFF5EB5F7)
    val gray = Color(0xFF7D8B99)
    var bioDraft by remember { mutableStateOf(bioValue) }
    var showBioDialog by remember { mutableStateOf(false) }
    if (showBioDialog) {
        AlertDialog(onDismissRequest = { showBioDialog = false },
            confirmButton = { TextButton(onClick = { onSaveField("bio", bioDraft); showBioDialog = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showBioDialog = false }) { Text("Cancel") } },
            title = { Text("Bio") },
            text = { TextField(value = bioDraft, onValueChange = { if (it.length <= 70) bioDraft = it },
                colors = androidx.compose.material3.TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = blue, unfocusedIndicatorColor = blue.copy(alpha = 0.4f),
                    cursorColor = blue, focusedTextColor = Color.White, unfocusedTextColor = Color.White)) })
    }
    Column(Modifier.fillMaxSize().swipeBack { onBack() }.swipeBack { onBack() }.background(Color(0xFF131313)).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clickable { onBack() }, contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ArrowBack, "back", tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text("Account", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Spacer(Modifier.width(56.dp))
        }
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth()) {
            Text("Your Info", color = blue, fontSize = 14.sp, modifier = Modifier.padding(16.dp))
            InfoRow(Icons.Filled.Call, Color(0xFF4CAF50), phone.ifEmpty { "Add phone" }, "Tap to change phone number")
            InfoRow(Icons.Filled.AlternateEmail, Color(0xFFF5A623), "@$username", "Username")
            Row(Modifier.fillMaxWidth().clickable { bioDraft = bioValue; showBioDialog = true }.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF26A69A)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Info, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(bioValue.ifEmpty { "Add bio" }, color = Color.White, fontSize = 17.sp)
                    Text("Bio", color = gray, fontSize = 14.sp)
                }
            }
            InfoRow(Icons.Filled.Cake, Color(0xFF339DFF), "Add Birthday")
        }
        Text("Only your contacts can see your birthday.", color = gray, fontSize = 15.sp, modifier = Modifier.padding(start = 16.dp, top = 8.dp))
        
        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth()) {
            InfoRow(Icons.Filled.Campaign, Color(0xFFF5A623), "Personal channel", trailing = "Add")

        }
        Text("Add a bot to answer messages on your behalf.", color = gray, fontSize = 15.sp, modifier = Modifier.padding(start = 16.dp, top = 8.dp))
        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().clickable { /* TODO: logout */ }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Logout, null, tint = Color(0xFFE57373), modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(16.dp))
                Text("Log Out", color = Color(0xFFE57373), fontSize = 17.sp)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, iconBg: Color, title: String, subtitle: String? = null, trailing: String? = null) {
    Row(Modifier.fillMaxWidth().clickable { }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(iconBg), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 17.sp)
            if (subtitle != null) Text(subtitle, color = Color(0xFF7D8B99), fontSize = 14.sp)
        }
        if (trailing != null) Text(trailing, color = Color(0xFF5EB5F7), fontSize = 17.sp)
    }
}

@Composable
fun ProfileSettingsScreen(
    onBack: () -> Unit = {},
    onAccount: () -> Unit = {},
    avatarUrl: String? = null,
    displayName: String = "Руслан Погребняк",
    phone: String = "+7 (950) 671-58-04",
    username: String = "Pogrebnyakryu"
) {
    val card = Color(0xFF1F1F1F)
    val gray = Color(0xFF7D8B99)
    val searchVisible = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val searchQuery = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    val topPad = androidx.compose.animation.core.animateDpAsState(targetValue = if (searchVisible.value) 76.dp else 44.dp, label = "settingsTopPad")
    val q = searchQuery.value.trim().lowercase()
    fun vis(t: String, s: String) = q.isEmpty() || t.lowercase().contains(q) || s.lowercase().contains(q)
    val avatarFullUrl = when {
        avatarUrl.isNullOrEmpty() -> {
                    android.util.Log.d("MyProfile", "avatarUrl is null/empty, using default")
                    "http://2.26.71.102:8010/avatars/$username/avatar.jpg"
                }
        avatarUrl.startsWith("http") -> {
                    android.util.Log.d("MyProfile", "avatarUrl is http: $avatarUrl")
                    avatarUrl
                }
        else -> "http://2.26.71.102:8010$avatarUrl"
    }
    Box(Modifier.fillMaxSize().swipeBack { onBack() }.swipeBack { onBack() }.background(Color(0xFF131313))) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp).padding(top = topPad.value, bottom = 8.dp)) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(Modifier.size(120.dp)) {
                AsyncImage(model = avatarFullUrl, contentDescription = null, modifier = Modifier.size(120.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(displayName, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(if (phone.isBlank()) "@$username" else "$phone · @$username", color = gray, fontSize = 16.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth()) {
            if (vis("Account", "Number, Username, Bio")) SettingsRow(Icons.Filled.Person, Color(0xFF339DFF), "Account", "Number, Username, Bio", onClick = onAccount)
            if (vis("Chat Settings", "Wallpaper, Night Mode, Animations")) SettingsRow(Icons.Filled.Chat, Color(0xFFF5A623), "Chat Settings", "Wallpaper, Night Mode, Animations")
            if (vis("Privacy & Security", "Last Seen, Devices, Passkeys")) SettingsRow(Icons.Filled.VpnKey, Color(0xFF4CAF50), "Privacy & Security", "Last Seen, Devices, Passkeys")
            if (vis("Notifications", "Sounds, Calls, Badges")) SettingsRow(Icons.Filled.VolumeUp, Color(0xFFE5545F), "Notifications", "Sounds, Calls, Badges")
            if (vis("Data and Storage", "Media download settings")) SettingsRow(Icons.Filled.PieChart, Color(0xFF5B8EF7), "Data and Storage", "Media download settings")
            if (vis("Chat Folders", "Sort chats into folders")) SettingsRow(Icons.Filled.Folder, Color(0xFF339DFF), "Chat Folders", "Sort chats into folders")
            if (vis("Devices", "Manage connected devices")) SettingsRow(Icons.Filled.Laptop, Color(0xFF2BB3C9), "Devices", "Manage connected devices")
            if (vis("Power Saving", "Reduce power usage on low charge")) SettingsRow(Icons.Filled.BatteryStd, Color(0xFFF5872B), "Power Saving", "Reduce power usage on low charge")
            if (vis("Language", "English")) SettingsRow(Icons.Filled.Language, Color(0xFF9C5FD4), "Language", "English")
        }
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth()) {
            if (vis("Night Mode", "System default")) SettingsRow(Icons.Filled.DarkMode, Color(0xFF7C4DFF), "Night Mode", "System default")
            if (vis("Invite Friends", "Share Feder with others")) SettingsRow(Icons.Filled.PersonAdd, Color(0xFF9C5FD4), "Invite Friends", "Share Feder with others")
        }
        Spacer(Modifier.height(24.dp))
        }
        Row(Modifier.fillMaxWidth().align(Alignment.TopCenter).zIndex(10f).statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (searchVisible.value) {
                Box(Modifier.size(40.dp).clickable { searchVisible.value = false; searchQuery.value = "" }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ArrowBack, "back", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f).clip(RoundedCornerShape(24.dp)).background(Color(0xFF1F1F1F)).padding(horizontal = 16.dp, vertical = 8.dp)) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = searchQuery.value,
                        onValueChange = { searchQuery.value = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 16.sp),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF339DFF)),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { inner ->
                            Box {
                                if (searchQuery.value.isEmpty()) Text("Search settings...", color = Color(0xFF6B7280), fontSize = 16.sp)
                                inner()
                            }
                        }
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(40.dp).clickable { searchVisible.value = false; searchQuery.value = "" }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Search, "search", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            } else {
                Box(Modifier.size(40.dp).clickable { onBack() }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ArrowBack, "back", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Search, "search", tint = Color.White, modifier = Modifier.size(24.dp).clickable { searchVisible.value = true })
                    Spacer(Modifier.width(16.dp))
                    Icon(Icons.Filled.MoreVert, "menu", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, iconBg: Color, title: String, subtitle: String, onClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(iconBg), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(title, color = Color.White, fontSize = 18.sp)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = Color(0xFF7D8B99), fontSize = 14.sp)
        }
    }
}

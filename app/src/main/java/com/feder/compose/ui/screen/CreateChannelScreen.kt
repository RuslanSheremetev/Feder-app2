package com.feder.compose.ui.screen

import coil.compose.AsyncImage
import com.feder.compose.ui.components.MediaPickSheet
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateChannelScreen(onBack: () -> Unit, onNext: (name: String, isPrivate: Boolean) -> Unit) {
    var avatarUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var showAvatarSheet by remember { mutableStateOf(false) }
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) avatarUri = uri }
        if (showAvatarSheet) {
        MediaPickSheet(onDismiss = { showAvatarSheet = false }, onPick = { uri -> avatarUri = uri; showAvatarSheet = false })
    } (showAvatarSheet) {
        ModalBottomSheet(onDismissRequest = { showAvatarSheet = false }, containerColor = Color(0xFF1C1B1B)) {
            Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Row(Modifier.fillMaxWidth().clickable { pickAvatar.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)); showAvatarSheet = false }.padding(horizontal = 24.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PhotoLibrary, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Text("Choose from gallery", color = Color.White, fontSize = 16.sp)
                }
                if (avatarUri != null) {
                    Row(Modifier.fillMaxWidth().clickable { avatarUri = null; showAvatarSheet = false }.padding(horizontal = 24.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Delete, null, tint = Color(0xFFE57373), modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(16.dp))
                        Text("Remove photo", color = Color(0xFFE57373), fontSize = 16.sp)
                    }
                }
            }
        }
    }

    var name by remember { mutableStateOf("") }
    var isPrivate by remember { mutableStateOf(true) }
    var joinReq by remember { mutableStateOf(false) }
    val link = remember { "https://max.ru/join/" + (100000..999999).random() }
    val ctx = LocalContext.current
    val bg = MaterialTheme.colorScheme.background
    val card = Color(0xFF2A2A2A)
    val sub = Color(0xFF8A949E)
    val blue = Color(0xFF339DFF)
    Column(Modifier.fillMaxSize().background(bg)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onSurface) }
            Text("New Channel", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            IconButton(onClick = { if (name.isNotBlank()) onNext(name, isPrivate) }, enabled = name.isNotBlank()) {
                Icon(Icons.Filled.Check, "Continue", tint = if (name.isNotBlank()) blue else sub)
            }
        }
        Spacer(Modifier.height(12.dp))
        Surface(Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(16.dp), color = card) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                    modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFF339DFF)).clickable { showAvatarSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarUri != null) {
                        AsyncImage(model = avatarUri, contentDescription = "avatar", modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                    } else {
                        Icon(Icons.Filled.PhotoCamera, "avatar", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    BasicTextField(value = name, onValueChange = { name = it }, singleLine = true,
                        textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp),
                        cursorBrush = SolidColor(blue),
                        decorationBox = { inner ->
                            Box {
                                if (name.isEmpty()) Text("Channel name", color = sub, fontSize = 18.sp)
                                inner()
                            }
                        })
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(blue))
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("CHANNEL TYPE", fontSize = 12.sp, letterSpacing = 1.5.sp, color = sub, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(8.dp))
        Surface(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { isPrivate = true }, shape = RoundedCornerShape(16.dp), color = card) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Private", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Channel is accessible only via link", fontSize = 13.sp, color = sub)
                }
                Icon(Icons.Filled.CheckCircle, "Private", tint = if (isPrivate) blue else Color(0xFF353534), modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Surface(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { isPrivate = false }, shape = RoundedCornerShape(16.dp), color = card) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Public", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Channel can be found in search", fontSize = 13.sp, color = sub)
                }
                Icon(Icons.Filled.CheckCircle, "Public", tint = if (!isPrivate) blue else Color(0xFF353534), modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("INVITE LINK", fontSize = 12.sp, letterSpacing = 1.5.sp, color = sub, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(8.dp))
        Surface(Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(16.dp), color = card) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(link, color = blue, fontSize = 15.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    val cm = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("link", link))
                }) { Icon(Icons.Filled.ContentCopy, "Copy", tint = sub) }
            }
        }
        Spacer(Modifier.height(12.dp))
        Surface(Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(16.dp), color = card) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Join Requests", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Subscriptions require approval", fontSize = 13.sp, color = sub)
                }
                Switch(checked = joinReq, onCheckedChange = { joinReq = it }, colors = SwitchDefaults.colors(checkedTrackColor = blue, checkedThumbColor = Color.White, uncheckedTrackColor = Color(0xFF333333), uncheckedThumbColor = sub, uncheckedBorderColor = Color.Transparent))
            }
        }
    }
}

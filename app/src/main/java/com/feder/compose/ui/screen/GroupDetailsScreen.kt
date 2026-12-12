package com.feder.compose.ui.screen

import androidx.compose.material.icons.filled.*
import com.feder.compose.ui.components.MediaPickSheet
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.feder.compose.ChatItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailsScreen(
    members: List<ChatItem>,
    myUsername: String = "demo",
    onBack: () -> Unit,
    onCreate: (name: String, members: List<String>, avatarUri: android.net.Uri?) -> Unit
) {
    var gType by remember { mutableStateOf("Private") }
    var gHistory by remember { mutableStateOf("Visible") }
    var gTopics by remember { mutableStateOf(false) }
    var gReactions by remember { mutableStateOf("All") }
    var gWelcome by remember { mutableStateOf(false) }
    var gPerms by remember { mutableStateOf(5) }

    var groupName by remember { mutableStateOf("") }
    val ctx = LocalContext.current
    val canCreate = groupName.isNotBlank()

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        var avatarUri by remember { mutableStateOf<android.net.Uri?>(null) }
        var showAvatarSheet by remember { mutableStateOf(false) }
        val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) avatarUri = uri }
                if (showAvatarSheet) {
            MediaPickSheet(onDismiss = { showAvatarSheet = false }, onPick = { uri -> avatarUri = uri; showAvatarSheet = false })
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Шапка
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onSurface)
                }
                Text("New Group", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                IconButton(
                    onClick = { if (canCreate) onCreate(groupName, members.map { it.username }, avatarUri) },
                    enabled = canCreate
                ) {
                    Icon(Icons.Filled.Check, "create",
                        tint = if (canCreate) Color(0xFF339DFF) else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(24.dp))
                }
            }

            // Аватарка + поле имени
            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2A2A2A))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Аватарка-заглушка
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
                    // Поле имени
                    Box(modifier = Modifier.weight(1f)) {
                        if (groupName.isEmpty()) {
                            Text("Group name", color = Color(0xFF8A919E), fontSize = 16.sp, modifier = Modifier.padding(vertical = 12.dp))
                        }
                        BasicTextField(
                            value = groupName,
                            onValueChange = { groupName = it },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 16.sp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            decorationBox = { innerTextField ->
                                Column {
                                    innerTextField()
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF339DFF).copy(alpha = 0.5f)))
                                }
                            }
                        )
                    }
                }
            }

            // Auto-Delete Messages
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2A2A2A))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.Check, "auto-delete", tint = Color(0xFF8A919E), modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Text("Auto-Delete Messages", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Text("Off", color = Color(0xFF339DFF), fontSize = 16.sp)
                }
            }
        Spacer(Modifier.height(12.dp))
        Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFF1F1F1F), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Column(Modifier.padding(vertical = 8.dp)) {
                NewGroupSettingRow(Icons.Filled.Group, "Group Type", gType) { gType = if (gType == "Private") "Public" else "Private" }
                NewGroupSettingRow(Icons.Filled.Chat, "Chat History", gHistory) { gHistory = if (gHistory == "Visible") "Hidden" else "Visible" }
                Row(Modifier.fillMaxWidth().clickable { gTopics = !gTopics }.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.FormatListBulleted, null, tint = Color(0xFF5EB5F7), modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Text("Topics", color = Color.White, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    androidx.compose.material3.Switch(checked = gTopics, onCheckedChange = { gTopics = it })
                }
                NewGroupSettingRow(Icons.Filled.FavoriteBorder, "Reactions", gReactions) { gReactions = when (gReactions) { "All" -> "Some"; "Some" -> "None"; else -> "All" } }
                NewGroupSettingRow(Icons.Filled.WavingHand, "Welcome Message", if (gWelcome) "On" else "Off") { gWelcome = !gWelcome }
                NewGroupSettingRow(Icons.Filled.VpnKey, "Permissions", "$gPerms/7") { gPerms = if (gPerms == 5) 7 else 5 }
            }
        }

            Text("Automatically delete messages in this group for everyone after a period of time.",
                color = Color(0xFF8A919E), fontSize = 13.sp, modifier = Modifier.padding(horizontal = 32.dp, vertical = 4.dp))

            // Список участников
            Text("${members.size} member${if (members.size != 1) "s" else ""}",
                color = Color(0xFF339DFF), fontSize = 14.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp))

            LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                items(members) { c ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val avatar = c.avatarUrl
                        if (avatar != null && avatar.isNotEmpty()) {
                            val url = if (avatar.startsWith("http")) avatar else "http://2.26.71.102:8010$avatar"
                            AsyncImage(
                                model = ImageRequest.Builder(ctx).data(url).crossfade(false).build(),
                                contentDescription = c.name,
                                modifier = Modifier.size(56.dp).clip(CircleShape),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        } else {
                            Box(Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center) {
                                Text(c.name.firstOrNull()?.uppercase() ?: "?",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold, fontSize = 22.sp)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(c.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            Text(c.lastMessage?.ifEmpty { null } ?: if (c.online) "online" else "offline",
                            fontSize = 14.sp, color = Color(0xFF8A919E), maxLines = 1)
                        }
                    }
                }
            }
        }

    }
}

@Composable
private fun NewGroupSettingRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color(0xFF5EB5F7), modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = Color.White, fontSize = 17.sp, modifier = Modifier.weight(1f))
        Text(value, color = Color(0xFF5EB5F7), fontSize = 17.sp)
    }
}

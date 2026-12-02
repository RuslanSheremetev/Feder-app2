package com.feder.compose.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.feder.compose.ChatItem

@Composable
fun GroupDetailsScreen(
    members: List<ChatItem>,
    myUsername: String = "demo",
    onBack: () -> Unit,
    onCreate: (name: String, members: List<String>) -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    val ctx = LocalContext.current
    val canCreate = groupName.isNotBlank()

    // Автоподстановка имени группы из участников
    LaunchedEffect(members) {
        if (groupName.isBlank() && members.isNotEmpty()) {
            val names = members.take(3).map { it.name }
            groupName = names.joinToString(", ")
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Шапка
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onSurface)
                }
                Text("New Group", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            }

            // Аватарка + поле имени
            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C2333))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Аватарка-заглушка
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFF339DFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.PhotoCamera, "avatar", tint = Color.White, modifier = Modifier.size(32.dp))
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
                            modifier = Modifier.fillMaxWidth(),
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
                    .background(Color(0xFF1C2333))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.Timer, "auto-delete", tint = Color(0xFF8A919E), modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Text("Auto-Delete Messages", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Text("Off", color = Color(0xFF339DFF), fontSize = 16.sp)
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
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val avatar = c.avatarUrl
                        if (avatar != null && avatar.isNotEmpty()) {
                            val url = if (avatar.startsWith("http")) avatar else "http://2.26.71.102:8010$avatar"
                            AsyncImage(
                                model = ImageRequest.Builder(ctx).data(url).crossfade(false).build(),
                                contentDescription = c.name,
                                modifier = Modifier.size(44.dp).clip(CircleShape),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        } else {
                            Box(Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center) {
                                Text(c.name.firstOrNull()?.uppercase() ?: "?",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(c.name, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White)
                            Text("bot", fontSize = 13.sp, color = Color(0xFF8A919E))
                        }
                    }
                }
            }
        }

        // FAB ✓
        FloatingActionButton(
            onClick = { if (canCreate) onCreate(groupName, members.map { it.username }) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = Color(0xFF339DFF)
        ) {
            Icon(Icons.Filled.Check, "create", tint = Color.White, modifier = Modifier.size(24.dp))
        }
    }
}

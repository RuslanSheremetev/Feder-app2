package com.feder.compose.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.feder.compose.ChatItem

@Composable
fun NewGroupScreen(
    contacts: List<ChatItem>,
    myUsername: String = "demo",
    onBack: () -> Unit,
    onContinue: (members: List<ChatItem>) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val selected = remember { mutableStateListOf<String>() }
    val canContinue = selected.isNotEmpty()
    val ctx = LocalContext.current
    val filteredContacts = contacts.filter { searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onSurface)
            }
            Text("New Group", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            IconButton(onClick = { if (canContinue) onContinue(contacts.filter { it.username in selected }) },
                enabled = canContinue) {
                Icon(Icons.Filled.Check, "Continue",
                    tint = if (canContinue) Color(0xFF339DFF) else Color(0xFF8A919E))
            }
        }

        // Поиск - как на главном экране
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 8.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF2A2A2A)
        ) {
            Row(
                modifier = Modifier.height(40.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Search, "search", tint = Color(0xFF8C919A), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFFE5E2E1), fontSize = 14.sp),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF339DFF)),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box {
                            if (searchQuery.isEmpty()) {
                                Text("Search chats...", color = Color(0xFF8C919A), fontSize = 14.sp)
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1C2333))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Search, "search", tint = Color(0xFF8A919E), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 16.sp),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF339DFF)),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box {
                            if (searchQuery.isEmpty()) {
                                Text("Search chats...", color = Color(0xFF8A919E), fontSize = 16.sp)
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }

        // Чипы выбранных
        if (selected.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                contacts.filter { it.username in selected }.forEach { c ->
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFF2A2A2A))
                            .clickable { selected.remove(c.username) }.padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = ImageRequest.Builder(ctx).data(
                                    if (c.avatarUrl != null && c.avatarUrl.isNotEmpty()) {
                                        if (c.avatarUrl.startsWith("http")) c.avatarUrl else "http://2.26.71.102:8010${c.avatarUrl}"
                                    } else null
                                ).crossfade(false).build(),
                                contentDescription = c.name,
                                modifier = Modifier.size(24.dp).clip(CircleShape),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(c.name, color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filteredContacts, key = { it.username }) { c ->
                val isChecked = selected.contains(c.username)
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable { if (isChecked) selected.remove(c.username) else selected.add(c.username) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val avatar = c.avatarUrl
                    Box {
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
                        if (isChecked) {
                            Box(
                                modifier = Modifier.size(18.dp).align(Alignment.BottomEnd).clip(CircleShape).background(Color(0xFF339DFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Check, "selected", tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.name, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        Text(if (c.online) "online" else "last seen recently",
                            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

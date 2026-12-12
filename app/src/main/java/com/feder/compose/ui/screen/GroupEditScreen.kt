package com.feder.compose.ui.screen

import androidx.compose.material.icons.outlined.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupEditScreen(
    groupName: String,
    myUsername: String,
    token: String,
    onBack: () -> Unit,
    onSaved: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    // Состояния
    var editName by remember { mutableStateOf(groupName.removePrefix("channel:").removePrefix("group:")) }
    var description by remember { mutableStateOf("") }
    var avatarUrl by remember { mutableStateOf<String?>(null) }
    var groupType by remember { mutableStateOf("private") }
    var chatHistory by remember { mutableStateOf("visible") }
    var topicsEnabled by remember { mutableStateOf(false) }
    var reactions by remember { mutableStateOf("all") }
    var welcomeMessage by remember { mutableStateOf("") }
    var permissions by remember { mutableStateOf(mutableMapOf(
        "send_messages" to true,
        "send_media" to true,
        "send_polls" to true,
        "add_members" to true,
        "pin_messages" to false,
        "change_info" to false,
        "invite_users" to true
    )) }
    var members by remember { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }

    // Загрузка данных
    LaunchedEffect(groupName) {
        scope.launch {
            try {
                val enc = java.net.URLEncoder.encode(groupName, "UTF-8")
                
                // GET settings
                val settingsReq = Request.Builder()
                    .url("http://2.26.71.102:8004/api/group/settings?name=$enc")
                    .addHeader("Authorization", "Bearer $token")
                    .build()
                val settingsResp = withContext(Dispatchers.IO) {
                    OkHttpClient().newCall(settingsReq).execute()
                }
                val settingsJson = JSONObject(settingsResp.body?.string() ?: "{}")
                
                groupType = settingsJson.optString("group_type", "private")
                chatHistory = settingsJson.optString("chat_history", "visible")
                topicsEnabled = settingsJson.optString("topics_enabled", "false") == "true"
                reactions = settingsJson.optString("reactions", "all")
                welcomeMessage = settingsJson.optString("welcome_message", "")
                
                val permStr = settingsJson.optString("permissions", "")
                if (permStr.isNotEmpty()) {
                    try {
                        val permJson = JSONObject(permStr)
                        permJson.keys().forEach { key ->
                            permissions[key] = permJson.optBoolean(key, true)
                        }
                    } catch (e: Exception) {}
                }

                // GET info (для avatar и members)
                val infoReq = Request.Builder()
                    .url("http://2.26.71.102:8004/api/group/info?name=$enc")
                    .addHeader("Authorization", "Bearer $token")
                    .build()
                val infoResp = withContext(Dispatchers.IO) {
                    OkHttpClient().newCall(infoReq).execute()
                }
                val infoJson = JSONObject(infoResp.body?.string() ?: "{}")
                val av = infoJson.optString("avatar_url", "").ifEmpty { null }
                avatarUrl = av
                description = infoJson.optString("description", "")
                
                val arr = infoJson.optJSONArray("members")
                if (arr != null) {
                    val list = mutableListOf<String>()
                    for (i in 0 until arr.length()) list.add(arr.getString(i))
                    members = list
                }
            } catch (e: Exception) {
                android.util.Log.e("GroupEdit", "load: ${e.message}")
            } finally {
                loading = false
            }
        }
    }

    if (loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Text("Edit", color = Color.White, fontWeight = FontWeight.SemiBold) } },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            saving = true
                            scope.launch {
                                try {
                                    val enc = java.net.URLEncoder.encode(groupName, "UTF-8")
                                    
                                    // POST settings
                                    val settingsJson = JSONObject().apply {
                                        put("user", myUsername)
                                        put("group_type", groupType)
                                        put("chat_history", chatHistory)
                                        put("topics_enabled", topicsEnabled)
                                        put("reactions", reactions)
                                        put("welcome_message", welcomeMessage)
                                        put("permissions", JSONObject(permissions).toString())
                                    }
                                    val settingsReq = Request.Builder()
                                        .url("http://2.26.71.102:8004/api/group/settings?name=$enc")
                                        .addHeader("Authorization", "Bearer $token")
                                        .post(settingsJson.toString().toRequestBody("application/json".toMediaType()))
                                        .build()
                                    withContext(Dispatchers.IO) {
                                        OkHttpClient().newCall(settingsReq).execute()
                                    }

                                    // POST description (если изменилось)
                                    if (description.isNotEmpty()) {
                                        val descJson = JSONObject().apply {
                                            put("name", groupName)
                                            put("user", myUsername)
                                            put("description", description)
                                        }
                                        val descReq = Request.Builder()
                                            .url("http://2.26.71.102:8004/api/group/set_description")
                                            .addHeader("Authorization", "Bearer $token")
                                            .post(descJson.toString().toRequestBody("application/json".toMediaType()))
                                            .build()
                                        withContext(Dispatchers.IO) {
                                            OkHttpClient().newCall(descReq).execute()
                                        }
                                    }

                                    // POST rename (если имя изменилось)
                                    val displayName = groupName.removePrefix("channel:").removePrefix("group:")
                                    if (editName != displayName) {
                                        val renameJson = JSONObject().apply {
                                            put("name", groupName)
                                            put("new_name", editName)
                                            put("user", myUsername)
                                        }
                                        val renameReq = Request.Builder()
                                            .url("http://2.26.71.102:8004/api/group/rename")
                                            .addHeader("Authorization", "Bearer $token")
                                            .post(renameJson.toString().toRequestBody("application/json".toMediaType()))
                                            .build()
                                        withContext(Dispatchers.IO) {
                                            OkHttpClient().newCall(renameReq).execute()
                                        }
                                    }

                                    onSaved()
                                } catch (e: Exception) {
                                    android.util.Log.e("GroupEdit", "save: ${e.message}")
                                } finally {
                                    saving = false
                                }
                            }
                        },
                        enabled = !saving
                    ) {
                        if (saving) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFF339DFF))
                        } else {
                            Text("Save", color = Color(0xFF339DFF), fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D0D0D))
            )
        },
        containerColor = Color(0xFF0D0D0D)
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Секция 1: Аватар + Имя + Description
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Аватар слева
                            Box(
                                modifier = Modifier.size(80.dp).clip(CircleShape).background(Color(0xFF339DFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!avatarUrl.isNullOrEmpty()) {
                                    val fullUrl = if (avatarUrl!!.startsWith("http")) avatarUrl!!
                                                  else "http://2.26.71.102:8010$avatarUrl"
                                    AsyncImage(
                                        model = ImageRequest.Builder(ctx).data(fullUrl).crossfade(false).build(),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        editName.take(1).uppercase(),
                                        color = Color.White,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.width(16.dp))
                            // Name + Description справа
                            Column(modifier = Modifier.weight(1f)) {
                                // Имя
                                TextField(value = editName, onValueChange = { editName = it }, label = { Text("Name", color = Color.Gray) }, modifier = Modifier.fillMaxWidth(), colors = androidx.compose.material3.TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, disabledContainerColor = Color.Transparent, focusedIndicatorColor = Color(0xFF5EB5F7), unfocusedIndicatorColor = Color(0xFF5EB5F7).copy(alpha = 0.4f), cursorColor = Color(0xFF5EB5F7), focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                                Spacer(Modifier.height(8.dp))
                                // Description
                                TextField(value = description, onValueChange = { description = it }, label = { Text("Description (optional)", color = Color.Gray) }, modifier = Modifier.fillMaxWidth().height(100.dp), maxLines = 4, colors = androidx.compose.material3.TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, disabledContainerColor = Color.Transparent, focusedIndicatorColor = Color(0xFF5EB5F7), unfocusedIndicatorColor = Color(0xFF5EB5F7).copy(alpha = 0.4f), cursorColor = Color(0xFF5EB5F7), focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                            }
                        }
                    }
                }
            }

            // Секция 2: Group Type, Chat History, Topics
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        // Group Type
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                groupType = if (groupType == "private") "public" else "private"
                            }.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.People, contentDescription = null, tint = Color(0xFF7D8B99), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(16.dp))
                            Text("Group Type", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text(
                                groupType.replaceFirstChar { it.uppercase() },
                                color = Color(0xFF339DFF),
                                fontSize = 16.sp
                            )
                        }
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        // Chat History
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                chatHistory = if (chatHistory == "visible") "hidden" else "visible"
                            }.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Chat, contentDescription = null, tint = Color(0xFF7D8B99), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(16.dp))
                            Text("Chat History", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text(
                                chatHistory.replaceFirstChar { it.uppercase() },
                                color = Color(0xFF339DFF),
                                fontSize = 16.sp
                            )
                        }
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        // Topics
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.FormatListBulleted, contentDescription = null, tint = Color(0xFF7D8B99), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(16.dp))
                            Text("Topics", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Switch(
                                checked = topicsEnabled,
                                onCheckedChange = { topicsEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF339DFF))
                            )
                        }
                    }
                }
            }

            // Секция 3: Reactions, Welcome, Permissions
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        // Reactions
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                reactions = if (reactions == "all") "none" else "all"
                            }.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = Color(0xFF7D8B99), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(16.dp))
                            Text("Reactions", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text(
                                reactions.replaceFirstChar { it.uppercase() },
                                color = Color(0xFF339DFF),
                                fontSize = 16.sp
                            )
                        }
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        // Welcome Message
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                welcomeMessage = if (welcomeMessage.isEmpty()) "Welcome!" else ""
                            }.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.WavingHand, contentDescription = null, tint = Color(0xFF7D8B99), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(16.dp))
                            Text("Welcome Message", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text(
                                if (welcomeMessage.isEmpty()) "Off" else "On",
                                color = Color(0xFF339DFF),
                                fontSize = 16.sp
                            )
                        }
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        // Permissions (счётчик)
                        val enabledCount = permissions.values.count { it }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Key, contentDescription = null, tint = Color(0xFF7D8B99), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(16.dp))
                            Text("Permissions", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text(
                                "$enabledCount/${permissions.size}",
                                color = Color(0xFF339DFF),
                                fontSize = 16.sp
                            )
                        }
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        // Invite Links
                        Row(modifier = Modifier.fillMaxWidth().clickable { }.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Link, contentDescription = null, tint = Color(0xFF7D8B99), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(16.dp))
                            Text("Invite Links", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text("1", color = Color(0xFF339DFF), fontSize = 16.sp)
                        }
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        // Administrators
                        Row(modifier = Modifier.fillMaxWidth().clickable { }.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Shield, contentDescription = null, tint = Color(0xFF7D8B99), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(16.dp))
                            Text("Administrators", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text("1", color = Color(0xFF339DFF), fontSize = 16.sp)
                        }
                        HorizontalDivider(color = Color(0xFF2A3441), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        // Members
                        Row(modifier = Modifier.fillMaxWidth().clickable { }.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.People, contentDescription = null, tint = Color(0xFF7D8B99), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(16.dp))
                            Text("Members", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text("${members.size}", color = Color(0xFF339DFF), fontSize = 16.sp)
                        }

                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().clickable { }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.People, contentDescription = null, tint = Color(0xFF7D8B99), modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(16.dp))
                        Text("Add Group to a Community", color = Color(0xFF339DFF), fontSize = 16.sp)
                    }
                }
            }
            item {
                Text("Make your group part of a community with multiple related chats.", color = Color(0xFF7D8B99), fontSize = 14.sp, modifier = Modifier.padding(horizontal = 4.dp))
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().clickable { }.padding(16.dp)) {
                        Text("Delete and leave group", color = Color(0xFFE57373), fontSize = 16.sp)
                    }
                }
            }

        }
    }
}

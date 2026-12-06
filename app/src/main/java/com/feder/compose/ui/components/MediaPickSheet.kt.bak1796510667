package com.feder.compose.ui.components

import android.net.Uri
import android.provider.MediaStore
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaPickSheet(onDismiss: () -> Unit, onPick: (Uri) -> Unit) {
    val ctx = LocalContext.current
    val photos = remember { mutableStateListOf<Uri>() }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val proj = arrayOf(MediaStore.Images.Media._ID)
                val sort = MediaStore.Images.Media.DATE_ADDED + " DESC"
                ctx.contentResolver.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null, sort)?.use { cur ->
                    val idc = cur.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                    while (cur.moveToNext() && photos.size < 60) {
                        val u = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cur.getLong(idc).toString())
                        withContext(Dispatchers.Main) { photos.add(u) }
                    }
                }
            } catch (_: Exception) {}
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color(0xFF1C1B1B)) {
        Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().height(340.dp).padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(photos.toList(), key = { it.toString() }) { uri ->
                    AsyncImage(
                        model = uri, contentDescription = null,
                        modifier = Modifier.aspectRatio(1f).clip(RoundedCornerShape(8.dp)).clickable { onPick(uri) },
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(50.dp)).background(Color(0xFF2A2A2A)).padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF3D4654)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Image, null, tint = Color(0xFFA1C9FF), modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.height(4.dp)); Text("Gallery", color = Color(0xFFA1C9FF), fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Description, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(4.dp)); Text("File", color = Color.White, fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.LocationOn, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(4.dp)); Text("Location", color = Color.White, fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(4.dp)); Text("Contact", color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}

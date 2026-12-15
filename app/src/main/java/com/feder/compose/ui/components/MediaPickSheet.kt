package com.feder.compose.ui.components

import android.net.Uri
import android.provider.MediaStore
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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
    var full by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color(0xFF1C1B1B), dragHandle = {}, contentWindowInsets = { WindowInsets(0, 0, 0, 0) }) {
        Box(Modifier.fillMaxWidth()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = if (full) Modifier.fillMaxWidth().fillMaxHeight() else Modifier.fillMaxWidth().height(340.dp),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                items(photos.toList(), key = { it.toString() }) { uri ->
                    AsyncImage(
                        model = uri, contentDescription = null,
                        modifier = Modifier.aspectRatio(1f).clickable { android.util.Log.d("MediaPick", "Photo picked: $uri"); onPick(uri) },
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF6B6B6B))
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dy ->
                            if (dy < -6) full = true else if (dy > 6) full = false
                        }
                    }
                    .clickable { full = !full }
            )
        }
    }
}

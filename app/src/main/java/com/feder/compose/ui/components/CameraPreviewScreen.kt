package com.feder.compose.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat

@Composable
fun CameraPreviewScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mode = remember { mutableStateOf("Photo") }
    val flash = remember { mutableStateOf(false) }
    val grid = remember { mutableStateOf(false) }
    val hasPerm = remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPerm.value = it }
    LaunchedEffect(Unit) { if (!hasPerm.value) launcher.launch(Manifest.permission.CAMERA) }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (hasPerm.value) {
            AndroidView(factory = { ctx ->
                val pv = PreviewView(ctx)
                val fut = ProcessCameraProvider.getInstance(ctx)
                fut.addListener({
                    try {
                        val provider = fut.get()
                        val preview = Preview.Builder().build()
                        preview.setSurfaceProvider(pv.surfaceProvider)
                        provider.unbindAll()
                        provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview)
                    } catch (_: Exception) {}
                }, ContextCompat.getMainExecutor(ctx))
                pv
            }, modifier = Modifier.fillMaxSize())
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Allow camera access to preview", color = Color.White, fontSize = 15.sp) }
        }
        if (grid.value) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Color.White.copy(alpha = 0.25f)
                val w = size.width / 3f; val h = size.height / 3f
                for (i in 1..2) {
                    drawLine(c, Offset(w * i, 0f), Offset(w * i, size.height), strokeWidth = 1f)
                    drawLine(c, Offset(0f, h * i), Offset(size.width, h * i), strokeWidth = 1f)
                }
            }
        }
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Filled.ArrowBack, contentDescription = "back", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { flash.value = !flash.value }) { Icon(if (flash.value) Icons.Filled.FlashOn else Icons.Filled.FlashOff, contentDescription = "flash", tint = Color.White) }
            IconButton(onClick = { grid.value = !grid.value }) { Icon(Icons.Filled.GridOn, contentDescription = "grid", tint = Color.White) }
        }
        Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(74.dp).clip(CircleShape).background(Color.White).clickable { /* capture intentionally not implemented yet */ })
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf("Photo", "Video").forEach { m ->
                    val sel = mode.value == m
                    Box(Modifier.clip(RoundedCornerShape(50)).background(if (sel) Color(0xFF2E2E2E) else Color.Transparent).clickable { mode.value = m }.padding(horizontal = 20.dp, vertical = 9.dp)) {
                        Text(m, color = if (sel) Color.White else Color(0xFF9AA0A6), fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

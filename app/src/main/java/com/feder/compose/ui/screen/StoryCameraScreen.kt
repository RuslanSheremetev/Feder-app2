package com.feder.compose.ui.screen

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager

@Composable
fun StoryCameraScreen(onBack: () -> Unit, onOpenGallery: () -> Unit) {
    val context = LocalContext.current
    var hasCam by remember { mutableStateOf(false) }
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCam = granted
        android.util.Log.d("StoryCamera", "permission result: $granted")
    }
    LaunchedEffect(Unit) {
        val already = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        android.util.Log.d("StoryCamera", "already has camera: $already")
        hasCam = already
        if (!already) {
            perm.launch(Manifest.permission.CAMERA)
        }
    }
    var mode by remember { mutableStateOf("Photo") }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCam) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PreviewView(ctx).also { view ->
                        val exec = ContextCompat.getMainExecutor(ctx)
                        ProcessCameraProvider.getInstance(ctx).addListener({
                            try {
                                val provider = ProcessCameraProvider.getInstance(ctx).get()
                                val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                                provider.unbindAll()
                                provider.bindToLifecycle(
                                    ctx as androidx.lifecycle.LifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview
                                )
                            } catch (_: Exception) {}
                        }, exec)
                    }
                }
            )
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Camera permission required", color = Color.White, fontSize = 15.sp)
            }
        }

        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.ArrowBack, "back", tint = Color.White,
                modifier = Modifier.size(28.dp).clickable { onBack() })
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Icon(Icons.Filled.FlashOff, "flash", tint = Color.White, modifier = Modifier.size(26.dp))
                Icon(Icons.Filled.GridOn, "grid", tint = Color.White, modifier = Modifier.size(26.dp))
            }
        }

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color.Transparent)
            ) {
                Box(
                    Modifier
                        .size(70.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(Color.Transparent)
                        .border(4.dp, Color.White, CircleShape)
                ) {
                    Box(
                        Modifier
                            .size(62.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x99000000))
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
            listOf("Photo", "Video", "Gallery").forEach { m ->
                val sel = m != "Gallery" && mode == m
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (sel) Color(0xFF2A2A2A) else Color.Transparent)
                        .clickable {
                            if (m == "Gallery") onOpenGallery() else mode = m
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(m, color = if (sel) Color.White else Color(0xFF9A9A9A), fontSize = 14.sp)
                }
            }
        }
    }
}

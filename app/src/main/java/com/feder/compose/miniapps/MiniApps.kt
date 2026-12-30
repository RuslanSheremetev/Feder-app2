package com.feder.compose.miniapps

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

private const val BASE = "http://2.26.71.102:8002"

data class MiniApp(val slug: String, val name: String, val url: String)

private fun buildShim(initData: String): String {
    val q = JSONObject.quote(initData)
    return "(function(){" +
        "var initData=" + q + ";" +
        "var p=new URLSearchParams(initData);" +
        "var u=null;try{u=JSON.parse(p.get('user')||'null');}catch(e){}" +
        "function noop(){}" +
        "var mb={setText:function(){return mb;},show:noop,hide:noop,onClick:noop,offClick:noop,enable:noop,disable:noop};" +
        "var bb={show:noop,hide:noop,onClick:noop,offClick:noop};" +
        "window.Telegram=window.Telegram||{};" +
        "window.Telegram.WebApp={initData:initData,initDataUnsafe:{user:u,auth_date:p.get('auth_date')},version:'6.0',platform:'android',colorScheme:'dark'," +
        "themeParams:{bg_color:'#0f1620',text_color:'#ffffff',hint_color:'#8e9aa8',link_color:'#339dff',button_color:'#339dff',button_text_color:'#ffffff',secondary_bg_color:'#1b2735'}," +
        "ready:noop,expand:function(){if(window.FederWebApp)FederWebApp.expand();},close:function(){if(window.FederWebApp)FederWebApp.close();}," +
        "sendData:function(d){if(window.FederWebApp)FederWebApp.sendData(String(d));},showAlert:function(m){alert(m);}," +
        "showPopup:function(o,cb){alert((o&&o.message)||'');if(cb)cb('ok');},openLink:function(x){window.open(x,'_blank');}," +
        "HapticFeedback:{impactOccurred:function(){if(window.FederWebApp)FederWebApp.haptic('impact');},notificationOccurred:function(){if(window.FederWebApp)FederWebApp.haptic('notify');},selectionChanged:function(){if(window.FederWebApp)FederWebApp.haptic('select');}}," +
        "MainButton:mb,BackButton:bb,onEvent:noop,offEvent:noop,isExpanded:true,viewportHeight:window.innerHeight,viewportStableHeight:window.innerHeight};" +
        "})();"
}

@Composable
fun MiniAppsOverlay(token: String, myUsername: String, onClose: () -> Unit) {
    var apps by remember { mutableStateOf<List<MiniApp>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var opening by remember { mutableStateOf(false) }
    var openUrl by remember { mutableStateOf<String?>(null) }
    var openInit by remember { mutableStateOf("") }
    var openName by remember { mutableStateOf("Mini Apps") }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    LaunchedEffect(Unit) {
        try {
            val body = withContext(Dispatchers.IO) {
                val req = Request.Builder().url(BASE + "/api/miniapp/list").addHeader("Authorization", "Bearer " + token).build()
                OkHttpClient().newCall(req).execute().use { it.body?.string() ?: "[]" }
            }
            val arr = JSONArray(body)
            apps = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                MiniApp(o.optString("slug"), o.optString("name"), o.optString("url"))
            }
        } catch (e: Exception) {
            loadError = e.message ?: "load failed"
        }
        loading = false
    }

    BackHandler { if (openUrl != null) openUrl = null else onClose() }

    Column(Modifier.fillMaxSize().background(Color(0xFF0F1620)).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (openUrl != null) openUrl = null else onClose() }) {
                Icon(Icons.Filled.ArrowBack, "back", tint = Color.White)
            }
            Text(if (openUrl != null) openName else "Mini Apps", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
        val u = openUrl
        if (u != null) {
            MiniAppWebView(url = u, initData = openInit, token = token, myUsername = myUsername, onClose = { openUrl = null }, modifier = Modifier.fillMaxWidth().weight(1f))
        } else if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color(0xFF339DFF)) }
        } else if (loadError != null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(loadError ?: "", color = Color(0xFFEF5350)) }
        } else if (apps.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No mini apps yet", color = Color(0xFF8E9AA8)) }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
                items(apps) { app ->
                    Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFF1B2735), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(enabled = !opening) {
                        opening = true
                        scope.launch {
                            try {
                                val body = withContext(Dispatchers.IO) {
                                    val req = Request.Builder().url(BASE + "/api/miniapp/init?slug=" + app.slug).addHeader("Authorization", "Bearer " + token).build()
                                    OkHttpClient().newCall(req).execute().use { it.body?.string() ?: "{}" }
                                }
                                val o = JSONObject(body)
                                if (o.has("initData")) {
                                    openInit = o.optString("initData")
                                    openName = o.optString("name", app.name)
                                    openUrl = o.optString("url", app.url)
                                } else {
                                    android.widget.Toast.makeText(ctx, o.optString("error", "init failed"), android.widget.Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                android.widget.Toast.makeText(ctx, e.message ?: "open failed", android.widget.Toast.LENGTH_SHORT).show()
                            }
                            opening = false
                        }
                    }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("M", fontSize = 22.sp, color = Color(0xFF339DFF), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(app.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                Text("@" + app.slug, color = Color(0xFF8E9AA8), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun MiniAppWebView(url: String, initData: String, token: String, myUsername: String, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val webRef = remember { mutableStateOf<WebView?>(null) }
    AndroidView(modifier = modifier, factory = { ctx ->
        WebView(ctx).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, pageUrl: String) {
                    view.evaluateJavascript(buildShim(initData), null)
                }
            }
            addJavascriptInterface(FederBridge(this, token, myUsername, onClose), "FederWebApp")
            webRef.value = this
            loadUrl(url + "#federData=" + android.net.Uri.encode(initData))
        }
    })
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { webRef.value?.destroy() } }
}

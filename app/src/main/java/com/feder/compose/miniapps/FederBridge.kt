package com.feder.compose.miniapps

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.Toast
import androidx.annotation.Keep

@Keep
class FederBridge(
    private val webView: WebView,
    private val token: String,
    private val myUsername: String,
    private val onClose: () -> Unit
) {
    private val main = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun close() { main.post { onClose() } }

    @JavascriptInterface
    fun expand() { }

    @JavascriptInterface
    fun sendData(data: String) {
        main.post { Toast.makeText(webView.context, "Mini App: " + data.take(200), Toast.LENGTH_SHORT).show() }
    }

    @JavascriptInterface
    fun haptic(style: String) {
        main.post { webView.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP) }
    }

    @JavascriptInterface
    fun getFederData(): String = "token=" + token + "&username=" + myUsername
}

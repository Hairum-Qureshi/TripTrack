package com.example.triptrack

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.webkit.WebSettings
import android.webkit.WebView

// reuse a single webview instance so the 3D globe doesn't reload and lag when switching tabs
@SuppressLint("StaticFieldLeak")
object GlobeWebViewHolder {
    private var cachedWebView: WebView? = null
    private var globeBridge: GlobeBridge? = null

    fun getWebView(context: Context, onLocationSelected: (String) -> Unit): WebView {
        if (cachedWebView == null) {
            globeBridge = GlobeBridge(onLocationSelected)
            cachedWebView = WebView(context.applicationContext).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                setBackgroundColor(Color.WHITE)

                addJavascriptInterface(globeBridge!!, "Android")

                loadUrl("file:///android_asset/globe.html")
            }
        } else {
            globeBridge?.onLocationSelected = onLocationSelected
        }
        return cachedWebView!!
    }

    fun updateCallback(onLocationSelected: (String) -> Unit) {
        globeBridge?.onLocationSelected = onLocationSelected
    }
}

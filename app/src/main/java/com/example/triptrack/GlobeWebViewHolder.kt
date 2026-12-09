package com.example.triptrack

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.webkit.WebSettings
import android.webkit.WebView

@SuppressLint("StaticFieldLeak")
object GlobeWebViewHolder {
    private var cachedWebView: WebView? = null

    fun getWebView(context: Context, onLocationSelected: (String) -> Unit): WebView {
        if (cachedWebView == null) {
            cachedWebView = WebView(context.applicationContext).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                setBackgroundColor(Color.WHITE)

                addJavascriptInterface(
                    GlobeBridge { location ->
                        onLocationSelected(location)
                    },
                    "Android"
                )

                loadUrl("file:///android_asset/globe.html")
            }
        }
        return cachedWebView!!
    }

    fun updateCallback(onLocationSelected: (String) -> Unit) {
        cachedWebView?.apply {
            removeJavascriptInterface("Android")
            addJavascriptInterface(
                GlobeBridge { location ->
                    onLocationSelected(location)
                },
                "Android"
            )
        }
    }
}

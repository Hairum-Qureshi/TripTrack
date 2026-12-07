package com.example.triptrack.app_ui.screens.components

import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun InteractiveGlobe(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true

                setBackgroundColor(
                    android.graphics.Color.WHITE
                )

                loadUrl("file:///android_asset/globe.html")
            }
        },
        onRelease = { webView ->
            webView.destroy()
        }
    )
}
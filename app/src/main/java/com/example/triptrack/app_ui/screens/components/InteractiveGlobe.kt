package com.example.triptrack.app_ui.screens.components

import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.triptrack.GlobeBridge

@Composable
fun InteractiveGlobe(
    modifier: Modifier = Modifier,
    onLocationSelected: (String) -> Unit
) {
    val currentCallback by rememberUpdatedState(
        onLocationSelected
    )

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true

                setBackgroundColor(
                    android.graphics.Color.WHITE
                )

                addJavascriptInterface(
                    GlobeBridge { location ->
                        currentCallback(location)
                    },
                    "Android"
                )

                loadUrl("file:///android_asset/globe.html")
            }
        },
        onRelease = { webView ->
            webView.removeJavascriptInterface("Android")
            webView.destroy()
        }
    )
}
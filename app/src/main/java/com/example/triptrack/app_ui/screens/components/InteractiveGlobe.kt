package com.example.triptrack.app_ui.screens.components

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.triptrack.GlobeWebViewHolder

@Composable
fun InteractiveGlobe(
    modifier: Modifier = Modifier,
    placesJson: String = "",
    onLocationSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val currentCallback by rememberUpdatedState(onLocationSelected)

    val webView = remember(context) {
        GlobeWebViewHolder.getWebView(context) { location ->
            currentCallback(location)
        }
    }

    GlobeWebViewHolder.updateCallback { location ->
        currentCallback(location)
    }

    AndroidView(
        modifier = modifier,
        factory = {
            // detach from previous parent before re-attaching to this Compose view
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView
        },
        update = { wv ->
            if (placesJson.isNotBlank()) {
                val escapedJson = placesJson.replace("'", "\\'")
                // update globe pins directly in JS so the webview doesn't need to reload
                wv.evaluateJavascript("if (window.updatePlaces) window.updatePlaces('$escapedJson');", null)
            }
        }
    )
}

package com.example.triptrack

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface

class GlobeBridge(
    var onLocationSelected: (String) -> Unit
) {
    @JavascriptInterface
    fun selectLocation(location: String) {
        Handler(Looper.getMainLooper()).post {
            onLocationSelected(location)
        }
    }
}

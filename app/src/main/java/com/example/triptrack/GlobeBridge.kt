package com.example.triptrack

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface

class GlobeBridge(
    var onLocationSelected: (String) -> Unit
) {
    @JavascriptInterface
    fun selectLocation(location: String) {
        // JS interface calls run on a background thread, so post back to main thread for UI updates
        Handler(Looper.getMainLooper()).post {
            onLocationSelected(location)
        }
    }
}

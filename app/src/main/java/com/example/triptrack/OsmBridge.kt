package com.example.triptrack

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import androidx.annotation.Keep

@Keep
class OsmBridge(
    private var onStopSelected: (Int) -> Unit
) {
    @Keep
    @JavascriptInterface
    fun selectStop(stopNumber: Int) {
        // JS interface calls run on a background thread, so post back to main thread for UI updates
        Handler(Looper.getMainLooper()).post {
            onStopSelected(stopNumber)
        }
    }
}

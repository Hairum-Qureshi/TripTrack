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
        Handler(Looper.getMainLooper()).post {
            onStopSelected(stopNumber)
        }
    }
}

package com.example.triptrack.app_ui.screens.components

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun Timer(isPaused: Boolean = false): String {
    var elapsedSeconds by remember { mutableStateOf(0L) }

    LaunchedEffect(isPaused) {
        if (!isPaused) {
            val startTime = SystemClock.elapsedRealtime() - (elapsedSeconds * 1000)
            while (true) {
                elapsedSeconds =
                    (SystemClock.elapsedRealtime() - startTime) / 1000

                delay(1000)
            }
        }
    }

    val hours = elapsedSeconds / 3600
    val minutes = (elapsedSeconds % 3600) / 60
    val seconds = elapsedSeconds % 60

    val formattedTime = String.format(
        Locale.US,
        "%02d:%02d:%02d",
        hours,
        minutes,
        seconds
    )

    return formattedTime
}
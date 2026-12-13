package com.example.triptrack.app_ui.screens.components

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun Timer(
    isPaused: Boolean = false,
    startTimeMillis: Long = rememberSaveable { SystemClock.elapsedRealtime() },
): String {
    // use elapsedRealtime so the timer stays accurate across screen recompositions and system time updates
    var elapsedSeconds by remember {
        mutableLongStateOf((SystemClock.elapsedRealtime() - startTimeMillis) / 1000)
    }

    LaunchedEffect(isPaused, startTimeMillis) {
        if (!isPaused) {
            while (true) {
                elapsedSeconds = (SystemClock.elapsedRealtime() - startTimeMillis) / 1000
                delay(500)
            }
        }
    }

    val hours = elapsedSeconds / 3600
    val minutes = (elapsedSeconds % 3600) / 60
    val seconds = elapsedSeconds % 60

    return String.format(
        Locale.US,
        "%02d:%02d:%02d",
        hours,
        minutes,
        seconds
    )
}
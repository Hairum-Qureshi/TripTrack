package com.example.triptrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.triptrack.app_ui.screens.components.theme.TripTrackTheme
import com.example.triptrack.app_ui.screens.components.navbar.BottomNavBar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Preload the interactive globe WebView immediately so it opens instantly on the map tab
        GlobeWebViewHolder.getWebView(applicationContext) {}

        setContent {
            TripTrackTheme {
                BottomNavBar(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
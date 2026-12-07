package com.example.triptrack.app_ui.screens

import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.triptrack.app_ui.screens.components.InteractiveGlobe
import com.example.triptrack.app_ui.screens.components.TravelStat
import android.webkit.JavascriptInterface
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.*
import com.example.triptrack.app_ui.screens.components.TravelMapOverlay
@Composable
fun MapScreen(modifier: Modifier = Modifier) {

    var selectedLocation by remember {
        mutableStateOf<String?>(null)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFAF4FA))
                    .padding(
                        horizontal = 16.dp,
                        vertical = 24.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "My Travel Map",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TravelStat("5 Places")
                    TravelStat("99+ Photos")
                    TravelStat("1 Country")
                }
            }

            // Interactive globe
            InteractiveGlobe(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                onLocationSelected = { location ->
                    selectedLocation = location
                }
            )

            // Instructions
            Text(
                text = "Click on the map\nto view your trips.",
                fontSize = 26.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp,
                color = Color.Black,
                modifier = Modifier.padding(
                    horizontal = 24.dp,
                    vertical = 32.dp
                )
            )
        }

        // Display overlay when a location is selected
        selectedLocation?.let { location ->
            TravelMapOverlay(
                location = location,
                modifier = Modifier.align(
                    Alignment.BottomCenter
                ),
                onClose = {
                    selectedLocation = null
                },
                onViewTrip = {
                    // TODO: Navigate to trip details
                },
                onDeleteTrip = {
                    // TODO: Delete saved trip location
                }
            )
        }
    }
}
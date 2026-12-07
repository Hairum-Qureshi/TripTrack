package com.example.triptrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.triptrack.app_ui.screens.components.theme.TripTrackTheme
import com.example.triptrack.app_ui.screens.components.navbar.BottomNavBar
import com.example.triptrack.app_ui.screens.HomeScreen
import androidx.compose.runtime.*
import com.example.triptrack.app_ui.screens.TripsScreen
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TripTrackTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    var currScreen by remember {
                        mutableStateOf("Home")
                    }

                    var selectedTrip by remember {
                        mutableStateOf<String?>(null)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            when (currScreen) {
                                "Home" -> HomeScreen(
                                    modifier = Modifier
                                        .padding(innerPadding)
                                        .fillMaxSize(),
                                    onGoToTrip = { tripName ->
                                        selectedTrip = tripName
                                        currScreen = "TripDetails"
                                    }
                                )

                                "TripDetails" -> TripsScreen(
                                    tripName = selectedTrip,
                                    onBack = {
                                        currScreen = "Home"
                                        selectedTrip = null
                                    }
                                )
                            }
                        }
                    }

                    BottomNavBar()
                }
            }
        }
    }
}
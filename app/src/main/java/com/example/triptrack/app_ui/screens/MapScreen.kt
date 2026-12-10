package com.example.triptrack.app_ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.triptrack.app_ui.screens.components.InteractiveGlobe
import com.example.triptrack.app_ui.screens.components.TravelStat
import androidx.compose.runtime.*
import androidx.navigation.NavController
import androidx.activity.compose.BackHandler
import com.example.triptrack.app_ui.screens.components.TravelMapOverlay
import com.example.triptrack.classes.SampleTrips

@Composable
fun MapScreen(navController: NavController) {

    var selectedLocation by remember {
        mutableStateOf<String?>(null)
    }

    BackHandler(enabled = selectedLocation != null) {
        selectedLocation = null
    }

    val trips = SampleTrips.trips

    val locationToTrip = remember(trips) {
        mapOf(
            "Philadelphia, PA, United States" to "Philadelphia Trip",
            "Boston, MA, United States" to "Boston Trip",
            "New York, NY, United States" to "New York Trip",
            "Baltimore, MD, United States" to "Baltimore Trip",
            "Washington, D.C., United States" to "Washington DC Trip"
        )
    }

    val totalPlaces = remember(trips) { trips.sumOf { it.stops.size } }

    val locationToImageUrl = mapOf(
        "Philadelphia, PA, United States" to "https://media.istockphoto.com/id/2152776145/photo/philadelphia-busy-downtown-traffic.jpg?s=612x612&w=0&k=20&c=K4wBHkwQKZ5iV9H3I5hW0EhNyoNO1h1srBLWvhHVgLg=",
        "Boston, MA, United States" to "https://thumbs.dreamstime.com/b/boston-massachusetts-usa-october-view-street-downtown-city-boston-massachusetts-view-street-327492433.jpg",
        "New York, NY, United States" to "https://images.pexels.com/photos/34103736/pexels-photo-34103736/free-photo-of-busy-street-view-in-midtown-manhattan-nyc.jpeg",
        "Baltimore, MD, United States" to "https://thumbs.dreamstime.com/b/baltimore-street-scene-high-rise-buildings-modern-towers-red-brick-facades-city-geometry-heart-downtown-392457602.jpg",
        "Washington, D.C., United States" to "https://www.simplyawesometrips.com/wp-content/uploads/2024/12/US-Botanic-Garden-Capitol-Washington-DC.jpg"
    )

    Box(
        modifier = Modifier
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
                    TravelStat("$totalPlaces Places")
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

        selectedLocation?.let { location ->
            val imageUrl = locationToImageUrl[location] ?: ""

            TravelMapOverlay(
                location = location,
                imageUrl = imageUrl,
                modifier = Modifier.align(
                    Alignment.BottomCenter
                ),
                onClose = {
                    selectedLocation = null
                },
                onViewTrip = {
                    val tripName = locationToTrip[location]

                    if (tripName != null) {
                        selectedLocation = null

                        navController.navigate(
                            "trip_details/${Uri.encode(tripName)}"
                        )
                    }
                },
                onDeleteTrip = {
                    // TODO: Delete saved trip location
                }
            )
        }
    }
}
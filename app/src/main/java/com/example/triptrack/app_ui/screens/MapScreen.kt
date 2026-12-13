package com.example.triptrack.app_ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.triptrack.app_ui.screens.components.InteractiveGlobe
import com.example.triptrack.app_ui.screens.components.TravelMapOverlay
import com.example.triptrack.app_ui.screens.components.TravelStat
import com.example.triptrack.classes.SampleTrips
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun MapScreen(navController: NavController) {

    var selectedLocation by remember {
        mutableStateOf<String?>(null)
    }

    BackHandler(enabled = selectedLocation != null) {
        selectedLocation = null
    }

    val trips = SampleTrips.trips

    // Dynamically calculate travel stats from SampleTrips
    val totalPlaces = remember(trips) {
        val stopCount = trips.sumOf { it.stops.size }
        if (stopCount > 0) stopCount else trips.size
    }

    val totalPhotos = remember(trips) {
        val tripPhotos = trips.sumOf { it.photos.size }
        val stopPhotos = trips.sumOf { t -> t.stops.sumOf { s -> s.photos.size } }
        tripPhotos + stopPhotos
    }

    val locationToTrip = remember(trips) {
        trips.associate { trip ->
            val fullLoc = if (trip.location.contains("United States", ignoreCase = true)) {
                trip.location
            } else {
                "${trip.location}, United States"
            }
            fullLoc to trip.name
        }
    }

    val locationToImageUrl = remember(trips) {
        trips.associate { trip ->
            val fullLoc = if (trip.location.contains("United States", ignoreCase = true)) {
                trip.location
            } else {
                "${trip.location}, United States"
            }
            val imgUrl = trip.photos.firstOrNull()?.sourceString
                ?: trip.stops.firstNotNullOfOrNull { it.photos.firstOrNull() }
                ?: ""
            fullLoc to imgUrl
        }
    }

    val placesJson = remember(trips) {
        val placesList = trips.map { trip ->
            val fullLoc = if (trip.location.contains("United States", ignoreCase = true)) {
                trip.location
            } else {
                "${trip.location}, United States"
            }

            // fall back to default city coordinates if stop or GPS points aren't available
            val lat = trip.stops.firstOrNull { it.latitude != 0.0 }?.latitude
                ?: trip.gpss.firstOrNull { it.latitude != 0.0 }?.latitude
                ?: when {
                    trip.location.contains("Philadelphia", ignoreCase = true) -> 39.9526
                    trip.location.contains("Boston", ignoreCase = true) -> 42.3601
                    trip.location.contains("New York", ignoreCase = true) -> 40.7128
                    trip.location.contains("Baltimore", ignoreCase = true) -> 39.2904
                    trip.location.contains("Washington", ignoreCase = true) -> 38.9072
                    else -> 39.6807
                }

            val lng = trip.stops.firstOrNull { it.longitude != 0.0 }?.longitude
                ?: trip.gpss.firstOrNull { it.longitude != 0.0 }?.longitude
                ?: when {
                    trip.location.contains("Philadelphia", ignoreCase = true) -> -75.1652
                    trip.location.contains("Boston", ignoreCase = true) -> -71.0589
                    trip.location.contains("New York", ignoreCase = true) -> -74.0060
                    trip.location.contains("Baltimore", ignoreCase = true) -> -76.6122
                    trip.location.contains("Washington", ignoreCase = true) -> -77.0369
                    else -> -75.7530
                }

            JSONObject().apply {
                put("name", fullLoc)
                put("lat", lat)
                put("lng", lng)
            }
        }

        JSONArray(placesList).toString()
    }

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
                    TravelStat(if (totalPlaces == 1) "1 Place" else "$totalPlaces Places")
                    TravelStat(if (totalPhotos == 1) "1 Photo" else "$totalPhotos Photos")
                    TravelStat("1 Country")
                }
            }

            // Interactive globe
            InteractiveGlobe(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                placesJson = placesJson,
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
                    val tripName = locationToTrip[location]
                    if (tripName != null) {
                        SampleTrips.deleteTrip(tripName)
                    }
                    selectedLocation = null
                }
            )
        }
    }
}

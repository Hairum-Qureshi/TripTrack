package com.example.triptrack.app_ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import com.example.triptrack.app_ui.screens.components.SpotlightScreenChoice
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import coil3.compose.AsyncImage
import androidx.compose.material3.ElevatedCard
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.triptrack.app_ui.screens.components.theme.Purple40

@Composable
fun HomeScreen(modifier: Modifier = Modifier,
               onGoToTrip: (String) -> Unit) {
    var selectedScreen by remember { mutableIntStateOf(0) }
    Column() {
        SpotlightScreenChoice(
            selectedScreen,
            onSelectScreen = { selectedScreen = it })

        when (selectedScreen) {
            0 -> TripSpotlightFeed(modifier.fillMaxSize(), onGoToTrip)
            1 -> FriendsTripsFeed(modifier.fillMaxSize())
        }
    }
}

@Composable
fun TripSpotlightFeed(modifier: Modifier,
                      onGoToTrip: (String) -> Unit) {
    val sampleTrips= listOf("Philadelphia Trip")
    val sampleTripPics = listOf("https://media.istockphoto.com/id/2152776145/photo/philadelphia-busy-downtown-traffic.jpg?s=612x612&w=0&k=20&c=K4wBHkwQKZ5iV9H3I5hW0EhNyoNO1h1srBLWvhHVgLg=")

    //, "New York Trip", "Boston!!",
    // "2026 Beach Trip", "More Tests", "Greece", "Alexandria, VA"

    sampleTrips.forEachIndexed { index, tripName ->
        ElevatedCard(
            elevation = CardDefaults.cardElevation(
                defaultElevation = 6.dp
            ),
            modifier = Modifier.fillMaxWidth()
                .padding(8.dp)
        ) {
            Column() {
                Text(
                    text = tripName,
                    modifier = Modifier
                        .padding(16.dp),
                    textAlign = TextAlign.Center
                )

                AsyncImage(model = sampleTripPics[index],
                    contentDescription = "Pic of Philly",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onGoToTrip("Philadelphia Trip")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple40
                    )
                ) {
                    Text("View Trip")
                }
            }
        }
    }
}

@Composable
fun FriendsTripsFeed(modifier: Modifier) {
    Text( "Test: Friends Trip Spotlight" )
}


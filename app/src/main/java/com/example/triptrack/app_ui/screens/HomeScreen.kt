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
import androidx.compose.material3.ElevatedCard
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.style.TextAlign

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    var selectedScreen by remember { mutableIntStateOf(0) }
    Column() {
        SpotlightScreenChoice(
            selectedScreen,
            onSelectScreen = { selectedScreen = it })

        when (selectedScreen) {
            0 -> TripSpotlightFeed(modifier.fillMaxSize())
            1 -> FriendsTripsFeed(modifier.fillMaxSize())
        }
    }
}

@Composable
fun TripSpotlightFeed(modifier: Modifier) {
    val sampleTrips= listOf("Philadelphia Trip", "New York Trip", "Boston!!",
        "2026 Beach Trip", "More Tests", "Greece", "Alexandria, VA")

    sampleTrips.forEachIndexed { index, tripName ->
        ElevatedCard(
            elevation = CardDefaults.cardElevation(
                defaultElevation = 6.dp
            ),
            modifier = Modifier.fillMaxWidth()
                .padding(8.dp)
        ) {
            Box() {
                Text(
                    text = tripName,
                    modifier = Modifier
                        .padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun FriendsTripsFeed(modifier: Modifier) {
    Text( "Test: Friends Trip Spotlight" )
}


package com.example.triptrack.app_ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.triptrack.app_ui.screens.components.SpotlightScreenChoice
import com.example.triptrack.app_ui.screens.components.theme.Purple40
import com.example.triptrack.app_ui.screens.components.theme.Purple80

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    navController: NavController
) {
    var selectedScreen by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        SpotlightScreenChoice(
            selectedScreen,
            onSelectScreen = {
                selectedScreen = it
            }
        )

        Box(
            modifier = Modifier.weight(1f)
        ) {
            when (selectedScreen) {
                0 -> TripSpotlightFeed(
                    modifier = Modifier.fillMaxSize(),
                    onGoToTrip = { tripName ->
                        navController.navigate("trip_details/${Uri.encode(tripName)}")
                    }
                )

                1 -> FriendsTripsFeed(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Start New Trip button
        ElevatedButton(
            onClick = {
                navController.navigate("start_new_trip")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .height(48.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = Color(0xFFE8DEF8),
                contentColor = Color(0xFF4F378B)
            ),
            elevation = ButtonDefaults.elevatedButtonElevation(
                defaultElevation = 4.dp
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Start New Trip",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun TripSpotlightFeed(
    modifier: Modifier,
    onGoToTrip: (String) -> Unit
) {
    val sampleTrips = listOf(
        "Philadelphia Trip",
        "New York Trip",
        "Washington DC",
        "Baltimore",
        "Boston"
    )

    val sampleTripPics = listOf(
        "https://media.istockphoto.com/id/2152776145/photo/philadelphia-busy-downtown-traffic.jpg?s=612x612&w=0&k=20&c=K4wBHkwQKZ5iV9H3I5hW0EhNyoNO1h1srBLWvhHVgLg=",
        "https://images.pexels.com/photos/34103736/pexels-photo-34103736/free-photo-of-busy-street-view-in-midtown-manhattan-nyc.jpeg",
        "https://www.simplyawesometrips.com/wp-content/uploads/2024/12/US-Botanic-Garden-Capitol-Washington-DC.jpg",
        "https://thumbs.dreamstime.com/b/baltimore-street-scene-high-rise-buildings-modern-towers-red-brick-facades-city-geometry-heart-downtown-392457602.jpg",
        "https://thumbs.dreamstime.com/b/boston-massachusetts-usa-october-view-street-downtown-city-boston-massachusetts-view-street-327492433.jpg"
    )

    val sampleContentDescriptions = listOf(
        "Picture of Philly",
        "Picture of New York",
        "Picture of DC",
        "Picture of Baltimore",
        "Picture of Boston"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        sampleTrips.forEachIndexed { index, tripName ->
            ElevatedCard(
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column {
                    Text(
                        text = tripName,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )

                    AsyncImage(
                        model = sampleTripPics[index],
                        contentDescription = sampleContentDescriptions[index],
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onGoToTrip(sampleTrips[index])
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
}

@Composable
fun FriendsTripsFeed(modifier: Modifier) {
    val sampleTrips = listOf(
        "Philadelphia Trip",
        "New York Trip",
        "Greece"
    )

    val sampleTripPics = listOf(
        "https://media.istockphoto.com/id/2152776145/photo/philadelphia-busy-downtown-traffic.jpg?s=612x612&w=0&k=20&c=K4wBHkwQKZ5iV9H3I5hW0EhNyoNO1h1srBLWvhHVgLg=",
        "https://images.pexels.com/photos/34103736/pexels-photo-34103736/free-photo-of-busy-street-view-in-midtown-manhattan-nyc.jpeg",
        "https://t4.ftcdn.net/jpg/01/86/42/03/360_F_186420372_gk5ONSAqmrIqGf67ycfBrIE7xYF4EIJl.jpg"
    )

    val sampleContentDescriptions = listOf(
        "Picture of Philly",
        "Picture of New York",
        "Picture of Nafplio"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        sampleTrips.forEachIndexed { index, tripName ->
            ElevatedCard(
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            modifier = Modifier.size(45.dp),
                            tint = Purple80,
                            contentDescription = "Profile Picture"
                        )

                        Column(
                            modifier = Modifier.padding(start = 10.dp)
                        ) {
                            val currFriend = index + 1

                            Text(
                                text = "Friend_$currFriend",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = tripName,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                    AsyncImage(
                        model = sampleTripPics[index],
                        contentDescription = sampleContentDescriptions[index],
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(bottom = 30.dp)
                    )
                }
            }
        }
    }
}
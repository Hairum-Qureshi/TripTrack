package com.example.triptrack.app_ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.triptrack.app_ui.screens.components.SpotlightScreenChoice
import com.example.triptrack.classes.SampleTrips

private val brandPurple = Color(0xFF6750A4)
private val lightPurpleHeader = Color(0xFFF3EDF7)
private val lightPurpleText = Color(0xFFEADDFF)

@Composable
fun HomeScreen(
    navController: NavController
) {
    var selectedScreen by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Spotlight Section Choice
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp)
        ) {
            SpotlightScreenChoice(
                selectedScreen = selectedScreen,
                onSelectScreen = {
                    selectedScreen = it
                }
            )
        }

        // Edge-to-edge shadow divider
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp),
            color = Color.Transparent
        )

        // Spotlight Feed Content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 15.dp)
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

        Card(
            onClick = {
                navController.navigate("start_new_trip")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 12.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = brandPurple
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Start a New Trip",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Track stops, photos & places live",
                        fontSize = 13.sp,
                        color = lightPurpleText
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 6.dp
                ) {
                    Box(
                        modifier = Modifier.padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Start New Trip",
                            tint = brandPurple,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TripSpotlightFeed(
    modifier: Modifier = Modifier,
    onGoToTrip: (String) -> Unit
) {
    val trips = SampleTrips.trips

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 8.dp)
    ) {
        trips.forEach { trip ->
            ElevatedCard(
                onClick = {
                    onGoToTrip(trip.name)
                },
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Header with light purple background & left-aligned black text with year
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(lightPurpleHeader)
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "${trip.name} (${trip.year})",
                            fontSize = 18.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Start
                        )
                    }

                    val photoUrl = trip.photos.firstOrNull()?.sourceString
                        ?: trip.stops.flatMap { it.photos }.firstOrNull()

                    if (photoUrl != null) {
                        // Stretched image fitting container
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = trip.photos.firstOrNull()?.caption ?: "Trip Picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                    } else {
                        // Placeholder when trip has no photos yet
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(Color(0xFFE8E4ED)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddAPhoto,
                                    contentDescription = "Add Photo",
                                    tint = brandPurple,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "No photos added yet",
                                    fontSize = 14.sp,
                                    color = Color.DarkGray,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Tap to view trip & add photos to set spotlight",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FriendsTripsFeed(
    modifier: Modifier = Modifier
) {
    // Only display fixed sample trips belonging to friends (never user's new trips)
    val friendTrips = remember(SampleTrips.trips) {
        SampleTrips.trips.filter { it.id in setOf(2, 3, 4) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 8.dp)
    ) {
        friendTrips.forEachIndexed { index, trip ->
            ElevatedCard(
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(lightPurpleHeader)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            modifier = Modifier.size(40.dp),
                            tint = brandPurple,
                            contentDescription = "Profile Picture"
                        )

                        Column(
                            modifier = Modifier.padding(start = 10.dp)
                        ) {
                            val currFriend = index + 1

                            Text(
                                text = "Friend_$currFriend",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4F378B)
                            )

                            Text(
                                text = "${trip.name} (${trip.year})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black,
                                textAlign = TextAlign.Start
                            )
                        }
                    }

                    val photoUrl = trip.photos.firstOrNull()?.sourceString
                        ?: trip.stops.flatMap { it.photos }.firstOrNull()

                    if (photoUrl != null) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = trip.photos.firstOrNull()?.caption ?: "Trip Picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                    }
                }
            }
        }
    }
}

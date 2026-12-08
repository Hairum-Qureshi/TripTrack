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
    val sampleTrips = listOf(
        "Philadelphia Trip",
        "New York Trip",
        "Washington DC",
        "Baltimore",
        "Boston"
    )

    val sampleYears = listOf(
        "2024",
        "2024",
        "2020",
        "2024",
        "2020"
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
            .padding(bottom = 8.dp)
    ) {
        sampleTrips.forEachIndexed { index, tripName ->
            ElevatedCard(
                onClick = {
                    onGoToTrip(tripName)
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
                            text = "$tripName (${sampleYears[index]})",
                            fontSize = 18.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Start
                        )
                    }

                    // Stretched image fitting container
                    AsyncImage(
                        model = sampleTripPics[index],
                        contentDescription = sampleContentDescriptions[index],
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

@Composable
fun FriendsTripsFeed(
    modifier: Modifier = Modifier
) {
    val sampleTrips = listOf(
        "Philadelphia Trip",
        "New York Trip",
        "Greece"
    )

    val sampleYears = listOf(
        "2024",
        "2024",
        "2023"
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
            .padding(bottom = 8.dp)
    ) {
        sampleTrips.forEachIndexed { index, tripName ->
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
                                text = "$tripName (${sampleYears[index]})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black,
                                textAlign = TextAlign.Start
                            )
                        }
                    }

                    AsyncImage(
                        model = sampleTripPics[index],
                        contentDescription = sampleContentDescriptions[index],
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

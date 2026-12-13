package com.example.triptrack.app_ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.triptrack.classes.SampleTrips

val ICON_PURPLE = Color(0xff6750a4)

@Composable
fun TripDetailsScreen(
    modifier: Modifier = Modifier,
    tripName: String = "Philadelphia Trip",
    onBack: () -> Unit = {},
    onEditTrip: () -> Unit = {},
    onViewGallery: () -> Unit = {},
    onReviewPath: () -> Unit = {}
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val trip = remember(tripName) {
        SampleTrips.trips.find { it.name.equals(tripName, ignoreCase = true) }
            ?: SampleTrips.trips.first()
    }

    val allTripPhotos = remember(trip) {
        // combine overall trip photos and stop photos into a single carousel list without duplicates
        val photosFromTrip = trip.photos.map { photo ->
            Pair(photo.sourceString, photo.caption.ifBlank { trip.name })
        }
        val photosFromStops = trip.stops.flatMap { stop ->
            stop.photos.map { photoUrl ->
                Pair(photoUrl, stop.name)
            }
        }
        (photosFromTrip + photosFromStops).distinctBy { it.first }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Trip") },
            text = { Text("Are you sure you want to delete this trip?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        SampleTrips.deleteTrip(trip.name)
                        onBack()
                    }
                ) {
                    Text("Delete", color = Color(0xFFB3261E))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row( // Header
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = ICON_PURPLE
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Trip Details",
                fontSize = 16.sp,
                color = Color.Gray
            )
        }

        // Scrollable Photo Carousel (Left and Right) with Caption
        if (allTripPhotos.isNotEmpty()) {
            val pagerState = rememberPagerState(pageCount = { allTripPhotos.size })

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.DarkGray)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val (photoUrl, caption) = allTripPhotos[page]
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Caption overlay at the bottom of the photo
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = caption,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.align(Alignment.CenterStart)
                            )

                            if (allTripPhotos.size > 1) {
                                Text(
                                    text = "${page + 1}/${allTripPhotos.size}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.align(Alignment.CenterEnd)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Box( // Placeholder image of the location
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color.LightGray, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Image,
                    contentDescription = "featured image",
                    tint = Color(0xFF625B71),
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Text(
            textAlign = TextAlign.Left,
            text = trip.name,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp
        )
        Row {
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = "Pin",
                tint = ICON_PURPLE
            )
            Text(
                text = trip.location,
                fontSize = 16.sp
            )
        }
        Row {
            Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = "Trip Date",
                tint = ICON_PURPLE
            )
            Text(
                text = trip.formattedDate,
                fontSize = 16.sp
            )
        }
        Spacer(modifier = Modifier.height(15.dp))
        Column( // button one
            modifier = Modifier
                .fillMaxWidth()
                .background(color = ICON_PURPLE, shape = RoundedCornerShape(20.dp))
                .clickable { onEditTrip() }
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit Trip",
                    tint = Color.White
                )
                Text(
                    text = "Edit Trip Details",
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(15.dp))
        Column( // button Review Trip Path
            modifier = Modifier
                .fillMaxWidth()
                .background(color = ICON_PURPLE, shape = RoundedCornerShape(20.dp))
                .clickable { onReviewPath() }
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = "Review Trip Path",
                    tint = Color.White
                )
                Text(
                    text = "Review Trip Path",
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(15.dp))
        Column( // button two
            modifier = Modifier
                .fillMaxWidth()
                .background(color = ICON_PURPLE, shape = RoundedCornerShape(20.dp))
                .clickable { onViewGallery() }
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Image,
                    contentDescription = "View Trip Gallery",
                    tint = Color.White
                )
                Text(
                    text = "View Trip Gallery",
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(15.dp))
        Column( // button three
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color(0xFFB3261E), shape = RoundedCornerShape(20.dp))
                .clickable { showDeleteDialog = true }
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete Trip",
                    tint = Color.White
                )
                Text(
                    text = "Delete Trip",
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
    } // end of container
}

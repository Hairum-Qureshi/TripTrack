package com.example.triptrack.app_ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Upload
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
import com.example.triptrack.classes.TripStop
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LocationDetailsScreen(
    modifier: Modifier = Modifier,
    locationName: String = "Independence Hall",
    onBack: () -> Unit = {},
    onEditLocation: () -> Unit = {}
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val (stop, trip) = remember(locationName) {
        for (t in SampleTrips.trips) {
            val s = t.stops.find { it.name.equals(locationName, ignoreCase = true) }
            if (s != null) return@remember Pair(s, t)
        }
        val firstTrip = SampleTrips.trips.first()
        Pair(
            firstTrip.stops.firstOrNull() ?: TripStop(
                name = locationName,
                arrivalTime = System.currentTimeMillis(),
                duration = kotlin.time.Duration.ZERO
            ),
            firstTrip
        )
    }

    val formattedTime = remember(stop.arrivalTime) {
        if (stop.arrivalTime > 0) {
            val sdf = SimpleDateFormat("h:mm a", Locale.US)
            sdf.format(Date(stop.arrivalTime))
        } else "10:20 AM"
    }

    val durationText = "${stop.duration.inWholeMinutes} Minutes"

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Stop") },
            text = { Text("Are you sure you want to delete this stop?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        SampleTrips.deleteStop(stop.name)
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

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val updatedPhotos = stop.photos.toMutableList().apply {
                add(uri.toString())
            }
            stop.photos = updatedPhotos
            // attach photo to both this stop and the overall trip so it shows everywhere
            SampleTrips.addPhotoToTrip(trip.name, uri.toString())
        }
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
                text = "Location Details",
                fontSize = 16.sp,
                color = Color.Gray
            )
        }

        val photoUrl = stop.photos.firstOrNull() ?: trip.photos.firstOrNull()?.sourceString
        if (photoUrl != null) {
            AsyncImage(
                model = photoUrl,
                contentDescription = stop.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(20.dp))
            )
        } else {
            Box( // image of the location
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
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
            text = stop.name,
            fontWeight = FontWeight.SemiBold,
            fontSize = (24.sp)
        )
        Row {
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = "Pin",
                tint = ICON_PURPLE
            )
            Text(
                text = stop.address ?: trip.name,
                fontSize = 16.sp
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(
            // row for arrival time and time spent
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(50.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(color = Color.LightGray, shape = RoundedCornerShape(20.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.AccessTime,
                    contentDescription = "Arrival Time",
                    tint = ICON_PURPLE
                )
                Text(
                    text = formattedTime,
                    fontSize = 18.sp
                )
                Text(
                    text = "Arrival Time",
                    fontSize = 14.sp
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(color = Color.LightGray, shape = RoundedCornerShape(20.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = "Time Spent",
                    tint = ICON_PURPLE
                )
                Text(
                    text = durationText,
                    fontSize = 18.sp
                )
                Text(
                    text = "Time Spent",
                    fontSize = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))

        // Upload Button (Opens picker and discards result)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.Black, RoundedCornerShape(5.dp))
                .clickable {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.Upload,
                contentDescription = "Upload Image",
                tint = ICON_PURPLE
            )
            Text(
                text = "Upload Photos",
                fontSize = 14.sp
            )
        }

        Row {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "Info",
                tint = ICON_PURPLE
            )
            Text(
                text = "Photos will appear under the '${stop.name}' tag",
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.Black, RoundedCornerShape(5.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Notes",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (stop.note.isNotBlank()) stop.note else "No Notes Added",
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(15.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column( // button one
                modifier = Modifier
                    .weight(1f)
                    .background(color = ICON_PURPLE, shape = RoundedCornerShape(20.dp))
                    .clickable { onEditLocation() }
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit",
                        tint = Color.White
                    )
                    Text(
                        text = "Edit Stop Details",
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }

            Column( // button two
                modifier = Modifier
                    .weight(1f)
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
                        contentDescription = "Delete Stop",
                        tint = Color.White
                    )
                    Text(
                        text = "Delete Stop",
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

package com.example.triptrack.app_ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.triptrack.classes.SampleTrips
import com.example.triptrack.classes.Trip

private val tripPurple = Color(0xFF6750A4)
private val lightPurple = Color(0xFFEADDFF)

@Composable
fun TripsScreen(
    onBack: (() -> Unit)? = null,
    tripName: String? = null,
    onLocationClick: ((String) -> Unit)? = null
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var search by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }
    var selectedTripName by rememberSaveable { mutableStateOf(tripName) }
    var showGallery by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(tripName) {
        if (tripName != null) {
            selectedTripName = tripName
        }
    }

    val selectedTrip = SampleTrips.trips.find { it.name == selectedTripName }

    val handleBack = {
        if (showGallery) {
            showGallery = false
        } else if (tripName != null && onBack != null) {
            onBack()
        } else {
            selectedTripName = null
        }
    }

    BackHandler(
        enabled = selectedTrip != null || (tripName != null && onBack != null)
    ) {
        handleBack()
    }

    val trip = selectedTrip

    if (trip != null) {
        if (showGallery) {
            TripGalleryScreen(
                tripName = trip.name,
                onBack = { showGallery = false }
            )
        } else {
            SavedTripDetails(
                trip = trip,
                onBack = handleBack,
                onGallery = { showGallery = true },
                onLocationClick = onLocationClick
            )
        }
        return
    }

    val filteredTrips = SampleTrips.trips.filter { tripItem ->

        val matchesSearch =
            tripItem.name.contains(search, ignoreCase = true) ||
                    tripItem.location.contains(search, ignoreCase = true) ||
                    tripItem.formattedDate.contains(search, ignoreCase = true) ||
                    tripItem.stops.any {
                        it.name.contains(search, ignoreCase = true)
                    }

        val matchesFilter = when (selectedFilter) {
            "All" -> true
            "Favorites" -> tripItem.isFavorite
            else -> tripItem.year == selectedFilter
        }

        matchesSearch && matchesFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 16.dp)
    ) {

        Text(
            text = "Trip Track",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.DarkGray,
            modifier = Modifier.padding(top = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                Text(
                    text = "←",
                    fontSize = 32.sp,
                    modifier = Modifier.clickable { onBack() }
                )
            }

            Text(
                text = "My Trips",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = {
                Text(
                    "Search by tag or trip name...",
                    fontSize = 13.sp
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = lightPurple,
                unfocusedContainerColor = lightPurple,
                focusedBorderColor = tripPurple,
                unfocusedBorderColor = tripPurple
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                },
                onDone = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            listOf("All", "2024", "2020", "Favorites")
                .forEach { filter ->

                    Text(
                        text = filter,
                        fontSize = 17.sp,
                        color = Color.Black,
                        modifier = Modifier
                            .background(
                                color = if (
                                    selectedFilter == filter
                                ) lightPurple else Color.Transparent,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                selectedFilter = filter
                            }
                            .padding(
                                horizontal = 10.dp,
                                vertical = 4.dp
                            )
                    )
                }
        }

        HorizontalDivider(
            color = tripPurple,
            thickness = 1.dp
        )

        if (filteredTrips.isEmpty()) {
            Text(
                text = "No matching trips found.",
                modifier = Modifier.padding(vertical = 24.dp),
                color = Color.Gray
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(filteredTrips) { tripItem ->

                val tripPhotoUrl = tripItem.photos.firstOrNull()?.sourceString
                    ?: tripItem.stops.firstNotNullOfOrNull { it.photos.firstOrNull() }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedTripName = tripItem.name
                        }
                        .padding(vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    if (tripPhotoUrl != null) {
                        AsyncImage(
                            model = tripPhotoUrl,
                            contentDescription = tripItem.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    } else {
                        TripImagePlaceholder(
                            modifier = Modifier.size(78.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp)
                    ) {

                        Text(
                            text = tripItem.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "${tripItem.location} • ${tripItem.formattedDate}",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )

                        Text(
                            text = "${tripItem.stops.size} Places",
                            fontSize = 14.sp
                        )
                    }

                    Text(
                        text = "›",
                        fontSize = 36.sp,
                        color = Color.Black
                    )
                }

                HorizontalDivider(
                    color = tripPurple,
                    thickness = 1.dp
                )
            }
        }
    }
}

@Composable
private fun SavedTripDetails(
    trip: Trip,
    onBack: () -> Unit,
    onGallery: () -> Unit,
    onLocationClick: ((String) -> Unit)? = null
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {

        Text(
            text = "Trip Track",
            fontSize = 22.sp,
            color = Color.DarkGray,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {

            Text(
                text = "←",
                fontSize = 32.sp,
                modifier = Modifier.clickable { onBack() }
            )

            Text(
                text = trip.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Text(
            text = "${trip.location} • ${trip.formattedDate}",
            fontSize = 17.sp,
            color = Color.DarkGray
        )

        Text(
            text = "${trip.stops.size} Recorded Places",
            fontSize = 19.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(vertical = 20.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {

            items(trip.stops) { stop ->

                val stopPhotoUrl = stop.photos.firstOrNull()
                    ?: trip.photos.firstOrNull()?.sourceString

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLocationClick?.invoke(stop.name) }
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    if (stopPhotoUrl != null) {
                        AsyncImage(
                            model = stopPhotoUrl,
                            contentDescription = stop.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    } else {
                        TripImagePlaceholder(
                            modifier = Modifier.size(64.dp)
                        )
                    }

                    Text(
                        text = stop.name,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }

                HorizontalDivider(color = lightPurple)
            }
        }

        Button(
            onClick = onGallery,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = tripPurple
            )
        ) {
            Text("View Trip Gallery")
        }
    }
}

@Composable
internal fun TripImagePlaceholder(
    modifier: Modifier = Modifier
) {

    Canvas(
        modifier = modifier.background(
            Color(0xFFE8E4ED),
            RoundedCornerShape(6.dp)
        )
    ) {

        val imageColor = Color(0xFFAAA5B3)

        drawCircle(
            color = imageColor,
            radius = size.width * 0.08f,
            center = Offset(
                size.width * 0.72f,
                size.height * 0.27f
            )
        )

        val mountains = Path().apply {
            moveTo(
                size.width * 0.15f,
                size.height * 0.75f
            )
            lineTo(
                size.width * 0.40f,
                size.height * 0.35f
            )
            lineTo(
                size.width * 0.58f,
                size.height * 0.58f
            )
            lineTo(
                size.width * 0.72f,
                size.height * 0.45f
            )
            lineTo(
                size.width * 0.88f,
                size.height * 0.75f
            )
            close()
        }

        drawPath(
            path = mountains,
            color = imageColor
        )
    }
}

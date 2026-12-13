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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val tripPurple = Color(0xFF6750A4)
private val lightPurple = Color(0xFFEADDFF)

@OptIn(ExperimentalMaterial3Api::class)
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

    var filterStartDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var filterEndDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var showDateRangePickerDialog by remember { mutableStateOf(false) }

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

        val matchesFilter = if (selectedFilter == "Favorites") tripItem.isFavorite else true

        val matchesStartDate = filterStartDateMillis == null || tripItem.startTime >= filterStartDateMillis!!
        // add 24 hours minus 1 ms so the end date filter includes events through the end of that day
        val matchesEndDate = filterEndDateMillis == null || tripItem.startTime <= (filterEndDateMillis!! + 86399999L)

        matchesSearch && matchesFilter && matchesStartDate && matchesEndDate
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Go Back",
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Text(
                text = "My Trips",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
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

        // Material 3 Filter Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // "All" Filter Chip
            FilterChip(
                selected = selectedFilter == "All",
                onClick = { selectedFilter = "All" },
                label = { Text("All", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = lightPurple,
                    selectedLabelColor = tripPurple
                )
            )

            // Date Range Filter Chip
            val dateChipLabel = remember(filterStartDateMillis, filterEndDateMillis) {
                if (filterStartDateMillis != null) {
                    val sdf = SimpleDateFormat("MM/dd/yy", Locale.US)
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                    val start = sdf.format(Date(filterStartDateMillis!!))
                    val end = filterEndDateMillis?.let { sdf.format(Date(it)) }
                    if (end != null && filterEndDateMillis != filterStartDateMillis) {
                        "$start-$end"
                    } else {
                        start
                    }
                } else {
                    "Date Range"
                }
            }

            FilterChip(
                selected = filterStartDateMillis != null,
                onClick = { showDateRangePickerDialog = true },
                label = { Text(dateChipLabel, fontSize = 12.sp) },
                trailingIcon = if (filterStartDateMillis != null) {
                    {
                        Text(
                            text = "✕",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = tripPurple,
                            modifier = Modifier.clickable {
                                filterStartDateMillis = null
                                filterEndDateMillis = null
                            }
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = lightPurple,
                    selectedLabelColor = tripPurple
                )
            )

            // "Favorites" Filter Chip (at the end)
            FilterChip(
                selected = selectedFilter == "Favorites",
                onClick = {
                    selectedFilter = if (selectedFilter == "Favorites") "All" else "Favorites"
                },
                label = { Text("Favorites", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = lightPurple,
                    selectedLabelColor = tripPurple
                )
            )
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
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedTripName = tripItem.name
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (tripPhotoUrl != null) {
                            AsyncImage(
                                model = tripPhotoUrl,
                                contentDescription = tripItem.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                        } else {
                            TripImagePlaceholder(
                                modifier = Modifier.size(72.dp)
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
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            Text(
                                text = "${tripItem.stops.size} Places",
                                fontSize = 13.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            SampleTrips.toggleFavorite(tripItem.name)
                        }
                    ) {
                        Icon(
                            imageVector = if (tripItem.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = if (tripItem.isFavorite) "Unfavorite trip" else "Favorite trip",
                            tint = if (tripItem.isFavorite) Color(0xFFFFB300) else Color.Gray,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "View details",
                        tint = Color.Black,
                        modifier = Modifier
                            .size(28.dp)
                            .clickable {
                                selectedTripName = tripItem.name
                            }
                    )
                }

                HorizontalDivider(
                    color = tripPurple,
                    thickness = 1.dp
                )
            }
        }
    }

    if (showDateRangePickerDialog) {
        val dateRangePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = filterStartDateMillis,
            initialSelectedEndDateMillis = filterEndDateMillis,
            initialDisplayMode = DisplayMode.Input
        )

        DatePickerDialog(
            onDismissRequest = { showDateRangePickerDialog = false },
            confirmButton = {
                TextButton(
                    enabled = dateRangePickerState.selectedStartDateMillis != null,
                    onClick = {
                        filterStartDateMillis = dateRangePickerState.selectedStartDateMillis
                        filterEndDateMillis = dateRangePickerState.selectedEndDateMillis
                        showDateRangePickerDialog = false
                    }
                ) {
                    Text("Apply", color = tripPurple, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        filterStartDateMillis = null
                        filterEndDateMillis = null
                        showDateRangePickerDialog = false
                    }
                ) {
                    Text("Clear", color = Color.Gray)
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(450.dp)
            )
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
    var showDeleteDialog by remember { mutableStateOf(false) }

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
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go Back",
                    modifier = Modifier.size(30.dp)
                )
            }

            Text(
                text = trip.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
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
                .padding(top = 12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = tripPurple
            )
        ) {
            Text("View Trip Gallery")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { showDeleteDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFB3261E)
            )
        ) {
            Text("Delete Trip")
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

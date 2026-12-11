package com.example.triptrack.app_ui.screens

import android.net.Uri
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.example.triptrack.app_ui.screens.components.AnimatedWalkingPerson
import com.example.triptrack.app_ui.screens.components.TripStop
import com.example.triptrack.app_ui.screens.components.WaitingForStop
import com.example.triptrack.app_ui.screens.components.Timer
import com.example.triptrack.classes.SampleTrips
import com.example.triptrack.classes.Trip
import com.example.triptrack.classes.TripGPS
import com.example.triptrack.classes.TripStop as ModelTripStop
import com.example.triptrack.enums.Destination
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class Coords(
    val lat: Double,
    val long: Double
)

data class RecordedStopData(
    val number: Int,
    val time: String,
    val location: String,
    val duration: Int
)

private val RecordedStopsSaver = listSaver<SnapshotStateList<RecordedStopData>, List<Any>>(
    save = { stateList ->
        stateList.map { stop ->
            listOf(stop.number, stop.time, stop.location, stop.duration)
        }
    },
    restore = { savedList ->
        val snapshotList = mutableStateListOf<RecordedStopData>()
        savedList.forEach { item ->
            snapshotList.add(
                RecordedStopData(
                    number = item[0] as Int,
                    time = item[1] as String,
                    location = item[2] as String,
                    duration = item[3] as Int
                )
            )
        }
        snapshotList
    }
)

// Known campus locations that the app can recognize using GPS coordinates.
private val coordsToStopNames = mapOf<Coords, String>(
    Coords(39.680696584813376, -75.75304218976858) to "Gore Hall",
    Coords(39.680625398838075, -75.75540970141428) to "Purnell Hall",
    Coords(39.68081531138204, -75.75426171602537) to "Smith Hall",
    Coords(39.68146625200959, -75.75426524830945) to "Kirkbride Hall"
)

@Composable
fun TrackingMode(
    navController: NavController,
    tripName: String
) {
    val purple = Color(0xFF4F378B)
    val lightPurple = Color(0xFFE8DEF8)

    val context = LocalContext.current

    var showEndTrip by rememberSaveable {
        mutableStateOf(false)
    }

    val trackingStartTimeMillis by rememberSaveable {
        mutableLongStateOf(SystemClock.elapsedRealtime())
    }

    val recordedStops = rememberSaveable(saver = RecordedStopsSaver) {
        mutableStateListOf<RecordedStopData>()
    }

    val recordedTime = Timer(
        isPaused = showEndTrip,
        startTimeMillis = trackingStartTimeMillis
    )

    var currentStopName by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var arrivalTime by rememberSaveable {
        mutableLongStateOf(0L)
    }

    val locationManager = remember {
        context.getSystemService(Context.LOCATION_SERVICE)
                as LocationManager
    }

    var latitude by rememberSaveable {
        mutableDoubleStateOf(0.0)
    }

    var longitude by rememberSaveable {
        mutableDoubleStateOf(0.0)
    }

    var permissionDeniedCount by rememberSaveable { mutableIntStateOf(0) }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    // Check permission again when the user returns to the app, such as from Settings.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Request location permissions and handle the user's response.
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val isGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
                || permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasPermission = isGranted
        if (!isGranted) {
            permissionDeniedCount++
        }
    }

    // Run when this screen first enters composition and ask for permission if needed. (This is kinda like React's useEffect hook)
    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val recordedGpsList = remember { mutableStateListOf<TripGPS>() }

    // Restart this effect when permission changes or the end-trip screen opens or closes.
    DisposableEffect(hasPermission, showEndTrip) {

        // This listener runs whenever Android delivers a new location reading.
        val listener = LocationListener { location ->

            latitude = location.latitude
            longitude = location.longitude

            // Save each GPS reading, including its coordinates and timestamp.
            recordedGpsList.add(
                TripGPS(
                    data = recordedGpsList.size + 1,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    timestamp = location.time
                )
            )

            val currentTime = location.time

            // Find the first known stop within 0.0001 degrees of both GPS coordinates.
            val stopName = coordsToStopNames.entries.find { (coords, _) ->
                abs(coords.lat - latitude) <= 0.0001 &&
                        abs(coords.long - longitude) <= 0.0001
            }?.value

            // Reset the arrival time whenever the user enters or leaves a recognized stop.
            if (stopName != currentStopName) {
                currentStopName = stopName
                arrivalTime = currentTime

                if (stopName != null) {
                    // Check whether this location is already in the list to avoid duplicate stops.
                    val alreadyRecorded = recordedStops.any {
                        it.location == stopName
                    }

                    // Record a new stop with its arrival time and an initial duration of zero.
                    if (!alreadyRecorded) {
                        recordedStops.add(
                            RecordedStopData(
                                number = recordedStops.size + 1,
                                time = SimpleDateFormat(
                                    "h:mma",
                                    Locale.US
                                ).format(Date(currentTime)),
                                location = stopName,
                                duration = 0
                            )
                        )
                    }
                }
            }

            // Update how long the user has been at the current stop.
            if (stopName != null) {
                val durationMinutes =
                    ((currentTime - arrivalTime) / 60000).toInt()

                // Find the position of the current stop in the recorded stops list.
                val index = recordedStops.indexOfFirst {
                    it.location == stopName
                }

                // An index of -1 means the stop was not found. Otherwise, replace the stop with a copy containing the updated duration.
                if (index != -1) {
                    recordedStops[index] = recordedStops[index].copy(
                        duration = durationMinutes
                    )
                }
            }
        }

        // Only request GPS updates if permission is granted and the trip summary is closed.
        if (hasPermission && !showEndTrip) {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000L,
                0f,
                listener
            )
        }

        onDispose {
            locationManager.removeUpdates(listener)
        }
    }

    if (!hasPermission) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = purple,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Location Permission Required",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "TripTrack needs access to your location to automatically record your stops and track your trip.",
                fontSize = 16.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val activity = context.findActivity()

                    // Check whether Android recommends explaining why the permission is needed.
                    val showRationale = activity?.let {
                        ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.ACCESS_FINE_LOCATION)
                    } ?: true

                    // If permission was denied before and Android no longer recommends showing a rationale, send the user to Settings instead.
                    if (permissionDeniedCount > 0 && !showRationale) {
                        openAppSettings(context)
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = lightPurple,
                    contentColor = purple
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Text(
                    text = "Grant Permission",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    openAppSettings(context)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = purple
                )
            ) {
                Text(
                    text = "Open App Settings",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = {
                    navController.popBackStack()
                }
            ) {
                Text(
                    text = "Go Back",
                    fontSize = 16.sp,
                    color = Color.Gray
                )
            }
        }
    } else if (showEndTrip) {
        BackHandler {
            showEndTrip = false
        }

        EndTripScreen(
            locations = recordedStops.map { it.location },
            recordedTime = recordedTime,
            visitingMinutes = recordedStops.sumOf { it.duration },
            onEndAndSave = {
                // Get the current time and use the elapsed timer to estimate when tracking started.
                val endTimestamp = System.currentTimeMillis()
                val startTimestamp = if (trackingStartTimeMillis > 0) {
                    System.currentTimeMillis() - (SystemClock.elapsedRealtime() - trackingStartTimeMillis)
                } else {
                    endTimestamp - (recordedStops.sumOf { it.duration } * 60 * 1000L)
                }

                // Converts the recorded stops into the TripStop model used when saving a trip.
                val modelStops = recordedStops.map { stopData ->
                    // Estimate each stop's start time using its position in the list, not its actual GPS arrival time.
                    val stopStart = startTimestamp + (stopData.number * 60 * 1000L)

                    // Use the known stop coordinates, or fall back to the latest GPS reading or default coordinates.
                    val matchedCoords = coordsToStopNames.entries.find { it.value == stopData.location }?.key
                    val stopLat = matchedCoords?.lat ?: if (latitude != 0.0) latitude else 39.6807
                    val stopLng = matchedCoords?.long ?: if (longitude != 0.0) longitude else -75.7530

                    ModelTripStop(
                        name = stopData.location,
                        address = "${stopData.location}, Newark, DE",
                        startTime = stopStart,
                        endTime = stopStart + (stopData.duration * 60 * 1000L),
                        latitude = stopLat,
                        longitude = stopLng,
                        note = "Recorded live during $tripName",
                        photos = emptyList()
                    )
                }

                // Choose the first recorded stop as the trip location, or use the campus as a fallback.
                val primaryLocation = if (recordedStops.isNotEmpty()) {
                    "${recordedStops.first().location}, Newark, DE"
                } else if (latitude != 0.0) {
                    "University of Delaware, Newark, DE"
                } else {
                    "University of Delaware, Newark, DE"
                }

                // Build the trip object with its stops, GPS readings, and other trip details.
                val savedTrip = Trip(
                    id = (SampleTrips.trips.maxOfOrNull { it.id } ?: 0) + 1,
                    name = tripName.ifBlank { "New Tracked Trip" },
                    location = primaryLocation,
                    description = "Recorded live on ${SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date())}",
                    startTime = startTimestamp,
                    endTime = endTimestamp,
                    isFavorite = false,
                    totalDistanceMeters = (recordedStops.size * 500).toDouble(),
                    totalDurationMinutes = maxOf(1L, (endTimestamp - startTimestamp) / 60000),
                    stops = modelStops,
                    gpss = recordedGpsList.toList(),
                    photos = emptyList()
                )

                SampleTrips.saveTrip(savedTrip)

                navController.navigate(Destination.HOME.route) {
                    popUpTo(Destination.HOME.route) { inclusive = true }
                }
            },
            onKeepRecording = {
                showEndTrip = false
            }
        )

    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Text(
                text = tripName,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedWalkingPerson(
                    color = Color.Red,
                    size = 28.dp
                )

                Text(
                    text = "Tracking...",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = recordedTime,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = purple,
                thickness = 2.dp
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                recordedStops.forEach { stop ->
                    TripStop(
                        number = stop.number,
                        time = stop.time,
                        location = stop.location,
                        duration = stop.duration,
                        onClick = {
                            // Encode the location name so it can safely be
                            // passed as part of the navigation route.
                            navController.navigate(
                                "location_details/${Uri.encode(stop.location)}"
                            )
                        }
                    )
                }

                WaitingForStop()
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    showEndTrip = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = lightPurple,
                    contentColor = purple
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "End Trip",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// Open Android's settings page for this app so the user can change permissions.
private fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

// Unwrap the Context until we find an Activity, if one is available.
private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
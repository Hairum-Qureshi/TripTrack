package com.example.triptrack.app_ui.screens

import android.net.Uri
import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.SystemClock
import android.provider.MediaStore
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
import com.example.triptrack.classes.ActiveTrackingManager
import com.example.triptrack.classes.SampleTrips
import com.example.triptrack.classes.Trip
import com.example.triptrack.classes.TripGPS
import com.example.triptrack.classes.TripPhoto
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
    val duration: Int,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

fun getPhotosTakenDuringTimeRange(
    context: Context,
    startTime: Long,
    endTime: Long
): List<String> {
    val photoUris = mutableListOf<String>()

    val mediaPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val hasMediaPermission = ContextCompat.checkSelfPermission(
        context,
        mediaPerm
    ) == PackageManager.PERMISSION_GRANTED

    if (!hasMediaPermission) {
        return photoUris
    }

    val projection = arrayOf(
        MediaStore.Images.Media._ID,
        MediaStore.Images.Media.DATE_TAKEN,
        MediaStore.Images.Media.DATE_ADDED
    )

    val minMs = startTime - (5 * 60 * 1000L)
    val maxMs = endTime + (5 * 60 * 1000L)

    val minSec = minMs / 1000L
    val maxSec = maxMs / 1000L

    val selection = """
        (${MediaStore.Images.Media.DATE_TAKEN} >= ? AND ${MediaStore.Images.Media.DATE_TAKEN} <= ?) OR
        (${MediaStore.Images.Media.DATE_TAKEN} >= ? AND ${MediaStore.Images.Media.DATE_TAKEN} <= ?) OR
        (${MediaStore.Images.Media.DATE_ADDED} >= ? AND ${MediaStore.Images.Media.DATE_ADDED} <= ?)
    """.trimIndent()

    val selectionArgs = arrayOf(
        minMs.toString(), maxMs.toString(),
        minSec.toString(), maxSec.toString(),
        minSec.toString(), maxSec.toString()
    )

    try {
        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    id
                )
                val uriStr = contentUri.toString()
                if (!photoUris.contains(uriStr)) {
                    photoUris.add(uriStr)
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    // Fallback: If time-range selection returned empty, check 10 most recent photos from MediaStore
    if (photoUris.isEmpty()) {
        try {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Images.Media.DATE_ADDED} DESC LIMIT 10"
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val dateTakenCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN)
                val dateAddedCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val dateTaken = if (dateTakenCol >= 0) cursor.getLong(dateTakenCol) else 0L
                    val dateAdded = if (dateAddedCol >= 0) cursor.getLong(dateAddedCol) else 0L

                    val timestampMs = when {
                        dateTaken > 1000000000000L -> dateTaken
                        dateTaken > 1000000000L -> dateTaken * 1000L
                        dateAdded > 1000000000000L -> dateAdded
                        dateAdded > 1000000000L -> dateAdded * 1000L
                        else -> 0L
                    }

                    if (timestampMs == 0L || (timestampMs in (minMs - 600000L)..(maxMs + 600000L))) {
                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            id
                        )
                        val uriStr = contentUri.toString()
                        if (!photoUris.contains(uriStr)) {
                            photoUris.add(uriStr)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    return photoUris
}

@Composable
fun TrackingMode(
    navController: NavController,
    tripName: String
) {
    val purple = Color(0xFF4F378B)
    val lightPurple = Color(0xFFE8DEF8)

    val context = LocalContext.current

    // Initialize or continue active tracking in ActiveTrackingManager
    LaunchedEffect(tripName) {
        if (!ActiveTrackingManager.isTrackingActive.value) {
            ActiveTrackingManager.startTracking(context, tripName)
        }
    }

    var showEndTrip by ActiveTrackingManager.showEndTrip
    val trackingStartTimeMillis = ActiveTrackingManager.trackingStartTimeMillis.longValue
    val recordedStops = ActiveTrackingManager.recordedStops
    val activeName = ActiveTrackingManager.activeTripName.value.ifBlank { tripName }

    val recordedTime = Timer(
        isPaused = showEndTrip,
        startTimeMillis = trackingStartTimeMillis
    )

    var permissionDeniedCount by rememberSaveable { mutableIntStateOf(0) }

    val mediaPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var hasMediaPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                mediaPermission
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
                hasMediaPermission = ContextCompat.checkSelfPermission(
                    context,
                    mediaPermission
                ) == PackageManager.PERMISSION_GRANTED

                if (hasPermission && ActiveTrackingManager.isTrackingActive.value) {
                    ActiveTrackingManager.startGpsUpdates(context)
                }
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
        hasMediaPermission = permissions[mediaPermission] == true
        if (!isGranted) {
            permissionDeniedCount++
        } else if (ActiveTrackingManager.isTrackingActive.value) {
            ActiveTrackingManager.startGpsUpdates(context)
        }
    }

    // Run when this screen first enters composition and ask for permission if needed.
    LaunchedEffect(Unit) {
        if (!hasPermission || !hasMediaPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    mediaPermission
                )
            )
        } else if (ActiveTrackingManager.isTrackingActive.value) {
            ActiveTrackingManager.startGpsUpdates(context)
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
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                mediaPermission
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
                ActiveTrackingManager.endTrackingAndSave(context)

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
                text = activeName,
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
                    fontWeight = FontWeight.Bold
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

// Had some help with AI
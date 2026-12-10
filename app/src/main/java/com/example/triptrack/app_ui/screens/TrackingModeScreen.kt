package com.example.triptrack.app_ui.screens

import android.net.Uri
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.triptrack.app_ui.screens.components.AnimatedWalkingPerson
import com.example.triptrack.app_ui.screens.components.TripStop
import com.example.triptrack.app_ui.screens.components.WaitingForStop
import com.example.triptrack.app_ui.screens.components.Timer
import com.example.triptrack.enums.Destination
import kotlinx.coroutines.delay

data class RecordedStopData(
    val number: Int,
    val time: String,
    val location: String,
    val duration: Int,
    val triggerMillis: Long = 0L
)

private val allCampusStops = listOf(
    RecordedStopData(1, "11:30am", "Gore Hall", 3, triggerMillis = 3_000L),
    RecordedStopData(2, "12:34pm", "Purnell Hall", 4, triggerMillis = 12_000L),
    RecordedStopData(3, "1:14pm", "Smith Hall", 9, triggerMillis = 21_000L),
    RecordedStopData(4, "1:29pm", "Kirkbride Hall", 11, triggerMillis = 30_000L)
)

@Composable
fun TrackingMode(
    navController: NavController,
    tripName: String
) {
    val purple = Color(0xFF4F378B)
    val lightPurple = Color(0xFFE8DEF8)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    var showEndTrip by remember {
        mutableStateOf(false)
    }

    val trackingStartTimeMillis by rememberSaveable {
        mutableLongStateOf(SystemClock.elapsedRealtime())
    }

    var recordedStops by remember {
        mutableStateOf(listOf<RecordedStopData>())
    }

    val recordedTime = Timer(
        isPaused = showEndTrip,
        startTimeMillis = trackingStartTimeMillis
    )

    // ------

    val context = LocalContext.current

    val locationManager = remember {
        context.getSystemService(Context.LOCATION_SERVICE)
                as LocationManager
    }

    var latitude by remember {
        mutableDoubleStateOf(0.0)
    }

    var longitude by remember {
        mutableDoubleStateOf(0.0)
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasPermission =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }

    DisposableEffect(hasPermission, showEndTrip) {
        val listener = LocationListener { location ->
            latitude = location.latitude
            longitude = location.longitude
        }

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

    // ------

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
//            recordedStops.forEach { stop ->
//                TripStop(
//                    number = stop.number,
//                    time = stop.time,
//                    location = stop.location,
//                    duration = stop.duration,
//                    onClick = {
//                        navController.navigate("location_details/${Uri.encode(stop.location)}")
//                    }
//                )
//            }

            Text("Latitude: $latitude")
            Text("Longitude: $longitude")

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
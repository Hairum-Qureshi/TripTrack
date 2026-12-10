package com.example.triptrack.app_ui.screens

import android.net.Uri
import android.Manifest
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.triptrack.app_ui.screens.components.AnimatedWalkingPerson
import com.example.triptrack.app_ui.screens.components.TripStop
import com.example.triptrack.app_ui.screens.components.WaitingForStop
import com.example.triptrack.app_ui.screens.components.Timer
import com.example.triptrack.enums.Destination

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

    val recordedTime = Timer(isPaused = showEndTrip)

    val recordedLocations = listOf(
        "Independence Hall",
        "Museum of Art"
    )

    val visitingMinutes = 40 + 160

    BackHandler(enabled = showEndTrip) {
        showEndTrip = false
    }

    if (showEndTrip) {
        EndTripScreen(
            locations = recordedLocations,
            recordedTime = recordedTime,
            visitingMinutes = visitingMinutes,
            onEndAndSave = {
                // TODO: Save recorded trip data

                navController.popBackStack(
                    Destination.HOME.route,
                    inclusive = false
                )
            },
            onKeepRecording = {
                showEndTrip = false
            }
        )

        return
    }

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
            TripStop(
                number = 1,
                time = "10:20am",
                location = "Independence Hall",
                duration = 40,
                onClick = {
                    navController.navigate("location_details/${Uri.encode("Independence Hall")}")
                }
            )

            TripStop(
                number = 2,
                time = "12:30pm",
                location = "Museum of Art",
                duration = 160,
                onClick = {
                    navController.navigate("location_details/${Uri.encode("Museum of Art")}")
                }
            )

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
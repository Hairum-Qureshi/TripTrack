package com.example.triptrack.app_ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.triptrack.app_ui.screens.components.ScreenHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun StartNewTrip(
    navController: NavController,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val tripName = rememberTextFieldState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        Log.d("TripTrackLocation", "Location permission result -> Fine: $fineGranted, Coarse: $coarseGranted")

        navController.navigate("tracking_mode/${Uri.encode(tripName.text as String?)}")
    }
    val dateRangePickerState = rememberDateRangePickerState()

    var showDatePicker by remember { mutableStateOf(false) }
    var hasTripLength by remember { mutableStateOf(false) }
    var shareWithFriends by remember { mutableStateOf(false) }

    var startDate by remember { mutableStateOf<Long?>(null) }
    var endDate by remember { mutableStateOf<Long?>(null) }

    val purple = Color(0xFF6750A4)
    val lightPurple = Color(0xFFE8DEF8)
    val darkPurple = Color(0xFF4F378B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {

        ScreenHeader("Start a New Trip:", navController)

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Trip Name:",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                state = tripName,
                placeholder = {
                    Text(
                        text = "Enter Trip Name (Location, Event, etc.)",
                        fontSize = 14.sp
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = lightPurple,
                    unfocusedContainerColor = lightPurple,
                    focusedBorderColor = purple,
                    unfocusedBorderColor = darkPurple,
                    cursorColor = purple
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                onKeyboardAction = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Trip Length:",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Set Trip Dates?",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )

                Switch(
                    checked = hasTripLength,
                    onCheckedChange = { hasTripLength = it },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = purple,
                        checkedThumbColor = Color.White
                    )
                )
            }

            if (hasTripLength) {
                OutlinedButton(
                    onClick = {
                        dateRangePickerState.setSelection(
                            startDate,
                            endDate
                        )
                        showDatePicker = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = darkPurple
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text(
                        text = if (startDate != null && endDate != null)
                            "${formatTripDate(startDate!!)} - " +
                                    formatTripDate(endDate!!)
                        else
                            "Select Date Range",
                        fontSize = 15.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Share with Friends?",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )

            Switch(
                checked = shareWithFriends,
                onCheckedChange = { shareWithFriends = it },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = purple,
                    checkedThumbColor = Color.White
                )
            )
        }

        Button(
            onClick = {
                keyboardController?.hide()
                focusManager.clearFocus()

                val finePermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                val coarsePermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                if (finePermission || coarsePermission) {
                    Log.d("TripTrackLocation", "Permissions already granted. Fine: $finePermission, Coarse: $coarsePermission")
                    navController.navigate("tracking_mode/${Uri.encode(tripName.text as String?)}")
                } else {
                    Log.d("TripTrackLocation", "Requesting location permissions from user...")
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            enabled = tripName.text.isNotBlank() &&
                    (!hasTripLength ||
                            (startDate != null && endDate != null)),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = lightPurple,
                contentColor = darkPurple,
                disabledContainerColor = lightPurple.copy(alpha = 0.5f),
                disabledContentColor = darkPurple.copy(alpha = 0.5f)
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 1.dp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AddCircle,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "Start Traveling!",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = dateRangePickerState
                        .selectedEndDateMillis != null,
                    onClick = {
                        startDate = dateRangePickerState
                            .selectedStartDateMillis

                        endDate = dateRangePickerState
                            .selectedEndDateMillis

                        showDatePicker = false
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false }
                ) {
                    Text("Cancel")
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

private fun formatTripDate(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "MMM d, yyyy",
        Locale.getDefault()
    )

    formatter.timeZone = TimeZone.getTimeZone("UTC")

    return formatter.format(Date(timestamp))
}

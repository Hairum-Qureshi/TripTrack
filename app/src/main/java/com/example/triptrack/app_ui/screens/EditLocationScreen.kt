package com.example.triptrack.app_ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.triptrack.classes.SampleTrips
import com.example.triptrack.classes.TripStop
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditLocationDetailsScreen(
    modifier: Modifier = Modifier,
    locationName: String = "Independence Hall",
    onBack: () -> Unit = {}
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val (existingStop, existingTrip) = remember(locationName) {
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

    val formattedTime = remember(existingStop.arrivalTime) {
        if (existingStop.arrivalTime > 0) {
            val sdf = SimpleDateFormat("h:mm a", Locale.US)
            sdf.format(Date(existingStop.arrivalTime))
        } else "10:20 AM"
    }

    val initialTimeParts = remember(formattedTime) { parseTo24HourAndMinute(formattedTime) }

    val timePickerState = rememberTimePickerState(
        initialHour = initialTimeParts.first,
        initialMinute = initialTimeParts.second,
        is24Hour = false
    )

    var showTimePickerDialog by remember { mutableStateOf(false) }

    val formattedSelectedTime = remember(timePickerState.hour, timePickerState.minute) {
        format12HourTime(timePickerState.hour, timePickerState.minute)
    }

    var stopNameInput by remember(existingStop) { mutableStateOf(existingStop.name) }
    var tagInput by remember(existingStop) { mutableStateOf(existingStop.address ?: existingTrip.name) }
    var noteInput by remember(existingStop) { mutableStateOf(existingStop.note) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                text = "Edit Location Details",
                fontSize = 16.sp,
                color = Color.Gray
            )
        }

        // Subheader Titles
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Editing Details for ${existingStop.name}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        // Card Container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Location Name:",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                OutlinedTextField(
                    value = stopNameInput,
                    onValueChange = { stopNameInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.LightGray,
                        unfocusedBorderColor = Color.LightGray
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    )
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Tag / Address:",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                OutlinedTextField(
                    value = tagInput,
                    onValueChange = { tagInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.LightGray,
                        unfocusedBorderColor = Color.LightGray
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    )
                )
            }

            // Field: Time Picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Time:",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                        .clickable { showTimePickerDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = formattedSelectedTime,
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                }
            }

            // Field: Note
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Note:",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.LightGray,
                        unfocusedBorderColor = Color.LightGray
                    ),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Save Details Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = ICON_PURPLE, shape = RoundedCornerShape(12.dp))
                    .clickable {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        SampleTrips.updateStop(
                            oldStopName = locationName,
                            newStopName = stopNameInput,
                            newAddress = tagInput,
                            newNote = noteInput,
                            newTime = formattedSelectedTime
                        )
                        onBack()
                    }
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Save Details",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }

            // Cancel Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color(0xFFB3261E), shape = RoundedCornerShape(12.dp))
                    .clickable {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        onBack()
                    }
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Cancel",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }

    if (showTimePickerDialog) {
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            confirmButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text("OK", color = ICON_PURPLE, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            }
        )
    }
}

// convert 12-hour formatted time strings (e.g. "2:30 PM") into 24-hour values for the TimePicker
private fun parseTo24HourAndMinute(timeStr: String): Pair<Int, Int> {
    try {
        val parts = timeStr.trim().split(" ", ":")
        if (parts.size >= 3) {
            var h = parts[0].toIntOrNull() ?: 10
            val m = parts[1].toIntOrNull() ?: 20
            val isPm = parts[2].equals("PM", ignoreCase = true)
            if (isPm && h < 12) h += 12
            if (!isPm && h == 12) h = 0
            return Pair(h, m)
        }
    } catch (_: Exception) {
        // ignore
    }
    return Pair(10, 20)
}

private fun format12HourTime(hour24: Int, minute: Int): String {
    val amPm = if (hour24 >= 12) "PM" else "AM"
    var hour12 = hour24 % 12
    if (hour12 == 0) hour12 = 12
    return "$hour12:${String.format(Locale.US, "%02d", minute)} $amPm"
}

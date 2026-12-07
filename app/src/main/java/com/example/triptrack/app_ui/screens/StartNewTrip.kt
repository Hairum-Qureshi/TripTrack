package com.example.triptrack.app_ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun StartNewTrip() {
    val tripName = rememberTextFieldState()
    val dateRangePickerState = rememberDateRangePickerState()

    var showDatePicker by remember { mutableStateOf(false) }
    var hasTripLength by remember { mutableStateOf(false) }
    var shareWithFriends by remember { mutableStateOf(false) }

    var startDate by remember { mutableStateOf<Long?>(null) }
    var endDate by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = 40.dp,
                start = 30.dp,
                end = 30.dp,
                bottom = 40.dp
            ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Start a New Trip",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            state = tripName,
            label = { Text("Enter Trip Name") },
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        Text(
            text = "Trip Length",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Set Trip Dates")

            Switch(
                checked = hasTripLength,
                onCheckedChange = { hasTripLength = it }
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (startDate != null && endDate != null)
                        "${formatTripDate(startDate!!)} - ${formatTripDate(endDate!!)}"
                    else
                        "Select Date Range"
                )
            }
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Share with Friends")

            Switch(
                checked = shareWithFriends,
                onCheckedChange = { shareWithFriends = it }
            )
        }

        Button(
            onClick = {
                // TODO: Start tracking the trip
            },
            enabled = tripName.text.isNotBlank() &&
                    (!hasTripLength ||
                            (startDate != null && endDate != null)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start Traveling")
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
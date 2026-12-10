package com.example.triptrack.classes

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Trip(
    val id: Int,
    val name: String,
    val location: String,
    val description: String = "",
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long?,
    val isFavorite: Boolean = false,

    val totalDistanceMeters: Double = 0.0,
    val totalDurationMinutes: Long = 0,

    // Related trip data
    val stops: List<TripStop> = emptyList(),
    val gpss: List<TripGPS> = emptyList(),
    val photos: List<TripPhoto> = emptyList()
) {
    val formattedDate: String
        get() {
            val sdf = SimpleDateFormat("MMM. d, yyyy", Locale.US)
            return sdf.format(Date(startTime))
        }

    val year: String
        get() {
            val sdf = SimpleDateFormat("yyyy", Locale.US)
            return sdf.format(Date(startTime))
        }
}
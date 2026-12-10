package com.example.triptrack.classes

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Trip(
    var id: Int,
    var name: String,
    var location: String,
    var description: String = "",
    var startTime: Long = System.currentTimeMillis(),
    var endTime: Long? = null,
    var isFavorite: Boolean = false,

    var totalDistanceMeters: Double = 0.0,
    var totalDurationMinutes: Long = 0,

    // Related trip data
    var stops: List<TripStop> = emptyList(),
    var gpss: List<TripGPS> = emptyList(),
    var photos: List<TripPhoto> = emptyList()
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

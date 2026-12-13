package com.example.triptrack.classes

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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
            // force UTC so dates match the stored timestamp regardless of local timezone
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val startStr = sdf.format(Date(startTime))
            val end = endTime
            return if (end != null && end != startTime) {
                val endStr = sdf.format(Date(end))
                "$startStr - $endStr"
            } else {
                startStr
            }
        }

    val year: String
        get() {
            val sdf = SimpleDateFormat("yyyy", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            return sdf.format(Date(startTime))
        }
}

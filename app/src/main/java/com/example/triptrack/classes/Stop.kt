package com.example.triptrack.classes

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

data class TripStop(
    var name: String,
    var address: String? = null,
    var startTime: Long = System.currentTimeMillis(),
    var endTime: Long? = null,
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var note: String = "",
    var photos: List<String> = emptyList()
) {
    // Secondary constructor for compatibility with arrivalTime, departureTime, and duration
    constructor(
        name: String,
        address: String? = null,
        arrivalTime: Long,
        departureTime: Long? = null,
        duration: Duration = Duration.ZERO,
        latitude: Double = 0.0,
        longitude: Double = 0.0,
        note: String = "",
        photos: List<String> = emptyList()
    ) : this(
        name = name,
        address = address,
        startTime = arrivalTime,
        endTime = departureTime ?: if (duration > Duration.ZERO) arrivalTime + duration.inWholeMilliseconds else null,
        latitude = latitude,
        longitude = longitude,
        note = note,
        photos = photos
    )

    // Property alias for arrivalTime
    var arrivalTime: Long
        get() = startTime
        set(value) {
            startTime = value
        }

    // Property alias for departureTime
    var departureTime: Long?
        get() = endTime
        set(value) {
            endTime = value
        }

    // Duration calculated in minutes from startTime and endTime
    val durationMinutes: Long
        get() {
            val end = endTime
            return if (end != null && end > startTime) {
                (end - startTime) / (1000 * 60)
            } else {
                0L
            }
        }

    // Duration property returning Kotlin Duration
    val duration: Duration
        get() = durationMinutes.minutes
}

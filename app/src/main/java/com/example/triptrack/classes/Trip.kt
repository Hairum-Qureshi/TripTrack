package com.example.triptrack.classes

class Trip(
    val id: Int,
    val name: String,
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
)
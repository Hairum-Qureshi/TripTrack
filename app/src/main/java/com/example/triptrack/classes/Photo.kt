package com.example.triptrack.classes

class TripPhoto(
    val sourceString: String,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double?,
    val longitude: Double?,
    val stopId: TripStop?,
    val caption: String = ""
)
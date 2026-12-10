package com.example.triptrack.classes

data class TripGPS(
    var data: Int = 0,
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var timestamp: Long = System.currentTimeMillis()
)

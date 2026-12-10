package com.example.triptrack.classes

data class TripPhoto(
    var sourceString: String,
    var timestamp: Long = System.currentTimeMillis(),
    var latitude: Double? = null,
    var longitude: Double? = null,
    var stopId: TripStop? = null,
    var caption: String = ""
)

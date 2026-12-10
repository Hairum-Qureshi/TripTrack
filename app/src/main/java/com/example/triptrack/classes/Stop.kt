package com.example.triptrack.classes

import kotlin.time.Duration

data class TripStop(
    var name: String,
    var address: String? = null,
    var arrivalTime: Long,
    var departureTime: Long? = null,
    var duration: Duration,
    var note: String = "",
    var photos: List<String> = emptyList()
)

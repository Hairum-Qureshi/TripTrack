package com.example.triptrack.classes

import kotlin.time.Duration

class TripStop(
    val name: String,
    val address: String? = null,
    val arrivalTime: Long,
    val departureTime: Long? = null,
    val duration: Duration,
    val note: String = "",
    val photos: List<String> = emptyList()
)
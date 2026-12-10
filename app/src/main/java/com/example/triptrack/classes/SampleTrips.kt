package com.example.triptrack.classes

import androidx.compose.runtime.mutableStateListOf
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

object SampleTrips {
    val trips = mutableStateListOf<Trip>(
        Trip(
            id = 1,
            name = "Philly Trip",
            location = "Philadelphia, PA",
            description = "Historic trip exploring Philly landmarks and markets.",
            startTime = 1728734400000L, // Oct 12, 2024
            endTime = 1728770400000L,
            isFavorite = true,
            totalDistanceMeters = 15400.0,
            totalDurationMinutes = 600,
            stops = listOf(
                TripStop(
                    name = "Independence Hall",
                    address = "520 Chestnut St, Philadelphia, PA",
                    arrivalTime = 1728734400000L,
                    departureTime = 1728741600000L,
                    duration = 2.hours,
                    note = "Birthplace of the United States Declaration of Independence."
                ),
                TripStop(
                    name = "Liberty Bell",
                    address = "526 Market St, Philadelphia, PA",
                    arrivalTime = 1728743400000L,
                    departureTime = 1728747000000L,
                    duration = 1.hours,
                    note = "Famous symbol of American liberty."
                ),
                TripStop(
                    name = "Reading Terminal Market",
                    address = "51 N 12th St, Philadelphia, PA",
                    arrivalTime = 1728750600000L,
                    departureTime = 1728757800000L,
                    duration = 2.hours,
                    note = "Historic public market with amazing food."
                )
            ),
            gpss = listOf(TripGPS(1), TripGPS(2)),
            photos = listOf(
                TripPhoto(
                    sourceString = "https://media.istockphoto.com/id/2152776145/photo/philadelphia-busy-downtown-traffic.jpg?s=612x612&w=0&k=20&c=K4wBHkwQKZ5iV9H3I5hW0EhNyoNO1h1srBLWvhHVgLg=",
                    latitude = 39.9489,
                    longitude = -75.1500,
                    stopId = null,
                    caption = "Philadelphia Downtown"
                ),
                TripPhoto(
                    sourceString = "https://images.unsplash.com/photo-1618312776768-c5926372a2f5?q=80&w=1170&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D",
                    latitude = 39.9489,
                    longitude = -75.1500,
                    stopId = null,
                    caption = "Love Sign"
                ),
                TripPhoto(
                    sourceString = "https://images.unsplash.com/photo-1544295699-624f04212074?q=80&w=1632&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D",
                    latitude = 39.9489,
                    longitude = -75.1500,
                    stopId = null,
                    caption = "Schuylkill River"
                )
            )
        ),
        Trip(
            id = 2,
            name = "New York Trip",
            location = "New York, NY",
            description = "Touring iconic Manhattan spots.",
            startTime = 1713873600000L, // Apr 23, 2024
            endTime = 1713916800000L,
            isFavorite = false,
            totalDistanceMeters = 28500.0,
            totalDurationMinutes = 720,
            stops = listOf(
                TripStop(
                    name = "Times Square",
                    address = "Manhattan, NY 10036",
                    arrivalTime = 1713873600000L,
                    departureTime = 1713879000000L,
                    duration = 90.minutes,
                    note = "Bright lights and big crowds."
                ),
                TripStop(
                    name = "Central Park",
                    address = "New York, NY",
                    arrivalTime = 1713882600000L,
                    departureTime = 1713893400000L,
                    duration = 3.hours,
                    note = "Stroll around the reservoir."
                ),
                TripStop(
                    name = "Brooklyn Bridge",
                    address = "Brooklyn Bridge, New York, NY",
                    arrivalTime = 1713897000000L,
                    departureTime = 1713904200000L,
                    duration = 2.hours,
                    note = "Scenic view of Manhattan skyline."
                ),
                TripStop(
                    name = "Empire State Building",
                    address = "20 W 34th St, New York, NY",
                    arrivalTime = 1713906000000L,
                    departureTime = 1713913200000L,
                    duration = 2.hours
                ),
                TripStop(
                    name = "Grand Central Station",
                    address = "89 E 42nd St, New York, NY",
                    arrivalTime = 1713913200000L,
                    departureTime = 1713916800000L,
                    duration = 1.hours
                )
            ),
            gpss = listOf(TripGPS(1), TripGPS(2)),
            photos = listOf(
                TripPhoto(
                    sourceString = "https://images.pexels.com/photos/34103736/pexels-photo-34103736/free-photo-of-busy-street-view-in-midtown-manhattan-nyc.jpeg",
                    latitude = 40.7580,
                    longitude = -73.9855,
                    stopId = null,
                    caption = "Manhattan Street View"
                )
            )
        ),
        Trip(
            id = 3,
            name = "Washington DC Trip",
            location = "Washington, D.C.",
            description = "Visiting national monuments and museums.",
            startTime = 1604232000000L, // Nov 1, 2020
            endTime = 1604268000000L,
            isFavorite = true,
            totalDistanceMeters = 18200.0,
            totalDurationMinutes = 600,
            stops = listOf(
                TripStop(
                    name = "Lincoln Memorial",
                    address = "2 Lincoln Memorial Circle NW, Washington, DC",
                    arrivalTime = 1604232000000L,
                    duration = 90.minutes
                ),
                TripStop(
                    name = "Washington Monument",
                    address = "2 15th St NW, Washington, DC",
                    arrivalTime = 1604239200000L,
                    duration = 1.hours
                ),
                TripStop(
                    name = "White House",
                    address = "1600 Pennsylvania Avenue NW, Washington, DC",
                    arrivalTime = 1604246400000L,
                    duration = 1.hours
                ),
                TripStop(
                    name = "National Mall",
                    address = "Washington, DC",
                    arrivalTime = 1604253600000L,
                    duration = 150.minutes
                )
            ),
            gpss = emptyList(),
            photos = listOf(
                TripPhoto(
                    sourceString = "https://www.simplyawesometrips.com/wp-content/uploads/2024/12/US-Botanic-Garden-Capitol-Washington-DC.jpg",
                    latitude = 38.8899,
                    longitude = -77.0091,
                    stopId = null,
                    caption = "Washington DC Capitol"
                )
            )
        ),
        Trip(
            id = 4,
            name = "Baltimore Trip",
            location = "Baltimore, MD",
            description = "Waterfront and aquarium trip.",
            startTime = 1718452800000L, // June 15, 2024
            endTime = 1718488800000L,
            isFavorite = false,
            totalDistanceMeters = 9400.0,
            totalDurationMinutes = 360,
            stops = listOf(
                TripStop(
                    name = "Inner Harbor",
                    address = "Baltimore, MD",
                    arrivalTime = 1718452800000L,
                    duration = 2.hours
                ),
                TripStop(
                    name = "National Aquarium",
                    address = "501 E Pratt St, Baltimore, MD",
                    arrivalTime = 1718463600000L,
                    duration = 3.hours
                )
            ),
            gpss = emptyList(),
            photos = listOf(
                TripPhoto(
                    sourceString = "https://thumbs.dreamstime.com/b/baltimore-street-scene-high-rise-buildings-modern-towers-red-brick-facades-city-geometry-heart-downtown-392457602.jpg",
                    latitude = 39.2858,
                    longitude = -76.6083,
                    stopId = null,
                    caption = "Baltimore Inner Harbor"
                )
            )
        ),
        Trip(
            id = 5,
            name = "Boston Trip",
            location = "Boston, MA",
            description = "Walking the historic Freedom Trail.",
            startTime = 1596888000000L, // Aug 8, 2020
            endTime = 1596924000000L,
            isFavorite = false,
            totalDistanceMeters = 12300.0,
            totalDurationMinutes = 480,
            stops = listOf(
                TripStop(
                    name = "Boston Common",
                    address = "139 Tremont St, Boston, MA",
                    arrivalTime = 1596888000000L,
                    duration = 90.minutes
                ),
                TripStop(
                    name = "Freedom Trail",
                    address = "Boston, MA",
                    arrivalTime = 1596895200000L,
                    duration = 3.hours
                ),
                TripStop(
                    name = "Quincy Market",
                    address = "206 S Market St, Boston, MA",
                    arrivalTime = 1596906000000L,
                    duration = 2.hours
                )
            ),
            gpss = emptyList(),
            photos = listOf(
                TripPhoto(
                    sourceString = "https://thumbs.dreamstime.com/b/boston-massachusetts-usa-october-view-street-downtown-city-boston-massachusetts-view-street-327492433.jpg",
                    latitude = 42.3601,
                    longitude = -71.0589,
                    stopId = null,
                    caption = "Boston Downtown Street"
                )
            )
        )
    )

    fun saveTrip(trip: Trip) {
        trips.add(0, trip)
    }

    fun updateTrip(
        oldName: String,
        newName: String,
        newLocation: String,
        newStartTime: Long? = null,
        newEndTime: Long? = null
    ) {
        val index = trips.indexOfFirst { it.name.equals(oldName, ignoreCase = true) }
        if (index != -1) {
            val trip = trips[index]
            trip.name = newName
            trip.location = newLocation
            if (newStartTime != null) {
                trip.startTime = newStartTime
            }
            trip.endTime = newEndTime
            trips[index] = trip // Triggers Compose list recomposition
        }
    }

    fun toggleFavorite(tripName: String) {
        val index = trips.indexOfFirst { it.name.equals(tripName, ignoreCase = true) }
        if (index != -1) {
            val oldTrip = trips[index]
            trips[index] = oldTrip.copy(isFavorite = !oldTrip.isFavorite)
        }
    }

    fun deleteTrip(tripName: String) {
        trips.removeAll { it.name.equals(tripName, ignoreCase = true) }
    }

    fun updateStop(
        oldStopName: String,
        newStopName: String,
        newAddress: String?,
        newNote: String,
        newTime: String? = null
    ) {
        for (i in trips.indices) {
            val stop = trips[i].stops.find { it.name.equals(oldStopName, ignoreCase = true) }
            if (stop != null) {
                stop.name = newStopName
                stop.address = newAddress
                stop.note = newNote
                if (!newTime.isNullOrBlank()) {
                    try {
                        val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.US)
                        val parsed = sdf.parse(newTime)
                        if (parsed != null) {
                            val cal = java.util.Calendar.getInstance()
                            val timeCal = java.util.Calendar.getInstance().apply { time = parsed }
                            cal.set(java.util.Calendar.HOUR_OF_DAY, timeCal.get(java.util.Calendar.HOUR_OF_DAY))
                            cal.set(java.util.Calendar.MINUTE, timeCal.get(java.util.Calendar.MINUTE))
                            stop.arrivalTime = cal.timeInMillis
                        }
                    } catch (_: Exception) {
                        // ignore
                    }
                }
                trips[i] = trips[i] // Triggers Compose list recomposition
                break
            }
        }
    }

    fun deleteStop(stopName: String) {
        for (i in trips.indices) {
            val trip = trips[i]
            if (trip.stops.any { it.name.equals(stopName, ignoreCase = true) }) {
                val updatedStops = trip.stops.filterNot { it.name.equals(stopName, ignoreCase = true) }
                trips[i] = trip.copy(stops = updatedStops)
                break
            }
        }
    }
}

package com.example.triptrack.classes

import android.content.Context
import android.location.LocationListener
import android.location.LocationManager
import android.os.SystemClock
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import com.example.triptrack.app_ui.screens.Coords
import com.example.triptrack.app_ui.screens.RecordedStopData
import com.example.triptrack.app_ui.screens.getPhotosTakenDuringTimeRange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

// ActiveTrackingManager is a global singleton (object) that manages live GPS trip tracking. By keeping tracking state in a global object instead of inside a single screen, the user can switch between app tabs (Home, Map, Trips, Settings) without interrupting
object ActiveTrackingManager {
    var isTrackingActive = mutableStateOf(false)
    var activeTripName = mutableStateOf("New Tracked Trip")
    var trackingStartTimeMillis = mutableLongStateOf(0L)
    var showEndTrip = mutableStateOf(false)
    val recordedStops = mutableStateListOf<RecordedStopData>()
    val recordedGpsList = mutableStateListOf<TripGPS>()
    var currentStopName = mutableStateOf<String?>(null)
    var arrivalTime = mutableLongStateOf(0L)
    var latitude = mutableDoubleStateOf(0.0)
    var longitude = mutableDoubleStateOf(0.0)

    private var locationManager: LocationManager? = null

    private var locationListener: LocationListener? = null

    private val coordsToStopNames = mapOf<Coords, String>(
        Coords(39.680696584813376, -75.75304218976858) to "Gore Hall",
        Coords(39.680625398838075, -75.75540970141428) to "Purnell Hall",
        Coords(39.68081531138204, -75.75426171602537) to "Smith Hall",
        Coords(39.68146625200959, -75.75426524830945) to "Kirkbride Hall"
    )

    // This function starts a brand new live tracking session and it clears old recorded data and starts receiving GPS location updates.
    fun startTracking(context: Context, tripName: String) {
        val name = tripName.ifBlank { "University of Delaware Trip" }
        activeTripName.value = name

        trackingStartTimeMillis.longValue = SystemClock.elapsedRealtime()
        isTrackingActive.value = true
        showEndTrip.value = false

        currentStopName.value = null
        arrivalTime.longValue = 0L
        latitude.doubleValue = 0.0
        longitude.doubleValue = 0.0

        recordedStops.clear()
        recordedGpsList.clear()

        startGpsUpdates(context)
    }

    fun startGpsUpdates(context: Context) {
        if (locationListener != null) return

        val lm = context.applicationContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
        locationManager = lm

        val listener = LocationListener { location ->
            latitude.doubleValue = location.latitude
            longitude.doubleValue = location.longitude

            recordedGpsList.add(
                TripGPS(
                    data = recordedGpsList.size + 1,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    timestamp = location.time
                )
            )

            val currentTime = location.time

            // check if current GPS location is within ~30 meters of a known campus building
            val stopEntry = coordsToStopNames.entries.find { (coords, _) ->
                abs(coords.lat - location.latitude) <= 0.0003 &&
                        abs(coords.long - location.longitude) <= 0.0003
            }
            val stopName = stopEntry?.value

            if (stopName != currentStopName.value) {
                currentStopName.value = stopName
                arrivalTime.longValue = currentTime

                if (stopName != null && stopEntry != null) {
                    val alreadyRecorded = recordedStops.any { it.location == stopName }
                    if (!alreadyRecorded) {
                        recordedStops.add(
                            RecordedStopData(
                                number = recordedStops.size + 1,
                                time = SimpleDateFormat("h:mma", Locale.US).format(Date(currentTime)),
                                location = stopName,
                                duration = 0,
                                latitude = stopEntry.key.lat,
                                longitude = stopEntry.key.long
                            )
                        )
                    }
                }
            }

            if (stopName != null) {
                val durationMinutes = ((currentTime - arrivalTime.longValue) / 60000).toInt()
                val index = recordedStops.indexOfFirst { it.location == stopName }
                if (index != -1) {
                    recordedStops[index] = recordedStops[index].copy(duration = durationMinutes)
                }
            }
        }

        locationListener = listener

        try {
            lm.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000L,
                0f,
                listener
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun stopGpsUpdates() {
        locationListener?.let {
            locationManager?.removeUpdates(it)
        }
        locationListener = null
    }

    fun endTrackingAndSave(context: Context) {
        stopGpsUpdates()

        val endTimestamp = System.currentTimeMillis()
        val elapsed = SystemClock.elapsedRealtime() - trackingStartTimeMillis.longValue
        // calculate real wall-clock start time from monotonic elapsed time
        val startTimestamp = if (trackingStartTimeMillis.longValue > 0 && elapsed > 0) {
            System.currentTimeMillis() - elapsed
        } else {
            endTimestamp - (recordedStops.sumOf { it.duration } * 60 * 1000L)
        }

        val modelStops = recordedStops.map { stopData ->
            val stopStart = startTimestamp + (stopData.number * 60 * 1000L)
            val stopEnd = stopStart + (maxOf(1, stopData.duration) * 60 * 1000L)

            val autoPhotos = getPhotosTakenDuringTimeRange(
                context,
                stopStart - 120000L,
                stopEnd + 120000L
            )

            TripStop(
                name = stopData.location,
                address = "${stopData.location}, Newark, DE",
                startTime = stopStart,
                endTime = stopEnd,
                latitude = if (stopData.latitude != 0.0) stopData.latitude else 39.6807,
                longitude = if (stopData.longitude != 0.0) stopData.longitude else -75.7530,
                note = "Recorded live during ${activeTripName.value}",
                photos = autoPhotos
            )
        }

        // This is the fallback where if no recognized campus stops were logged, create Start/End point stops
        val finalStops = if (modelStops.isNotEmpty()) modelStops else {
            if (recordedGpsList.isNotEmpty()) {
                val firstGps = recordedGpsList.first()
                val lastGps = recordedGpsList.last()

                val autoPhotos = getPhotosTakenDuringTimeRange(
                    context,
                    startTimestamp - 120000L,
                    endTimestamp + 120000L
                )

                listOf(
                    TripStop(
                        name = "Start Point",
                        address = String.format(Locale.US, "%.4f, %.4f", firstGps.latitude, firstGps.longitude),
                        startTime = startTimestamp,
                        endTime = startTimestamp + 60000,
                        latitude = firstGps.latitude,
                        longitude = firstGps.longitude,
                        note = "Trip start point",
                        photos = autoPhotos
                    ),
                    TripStop(
                        name = "End Point",
                        address = String.format(Locale.US, "%.4f, %.4f", lastGps.latitude, lastGps.longitude),
                        startTime = endTimestamp - 60000,
                        endTime = endTimestamp,
                        latitude = lastGps.latitude,
                        longitude = lastGps.longitude,
                        note = "Trip end point"
                    )
                )
            } else emptyList()
        }

        val overallTripPhotoUris = getPhotosTakenDuringTimeRange(
            context,
            startTimestamp - 120000L,
            endTimestamp + 120000L
        )

        val overallTripPhotos = overallTripPhotoUris.map { uriString ->
            TripPhoto(
                sourceString = uriString,
                latitude = recordedStops.firstOrNull()?.latitude ?: 39.6807,
                longitude = recordedStops.firstOrNull()?.longitude ?: -75.7530,
                stopId = null,
                caption = "Photo taken during ${activeTripName.value}"
            )
        }

        val tripLocation = "University of Delaware, Newark, DE"

        val savedTrip = Trip(
            id = (SampleTrips.trips.maxOfOrNull { it.id } ?: 0) + 1,
            name = activeTripName.value.ifBlank { "University of Delaware Trip" },
            location = tripLocation,
            description = "Recorded live at University of Delaware, Newark, DE on ${SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date())}",
            startTime = startTimestamp,
            endTime = endTimestamp,
            isFavorite = false,
            totalDistanceMeters = maxOf(500.0, (recordedGpsList.size * 50).toDouble()),
            totalDurationMinutes = maxOf(1L, (endTimestamp - startTimestamp) / 60000),
            stops = finalStops,
            gpss = recordedGpsList.toList(),
            photos = overallTripPhotos
        )

        SampleTrips.saveTrip(savedTrip)

        isTrackingActive.value = false
        showEndTrip.value = false
    }

    fun cancelTracking() {
        stopGpsUpdates()
        isTrackingActive.value = false
        showEndTrip.value = false
    }
}

// Had help with AI

package com.example.triptrack.app_ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil3.compose.AsyncImage
import com.example.triptrack.OsmBridge
import com.example.triptrack.classes.SampleTrips
import com.example.triptrack.classes.Trip
import com.example.triptrack.classes.TripStop

private val darkPurple = Color(0xFF4F378B)

@SuppressLint("JavascriptInterface", "SetJavaScriptEnabled")
@Composable
private fun OpenStreetMapTripView(
    trip: Trip,
    selectedStopNumber: Int,
    onStopSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val bridge = remember {
        OsmBridge(onStopSelected)
    }

    val stopsJson = remember(trip) {
        val stopsList = trip.stops.mapIndexed { index, stop ->
            val safeName = stop.name.replace("\"", "\\\"")
            """{"number":${index + 1},"lat":${stop.latitude},"lng":${stop.longitude},"name":"$safeName"}"""
        }
        "[${stopsList.joinToString(",")}]"
    }

    val gpsJson = remember(trip) {
        val gpsList = trip.gpss.filter { it.latitude != 0.0 && it.longitude != 0.0 }.map { gps ->
            """{"lat":${gps.latitude},"lng":${gps.longitude}}"""
        }
        "[${gpsList.joinToString(",")}]"
    }

    LaunchedEffect(selectedStopNumber, webViewRef) {
        // tell Leaflet in JavaScript to highlight and center the clicked stop pin
        webViewRef?.evaluateJavascript("highlightPin($selectedStopNumber);", null)
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                addJavascriptInterface(bridge, "Android")

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        evaluateJavascript("loadTripData('$stopsJson', '$gpsJson');", null)
                        if (selectedStopNumber > 0) {
                            evaluateJavascript("highlightPin($selectedStopNumber);", null)
                        }
                    }
                }

                loadUrl("file:///android_asset/osm_review_map.html")
                webViewRef = this
            }
        },
        update = { _ ->
            webViewRef?.evaluateJavascript("loadTripData('$stopsJson', '$gpsJson');", null)
        }
    )
}

@Composable
fun ReviewTripPathScreen(
    tripName: String,
    onBack: () -> Unit,
    onLocationClick: ((String) -> Unit)? = null
) {
    val trip = remember(tripName) {
        SampleTrips.trips.find { it.name.equals(tripName, ignoreCase = true) }
            ?: SampleTrips.trips.first()
    }

    var selectedStop by remember { mutableStateOf<TripStop?>(null) }
    var selectedStopNumber by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }

            Text(
                text = "${trip.location}, USA",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(40.dp))
        }

        // OpenStreetMap View
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFF5F5F5))
        ) {
            OpenStreetMapTripView(
                trip = trip,
                selectedStopNumber = selectedStopNumber,
                onStopSelected = { stopNumber ->
                    selectedStopNumber = stopNumber
                    val index = stopNumber - 1
                    if (index in trip.stops.indices) {
                        selectedStop = trip.stops[index]
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Bottom Section: Instructions or Selected Stop Details Card
        if (selectedStop == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp, horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Click on the map to view the stops.",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    lineHeight = 32.sp,
                    color = Color.Black
                )
            }
        } else {
            val stop = selectedStop!!
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(Color(0xFFE8DEF8), RoundedCornerShape(16.dp))
                    .border(2.dp, darkPurple, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Stop $selectedStopNumber: ${stop.name}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = darkPurple
                    )

                    IconButton(
                        onClick = {
                            selectedStop = null
                            selectedStopNumber = 0
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color(0xFFB3261E), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val stopPhotoUrl = stop.photos.firstOrNull() ?: trip.photos.firstOrNull()?.sourceString
                if (stopPhotoUrl != null) {
                    AsyncImage(
                        model = stopPhotoUrl,
                        contentDescription = stop.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = stop.address ?: trip.location,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )

                if (stop.durationMinutes > 0) {
                    Text(
                        text = "Spent ${stop.durationMinutes} minutes here",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = darkPurple
                    )
                }

                if (stop.note.isNotBlank()) {
                    Text(
                        text = "\"${stop.note}\"",
                        fontSize = 13.sp,
                        color = Color.DarkGray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        onLocationClick?.invoke(stop.name)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = darkPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("View Stop Details", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

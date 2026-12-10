package com.example.triptrack.app_ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.triptrack.classes.SampleTrips
import com.example.triptrack.classes.TripStop

private val mapPurple = Color(0xFF6750A4)
private val darkPurple = Color(0xFF4F378B)
private val parkGreen = Color(0xFFE8F5E9)
private val waterBlue = Color(0xFFBBDEFB)

private data class StopCoord(
    val stop: TripStop,
    val number: Int,
    val xRatio: Float,
    val yRatio: Float
)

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
    var selectedStopNumber by remember { mutableIntStateOf(1) }

    val rawGpsPoints = remember(trip) {
        trip.gpss.filter { it.latitude != 0.0 && it.longitude != 0.0 }
    }

    val stopCoords = remember(trip) {
        val stopsWithGeo = trip.stops.filter { it.latitude != 0.0 && it.longitude != 0.0 }
        if (stopsWithGeo.isNotEmpty()) {
            val minLat = stopsWithGeo.minOf { it.latitude }
            val maxLat = stopsWithGeo.maxOf { it.latitude }
            val minLng = stopsWithGeo.minOf { it.longitude }
            val maxLng = stopsWithGeo.maxOf { it.longitude }

            val latSpan = if (maxLat > minLat) maxLat - minLat else 0.001
            val lngSpan = if (maxLng > minLng) maxLng - minLng else 0.001

            trip.stops.mapIndexed { index, stop ->
                val number = index + 1
                val xRatio = if (stop.latitude != 0.0) {
                    (0.20f + ((stop.longitude - minLng) / lngSpan * 0.55f)).toFloat()
                } else {
                    0.2f + (number * 0.15f) % 0.6f
                }
                val yRatio = if (stop.latitude != 0.0) {
                    (0.80f - ((stop.latitude - minLat) / latSpan * 0.55f)).toFloat()
                } else {
                    0.2f + (number * 0.15f) % 0.6f
                }
                StopCoord(stop = stop, number = number, xRatio = xRatio, yRatio = yRatio)
            }
        } else {
            trip.stops.mapIndexed { index, stop ->
                val number = index + 1
                val (x, y) = when (number) {
                    1 -> Pair(0.32f, 0.28f)
                    2 -> Pair(0.62f, 0.42f)
                    3 -> Pair(0.72f, 0.68f)
                    4 -> Pair(0.45f, 0.78f)
                    5 -> Pair(0.25f, 0.55f)
                    else -> Pair(0.2f + (number * 0.12f) % 0.6f, 0.2f + (number * 0.15f) % 0.6f)
                }
                StopCoord(stop = stop, number = number, xRatio = x, yRatio = y)
            }
        }
    }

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

        // Map Section (Interactive Map View)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFF5F5F5))
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val w = size.width
                val h = size.height

                // Background Land
                drawRect(color = Color(0xFFF8F9FA))

                // Water Body
                val riverPath = Path().apply {
                    moveTo(w * 0.82f, 0f)
                    cubicTo(w * 0.80f, h * 0.3f, w * 0.85f, h * 0.6f, w * 0.88f, h)
                    lineTo(w, h)
                    lineTo(w, 0f)
                    close()
                }
                drawPath(path = riverPath, color = waterBlue)

                // Parks / Green Areas
                drawRoundRect(
                    color = parkGreen,
                    topLeft = Offset(w * 0.45f, h * 0.12f),
                    size = androidx.compose.ui.geometry.Size(w * 0.25f, h * 0.15f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
                )
                drawRoundRect(
                    color = parkGreen,
                    topLeft = Offset(w * 0.15f, h * 0.48f),
                    size = androidx.compose.ui.geometry.Size(w * 0.20f, h * 0.22f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
                )

                // City Grid Roads
                val roadColor = Color(0xFFE6E6E6)
                for (i in 1..8) {
                    val y = h * (i * 0.11f)
                    drawLine(color = roadColor, start = Offset(0f, y), end = Offset(w * 0.82f, y), strokeWidth = 10f)
                }
                for (i in 1..6) {
                    val x = w * (i * 0.13f)
                    drawLine(color = roadColor, start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 10f)
                }

                // City Name Watermark
                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        color = android.graphics.Color.GRAY
                        textSize = 48f
                        alpha = 80
                        isAntiAlias = true
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }
                    drawText(trip.location.split(",").firstOrNull() ?: "City", w * 0.08f, h * 0.45f, paint)
                }

                // If real recorded GPS points exist in trip.gpss, plot raw GPS path
                if (rawGpsPoints.size > 1) {
                    val minLat = rawGpsPoints.minOf { it.latitude }
                    val maxLat = rawGpsPoints.maxOf { it.latitude }
                    val minLng = rawGpsPoints.minOf { it.longitude }
                    val maxLng = rawGpsPoints.maxOf { it.longitude }

                    val latSpan = if (maxLat > minLat) maxLat - minLat else 0.001
                    val lngSpan = if (maxLng > minLng) maxLng - minLng else 0.001

                    val gpsPath = Path().apply {
                        val first = rawGpsPoints.first()
                        val firstX = (w * 0.15f + ((first.longitude - minLng) / lngSpan * w * 0.65f)).toFloat()
                        val firstY = (h * 0.85f - ((first.latitude - minLat) / latSpan * h * 0.65f)).toFloat()
                        moveTo(firstX, firstY)

                        for (i in 1 until rawGpsPoints.size) {
                            val pt = rawGpsPoints[i]
                            val px = (w * 0.15f + ((pt.longitude - minLng) / lngSpan * w * 0.65f)).toFloat()
                            val py = (h * 0.85f - ((pt.latitude - minLat) / latSpan * h * 0.65f)).toFloat()
                            lineTo(px, py)
                        }
                    }

                    drawPath(
                        path = gpsPath,
                        color = darkPurple.copy(alpha = 0.3f),
                        style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = gpsPath,
                        color = mapPurple,
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                } else if (stopCoords.size > 1) {
                    // Polyline Route Path connecting Stop 1 -> Stop 2 -> Stop 3...
                    val polylinePath = Path().apply {
                        val first = stopCoords.first()
                        moveTo(w * first.xRatio, h * first.yRatio)

                        for (i in 1 until stopCoords.size) {
                            val curr = stopCoords[i]
                            val prev = stopCoords[i - 1]
                            val midY = h * curr.yRatio
                            val midX = w * prev.xRatio
                            lineTo(midX, midY)
                            lineTo(w * curr.xRatio, h * curr.yRatio)
                        }
                    }

                    // Route Shadow
                    drawPath(
                        path = polylinePath,
                        color = darkPurple.copy(alpha = 0.2f),
                        style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Purple Route Polyline
                    drawPath(
                        path = polylinePath,
                        color = mapPurple,
                        style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            // Render Numbered Pin Buttons over Map
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val boxWidth = maxWidth
                val boxHeight = maxHeight

                stopCoords.forEach { sc ->
                    val isSelected = selectedStop == sc.stop

                    Box(
                        modifier = Modifier
                            .offset(
                                x = boxWidth * sc.xRatio - 20.dp,
                                y = boxHeight * sc.yRatio - 20.dp
                            )
                            .clickable {
                                selectedStop = sc.stop
                                selectedStopNumber = sc.number
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Circle Pin with Number
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) Color(0xFF21005D) else mapPurple,
                                shadowElevation = if (isSelected) 8.dp else 4.dp,
                                modifier = Modifier.size(if (isSelected) 42.dp else 36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${sc.number}",
                                        color = Color.White,
                                        fontSize = if (isSelected) 18.sp else 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Teardrop pin tip
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(if (isSelected) Color(0xFF21005D) else mapPurple, CircleShape)
                            )
                        }
                    }
                }
            }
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
                        onClick = { selectedStop = null },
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

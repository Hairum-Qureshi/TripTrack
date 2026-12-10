package com.example.triptrack.app_ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.triptrack.classes.SampleTrips
import com.example.triptrack.classes.GalleryItem
import com.example.triptrack.classes.GalleryStorage
import com.example.triptrack.classes.SavedGalleryPhoto
import org.json.JSONArray
import org.json.JSONObject

private val galleryPurple = Color(0xFF6750A4)


// Placeholder media for the mid-fidelity prototype.
private fun sampleGallery(tripName: String): List<GalleryItem> {
    val trip = SampleTrips.trips.find { it.name.equals(tripName, ignoreCase = true) }
    val tripPhotoItems = trip?.photos?.map { photo ->
        GalleryItem(
            name = photo.caption.ifBlank { "Trip Photo" },
            type = "photo",
            uri = try { Uri.parse(photo.sourceString) } catch (_: Exception) { null },
            sourceUrl = photo.sourceString
        )
    } ?: emptyList()

    val folderName = if (tripName.contains("Philly", ignoreCase = true) || tripName.contains("Philadelphia", ignoreCase = true)) {
        "Independence Hall Photos"
    } else {
        "Trip Photos"
    }

    return tripPhotoItems + listOf(
        GalleryItem("Photo 1", "photo"),
        GalleryItem("Photo 2", "photo"),
        GalleryItem("Photo 3", "photo"),
        GalleryItem(folderName, "folder"),
        GalleryItem("Photo 4", "photo"),
        GalleryItem("Photo 5", "photo"),
        GalleryItem("Trip Video", "video"),
        GalleryItem("Photo 6", "photo"),
        GalleryItem("More Photos", "folder")
    )
}

@Composable
fun TripGalleryScreen(
    tripName: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val savedPhotos = GalleryStorage.tripPhotos.getOrPut(tripName) {
        mutableListOf()
    }

    val galleryItems = remember(tripName) {
        mutableStateListOf<GalleryItem>().apply {
            addAll(sampleGallery(tripName))

            addAll(
                savedPhotos.filter { it.folder == null }.map {photo ->
                    GalleryItem(
                        name = photo.name,
                        type = "photo",
                        uri = photo.uri
                    )
                }
            )
        }
    }

    var currentFolder by remember {
        mutableStateOf<String?>(null)
    }

    var selectedItem by remember {
        mutableStateOf<GalleryItem?>(null)
    }

    val folderPhotos = remember(tripName) {
        mutableStateMapOf<String, List<GalleryItem>>().apply {
            savedPhotos.filter { it.folder != null }
                .groupBy { it.folder!! }
                .forEach { folder, photos ->
                    put(
                        folder,
                        photos.map { photo ->
                            GalleryItem(
                                name = photo.name,
                                type = "photo",
                                uri = photo.uri
                            )
                        }
                    )
                }
        }
    }

    // Opens Android's photo picker without requesting
    // access to the user's entire photo library.
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {

            }

            val folder = currentFolder

            val newPhoto = GalleryItem(
                name = "New Photo",
                type = "photo",
                uri = uri
            )

            savedPhotos.add(
                SavedGalleryPhoto(
                    name = newPhoto.name,
                    uri = uri,
                    folder = folder
                )
            )

            if (folder == null) {
                galleryItems.add(newPhoto)
            } else {
                folderPhotos[folder] =
                    folderPhotos[folder].orEmpty() + newPhoto
            }
        }
    }

    val goBack: () -> Unit = {
        if (currentFolder != null) {
            currentFolder = null
        } else {
            onBack()
        }
    }

    BackHandler(enabled = true) {
        goBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {

        Text(
            text = "Trip Track",
            fontSize = 22.sp,
            color = Color.DarkGray,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            IconButton(onClick = goBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go Back",
                    modifier = Modifier.size(30.dp)
                )
            }

            Text(
                text = currentFolder ?: "$tripName Gallery",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        val displayedItems = if (currentFolder == null) {
            galleryItems.toList()
        } else {
            folderPhotos[currentFolder].orEmpty()
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {

            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts
                                        .PickVisualMedia.ImageOnly
                                )
                            )
                        }
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .background(
                                color = galleryPurple.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "+",
                            fontSize = 36.sp,
                            color = galleryPurple
                        )
                    }

                    Text(
                        text = "+ Add Photo",
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center
                    )
                }
            }

            items(displayedItems) { item ->

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        if (item.type == "folder") {
                            currentFolder = item.name
                        } else {
                            selectedItem = item
                        }
                    }
                ) {

                    when (item.type) {

                        "folder" -> {
                            GalleryFolderIcon(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            )

                            Text(
                                text = item.name,
                                fontSize = 11.sp,
                                color = Color.Black,
                                textAlign = TextAlign.Center
                            )
                        }

                        "video" -> {
                            GalleryVideoIcon(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            )
                        }

                        else -> {
                            val photoModel = item.sourceUrl ?: item.uri
                            if (photoModel != null) {
                                GalleryPhoto(
                                    model = photoModel,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                )
                            } else {
                                TripImagePlaceholder(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Opens a larger preview when a media item is selected.
    selectedItem?.let { item ->

        AlertDialog(
            onDismissRequest = {
                selectedItem = null
            },
            title = {
                Text(item.name)
            },
            text = {
                Column {
                    val photoModel = item.sourceUrl ?: item.uri
                    when {
                        photoModel != null -> {
                            GalleryPhoto(
                                model = photoModel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                            )
                        }

                        item.type == "video" -> {
                            GalleryVideoIcon(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            )

                            Text(
                                "Video placeholder for the prototype."
                            )
                        }

                        else -> {
                            TripImagePlaceholder(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )

                            Text(
                                "Sample photo for the prototype."
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { selectedItem = null }
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun GalleryPhoto(
    model: Any,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = model,
        contentDescription = "Selected trip photo",
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(8.dp))
    )
}

@Composable
private fun GalleryFolderIcon(
    modifier: Modifier = Modifier
) {

    Canvas(
        modifier = modifier.background(
            Color(0xFFEADDFF),
            RoundedCornerShape(8.dp)
        )
    ) {

        val folderColor = Color(0xFF6750A4)

        drawRect(
            color = folderColor,
            topLeft = Offset(
                size.width * 0.20f,
                size.height * 0.28f
            ),
            size = Size(
                size.width * 0.28f,
                size.height * 0.12f
            )
        )

        drawRect(
            color = folderColor,
            topLeft = Offset(
                size.width * 0.20f,
                size.height * 0.36f
            ),
            size = Size(
                size.width * 0.60f,
                size.height * 0.36f
            )
        )
    }
}

@Composable
private fun GalleryVideoIcon(
    modifier: Modifier = Modifier
) {

    Canvas(
        modifier = modifier.background(
            Color(0xFFE8E4ED),
            RoundedCornerShape(8.dp)
        )
    ) {

        val videoColor = Color(0xFF6750A4)

        drawCircle(
            color = videoColor,
            radius = size.width * 0.24f,
            center = Offset(
                size.width * 0.50f,
                size.height * 0.50f
            ),
            style = Stroke(width = size.width * 0.05f)
        )

        val playTriangle = Path().apply {
            moveTo(
                size.width * 0.44f,
                size.height * 0.38f
            )
            lineTo(
                size.width * 0.62f,
                size.height * 0.50f
            )
            lineTo(
                size.width * 0.44f,
                size.height * 0.62f
            )
            close()
        }

        drawPath(
            path = playTriangle,
            color = videoColor
        )
    }
}

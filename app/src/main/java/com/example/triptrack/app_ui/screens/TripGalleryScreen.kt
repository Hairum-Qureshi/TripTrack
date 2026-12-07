
package com.example.triptrack.app_ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val galleryPurple = Color(0xFF6750A4)

private data class GalleryItem(
    val name: String,
    val type: String,
    val uri: Uri? = null
)

// Placeholder media for the mid-fidelity prototype.
private fun sampleGallery(tripName: String): List<GalleryItem> {
    val folderName = if (tripName == "Philadelphia Trip") {
        "Independence Hall Photos"
    } else {
        "Trip Photos"
    }

    return listOf(
        GalleryItem("Photo 1", "photo"),
        GalleryItem("Photo 2", "photo"),
        GalleryItem("Photo 3", "photo"),
        GalleryItem("Photo 4", "photo"),
        GalleryItem(folderName, "folder"),
        GalleryItem("Photo 5", "photo"),
        GalleryItem("Photo 6", "photo"),
        GalleryItem("Trip Video", "video"),
        GalleryItem("Photo 7", "photo"),
        GalleryItem("Photo 8", "photo"),
        GalleryItem("Photo 9", "photo"),
        GalleryItem("Photo 10", "photo"),
        GalleryItem("More Photos", "folder"),
        GalleryItem("Other Memories", "folder"),
        GalleryItem("Photo 11", "photo"),
        GalleryItem("Photo 12", "photo")
    )
}

@Composable
fun TripGalleryScreen(
    tripName: String,
    onBack: () -> Unit
) {
    val galleryItems = remember(tripName) {
        mutableStateListOf<GalleryItem>().apply {
            addAll(sampleGallery(tripName))
        }
    }

    var currentFolder by remember {
        mutableStateOf<String?>(null)
    }

    var selectedItem by remember {
        mutableStateOf<GalleryItem?>(null)
    }

    val folderPhotos = remember {
        mutableStateMapOf<String, List<GalleryItem>>()
    }

    // Opens Android's photo picker without requesting
    // access to the user's entire photo library.
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val newPhoto = GalleryItem(
                name = "New Photo",
                type = "photo",
                uri = uri
            )

            val folder = currentFolder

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

    BackHandler {
        goBack()
    }

    val displayedItems = if (currentFolder == null) {
        galleryItems.toList()
    } else {
        folderPhotos[currentFolder].orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 16.dp)
    ) {

        Text(
            text = "Trip Track",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.DarkGray,
            modifier = Modifier.padding(top = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "←",
                fontSize = 32.sp,
                color = Color.Black,
                modifier = Modifier
                    .clickable { goBack() }
                    .padding(end = 12.dp)
            )

            Text(
                text = currentFolder ?: "$tripName Gallery",
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "${displayedItems.size} items",
                color = Color.Gray,
                fontSize = 14.sp
            )

            TextButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts
                                .PickVisualMedia.ImageOnly
                        )
                    )
                }
            ) {
                Text(
                    text = "+ Add Photo",
                    color = galleryPurple
                )
            }
        }

        if (displayedItems.isEmpty()) {
            Text(
                text = "No photos yet. Add a photo to this folder.",
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            items(displayedItems) { item ->

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (item.type == "folder") {
                                currentFolder = item.name
                            } else {
                                selectedItem = item
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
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
                            if (item.uri != null) {
                                GalleryPhoto(
                                    uri = item.uri,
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
                    when {
                        item.uri != null -> {
                            GalleryPhoto(
                                uri = item.uri,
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
    uri: Uri,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val bitmap = remember(uri) {
        runCatching {
            val bounds = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }

            var sampleSize = 1

            while (
                bounds.outWidth / sampleSize > 1200 ||
                bounds.outHeight / sampleSize > 1200
            ) {
                sampleSize *= 2
            }

            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }

            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            }
        }.getOrNull()
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Selected trip photo",
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(
                RoundedCornerShape(8.dp)
            )
        )
    } else {
        TripImagePlaceholder(modifier = modifier)
    }
}

@Composable
private fun GalleryFolderIcon(
    modifier: Modifier = Modifier
) {

    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height

        val folder = Path().apply {
            moveTo(w * 0.12f, h * 0.25f)
            lineTo(w * 0.40f, h * 0.25f)
            lineTo(w * 0.50f, h * 0.35f)
            lineTo(w * 0.88f, h * 0.35f)
            lineTo(w * 0.88f, h * 0.80f)
            lineTo(w * 0.12f, h * 0.80f)
            close()
        }

        drawPath(
            path = folder,
            color = Color(0xFF222222),
            style = Stroke(width = 4.dp.toPx())
        )
    }
}

@Composable
private fun GalleryVideoIcon(
    modifier: Modifier = Modifier
) {

    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height

        drawRect(
            color = Color(0xFF222222),
            topLeft = Offset(w * 0.08f, h * 0.25f),
            size = Size(w * 0.56f, h * 0.50f),
            style = Stroke(width = 4.dp.toPx())
        )

        val lens = Path().apply {
            moveTo(w * 0.64f, h * 0.45f)
            lineTo(w * 0.92f, h * 0.25f)
            lineTo(w * 0.92f, h * 0.75f)
            lineTo(w * 0.64f, h * 0.55f)
            close()
        }

        drawPath(
            path = lens,
            color = Color(0xFF222222)
        )
    }
}

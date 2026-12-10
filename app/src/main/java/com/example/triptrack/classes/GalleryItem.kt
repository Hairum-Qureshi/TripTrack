package com.example.triptrack.classes

import android.net.Uri

data class GalleryItem(
    val name: String,
    val type: String,
    val uri: Uri? = null,
    val sourceUrl: String? = null
)

data class SavedGalleryPhoto(
    val name: String,
    val uri: Uri,
    val folder: String? = null
)
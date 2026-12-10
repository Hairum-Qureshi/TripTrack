package com.example.triptrack.classes

import androidx.compose.runtime.mutableStateMapOf

object GalleryStorage {
    val tripPhotos =
        mutableStateMapOf<String, MutableList<SavedGalleryPhoto>>()
}
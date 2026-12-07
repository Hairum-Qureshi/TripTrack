package com.example.triptrack.enums

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String
) {
    HOME("home", "Home", Icons.Default.Home, "Home"),
    MAP("map", "Map", Icons.Default.Map, "Map"),
    TRIPS("trips", "MyTrips", Icons.Default.Backpack, "MyTrips"),
    SETTINGS("settings", "Settings", Icons.Default.Settings, "Settings"),
    PROFILE("profile", "Profile", Icons.Default.Person, "Profile"),
    LOCATIONDETAILS("location_details", "Location Details", Icons.Default.Place, "Location Details")
}
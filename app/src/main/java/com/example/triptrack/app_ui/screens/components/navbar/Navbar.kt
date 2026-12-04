package com.example.triptrack.app_ui.screens.components.navbar

import android.graphics.drawable.Icon
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.triptrack.app_ui.screens.components.icons.account_circle
import com.example.triptrack.app_ui.screens.components.icons.home
import com.example.triptrack.app_ui.screens.components.icons.map
import com.example.triptrack.app_ui.screens.components.icons.settings
import com.example.triptrack.app_ui.screens.components.icons.trip

@Composable
fun Navbar(currentScreen:String, onScreenChange: (String) -> Unit) {
    val NAVBAR_BACKGROUND_COLOR = Color(0xfff3edf7);
    val NAVBAR_SELECTED_COLOR = Color(0xffe8def8);

    val navItems = mapOf<String, ImageVector>("Home" to home, "Map" to map, "Trips" to trip, "Settings" to settings, "Profile" to account_circle)

    Column(modifier = Modifier.fillMaxWidth().background(NAVBAR_BACKGROUND_COLOR).padding(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(),   horizontalArrangement = Arrangement.spacedBy(40.dp, Alignment.CenterHorizontally
        )
        ) {
            navItems.forEach{
                (navbarText, icon) -> NavbarItem(onScreenChange, navbarText, icon, currentScreen == navbarText);
            }
        }
    }
}
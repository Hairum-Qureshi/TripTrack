package com.example.triptrack.app_ui.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.triptrack.app_ui.screens.components.icons.account_circle
import com.example.triptrack.app_ui.screens.components.icons.home
import com.example.triptrack.app_ui.screens.components.icons.map
import com.example.triptrack.app_ui.screens.components.icons.settings
import com.example.triptrack.app_ui.screens.components.icons.trip

@Composable
fun Navbar(currentScreen:String, onScreenChange: (String) -> Unit) {
    val SPACED_BY_VAL = 8
    val NAVBAR_BACKGROUND_COLOR = Color(0xfff3edf7);
    val NAVBAR_TEXT_COLOR = Color(0xff6750a4);

    Column(modifier = Modifier.fillMaxWidth().background(NAVBAR_BACKGROUND_COLOR).padding(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(),   horizontalArrangement = Arrangement.spacedBy(40.dp, Alignment.CenterHorizontally
        )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    SPACED_BY_VAL.dp,
                    Alignment.CenterVertically
                ), modifier = Modifier.clickable{
                    onScreenChange("Home")
                }) {
                Icon(
                    imageVector = home,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint=NAVBAR_TEXT_COLOR
                )
                Text("Home", color=NAVBAR_TEXT_COLOR)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    SPACED_BY_VAL.dp,
                    Alignment.CenterVertically
                ), modifier = Modifier.clickable{
                    onScreenChange("Map")
                }) {
                Icon(
                    imageVector = map,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint=NAVBAR_TEXT_COLOR
                )
                Text("Map", color=NAVBAR_TEXT_COLOR)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    SPACED_BY_VAL.dp,
                    Alignment.CenterVertically
                ), modifier = Modifier.clickable{
                    onScreenChange("Trips")
                }) {
                Icon(
                    imageVector = trip,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint=NAVBAR_TEXT_COLOR
                )
                Text("Trips", color=NAVBAR_TEXT_COLOR)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    SPACED_BY_VAL.dp,
                    Alignment.CenterVertically
                ), modifier = Modifier.clickable{
                    onScreenChange("Settings")
                }) {
                Icon(
                    imageVector = settings,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint=NAVBAR_TEXT_COLOR
                )
                Text("Settings", color=NAVBAR_TEXT_COLOR)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    SPACED_BY_VAL.dp,
                    Alignment.CenterVertically
                ), modifier = Modifier.clickable{
                    onScreenChange("Profile")
                }) {
                Icon(
                    imageVector = account_circle,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint=NAVBAR_TEXT_COLOR
                )
                Text("Profile", color=NAVBAR_TEXT_COLOR)
            }
        }
    }
}
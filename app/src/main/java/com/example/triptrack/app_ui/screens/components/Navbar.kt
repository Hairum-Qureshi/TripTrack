package com.example.triptrack.app_ui.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
fun Navbar() {
    val SPACED_BY_VAL = 8

    Column(modifier = Modifier.fillMaxWidth().background(Color.LightGray).padding(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(),   horizontalArrangement = Arrangement.spacedBy(40.dp, Alignment.CenterHorizontally
        )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    SPACED_BY_VAL.dp,
                    Alignment.CenterVertically
                )) {
                Icon(
                    imageVector = home,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Text("Home")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    SPACED_BY_VAL.dp,
                    Alignment.CenterVertically
                )) {
                Icon(
                    imageVector = map,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Text("Map")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    SPACED_BY_VAL.dp,
                    Alignment.CenterVertically
                )) {
                Icon(
                    imageVector = trip,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Text("Trips")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    SPACED_BY_VAL.dp,
                    Alignment.CenterVertically
                )) {
                Icon(
                    imageVector = settings,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Text("Settings")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    SPACED_BY_VAL.dp,
                    Alignment.CenterVertically
                )) {
                Icon(
                    imageVector = account_circle,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Text("Profile")
            }
        }
    }
}
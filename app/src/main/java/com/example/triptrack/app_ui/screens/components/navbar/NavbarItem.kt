package com.example.triptrack.app_ui.screens.components.navbar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.triptrack.app_ui.screens.components.icons.home

@Composable
fun NavbarItem(onScreenChange: (String) -> Unit, navbarText: String, imageVector: ImageVector, isSelected: Boolean) {
    val SPACED_BY_VAL = 8
    val NAVBAR_TEXT_COLOR = Color(0xff6750a4);

    Column(horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            SPACED_BY_VAL.dp,
            Alignment.CenterVertically
        ), modifier = Modifier.clickable{
            onScreenChange(navbarText)
        }) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint=NAVBAR_TEXT_COLOR
        )
        Text(navbarText, color=NAVBAR_TEXT_COLOR)
    }
}
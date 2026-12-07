package com.example.triptrack.app_ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val NAVBAR_BACKGROUND_COLOR = Color(0xfff3edf7)
val ICON_PURPLE = Color(0xff6750a4)
val NAVBAR_SELECTED_COLOR = Color(0xffe8def8)
@Composable
fun LocationDetailsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { /* TODO: Navigate back */ },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = ICON_PURPLE
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Location Details",
                fontSize = 22.sp,
                color = Color.Gray
            )
        }
        Spacer(modifier= Modifier.weight(1f))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, Color.Black).padding(12.dp),
            ) {
            Image(
                imageVector = Icons.Filled.Image,
                contentDescription = "featured image",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.height(200.dp).width(400.dp)
            )
            Text(
                textAlign = TextAlign.Left,
                text = "Independence Hall",
                fontWeight = FontWeight.SemiBold,
                fontSize = (24.sp)
            )
        }

    }
}
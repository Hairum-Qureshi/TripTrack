package com.example.triptrack.app_ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Upload
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val ICON_PURPLE = Color(0xff6750a4)
@Composable
fun LocationDetailsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        Row( // Header
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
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
                fontSize = 16.sp,
                color = Color.Gray
            )
        }
        Spacer(modifier= Modifier.weight(1f))
        Column( // container for the location details
            modifier = Modifier
            .fillMaxSize()
            .border(1.dp, Color.Black, RoundedCornerShape(30.dp))
            .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Box( // image of the location
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Color.LightGray, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Image,
                    contentDescription = "featured image",
                    tint = Color(0xFF625B71),
                    modifier = Modifier.size(56.dp)
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                textAlign = TextAlign.Left,
                text = "Independence Hall",
                fontWeight = FontWeight.SemiBold,
                fontSize = (24.sp)
            )
            Row(
            ) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = "Pin",
                    tint = ICON_PURPLE
                )
                Text(
                    text = "Philadelphia, PA",
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Row( // row for arrival time and time spent
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(50.dp),
            ){
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(color = Color.LightGray, shape = RoundedCornerShape(20.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Icon(
                        imageVector = Icons.Filled.AccessTime,
                        contentDescription = "Arrival Time",
                        tint = ICON_PURPLE
                    )
                    Text(
                        text = "10:20 AM",
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Arrival Time",
                        fontSize = 14.sp
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(color = Color.LightGray, shape = RoundedCornerShape(20.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = "Time Spent",
                        tint = ICON_PURPLE
                    )
                    Text(
                        text = "20 Minutes",
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Time Spent",
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.Black, RoundedCornerShape(5.dp))
                    .clickable { /* TODO: Upload image */ }
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Upload,
                    contentDescription = "Upload Image",
                    tint = ICON_PURPLE
                )
                Text(
                    text = "Upload Photos",
                    fontSize = 14.sp
                )
            }
        }

    }
}
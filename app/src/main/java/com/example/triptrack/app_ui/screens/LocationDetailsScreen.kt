package com.example.triptrack.app_ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LocationDetailsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onEditLocation: () -> Unit = {}
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Stop") },
            text = { Text("Are you sure you want to delete this stop?") },
            confirmButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Launcher registered with an empty callback that voids the result
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { /* Void / do nothing with the selected URI */ }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row( // Header
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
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
        Text(
            textAlign = TextAlign.Left,
            text = "Independence Hall",
            fontWeight = FontWeight.SemiBold,
            fontSize = (24.sp)
        )
        Row {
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
        Row(
            // row for arrival time and time spent
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(50.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(color = Color.LightGray, shape = RoundedCornerShape(20.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
            ) {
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
        Spacer(modifier = Modifier.height(5.dp))

        // Upload Button (Opens picker and discards result)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.Black, RoundedCornerShape(5.dp))
                .clickable {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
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

        Row {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "Info",
                tint = ICON_PURPLE
            )
            Text(
                text = "Photos will appear under the 'Philadelphia' tag",
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.Black, RoundedCornerShape(5.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Notes",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "No Notes Added",
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(15.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column( // button one
                modifier = Modifier
                    .weight(1f)
                    .background(color = ICON_PURPLE, shape = RoundedCornerShape(20.dp))
                    .clickable { onEditLocation() }
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit",
                        tint = Color.White
                    )
                    Text(
                        text = "Edit Stop Details",
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }

            Column( // button two
                modifier = Modifier
                    .weight(1f)
                    .background(color = Color.Red, shape = RoundedCornerShape(20.dp))
                    .clickable { showDeleteDialog = true }
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete Stop",
                        tint = Color.White
                    )
                    Text(
                        text = "Delete Stop",
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}
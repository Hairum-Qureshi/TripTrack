package com.example.triptrack.app_ui.screens.components


import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SpotlightScreenChoice(
    selectedScreen: Int,
    onSelectScreen: (Int) -> Unit,
    modifier: Modifier = Modifier) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val options = listOf("Trip Spotlight", "Friend's Trips")
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            SegmentedButton(
                selected = selectedScreen == 0,
                onClick = { onSelectScreen(0) },
                shape = SegmentedButtonDefaults.itemShape(0, 2)
            ) {
                Text("Trip Spotlight")
            }

            SegmentedButton(
                selected = selectedScreen == 1,
                onClick = { onSelectScreen(1) },
                shape = SegmentedButtonDefaults.itemShape(1, 2)
            ) {
                Text("Friends' Trips")
            }
        }
    }

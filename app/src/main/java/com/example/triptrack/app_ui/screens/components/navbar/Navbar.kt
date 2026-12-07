package com.example.triptrack.app_ui.screens.components.navbar

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.triptrack.enums.Destination

@Preview
@Composable
fun BottomNavBar(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val startDestination = Destination.HOME

    var selectedDest by rememberSaveable {
        mutableIntStateOf(startDestination.ordinal)
    }

    val NAVBAR_BACKGROUND_COLOR = Color(0xfff3edf7)
    val NAVBAR_TEXT_COLOR = Color(0xff6750a4)
    val NAVBAR_SELECTED_COLOR = Color(0xffe8def8)

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar(
                windowInsets = NavigationBarDefaults.windowInsets,
                containerColor = NAVBAR_BACKGROUND_COLOR
            ) {
                Destination.entries.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selectedDest == index,
                        onClick = {
                            navController.navigate(route = destination.route)
                            selectedDest = index
                        },
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = destination.contentDescription
                            )
                        },
                        label = {
                            Text(destination.label)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NAVBAR_TEXT_COLOR,
                            selectedTextColor = NAVBAR_TEXT_COLOR,
                            unselectedIconColor = NAVBAR_TEXT_COLOR,
                            unselectedTextColor = NAVBAR_TEXT_COLOR,
                            indicatorColor = NAVBAR_SELECTED_COLOR
                        )
                    )
                }
            }
        }
    ) { contentPadding ->
        AppNavHost(
            navController,
            startDestination,
            modifier = Modifier.padding(contentPadding)
        )
    }
}
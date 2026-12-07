
package com.example.triptrack.app_ui.screens.components.navbar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.triptrack.app_ui.screens.HomeScreen
import com.example.triptrack.app_ui.screens.MapScreen
import com.example.triptrack.app_ui.screens.SettingsScreen
import com.example.triptrack.app_ui.screens.StartNewTrip
import com.example.triptrack.app_ui.screens.TrackingMode
import com.example.triptrack.app_ui.screens.TripsScreen
import com.example.triptrack.app_ui.screens.components.ProfileScreen
import com.example.triptrack.enums.Destination

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Destination,
    modifier: Modifier
) {
    NavHost(
        navController,
        startDestination = startDestination.route,
        modifier = modifier
    ) {
        composable("start_new_trip") {
            StartNewTrip(navController)
        }
        composable(
            route = "tracking_mode/{tripName}",
            arguments = listOf(
                navArgument("tripName") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val tripName = backStackEntry.arguments
                ?.getString("tripName") ?: ""

            TrackingMode(
                navController = navController,
                tripName = tripName
            )
        }
        Destination.entries.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    Destination.HOME -> HomeScreen(Modifier, navController)
                    Destination.MAP -> MapScreen()
                    Destination.TRIPS -> TripsScreen()
                    Destination.SETTINGS -> SettingsScreen()
                    Destination.PROFILE -> ProfileScreen()
                }
            }
        }
    }
}

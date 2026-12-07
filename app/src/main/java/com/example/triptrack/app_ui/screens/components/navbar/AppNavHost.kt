
package com.example.triptrack.app_ui.screens.components.navbar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.triptrack.app_ui.screens.HomeScreen
import com.example.triptrack.app_ui.screens.MapScreen
import com.example.triptrack.app_ui.screens.SettingsScreen
import com.example.triptrack.app_ui.screens.TripsScreen
import com.example.triptrack.app_ui.screens.components.ProfileScreen
import com.example.triptrack.enums.Destination

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Destination,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController,
        startDestination = startDestination.route,
        modifier = modifier
    ) {
        Destination.entries.forEach { destination ->
            when (destination) {
                Destination.HOME -> composable(destination.route) {
                    HomeScreen(
                        onGoToTrip = {
                            tripName ->
                            navController.navigate(
                                "${Destination.TRIPS.route}/$tripName"
                            )
                        }
                    )
                }

                Destination.TRIPS -> composable(
                    route = "${destination.route}/{tripName}"
                ) { backStackEntry ->

                    val tripName = backStackEntry.arguments
                        ?.getString("tripName")

                    TripsScreen(
                        tripName = tripName,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                Destination.MAP -> composable(destination.route) {
                    MapScreen()
                }

                Destination.SETTINGS -> composable(destination.route) {
                    SettingsScreen()
                }

                Destination.PROFILE -> composable(destination.route) {
                    ProfileScreen()
                }
            }
        }
    }
}

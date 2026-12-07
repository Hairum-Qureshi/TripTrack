
package com.example.triptrack.app_ui.screens.components.navbar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.triptrack.app_ui.screens.HomeScreen
import com.example.triptrack.app_ui.screens.LocationDetailsScreen
import com.example.triptrack.app_ui.screens.EditLocationDetailsScreen
import com.example.triptrack.app_ui.screens.EditTripScreen
import com.example.triptrack.app_ui.screens.TripDetailsScreen
import com.example.triptrack.app_ui.screens.MapScreen
import com.example.triptrack.app_ui.screens.ProfileScreen
import com.example.triptrack.app_ui.screens.SettingsScreen
import com.example.triptrack.app_ui.screens.StartNewTrip
import com.example.triptrack.app_ui.screens.TrackingMode
import com.example.triptrack.app_ui.screens.TripsScreen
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
        composable("start_new_trip") {
            StartNewTrip(navController = navController)
        }

        composable("trip_details/{tripName}") { backStackEntry ->
            val tripName = backStackEntry.arguments?.getString("tripName") ?: ""
            TripDetailsScreen(
                onBack = { navController.popBackStack() },
                onEditTrip = {
                    navController.navigate("edit_trip_details/$tripName")
                }
            )
        }

        composable("edit_trip_details/{tripName}") {
            EditTripScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable("location_details/{locationName}") { backStackEntry ->
            val locationName = backStackEntry.arguments?.getString("locationName") ?: ""
            LocationDetailsScreen(
                onBack = { navController.popBackStack() },
                onEditLocation = {
                    navController.navigate("edit_location_details/$locationName")
                }
            )
        }

        composable("edit_location_details/{locationName}") {
            EditLocationDetailsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable("tracking_mode/{tripName}") { backStackEntry ->
            val tripName = backStackEntry.arguments
                ?.getString("tripName") ?: "New Trip"

            TrackingMode(
                navController = navController,
                tripName = tripName
            )
        }

        composable("trip_details/{tripName}") { backStackEntry ->

            val tripName = backStackEntry.arguments
                ?.getString("tripName")

            TripsScreen(
                tripName = tripName,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        Destination.entries.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    Destination.HOME -> HomeScreen(navController = navController)
                    Destination.MAP -> MapScreen()
                    Destination.TRIPS -> TripsScreen(
                        onLocationClick = { locationName ->
                            navController.navigate("location_details/$locationName")
                        }
                    )
                    Destination.HOME -> HomeScreen(modifier, navController)
                    Destination.MAP -> MapScreen(modifier, navController = navController)
                    Destination.TRIPS -> TripsScreen()
                    Destination.SETTINGS -> SettingsScreen()
                    Destination.PROFILE -> ProfileScreen()
                }
            }
        }
    }
}

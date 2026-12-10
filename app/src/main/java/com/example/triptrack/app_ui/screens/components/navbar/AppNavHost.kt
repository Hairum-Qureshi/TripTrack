package com.example.triptrack.app_ui.screens.components.navbar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.triptrack.app_ui.screens.EditLocationDetailsScreen
import com.example.triptrack.app_ui.screens.EditTripScreen
import com.example.triptrack.app_ui.screens.HomeScreen
import com.example.triptrack.app_ui.screens.LocationDetailsScreen
import com.example.triptrack.app_ui.screens.MapScreen
import com.example.triptrack.app_ui.screens.ProfileScreen
import com.example.triptrack.app_ui.screens.ReviewTripPathScreen
import com.example.triptrack.app_ui.screens.SettingsScreen
import com.example.triptrack.app_ui.screens.StartNewTrip
import com.example.triptrack.app_ui.screens.TrackingMode
import com.example.triptrack.app_ui.screens.TripDetailsScreen
import com.example.triptrack.app_ui.screens.TripGalleryScreen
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
                tripName = tripName,
                onBack = { navController.popBackStack() },
                onEditTrip = {
                    navController.navigate("edit_trip_details/$tripName")
                },
                onViewGallery = {
                    navController.navigate("trip_gallery/$tripName")
                },
                onReviewPath = {
                    navController.navigate("review_trip_path/$tripName")
                }
            )
        }

        composable("review_trip_path/{tripName}") { backStackEntry ->
            val tripName = backStackEntry.arguments?.getString("tripName") ?: ""
            ReviewTripPathScreen(
                tripName = tripName,
                onBack = { navController.popBackStack() },
                onLocationClick = { locationName ->
                    navController.navigate("location_details/$locationName")
                }
            )
        }

        composable("trip_gallery/{tripName}") { backStackEntry ->
            val tripName = backStackEntry.arguments?.getString("tripName") ?: ""
            TripGalleryScreen(
                tripName = tripName,
                onBack = { navController.popBackStack() }
            )
        }

        composable("edit_trip_details/{tripName}") { backStackEntry ->
            val tripName = backStackEntry.arguments?.getString("tripName") ?: ""
            EditTripScreen(
                tripName = tripName,
                onBack = { navController.popBackStack() }
            )
        }

        composable("location_details/{locationName}") { backStackEntry ->
            val locationName = backStackEntry.arguments?.getString("locationName") ?: ""
            LocationDetailsScreen(
                locationName = locationName,
                onBack = { navController.popBackStack() },
                onEditLocation = {
                    navController.navigate("edit_location_details/$locationName")
                }
            )
        }

        composable("edit_location_details/{locationName}") { backStackEntry ->
            val locationName = backStackEntry.arguments?.getString("locationName") ?: ""
            EditLocationDetailsScreen(
                locationName = locationName,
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

        Destination.entries.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    Destination.HOME -> HomeScreen(navController)
                    Destination.MAP -> MapScreen(navController)
                    Destination.TRIPS -> TripsScreen(
                        onLocationClick = { locationName ->
                            navController.navigate("location_details/$locationName")
                        }
                    )
                    Destination.SETTINGS -> SettingsScreen()
                    Destination.PROFILE -> ProfileScreen()
                }
            }
        }
    }
}

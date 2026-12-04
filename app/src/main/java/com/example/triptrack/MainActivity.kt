package com.example.triptrack
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.triptrack.app_ui.screens.HomeScreen
import com.example.triptrack.app_ui.screens.MapScreen
import com.example.triptrack.app_ui.screens.ProfileScreen
import com.example.triptrack.app_ui.screens.SettingsScreen
import com.example.triptrack.app_ui.screens.TripsScreen
import com.example.triptrack.app_ui.screens.components.navbar.Navbar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var currentScreen by remember { mutableStateOf("Home") }

            fun onScreenChange(screen:String) {
                currentScreen = screen;
            }

            Column(modifier = Modifier.fillMaxHeight()) {
                when(currentScreen) {
                    "Home" -> HomeScreen()
                    "Map" -> MapScreen()
                    "Trips" -> TripsScreen()
                    "Profile" -> ProfileScreen()
                    "Settings" -> SettingsScreen()
                }
                Spacer(modifier = Modifier.weight(1f));
                Navbar(currentScreen, ::onScreenChange);
            }
        }
    }
}

package com.example.triptrack
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.triptrack.app_ui.screens.HomeScreen
import com.example.triptrack.app_ui.screens.MapScreen
import com.example.triptrack.app_ui.screens.ProfileScreen
import com.example.triptrack.app_ui.screens.SettingsScreen
import com.example.triptrack.app_ui.screens.TripsScreen
import com.example.triptrack.app_ui.screens.components.Navbar
import com.example.triptrack.app_ui.screens.components.theme.TripTrackTheme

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

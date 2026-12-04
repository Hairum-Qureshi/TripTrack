package com.example.triptrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.triptrack.ui.theme.TripTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TripTrackTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Text("temp: Home Screen",
        modifier = modifier)
}

@Composable
fun MapScreen(modifier: Modifier = Modifier) {
    Text("temp: Map Screen",
        modifier = modifier)
}

@Composable
fun TripsScreen(modifier: Modifier = Modifier) {
    Text("temp: Screen Screen",
        modifier = modifier)
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    Text("temp: Settings Screen",
        modifier = modifier)
}

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    Text("temp: Profile Screen",
        modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun HomePreview() {
    TripTrackTheme {
        HomeScreen()
    }
}
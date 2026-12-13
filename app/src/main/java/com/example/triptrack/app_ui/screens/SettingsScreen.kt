package com.example.triptrack.app_ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private val settingsPurple = Color(0xFF6750A4)

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {

    val context = LocalContext.current

    val preferences = remember(context) {
        context.getSharedPreferences(
            "triptrack_settings",
            Context.MODE_PRIVATE
        )
    }

    var currentPage by rememberSaveable {
        mutableStateOf("Settings")
    }

    var accuracy by remember {
        mutableStateOf(
            preferences.getString(
                "accuracy", "High"
            ) ?: "High"
        )
    }

    var backgroundTracking by remember {
        mutableStateOf(
            preferences.getBoolean(
                "background_tracking", false
            )
        )
    }

    var automaticStops by remember {
        mutableStateOf(
            preferences.getBoolean(
                "automatic_stops", true
            )
        )
    }

    var stopDuration by remember {
        mutableStateOf(
            preferences.getString(
                "stop_duration", "10 minutes"
            ) ?: "10 minutes"
        )
    }

    var distanceUnit by remember {
        mutableStateOf(
            preferences.getString(
                "distance_unit", "Miles (mi)"
            ) ?: "Miles (mi)"
        )
    }

    var imageQuality by remember {
        mutableStateOf(
            preferences.getString(
                "image_quality", "High"
            ) ?: "High"
        )
    }

    var autoOrganize by remember {
        mutableStateOf(
            preferences.getBoolean(
                "auto_organize", true
            )
        )
    }

    var permissionDeniedCount by rememberSaveable { mutableIntStateOf(0) }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val isGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
                || permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasPermission = isGranted
        if (!isGranted) {
            permissionDeniedCount++
        }
    }

    BackHandler(enabled = currentPage != "Settings") {
        currentPage = "Settings"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {

        // Page header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (currentPage != "Settings") {
                IconButton(
                    onClick = {
                        currentPage = "Settings"
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back to Settings",
                        tint = settingsPurple
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = currentPage,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (currentPage) {

            "Settings" -> {

                SettingsCategory(
                    title = "Tracking and Recording",
                    description =
                        "Accuracy, background running, auto-stops",
                    onClick = {
                        currentPage = "Tracking and Recording"
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsCategory(
                    title = "Units and Display",
                    description =
                        "Miles (mi) or Kilometers (km)",
                    onClick = {
                        currentPage = "Units and Display"
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsCategory(
                    title = "Storage",
                    description =
                        "Quality of Images, Directories, etc.",
                    onClick = {
                        currentPage = "Storage"
                    }
                )
            }

            "Tracking and Recording" -> {

                if (!hasPermission) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF0F0)
                        ),
                        border = BorderStroke(1.dp, Color(0xFFB3261E))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = Color(0xFFB3261E),
                                modifier = Modifier.size(52.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Location Permission Required",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "TripTrack needs access to your location to automatically record your stops and track your trip.",
                                fontSize = 14.sp,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    val activity = context.findActivity()
                                    val showRationale = activity?.let {
                                        ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.ACCESS_FINE_LOCATION)
                                    } ?: true

                                    if (permissionDeniedCount > 0 && !showRationale) {
                                        openAppSettings(context)
                                    } else {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = settingsPurple,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = "Grant Permission",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = {
                                    openAppSettings(context)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = settingsPurple
                                )
                            ) {
                                Text(
                                    text = "Open App Settings",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                SettingsSectionTitle("Location Accuracy")

                Text(
                    text = "Choose your preferred tracking accuracy.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                listOf("High", "Balanced", "Low")
                    .forEach { option ->

                        SettingsRadioOption(
                            title = option,
                            selected = accuracy == option,
                            onClick = {
                                accuracy = option
                            }
                        )
                    }

                HorizontalDivider(
                    color = Color.LightGray
                )

                SettingsSwitchOption(
                    title = "Background Tracking",
                    description =
                        "Allow tracking while using other apps.",
                    checked = backgroundTracking,
                    onCheckedChange = {
                        backgroundTracking = it
                    }
                )

                HorizontalDivider(
                    color = Color.LightGray
                )

                SettingsSwitchOption(
                    title = "Automatic Stop Detection",
                    description =
                        "Automatically recognize stops during trips.",
                    checked = automaticStops,
                    onCheckedChange = {
                        automaticStops = it
                    }
                )

                if (automaticStops) {

                    SettingsSectionTitle("Minimum Stop Duration")

                    Text(
                        text = "Preferred time before recording a stop.",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    listOf(
                        "5 minutes",
                        "10 minutes",
                        "15 minutes"
                    ).forEach { option ->

                        SettingsRadioOption(
                            title = option,
                            selected = stopDuration == option,
                            onClick = {
                                stopDuration = option
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = {
                        preferences.edit()
                            .putString("accuracy", accuracy)
                            .putBoolean("background_tracking", backgroundTracking)
                            .putBoolean("automatic_stops", automaticStops)
                            .putString("stop_duration", stopDuration)
                            .apply()

                        currentPage = "Settings"
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = settingsPurple,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "Save Changes",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            "Units and Display" -> {

                SettingsSectionTitle("Distance Units")

                Text(
                    text = "Choose how distances should be displayed.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                listOf(
                    "Miles (mi)",
                    "Kilometers (km)"
                ).forEach { option ->

                    SettingsRadioOption(
                        title = option,
                        selected = distanceUnit == option,
                        onClick = {
                            distanceUnit = option
                        }
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = {
                        preferences.edit()
                            .putString("distance_unit", distanceUnit)
                            .apply()

                        currentPage = "Settings"
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = settingsPurple,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "Save Changes",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            "Storage" -> {

                SettingsSectionTitle("Image Quality")

                Text(
                    text =
                        "Choose your preferred quality for trip photos.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                listOf(
                    "High",
                    "Medium",
                    "Low"
                ).forEach { option ->

                    SettingsRadioOption(
                        title = option,
                        selected = imageQuality == option,
                        onClick = {
                            imageQuality = option
                        }
                    )
                }

                HorizontalDivider(
                    color = Color.LightGray
                )

                SettingsSwitchOption(
                    title = "Organize Photos by Location",
                    description =
                        "Group travel photos into location folders.",
                    checked = autoOrganize,
                    onCheckedChange = {
                        autoOrganize = it
                    }
                )

                HorizontalDivider(
                    color = Color.LightGray
                )

                SettingsSectionTitle("Storage Directory")

                Text(
                    text = "TripTrack / Trip Memories",
                    fontSize = 16.sp,
                    color = settingsPurple
                )

                Text(
                    text = "Proposed directory for trip media.",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = {
                        preferences.edit()
                            .putString("image_quality", imageQuality)
                            .putBoolean("auto_organize", autoOrganize)
                            .apply()

                        currentPage = "Settings"
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = settingsPurple,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "Save Changes",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// Main settings category card.
@Composable
private fun SettingsCategory(
    title: String,
    description: String,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = Color(0xFF666666),
                shape = RoundedCornerShape(26.dp)
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = 20.dp,
                vertical = 16.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                fontSize = 13.sp,
                color = Color(0xFF757575)
            )
        }

        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = "Open $title",
            tint = Color.Black,
            modifier = Modifier.size(32.dp)
        )
    }
}

// Heading used inside each settings category.
@Composable
private fun SettingsSectionTitle(title: String) {

    Text(
        text = title,
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.Black,
        modifier = Modifier.padding(
            top = 18.dp,
            bottom = 8.dp
        )
    )
}

// Single-choice preference.
@Composable
private fun SettingsRadioOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = settingsPurple
            )
        )

        Text(
            text = title,
            fontSize = 16.sp,
            color = Color.Black
        )
    }
}

// On/off preference.
@Composable
private fun SettingsSwitchOption(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {

            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = settingsPurple
            )
        )
    }
}

// send user directly to system settings if permissions were denied with "don't ask again"
private fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

// unwrap context to find host Activity for rationale checks
private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

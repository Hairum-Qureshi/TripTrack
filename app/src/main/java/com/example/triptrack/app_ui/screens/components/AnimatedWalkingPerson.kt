package com.example.triptrack.app_ui.screens.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AnimatedWalkingPerson(
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 28.dp
) {
    // Create an infinite animation for scaling (bouncing effect)
    val infiniteTransition = rememberInfiniteTransition(label = "walkingTransition")

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "walkingScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size * 1.4f)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
            contentDescription = "Walking Animation",
            tint = color,
            modifier = Modifier
                .size(size)
                .scale(scale)
        )
    }
}

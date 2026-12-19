package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AapiLightColorScheme = lightColorScheme(
    primary = RoseButtonStart,
    onPrimary = Color.White,
    primaryContainer = SoftBadgePink,
    onPrimaryContainer = DeepBerryInk,
    secondary = OrchidButtonStart,
    onSecondary = Color.White,
    secondaryContainer = SoftBadgePurple,
    onSecondaryContainer = DeepBerryInk,
    tertiary = SparkleGold,
    onTertiary = DeepBerryInk,
    background = BubblegumMid,
    onBackground = DeepBerryInk,
    surface = FrostedPearlSurface,
    onSurface = DeepBerryInk,
    surfaceVariant = BlushFrameBg,
    onSurfaceVariant = SoftPlumBody,
    outline = FrostedBorderWhite,
)

private val AapiShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp),
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AapiLightColorScheme,
        typography = AapiTypography,
        shapes = AapiShapes,
        content = content,
    )
}

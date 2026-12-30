package com.example.stayease.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 8dp spacing & dimension tokens used consistently across all StayEase screens.
 */
object StayEaseSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp

    val screenHorizontal = 16.dp
    val sectionGap = 24.dp
    val itemGap = 16.dp
    val buttonHeight = 48.dp
    val cardRadius = 16.dp
    val imageRadius = 14.dp
    val chipRadius = 10.dp
    val inputRadius = 12.dp
}

private val StayEaseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestGreenDarkTheme,
    onPrimary = OnForestGreenDarkTheme,
    primaryContainer = ForestContainerDarkTheme,
    onPrimaryContainer = OnForestContainerDarkTheme,
    secondary = SageSecondaryDarkTheme,
    onSecondary = OnSageSecondaryDarkTheme,
    secondaryContainer = SageContainerDarkTheme,
    onSecondaryContainer = OnSageContainerDarkTheme,
    tertiary = WarmOrangeDarkTheme,
    onTertiary = OnWarmOrangeDarkTheme,
    tertiaryContainer = WarmOrangeContainerDarkTheme,
    onTertiaryContainer = OnWarmOrangeContainerDarkTheme,
    background = BackgroundDark,
    onBackground = Color(0xFFECEFED),
    surface = SurfaceDark,
    onSurface = Color(0xFFECEFED),
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = BorderDark,
    outlineVariant = BorderDark,
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = SoftSage,
    onPrimaryContainer = OnSoftSage,
    secondary = SoftSage,
    onSecondary = OnSoftSage,
    secondaryContainer = SoftSageLight,
    onSecondaryContainer = OnSoftSage,
    tertiary = WarmOrange,
    onTertiary = Color.White,
    tertiaryContainer = WarmOrangeSoft,
    onTertiaryContainer = OnWarmOrangeSoft,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = AppSurface,
    onSurface = TextPrimary,
    surfaceVariant = AppSurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight,
    outlineVariant = DividerLight,
    error = StatusRejectedText,
    onError = Color.White,
    errorContainer = StatusRejectedBg,
    onErrorContainer = StatusRejectedText,
)

@Composable
fun StayEaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = StayEaseShapes,
        content = content,
    )
}

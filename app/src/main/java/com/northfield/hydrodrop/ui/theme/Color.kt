package com.northfield.hydrodrop.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val HydroLightBackground = Color(0xFFEAF3F8)
val HydroLightSurface = Color(0xFFF2F8FB)
val HydroLightSurfaceLow = Color(0xFFFFFFFF)
val HydroLightSurfaceMid = Color(0xFFE2EFF6)
val HydroLightSurfaceHigh = Color(0xFFD5E7F1)
val HydroLightOnSurface = Color(0xFF0B1922)
val HydroLightOnSurfaceVariant = Color(0xFF354D5C)
val HydroLightPrimary = Color(0xFF026BA8)
val HydroLightPrimaryContainer = Color(0xFFCBE8FA)
val HydroLightOnPrimaryContainer = Color(0xFF042C47)
val HydroLightSecondary = Color(0xFF00796B)
val HydroLightSecondaryContainer = Color(0xFFB8F2E8)
val HydroLightOnSecondaryContainer = Color(0xFF002B25)
val HydroLightTertiary = Color(0xFFB45309)
val HydroLightError = Color(0xFFB91C1C)
val HydroLightOutline = Color(0xFF8FAAB8)

val HydroDarkBackground = Color(0xFF071118)
val HydroDarkSurface = Color(0xFF0B1922)
val HydroDarkSurfaceLow = Color(0xFF10222E)
val HydroDarkSurfaceMid = Color(0xFF152B39)
val HydroDarkSurfaceHigh = Color(0xFF1D3849)
val HydroDarkOnSurface = Color(0xFFEBF5FA)
val HydroDarkOnSurfaceVariant = Color(0xFF9FC0D1)
val HydroDarkPrimary = Color(0xFF4FC3F7)
val HydroDarkOnPrimary = Color(0xFF032436)
val HydroDarkPrimaryContainer = Color(0xFF0A466B)
val HydroDarkOnPrimaryContainer = Color(0xFFCFEFFF)
val HydroDarkSecondary = Color(0xFF00BFA5)
val HydroDarkOnSecondary = Color(0xFF002923)
val HydroDarkSecondaryContainer = Color(0xFF004D42)
val HydroDarkOnSecondaryContainer = Color(0xFFB2F5EA)
val HydroDarkTertiary = Color(0xFFFBBF24)
val HydroDarkError = Color(0xFFF87171)
val HydroDarkOutline = Color(0xFF365568)

val HydroLightColorScheme = lightColorScheme(
    primary = HydroLightPrimary,
    onPrimary = Color.White,
    primaryContainer = HydroLightPrimaryContainer,
    onPrimaryContainer = HydroLightOnPrimaryContainer,
    secondary = HydroLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = HydroLightSecondaryContainer,
    onSecondaryContainer = HydroLightOnSecondaryContainer,
    tertiary = HydroLightTertiary,
    onTertiary = Color.White,
    background = HydroLightBackground,
    onBackground = HydroLightOnSurface,
    surface = HydroLightSurface,
    onSurface = HydroLightOnSurface,
    surfaceVariant = HydroLightSurfaceMid,
    onSurfaceVariant = HydroLightOnSurfaceVariant,
    surfaceContainerLow = HydroLightSurfaceLow,
    surfaceContainer = HydroLightSurfaceMid,
    surfaceContainerHigh = HydroLightSurfaceHigh,
    outline = HydroLightOutline,
    error = HydroLightError,
    onError = Color.White,
)

val HydroDarkColorScheme = darkColorScheme(
    primary = HydroDarkPrimary,
    onPrimary = HydroDarkOnPrimary,
    primaryContainer = HydroDarkPrimaryContainer,
    onPrimaryContainer = HydroDarkOnPrimaryContainer,
    secondary = HydroDarkSecondary,
    onSecondary = HydroDarkOnSecondary,
    secondaryContainer = HydroDarkSecondaryContainer,
    onSecondaryContainer = HydroDarkOnSecondaryContainer,
    tertiary = HydroDarkTertiary,
    onTertiary = HydroDarkSurface,
    background = HydroDarkBackground,
    onBackground = HydroDarkOnSurface,
    surface = HydroDarkSurface,
    onSurface = HydroDarkOnSurface,
    surfaceVariant = HydroDarkSurfaceMid,
    onSurfaceVariant = HydroDarkOnSurfaceVariant,
    surfaceContainerLow = HydroDarkSurfaceLow,
    surfaceContainer = HydroDarkSurfaceMid,
    surfaceContainerHigh = HydroDarkSurfaceHigh,
    outline = HydroDarkOutline,
    error = HydroDarkError,
    onError = HydroDarkSurface,
)

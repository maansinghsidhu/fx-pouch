package com.northfield.fxpouch.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Light — Warm Linen Folio
val LinenBackground = Color(0xFFF9F6F0)
val LinenSurfaceLowest = Color(0xFFFFFFFF)
val LinenSurfaceLow = Color(0xFFF3EFE6)
val LinenSurface = Color(0xFFECE6DA)
val LinenSurfaceHigh = Color(0xFFE4DDD0)
val LinenSurfaceHighest = Color(0xFFDCD4C5)
val InkOnLinen = Color(0xFF181613)
val InkMutedOnLinen = Color(0xFF524B42)

val CustomsTeal = Color(0xFF0F766E)
val CustomsTealContainer = Color(0xFFCCFBF1)
val OnCustomsTealContainer = Color(0xFF0D3D38)

val StampCrimson = Color(0xFFE11D48)
val StampCrimsonContainer = Color(0xFFFFE4E6)
val OnStampCrimsonContainer = Color(0xFF881337)

val BrassAmber = Color(0xFF92400E)
val BrassAmberContainer = Color(0xFFFEF3C7)
val OnBrassAmberContainer = Color(0xFF451A03)

val FolioOutline = Color(0xFF7A7267)
val FolioOutlineVariant = Color(0xFFCFC7B8)

// Dark — Night Boarding Ink
val NightBackground = Color(0xFF141210)
val NightSurfaceLowest = Color(0xFF0E0C0A)
val NightSurfaceLow = Color(0xFF1D1A17)
val NightSurface = Color(0xFF24201C)
val NightSurfaceHigh = Color(0xFF2E2924)
val NightSurfaceHighest = Color(0xFF39332D)
val InkOnNight = Color(0xFFF5F1E8)
val InkMutedOnNight = Color(0xFFC7BFB3)

val LuminousTeal = Color(0xFF2DD4BF)
val OnLuminousTeal = Color(0xFF062E2A)
val LuminousTealContainer = Color(0xFF115E59)
val OnLuminousTealContainer = Color(0xFFCCFBF1)

val StampCoral = Color(0xFFFB7185)
val OnStampCoral = Color(0xFF4C0519)
val StampCoralContainer = Color(0xFF9F1239)
val OnStampCoralContainer = Color(0xFFFFE4E6)

val WarmBrass = Color(0xFFFBBF24)
val OnWarmBrass = Color(0xFF3E1F00)
val WarmBrassContainer = Color(0xFF78350F)
val OnWarmBrassContainer = Color(0xFFFEF3C7)

val NightOutline = Color(0xFF948B7E)
val NightOutlineVariant = Color(0xFF443D35)

val FxLightColorScheme = lightColorScheme(
    primary = CustomsTeal,
    onPrimary = Color.White,
    primaryContainer = CustomsTealContainer,
    onPrimaryContainer = OnCustomsTealContainer,
    secondary = StampCrimson,
    onSecondary = Color.White,
    secondaryContainer = StampCrimsonContainer,
    onSecondaryContainer = OnStampCrimsonContainer,
    tertiary = BrassAmber,
    onTertiary = Color.White,
    tertiaryContainer = BrassAmberContainer,
    onTertiaryContainer = OnBrassAmberContainer,
    background = LinenBackground,
    onBackground = InkOnLinen,
    surface = LinenBackground,
    onSurface = InkOnLinen,
    surfaceVariant = LinenSurface,
    onSurfaceVariant = InkMutedOnLinen,
    surfaceContainerLowest = LinenSurfaceLowest,
    surfaceContainerLow = LinenSurfaceLow,
    surfaceContainer = LinenSurface,
    surfaceContainerHigh = LinenSurfaceHigh,
    surfaceContainerHighest = LinenSurfaceHighest,
    outline = FolioOutline,
    outlineVariant = FolioOutlineVariant,
    error = StampCrimson,
    onError = Color.White,
    errorContainer = StampCrimsonContainer,
    onErrorContainer = OnStampCrimsonContainer,
)

val FxDarkColorScheme = darkColorScheme(
    primary = LuminousTeal,
    onPrimary = OnLuminousTeal,
    primaryContainer = LuminousTealContainer,
    onPrimaryContainer = OnLuminousTealContainer,
    secondary = StampCoral,
    onSecondary = OnStampCoral,
    secondaryContainer = StampCoralContainer,
    onSecondaryContainer = OnStampCoralContainer,
    tertiary = WarmBrass,
    onTertiary = OnWarmBrass,
    tertiaryContainer = WarmBrassContainer,
    onTertiaryContainer = OnWarmBrassContainer,
    background = NightBackground,
    onBackground = InkOnNight,
    surface = NightBackground,
    onSurface = InkOnNight,
    surfaceVariant = NightSurface,
    onSurfaceVariant = InkMutedOnNight,
    surfaceContainerLowest = NightSurfaceLowest,
    surfaceContainerLow = NightSurfaceLow,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = NightSurfaceHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = StampCoral,
    onError = OnStampCoral,
    errorContainer = StampCoralContainer,
    onErrorContainer = OnStampCoralContainer,
)

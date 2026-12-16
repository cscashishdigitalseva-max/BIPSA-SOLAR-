package com.bipsasolar.customer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class BipsaExtendedColors(
    val solarGreen: Color,
    val deepForest: Color,
    val solarYellow: Color,
    val skyBlue: Color,
    val freshMint: Color,
    val pending: Color,
    val pendingContainer: Color,
    val underReview: Color,
    val underReviewContainer: Color,
    val approved: Color,
    val approvedContainer: Color,
    val rejected: Color,
    val rejectedContainer: Color,
    val reupload: Color,
    val reuploadContainer: Color,
    val completed: Color,
    val completedContainer: Color,
    val heroGradientStart: Color,
    val heroGradientMid: Color,
    val heroGradientEnd: Color,
    val isDark: Boolean
)

val LocalBipsaColors = staticCompositionLocalOf {
    BipsaExtendedColors(
        solarGreen = SolarGreen,
        deepForest = DeepForestGreen,
        solarYellow = GoldenSolarYellow,
        skyBlue = SkyBlue,
        freshMint = FreshMint,
        pending = StatusPendingLight,
        pendingContainer = StatusPendingContainerLight,
        underReview = StatusUnderReviewLight,
        underReviewContainer = StatusUnderReviewContainerLight,
        approved = StatusApprovedLight,
        approvedContainer = StatusApprovedContainerLight,
        rejected = StatusRejectedLight,
        rejectedContainer = StatusRejectedContainerLight,
        reupload = StatusReuploadLight,
        reuploadContainer = StatusReuploadContainerLight,
        completed = StatusCompletedLight,
        completedContainer = StatusCompletedContainerLight,
        heroGradientStart = DeepForestGreen,
        heroGradientMid = SolarGreen,
        heroGradientEnd = SkyBlue,
        isDark = false
    )
}

private val BipsaLightColorScheme = lightColorScheme(
    primary = SolarGreen,
    onPrimary = PureWhite,
    primaryContainer = FreshMint,
    onPrimaryContainer = DeepForestGreen,
    secondary = GoldenSolarYellow,
    onSecondary = Color(0xFF2E1E00),
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = SkyBlue,
    onTertiary = PureWhite,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = StatusRejectedLight,
    onError = PureWhite,
    errorContainer = StatusRejectedContainerLight,
    onErrorContainer = Color(0xFF5C0A0A)
)

private val BipsaDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF05110E),
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = StatusRejectedDark,
    onError = Color(0xFF470808),
    errorContainer = StatusRejectedContainerDark,
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightExtendedColors = BipsaExtendedColors(
    solarGreen = SolarGreen,
    deepForest = DeepForestGreen,
    solarYellow = GoldenSolarYellow,
    skyBlue = SkyBlue,
    freshMint = FreshMint,
    pending = StatusPendingLight,
    pendingContainer = StatusPendingContainerLight,
    underReview = StatusUnderReviewLight,
    underReviewContainer = StatusUnderReviewContainerLight,
    approved = StatusApprovedLight,
    approvedContainer = StatusApprovedContainerLight,
    rejected = StatusRejectedLight,
    rejectedContainer = StatusRejectedContainerLight,
    reupload = StatusReuploadLight,
    reuploadContainer = StatusReuploadContainerLight,
    completed = StatusCompletedLight,
    completedContainer = StatusCompletedContainerLight,
    heroGradientStart = DeepForestGreen,
    heroGradientMid = SolarGreen,
    heroGradientEnd = Color(0xFF14919B),
    isDark = false
)

private val DarkExtendedColors = BipsaExtendedColors(
    solarGreen = DarkPrimary,
    deepForest = Color(0xFF0A2E28),
    solarYellow = DarkSecondary,
    skyBlue = DarkTertiary,
    freshMint = Color(0xFF12372C),
    pending = StatusPendingDark,
    pendingContainer = StatusPendingContainerDark,
    underReview = StatusUnderReviewDark,
    underReviewContainer = StatusUnderReviewContainerDark,
    approved = StatusApprovedDark,
    approvedContainer = StatusApprovedContainerDark,
    rejected = StatusRejectedDark,
    rejectedContainer = StatusRejectedContainerDark,
    reupload = StatusReuploadDark,
    reuploadContainer = StatusReuploadContainerDark,
    completed = StatusCompletedDark,
    completedContainer = StatusCompletedContainerDark,
    heroGradientStart = Color(0xFF05241F),
    heroGradientMid = Color(0xFF094E33),
    heroGradientEnd = Color(0xFF0C5B78),
    isDark = true
)

val BipsaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

enum class AppThemeMode { SYSTEM, LIGHT, DARK }

@Composable
fun BipsaSolarTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val colorScheme = if (darkTheme) BipsaDarkColorScheme else BipsaLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalBipsaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BipsaTypography,
            shapes = BipsaShapes,
            content = content
        )
    }
}

object BipsaTheme {
    val extended: BipsaExtendedColors
        @Composable
        get() = LocalBipsaColors.current
}

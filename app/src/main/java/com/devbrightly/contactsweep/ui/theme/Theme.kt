package com.devbrightly.contactsweep.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// True neutral dark surfaces (avoids Material's default violet-grey tint)
val DarkBackground = Color(0xFF0A0A0A)
val DarkSurface = Color(0xFF131313)
val DarkSurfaceContainerLow = Color(0xFF101010)
val DarkSurfaceContainer = Color(0xFF161616)
val DarkSurfaceContainerHigh = Color(0xFF1C1C1C)
val DarkSurfaceContainerHighest = Color(0xFF232323)
val DarkOutline = Color(0xFF3A3A3A)
val DarkOutlineVariant = Color(0xFF252525)
val DarkOnSurface = Color(0xFFE6E6E6)
val DarkOnSurfaceVariant = Color(0xFFA6A6A6)

// Warm paper light surfaces (soft contrast, lets status & accent pills pop)
val LightBackground = Color(0xFFF7F5F1)
val LightSurface = Color(0xFFFDFCFA)
val LightSurfaceContainerLow = Color(0xFFFAF8F5)
val LightSurfaceContainer = Color(0xFFF3F0EA)
val LightSurfaceContainerHigh = Color(0xFFECE8E1)
val LightSurfaceContainerHighest = Color(0xFFE4DFD7)
val LightOutline = Color(0xFF8D8880)
val LightOutlineVariant = Color(0xFFDCD7CE)
val LightOnSurface = Color(0xFF1E1C19)
val LightOnSurfaceVariant = Color(0xFF605C55)

// Brand Accent — Emerald / Mint inspired by clean messaging & utility apps
val SweepEmeraldDark = Color(0xFF34D399)
val SweepEmeraldLight = Color(0xFF0B7A5F)
val SweepEmeraldContainerDark = Color(0xFF073327)
val SweepEmeraldContainerLight = Color(0xFFD1FAE8)

val SweepErrorDark = Color(0xFFFF6B6B)
val SweepErrorLight = Color(0xFFD32F2F)
val SweepErrorContainerDark = Color(0xFF3B1214)
val SweepErrorContainerLight = Color(0xFFFDE8E8)

val SweepWarningDark = Color(0xFFFFB74D)
val SweepWarningLight = Color(0xFFB45309)

val LocalDarkTheme = staticCompositionLocalOf { true }
val LocalGlassEnabled = staticCompositionLocalOf { true }

private val DarkColorScheme = darkColorScheme(
    primary = SweepEmeraldDark,
    onPrimary = Color(0xFF00291D),
    primaryContainer = SweepEmeraldContainerDark,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFF8CE0C5),
    onSecondary = Color(0xFF072B20),
    secondaryContainer = Color(0xFF192824),
    onSecondaryContainer = Color(0xFFCDEEE2),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainerHigh,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF070707),
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = SweepErrorDark,
    onError = Color(0xFF470004),
    errorContainer = SweepErrorContainerDark,
    onErrorContainer = Color(0xFFFFD6D6),
)

private val LightColorScheme = lightColorScheme(
    primary = SweepEmeraldLight,
    onPrimary = Color.White,
    primaryContainer = SweepEmeraldContainerLight,
    onPrimaryContainer = Color(0xFF003326),
    secondary = Color(0xFF47635A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3EFEA),
    onSecondaryContainer = Color(0xFF0E2921),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainerHigh,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFFFFFEFC),
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = SweepErrorLight,
    onError = Color.White,
    errorContainer = SweepErrorContainerLight,
    onErrorContainer = Color(0xFF5F1111),
)

private val SweepTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
    ),
)

@Composable
fun ContactSweepTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    glassEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalGlassEnabled provides glassEnabled,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SweepTypography,
            content = content,
        )
    }
}

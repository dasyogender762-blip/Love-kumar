package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = KiranaGreen,
    onPrimary = Color.White,
    primaryContainer = KiranaGreenLight,
    onPrimaryContainer = KiranaGreenDark,
    secondary = KiranaGreenMuted,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7EAE0),
    onSecondaryContainer = KiranaGreenDark,
    tertiary = KiranaMarigold,
    onTertiary = Color.White,
    tertiaryContainer = KiranaMarigoldLight,
    onTertiaryContainer = Color(0xFF543200),
    background = KiranaSurfaceBg,
    onBackground = Color(0xFF1A241E),
    surface = KiranaCardBg,
    onSurface = Color(0xFF1A241E),
    surfaceVariant = Color(0xFFE9F1EB),
    onSurfaceVariant = KiranaTextMuted,
    outline = KiranaBorder,
    outlineVariant = Color(0xFFE3ECE5),
    error = KiranaError,
    errorContainer = KiranaErrorContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = KiranaGreenNight,
    onPrimary = KiranaOnGreenNight,
    primaryContainer = KiranaGreenContainerNight,
    onPrimaryContainer = Color(0xFFBDF2CF),
    secondary = Color(0xFFA9C9B6),
    onSecondary = Color(0xFF1A3626),
    secondaryContainer = Color(0xFF284735),
    onSecondaryContainer = Color(0xFFCDE7D7),
    tertiary = Color(0xFFFFC166),
    onTertiary = Color(0xFF472A00),
    tertiaryContainer = Color(0xFF664000),
    onTertiaryContainer = Color(0xFFFFDEAD),
    background = KiranaBgNight,
    onBackground = KiranaTextNight,
    surface = KiranaSurfaceNight,
    onSurface = KiranaTextNight,
    surfaceVariant = KiranaSurfaceVariantNight,
    onSurfaceVariant = KiranaTextMutedNight,
    outline = KiranaOutlineNight,
    outlineVariant = Color(0xFF2A3B31),
)

val KiranaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MohitKiranaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KiranaShapes,
        content = content,
    )
}

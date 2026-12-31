package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.example.data.preferences.RemoteThemeConfig

private val LightColors = lightColorScheme(
    primary = DeepGreen,
    onPrimary = Color.White,
    primaryContainer = DeepGreenContainer,
    onPrimaryContainer = DeepGreenDark,
    secondary = Gold,
    onSecondary = DeepGreenDark,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = Color(0xFF3E2E00),
    tertiary = DeepGreenSoft,
    onTertiary = Color.White,
    background = LightSurface,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightCard,
    surfaceContainerLow = Color(0xFFEFF9F3),
    surfaceContainer = Color(0xFFE8F3EC),
    surfaceContainerHigh = Color(0xFFE0ECE5),
    outline = LightOutline,
    outlineVariant = Color(0xFFD6E5DD)
)

private val DarkColors = darkColorScheme(
    primary = GoldBright,
    onPrimary = DeepGreenDark,
    primaryContainer = DeepGreen,
    onPrimaryContainer = Color(0xFFD7F2E6),
    secondary = Gold,
    onSecondary = DeepGreenDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldBright,
    tertiary = Color(0xFF7CD3B2),
    onTertiary = DeepGreenDark,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0D0F0E),
    surfaceContainerLow = Color(0xFF161B19),
    surfaceContainer = DarkCard,
    surfaceContainerHigh = Color(0xFF202A26),
    outline = DarkOutline,
    outlineVariant = Color(0xFF26352F)
)

private val NoorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun parseSafeHexColor(hex: String): Color? {
    val cleaned = hex.trim()
    if (cleaned.isEmpty()) return null
    return runCatching { Color(cleaned.toColorInt()) }.getOrNull()
}

private fun contrastingOnColor(background: Color): Color {
    return if (background.luminance() > 0.45f) Color(0xFF11221B) else Color.White
}

private fun buildEffectiveColorScheme(
    darkTheme: Boolean,
    remoteTheme: RemoteThemeConfig
): ColorScheme {
    val base = if (darkTheme) DarkColors else LightColors
    val parsedPrimary = parseSafeHexColor(remoteTheme.primaryColorHex)
    val parsedAccent = parseSafeHexColor(remoteTheme.accentColorHex)

    if (remoteTheme.isDefault && parsedAccent == null) return base
    if (parsedPrimary == null && parsedAccent == null) return base

    return if (darkTheme) {
        val accent = parsedAccent ?: base.primary
        val container = parsedPrimary ?: base.primaryContainer
        val safePrimary = if (accent.luminance() < 0.35f) lerp(accent, Color.White, 0.45f) else accent
        val secondaryContainer = lerp(container, accent, 0.24f)
        base.copy(
            primary = safePrimary,
            onPrimary = contrastingOnColor(safePrimary),
            primaryContainer = container,
            onPrimaryContainer = contrastingOnColor(container),
            secondary = accent,
            onSecondary = contrastingOnColor(accent),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = contrastingOnColor(secondaryContainer)
        )
    } else {
        val primary = parsedPrimary ?: base.primary
        val accent = parsedAccent ?: base.secondary
        val safePrimary = if (primary.luminance() > 0.72f) lerp(primary, Color(0xFF0B3D26), 0.45f) else primary
        val primaryContainer = lerp(Color.White, safePrimary, 0.14f)
        val secondaryContainer = lerp(Color.White, accent, 0.22f)
        base.copy(
            primary = safePrimary,
            onPrimary = contrastingOnColor(safePrimary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = contrastingOnColor(primaryContainer),
            secondary = accent,
            onSecondary = contrastingOnColor(accent),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = contrastingOnColor(secondaryContainer),
            surfaceContainerLow = lerp(base.surfaceContainerLow, safePrimary, 0.04f)
        )
    }
}

@Composable
fun NoorEHudaTheme(
    darkTheme: Boolean = false,
    isRtl: Boolean = false,
    languageCode: String = "en",
    remoteTheme: RemoteThemeConfig = RemoteThemeConfig(),
    content: @Composable () -> Unit
) {
    val colorScheme = remember(darkTheme, remoteTheme) {
        buildEffectiveColorScheme(darkTheme, remoteTheme)
    }
    val typography = remember(languageCode) {
        buildNoorTypography(languageCode)
    }
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = NoorShapes,
            content = content
        )
    }
}

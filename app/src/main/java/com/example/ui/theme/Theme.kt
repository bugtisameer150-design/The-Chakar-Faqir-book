package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

enum class BookReadingTheme(val urduLabel: String) {
    PAPER("کاغذ"),
    SEPIA("قدیم"),
    NIGHT("شب")
}

@Immutable
data class BookPalette(
    val pageBackground: Color,
    val pageSurface: Color,
    val pageSurfaceElevated: Color,
    val primaryInk: Color,
    val secondaryInk: Color,
    val accent: Color,
    val borderGold: Color,
    val isDark: Boolean
)

val PaperPalette = BookPalette(
    pageBackground = PaperBg,
    pageSurface = PaperSurface,
    pageSurfaceElevated = PaperSurfaceHigh,
    primaryInk = PaperInk,
    secondaryInk = PaperInkMuted,
    accent = EmeraldDeep,
    borderGold = GoldAntique,
    isDark = false
)

val SepiaPalette = BookPalette(
    pageBackground = SepiaBg,
    pageSurface = SepiaSurface,
    pageSurfaceElevated = SepiaSurfaceHigh,
    primaryInk = SepiaInk,
    secondaryInk = SepiaInkMuted,
    accent = SepiaAccent,
    borderGold = GoldAntique,
    isDark = false
)

val NightPalette = BookPalette(
    pageBackground = NightBg,
    pageSurface = NightSurface,
    pageSurfaceElevated = NightSurfaceHigh,
    primaryInk = NightInk,
    secondaryInk = NightInkMuted,
    accent = EmeraldLuminous,
    borderGold = GoldMuted,
    isDark = true
)

val LocalBookPalette = staticCompositionLocalOf { PaperPalette }

private val BookLightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightTint,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldAntique,
    onSecondary = Color.White,
    background = PaperBg,
    onBackground = PaperInk,
    surface = PaperBg,
    onSurface = PaperInk,
    surfaceVariant = PaperSurface,
    onSurfaceVariant = PaperInkMuted,
    outline = GoldAntique
)

private val BookSepiaColorScheme = lightColorScheme(
    primary = SepiaAccent,
    onPrimary = Color.White,
    primaryContainer = SepiaSurfaceHigh,
    onPrimaryContainer = SepiaInk,
    secondary = GoldAntique,
    onSecondary = Color.White,
    background = SepiaBg,
    onBackground = SepiaInk,
    surface = SepiaBg,
    onSurface = SepiaInk,
    surfaceVariant = SepiaSurface,
    onSurfaceVariant = SepiaInkMuted,
    outline = GoldAntique
)

private val BookNightColorScheme = darkColorScheme(
    primary = EmeraldLuminous,
    onPrimary = NightBg,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = EmeraldLightTint,
    secondary = GoldMuted,
    onSecondary = NightBg,
    background = NightBg,
    onBackground = NightInk,
    surface = NightBg,
    onSurface = NightInk,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightInkMuted,
    outline = GoldMuted
)

@Composable
fun ChakarFaqirBookTheme(
    readingTheme: BookReadingTheme = BookReadingTheme.PAPER,
    content: @Composable () -> Unit
) {
    val (colorScheme, bookPalette) = when (readingTheme) {
        BookReadingTheme.PAPER -> BookLightColorScheme to PaperPalette
        BookReadingTheme.SEPIA -> BookSepiaColorScheme to SepiaPalette
        BookReadingTheme.NIGHT -> BookNightColorScheme to NightPalette
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalBookPalette provides bookPalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = UrduTypography,
            content = content
        )
    }
}

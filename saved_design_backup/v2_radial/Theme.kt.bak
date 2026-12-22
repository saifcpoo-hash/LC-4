package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class LcExtendedColors(
  val brand: Color,
  val brandDeep: Color,
  val brandAccent: Color,
  val softContainer: Color,
  val onSoftContainer: Color,
  val cardBorder: Color,
  val fieldBorder: Color,
  val subtleSurface: Color,
  val rowDivider: Color,
  val labelInk: Color,
  val mutedInk: Color,
  val secondaryActionBg: Color,
  val isDark: Boolean,
)

val LocalLcColors =
  staticCompositionLocalOf {
    val defaultPalette = LcPalettes[DEFAULT_COLOR_INDEX]
    LcExtendedColors(
      brand = defaultPalette.main,
      brandDeep = defaultPalette.deep,
      brandAccent = defaultPalette.accent,
      softContainer = defaultPalette.softLight,
      onSoftContainer = defaultPalette.deep,
      cardBorder = LightCardBorder,
      fieldBorder = LightFieldBorder,
      subtleSurface = LightSurfaceSubtle,
      rowDivider = LightRowDivider,
      labelInk = LightLabelInk,
      mutedInk = LightMutedInk,
      secondaryActionBg = LightSecondaryBtn,
      isDark = false,
    )
  }

@Composable
fun LcTheme(
  paletteIndex: Int = DEFAULT_COLOR_INDEX,
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val palette = LcPalettes.getOrElse(paletteIndex) { LcPalettes[DEFAULT_COLOR_INDEX] }

  val colorScheme =
    if (darkTheme) {
      darkColorScheme(
        primary = palette.main,
        onPrimary = Color.White,
        primaryContainer = palette.softDark,
        onPrimaryContainer = palette.onSoftDark,
        secondary = palette.accent,
        onSecondary = palette.deep,
        secondaryContainer = DarkSecondaryBtn,
        onSecondaryContainer = palette.onSoftDark,
        background = DarkBackground,
        onBackground = DarkInk,
        surface = DarkSurface,
        onSurface = DarkInk,
        surfaceVariant = DarkSurfaceSubtle,
        onSurfaceVariant = DarkMutedInk,
        outline = DarkFieldBorder,
        outlineVariant = DarkCardBorder,
        error = ErrorRedDark,
      )
    } else {
      lightColorScheme(
        primary = palette.main,
        onPrimary = Color.White,
        primaryContainer = palette.softLight,
        onPrimaryContainer = palette.deep,
        secondary = palette.deep,
        onSecondary = Color.White,
        secondaryContainer = palette.softLight,
        onSecondaryContainer = palette.deep,
        background = palette.lightBackground,
        onBackground = LightInk,
        surface = LightSurface,
        onSurface = LightInk,
        surfaceVariant = palette.lightSurfaceSubtle,
        onSurfaceVariant = LightMutedInk,
        outline = palette.lightFieldBorder,
        outlineVariant = palette.lightCardBorder,
        error = ErrorRed,
      )
    }

  val extendedColors =
    if (darkTheme) {
      LcExtendedColors(
        brand = palette.main,
        brandDeep = palette.deep,
        brandAccent = palette.accent,
        softContainer = palette.softDark,
        onSoftContainer = palette.onSoftDark,
        cardBorder = DarkCardBorder,
        fieldBorder = DarkFieldBorder,
        subtleSurface = DarkSurfaceSubtle,
        rowDivider = DarkRowDivider,
        labelInk = DarkLabelInk,
        mutedInk = DarkMutedInk,
        secondaryActionBg = DarkSecondaryBtn,
        isDark = true,
      )
    } else {
      LcExtendedColors(
        brand = palette.main,
        brandDeep = palette.deep,
        brandAccent = palette.accent,
        softContainer = palette.softLight,
        onSoftContainer = palette.deep,
        cardBorder = palette.lightCardBorder,
        fieldBorder = palette.lightFieldBorder,
        subtleSurface = palette.lightSurfaceSubtle,
        rowDivider = LightRowDivider,
        labelInk = LightLabelInk,
        mutedInk = LightMutedInk,
        secondaryActionBg = palette.softLight,
        isDark = false,
      )
    }

  CompositionLocalProvider(LocalLcColors provides extendedColors) {
    MaterialTheme(colorScheme = colorScheme, typography = LcTypography, content = content)
  }
}

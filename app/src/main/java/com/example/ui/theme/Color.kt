package com.example.ui.theme

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

data class LcPaletteOption(
  val index: Int,
  @param:StringRes val nameRes: Int,
  val main: Color,
  val deep: Color,
  val accent: Color,
  val softLight: Color,
  val softDark: Color,
  val onSoftDark: Color,
  val lightBackground: Color,
  val lightSurfaceSubtle: Color,
  val lightCardBorder: Color,
  val lightFieldBorder: Color,
)

val LcPalettes =
  listOf(
    // 0. Slate Navy (أردوازي) — Calm modern steel-blue
    LcPaletteOption(
      index = 0,
      nameRes = R.string.color_slate,
      main = Color(0xFF3E5C76),
      deep = Color(0xFF233748),
      accent = Color(0xFF7D9DB8),
      softLight = Color(0xFFD5E0EA),
      softDark = Color(0xFF1A2937),
      onSoftDark = Color(0xFFB3C9DE),
      lightBackground = Color(0xFFDAE2EA),
      lightSurfaceSubtle = Color(0xFFEAEEF3),
      lightCardBorder = Color(0xFFB7C5D4),
      lightFieldBorder = Color(0xFF9FB1C4),
    ),
    // 1. Green (اخضر) — Calm eucalyptus green
    LcPaletteOption(
      index = 1,
      nameRes = R.string.color_sage,
      main = Color(0xFF4A6B5D),
      deep = Color(0xFF2B443A),
      accent = Color(0xFF83A597),
      softLight = Color(0xFFD4E2DC),
      softDark = Color(0xFF182B24),
      onSoftDark = Color(0xFFB2D1C4),
      lightBackground = Color(0xFFDBE3DF),
      lightSurfaceSubtle = Color(0xFFECF0EE),
      lightCardBorder = Color(0xFFB8C6BF),
      lightFieldBorder = Color(0xFF9FB2A9),
    ),
    // 2. Graphite (جرافيت) — Minimal monochrome charcoal
    LcPaletteOption(
      index = 2,
      nameRes = R.string.color_graphite,
      main = Color(0xFF454E59),
      deep = Color(0xFF262C34),
      accent = Color(0xFF8993A0),
      softLight = Color(0xFFD7DCE2),
      softDark = Color(0xFF1D2229),
      onSoftDark = Color(0xFFC1C9D4),
      lightBackground = Color(0xFFDCE0E5),
      lightSurfaceSubtle = Color(0xFFECEEF1),
      lightCardBorder = Color(0xFFBBC2CA),
      lightFieldBorder = Color(0xFFA2ABB6),
    ),
    // 3. Black (أسود) — Deep obsidian black distinct from Graphite
    LcPaletteOption(
      index = 3,
      nameRes = R.string.color_teal,
      main = Color(0xFF1A1C1F),
      deep = Color(0xFF050607),
      accent = Color(0xFF9EA5AF),
      softLight = Color(0xFFDCDFE3),
      softDark = Color(0xFF181A1E),
      onSoftDark = Color(0xFFD2D6DC),
      lightBackground = Color(0xFFE0E2E5),
      lightSurfaceSubtle = Color(0xFFECEEF0),
      lightCardBorder = Color(0xFFC0C4C9),
      lightFieldBorder = Color(0xFFA6ABB2),
    ),
  )

const val DEFAULT_COLOR_INDEX = 3

// Default light surfaces (fallback; active values come from the selected palette)
val LightBackground = Color(0xFFDAE2EA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceSubtle = Color(0xFFEAEEF3)
val LightCardBorder = Color(0xFFB7C5D4)
val LightFieldBorder = Color(0xFF9FB1C4)
val LightRowDivider = Color(0xFFD5DCE4)
val LightInk = Color(0xFF141C24)
val LightLabelInk = Color(0xFF334150)
val LightMutedInk = Color(0xFF596778)
val LightSecondaryBtn = Color(0xFFD5DCE4)

// Refined obsidian dark surfaces
val DarkBackground = Color(0xFF0E1217)
val DarkSurface = Color(0xFF171D25)
val DarkSurfaceSubtle = Color(0xFF212935)
val DarkCardBorder = Color(0xFF2D3847)
val DarkFieldBorder = Color(0xFF3F4E62)
val DarkRowDivider = Color(0xFF26303D)
val DarkInk = Color(0xFFF3F6FA)
val DarkLabelInk = Color(0xFFC8D2DE)
val DarkMutedInk = Color(0xFF8C9AAD)
val DarkSecondaryBtn = Color(0xFF242E3B)

val ErrorRed = Color(0xFFB91C1C)
val ErrorRedDark = Color(0xFFFCA5A5)

// Muted semantic colors for loan allocation proportion bar
val AllocationDeductionLight = Color(0xFFB87D4B)
val AllocationDeductionDark = Color(0xFFD9A06B)
val AllocationFeeLight = Color(0xFF5D7A94)
val AllocationFeeDark = Color(0xFF8AA8C4)
val DeductionAmberOnDark = Color(0xFFF5B041)

// Pure Silver architectural minimal theme tokens
val SilverCanvasLight = Color(0xFFF3F5F8)
val SilverSurfaceLight = Color(0xFFFFFFFF)
val SilverSheenLight = Color(0xFFE7EBF0)
val SilverPlateLight = Color(0xFFECEFF4)
val SilverHighlightLight = Color(0xFFF5F7FA)
val SilverBorderLight = Color(0xFFCBD2DC)
val SilverHairlineLight = Color(0xFFDFE4EC)
val SilverTrackLight = Color(0xFFD6DCE5)
val SilverInkLight = Color(0xFF10141A)
val SilverInkSoftLight = Color(0xFF333B46)
val SilverMutedLight = Color(0xFF5E6875)
val SilverAccentLight = Color(0xFF12161D)
val SilverDeductLight = Color(0xFF9A5B13)

val SilverCanvasDark = Color(0xFF0C0F14)
val SilverSurfaceDark = Color(0xFF151A22)
val SilverSheenDark = Color(0xFF1E2530)
val SilverPlateDark = Color(0xFF1B212A)
val SilverHighlightDark = Color(0xFF1A2029)
val SilverBorderDark = Color(0xFF3A4454)
val SilverHairlineDark = Color(0xFF28313E)
val SilverTrackDark = Color(0xFF2C3644)
val SilverInkDark = Color(0xFFF4F6F9)
val SilverInkSoftDark = Color(0xFFD0D7E2)
val SilverMutedDark = Color(0xFF94A0B0)
val SilverAccentDark = Color(0xFFEDF1F6)
val SilverDeductDark = Color(0xFFF5B041)

// Chrono Instrument Console theme tokens
val ChronoCanvasLight = Color(0xFFECEFF3)
val ChronoCanvasDark = Color(0xFF0A0D12)
val ChronoMonolithTopLight = Color(0xFF121720)
val ChronoMonolithBottomLight = Color(0xFF1B2330)
val ChronoMonolithTopDark = Color(0xFF131922)
val ChronoMonolithBottomDark = Color(0xFF1C2432)
val ChronoDeckLight = Color(0xFFE4E8EE)
val ChronoDeckDark = Color(0xFF11161E)
val ChronoLedgerLight = Color(0xFFFFFFFF)
val ChronoLedgerDark = Color(0xFF141A23)
val ChronoSlotDark = Color(0xFF0B0F15)
val ChronoCopperLight = Color(0xFFC96F24)
val ChronoCopperDark = Color(0xFFF3B05C)
val ChronoAmberLed = Color(0xFFE59546)
val ChronoFeeLed = Color(0xFF6B7B90)
val ChronoInkLight = Color(0xFF121821)
val ChronoInkDark = Color(0xFFF4F7FB)
val ChronoMutedLight = Color(0xFF5D6878)
val ChronoMutedDark = Color(0xFF8C98AA)

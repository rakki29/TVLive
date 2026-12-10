package com.example.model

enum class CinemaAccentVariant(
  val key: String,
  val accentArgb: Long,
  val secondaryArgb: Long,
) {
  CHAMPAGNE_GOLD("champagne_gold", 0xFFF5C451L, 0xFFFFE082L),
  COPPER_EMBER("copper_ember", 0xFFFF7A45L, 0xFFFFAB76L),
  PLATINUM_SILVER("platinum_silver", 0xFFE2E8F0L, 0xFF94A3B8L),
  ROYAL_RUBY("royal_ruby", 0xFFFB7185L, 0xFFFDA4AFL);

  companion object {
    fun fromKey(raw: String?): CinemaAccentVariant =
      entries.firstOrNull { it.key == raw } ?: CHAMPAGNE_GOLD
  }
}

enum class NeonPaletteVariant(
  val key: String,
  val primaryArgb: Long,
  val secondaryArgb: Long,
) {
  CYBER_CYAN_MAGENTA("cyber_cyan_magenta", 0xFF00F5D4L, 0xFFFF2E93L),
  ELECTRIC_VIOLET("electric_violet", 0xFFA855F7L, 0xFF38BDF8L),
  ACID_EMERALD("acid_emerald", 0xFF39FF14L, 0xFF00E5FFL),
  SOLAR_CRIMSON("solar_crimson", 0xFFFF4D4DL, 0xFFFFB020L);

  companion object {
    fun fromKey(raw: String?): NeonPaletteVariant =
      entries.firstOrNull { it.key == raw } ?: CYBER_CYAN_MAGENTA
  }
}

enum class AuroraTintVariant(
  val key: String,
  val primaryArgb: Long,
  val secondaryArgb: Long,
) {
  GLACIER_TEAL("glacier_teal", 0xFF2DD4BFL, 0xFF38BDF8L),
  NORTHERN_EMERALD("northern_emerald", 0xFF34D399L, 0xFFA7F3D0L),
  ARCTIC_SKY("arctic_sky", 0xFF38BDF8L, 0xFF818CF8L),
  LAVENDER_MIST("lavender_mist", 0xFFA78BFAL, 0xFF2DD4BFL);

  companion object {
    fun fromKey(raw: String?): AuroraTintVariant =
      entries.firstOrNull { it.key == raw } ?: GLACIER_TEAL
  }
}

enum class ThemeGlassOpacity(
  val key: String,
  val surfaceAlpha: Float,
  val panelAlpha: Float,
) {
  AIRY("airy", 0.36f, 0.44f),
  BALANCED("balanced", 0.64f, 0.72f),
  DEEP("deep", 0.88f, 0.92f);

  companion object {
    fun fromKey(raw: String?): ThemeGlassOpacity =
      entries.firstOrNull { it.key == raw } ?: BALANCED
  }
}

enum class ThemeInfoBarSize(
  val key: String,
  val scaleMultiplier: Float,
) {
  SLIM("slim", 0.84f),
  BALANCED("balanced", 1.0f),
  THEATER("theater", 1.18f);

  companion object {
    fun fromKey(raw: String?): ThemeInfoBarSize =
      entries.firstOrNull { it.key == raw } ?: BALANCED
  }
}

enum class ThemeFontScale(
  val key: String,
  val multiplier: Float,
) {
  COMPACT("compact", 0.94f),
  STANDARD("standard", 1.0f),
  LARGE("large", 1.12f);

  companion object {
    fun fromKey(raw: String?): ThemeFontScale =
      entries.firstOrNull { it.key == raw } ?: STANDARD
  }
}

data class CinemaThemeStylePreferences(
  val accentVariant: CinemaAccentVariant = CinemaAccentVariant.CHAMPAGNE_GOLD,
  val glassOpacity: ThemeGlassOpacity = ThemeGlassOpacity.BALANCED,
  val infoBarSize: ThemeInfoBarSize = ThemeInfoBarSize.BALANCED,
  val showGoldShimmer: Boolean = true,
  val fontScale: ThemeFontScale = ThemeFontScale.STANDARD,
)

data class NeonThemeStylePreferences(
  val paletteVariant: NeonPaletteVariant = NeonPaletteVariant.CYBER_CYAN_MAGENTA,
  val glassOpacity: ThemeGlassOpacity = ThemeGlassOpacity.BALANCED,
  val infoBarSize: ThemeInfoBarSize = ThemeInfoBarSize.BALANCED,
  val angularGeometry: Boolean = true,
  val showNeonGlow: Boolean = true,
  val fontScale: ThemeFontScale = ThemeFontScale.STANDARD,
)

data class AuroraThemeStylePreferences(
  val tintVariant: AuroraTintVariant = AuroraTintVariant.GLACIER_TEAL,
  val glassOpacity: ThemeGlassOpacity = ThemeGlassOpacity.AIRY,
  val infoBarSize: ThemeInfoBarSize = ThemeInfoBarSize.BALANCED,
  val pillShapes: Boolean = true,
  val fontScale: ThemeFontScale = ThemeFontScale.STANDARD,
)

data class AllCustomThemeStyles(
  val cinema: CinemaThemeStylePreferences = CinemaThemeStylePreferences(),
  val neon: NeonThemeStylePreferences = NeonThemeStylePreferences(),
  val aurora: AuroraThemeStylePreferences = AuroraThemeStylePreferences(),
)

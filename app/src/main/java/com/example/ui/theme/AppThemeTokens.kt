package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AllCustomThemeStyles
import com.example.model.AppThemeMode
import com.example.model.ThemeInfoBarSize

enum class ThemeActiveIndicatorStyle {
  STANDARD_BORDER,
  RECEIVER_ARROW,
  CINEMA_GOLD_BAR,
  NEON_PULSE_DOT,
  AURORA_PILL,
}

enum class ThemeChannelListLayout {
  STANDARD_SIDEBAR,
  RECEIVER_PARABOLE,
  CINEMA_THEATER,
  NEON_CYBER_GRID,
  AURORA_CAROUSEL_DOCK,
}

enum class ThemeInfoBarLayout {
  STANDARD_CARD,
  RECEIVER_PANEL,
  CINEMA_LETTERBOX,
  NEON_DUAL_POD,
  AURORA_CAPSULE,
}

@Immutable
data class AppThemeTokens(
  val mode: AppThemeMode,
  val isRichCustomTheme: Boolean,
  val channelListLayout: ThemeChannelListLayout,
  val infoBarLayout: ThemeInfoBarLayout,
  val infoBarSize: ThemeInfoBarSize,
  val surfaceAlpha: Float,
  val panelAlpha: Float,
  val backdropOverlayColor: Color,
  val panelTopColor: Color,
  val panelBottomColor: Color,
  val infoBarBrush: Brush,
  val sidebarBrush: Brush,
  val cardSurface: Color,
  val cardElevated: Color,
  val cardSelected: Color,
  val cardFocused: Color,
  val cardFocusedInk: Color,
  val borderDefault: Color,
  val borderSelected: Color,
  val borderFocused: Color,
  val accentPrimary: Color,
  val accentSecondary: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val liveDotColor: Color,
  val timeshiftColor: Color,
  val progressTrackColor: Color,
  val progressFillBrush: Brush,
  val progressThumbColor: Color,
  val numberBadgeBrush: Brush,
  val numberBadgeTextColor: Color,
  val showAccentHairline: Boolean,
  val accentHairlineBrush: Brush,
  val showGlowBorder: Boolean,
  val infoBarShape: Shape,
  val cardShape: Shape,
  val rowShape: Shape,
  val pillShape: Shape,
  val dialogShape: Shape,
  val logoShape: Shape,
  val logoCornerRadius: Dp,
  val logoTransparentBg: Boolean,
  val focusScale: Float,
  val fontScaleMultiplier: Float,
  val activeIndicatorStyle: ThemeActiveIndicatorStyle,
) {
  companion object {
    fun resolve(
      mode: AppThemeMode,
      customStyles: AllCustomThemeStyles = AllCustomThemeStyles(),
    ): AppThemeTokens =
      when (mode) {
        AppThemeMode.DEFAULT -> defaultTokens()
        AppThemeMode.RECEIVER -> receiverTokens()
        AppThemeMode.CINEMA_OLED -> cinemaOledTokens(customStyles)
        AppThemeMode.NEON_PULSE -> neonPulseTokens(customStyles)
        AppThemeMode.AURORA_GLASS -> auroraGlassTokens(customStyles)
      }

    private fun defaultTokens(): AppThemeTokens {
      val whiteBrush = Brush.horizontalGradient(listOf(Color.White, Color.White))
      val glassBrush = Brush.verticalGradient(listOf(BroadcastSurfaceGlass, BroadcastSurfaceGlass))
      return AppThemeTokens(
        mode = AppThemeMode.DEFAULT,
        isRichCustomTheme = false,
        channelListLayout = ThemeChannelListLayout.STANDARD_SIDEBAR,
        infoBarLayout = ThemeInfoBarLayout.STANDARD_CARD,
        infoBarSize = ThemeInfoBarSize.BALANCED,
        surfaceAlpha = 0.90f,
        panelAlpha = 0.94f,
        backdropOverlayColor = BroadcastBackground.copy(alpha = 0.95f),
        panelTopColor = BroadcastSurfaceGlass,
        panelBottomColor = BroadcastSurfaceGlass,
        infoBarBrush = glassBrush,
        sidebarBrush = glassBrush,
        cardSurface = BroadcastSurface,
        cardElevated = BroadcastSurfaceElevated,
        cardSelected = Color.White.copy(alpha = 0.12f),
        cardFocused = BroadcastCardFocused,
        cardFocusedInk = Color(0xFF090A0D),
        borderDefault = BroadcastBorder,
        borderSelected = Color.White.copy(alpha = 0.65f),
        borderFocused = Color.White,
        accentPrimary = Color.White,
        accentSecondary = BroadcastOrange,
        textPrimary = BroadcastTextPrimary,
        textSecondary = BroadcastTextSecondary,
        liveDotColor = BroadcastLiveDot,
        timeshiftColor = BroadcastAmber,
        progressTrackColor = BroadcastBorder,
        progressFillBrush = whiteBrush,
        progressThumbColor = Color.White,
        numberBadgeBrush = whiteBrush,
        numberBadgeTextColor = Color(0xFF090A0D),
        showAccentHairline = false,
        accentHairlineBrush = whiteBrush,
        showGlowBorder = false,
        infoBarShape = RoundedCornerShape(18.dp),
        cardShape = RoundedCornerShape(16.dp),
        rowShape = RoundedCornerShape(12.dp),
        pillShape = RoundedCornerShape(10.dp),
        dialogShape = RoundedCornerShape(18.dp),
        logoShape = RoundedCornerShape(14.dp),
        logoCornerRadius = 14.dp,
        logoTransparentBg = false,
        focusScale = 1f,
        fontScaleMultiplier = 1f,
        activeIndicatorStyle = ThemeActiveIndicatorStyle.STANDARD_BORDER,
      )
    }

    private fun receiverTokens(): AppThemeTokens {
      val headerBrush = Brush.horizontalGradient(listOf(ReceiverHeaderStart, ReceiverHeaderEnd))
      val panelBrush = Brush.verticalGradient(listOf(ReceiverPanelTop, ReceiverPanelBottom))
      return AppThemeTokens(
        mode = AppThemeMode.RECEIVER,
        isRichCustomTheme = false,
        channelListLayout = ThemeChannelListLayout.RECEIVER_PARABOLE,
        infoBarLayout = ThemeInfoBarLayout.RECEIVER_PANEL,
        infoBarSize = ThemeInfoBarSize.BALANCED,
        surfaceAlpha = 0.92f,
        panelAlpha = 0.96f,
        backdropOverlayColor = Color(0xFF040B1F).copy(alpha = 0.96f),
        panelTopColor = ReceiverPanelTop,
        panelBottomColor = ReceiverPanelBottom,
        infoBarBrush = panelBrush,
        sidebarBrush = panelBrush,
        cardSurface = ReceiverRowBg,
        cardElevated = ReceiverBadgeBg,
        cardSelected = ReceiverHeaderStart.copy(alpha = 0.55f),
        cardFocused = ReceiverRowFocusStart,
        cardFocusedInk = ReceiverHighlightInk,
        borderDefault = ReceiverBorderBlue,
        borderSelected = ReceiverRowFocusBorder.copy(alpha = 0.7f),
        borderFocused = ReceiverRowFocusBorder,
        accentPrimary = ReceiverRowFocusBorder,
        accentSecondary = ReceiverHeaderArrowBg,
        textPrimary = Color.White,
        textSecondary = ReceiverTextSecondary,
        liveDotColor = BroadcastLiveDot,
        timeshiftColor = ReceiverAccentGold,
        progressTrackColor = ReceiverBorderBlue,
        progressFillBrush = headerBrush,
        progressThumbColor = ReceiverRowFocusBorder,
        numberBadgeBrush = headerBrush,
        numberBadgeTextColor = Color.White,
        showAccentHairline = false,
        accentHairlineBrush = headerBrush,
        showGlowBorder = false,
        infoBarShape = RoundedCornerShape(18.dp),
        cardShape = RoundedCornerShape(16.dp),
        rowShape = RoundedCornerShape(0.dp),
        pillShape = RoundedCornerShape(10.dp),
        dialogShape = RoundedCornerShape(18.dp),
        logoShape = RoundedCornerShape(6.dp),
        logoCornerRadius = 6.dp,
        logoTransparentBg = true,
        focusScale = 1.036f,
        fontScaleMultiplier = 1f,
        activeIndicatorStyle = ThemeActiveIndicatorStyle.RECEIVER_ARROW,
      )
    }

    private fun cinemaOledTokens(styles: AllCustomThemeStyles): AppThemeTokens {
      val cfg = styles.cinema
      val primary = Color(cfg.accentVariant.accentArgb)
      val secondary = Color(cfg.accentVariant.secondaryArgb)
      val surfaceAlpha = cfg.glassOpacity.surfaceAlpha
      val panelAlpha = cfg.glassOpacity.panelAlpha
      val obsidianTop = Color(0xFF07070A).copy(alpha = panelAlpha)
      val obsidianBottom = Color(0xFF020204).copy(alpha = panelAlpha)
      val shimmerBrush =
        Brush.horizontalGradient(
          0.0f to Color.Transparent,
          0.15f to primary.copy(alpha = 0.75f),
          0.5f to secondary,
          0.85f to primary.copy(alpha = 0.75f),
          1.0f to Color.Transparent,
        )
      val fillBrush = Brush.horizontalGradient(listOf(primary, secondary))
      return AppThemeTokens(
        mode = AppThemeMode.CINEMA_OLED,
        isRichCustomTheme = true,
        channelListLayout = ThemeChannelListLayout.CINEMA_THEATER,
        infoBarLayout = ThemeInfoBarLayout.CINEMA_LETTERBOX,
        infoBarSize = cfg.infoBarSize,
        surfaceAlpha = surfaceAlpha,
        panelAlpha = panelAlpha,
        backdropOverlayColor = Color(0xFF030305).copy(alpha = (panelAlpha + 0.08f).coerceAtMost(0.97f)),
        panelTopColor = obsidianTop,
        panelBottomColor = obsidianBottom,
        infoBarBrush =
          Brush.verticalGradient(
            listOf(
              Color(0xFF0E0D12).copy(alpha = panelAlpha),
              Color(0xFF040406).copy(alpha = (panelAlpha + 0.06f).coerceAtMost(0.95f)),
            )
          ),
        sidebarBrush =
          Brush.horizontalGradient(
            0.0f to Color(0xFF040406).copy(alpha = (panelAlpha + 0.06f).coerceAtMost(0.95f)),
            0.78f to Color(0xFF09090D).copy(alpha = panelAlpha),
            1.0f to Color(0xFF09090D).copy(alpha = (surfaceAlpha * 0.45f).coerceAtLeast(0.08f)),
          ),
        cardSurface = Color(0xFF0E0E14).copy(alpha = surfaceAlpha),
        cardElevated = Color(0xFF18171E).copy(alpha = (surfaceAlpha + 0.14f).coerceAtMost(0.94f)),
        cardSelected = primary.copy(alpha = 0.22f),
        cardFocused = primary,
        cardFocusedInk = Color(0xFF090806),
        borderDefault = primary.copy(alpha = 0.28f),
        borderSelected = primary.copy(alpha = 0.75f),
        borderFocused = secondary,
        accentPrimary = primary,
        accentSecondary = secondary,
        textPrimary = Color(0xFFFDFBF6),
        textSecondary = Color(0xFFC2BBA9),
        liveDotColor = Color(0xFFFF4B55),
        timeshiftColor = secondary,
        progressTrackColor = Color(0xFF282520).copy(alpha = 0.78f),
        progressFillBrush = fillBrush,
        progressThumbColor = secondary,
        numberBadgeBrush = Brush.linearGradient(listOf(primary, secondary)),
        numberBadgeTextColor = Color(0xFF0A0906),
        showAccentHairline = cfg.showGoldShimmer,
        accentHairlineBrush = shimmerBrush,
        showGlowBorder = cfg.showGoldShimmer,
        infoBarShape = RoundedCornerShape(10.dp),
        cardShape = RoundedCornerShape(12.dp),
        rowShape = RoundedCornerShape(8.dp),
        pillShape = RoundedCornerShape(6.dp),
        dialogShape = RoundedCornerShape(14.dp),
        logoShape = RoundedCornerShape(6.dp),
        logoCornerRadius = 6.dp,
        logoTransparentBg = false,
        focusScale = 1.035f,
        fontScaleMultiplier = cfg.fontScale.multiplier,
        activeIndicatorStyle = ThemeActiveIndicatorStyle.CINEMA_GOLD_BAR,
      )
    }

    private fun neonPulseTokens(styles: AllCustomThemeStyles): AppThemeTokens {
      val cfg = styles.neon
      val primary = Color(cfg.paletteVariant.primaryArgb)
      val secondary = Color(cfg.paletteVariant.secondaryArgb)
      val surfaceAlpha = cfg.glassOpacity.surfaceAlpha
      val panelAlpha = cfg.glassOpacity.panelAlpha
      val techDeep = Color(0xFF060714).copy(alpha = panelAlpha)
      val techMid = Color(0xFF0D1026).copy(alpha = panelAlpha)
      val dualBrush = Brush.horizontalGradient(listOf(primary, secondary))
      val infoBarShape =
        if (cfg.angularGeometry) {
          RoundedCornerShape(topStart = 22.dp, topEnd = 4.dp, bottomEnd = 22.dp, bottomStart = 4.dp)
        } else {
          RoundedCornerShape(16.dp)
        }
      val rowShape =
        if (cfg.angularGeometry) {
          RoundedCornerShape(topStart = 16.dp, topEnd = 3.dp, bottomEnd = 16.dp, bottomStart = 3.dp)
        } else {
          RoundedCornerShape(12.dp)
        }
      val cardShape =
        if (cfg.angularGeometry) {
          RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomEnd = 18.dp, bottomStart = 4.dp)
        } else {
          RoundedCornerShape(16.dp)
        }
      val pillShape =
        if (cfg.angularGeometry) {
          RoundedCornerShape(topStart = 10.dp, topEnd = 2.dp, bottomEnd = 10.dp, bottomStart = 2.dp)
        } else {
          RoundedCornerShape(10.dp)
        }
      return AppThemeTokens(
        mode = AppThemeMode.NEON_PULSE,
        isRichCustomTheme = true,
        channelListLayout = ThemeChannelListLayout.NEON_CYBER_GRID,
        infoBarLayout = ThemeInfoBarLayout.NEON_DUAL_POD,
        infoBarSize = cfg.infoBarSize,
        surfaceAlpha = surfaceAlpha,
        panelAlpha = panelAlpha,
        backdropOverlayColor = Color(0xFF040510).copy(alpha = (panelAlpha + 0.08f).coerceAtMost(0.96f)),
        panelTopColor = techMid,
        panelBottomColor = techDeep,
        infoBarBrush =
          Brush.linearGradient(
            listOf(
              Color(0xFF080A1D).copy(alpha = panelAlpha),
              Color(0xFF120B24).copy(alpha = panelAlpha),
            )
          ),
        sidebarBrush =
          Brush.verticalGradient(
            listOf(
              Color(0xFF07091B).copy(alpha = panelAlpha),
              Color(0xFF0A0D23).copy(alpha = (panelAlpha * 0.92f)),
              Color(0xFF100A21).copy(alpha = panelAlpha),
            )
          ),
        cardSurface = Color(0xFF0E122B).copy(alpha = surfaceAlpha),
        cardElevated = Color(0xFF151B3B).copy(alpha = (surfaceAlpha + 0.14f).coerceAtMost(0.92f)),
        cardSelected = primary.copy(alpha = 0.22f),
        cardFocused = primary,
        cardFocusedInk = Color(0xFF040712),
        borderDefault = primary.copy(alpha = 0.36f),
        borderSelected = secondary.copy(alpha = 0.85f),
        borderFocused = Color.White,
        accentPrimary = primary,
        accentSecondary = secondary,
        textPrimary = Color(0xFFF3F8FF),
        textSecondary = Color(0xFFA7BCDE),
        liveDotColor = secondary,
        timeshiftColor = primary,
        progressTrackColor = Color(0xFF1E264D).copy(alpha = 0.78f),
        progressFillBrush = dualBrush,
        progressThumbColor = primary,
        numberBadgeBrush = dualBrush,
        numberBadgeTextColor = Color(0xFF040712),
        showAccentHairline = cfg.showNeonGlow,
        accentHairlineBrush = dualBrush,
        showGlowBorder = cfg.showNeonGlow,
        infoBarShape = infoBarShape,
        cardShape = cardShape,
        rowShape = rowShape,
        pillShape = pillShape,
        dialogShape = cardShape,
        logoShape = RoundedCornerShape(8.dp),
        logoCornerRadius = 8.dp,
        logoTransparentBg = true,
        focusScale = 1.06f,
        fontScaleMultiplier = cfg.fontScale.multiplier,
        activeIndicatorStyle = ThemeActiveIndicatorStyle.NEON_PULSE_DOT,
      )
    }

    private fun auroraGlassTokens(styles: AllCustomThemeStyles): AppThemeTokens {
      val cfg = styles.aurora
      val primary = Color(cfg.tintVariant.primaryArgb)
      val secondary = Color(cfg.tintVariant.secondaryArgb)
      val surfaceAlpha = cfg.glassOpacity.surfaceAlpha
      val panelAlpha = cfg.glassOpacity.panelAlpha
      val fillBrush = Brush.horizontalGradient(listOf(primary, secondary))
      val glassTop = Color(0xFF122636).copy(alpha = panelAlpha)
      val glassBottom = Color(0xFF081420).copy(alpha = panelAlpha)
      return AppThemeTokens(
        mode = AppThemeMode.AURORA_GLASS,
        isRichCustomTheme = true,
        channelListLayout = ThemeChannelListLayout.AURORA_CAROUSEL_DOCK,
        infoBarLayout = ThemeInfoBarLayout.AURORA_CAPSULE,
        infoBarSize = cfg.infoBarSize,
        surfaceAlpha = surfaceAlpha,
        panelAlpha = panelAlpha,
        backdropOverlayColor = Color(0xFF061019).copy(alpha = (panelAlpha + 0.14f).coerceAtMost(0.94f)),
        panelTopColor = glassTop,
        panelBottomColor = glassBottom,
        infoBarBrush =
          Brush.linearGradient(
            listOf(
              Color(0xFF132D3F).copy(alpha = panelAlpha),
              Color(0xFF0A1B29).copy(alpha = (panelAlpha * 0.92f)),
              Color(0xFF0E2934).copy(alpha = panelAlpha),
            )
          ),
        sidebarBrush =
          Brush.verticalGradient(
            listOf(
              Color(0xFF102838).copy(alpha = panelAlpha),
              Color(0xFF07131E).copy(alpha = (panelAlpha + 0.08f).coerceAtMost(0.92f)),
            )
          ),
        cardSurface = Color(0xFF132A3A).copy(alpha = surfaceAlpha),
        cardElevated = Color(0xFF1B384C).copy(alpha = (surfaceAlpha + 0.14f).coerceAtMost(0.90f)),
        cardSelected = primary.copy(alpha = 0.25f),
        cardFocused = primary,
        cardFocusedInk = Color(0xFF04141C),
        borderDefault = Color(0x4DE2F8FF),
        borderSelected = primary.copy(alpha = 0.85f),
        borderFocused = Color(0xFFF0FDFF),
        accentPrimary = primary,
        accentSecondary = secondary,
        textPrimary = Color(0xFFF2FBFF),
        textSecondary = Color(0xFFB5D6E4),
        liveDotColor = Color(0xFFFF6B8B),
        timeshiftColor = secondary,
        progressTrackColor = Color(0x38FFFFFF),
        progressFillBrush = fillBrush,
        progressThumbColor = Color(0xFFF0FDFF),
        numberBadgeBrush = fillBrush,
        numberBadgeTextColor = Color(0xFF04141C),
        showAccentHairline = true,
        accentHairlineBrush =
          Brush.horizontalGradient(
            0.0f to Color.Transparent,
            0.2f to secondary.copy(alpha = 0.78f),
            0.5f to primary,
            0.8f to secondary.copy(alpha = 0.78f),
            1.0f to Color.Transparent,
          ),
        showGlowBorder = true,
        infoBarShape = RoundedCornerShape(if (cfg.pillShapes) 32.dp else 18.dp),
        cardShape = RoundedCornerShape(if (cfg.pillShapes) 24.dp else 14.dp),
        rowShape = RoundedCornerShape(if (cfg.pillShapes) 20.dp else 12.dp),
        pillShape = RoundedCornerShape(if (cfg.pillShapes) 50 else 12),
        dialogShape = RoundedCornerShape(if (cfg.pillShapes) 26.dp else 16.dp),
        logoShape = RoundedCornerShape(if (cfg.pillShapes) 18.dp else 10.dp),
        logoCornerRadius = if (cfg.pillShapes) 18.dp else 10.dp,
        logoTransparentBg = true,
        focusScale = 1.09f,
        fontScaleMultiplier = cfg.fontScale.multiplier,
        activeIndicatorStyle = ThemeActiveIndicatorStyle.AURORA_PILL,
      )
    }
  }
}

val LocalAppThemeTokens = compositionLocalOf { AppThemeTokens.resolve(AppThemeMode.DEFAULT) }

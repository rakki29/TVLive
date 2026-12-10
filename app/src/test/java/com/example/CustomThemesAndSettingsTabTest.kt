package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.PlaylistRepository
import com.example.i18n.AppLanguage
import com.example.i18n.AppStringsProvider
import com.example.model.AllCustomThemeStyles
import com.example.model.AppThemeMode
import com.example.model.AuroraThemeStylePreferences
import com.example.model.AuroraTintVariant
import com.example.model.CinemaAccentVariant
import com.example.model.CinemaThemeStylePreferences
import com.example.model.NeonPaletteVariant
import com.example.model.NeonThemeStylePreferences
import com.example.model.ThemeFontScale
import com.example.model.ThemeGlassOpacity
import com.example.model.ThemeInfoBarSize
import com.example.ui.MubasherViewModel
import com.example.ui.components.SettingsTab
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.ThemeActiveIndicatorStyle
import com.example.ui.theme.ThemeChannelListLayout
import com.example.ui.theme.ThemeInfoBarLayout
import com.example.util.AppUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CustomThemesAndSettingsTabTest {

  @Test
  fun `settings tab places THEMES directly between PLAYER and DIAGNOSTICS`() {
    val tabs = SettingsTab.entries
    val playerIdx = tabs.indexOf(SettingsTab.PLAYER)
    val themesIdx = tabs.indexOf(SettingsTab.THEMES)
    val diagIdx = tabs.indexOf(SettingsTab.DIAGNOSTICS)

    assertTrue(playerIdx >= 0)
    assertEquals(playerIdx + 1, themesIdx)
    assertEquals(themesIdx + 1, diagIdx)
  }

  @Test
  fun `repository persists all 5 theme modes and custom theme styles cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = PlaylistRepository(context)

    AppThemeMode.entries.forEach { mode ->
      repo.saveThemeMode(mode)
      assertEquals(mode, repo.getThemeMode())
    }

    val custom =
      AllCustomThemeStyles(
        cinema =
          CinemaThemeStylePreferences(
            accentVariant = CinemaAccentVariant.COPPER_EMBER,
            glassOpacity = ThemeGlassOpacity.AIRY,
            infoBarSize = ThemeInfoBarSize.THEATER,
            showGoldShimmer = false,
            fontScale = ThemeFontScale.LARGE,
          ),
        neon =
          NeonThemeStylePreferences(
            paletteVariant = NeonPaletteVariant.ACID_EMERALD,
            glassOpacity = ThemeGlassOpacity.DEEP,
            infoBarSize = ThemeInfoBarSize.SLIM,
            angularGeometry = false,
            showNeonGlow = false,
            fontScale = ThemeFontScale.COMPACT,
          ),
        aurora =
          AuroraThemeStylePreferences(
            tintVariant = AuroraTintVariant.LAVENDER_MIST,
            glassOpacity = ThemeGlassOpacity.DEEP,
            infoBarSize = ThemeInfoBarSize.BALANCED,
            pillShapes = false,
            fontScale = ThemeFontScale.LARGE,
          ),
      )

    repo.saveCustomThemeStyles(custom)
    assertEquals(custom, repo.getCustomThemeStyles())
  }

  @Test
  fun `AppThemeTokens distinguishes legacy themes from the 3 rich themes and applies variants`() {
    val defaultTokens = AppThemeTokens.resolve(AppThemeMode.DEFAULT)
    val receiverTokens = AppThemeTokens.resolve(AppThemeMode.RECEIVER)
    assertFalse(defaultTokens.isRichCustomTheme)
    assertFalse(receiverTokens.isRichCustomTheme)
    assertEquals(ThemeActiveIndicatorStyle.STANDARD_BORDER, defaultTokens.activeIndicatorStyle)
    assertEquals(ThemeActiveIndicatorStyle.RECEIVER_ARROW, receiverTokens.activeIndicatorStyle)
    assertEquals(ThemeChannelListLayout.STANDARD_SIDEBAR, defaultTokens.channelListLayout)
    assertEquals(ThemeInfoBarLayout.STANDARD_CARD, defaultTokens.infoBarLayout)
    assertEquals(ThemeChannelListLayout.RECEIVER_PARABOLE, receiverTokens.channelListLayout)
    assertEquals(ThemeInfoBarLayout.RECEIVER_PANEL, receiverTokens.infoBarLayout)

    val styles =
      AllCustomThemeStyles(
        cinema =
          CinemaThemeStylePreferences(
            accentVariant = CinemaAccentVariant.ROYAL_RUBY,
            glassOpacity = ThemeGlassOpacity.AIRY,
            infoBarSize = ThemeInfoBarSize.THEATER,
            showGoldShimmer = false,
            fontScale = ThemeFontScale.LARGE,
          ),
        neon =
          NeonThemeStylePreferences(
            paletteVariant = NeonPaletteVariant.SOLAR_CRIMSON,
            glassOpacity = ThemeGlassOpacity.BALANCED,
            infoBarSize = ThemeInfoBarSize.SLIM,
            angularGeometry = true,
            showNeonGlow = true,
            fontScale = ThemeFontScale.COMPACT,
          ),
        aurora =
          AuroraThemeStylePreferences(
            tintVariant = AuroraTintVariant.NORTHERN_EMERALD,
            glassOpacity = ThemeGlassOpacity.DEEP,
            infoBarSize = ThemeInfoBarSize.BALANCED,
            pillShapes = true,
            fontScale = ThemeFontScale.STANDARD,
          ),
      )

    val cinemaTokens = AppThemeTokens.resolve(AppThemeMode.CINEMA_OLED, styles)
    assertTrue(cinemaTokens.isRichCustomTheme)
    assertEquals(ThemeChannelListLayout.CINEMA_THEATER, cinemaTokens.channelListLayout)
    assertEquals(ThemeInfoBarLayout.CINEMA_LETTERBOX, cinemaTokens.infoBarLayout)
    assertEquals(ThemeInfoBarSize.THEATER, cinemaTokens.infoBarSize)
    assertEquals(0.36f, cinemaTokens.surfaceAlpha, 0.001f)
    assertEquals(0.44f, cinemaTokens.panelAlpha, 0.001f)
    assertEquals(ThemeActiveIndicatorStyle.CINEMA_GOLD_BAR, cinemaTokens.activeIndicatorStyle)
    assertEquals(ThemeFontScale.LARGE.multiplier, cinemaTokens.fontScaleMultiplier, 0.001f)
    assertFalse(cinemaTokens.showAccentHairline)
    assertFalse(cinemaTokens.showGlowBorder)
    assertEquals(
      androidx.compose.ui.graphics.Color(CinemaAccentVariant.ROYAL_RUBY.accentArgb),
      cinemaTokens.accentPrimary,
    )

    val neonTokens = AppThemeTokens.resolve(AppThemeMode.NEON_PULSE, styles)
    assertTrue(neonTokens.isRichCustomTheme)
    assertEquals(ThemeChannelListLayout.NEON_CYBER_GRID, neonTokens.channelListLayout)
    assertEquals(ThemeInfoBarLayout.NEON_DUAL_POD, neonTokens.infoBarLayout)
    assertEquals(ThemeInfoBarSize.SLIM, neonTokens.infoBarSize)
    assertEquals(0.64f, neonTokens.surfaceAlpha, 0.001f)
    assertEquals(ThemeActiveIndicatorStyle.NEON_PULSE_DOT, neonTokens.activeIndicatorStyle)
    assertEquals(ThemeFontScale.COMPACT.multiplier, neonTokens.fontScaleMultiplier, 0.001f)
    assertTrue(neonTokens.showAccentHairline)
    assertTrue(neonTokens.showGlowBorder)

    val auroraTokens = AppThemeTokens.resolve(AppThemeMode.AURORA_GLASS, styles)
    assertTrue(auroraTokens.isRichCustomTheme)
    assertEquals(ThemeChannelListLayout.AURORA_CAROUSEL_DOCK, auroraTokens.channelListLayout)
    assertEquals(ThemeInfoBarLayout.AURORA_CAPSULE, auroraTokens.infoBarLayout)
    assertEquals(ThemeInfoBarSize.BALANCED, auroraTokens.infoBarSize)
    assertEquals(0.88f, auroraTokens.surfaceAlpha, 0.001f)
    assertEquals(ThemeActiveIndicatorStyle.AURORA_PILL, auroraTokens.activeIndicatorStyle)
    assertEquals(ThemeFontScale.STANDARD.multiplier, auroraTokens.fontScaleMultiplier, 0.001f)

    // Verify all 5 themes have unique ChannelList & InfoBar architectures
    val allModes = AppThemeMode.entries
    assertEquals(
      5,
      allModes.map { AppThemeTokens.resolve(it, styles).channelListLayout }.toSet().size,
    )
    assertEquals(
      5,
      allModes.map { AppThemeTokens.resolve(it, styles).infoBarLayout }.toSet().size,
    )
  }

  @Test
  fun `ViewModel updates and resets per-theme customization independently`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = MubasherViewModel(app)

    vm.setThemeMode(AppThemeMode.CINEMA_OLED)
    assertEquals(AppThemeMode.CINEMA_OLED, vm.uiState.value.themeMode)

    val modified =
      AllCustomThemeStyles(
        cinema = CinemaThemeStylePreferences(accentVariant = CinemaAccentVariant.COPPER_EMBER),
        neon = NeonThemeStylePreferences(paletteVariant = NeonPaletteVariant.ELECTRIC_VIOLET),
        aurora = AuroraThemeStylePreferences(tintVariant = AuroraTintVariant.ARCTIC_SKY),
      )
    vm.updateCustomThemeStyles(modified)
    assertEquals(modified, vm.uiState.value.customThemeStyles)

    vm.resetCustomThemeStyleFor(AppThemeMode.CINEMA_OLED)
    assertEquals(CinemaThemeStylePreferences(), vm.uiState.value.customThemeStyles.cinema)
    // Neon & Aurora customizations remain intact when only Cinema is reset
    assertEquals(NeonPaletteVariant.ELECTRIC_VIOLET, vm.uiState.value.customThemeStyles.neon.paletteVariant)
    assertEquals(AuroraTintVariant.ARCTIC_SKY, vm.uiState.value.customThemeStyles.aurora.tintVariant)
  }

  @Test
  fun `all languages define non-blank localized strings for Themes tab and 3 new themes`() {
    AppLanguage.entries.forEach { lang ->
      val s = AppStringsProvider.forLanguage(lang)
      assertTrue(s.settingsTabThemes.isNotBlank())
      assertTrue(s.themesSectionTitle.isNotBlank())
      assertTrue(s.themesSectionDesc.isNotBlank())
      assertTrue(s.themeDefaultDesc.isNotBlank())
      assertTrue(s.themeReceiverDesc.isNotBlank())
      assertTrue(s.themeCinemaOledLabel.isNotBlank())
      assertTrue(s.themeCinemaOledDesc.isNotBlank())
      assertTrue(s.themeNeonPulseLabel.isNotBlank())
      assertTrue(s.themeNeonPulseDesc.isNotBlank())
      assertTrue(s.themeAuroraGlassLabel.isNotBlank())
      assertTrue(s.themeAuroraGlassDesc.isNotBlank())
      assertTrue(s.themeActiveBadge.isNotBlank())
      assertTrue(s.themeOptionalSettingsTitle.isNotBlank())
      assertTrue(s.themeDefaultNoExtraSettingsHint.isNotBlank())
      assertTrue(s.themeAccentColorLabel.isNotBlank())
      assertTrue(s.themeGlassOpacityLabel.isNotBlank())
      assertTrue(s.themeTextScaleLabel.isNotBlank())
      assertTrue(s.themeCinemaShimmerLabel.isNotBlank())
      assertTrue(s.themeNeonPaletteLabel.isNotBlank())
      assertTrue(s.themeNeonAngularLabel.isNotBlank())
      assertTrue(s.themeNeonGlowLabel.isNotBlank())
      assertTrue(s.themeAuroraTintLabel.isNotBlank())
      assertTrue(s.themeAuroraPillLabel.isNotBlank())
      assertTrue(s.themeInfoBarSizeLabel.isNotBlank())
      assertTrue(s.themeInfoBarSlim.isNotBlank())
      assertTrue(s.themeInfoBarBalanced.isNotBlank())
      assertTrue(s.themeInfoBarTheater.isNotBlank())
      assertTrue(s.updateRepoLinkedLabel(AppUpdateChecker.GITHUB_OWNER_REPO).isNotBlank())
    }
  }

  @Test
  fun `release version bump and GitHub update repo match rakkikhalid-eng LiveTV`() {
    assertEquals(19, BuildConfig.VERSION_CODE)
    assertEquals("2.7", BuildConfig.VERSION_NAME)
    assertEquals("rakkikhalid-eng/LiveTV", AppUpdateChecker.GITHUB_OWNER_REPO)
  }
}

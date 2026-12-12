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
import com.example.ui.MubasherViewModel
import com.example.ui.components.SettingsTab
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.ThemeActiveIndicatorStyle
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
            showGoldShimmer = false,
            fontScale = ThemeFontScale.LARGE,
          ),
        neon =
          NeonThemeStylePreferences(
            paletteVariant = NeonPaletteVariant.ACID_EMERALD,
            angularGeometry = false,
            showNeonGlow = false,
            fontScale = ThemeFontScale.COMPACT,
          ),
        aurora =
          AuroraThemeStylePreferences(
            tintVariant = AuroraTintVariant.LAVENDER_MIST,
            glassOpacity = ThemeGlassOpacity.DEEP,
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

    val styles =
      AllCustomThemeStyles(
        cinema =
          CinemaThemeStylePreferences(
            accentVariant = CinemaAccentVariant.ROYAL_RUBY,
            glassOpacity = ThemeGlassOpacity.AIRY,
            showGoldShimmer = false,
            fontScale = ThemeFontScale.LARGE,
          ),
        neon =
          NeonThemeStylePreferences(
            paletteVariant = NeonPaletteVariant.SOLAR_CRIMSON,
            angularGeometry = true,
            showNeonGlow = true,
            fontScale = ThemeFontScale.COMPACT,
          ),
        aurora =
          AuroraThemeStylePreferences(
            tintVariant = AuroraTintVariant.NORTHERN_EMERALD,
            glassOpacity = ThemeGlassOpacity.DEEP,
            pillShapes = true,
            fontScale = ThemeFontScale.STANDARD,
          ),
      )

    val cinemaTokens = AppThemeTokens.resolve(AppThemeMode.CINEMA_OLED, styles)
    assertTrue(cinemaTokens.isRichCustomTheme)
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
    assertEquals(0.78f, neonTokens.surfaceAlpha, 0.001f)
    assertEquals(0.88f, neonTokens.panelAlpha, 0.001f)
    assertEquals(ThemeActiveIndicatorStyle.NEON_PULSE_DOT, neonTokens.activeIndicatorStyle)
    assertEquals(ThemeFontScale.COMPACT.multiplier, neonTokens.fontScaleMultiplier, 0.001f)
    assertTrue(neonTokens.showAccentHairline)
    assertTrue(neonTokens.showGlowBorder)

    val auroraTokens = AppThemeTokens.resolve(AppThemeMode.AURORA_GLASS, styles)
    assertTrue(auroraTokens.isRichCustomTheme)
    assertEquals(0.88f, auroraTokens.surfaceAlpha, 0.001f)
    assertEquals(ThemeActiveIndicatorStyle.AURORA_PILL, auroraTokens.activeIndicatorStyle)
    assertEquals(ThemeFontScale.STANDARD.multiplier, auroraTokens.fontScaleMultiplier, 0.001f)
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
    assertEquals(NeonPaletteVariant.ELECTRIC_VIOLET, vm.uiState.value.customThemeStyles.neon.paletteVariant)
    assertEquals(AuroraTintVariant.ARCTIC_SKY, vm.uiState.value.customThemeStyles.aurora.tintVariant)
  }

  @Test
  fun `all languages define non-blank localized strings for Themes tab and Sports hub`() {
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
      assertTrue(s.actionSports.isNotBlank())
      assertTrue(s.sportsScreenTitle.isNotBlank())
      assertTrue(s.sportsBroadcastsTitle.isNotBlank())
      assertTrue(s.sportsPremierLeague.isNotBlank())
      assertTrue(s.sportsLigue1.isNotBlank())
      assertTrue(s.sportsBundesliga.isNotBlank())
      assertTrue(s.sportsSerieA.isNotBlank())
      assertTrue(s.sportsEredivisie.isNotBlank())
      assertTrue(s.sportsBotolaPro.isNotBlank())
      assertTrue(s.qualitySavedBadge.isNotBlank())
      assertTrue(s.toastQualitySaved("720p").isNotBlank())
      assertTrue(s.updateRepoLinkedLabel(AppUpdateChecker.GITHUB_OWNER_REPO).isNotBlank())
    }
  }

  @Test
  fun `release version bump and GitHub update repo match rakki29 TVLive`() {
    assertEquals(24, BuildConfig.VERSION_CODE)
    assertEquals("2.9.1", BuildConfig.VERSION_NAME)
    assertEquals("rakki29/TVLive", AppUpdateChecker.GITHUB_OWNER_REPO)
  }
}

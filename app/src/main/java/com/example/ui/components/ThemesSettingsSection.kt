package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.i18n.LocalAppStrings
import com.example.model.AllCustomThemeStyles
import com.example.model.AppThemeMode
import com.example.model.AuroraThemeStylePreferences
import com.example.model.AuroraTintVariant
import com.example.model.CinemaAccentVariant
import com.example.model.CinemaThemeStylePreferences
import com.example.model.NeonPaletteVariant
import com.example.model.NeonThemeStylePreferences
import com.example.model.ReceiverThemeStylePreferences
import com.example.model.ThemeFontScale
import com.example.model.ThemeGlassOpacity
import com.example.model.ThemeInfoBarSize
import com.example.ui.MubasherUiState
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.ThemeChannelListLayout
import com.example.ui.theme.BroadcastBorder
import com.example.ui.theme.BroadcastSurface
import com.example.ui.theme.BroadcastSurfaceElevated
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.LocalAppThemeTokens
import com.example.ui.theme.ReceiverBadgeBg
import com.example.ui.theme.ReceiverBadgeBorder
import com.example.ui.theme.ReceiverBorderBlue
import com.example.ui.theme.ReceiverHeaderArrowBg
import com.example.ui.theme.ReceiverRowBg
import com.example.ui.theme.ReceiverRowBgMid
import com.example.ui.theme.ReceiverRowFocusCenter
import com.example.ui.theme.ReceiverRowFocusEnd
import com.example.ui.theme.ReceiverRowFocusStart

@Composable
internal fun ThemesSettingsSection(
  state: MubasherUiState,
  onSelectThemeMode: (AppThemeMode) -> Unit,
  onUpdateReceiverThemeStyle: (ReceiverThemeStylePreferences) -> Unit,
  onResetReceiverThemeStyle: () -> Unit,
  onUpdateCustomThemeStyles: (AllCustomThemeStyles) -> Unit,
  onResetCustomThemeStyleFor: (AppThemeMode) -> Unit,
) {
  val strings = LocalAppStrings.current
  val tokens = LocalAppThemeTokens.current
  val activeMode = state.themeMode
  val customStyles = state.customThemeStyles

  Text(
    text = strings.themesSectionTitle,
    style = MaterialTheme.typography.titleLarge,
    color = if (tokens.isRichCustomTheme) tokens.textPrimary else BroadcastTextPrimary,
    fontWeight = FontWeight.Bold,
  )
  Text(
    text = strings.themesSectionDesc,
    style = MaterialTheme.typography.bodyMedium,
    color = if (tokens.isRichCustomTheme) tokens.textSecondary else BroadcastTextSecondary,
  )

  HorizontalDivider(color = if (tokens.isRichCustomTheme) tokens.borderDefault else BroadcastBorder)

  Column(
    modifier = Modifier.fillMaxWidth().focusGroup(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    AppThemeMode.entries.forEach { mode ->
      val previewTokens = remember(mode, customStyles) { AppThemeTokens.resolve(mode, customStyles) }
      val title =
        when (mode) {
          AppThemeMode.DEFAULT -> strings.themeDefaultLabel
          AppThemeMode.RECEIVER -> strings.themeReceiverLabel
          AppThemeMode.CINEMA_OLED -> strings.themeCinemaOledLabel
          AppThemeMode.NEON_PULSE -> strings.themeNeonPulseLabel
          AppThemeMode.AURORA_GLASS -> strings.themeAuroraGlassLabel
        }
      val desc =
        when (mode) {
          AppThemeMode.DEFAULT -> strings.themeDefaultDesc
          AppThemeMode.RECEIVER -> strings.themeReceiverDesc
          AppThemeMode.CINEMA_OLED -> strings.themeCinemaOledDesc
          AppThemeMode.NEON_PULSE -> strings.themeNeonPulseDesc
          AppThemeMode.AURORA_GLASS -> strings.themeAuroraGlassDesc
        }

      ThemeSelectionCard(
        title = title,
        subtitle = desc,
        previewTokens = previewTokens,
        selected = activeMode == mode,
        activeBadgeLabel = strings.themeActiveBadge,
        onClick = { onSelectThemeMode(mode) },
        testTag = "theme_mode_${mode.key}",
      )
    }
  }

  HorizontalDivider(color = if (tokens.isRichCustomTheme) tokens.borderDefault else BroadcastBorder)

  when (activeMode) {
    AppThemeMode.DEFAULT -> {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BroadcastSurfaceElevated.copy(alpha = 0.55f))
            .border(1.dp, BroadcastBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("theme_default_hint_card"),
      ) {
        Text(
          text = strings.themeDefaultNoExtraSettingsHint,
          style = MaterialTheme.typography.bodyMedium,
          color = BroadcastTextSecondary,
        )
      }
    }

    AppThemeMode.RECEIVER -> {
      ReceiverThemeCustomizationCard(
        stylePrefs = state.receiverThemeStyle,
        onUpdate = onUpdateReceiverThemeStyle,
        onReset = onResetReceiverThemeStyle,
      )
    }

    AppThemeMode.CINEMA_OLED -> {
      CinemaThemeCustomizationCard(
        prefs = customStyles.cinema,
        previewTokens = AppThemeTokens.resolve(AppThemeMode.CINEMA_OLED, customStyles),
        onUpdate = { updatedCinema ->
          onUpdateCustomThemeStyles(customStyles.copy(cinema = updatedCinema))
        },
        onReset = { onResetCustomThemeStyleFor(AppThemeMode.CINEMA_OLED) },
      )
    }

    AppThemeMode.NEON_PULSE -> {
      NeonThemeCustomizationCard(
        prefs = customStyles.neon,
        previewTokens = AppThemeTokens.resolve(AppThemeMode.NEON_PULSE, customStyles),
        onUpdate = { updatedNeon ->
          onUpdateCustomThemeStyles(customStyles.copy(neon = updatedNeon))
        },
        onReset = { onResetCustomThemeStyleFor(AppThemeMode.NEON_PULSE) },
      )
    }

    AppThemeMode.AURORA_GLASS -> {
      AuroraThemeCustomizationCard(
        prefs = customStyles.aurora,
        previewTokens = AppThemeTokens.resolve(AppThemeMode.AURORA_GLASS, customStyles),
        onUpdate = { updatedAurora ->
          onUpdateCustomThemeStyles(customStyles.copy(aurora = updatedAurora))
        },
        onReset = { onResetCustomThemeStyleFor(AppThemeMode.AURORA_GLASS) },
      )
    }
  }
}

@Composable
private fun ThemeSelectionCard(
  title: String,
  subtitle: String,
  previewTokens: AppThemeTokens,
  selected: Boolean,
  activeBadgeLabel: String,
  onClick: () -> Unit,
  testTag: String,
) {
  val uiTokens = LocalAppThemeTokens.current
  var isFocused by remember { mutableStateOf(false) }

  val cardShape = if (uiTokens.isRichCustomTheme) uiTokens.cardShape else RoundedCornerShape(16.dp)
  val borderColor =
    when {
      isFocused -> Color.White
      selected -> previewTokens.accentPrimary
      uiTokens.isRichCustomTheme -> uiTokens.borderDefault
      else -> BroadcastBorder
    }
  val bgColor =
    when {
      isFocused -> previewTokens.cardElevated.copy(alpha = 0.92f)
      selected -> previewTokens.cardSelected.copy(alpha = 0.34f).compositeOverSafe(previewTokens.cardSurface)
      else -> BroadcastSurfaceElevated.copy(alpha = 0.72f)
    }

  Surface(
    onClick = onClick,
    shape = cardShape,
    color = bgColor,
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else if (selected) 1.75.dp else 1.dp,
        color = borderColor,
      ),
    modifier =
      Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .onFocusChanged { isFocused = it.isFocused }
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Mini Architectural Layout Thumbnail (reflects Channel List + InfoBar structure)
      Box(
        modifier =
          Modifier
            .width(102.dp)
            .height(64.dp)
            .clip(previewTokens.cardShape)
            .background(previewTokens.backdropOverlayColor)
            .border(1.dp, previewTokens.borderSelected, previewTokens.cardShape)
            .padding(5.dp),
      ) {
        when (previewTokens.channelListLayout) {
          ThemeChannelListLayout.CINEMA_THEATER -> {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
              Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Transparent TiviMate Theater column + EPG hero
                Column(
                  modifier =
                    Modifier
                      .weight(0.56f)
                      .fillMaxSize()
                      .clip(previewTokens.rowShape)
                      .background(previewTokens.sidebarBrush)
                      .padding(3.dp),
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(previewTokens.pillShape)
                        .background(previewTokens.cardFocused),
                  )
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth(0.85f)
                        .height(6.dp)
                        .clip(previewTokens.pillShape)
                        .background(previewTokens.textPrimary.copy(alpha = 0.45f)),
                  )
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth(0.70f)
                        .height(6.dp)
                        .clip(previewTokens.pillShape)
                        .background(previewTokens.textPrimary.copy(alpha = 0.30f)),
                  )
                }
                Box(modifier = Modifier.weight(0.44f).fillMaxSize())
              }
              Spacer(modifier = Modifier.height(3.dp))
              // Wide panoramic letterbox InfoBar
              Box(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(11.dp)
                    .clip(previewTokens.infoBarShape)
                    .background(previewTokens.infoBarBrush)
                    .border(1.dp, previewTokens.accentPrimary, previewTokens.infoBarShape),
              )
            }
          }

          ThemeChannelListLayout.NEON_CYBER_GRID -> {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
              // 2-Column Cyber Grid tiles
              Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Column(modifier = Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(previewTokens.rowShape)
                        .background(previewTokens.cardFocused),
                  )
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(previewTokens.rowShape)
                        .background(previewTokens.cardElevated)
                        .border(1.dp, previewTokens.borderDefault, previewTokens.rowShape),
                  )
                }
                Column(modifier = Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(previewTokens.rowShape)
                        .background(previewTokens.cardElevated)
                        .border(1.dp, previewTokens.accentSecondary.copy(alpha = 0.7f), previewTokens.rowShape),
                  )
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(previewTokens.rowShape)
                        .background(previewTokens.cardSurface)
                        .border(1.dp, previewTokens.borderDefault, previewTokens.rowShape),
                  )
                }
              }
              Spacer(modifier = Modifier.height(3.dp))
              // Dual-wing split InfoBar
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .height(10.dp)
                      .clip(previewTokens.pillShape)
                      .background(previewTokens.cardElevated)
                      .border(1.dp, previewTokens.accentPrimary, previewTokens.pillShape),
                )
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .height(10.dp)
                      .clip(previewTokens.pillShape)
                      .background(previewTokens.cardElevated)
                      .border(1.dp, previewTokens.accentSecondary, previewTokens.pillShape),
                )
              }
            }
          }

          ThemeChannelListLayout.AURORA_CAROUSEL_DOCK -> {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
              // Top compact capsule pill + open video area
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Box(
                  modifier =
                    Modifier
                      .width(56.dp)
                      .height(10.dp)
                      .clip(CircleShape)
                      .background(previewTokens.infoBarBrush)
                      .border(1.dp, previewTokens.accentPrimary, CircleShape),
                )
              }
              // Bottom horizontal 3-card carousel
              Row(
                modifier = Modifier.fillMaxWidth().height(26.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.Bottom,
              ) {
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .height(20.dp)
                      .clip(previewTokens.cardShape)
                      .background(previewTokens.cardSurface),
                )
                Box(
                  modifier =
                    Modifier
                      .weight(1.15f)
                      .height(25.dp)
                      .clip(previewTokens.cardShape)
                      .background(previewTokens.cardFocused),
                )
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .height(20.dp)
                      .clip(previewTokens.cardShape)
                      .background(previewTokens.cardSurface),
                )
              }
            }
          }

          else -> {
            Column(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Spacer(modifier = Modifier.height(2.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(width = 18.dp, height = 11.dp)
                      .clip(previewTokens.pillShape)
                      .background(previewTokens.numberBadgeBrush),
                )
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .height(6.dp)
                      .clip(previewTokens.pillShape)
                      .background(previewTokens.textPrimary.copy(alpha = 0.85f)),
                )
                Box(
                  modifier =
                    Modifier
                      .size(7.dp)
                      .clip(CircleShape)
                      .background(previewTokens.liveDotColor),
                )
              }
              Box(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(previewTokens.progressTrackColor),
              ) {
                Box(
                  modifier =
                    Modifier
                      .fillMaxWidth(0.68f)
                      .height(4.dp)
                      .clip(CircleShape)
                      .background(previewTokens.progressFillBrush),
                )
              }
            }
          }
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (selected) {
            Box(
              modifier =
                Modifier
                  .clip(previewTokens.pillShape)
                  .background(previewTokens.accentPrimary.copy(alpha = 0.22f))
                  .border(1.dp, previewTokens.accentPrimary, previewTokens.pillShape)
                  .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
              Text(
                text = activeBadgeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = previewTokens.accentPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
              )
            }
          }
        }

        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = if (uiTokens.isRichCustomTheme) uiTokens.textSecondary else BroadcastTextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (selected) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = previewTokens.accentPrimary,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

private fun Color.compositeOverSafe(background: Color): Color {
  val a = alpha.coerceIn(0f, 1f)
  return Color(
    red = red * a + background.red * (1f - a),
    green = green * a + background.green * (1f - a),
    blue = blue * a + background.blue * (1f - a),
    alpha = 0.94f,
  )
}

@Composable
private fun RichThemeMiniLivePreview(
  previewTokens: AppThemeTokens,
  tag: String,
) {
  val strings = LocalAppStrings.current
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(previewTokens.cardShape)
        .background(previewTokens.backdropOverlayColor)
        .border(1.dp, previewTokens.borderDefault, previewTokens.cardShape)
        .padding(12.dp)
        .testTag(tag),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = strings.themePreviewLabel,
      style = MaterialTheme.typography.labelSmall,
      color = previewTokens.textSecondary,
    )

    // Mini InfoBar preview
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(previewTokens.infoBarShape)
          .background(previewTokens.infoBarBrush)
          .border(1.2.dp, previewTokens.borderSelected, previewTokens.infoBarShape)
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (previewTokens.showAccentHairline) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(2.dp)
              .clip(CircleShape)
              .background(previewTokens.accentHairlineBrush),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier =
            Modifier
              .clip(previewTokens.pillShape)
              .background(previewTokens.numberBadgeBrush)
              .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Text(
            text = "001",
            color = previewTokens.numberBadgeTextColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (11f * previewTokens.fontScaleMultiplier).sp,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "TF1 4K HDR",
            color = previewTokens.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = (14f * previewTokens.fontScaleMultiplier).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = strings.defaultCurrentProgram,
            color = previewTokens.textSecondary,
            fontSize = (11f * previewTokens.fontScaleMultiplier).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Box(
          modifier =
            Modifier
              .clip(previewTokens.pillShape)
              .background(previewTokens.cardElevated)
              .border(1.dp, previewTokens.accentPrimary.copy(alpha = 0.6f), previewTokens.pillShape)
              .padding(horizontal = 7.dp, vertical = 3.dp),
        ) {
          Text(
            text = strings.liveBadge,
            color = previewTokens.liveDotColor,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
          )
        }
      }

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(CircleShape)
            .background(previewTokens.progressTrackColor),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth(0.62f)
              .height(5.dp)
              .clip(CircleShape)
              .background(previewTokens.progressFillBrush),
        )
      }
    }

    // Mini focused channel row preview
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(previewTokens.rowShape)
          .background(previewTokens.cardFocused)
          .border(1.2.dp, previewTokens.borderFocused, previewTokens.rowShape)
          .padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.PlayArrow,
        contentDescription = null,
        tint = previewTokens.cardFocusedInk,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = "002  •  France 2 FHD",
        color = previewTokens.cardFocusedInk,
        fontWeight = FontWeight.ExtraBold,
        fontSize = (13f * previewTokens.fontScaleMultiplier).sp,
        modifier = Modifier.weight(1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "HD",
        color = previewTokens.cardFocusedInk,
        fontWeight = FontWeight.Black,
        fontSize = 10.sp,
      )
    }
  }
}

@Composable
private fun CinemaThemeCustomizationCard(
  prefs: CinemaThemeStylePreferences,
  previewTokens: AppThemeTokens,
  onUpdate: (CinemaThemeStylePreferences) -> Unit,
  onReset: () -> Unit,
) {
  val strings = LocalAppStrings.current
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(previewTokens.cardShape)
        .background(previewTokens.cardSurface)
        .border(1.dp, previewTokens.borderSelected, previewTokens.cardShape)
        .padding(14.dp)
        .testTag("cinema_theme_customization_card"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    ThemeCustomizerHeader(
      title = "${strings.themeOptionalSettingsTitle} — ${strings.themeCinemaOledLabel}",
      accentColor = previewTokens.accentPrimary,
      onReset = onReset,
      resetTag = "cinema_theme_reset_button",
    )

    RichThemeMiniLivePreview(previewTokens = previewTokens, tag = "cinema_theme_live_preview")

    Text(
      text = strings.themeAccentColorLabel,
      style = MaterialTheme.typography.labelLarge,
      color = previewTokens.accentPrimary,
      fontWeight = FontWeight.Bold,
    )
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CinemaAccentVariant.entries.forEach { variant ->
        val label =
          when (variant) {
            CinemaAccentVariant.CHAMPAGNE_GOLD -> strings.themeCinemaGoldLabel
            CinemaAccentVariant.COPPER_EMBER -> strings.themeCinemaCopperLabel
            CinemaAccentVariant.PLATINUM_SILVER -> strings.themeCinemaSilverLabel
            CinemaAccentVariant.ROYAL_RUBY -> strings.themeCinemaRubyLabel
          }
        ThemeSwatchChip(
          label = label,
          primaryColor = Color(variant.accentArgb),
          secondaryColor = Color(variant.secondaryArgb),
          selected = prefs.accentVariant == variant,
          tokens = previewTokens,
          onClick = { onUpdate(prefs.copy(accentVariant = variant)) },
          testTag = "cinema_accent_${variant.key}",
        )
      }
    }

    ThemeGlassOpacitySelector(
      selectedOpacity = prefs.glassOpacity,
      tokens = previewTokens,
      onSelect = { onUpdate(prefs.copy(glassOpacity = it)) },
      tagPrefix = "cinema",
    )

    ThemeInfoBarSizeSelector(
      selectedSize = prefs.infoBarSize,
      tokens = previewTokens,
      onSelect = { onUpdate(prefs.copy(infoBarSize = it)) },
      tagPrefix = "cinema",
    )

    SelectableOptionRow(
      title = strings.themeCinemaShimmerLabel,
      subtitle = strings.themeCinemaShimmerDesc,
      selected = prefs.showGoldShimmer,
      onClick = { onUpdate(prefs.copy(showGoldShimmer = !prefs.showGoldShimmer)) },
      testTag = "cinema_shimmer_toggle",
    )

    ThemeFontScaleSelector(
      selectedScale = prefs.fontScale,
      tokens = previewTokens,
      onSelect = { onUpdate(prefs.copy(fontScale = it)) },
      tagPrefix = "cinema",
    )
  }
}

@Composable
private fun NeonThemeCustomizationCard(
  prefs: NeonThemeStylePreferences,
  previewTokens: AppThemeTokens,
  onUpdate: (NeonThemeStylePreferences) -> Unit,
  onReset: () -> Unit,
) {
  val strings = LocalAppStrings.current
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(previewTokens.cardShape)
        .background(previewTokens.cardSurface)
        .border(1.dp, previewTokens.borderSelected, previewTokens.cardShape)
        .padding(14.dp)
        .testTag("neon_theme_customization_card"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    ThemeCustomizerHeader(
      title = "${strings.themeOptionalSettingsTitle} — ${strings.themeNeonPulseLabel}",
      accentColor = previewTokens.accentPrimary,
      onReset = onReset,
      resetTag = "neon_theme_reset_button",
    )

    RichThemeMiniLivePreview(previewTokens = previewTokens, tag = "neon_theme_live_preview")

    Text(
      text = strings.themeNeonPaletteLabel,
      style = MaterialTheme.typography.labelLarge,
      color = previewTokens.accentPrimary,
      fontWeight = FontWeight.Bold,
    )
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      NeonPaletteVariant.entries.forEach { variant ->
        val label =
          when (variant) {
            NeonPaletteVariant.CYBER_CYAN_MAGENTA -> strings.themeNeonCyberLabel
            NeonPaletteVariant.ELECTRIC_VIOLET -> strings.themeNeonVioletLabel
            NeonPaletteVariant.ACID_EMERALD -> strings.themeNeonEmeraldLabel
            NeonPaletteVariant.SOLAR_CRIMSON -> strings.themeNeonCrimsonLabel
          }
        ThemeSwatchChip(
          label = label,
          primaryColor = Color(variant.primaryArgb),
          secondaryColor = Color(variant.secondaryArgb),
          selected = prefs.paletteVariant == variant,
          tokens = previewTokens,
          onClick = { onUpdate(prefs.copy(paletteVariant = variant)) },
          testTag = "neon_palette_${variant.key}",
        )
      }
    }

    ThemeGlassOpacitySelector(
      selectedOpacity = prefs.glassOpacity,
      tokens = previewTokens,
      onSelect = { onUpdate(prefs.copy(glassOpacity = it)) },
      tagPrefix = "neon",
    )

    ThemeInfoBarSizeSelector(
      selectedSize = prefs.infoBarSize,
      tokens = previewTokens,
      onSelect = { onUpdate(prefs.copy(infoBarSize = it)) },
      tagPrefix = "neon",
    )

    SelectableOptionRow(
      title = strings.themeNeonAngularLabel,
      subtitle = strings.themeNeonAngularDesc,
      selected = prefs.angularGeometry,
      onClick = { onUpdate(prefs.copy(angularGeometry = !prefs.angularGeometry)) },
      testTag = "neon_angular_toggle",
    )

    SelectableOptionRow(
      title = strings.themeNeonGlowLabel,
      subtitle = strings.themeNeonGlowDesc,
      selected = prefs.showNeonGlow,
      onClick = { onUpdate(prefs.copy(showNeonGlow = !prefs.showNeonGlow)) },
      testTag = "neon_glow_toggle",
    )

    ThemeFontScaleSelector(
      selectedScale = prefs.fontScale,
      tokens = previewTokens,
      onSelect = { onUpdate(prefs.copy(fontScale = it)) },
      tagPrefix = "neon",
    )
  }
}

@Composable
private fun AuroraThemeCustomizationCard(
  prefs: AuroraThemeStylePreferences,
  previewTokens: AppThemeTokens,
  onUpdate: (AuroraThemeStylePreferences) -> Unit,
  onReset: () -> Unit,
) {
  val strings = LocalAppStrings.current
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(previewTokens.cardShape)
        .background(previewTokens.cardSurface)
        .border(1.dp, previewTokens.borderSelected, previewTokens.cardShape)
        .padding(14.dp)
        .testTag("aurora_theme_customization_card"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    ThemeCustomizerHeader(
      title = "${strings.themeOptionalSettingsTitle} — ${strings.themeAuroraGlassLabel}",
      accentColor = previewTokens.accentPrimary,
      onReset = onReset,
      resetTag = "aurora_theme_reset_button",
    )

    RichThemeMiniLivePreview(previewTokens = previewTokens, tag = "aurora_theme_live_preview")

    Text(
      text = strings.themeAuroraTintLabel,
      style = MaterialTheme.typography.labelLarge,
      color = previewTokens.accentPrimary,
      fontWeight = FontWeight.Bold,
    )
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      AuroraTintVariant.entries.forEach { variant ->
        val label =
          when (variant) {
            AuroraTintVariant.GLACIER_TEAL -> strings.themeAuroraTealLabel
            AuroraTintVariant.NORTHERN_EMERALD -> strings.themeAuroraEmeraldLabel
            AuroraTintVariant.ARCTIC_SKY -> strings.themeAuroraSkyLabel
            AuroraTintVariant.LAVENDER_MIST -> strings.themeAuroraLavenderLabel
          }
        ThemeSwatchChip(
          label = label,
          primaryColor = Color(variant.primaryArgb),
          secondaryColor = Color(variant.secondaryArgb),
          selected = prefs.tintVariant == variant,
          tokens = previewTokens,
          onClick = { onUpdate(prefs.copy(tintVariant = variant)) },
          testTag = "aurora_tint_${variant.key}",
        )
      }
    }

    ThemeGlassOpacitySelector(
      selectedOpacity = prefs.glassOpacity,
      tokens = previewTokens,
      onSelect = { onUpdate(prefs.copy(glassOpacity = it)) },
      tagPrefix = "aurora",
    )

    ThemeInfoBarSizeSelector(
      selectedSize = prefs.infoBarSize,
      tokens = previewTokens,
      onSelect = { onUpdate(prefs.copy(infoBarSize = it)) },
      tagPrefix = "aurora",
    )

    SelectableOptionRow(
      title = strings.themeAuroraPillLabel,
      subtitle = strings.themeAuroraPillDesc,
      selected = prefs.pillShapes,
      onClick = { onUpdate(prefs.copy(pillShapes = !prefs.pillShapes)) },
      testTag = "aurora_pill_toggle",
    )

    ThemeFontScaleSelector(
      selectedScale = prefs.fontScale,
      tokens = previewTokens,
      onSelect = { onUpdate(prefs.copy(fontScale = it)) },
      tagPrefix = "aurora",
    )
  }
}

@Composable
private fun ThemeCustomizerHeader(
  title: String,
  accentColor: Color,
  onReset: () -> Unit,
  resetTag: String,
) {
  val strings = LocalAppStrings.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = accentColor,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.weight(1f),
    )
    SettingsTvActionButton(
      label = strings.themeResetButton,
      onClick = onReset,
      iconPainter = painterResource(R.drawable.ic_restart_alt),
      tone = SettingsButtonTone.SECONDARY,
      modifier = Modifier.testTag(resetTag),
    )
  }
}

@Composable
private fun ThemeSwatchChip(
  label: String,
  primaryColor: Color,
  secondaryColor: Color,
  selected: Boolean,
  tokens: AppThemeTokens,
  onClick: () -> Unit,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  Surface(
    onClick = onClick,
    shape = tokens.pillShape,
    color =
      when {
        isFocused -> tokens.cardElevated
        selected -> primaryColor.copy(alpha = 0.22f)
        else -> tokens.cardSurface
      },
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else if (selected) 1.5.dp else 1.dp,
        color = if (isFocused) Color.White else if (selected) primaryColor else tokens.borderDefault,
      ),
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .onFocusChanged { isFocused = it.isFocused }
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(primaryColor, secondaryColor)))
            .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      )
    }
  }
}

@Composable
private fun ThemeGlassOpacitySelector(
  selectedOpacity: ThemeGlassOpacity,
  tokens: AppThemeTokens,
  onSelect: (ThemeGlassOpacity) -> Unit,
  tagPrefix: String,
) {
  val strings = LocalAppStrings.current
  Text(
    text = strings.themeGlassOpacityLabel,
    style = MaterialTheme.typography.labelLarge,
    color = tokens.accentPrimary,
    fontWeight = FontWeight.Bold,
  )
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    ThemeGlassOpacity.entries.forEach { opacity ->
      val label =
        when (opacity) {
          ThemeGlassOpacity.AIRY -> strings.themeOpacityAiry
          ThemeGlassOpacity.BALANCED -> strings.themeOpacityBalanced
          ThemeGlassOpacity.DEEP -> strings.themeOpacityDeep
        }
      ThemeChipOption(
        label = label,
        selected = selectedOpacity == opacity,
        tokens = tokens,
        onClick = { onSelect(opacity) },
        testTag = "${tagPrefix}_opacity_${opacity.key}",
      )
    }
  }
}

@Composable
private fun ThemeFontScaleSelector(
  selectedScale: ThemeFontScale,
  tokens: AppThemeTokens,
  onSelect: (ThemeFontScale) -> Unit,
  tagPrefix: String,
) {
  val strings = LocalAppStrings.current
  Text(
    text = strings.themeTextScaleLabel,
    style = MaterialTheme.typography.labelLarge,
    color = tokens.accentPrimary,
    fontWeight = FontWeight.Bold,
  )
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    ThemeFontScale.entries.forEach { scale ->
      val label =
        when (scale) {
          ThemeFontScale.COMPACT -> strings.themeScaleCompact
          ThemeFontScale.STANDARD -> strings.themeScaleStandard
          ThemeFontScale.LARGE -> strings.themeScaleLarge
        }
      ThemeChipOption(
        label = label,
        selected = selectedScale == scale,
        tokens = tokens,
        onClick = { onSelect(scale) },
        testTag = "${tagPrefix}_font_scale_${scale.key}",
      )
    }
  }
}

@Composable
private fun ThemeInfoBarSizeSelector(
  selectedSize: ThemeInfoBarSize,
  tokens: AppThemeTokens,
  onSelect: (ThemeInfoBarSize) -> Unit,
  tagPrefix: String,
) {
  val strings = LocalAppStrings.current
  Text(
    text = strings.themeInfoBarSizeLabel,
    style = MaterialTheme.typography.labelLarge,
    color = tokens.accentPrimary,
    fontWeight = FontWeight.Bold,
  )
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    ThemeInfoBarSize.entries.forEach { size ->
      val label =
        when (size) {
          ThemeInfoBarSize.SLIM -> strings.themeInfoBarSlim
          ThemeInfoBarSize.BALANCED -> strings.themeInfoBarBalanced
          ThemeInfoBarSize.THEATER -> strings.themeInfoBarTheater
        }
      ThemeChipOption(
        label = label,
        selected = selectedSize == size,
        tokens = tokens,
        onClick = { onSelect(size) },
        testTag = "${tagPrefix}_infobar_size_${size.key}",
      )
    }
  }
}

@Composable
private fun ThemeChipOption(
  label: String,
  selected: Boolean,
  tokens: AppThemeTokens,
  onClick: () -> Unit,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  Surface(
    onClick = onClick,
    shape = tokens.pillShape,
    color =
      when {
        isFocused -> tokens.cardElevated
        selected -> tokens.cardSelected
        else -> tokens.cardSurface
      },
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else if (selected) 1.5.dp else 1.dp,
        color = if (isFocused) Color.White else if (selected) tokens.accentPrimary else tokens.borderDefault,
      ),
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .onFocusChanged { isFocused = it.isFocused }
        .testTag(testTag),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = Color.White,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
    )
  }
}

@Composable
internal fun ReceiverThemeCustomizationCard(
  stylePrefs: ReceiverThemeStylePreferences,
  onUpdate: (ReceiverThemeStylePreferences) -> Unit,
  onReset: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val channelNameColor = Color(stylePrefs.channelNameColorArgb)
  val epgColor = Color(stylePrefs.epgColorArgb)
  val highlightColor = Color(stylePrefs.highlightTextColorArgb)

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(BroadcastSurfaceElevated.copy(alpha = 0.65f))
        .border(1.dp, ReceiverBorderBlue, RoundedCornerShape(16.dp))
        .padding(14.dp)
        .testTag("receiver_theme_customization_card"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = strings.themeCustomizeTitle,
        style = MaterialTheme.typography.titleMedium,
        color = BroadcastTextPrimary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.weight(1f),
      )
      SettingsTvActionButton(
        label = strings.themeResetButton,
        onClick = onReset,
        iconPainter = painterResource(R.drawable.ic_restart_alt),
        tone = SettingsButtonTone.SECONDARY,
        modifier = Modifier.testTag("receiver_theme_reset_button"),
      )
    }

    // Live Preview Strip (Normal row + Highlighted cyan row)
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF10141D))
          .border(1.dp, BroadcastBorder, RoundedCornerShape(12.dp))
          .padding(vertical = 8.dp)
          .testTag("receiver_theme_live_preview"),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = strings.themePreviewLabel,
        style = MaterialTheme.typography.labelSmall,
        color = BroadcastTextSecondary,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
      )
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(ReceiverRowBg, ReceiverRowBgMid, Color.Transparent)))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "0061",
          color = Color.White,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 15.sp,
        )
        ChannelLogoBadge(
          logoUrl = "",
          channelName = "AK",
          width = 48.dp,
          height = 32.dp,
          cornerRadius = 4.dp,
          innerPadding = 0.dp,
          isCircular = false,
          transparentBackground = true,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Alkass five HD",
            color = channelNameColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = stylePrefs.channelNameSizeSp.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = strings.defaultCurrentProgram,
            color = epgColor,
            fontSize = stylePrefs.epgSizeSp.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(ReceiverBadgeBg)
              .border(1.dp, ReceiverBadgeBorder, RoundedCornerShape(4.dp))
              .padding(horizontal = 5.dp, vertical = 2.dp),
        ) {
          Text(
            text = "HD",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
          )
        }
      }
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(
              Brush.horizontalGradient(
                0.0f to Color.Transparent,
                0.08f to ReceiverRowFocusEnd.copy(alpha = 0.85f),
                0.24f to ReceiverRowFocusStart,
                0.52f to ReceiverRowFocusCenter,
                0.80f to ReceiverRowFocusEnd,
                0.93f to ReceiverRowFocusEnd.copy(alpha = 0.52f),
                1.0f to Color.Transparent,
              )
            )
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = null,
          tint = highlightColor,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = "0062",
          color = highlightColor,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 15.sp,
        )
        ChannelLogoBadge(
          logoUrl = "",
          channelName = "AK",
          width = 48.dp,
          height = 32.dp,
          cornerRadius = 4.dp,
          innerPadding = 0.dp,
          isCircular = false,
          transparentBackground = true,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Alkass six HD",
            color = highlightColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = stylePrefs.highlightNameSizeSp.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = strings.defaultCurrentProgram,
            color = highlightColor.copy(alpha = 0.88f),
            fontWeight = FontWeight.SemiBold,
            fontSize = stylePrefs.epgSizeSp.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(highlightColor.copy(alpha = 0.14f))
              .border(1.dp, highlightColor, RoundedCornerShape(4.dp))
              .padding(horizontal = 5.dp, vertical = 2.dp),
        ) {
          Text(
            text = "HD",
            color = highlightColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
          )
        }
      }
    }

    ReceiverStyleAttributeGroup(
      title = strings.themeCustomizeChannelNameLabel,
      sizeLabel = strings.themeFontSizeLabel,
      colorLabel = strings.themeFontColorLabel,
      sizeOptions = ReceiverThemeStylePreferences.CHANNEL_NAME_SIZE_OPTIONS,
      selectedSize = stylePrefs.channelNameSizeSp,
      onSelectSize = { size -> onUpdate(stylePrefs.copy(channelNameSizeSp = size)) },
      colorOptions = ReceiverThemeStylePreferences.CHANNEL_NAME_COLOR_OPTIONS,
      selectedColorArgb = stylePrefs.channelNameColorArgb,
      onSelectColor = { argb -> onUpdate(stylePrefs.copy(channelNameColorArgb = argb)) },
      tagPrefix = "receiver_channel_name",
    )

    HorizontalDivider(color = BroadcastBorder.copy(alpha = 0.6f))

    ReceiverStyleAttributeGroup(
      title = strings.themeCustomizeEpgLabel,
      sizeLabel = strings.themeFontSizeLabel,
      colorLabel = strings.themeFontColorLabel,
      sizeOptions = ReceiverThemeStylePreferences.EPG_SIZE_OPTIONS,
      selectedSize = stylePrefs.epgSizeSp,
      onSelectSize = { size -> onUpdate(stylePrefs.copy(epgSizeSp = size)) },
      colorOptions = ReceiverThemeStylePreferences.EPG_COLOR_OPTIONS,
      selectedColorArgb = stylePrefs.epgColorArgb,
      onSelectColor = { argb -> onUpdate(stylePrefs.copy(epgColorArgb = argb)) },
      tagPrefix = "receiver_epg",
    )

    HorizontalDivider(color = BroadcastBorder.copy(alpha = 0.6f))

    ReceiverStyleAttributeGroup(
      title = strings.themeCustomizeHighlightLabel,
      sizeLabel = strings.themeFontSizeLabel,
      colorLabel = strings.themeFontColorLabel,
      sizeOptions = ReceiverThemeStylePreferences.HIGHLIGHT_NAME_SIZE_OPTIONS,
      selectedSize = stylePrefs.highlightNameSizeSp,
      onSelectSize = { size -> onUpdate(stylePrefs.copy(highlightNameSizeSp = size)) },
      colorOptions = ReceiverThemeStylePreferences.HIGHLIGHT_COLOR_OPTIONS,
      selectedColorArgb = stylePrefs.highlightTextColorArgb,
      onSelectColor = { argb -> onUpdate(stylePrefs.copy(highlightTextColorArgb = argb)) },
      tagPrefix = "receiver_highlight",
    )
  }
}

@Composable
private fun ReceiverStyleAttributeGroup(
  title: String,
  sizeLabel: String,
  colorLabel: String,
  sizeOptions: List<Int>,
  selectedSize: Int,
  onSelectSize: (Int) -> Unit,
  colorOptions: List<Long>,
  selectedColorArgb: Long,
  onSelectColor: (Long) -> Unit,
  tagPrefix: String,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      color = ReceiverHeaderArrowBg,
      fontWeight = FontWeight.Bold,
    )

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = sizeLabel,
        style = MaterialTheme.typography.labelSmall,
        color = BroadcastTextSecondary,
      )
      sizeOptions.forEach { sizeSp ->
        val isSelected = selectedSize == sizeSp
        var isFocused by remember { mutableStateOf(false) }
        Surface(
          onClick = { onSelectSize(sizeSp) },
          shape = RoundedCornerShape(10.dp),
          color =
            when {
              isFocused -> Color(0xFF283246)
              isSelected -> Color(0xFF1D2636)
              else -> BroadcastSurface
            },
          border =
            BorderStroke(
              width = if (isFocused || isSelected) 1.5.dp else 1.dp,
              color =
                when {
                  isFocused -> Color.White
                  isSelected -> ReceiverHeaderArrowBg
                  else -> BroadcastBorder
                },
            ),
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .onFocusChanged { isFocused = it.isFocused }
              .testTag("${tagPrefix}_size_$sizeSp"),
        ) {
          Text(
            text = "${sizeSp}sp",
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected || isFocused) Color.White else BroadcastTextSecondary,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = colorLabel,
        style = MaterialTheme.typography.labelSmall,
        color = BroadcastTextSecondary,
      )
      colorOptions.forEachIndexed { idx, argb ->
        val swatchColor = Color(argb)
        val isSelected = selectedColorArgb == argb
        var isFocused by remember { mutableStateOf(false) }
        val isLightSwatch =
          (swatchColor.red * 0.299f + swatchColor.green * 0.587f + swatchColor.blue * 0.114f) > 0.6f
        Surface(
          onClick = { onSelectColor(argb) },
          shape = CircleShape,
          color = swatchColor,
          border =
            BorderStroke(
              width = if (isFocused) 3.dp else if (isSelected) 2.5.dp else 1.5.dp,
              color =
                when {
                  isFocused -> Color.White
                  isSelected -> ReceiverHeaderArrowBg
                  else -> BroadcastBorder
                },
            ),
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .size(48.dp)
              .onFocusChanged { isFocused = it.isFocused }
              .testTag("${tagPrefix}_color_$idx"),
        ) {
          if (isSelected) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = if (isLightSwatch) Color(0xFF04142B) else Color.White,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
  }
}

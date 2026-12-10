package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.i18n.LocalAppStrings
import com.example.model.ActiveRecordingState
import com.example.model.Channel
import com.example.model.StreamTelemetry
import com.example.model.ThemeInfoBarSize
import com.example.player.PlaybackProgressState
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.LocalAppThemeTokens
import com.example.ui.theme.ThemeInfoBarLayout
import java.util.Locale

internal data class RichInfoBarPayload(
  val channel: Channel,
  val headerTitle: String,
  val currentTitle: String,
  val nextTitle: String,
  val startLabel: String,
  val endLabel: String,
  val nextStartLabel: String,
  val progress: Float,
  val currentClock: String,
  val hasDvrTimeshift: Boolean,
  val timeshiftWindowLabel: String,
  val playbackProgress: PlaybackProgressState,
  val telemetry: StreamTelemetry,
  val isPlaying: Boolean,
  val isFavorite: Boolean,
  val hasMultipleQualities: Boolean,
  val activeRecording: ActiveRecordingState?,
  val seekBarFocusRequester: FocusRequester,
  val actionFocusRequesters: List<FocusRequester>,
  val onTogglePlayPause: () -> Unit,
  val onSeekBy: (Long) -> Unit,
  val onJumpToLive: () -> Unit,
  val onOpenChannels: () -> Unit,
  val onOpenQuality: () -> Unit,
  val onOpenAudio: () -> Unit,
  val onOpenSubtitles: () -> Unit,
  val onOpenStreamInfo: () -> Unit,
  val onToggleFavorite: () -> Unit,
  val onOpenEpg: () -> Unit,
  val onToggleRecord: () -> Unit,
  val onOpenSettings: () -> Unit,
  val onHideBottomBar: () -> Unit,
  val onUserInteraction: () -> Unit,
)

@Composable
internal fun RichThemedBottomInfoBar(payload: RichInfoBarPayload) {
  val tokens = LocalAppThemeTokens.current
  when (tokens.infoBarLayout) {
    ThemeInfoBarLayout.CINEMA_LETTERBOX -> CinemaLetterboxInfoBar(payload = payload, tokens = tokens)
    ThemeInfoBarLayout.NEON_DUAL_POD -> NeonDualPodInfoBar(payload = payload, tokens = tokens)
    ThemeInfoBarLayout.AURORA_CAPSULE -> AuroraCapsuleInfoBar(payload = payload, tokens = tokens)
    else -> Unit
  }
}

/**
 * 1. TiviMate / Apple TV+ Cinema Letterbox InfoBar:
 * Full-width panoramic strip anchored close to the bottom edge with low profile (Slim)
 * or cinematic theater staging (Theater), gold shimmer top hairline, and side-by-side Live + Next info.
 */
@Composable
private fun CinemaLetterboxInfoBar(
  payload: RichInfoBarPayload,
  tokens: AppThemeTokens,
) {
  val strings = LocalAppStrings.current
  val sizeScale = tokens.infoBarSize.scaleMultiplier
  val isSlim = tokens.infoBarSize == ThemeInfoBarSize.SLIM
  val isTheater = tokens.infoBarSize == ThemeInfoBarSize.THEATER

  BoxWithConstraints(
    modifier =
      Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 10.dp, vertical = if (isSlim) 4.dp else 8.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    val isCompact = maxWidth < 620.dp
    val barWidthFraction =
      when {
        isCompact -> 0.99f
        isSlim -> 0.90f
        else -> 0.96f
      }
    val logoW = ((if (isCompact) 54f else 78f) * sizeScale).dp
    val logoH = ((if (isCompact) 38f else 52f) * sizeScale).dp
    val vPad = if (isSlim) 6.dp else if (isTheater) 13.dp else 9.dp
    val hPad = if (isSlim) 12.dp else if (isTheater) 18.dp else 14.dp

    Column(
      modifier =
        Modifier
          .fillMaxWidth(barWidthFraction)
          .widthIn(min = 290.dp, max = 1020.dp)
          .clip(tokens.infoBarShape)
          .background(tokens.infoBarBrush)
          .border(
            width = if (tokens.showGlowBorder) 1.5.dp else 1.dp,
            color = if (tokens.showGlowBorder) tokens.borderSelected else tokens.borderDefault,
            shape = tokens.infoBarShape,
          )
          .padding(horizontal = hPad, vertical = vPad)
          .testTag("bottom_info_bar"),
      verticalArrangement = Arrangement.spacedBy(if (isSlim) 5.dp else 8.dp),
    ) {
      if (tokens.showAccentHairline) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(2.dp)
              .clip(CircleShape)
              .background(tokens.accentHairlineBrush),
        )
      }

      // Main Panoramic Theater Strip: Logo | Title + Program + Next | Clock & Quality
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isCompact) 10.dp else 14.dp),
      ) {
        ChannelLogoBadge(
          logoUrl = payload.channel.logoUrl,
          channelName = payload.headerTitle,
          width = logoW,
          height = logoH,
          cornerRadius = tokens.logoCornerRadius,
          innerPadding = 2.dp,
          isCircular = false,
          isHighlighted = true,
          borderColorOverride = tokens.accentPrimary.copy(alpha = 0.78f),
          transparentBackground = tokens.logoTransparentBg,
          shapeOverride = tokens.logoShape,
        )

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(if (isSlim) 2.dp else 4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .clip(tokens.pillShape)
                  .background(tokens.numberBadgeBrush)
                  .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
              Text(
                text = payload.channel.number.coerceAtLeast(1).toString().padStart(3, '0'),
                style = MaterialTheme.typography.labelMedium,
                color = tokens.numberBadgeTextColor,
                fontWeight = FontWeight.Black,
              )
            }
            Text(
              text = payload.headerTitle,
              color = tokens.textPrimary,
              fontWeight = FontWeight.ExtraBold,
              fontSize = ((if (isCompact) 16f else 19f) * tokens.fontScaleMultiplier * (if (isTheater) 1.08f else 1f)).sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            LiveStatusTag(
              isTimeshifted = payload.hasDvrTimeshift && payload.playbackProgress.isTimeshifted,
              timeshiftLabel = strings.timeshiftDynamicBadge(payload.timeshiftWindowLabel),
              hasTimeshift = payload.hasDvrTimeshift,
              liveLabel = strings.liveBadge,
              tokens = tokens,
            )
          }

          if (!isSlim || !isCompact) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = "${strings.nowLabel}: ${payload.currentTitle}",
                color = tokens.accentSecondary,
                fontSize = (13f * tokens.fontScaleMultiplier * (if (isTheater) 1.08f else 1f)).sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              if (!isCompact && !isSlim) {
                Text(
                  text =
                    if (payload.nextStartLabel.isNotBlank()) {
                      "${strings.nextLabel} (${payload.nextStartLabel}): ${payload.nextTitle}"
                    } else {
                      "${strings.nextLabel}: ${payload.nextTitle}"
                    },
                  color = tokens.textSecondary,
                  fontSize = (12f * tokens.fontScaleMultiplier).sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(0.85f),
                )
              }
            }
          }
        }

        Column(
          horizontalAlignment = Alignment.End,
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = payload.currentClock,
            color = tokens.textPrimary,
            fontSize = ((if (isSlim) 14f else 17f) * tokens.fontScaleMultiplier).sp,
            fontWeight = FontWeight.Bold,
          )
          Box(
            modifier =
              Modifier
                .clip(tokens.pillShape)
                .background(tokens.cardElevated)
                .border(1.dp, tokens.borderDefault, tokens.pillShape)
                .padding(horizontal = 7.dp, vertical = 2.dp),
          ) {
            Text(
              text = payload.telemetry.resolutionLabel,
              style = MaterialTheme.typography.labelSmall,
              color = tokens.accentPrimary,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      BottomInfoBarSeekbar(
        startLabel = payload.startLabel,
        endLabel = payload.endLabel,
        progress = payload.progress,
        hasDvrTimeshift = payload.hasDvrTimeshift,
        isTimeshifted = payload.playbackProgress.isTimeshifted,
        seekBarFocusRequester = payload.seekBarFocusRequester,
        downFocusRequester = payload.actionFocusRequesters.getOrNull(0),
        onSeekBy = payload.onSeekBy,
        onHideBottomBar = payload.onHideBottomBar,
        onUserInteraction = payload.onUserInteraction,
      )

      RichQuickActionsRow(
        payload = payload,
        compactIconOnly = isSlim && !isCompact,
      )
    }
  }
}

/**
 * 2. Sparkle / Cyber Grid Dual-Pod HUD InfoBar:
 * Splits into TWO asymmetrical chamfered floating HUD wings with live video breathing in between:
 * Left Pod = Channel Signal Identity + Stream Telemetry + Clock
 * Right Pod = Live Timeline Scrubber + Command Action Matrix
 */
@Composable
private fun NeonDualPodInfoBar(
  payload: RichInfoBarPayload,
  tokens: AppThemeTokens,
) {
  val strings = LocalAppStrings.current
  val sizeScale = tokens.infoBarSize.scaleMultiplier
  val isSlim = tokens.infoBarSize == ThemeInfoBarSize.SLIM
  val isTheater = tokens.infoBarSize == ThemeInfoBarSize.THEATER

  BoxWithConstraints(
    modifier =
      Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 12.dp, vertical = if (isSlim) 6.dp else 10.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    val isCompact = maxWidth < 680.dp
    val podPadV = if (isSlim) 7.dp else if (isTheater) 13.dp else 10.dp
    val podPadH = if (isSlim) 10.dp else if (isTheater) 16.dp else 12.dp

    if (isCompact) {
      // Narrow screens stack the two distinct HUD pods tightly
      Column(
        modifier =
          Modifier
            .fillMaxWidth(0.98f)
            .testTag("bottom_info_bar"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        NeonIdentityPod(
          payload = payload,
          tokens = tokens,
          logoSize = (44f * sizeScale).dp,
          podPadH = podPadH,
          podPadV = podPadV,
          isSlim = isSlim,
          modifier = Modifier.fillMaxWidth(),
        )
        NeonControlPod(
          payload = payload,
          tokens = tokens,
          podPadH = podPadH,
          podPadV = podPadV,
          isSlim = isSlim,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    } else {
      Row(
        modifier =
          Modifier
            .fillMaxWidth(0.97f)
            .widthIn(max = 1120.dp)
            .testTag("bottom_info_bar"),
        horizontalArrangement = Arrangement.spacedBy(if (isTheater) 18.dp else 14.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        NeonIdentityPod(
          payload = payload,
          tokens = tokens,
          logoSize = (54f * sizeScale).dp,
          podPadH = podPadH,
          podPadV = podPadV,
          isSlim = isSlim,
          modifier = Modifier.weight(0.40f),
        )
        NeonControlPod(
          payload = payload,
          tokens = tokens,
          podPadH = podPadH,
          podPadV = podPadV,
          isSlim = isSlim,
          modifier = Modifier.weight(0.60f),
        )
      }
    }
  }
}

@Composable
private fun NeonIdentityPod(
  payload: RichInfoBarPayload,
  tokens: AppThemeTokens,
  logoSize: androidx.compose.ui.unit.Dp,
  podPadH: androidx.compose.ui.unit.Dp,
  podPadV: androidx.compose.ui.unit.Dp,
  isSlim: Boolean,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  Column(
    modifier =
      modifier
        .clip(tokens.infoBarShape)
        .background(tokens.infoBarBrush)
        .border(
          width = if (tokens.showGlowBorder) 1.6.dp else 1.dp,
          color = tokens.accentPrimary.copy(alpha = if (tokens.showGlowBorder) 0.85f else 0.45f),
          shape = tokens.infoBarShape,
        )
        .padding(horizontal = podPadH, vertical = podPadV),
    verticalArrangement = Arrangement.spacedBy(if (isSlim) 4.dp else 6.dp),
  ) {
    if (tokens.showAccentHairline) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(2.5.dp)
            .clip(CircleShape)
            .background(tokens.accentHairlineBrush),
      )
    }
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      ChannelLogoBadge(
        logoUrl = payload.channel.logoUrl,
        channelName = payload.headerTitle,
        size = logoSize,
        cornerRadius = tokens.logoCornerRadius,
        shapeOverride = tokens.logoShape,
        innerPadding = 1.dp,
        isCircular = false,
        isHighlighted = true,
        borderColorOverride = tokens.accentPrimary,
        transparentBackground = tokens.logoTransparentBg,
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Box(
            modifier =
              Modifier
                .clip(tokens.pillShape)
                .background(tokens.numberBadgeBrush)
                .padding(horizontal = 6.dp, vertical = 2.dp),
          ) {
            Text(
              text = "#${payload.channel.number.coerceAtLeast(1).toString().padStart(2, '0')}",
              style = MaterialTheme.typography.labelSmall,
              color = tokens.numberBadgeTextColor,
              fontWeight = FontWeight.Black,
            )
          }
          Text(
            text = payload.headerTitle,
            color = tokens.textPrimary,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (16f * tokens.fontScaleMultiplier).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          LiveStatusTag(
            isTimeshifted = payload.hasDvrTimeshift && payload.playbackProgress.isTimeshifted,
            timeshiftLabel = strings.timeshiftDynamicBadge(payload.timeshiftWindowLabel),
            hasTimeshift = payload.hasDvrTimeshift,
            liveLabel = strings.liveBadge,
            tokens = tokens,
          )
          Box(
            modifier =
              Modifier
                .clip(tokens.pillShape)
                .background(tokens.cardElevated)
                .border(1.dp, tokens.accentSecondary.copy(alpha = 0.65f), tokens.pillShape)
                .padding(horizontal = 6.dp, vertical = 2.dp),
          ) {
            Text(
              text = payload.telemetry.resolutionLabel,
              style = MaterialTheme.typography.labelSmall,
              color = tokens.accentSecondary,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
            )
          }
          Spacer(modifier = Modifier.weight(1f))
          Text(
            text = payload.currentClock,
            color = tokens.accentPrimary,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (13f * tokens.fontScaleMultiplier).sp,
          )
        }
      }
    }
  }
}

@Composable
private fun NeonControlPod(
  payload: RichInfoBarPayload,
  tokens: AppThemeTokens,
  podPadH: androidx.compose.ui.unit.Dp,
  podPadV: androidx.compose.ui.unit.Dp,
  isSlim: Boolean,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  Column(
    modifier =
      modifier
        .clip(tokens.infoBarShape)
        .background(tokens.infoBarBrush)
        .border(
          width = if (tokens.showGlowBorder) 1.6.dp else 1.dp,
          color = tokens.accentSecondary.copy(alpha = if (tokens.showGlowBorder) 0.85f else 0.45f),
          shape = tokens.infoBarShape,
        )
        .padding(horizontal = podPadH, vertical = podPadV),
    verticalArrangement = Arrangement.spacedBy(if (isSlim) 5.dp else 7.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = payload.currentTitle,
        color = tokens.textPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = (14f * tokens.fontScaleMultiplier).sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      if (!isSlim) {
        Text(
          text = "${strings.nextLabel}: ${payload.nextTitle}",
          color = tokens.textSecondary,
          fontSize = (11.5f * tokens.fontScaleMultiplier).sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(start = 10.dp).weight(0.75f),
        )
      }
    }

    BottomInfoBarSeekbar(
      startLabel = payload.startLabel,
      endLabel = payload.endLabel,
      progress = payload.progress,
      hasDvrTimeshift = payload.hasDvrTimeshift,
      isTimeshifted = payload.playbackProgress.isTimeshifted,
      seekBarFocusRequester = payload.seekBarFocusRequester,
      downFocusRequester = payload.actionFocusRequesters.getOrNull(0),
      onSeekBy = payload.onSeekBy,
      onHideBottomBar = payload.onHideBottomBar,
      onUserInteraction = payload.onUserInteraction,
    )

    RichQuickActionsRow(
      payload = payload,
      compactIconOnly = isSlim,
    )
  }
}

/**
 * 3. tvOS / Aurora Frosted Capsule Dock InfoBar:
 * Compact floating glass pill centered neatly at bottom with soft circular logo orb,
 * sleek segmented capsule timeline, and translucent pill controls.
 */
@Composable
private fun AuroraCapsuleInfoBar(
  payload: RichInfoBarPayload,
  tokens: AppThemeTokens,
) {
  val strings = LocalAppStrings.current
  val sizeScale = tokens.infoBarSize.scaleMultiplier
  val isSlim = tokens.infoBarSize == ThemeInfoBarSize.SLIM
  val isTheater = tokens.infoBarSize == ThemeInfoBarSize.THEATER

  BoxWithConstraints(
    modifier =
      Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 12.dp, vertical = if (isSlim) 8.dp else 14.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    val isCompact = maxWidth < 600.dp
    val maxCapWidth =
      when (tokens.infoBarSize) {
        ThemeInfoBarSize.SLIM -> 520.dp
        ThemeInfoBarSize.BALANCED -> 660.dp
        ThemeInfoBarSize.THEATER -> 820.dp
      }
    val logoSize = ((if (isCompact) 42f else 54f) * sizeScale).dp

    Column(
      modifier =
        Modifier
          .fillMaxWidth(if (isCompact) 0.96f else 0.86f)
          .widthIn(min = 280.dp, max = maxCapWidth)
          .clip(tokens.infoBarShape)
          .background(tokens.infoBarBrush)
          .border(
            width = 1.4.dp,
            brush = Brush.horizontalGradient(listOf(tokens.accentPrimary.copy(alpha = 0.75f), tokens.accentSecondary.copy(alpha = 0.75f))),
            shape = tokens.infoBarShape,
          )
          .padding(
            horizontal = if (isSlim) 14.dp else 18.dp,
            vertical = if (isSlim) 8.dp else if (isTheater) 15.dp else 11.dp,
          )
          .testTag("bottom_info_bar"),
      verticalArrangement = Arrangement.spacedBy(if (isSlim) 6.dp else 9.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ChannelLogoBadge(
          logoUrl = payload.channel.logoUrl,
          channelName = payload.headerTitle,
          size = logoSize,
          isCircular = true,
          isHighlighted = true,
          borderColorOverride = tokens.accentPrimary,
          transparentBackground = tokens.logoTransparentBg,
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
          ) {
            Text(
              text = payload.headerTitle,
              color = tokens.textPrimary,
              fontWeight = FontWeight.ExtraBold,
              fontSize = ((if (isSlim) 15f else if (isTheater) 20f else 17f) * tokens.fontScaleMultiplier).sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            LiveStatusTag(
              isTimeshifted = payload.hasDvrTimeshift && payload.playbackProgress.isTimeshifted,
              timeshiftLabel = strings.timeshiftDynamicBadge(payload.timeshiftWindowLabel),
              hasTimeshift = payload.hasDvrTimeshift,
              liveLabel = strings.liveBadge,
              tokens = tokens,
            )
          }

          Text(
            text = payload.currentTitle,
            color = tokens.accentSecondary,
            fontWeight = FontWeight.Medium,
            fontSize = ((if (isSlim) 11.5f else 13f) * tokens.fontScaleMultiplier).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (isTheater) {
            Text(
              text = "${strings.nextLabel}: ${payload.nextTitle}",
              color = tokens.textSecondary,
              fontSize = (11.5f * tokens.fontScaleMultiplier).sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Column(
          horizontalAlignment = Alignment.End,
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = payload.currentClock,
            color = tokens.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = (15f * tokens.fontScaleMultiplier).sp,
          )
          Text(
            text = "#${payload.channel.number.coerceAtLeast(1)} • ${payload.telemetry.resolutionLabel}",
            color = tokens.accentPrimary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      BottomInfoBarSeekbar(
        startLabel = payload.startLabel,
        endLabel = payload.endLabel,
        progress = payload.progress,
        hasDvrTimeshift = payload.hasDvrTimeshift,
        isTimeshifted = payload.playbackProgress.isTimeshifted,
        seekBarFocusRequester = payload.seekBarFocusRequester,
        downFocusRequester = payload.actionFocusRequesters.getOrNull(0),
        onSeekBy = payload.onSeekBy,
        onHideBottomBar = payload.onHideBottomBar,
        onUserInteraction = payload.onUserInteraction,
      )

      RichQuickActionsRow(
        payload = payload,
        compactIconOnly = isSlim,
      )
    }
  }
}

@Composable
private fun LiveStatusTag(
  isTimeshifted: Boolean,
  timeshiftLabel: String,
  hasTimeshift: Boolean,
  liveLabel: String,
  tokens: AppThemeTokens,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    modifier =
      Modifier
        .clip(tokens.pillShape)
        .background(tokens.cardElevated)
        .border(
          1.dp,
          if (isTimeshifted) tokens.timeshiftColor else tokens.accentPrimary.copy(alpha = 0.65f),
          tokens.pillShape,
        )
        .padding(horizontal = 7.dp, vertical = 2.dp),
  ) {
    Box(
      modifier =
        Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(if (isTimeshifted) tokens.timeshiftColor else tokens.liveDotColor),
    )
    Text(
      text = if (isTimeshifted) timeshiftLabel else liveLabel,
      style = MaterialTheme.typography.labelSmall,
      color = if (isTimeshifted) tokens.timeshiftColor else tokens.textPrimary,
      fontWeight = FontWeight.Bold,
      fontSize = 10.sp,
    )
    if (hasTimeshift && !isTimeshifted) {
      Icon(
        painter = painterResource(R.drawable.ic_schedule),
        contentDescription = null,
        tint = tokens.timeshiftColor,
        modifier = Modifier.size(11.dp),
      )
    }
  }
}

@Composable
private fun RichQuickActionsRow(
  payload: RichInfoBarPayload,
  compactIconOnly: Boolean,
) {
  val strings = LocalAppStrings.current
  val pillUpRequester = if (payload.hasDvrTimeshift) payload.seekBarFocusRequester else null
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .focusGroup()
        .horizontalScroll(rememberScrollState())
        .testTag("bottom_quick_actions_row"),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    BottomActionPill(
      testTag = "play_pause_button",
      iconPainter =
        if (payload.isPlaying) painterResource(R.drawable.ic_pause)
        else rememberVectorPainter(Icons.Rounded.PlayArrow),
      label = if (payload.isPlaying) strings.actionPause else strings.actionPlay,
      isHighlighted = !payload.isPlaying,
      focusRequester = payload.actionFocusRequesters.getOrNull(0),
      upFocusRequester = pillUpRequester,
      compactIconOnly = compactIconOnly,
      onClick = {
        payload.onUserInteraction()
        payload.onTogglePlayPause()
      },
      onFocused = payload.onUserInteraction,
    )

    if (payload.hasDvrTimeshift) {
      BottomActionPill(
        testTag = "timeshift_rewind_button",
        iconPainter = painterResource(R.drawable.ic_fast_rewind),
        label = strings.timeshiftRewind30s,
        focusRequester = null,
        upFocusRequester = pillUpRequester,
        compactIconOnly = compactIconOnly,
        onClick = {
          payload.onUserInteraction()
          payload.onSeekBy(-30_000L)
        },
        onFocused = payload.onUserInteraction,
      )
      BottomActionPill(
        testTag = "timeshift_forward_button",
        iconPainter = painterResource(R.drawable.ic_fast_forward),
        label = strings.timeshiftForward30s,
        focusRequester = null,
        upFocusRequester = pillUpRequester,
        compactIconOnly = compactIconOnly,
        onClick = {
          payload.onUserInteraction()
          payload.onSeekBy(30_000L)
        },
        onFocused = payload.onUserInteraction,
      )
      if (payload.playbackProgress.isTimeshifted) {
        BottomActionPill(
          testTag = "timeshift_go_live_button",
          iconPainter = rememberVectorPainter(Icons.Rounded.PlayArrow),
          label = strings.timeshiftGoLive,
          isHighlighted = true,
          highlightTint = BroadcastAmber,
          focusRequester = null,
          upFocusRequester = pillUpRequester,
          compactIconOnly = false,
          onClick = {
            payload.onUserInteraction()
            payload.onJumpToLive()
          },
          onFocused = payload.onUserInteraction,
        )
      }
    }

    BottomActionPill(
      testTag = "open_channels_button",
      iconPainter = painterResource(R.drawable.ic_playlist_play),
      label = strings.actionChannels,
      focusRequester = payload.actionFocusRequesters.getOrNull(1),
      upFocusRequester = pillUpRequester,
      compactIconOnly = compactIconOnly,
      onClick = {
        payload.onUserInteraction()
        payload.onOpenChannels()
      },
      onFocused = payload.onUserInteraction,
    )

    BottomActionPill(
      testTag = "video_quality_button",
      iconPainter = painterResource(R.drawable.ic_high_quality),
      label = strings.actionQuality,
      isHighlighted = payload.hasMultipleQualities,
      focusRequester = payload.actionFocusRequesters.getOrNull(2),
      upFocusRequester = pillUpRequester,
      compactIconOnly = compactIconOnly,
      onClick = {
        payload.onUserInteraction()
        payload.onOpenQuality()
      },
      onFocused = payload.onUserInteraction,
    )

    BottomActionPill(
      testTag = "audio_track_button",
      iconPainter = painterResource(R.drawable.ic_audiotrack),
      label = strings.actionAudio,
      focusRequester = payload.actionFocusRequesters.getOrNull(3),
      upFocusRequester = pillUpRequester,
      compactIconOnly = compactIconOnly,
      onClick = {
        payload.onUserInteraction()
        payload.onOpenAudio()
      },
      onFocused = payload.onUserInteraction,
    )

    BottomActionPill(
      testTag = "subtitles_track_button",
      iconPainter = painterResource(R.drawable.ic_subtitles),
      label = strings.actionSubtitles,
      focusRequester = payload.actionFocusRequesters.getOrNull(4),
      upFocusRequester = pillUpRequester,
      compactIconOnly = compactIconOnly,
      onClick = {
        payload.onUserInteraction()
        payload.onOpenSubtitles()
      },
      onFocused = payload.onUserInteraction,
    )

    BottomActionPill(
      testTag = "stream_info_button",
      iconPainter = rememberVectorPainter(Icons.Rounded.Info),
      label = strings.actionInfo,
      focusRequester = payload.actionFocusRequesters.getOrNull(5),
      upFocusRequester = pillUpRequester,
      compactIconOnly = compactIconOnly,
      onClick = {
        payload.onUserInteraction()
        payload.onOpenStreamInfo()
      },
      onFocused = payload.onUserInteraction,
    )

    BottomActionPill(
      testTag = "favorite_channel_button",
      iconPainter =
        if (payload.isFavorite) rememberVectorPainter(Icons.Rounded.Star)
        else painterResource(R.drawable.ic_star_outline),
      label = strings.actionFavorite,
      isHighlighted = payload.isFavorite,
      highlightTint = BroadcastAmber,
      focusRequester = payload.actionFocusRequesters.getOrNull(6),
      upFocusRequester = pillUpRequester,
      compactIconOnly = compactIconOnly,
      onClick = {
        payload.onUserInteraction()
        payload.onToggleFavorite()
      },
      onFocused = payload.onUserInteraction,
    )

    BottomActionPill(
      testTag = "open_epg_button",
      iconPainter = painterResource(R.drawable.ic_calendar),
      label = strings.actionEpg,
      focusRequester = payload.actionFocusRequesters.getOrNull(7),
      upFocusRequester = pillUpRequester,
      compactIconOnly = compactIconOnly,
      onClick = {
        payload.onUserInteraction()
        payload.onOpenEpg()
      },
      onFocused = payload.onUserInteraction,
    )

    val isRecordingActive = payload.activeRecording != null
    val recLabel =
      if (isRecordingActive) {
        val sec = payload.activeRecording!!.elapsedSeconds.coerceAtLeast(0L)
        val timer = String.format(Locale.US, "%02d:%02d", sec / 60L, sec % 60L)
        "${strings.actionStopRecord} $timer"
      } else {
        strings.actionRecord
      }

    BottomRecordActionPill(
      testTag = "record_stream_button",
      label = recLabel,
      isRecording = isRecordingActive,
      focusRequester = payload.actionFocusRequesters.getOrNull(8),
      upFocusRequester = pillUpRequester,
      compactIconOnly = compactIconOnly && !isRecordingActive,
      onClick = {
        payload.onUserInteraction()
        payload.onToggleRecord()
      },
      onFocused = payload.onUserInteraction,
    )

    BottomActionPill(
      testTag = "open_settings_button",
      iconPainter = rememberVectorPainter(Icons.Rounded.Settings),
      label = strings.actionSettings,
      focusRequester = payload.actionFocusRequesters.getOrNull(9),
      upFocusRequester = pillUpRequester,
      compactIconOnly = compactIconOnly,
      onClick = {
        payload.onUserInteraction()
        payload.onOpenSettings()
      },
      onFocused = payload.onUserInteraction,
    )
  }
}

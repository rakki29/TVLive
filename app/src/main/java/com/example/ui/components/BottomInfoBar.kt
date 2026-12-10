package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.ActiveRecordingState
import com.example.model.AppThemeMode
import com.example.model.Channel
import com.example.model.ChannelEpg
import com.example.model.EpgTimeFormatter
import com.example.model.EpgTimeZoneMode
import com.example.model.RecordingItem
import com.example.model.StreamTelemetry
import com.example.player.MubasherPlayerManager
import com.example.player.PlaybackProgressState
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastBorder
import com.example.ui.theme.BroadcastCardFocused
import com.example.ui.theme.BroadcastEmerald
import com.example.ui.theme.BroadcastLiveDot
import com.example.ui.theme.BroadcastSurfaceElevated
import com.example.ui.theme.BroadcastSurfaceGlass
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.LocalAppThemeMode
import com.example.ui.theme.LocalAppThemeTokens
import com.example.ui.theme.ReceiverBadgeBg
import com.example.ui.theme.ReceiverBorderBlue
import com.example.ui.theme.ReceiverHeaderEnd
import com.example.ui.theme.ReceiverHeaderStart
import com.example.ui.theme.ReceiverHighlightInk
import com.example.ui.theme.ReceiverPanelBottom
import com.example.ui.theme.ReceiverPanelTop
import com.example.ui.theme.ReceiverRowBg
import com.example.ui.theme.ReceiverRowFocusBorder
import com.example.ui.theme.ReceiverRowFocusStart
import com.example.ui.theme.ReceiverTextSecondary
import com.example.util.UiSoundEffects
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun BottomInfoBar(
  visible: Boolean,
  channel: Channel?,
  epg: ChannelEpg?,
  telemetry: StreamTelemetry,
  isPlaying: Boolean,
  isFavorite: Boolean,
  hasMultipleQualities: Boolean,
  epgTimeZoneMode: EpgTimeZoneMode = EpgTimeZoneMode.MOROCCO,
  activeRecording: ActiveRecordingState? = null,
  playingRecording: RecordingItem? = null,
  playbackProgress: PlaybackProgressState = PlaybackProgressState(),
  actionFocusRequesters: List<FocusRequester>,
  onTogglePlayPause: () -> Unit,
  onSeekBy: (Long) -> Unit = {},
  onJumpToLive: () -> Unit = {},
  onOpenChannels: () -> Unit,
  onOpenQuality: () -> Unit,
  onOpenAudio: () -> Unit,
  onOpenSubtitles: () -> Unit,
  onOpenStreamInfo: () -> Unit,
  onToggleFavorite: () -> Unit,
  onOpenEpg: () -> Unit,
  onToggleRecord: () -> Unit = {},
  onOpenSettings: () -> Unit,
  onHideBottomBar: () -> Unit = {},
  onUserInteraction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  var nowMillis by remember(channel?.id) { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(visible, channel?.id) {
    if (visible) {
      nowMillis = System.currentTimeMillis()
      while (true) {
        delay(15_000L)
        nowMillis = System.currentTimeMillis()
      }
    }
  }

  AnimatedVisibility(
    visible = visible && channel != null && playingRecording == null,
    enter = fadeIn(tween(110)) + slideInVertically(tween(110)) { it / 3 },
    exit = fadeOut(tween(90)) + slideOutVertically(tween(90)) { it / 3 },
    modifier = modifier.fillMaxWidth(),
  ) {
    if (channel != null && playingRecording == null) {
      val liveEpg = remember(epg, nowMillis) { epg?.atTime(nowMillis) }
      val currentProgram = liveEpg?.current
      val nextProgram = liveEpg?.next
      val hasDvrTimeshift =
        playbackProgress.isSeekable && playbackProgress.durationMs > 60_000L

      val headerTitle = channel.displayName(language)
      val currentTitle =
        currentProgram?.title
          ?: channel.programTitle.ifBlank { strings.defaultCurrentProgram }
      val nextTitle = nextProgram?.title ?: strings.defaultNextProgram
      val startLabel =
        if (hasDvrTimeshift && playbackProgress.isTimeshifted) {
          "-${formatRecordingDuration(playbackProgress.liveOffsetMs)}"
        } else {
          currentProgram?.let { EpgTimeFormatter.formatTime(it.startMillis, epgTimeZoneMode) } ?: "--:--"
        }
      val endLabel =
        if (hasDvrTimeshift && playbackProgress.isTimeshifted) {
          strings.liveBadge
        } else {
          currentProgram?.let { EpgTimeFormatter.formatTime(it.endMillis, epgTimeZoneMode) } ?: "--:--"
        }
      val nextStartLabel = nextProgram?.let { EpgTimeFormatter.formatTime(it.startMillis, epgTimeZoneMode) } ?: ""
      val progress =
        if (hasDvrTimeshift && playbackProgress.isTimeshifted && playbackProgress.durationMs > 0L) {
          (playbackProgress.positionMs.toFloat() / playbackProgress.durationMs.toFloat()).coerceIn(0.03f, 1f)
        } else {
          (currentProgram?.progressFraction(nowMillis) ?: 0.5f).coerceIn(0.03f, 1f)
        }
      val currentClock = EpgTimeFormatter.formatTime(nowMillis, epgTimeZoneMode)
      val seekBarFocusRequester = remember { FocusRequester() }
      val timeshiftWindowLabel =
        remember(playbackProgress.dvrWindowMs, language) {
          if (hasDvrTimeshift) {
            MubasherPlayerManager.formatTimeshiftDurationLabel(playbackProgress.dvrWindowMs, language)
          } else {
            ""
          }
        }

      val tokens = LocalAppThemeTokens.current
      if (tokens.isRichCustomTheme) {
        RichThemedBottomInfoBar(
          payload =
            RichInfoBarPayload(
              channel = channel,
              headerTitle = headerTitle,
              currentTitle = currentTitle,
              nextTitle = nextTitle,
              startLabel = startLabel,
              endLabel = endLabel,
              nextStartLabel = nextStartLabel,
              progress = progress,
              currentClock = currentClock,
              hasDvrTimeshift = hasDvrTimeshift,
              timeshiftWindowLabel = timeshiftWindowLabel,
              playbackProgress = playbackProgress,
              telemetry = telemetry,
              isPlaying = isPlaying,
              isFavorite = isFavorite,
              hasMultipleQualities = hasMultipleQualities,
              activeRecording = activeRecording,
              seekBarFocusRequester = seekBarFocusRequester,
              actionFocusRequesters = actionFocusRequesters,
              onTogglePlayPause = onTogglePlayPause,
              onSeekBy = onSeekBy,
              onJumpToLive = onJumpToLive,
              onOpenChannels = onOpenChannels,
              onOpenQuality = onOpenQuality,
              onOpenAudio = onOpenAudio,
              onOpenSubtitles = onOpenSubtitles,
              onOpenStreamInfo = onOpenStreamInfo,
              onToggleFavorite = onToggleFavorite,
              onOpenEpg = onOpenEpg,
              onToggleRecord = onToggleRecord,
              onOpenSettings = onOpenSettings,
              onHideBottomBar = onHideBottomBar,
              onUserInteraction = onUserInteraction,
            )
        )
        return@AnimatedVisibility
      }

      BoxWithConstraints(
        modifier =
          Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
              horizontal = if (visible) 12.dp else 16.dp,
              vertical = 10.dp,
            ),
        contentAlignment = Alignment.BottomCenter,
      ) {
        val isCompact = maxWidth < 600.dp
        val barWidthFraction = if (isCompact) 0.98f else 0.72f
        val isReceiverTheme = LocalAppThemeMode.current == AppThemeMode.RECEIVER
        val richTheme = tokens.isRichCustomTheme
        val barShape = if (richTheme) tokens.infoBarShape else RoundedCornerShape(18.dp)

        val barBackgroundModifier =
          when {
            richTheme ->
              Modifier
                .background(tokens.infoBarBrush)
                .border(
                  width = if (tokens.showGlowBorder) 1.5.dp else 1.dp,
                  color = if (tokens.showGlowBorder) tokens.borderSelected else tokens.borderDefault,
                  shape = barShape,
                )
            isReceiverTheme ->
              Modifier
                .background(Brush.verticalGradient(listOf(ReceiverPanelTop, ReceiverPanelBottom)))
                .border(1.5.dp, ReceiverBorderBlue, RoundedCornerShape(18.dp))
            else ->
              Modifier
                .background(BroadcastSurfaceGlass)
                .border(1.dp, BroadcastBorder, RoundedCornerShape(18.dp))
          }

        Column(
          modifier =
            Modifier
              .fillMaxWidth(barWidthFraction)
              .widthIn(min = 280.dp, max = 660.dp)
              .clip(barShape)
              .then(barBackgroundModifier)
              .padding(
                horizontal = if (isCompact) 11.dp else 14.dp,
                vertical = if (isCompact) 9.dp else 11.dp,
              )
              .testTag("bottom_info_bar"),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (richTheme && tokens.showAccentHairline) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(2.5.dp)
                  .clip(CircleShape)
                  .background(tokens.accentHairlineBrush),
            )
          }
          // 1. Prominent Larger Channel Logo + Name + Program + Clock
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 10.dp else 14.dp),
          ) {
            when {
              richTheme ->
                ChannelLogoBadge(
                  logoUrl = channel?.logoUrl.orEmpty(),
                  channelName = headerTitle,
                  width = if (isCompact) 62.dp else 82.dp,
                  height = if (isCompact) 44.dp else 56.dp,
                  cornerRadius = tokens.logoCornerRadius,
                  innerPadding = if (tokens.logoTransparentBg) 1.dp else 3.dp,
                  isCircular = false,
                  isHighlighted = true,
                  borderColorOverride = tokens.accentPrimary.copy(alpha = 0.72f),
                  transparentBackground = tokens.logoTransparentBg,
                  shapeOverride = tokens.logoShape,
                )
              isReceiverTheme ->
                ChannelLogoBadge(
                  logoUrl = channel?.logoUrl.orEmpty(),
                  channelName = headerTitle,
                  width = if (isCompact) 68.dp else 92.dp,
                  height = if (isCompact) 46.dp else 60.dp,
                  cornerRadius = 6.dp,
                  innerPadding = 0.dp,
                  isCircular = false,
                  isHighlighted = true,
                  transparentBackground = true,
                )
              else ->
                ChannelLogoBadge(
                  logoUrl = channel?.logoUrl.orEmpty(),
                  channelName = headerTitle,
                  size = if (isCompact) 52.dp else 70.dp,
                  isCircular = false,
                  isHighlighted = true,
                )
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
              ) {
                val numBadgeShape = if (richTheme) tokens.pillShape else RoundedCornerShape(6.dp)
                Box(
                  modifier =
                    Modifier
                      .clip(numBadgeShape)
                      .background(
                        when {
                          playingRecording != null -> Brush.horizontalGradient(listOf(BroadcastAmber, BroadcastAmber))
                          richTheme -> tokens.numberBadgeBrush
                          isReceiverTheme -> Brush.horizontalGradient(listOf(ReceiverHeaderStart, ReceiverHeaderEnd))
                          else -> Brush.horizontalGradient(listOf(Color.White, Color.White))
                        }
                      )
                      .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                  Text(
                    text =
                      if (channel != null && playingRecording == null) {
                        when {
                          isReceiverTheme -> channel.number.coerceAtLeast(1).toString().padStart(4, '0')
                          richTheme -> channel.number.coerceAtLeast(1).toString().padStart(3, '0')
                          else -> channel.number.toString().padStart(2, '0')
                        }
                      } else {
                        "REC"
                      },
                    style = MaterialTheme.typography.labelMedium,
                    color =
                      when {
                        playingRecording != null -> Color(0xFF090A0D)
                        richTheme -> tokens.numberBadgeTextColor
                        isReceiverTheme -> Color.White
                        else -> Color(0xFF090A0D)
                      },
                    fontWeight = FontWeight.ExtraBold,
                  )
                }

                val titleStyle =
                  if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge
                Text(
                  text = headerTitle,
                  style =
                    if (richTheme) titleStyle.copy(fontSize = titleStyle.fontSize * tokens.fontScaleMultiplier)
                    else titleStyle,
                  color = if (richTheme) tokens.textPrimary else BroadcastTextPrimary,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                )

                val statusPillShape = if (richTheme) tokens.pillShape else RoundedCornerShape(50)
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier =
                    Modifier
                      .clip(statusPillShape)
                      .background(if (richTheme) tokens.cardElevated else BroadcastSurfaceElevated)
                      .border(
                        1.dp,
                        when {
                          playbackProgress.isTimeshifted && richTheme -> tokens.timeshiftColor
                          playbackProgress.isTimeshifted -> BroadcastAmber
                          richTheme -> tokens.accentPrimary.copy(alpha = 0.6f)
                          else -> BroadcastBorder
                        },
                        statusPillShape,
                      )
                      .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                          when {
                            playbackProgress.isTimeshifted && richTheme -> tokens.timeshiftColor
                            playbackProgress.isTimeshifted -> BroadcastAmber
                            richTheme -> tokens.liveDotColor
                            else -> BroadcastLiveDot
                          }
                        )
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text =
                      if (playbackProgress.isTimeshifted) {
                        "-${formatRecordingDuration(playbackProgress.liveOffsetMs)}"
                      } else {
                        strings.liveBadge
                      },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                  )
                }

                if (hasDvrTimeshift) {
                  val tsColor = if (richTheme) tokens.timeshiftColor else BroadcastEmerald
                  Box(
                    modifier =
                      Modifier
                        .clip(statusPillShape)
                        .background(tsColor.copy(alpha = 0.2f))
                        .border(1.dp, tsColor.copy(alpha = 0.7f), statusPillShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                  ) {
                    Text(
                      text = strings.timeshiftDynamicBadge(timeshiftWindowLabel),
                      style = MaterialTheme.typography.labelSmall,
                      color = tsColor,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }

                if (activeRecording != null) {
                  val recSec = activeRecording.elapsedSeconds.coerceAtLeast(0L)
                  val recTimer = String.format(Locale.US, "%02d:%02d", recSec / 60L, recSec % 60L)
                  val recDot = if (richTheme) tokens.liveDotColor else BroadcastLiveDot
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                      Modifier
                        .clip(statusPillShape)
                        .background(recDot.copy(alpha = 0.22f))
                        .border(1.dp, recDot, statusPillShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier
                          .size(6.dp)
                          .clip(CircleShape)
                          .background(recDot)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "REC $recTimer",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }

              // Current Program
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Text(
                  text = "${strings.nowLabel}:",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (richTheme) tokens.accentPrimary else Color.White,
                  fontWeight = FontWeight.Bold,
                )
                val bodyStyle = MaterialTheme.typography.bodyMedium
                Text(
                  text = currentTitle,
                  style =
                    if (richTheme) bodyStyle.copy(fontSize = bodyStyle.fontSize * tokens.fontScaleMultiplier)
                    else bodyStyle,
                  color = if (richTheme) tokens.textPrimary else BroadcastTextPrimary,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
              }

              // Next Program
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Text(
                  text = "${strings.nextLabel}:",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (richTheme) tokens.textSecondary else BroadcastTextSecondary,
                  fontWeight = FontWeight.Bold,
                )
                val nextStyle = MaterialTheme.typography.labelMedium
                Text(
                  text = if (nextStartLabel.isNotEmpty()) "$nextStartLabel  $nextTitle" else nextTitle,
                  style =
                    if (richTheme) nextStyle.copy(fontSize = nextStyle.fontSize * tokens.fontScaleMultiplier)
                    else nextStyle,
                  color = if (richTheme) tokens.textSecondary else BroadcastTextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
              }
            }

            Column(
              horizontalAlignment = Alignment.End,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = currentClock,
                style = MaterialTheme.typography.titleMedium,
                color = if (richTheme) tokens.textPrimary else BroadcastTextPrimary,
                fontWeight = FontWeight.Bold,
              )
              Box(
                modifier =
                  Modifier
                    .clip(if (richTheme) tokens.pillShape else RoundedCornerShape(6.dp))
                    .background(if (richTheme) tokens.cardElevated else BroadcastSurfaceElevated)
                    .border(
                      1.dp,
                      if (richTheme) tokens.borderDefault else BroadcastBorder,
                      if (richTheme) tokens.pillShape else RoundedCornerShape(6.dp),
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
              ) {
                Text(
                  text =
                    if (playingRecording != null) {
                      playingRecording.qualityLabel.ifBlank { telemetry.resolutionLabel }
                    } else {
                      telemetry.resolutionLabel
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = if (richTheme) tokens.accentSecondary else Color.White,
                  fontWeight = if (richTheme) FontWeight.Bold else FontWeight.Normal,
                )
              }
            }
          }

          // 2. Crisp Progress / Remote Timeshift Seekbar
          BottomInfoBarSeekbar(
            startLabel = startLabel,
            endLabel = endLabel,
            progress = progress,
            hasDvrTimeshift = hasDvrTimeshift,
            isTimeshifted = playbackProgress.isTimeshifted,
            seekBarFocusRequester = seekBarFocusRequester,
            downFocusRequester = actionFocusRequesters.getOrNull(0),
            onSeekBy = onSeekBy,
            onHideBottomBar = onHideBottomBar,
            onUserInteraction = onUserInteraction,
          )

          // 3. Compact Quick Action Pills (with Quality Selector + Record + Settings)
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
            val pillUpRequester = if (hasDvrTimeshift) seekBarFocusRequester else null
            BottomActionPill(
              testTag = "play_pause_button",
              iconPainter =
                if (isPlaying) painterResource(R.drawable.ic_pause)
                else rememberVectorPainter(Icons.Rounded.PlayArrow),
              label = if (isPlaying) strings.actionPause else strings.actionPlay,
              isHighlighted = !isPlaying,
              focusRequester = actionFocusRequesters.getOrNull(0),
              upFocusRequester = pillUpRequester,
              onClick = {
                onUserInteraction()
                onTogglePlayPause()
              },
              onFocused = onUserInteraction,
            )

            if (hasDvrTimeshift) {
              BottomActionPill(
                testTag = "timeshift_rewind_button",
                iconPainter = painterResource(R.drawable.ic_fast_rewind),
                label = strings.timeshiftRewind30s,
                focusRequester = null,
                upFocusRequester = pillUpRequester,
                onClick = {
                  onUserInteraction()
                  onSeekBy(-30_000L)
                },
                onFocused = onUserInteraction,
              )
              BottomActionPill(
                testTag = "timeshift_forward_button",
                iconPainter = painterResource(R.drawable.ic_fast_forward),
                label = strings.timeshiftForward30s,
                focusRequester = null,
                upFocusRequester = pillUpRequester,
                onClick = {
                  onUserInteraction()
                  onSeekBy(30_000L)
                },
                onFocused = onUserInteraction,
              )
              if (playbackProgress.isTimeshifted) {
                BottomActionPill(
                  testTag = "timeshift_go_live_button",
                  iconPainter = rememberVectorPainter(Icons.Rounded.PlayArrow),
                  label = strings.timeshiftGoLive,
                  isHighlighted = true,
                  highlightTint = BroadcastAmber,
                  focusRequester = null,
                  upFocusRequester = pillUpRequester,
                  onClick = {
                    onUserInteraction()
                    onJumpToLive()
                  },
                  onFocused = onUserInteraction,
                )
              }
            }

            BottomActionPill(
              testTag = "open_channels_button",
              iconPainter = painterResource(R.drawable.ic_playlist_play),
              label = strings.actionChannels,
              focusRequester = actionFocusRequesters.getOrNull(1),
              upFocusRequester = pillUpRequester,
              onClick = {
                onUserInteraction()
                onOpenChannels()
              },
              onFocused = onUserInteraction,
            )

            BottomActionPill(
              testTag = "video_quality_button",
              iconPainter = painterResource(R.drawable.ic_high_quality),
              label = strings.actionQuality,
              isHighlighted = hasMultipleQualities,
              focusRequester = actionFocusRequesters.getOrNull(2),
              upFocusRequester = pillUpRequester,
              onClick = {
                onUserInteraction()
                onOpenQuality()
              },
              onFocused = onUserInteraction,
            )

            BottomActionPill(
              testTag = "audio_track_button",
              iconPainter = painterResource(R.drawable.ic_audiotrack),
              label = strings.actionAudio,
              focusRequester = actionFocusRequesters.getOrNull(3),
              upFocusRequester = pillUpRequester,
              onClick = {
                onUserInteraction()
                onOpenAudio()
              },
              onFocused = onUserInteraction,
            )

            BottomActionPill(
              testTag = "subtitles_track_button",
              iconPainter = painterResource(R.drawable.ic_subtitles),
              label = strings.actionSubtitles,
              focusRequester = actionFocusRequesters.getOrNull(4),
              upFocusRequester = pillUpRequester,
              onClick = {
                onUserInteraction()
                onOpenSubtitles()
              },
              onFocused = onUserInteraction,
            )

            BottomActionPill(
              testTag = "stream_info_button",
              iconPainter = rememberVectorPainter(Icons.Rounded.Info),
              label = strings.actionInfo,
              focusRequester = actionFocusRequesters.getOrNull(5),
              upFocusRequester = pillUpRequester,
              onClick = {
                onUserInteraction()
                onOpenStreamInfo()
              },
              onFocused = onUserInteraction,
            )

            BottomActionPill(
              testTag = "favorite_channel_button",
              iconPainter =
                if (isFavorite) rememberVectorPainter(Icons.Rounded.Star)
                else painterResource(R.drawable.ic_star_outline),
              label = strings.actionFavorite,
              isHighlighted = isFavorite,
              highlightTint = BroadcastAmber,
              focusRequester = actionFocusRequesters.getOrNull(6),
              upFocusRequester = pillUpRequester,
              onClick = {
                onUserInteraction()
                onToggleFavorite()
              },
              onFocused = onUserInteraction,
            )

            BottomActionPill(
              testTag = "open_epg_button",
              iconPainter = painterResource(R.drawable.ic_calendar),
              label = strings.actionEpg,
              focusRequester = actionFocusRequesters.getOrNull(7),
              upFocusRequester = pillUpRequester,
              onClick = {
                onUserInteraction()
                onOpenEpg()
              },
              onFocused = onUserInteraction,
            )

            val isRecordingActive = activeRecording != null
            val recLabel =
              if (isRecordingActive) {
                val sec = activeRecording!!.elapsedSeconds.coerceAtLeast(0L)
                val timer = String.format(Locale.US, "%02d:%02d", sec / 60L, sec % 60L)
                "${strings.actionStopRecord} $timer"
              } else {
                strings.actionRecord
              }

            BottomRecordActionPill(
              testTag = "record_stream_button",
              label = recLabel,
              isRecording = isRecordingActive,
              focusRequester = actionFocusRequesters.getOrNull(8),
              upFocusRequester = pillUpRequester,
              onClick = {
                onUserInteraction()
                onToggleRecord()
              },
              onFocused = onUserInteraction,
            )

            BottomActionPill(
              testTag = "open_settings_button",
              iconPainter = rememberVectorPainter(Icons.Rounded.Settings),
              label = strings.actionSettings,
              focusRequester = actionFocusRequesters.getOrNull(9),
              upFocusRequester = pillUpRequester,
              onClick = {
                onUserInteraction()
                onOpenSettings()
              },
              onFocused = onUserInteraction,
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun BottomInfoBarSeekbar(
  startLabel: String,
  endLabel: String,
  progress: Float,
  hasDvrTimeshift: Boolean,
  isTimeshifted: Boolean,
  seekBarFocusRequester: FocusRequester,
  downFocusRequester: FocusRequester?,
  onSeekBy: (Long) -> Unit,
  onHideBottomBar: () -> Unit,
  onUserInteraction: () -> Unit,
) {
  val tokens = LocalAppThemeTokens.current
  val richTheme = tokens.isRichCustomTheme
  var isSeekBarFocused by remember { mutableStateOf(false) }

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .then(
          if (hasDvrTimeshift) {
            val seekFocusShape = if (richTheme) tokens.pillShape else RoundedCornerShape(10.dp)
            Modifier
              .clip(seekFocusShape)
              .background(
                when {
                  isSeekBarFocused && richTheme -> tokens.cardSelected
                  isSeekBarFocused -> Color.White.copy(alpha = 0.14f)
                  else -> Color.Transparent
                }
              )
              .border(
                width = if (isSeekBarFocused) 1.5.dp else 0.dp,
                color =
                  when {
                    isSeekBarFocused && richTheme -> tokens.accentPrimary
                    isSeekBarFocused -> BroadcastAmber
                    else -> Color.Transparent
                  },
                shape = seekFocusShape,
              )
              .padding(horizontal = 8.dp, vertical = 6.dp)
              .focusRequester(seekBarFocusRequester)
              .focusProperties {
                downFocusRequester?.let { down = it }
              }
              .onFocusChanged {
                if (it.isFocused && !isSeekBarFocused) {
                  UiSoundEffects.playFocusTick()
                }
                isSeekBarFocused = it.isFocused
                if (it.isFocused) onUserInteraction()
              }
              .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                  when (event.key) {
                    Key.DirectionLeft -> {
                      onUserInteraction()
                      onSeekBy(-30_000L)
                      true
                    }
                    Key.DirectionRight -> {
                      onUserInteraction()
                      onSeekBy(30_000L)
                      true
                    }
                    Key.DirectionUp -> {
                      onHideBottomBar()
                      true
                    }
                    Key.DirectionDown -> {
                      runCatching { downFocusRequester?.requestFocus() }
                      true
                    }
                    else -> false
                  }
                } else {
                  false
                }
              }
              .focusable()
              .testTag("timeshift_seekbar")
          } else {
            Modifier
          }
        ),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = startLabel,
      style = MaterialTheme.typography.labelSmall,
      color =
        when {
          isSeekBarFocused && richTheme -> tokens.accentPrimary
          isSeekBarFocused -> BroadcastAmber
          richTheme -> tokens.textSecondary
          else -> BroadcastTextSecondary
        },
      fontWeight = if (isSeekBarFocused) FontWeight.Bold else FontWeight.Normal,
    )

    BoxWithConstraints(
      modifier = Modifier.weight(1f).height(if (hasDvrTimeshift) 14.dp else 4.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      val trackHeight = if (isSeekBarFocused) 6.dp else if (richTheme) 5.dp else 4.dp
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(trackHeight)
            .clip(RoundedCornerShape(50))
            .background(if (richTheme) tokens.progressTrackColor else BroadcastBorder),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth(progress)
              .height(trackHeight)
              .clip(RoundedCornerShape(50))
              .background(
                when {
                  richTheme -> tokens.progressFillBrush
                  isSeekBarFocused || isTimeshifted ->
                    Brush.horizontalGradient(listOf(BroadcastAmber, BroadcastAmber))
                  else -> Brush.horizontalGradient(listOf(Color.White, Color.White))
                }
              ),
        )
      }
      if (hasDvrTimeshift) {
        val thumbSize = if (isSeekBarFocused) 13.dp else 9.dp
        val offsetDp = (maxWidth - thumbSize).coerceAtLeast(0.dp) * progress
        Box(
          modifier =
            Modifier
              .padding(start = offsetDp)
              .size(thumbSize)
              .clip(CircleShape)
              .background(
                when {
                  richTheme -> tokens.progressThumbColor
                  isSeekBarFocused -> BroadcastAmber
                  else -> Color.White
                }
              )
              .border(1.5.dp, Color(0xFF090A0D), CircleShape),
        )
      }
    }

    Text(
      text = endLabel,
      style = MaterialTheme.typography.labelSmall,
      color =
        when {
          isSeekBarFocused -> Color.White
          richTheme -> tokens.textSecondary
          else -> BroadcastTextSecondary
        },
      fontWeight = if (isSeekBarFocused) FontWeight.Bold else FontWeight.Normal,
    )
  }
}

@Composable
internal fun BottomRecordActionPill(
  testTag: String,
  label: String,
  isRecording: Boolean,
  focusRequester: FocusRequester?,
  upFocusRequester: FocusRequester? = null,
  compactIconOnly: Boolean = false,
  onClick: () -> Unit,
  onFocused: () -> Unit,
) {
  val isReceiverTheme = LocalAppThemeMode.current == AppThemeMode.RECEIVER
  val tokens = LocalAppThemeTokens.current
  val richTheme = tokens.isRichCustomTheme
  var isFocused by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue =
      when {
        richTheme && isFocused -> tokens.focusScale
        isReceiverTheme && isFocused -> 1.045f
        else -> 1f
      },
    animationSpec = tween(durationMillis = 120),
    label = "bottom_record_scale",
  )

  val recDotColor = if (richTheme) tokens.liveDotColor else BroadcastLiveDot
  Surface(
    onClick = onClick,
    shape = if (richTheme) tokens.pillShape else RoundedCornerShape(10.dp),
    color =
      when {
        richTheme && isFocused -> tokens.cardFocused
        isReceiverTheme && isFocused -> ReceiverRowFocusStart
        isFocused -> Color.White
        isRecording -> recDotColor.copy(alpha = 0.24f)
        richTheme -> tokens.cardElevated
        isReceiverTheme -> ReceiverBadgeBg
        else -> BroadcastSurfaceElevated
      },
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color =
          when {
            richTheme && isFocused -> Color.White
            isReceiverTheme && isFocused -> ReceiverRowFocusBorder
            isFocused -> Color.White
            isRecording -> recDotColor
            richTheme -> tokens.borderDefault
            isReceiverTheme -> ReceiverBorderBlue
            else -> BroadcastBorder
          },
      ),
    modifier =
      Modifier
        .heightIn(min = 48.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .then(if (upFocusRequester != null) Modifier.focusProperties { up = upFocusRequester } else Modifier)
        .onFocusChanged {
          if (it.isFocused && !isFocused) {
            UiSoundEffects.playFocusTick()
          }
          isFocused = it.isFocused
          if (it.isFocused) onFocused()
        }
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(10.dp)
            .clip(if (isRecording) RoundedCornerShape(2.dp) else CircleShape)
            .background(
              when {
                isFocused && richTheme -> if (isRecording) tokens.cardFocusedInk else recDotColor
                isFocused && isReceiverTheme -> ReceiverHighlightInk
                isFocused && !isRecording -> BroadcastLiveDot
                isFocused -> Color(0xFF090A0D)
                else -> recDotColor
              }
            ),
      )
      if (!compactIconOnly || isFocused || isRecording) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color =
            when {
              isFocused && richTheme -> tokens.cardFocusedInk
              isFocused && isReceiverTheme -> ReceiverHighlightInk
              isFocused && !isReceiverTheme -> Color(0xFF090A0D)
              else -> Color.White
            },
          fontWeight = if (isFocused || isRecording) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
internal fun BottomActionPill(
  testTag: String,
  iconPainter: Painter,
  label: String,
  isHighlighted: Boolean = false,
  highlightTint: Color = Color.White,
  focusRequester: FocusRequester?,
  upFocusRequester: FocusRequester? = null,
  compactIconOnly: Boolean = false,
  onClick: () -> Unit,
  onFocused: () -> Unit,
) {
  val isReceiverTheme = LocalAppThemeMode.current == AppThemeMode.RECEIVER
  val tokens = LocalAppThemeTokens.current
  val richTheme = tokens.isRichCustomTheme
  var isFocused by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue =
      when {
        richTheme && isFocused -> tokens.focusScale
        isReceiverTheme && isFocused -> 1.045f
        else -> 1f
      },
    animationSpec = tween(durationMillis = 120),
    label = "bottom_pill_scale",
  )

  val resolvedHighlight =
    if (richTheme && highlightTint == Color.White) tokens.accentPrimary else highlightTint

  Surface(
    onClick = onClick,
    shape = if (richTheme) tokens.pillShape else RoundedCornerShape(10.dp),
    color =
      when {
        richTheme && isFocused -> tokens.cardFocused
        isReceiverTheme && isFocused -> ReceiverRowFocusStart
        isFocused -> Color.White
        richTheme && isHighlighted -> tokens.cardSelected
        isReceiverTheme && isHighlighted -> ReceiverHeaderStart
        isHighlighted -> BroadcastCardFocused
        richTheme -> tokens.cardElevated
        isReceiverTheme -> ReceiverRowBg
        else -> BroadcastSurfaceElevated
      },
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color =
          when {
            richTheme && isFocused -> Color.White
            isReceiverTheme && isFocused -> ReceiverRowFocusBorder
            isFocused -> Color.White
            richTheme && isHighlighted -> resolvedHighlight.copy(alpha = 0.8f)
            isHighlighted -> highlightTint.copy(alpha = 0.6f)
            richTheme -> tokens.borderDefault
            isReceiverTheme -> ReceiverBorderBlue
            else -> BroadcastBorder
          },
      ),
    modifier =
      Modifier
        .heightIn(min = 48.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .then(if (upFocusRequester != null) Modifier.focusProperties { up = upFocusRequester } else Modifier)
        .onFocusChanged {
          if (it.isFocused && !isFocused) {
            UiSoundEffects.playFocusTick()
          }
          isFocused = it.isFocused
          if (it.isFocused) onFocused()
        }
        .testTag(testTag),
  ) {
    Row(
      modifier =
        Modifier.padding(
          horizontal = if (compactIconOnly && !isFocused) 12.dp else 10.dp,
          vertical = 8.dp,
        ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        painter = iconPainter,
        contentDescription = label,
        tint =
          when {
            isFocused && richTheme -> tokens.cardFocusedInk
            isFocused && isReceiverTheme -> ReceiverHighlightInk
            isFocused && !isReceiverTheme -> Color(0xFF090A0D)
            isHighlighted -> resolvedHighlight
            else -> Color.White
          },
        modifier = Modifier.size(16.dp),
      )
      if (!compactIconOnly || isFocused) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color =
            when {
              isFocused && richTheme -> tokens.cardFocusedInk
              isFocused && isReceiverTheme -> ReceiverHighlightInk
              isFocused && !isReceiverTheme -> Color(0xFF090A0D)
              else -> Color.White
            },
          fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
        )
      }
    }
  }
}

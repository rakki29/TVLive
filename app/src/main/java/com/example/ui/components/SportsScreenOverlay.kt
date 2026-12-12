package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.AppThemeMode
import com.example.model.EpgTimeFormatter
import com.example.model.EpgTimeZoneMode
import com.example.model.MatchBroadcastMatch
import com.example.model.MatchStatus
import com.example.model.SportsDateTab
import com.example.model.SportsLeague
import com.example.model.SportsMatch
import com.example.model.SportsUiState
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastBorder
import com.example.ui.theme.BroadcastEmerald
import com.example.ui.theme.BroadcastLiveDot
import com.example.ui.theme.BroadcastSurface
import com.example.ui.theme.BroadcastSurfaceElevated
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.LocalAppThemeMode
import com.example.ui.theme.LocalAppThemeTokens
import com.example.ui.theme.ReceiverBorderBlue
import com.example.ui.theme.ReceiverPanelBottom
import com.example.ui.theme.ReceiverPanelTop
import com.example.ui.theme.ReceiverRowBg
import com.example.ui.theme.ReceiverRowFocusBorder
import com.example.ui.theme.ReceiverRowFocusStart

@Composable
fun SportsScreenOverlay(
  sportsState: SportsUiState,
  epgTimeZoneMode: EpgTimeZoneMode,
  onSelectDateTab: (SportsDateTab) -> Unit,
  onSelectLeague: (SportsLeague) -> Unit,
  onRefreshFlashScore: () -> Unit,
  onRefreshEpg: () -> Unit,
  onSelectMatch: (SportsMatch) -> Unit,
  onDismissMatchDialog: () -> Unit,
  onWatchChannel: (MatchBroadcastMatch, Boolean) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = sportsState.isVisible,
    enter = fadeIn(),
    exit = fadeOut(),
    modifier = modifier.fillMaxSize(),
  ) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val tokens = LocalAppThemeTokens.current
    val isReceiverTheme = LocalAppThemeMode.current == AppThemeMode.RECEIVER
    val richTheme = tokens.isRichCustomTheme
    val closeFocusRequester = remember { FocusRequester() }

    BackHandler(enabled = sportsState.isVisible) {
      if (sportsState.selectedMatch != null) {
        onDismissMatchDialog()
      } else {
        onClose()
      }
    }

    LaunchedEffect(sportsState.isVisible) {
      if (sportsState.isVisible) {
        runCatching { closeFocusRequester.requestFocus() }
      }
    }

    val displayedMatches =
      remember(sportsState.matches, sportsState.selectedLeague) {
        val base =
          if (sportsState.selectedLeague == SportsLeague.ALL) {
            sportsState.matches
          } else {
            sportsState.matches.filter { it.league == sportsState.selectedLeague }
          }
        base.sortedWith(
          compareBy<SportsMatch> {
            when (it.status) {
              MatchStatus.LIVE -> 0
              MatchStatus.SCHEDULED -> 1
              MatchStatus.FINISHED -> 2
              MatchStatus.POSTPONED -> 3
            }
          }.thenBy { it.kickoffMillis }
        )
      }

    val overlayModifier =
      when {
        richTheme ->
          Modifier.background(Brush.verticalGradient(listOf(tokens.panelTopColor, tokens.panelBottomColor)))
        isReceiverTheme -> Modifier.background(Brush.verticalGradient(listOf(ReceiverPanelTop, ReceiverPanelBottom)))
        else -> Modifier.background(BroadcastSurface.copy(alpha = 0.96f))
      }

    BoxWithConstraints(
      modifier =
        Modifier
          .fillMaxSize()
          .then(overlayModifier)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .testTag("sports_screen_overlay"),
    ) {
      val isCompact = maxWidth < 680.dp

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(horizontal = if (isCompact) 12.dp else 22.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header bar
        Row(
          modifier = Modifier.fillMaxWidth().focusGroup(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  when {
                    richTheme -> tokens.accentPrimary.copy(alpha = 0.18f)
                    isReceiverTheme -> ReceiverRowBg
                    else -> BroadcastEmerald.copy(alpha = 0.18f)
                  }
                )
                .border(
                  1.dp,
                  if (richTheme) tokens.accentPrimary else BroadcastEmerald,
                  RoundedCornerShape(12.dp),
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_sports_soccer),
              contentDescription = strings.actionSports,
              tint = if (richTheme) tokens.accentPrimary else BroadcastEmerald,
              modifier = Modifier.size(22.dp),
            )
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = strings.sportsScreenTitle,
              style = if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
              color = if (richTheme) tokens.textPrimary else BroadcastTextPrimary,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val syncText =
              when {
                sportsState.isLoading -> strings.sportsSyncingLabel
                sportsState.lastSyncedMillis > 0L ->
                  strings.sportsLastSyncedLabel(
                    EpgTimeFormatter.formatTime(sportsState.lastSyncedMillis, epgTimeZoneMode)
                  )
                else -> strings.sportsScreenSubtitle
              }
            Text(
              text = syncText,
              style = MaterialTheme.typography.labelMedium,
              color = if (richTheme) tokens.textSecondary else BroadcastTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          if (!isCompact) {
            SportsHeaderActionChip(
              label = strings.sportsRefreshButton,
              isLoading = sportsState.isLoading,
              onClick = onRefreshFlashScore,
              testTag = "sports_sync_button",
            )
            SportsHeaderActionChip(
              label = strings.sportsSyncEpgButton,
              isLoading = sportsState.isRefreshingEpg,
              onClick = onRefreshEpg,
              testTag = "sports_sync_epg_button",
            )
          }

          SportsCloseButton(
            contentDescription = strings.actionClose,
            focusRequester = closeFocusRequester,
            onClick = onClose,
          )
        }

        if (isCompact) {
          Row(
            modifier = Modifier.fillMaxWidth().focusGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SportsHeaderActionChip(
              label = strings.sportsRefreshButton,
              isLoading = sportsState.isLoading,
              onClick = onRefreshFlashScore,
              testTag = "sports_sync_button",
              modifier = Modifier.weight(1f),
            )
            SportsHeaderActionChip(
              label = strings.sportsSyncEpgButton,
              isLoading = sportsState.isRefreshingEpg,
              onClick = onRefreshEpg,
              testTag = "sports_sync_epg_button",
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Day Tabs + 5 Leagues Filter Row
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .focusGroup()
              .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SportsDateTab.entries.forEach { tab ->
            val selected = sportsState.selectedDateTab == tab
            val label =
              when (tab) {
                SportsDateTab.YESTERDAY -> strings.sportsYesterday
                SportsDateTab.TODAY -> strings.sportsToday
                SportsDateTab.TOMORROW -> strings.sportsTomorrow
              }
            SportsFilterChip(
              label = label,
              selected = selected,
              accentHighlight = true,
              onClick = { onSelectDateTab(tab) },
              testTag = "sports_date_${tab.dayOffset}",
            )
          }
        }

        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .focusGroup()
              .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SportsLeague.entries.forEach { league ->
            val selected = sportsState.selectedLeague == league
            SportsFilterChip(
              label = leagueDisplayName(league, strings),
              selected = selected,
              accentHighlight = false,
              onClick = { onSelectLeague(league) },
              testTag = "sports_league_${league.id}",
            )
          }
        }

        // Match list
        if (sportsState.isLoading && displayedMatches.isEmpty()) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularProgressIndicator(
                color = if (richTheme) tokens.accentPrimary else BroadcastEmerald,
              )
              Text(
                text = strings.sportsSyncingLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = if (richTheme) tokens.textPrimary else BroadcastTextPrimary,
              )
            }
          }
        } else if (displayedMatches.isEmpty()) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.padding(24.dp),
            ) {
              Text(
                text = sportsState.errorMessage ?: strings.sportsNoMatchesHint,
                style = MaterialTheme.typography.bodyLarge,
                color = if (richTheme) tokens.textSecondary else BroadcastTextSecondary,
              )
              SportsHeaderActionChip(
                label = strings.sportsRefreshButton,
                isLoading = sportsState.isLoading,
                onClick = onRefreshFlashScore,
                testTag = "sports_retry_sync_button",
              )
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize().weight(1f),
            contentPadding = PaddingValues(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(displayedMatches, key = { it.id }) { match ->
              val channelBadge = sportsState.matchChannelBadgeByMatchId[match.id]
              SportsMatchCard(
                match = match,
                leagueLabel = leagueDisplayName(match.league, strings),
                epgTimeZoneMode = epgTimeZoneMode,
                epgChannelBadge = channelBadge,
                strings = strings,
                onClick = { onSelectMatch(match) },
              )
            }
          }
        }
      }

      // Broadcast Channels (EPG) Selection Dialog
      val selectedMatch = sportsState.selectedMatch
      if (selectedMatch != null) {
        SportsMatchBroadcastDialog(
          match = selectedMatch,
          broadcasts = sportsState.selectedMatchBroadcasts,
          epgTimeZoneMode = epgTimeZoneMode,
          strings = strings,
          language = language,
          onWatchChannel = onWatchChannel,
          onDismiss = onDismissMatchDialog,
        )
      }
    }
  }
}

@Composable
private fun SportsMatchCard(
  match: SportsMatch,
  leagueLabel: String,
  epgTimeZoneMode: EpgTimeZoneMode,
  epgChannelBadge: String?,
  strings: AppStrings,
  onClick: () -> Unit,
) {
  val tokens = LocalAppThemeTokens.current
  val richTheme = tokens.isRichCustomTheme
  val isReceiverTheme = LocalAppThemeMode.current == AppThemeMode.RECEIVER
  var isFocused by remember { mutableStateOf(false) }

  val isLive = match.status == MatchStatus.LIVE
  val cardShape = if (richTheme) tokens.cardShape else RoundedCornerShape(14.dp)
  val bg =
    when {
      isFocused && richTheme -> tokens.cardFocused
      isFocused && isReceiverTheme -> ReceiverRowFocusStart
      isFocused -> Color(0xFF1F2737)
      richTheme -> tokens.cardSurface
      isReceiverTheme -> ReceiverRowBg
      else -> BroadcastSurfaceElevated
    }
  val borderColor =
    when {
      isFocused && richTheme -> Color.White
      isFocused && isReceiverTheme -> ReceiverRowFocusBorder
      isFocused -> Color.White
      isLive -> BroadcastLiveDot.copy(alpha = 0.7f)
      richTheme -> tokens.borderDefault
      isReceiverTheme -> ReceiverBorderBlue
      else -> BroadcastBorder
    }

  val primaryTextColor =
    if (isFocused && richTheme) tokens.cardFocusedInk
    else if (richTheme) tokens.textPrimary
    else BroadcastTextPrimary
  val secondaryTextColor =
    if (isFocused && richTheme) tokens.cardFocusedInk.copy(alpha = 0.78f)
    else if (richTheme) tokens.textSecondary
    else BroadcastTextSecondary

  Surface(
    onClick = onClick,
    shape = cardShape,
    color = bg,
    border = BorderStroke(if (isFocused) 2.dp else 1.dp, borderColor),
    modifier =
      Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .onFocusChanged { isFocused = it.isFocused }
        .testTag("sports_match_card_${match.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = leagueLabel,
          style = MaterialTheme.typography.labelMedium,
          color =
            when {
              isFocused && richTheme -> tokens.cardFocusedInk
              richTheme -> tokens.accentPrimary
              else -> BroadcastAmber
            },
          fontWeight = FontWeight.Bold,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        if (!epgChannelBadge.isNullOrBlank()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier =
              Modifier
                .clip(RoundedCornerShape(50))
                .background(BroadcastEmerald.copy(alpha = 0.18f))
                .border(1.dp, BroadcastEmerald.copy(alpha = 0.7f), RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 2.dp),
          ) {
            Text(
              text = epgChannelBadge,
              style = MaterialTheme.typography.labelSmall,
              color = BroadcastEmerald,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }

        val statusLabel =
          when (match.status) {
            MatchStatus.LIVE -> "${strings.sportsStatusLive} ${match.minuteOrStatusText}".trim()
            MatchStatus.FINISHED -> strings.sportsStatusFinished
            MatchStatus.POSTPONED -> strings.sportsStatusPostponed
            MatchStatus.SCHEDULED ->
              if (match.kickoffMillis > 0L) EpgTimeFormatter.formatTime(match.kickoffMillis, epgTimeZoneMode)
              else match.minuteOrStatusText.ifBlank { strings.sportsStatusScheduled }
          }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          modifier =
            Modifier
              .clip(RoundedCornerShape(50))
              .background(
                when {
                  isLive -> BroadcastLiveDot.copy(alpha = 0.22f)
                  match.status == MatchStatus.FINISHED -> Color.White.copy(alpha = 0.12f)
                  else -> BroadcastAmber.copy(alpha = 0.18f)
                }
              )
              .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          if (isLive) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(BroadcastLiveDot))
          }
          Text(
            text = statusLabel,
            style = MaterialTheme.typography.labelSmall,
            color =
              when {
                isLive -> BroadcastLiveDot
                match.status == MatchStatus.FINISHED -> primaryTextColor
                else -> BroadcastAmber
              },
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = match.homeTeam,
          style = MaterialTheme.typography.titleMedium,
          color = primaryTextColor,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )

        val scoreText =
          if (match.homeScore != null && match.awayScore != null) {
            "${match.homeScore}  -  ${match.awayScore}"
          } else if (match.kickoffMillis > 0L) {
            EpgTimeFormatter.formatTime(match.kickoffMillis, epgTimeZoneMode)
          } else {
            "vs"
          }

        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(Color.Black.copy(alpha = 0.35f))
              .border(1.dp, borderColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
              .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
          Text(
            text = scoreText,
            style = MaterialTheme.typography.titleSmall,
            color = if (isLive) BroadcastLiveDot else primaryTextColor,
            fontWeight = FontWeight.ExtraBold,
          )
        }

        Text(
          text = match.awayTeam,
          style = MaterialTheme.typography.titleMedium,
          color = primaryTextColor,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
      }

      if (match.roundLabel.isNotBlank()) {
        Text(
          text = match.roundLabel,
          style = MaterialTheme.typography.labelSmall,
          color = secondaryTextColor,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun SportsMatchBroadcastDialog(
  match: SportsMatch,
  broadcasts: List<MatchBroadcastMatch>,
  epgTimeZoneMode: EpgTimeZoneMode,
  strings: AppStrings,
  language: AppLanguage,
  onWatchChannel: (MatchBroadcastMatch, Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val tokens = LocalAppThemeTokens.current
  val richTheme = tokens.isRichCustomTheme
  val hasExactEpg = remember(broadcasts) { broadcasts.any { it.isExactEpgMatch } }
  val closeDialogFocus = remember { FocusRequester() }

  LaunchedEffect(match.id) {
    runCatching { closeDialogFocus.requestFocus() }
  }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.72f))
        .padding(16.dp)
        .testTag("sports_broadcast_dialog"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(if (richTheme) tokens.cardElevated else BroadcastSurface)
          .border(1.5.dp, if (richTheme) tokens.borderSelected else BroadcastBorder, RoundedCornerShape(18.dp))
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = strings.sportsBroadcastsTitle,
            style = MaterialTheme.typography.labelMedium,
            color = if (richTheme) tokens.accentPrimary else BroadcastEmerald,
            fontWeight = FontWeight.Bold,
          )
          val scoreSuffix =
            if (match.homeScore != null && match.awayScore != null) {
              " (${match.homeScore}-${match.awayScore})"
            } else {
              ""
            }
          Text(
            text = "${match.homeTeam} vs ${match.awayTeam}$scoreSuffix",
            style = MaterialTheme.typography.titleMedium,
            color = if (richTheme) tokens.textPrimary else BroadcastTextPrimary,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        SportsCloseButton(
          contentDescription = strings.actionClose,
          focusRequester = closeDialogFocus,
          onClick = onDismiss,
        )
      }

      if (!hasExactEpg) {
        Text(
          text = strings.sportsNoExactEpgHint,
          style = MaterialTheme.typography.labelMedium,
          color = BroadcastAmber,
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(BroadcastAmber.copy(alpha = 0.14f))
              .padding(10.dp),
        )
      }

      LazyColumn(
        modifier = Modifier.fillMaxWidth().height(340.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(broadcasts, key = { "${it.channel.id}_${it.program?.startMillis ?: 0L}" }) { item ->
          SportsBroadcastRow(
            item = item,
            epgTimeZoneMode = epgTimeZoneMode,
            strings = strings,
            language = language,
            onWatchLive = { onWatchChannel(item, false) },
            onWatchTimeshift = { onWatchChannel(item, true) },
          )
        }
      }
    }
  }
}

@Composable
private fun SportsBroadcastRow(
  item: MatchBroadcastMatch,
  epgTimeZoneMode: EpgTimeZoneMode,
  strings: AppStrings,
  language: AppLanguage,
  onWatchLive: () -> Unit,
  onWatchTimeshift: () -> Unit,
) {
  val tokens = LocalAppThemeTokens.current
  val richTheme = tokens.isRichCustomTheme

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(if (richTheme) tokens.cardSurface else BroadcastSurfaceElevated)
        .border(
          1.dp,
          if (item.isExactEpgMatch) BroadcastEmerald.copy(alpha = 0.7f) else BroadcastBorder,
          RoundedCornerShape(12.dp),
        )
        .padding(10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    ChannelLogoBadge(
      logoUrl = item.channel.logoUrl,
      channelName = item.channel.displayName(language),
      width = 58.dp,
      height = 40.dp,
      cornerRadius = 8.dp,
      innerPadding = 2.dp,
      isCircular = false,
      isHighlighted = item.isExactEpgMatch,
      transparentBackground = true,
    )

    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = item.channel.displayName(language),
          style = MaterialTheme.typography.titleSmall,
          color = if (richTheme) tokens.textPrimary else BroadcastTextPrimary,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false),
        )
        Text(
          text = if (item.isExactEpgMatch) strings.sportsExactEpgBadge else strings.sportsSuggestedChannelBadge,
          style = MaterialTheme.typography.labelSmall,
          color = if (item.isExactEpgMatch) BroadcastEmerald else BroadcastAmber,
          fontWeight = FontWeight.Bold,
        )
      }

      val prog = item.program
      val progSummary =
        if (prog != null) {
          val s = EpgTimeFormatter.formatTime(prog.startMillis, epgTimeZoneMode)
          val e = EpgTimeFormatter.formatTime(prog.endMillis, epgTimeZoneMode)
          val nowTag = if (item.isCurrentlyAiring) "${strings.sportsOnAirNow} • " else ""
          "$nowTag$s–$e  ${prog.title}"
        } else {
          strings.epgNoSchedule
        }
      Text(
        text = progSummary,
        style = MaterialTheme.typography.labelMedium,
        color = if (richTheme) tokens.textSecondary else BroadcastTextSecondary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Column(
      horizontalAlignment = Alignment.End,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      SportsPlayChip(
        label = strings.sportsWatchChannel,
        highlighted = true,
        onClick = onWatchLive,
        testTag = "sports_watch_channel_${item.channel.id}",
      )
      if (item.isTimeshiftAvailable) {
        SportsPlayChip(
          label = strings.sportsWatchTimeshift,
          highlighted = false,
          onClick = onWatchTimeshift,
          testTag = "sports_timeshift_channel_${item.channel.id}",
        )
      }
    }
  }
}

@Composable
private fun SportsPlayChip(
  label: String,
  highlighted: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(8.dp),
    color =
      when {
        isFocused -> Color.White
        highlighted -> BroadcastEmerald.copy(alpha = 0.24f)
        else -> BroadcastAmber.copy(alpha = 0.20f)
      },
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color =
          when {
            isFocused -> Color.White
            highlighted -> BroadcastEmerald
            else -> BroadcastAmber
          },
      ),
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .onFocusChanged { isFocused = it.isFocused }
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.PlayArrow,
        contentDescription = label,
        tint = if (isFocused) Color(0xFF090A0D) else if (highlighted) BroadcastEmerald else BroadcastAmber,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = if (isFocused) Color(0xFF090A0D) else Color.White,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
private fun SportsFilterChip(
  label: String,
  selected: Boolean,
  accentHighlight: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val tokens = LocalAppThemeTokens.current
  val richTheme = tokens.isRichCustomTheme
  var isFocused by remember { mutableStateOf(false) }
  val activeTint =
    when {
      richTheme -> tokens.accentPrimary
      accentHighlight -> BroadcastAmber
      else -> BroadcastEmerald
    }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    color =
      when {
        isFocused -> Color.White
        selected -> activeTint.copy(alpha = 0.24f)
        else -> BroadcastSurfaceElevated
      },
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color =
          when {
            isFocused -> Color.White
            selected -> activeTint
            else -> BroadcastBorder
          },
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
      color =
        when {
          isFocused -> Color(0xFF090A0D)
          selected -> Color.White
          else -> BroadcastTextSecondary
        },
      fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
      maxLines = 1,
    )
  }
}

@Composable
private fun SportsHeaderActionChip(
  label: String,
  isLoading: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = if (isFocused) Color.White else BroadcastSurfaceElevated,
    border = BorderStroke(if (isFocused) 2.dp else 1.dp, if (isFocused) Color.White else BroadcastBorder),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .onFocusChanged { isFocused = it.isFocused }
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (isLoading) {
        CircularProgressIndicator(
          modifier = Modifier.size(15.dp),
          strokeWidth = 2.dp,
          color = if (isFocused) Color(0xFF090A0D) else BroadcastEmerald,
        )
      } else {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = label,
          tint = if (isFocused) Color(0xFF090A0D) else Color.White,
          modifier = Modifier.size(16.dp),
        )
      }
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (isFocused) Color(0xFF090A0D) else Color.White,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SportsCloseButton(
  contentDescription: String,
  focusRequester: FocusRequester,
  onClick: () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = if (isFocused) Color.White else BroadcastSurfaceElevated,
    border = BorderStroke(if (isFocused) 2.dp else 1.dp, if (isFocused) Color.White else BroadcastBorder),
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .focusRequester(focusRequester)
        .onFocusChanged { isFocused = it.isFocused }
        .testTag("sports_close_button"),
  ) {
    Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
      Icon(
        imageVector = Icons.Rounded.Close,
        contentDescription = contentDescription,
        tint = if (isFocused) Color(0xFF090A0D) else Color.White,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

private fun leagueDisplayName(league: SportsLeague, strings: AppStrings): String =
  when (league) {
    SportsLeague.ALL -> strings.sportsAllLeagues
    SportsLeague.PREMIER_LEAGUE -> strings.sportsPremierLeague
    SportsLeague.LIGUE_1 -> strings.sportsLigue1
    SportsLeague.BUNDESLIGA -> strings.sportsBundesliga
    SportsLeague.SERIE_A -> strings.sportsSerieA
    SportsLeague.EREDIVISIE -> strings.sportsEredivisie
    SportsLeague.BOTOLA_PRO -> strings.sportsBotolaPro
  }

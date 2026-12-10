package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.config.AppConstants
import com.example.data.PlaylistRepository
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.Channel
import com.example.model.EpgProgram
import com.example.model.EpgTimeFormatter
import com.example.model.RecordingItem
import com.example.ui.CategoryKeys
import com.example.ui.MubasherUiState
import com.example.ui.OsdFocusTarget
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LocalAppThemeTokens
import com.example.ui.theme.ThemeChannelListLayout
import com.example.util.UiSoundEffects
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun RichThemedChannelBrowser(
  displayedChannels: List<Channel>,
  state: MubasherUiState,
  listState: LazyListState,
  activeChannelFocusRequester: FocusRequester,
  programTitleProvider: (Channel) -> String,
  timeshiftProgramsProvider: (Channel) -> List<EpgProgram>,
  onSelectChannelId: (String) -> Unit,
  onPlayTimeshiftProgram: (Channel, EpgProgram) -> Unit,
  onPlayRecording: (RecordingItem) -> Unit,
  onDeleteRecording: (String) -> Unit,
  onSecondDpadLeft: () -> Unit,
  onCloseSidebar: () -> Unit,
  onSelectCategory: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onUserInteraction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAppThemeTokens.current
  when (tokens.channelListLayout) {
    ThemeChannelListLayout.CINEMA_THEATER ->
      CinemaTheaterChannelList(
        displayedChannels = displayedChannels,
        state = state,
        listState = listState,
        activeChannelFocusRequester = activeChannelFocusRequester,
        programTitleProvider = programTitleProvider,
        timeshiftProgramsProvider = timeshiftProgramsProvider,
        onSelectChannelId = onSelectChannelId,
        onPlayTimeshiftProgram = onPlayTimeshiftProgram,
        onPlayRecording = onPlayRecording,
        onDeleteRecording = onDeleteRecording,
        onSecondDpadLeft = onSecondDpadLeft,
        onCloseSidebar = onCloseSidebar,
        onSelectCategory = onSelectCategory,
        onOpenSettings = onOpenSettings,
        onUserInteraction = onUserInteraction,
        modifier = modifier,
      )
    ThemeChannelListLayout.NEON_CYBER_GRID ->
      NeonCyberGridChannelList(
        displayedChannels = displayedChannels,
        state = state,
        activeChannelFocusRequester = activeChannelFocusRequester,
        programTitleProvider = programTitleProvider,
        timeshiftProgramsProvider = timeshiftProgramsProvider,
        onSelectChannelId = onSelectChannelId,
        onPlayTimeshiftProgram = onPlayTimeshiftProgram,
        onPlayRecording = onPlayRecording,
        onDeleteRecording = onDeleteRecording,
        onSecondDpadLeft = onSecondDpadLeft,
        onCloseSidebar = onCloseSidebar,
        onSelectCategory = onSelectCategory,
        onOpenSettings = onOpenSettings,
        onUserInteraction = onUserInteraction,
        modifier = modifier,
      )
    ThemeChannelListLayout.AURORA_CAROUSEL_DOCK ->
      AuroraCarouselChannelDock(
        displayedChannels = displayedChannels,
        state = state,
        listState = listState,
        activeChannelFocusRequester = activeChannelFocusRequester,
        programTitleProvider = programTitleProvider,
        timeshiftProgramsProvider = timeshiftProgramsProvider,
        onSelectChannelId = onSelectChannelId,
        onPlayTimeshiftProgram = onPlayTimeshiftProgram,
        onPlayRecording = onPlayRecording,
        onDeleteRecording = onDeleteRecording,
        onSecondDpadLeft = onSecondDpadLeft,
        onCloseSidebar = onCloseSidebar,
        onSelectCategory = onSelectCategory,
        onOpenSettings = onOpenSettings,
        onUserInteraction = onUserInteraction,
        modifier = modifier,
      )
    else -> Unit
  }
}

private data class ChannelEpgPreview(
  val title: String,
  val timeRange: String,
  val progress: Float,
)

private fun resolveChannelEpgPreview(
  channel: Channel,
  state: MubasherUiState,
  fallbackTitle: String,
): ChannelEpgPreview {
  val nowMillis = System.currentTimeMillis()
  val live = PlaylistRepository.findEpgForChannel(channel, state.epgMap)?.atTime(nowMillis)?.current
  val progress = live?.progressFraction(nowMillis) ?: 0.35f
  val range =
    if (live != null && live.startMillis > 0L && live.endMillis > live.startMillis) {
      EpgTimeFormatter.formatTimeRange(live.startMillis, live.endMillis, state.epgTimeZoneMode)
    } else {
      ""
    }
  return ChannelEpgPreview(
    title = live?.title?.ifBlank { fallbackTitle } ?: fallbackTitle,
    timeRange = range,
    progress = progress,
  )
}

/**
 * 1. TiviMate Split Theater (`CINEMA_THEATER`):
 * Wide translucent theater column with horizontal fade into video, top inline category filter pills,
 * a Hero Now-Playing EPG Spotlight Card, and tall rows featuring spring slide-out (translationX)
 * focus transitions + inline per-row EPG progress bars.
 */
@Composable
private fun CinemaTheaterChannelList(
  displayedChannels: List<Channel>,
  state: MubasherUiState,
  listState: LazyListState,
  activeChannelFocusRequester: FocusRequester,
  programTitleProvider: (Channel) -> String,
  timeshiftProgramsProvider: (Channel) -> List<EpgProgram>,
  onSelectChannelId: (String) -> Unit,
  onPlayTimeshiftProgram: (Channel, EpgProgram) -> Unit,
  onPlayRecording: (RecordingItem) -> Unit,
  onDeleteRecording: (String) -> Unit,
  onSecondDpadLeft: () -> Unit,
  onCloseSidebar: () -> Unit,
  onSelectCategory: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onUserInteraction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val tokens = LocalAppThemeTokens.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var timeshiftPickerChannel by remember { mutableStateOf<Channel?>(null) }
  var timeshiftReturnChannelId by remember { mutableStateOf<String?>(null) }
  var prevTimeshiftPickerChannel by remember { mutableStateOf<Channel?>(null) }
  var focusedChannelIndex by remember { mutableStateOf<Int?>(null) }
  val rowFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }
  val firstFocusRequester = remember { FocusRequester() }
  val lastFocusRequester = remember { FocusRequester() }

  LaunchedEffect(state.selectedCategory, state.isPlaylistDrawerVisible) {
    timeshiftPickerChannel = null
  }
  LaunchedEffect(state.selectedCategory, displayedChannels.size) {
    focusedChannelIndex = null
  }
  LaunchedEffect(timeshiftPickerChannel, state.isSidebarVisible, state.isPlaylistDrawerVisible) {
    val wasOpen = prevTimeshiftPickerChannel != null
    prevTimeshiftPickerChannel = timeshiftPickerChannel
    if (wasOpen &&
      timeshiftPickerChannel == null &&
      state.isSidebarVisible &&
      !state.isPlaylistDrawerVisible
    ) {
      withFrameNanos { }
      delay(16L)
      val target =
        timeshiftReturnChannelId?.let { rowFocusRequesters[it] } ?: activeChannelFocusRequester
      runCatching { target.requestFocus() }
    }
  }

  BackHandler(enabled = timeshiftPickerChannel != null) {
    onUserInteraction()
    timeshiftPickerChannel = null
  }

  val activeId = state.currentChannel?.id
  val activeChannelIndex =
    remember(displayedChannels, activeId) {
      displayedChannels.indexOfFirst { it.id == activeId }.takeIf { it >= 0 }
    }
  val hasActiveInList = activeChannelIndex != null
  val spotlightChannel =
    displayedChannels.getOrNull(focusedChannelIndex ?: activeChannelIndex ?: 0)

  Column(
    modifier =
      modifier
        .fillMaxHeight()
        .background(tokens.sidebarBrush)
        .border(
          width = if (tokens.showGlowBorder) 1.5.dp else 1.dp,
          color = tokens.borderSelected,
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(start = 14.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
        .focusGroup()
        .testTag("channel_sidebar_panel"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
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

    // Inline Theater Header + Drawer / Settings / Close
    RichSidebarUtilityHeader(
      categoryTitle = categoryLabel(state.selectedCategory, strings),
      channelCount = displayedChannels.size,
      tokens = tokens,
      onOpenDrawer = {
        onUserInteraction()
        onSecondDpadLeft()
      },
      onOpenSettings = {
        onUserInteraction()
        onOpenSettings()
      },
      onCloseSidebar = onCloseSidebar,
    )

    // Inline Category Strip (TiviMate style quick switch without leaving list)
    RichQuickCategoryStrip(
      state = state,
      tokens = tokens,
      onSelectCategory = { cat ->
        onUserInteraction()
        onSelectCategory(cat)
      },
    )

    // Hero Now-Playing EPG Spotlight Card
    if (spotlightChannel != null &&
      state.selectedCategory != CategoryKeys.RECORDINGS &&
      timeshiftPickerChannel == null
    ) {
      val fallbackTitle = programTitleProvider(spotlightChannel)
      val epgPreview = resolveChannelEpgPreview(spotlightChannel, state, fallbackTitle)
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(tokens.cardShape)
            .background(tokens.cardElevated)
            .border(1.dp, tokens.borderSelected, tokens.cardShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ChannelLogoBadge(
          logoUrl = spotlightChannel.logoUrl,
          channelName = spotlightChannel.displayName(language),
          width = 58.dp,
          height = 42.dp,
          cornerRadius = tokens.logoCornerRadius,
          shapeOverride = tokens.logoShape,
          isCircular = false,
          isHighlighted = true,
          borderColorOverride = tokens.accentPrimary,
          transparentBackground = tokens.logoTransparentBg,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = spotlightChannel.displayName(language),
              color = tokens.textPrimary,
              fontWeight = FontWeight.ExtraBold,
              fontSize = (14.5f * tokens.fontScaleMultiplier).sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (epgPreview.timeRange.isNotBlank()) {
              Text(
                text = epgPreview.timeRange,
                color = tokens.accentPrimary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
              )
            }
          }
          Text(
            text = epgPreview.title,
            color = tokens.accentSecondary,
            fontSize = (12f * tokens.fontScaleMultiplier).sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          LinearProgressIndicator(
            progress = { epgPreview.progress },
            color = tokens.accentPrimary,
            trackColor = tokens.progressTrackColor,
            modifier =
              Modifier
                .fillMaxWidth()
                .height(3.5.dp)
                .clip(CircleShape),
          )
        }
      }
    }

    if (state.selectedCategory == CategoryKeys.RECORDINGS) {
      RecordingsSidebarContent(
        state = state,
        activeChannelFocusRequester = activeChannelFocusRequester,
        onPlayRecording = onPlayRecording,
        onDeleteRecording = onDeleteRecording,
        onSelectCategory = onSelectCategory,
        onSecondDpadLeft = onSecondDpadLeft,
        onCloseSidebar = onCloseSidebar,
        onUserInteraction = onUserInteraction,
        modifier = Modifier.fillMaxWidth().weight(1f),
      )
      return@Column
    }

    val pickerChannel = timeshiftPickerChannel
    if (pickerChannel != null) {
      TimeshiftProgramsPickerContent(
        channel = pickerChannel,
        programs = timeshiftProgramsProvider(pickerChannel),
        state = state,
        onBack = {
          onUserInteraction()
          timeshiftPickerChannel = null
        },
        onPlayProgram = { prog ->
          onUserInteraction()
          timeshiftPickerChannel = null
          onPlayTimeshiftProgram(pickerChannel, prog)
        },
        onUserInteraction = onUserInteraction,
        modifier = Modifier.fillMaxWidth().weight(1f),
      )
      return@Column
    }

    if (displayedChannels.isEmpty()) {
      RichEmptyCategoryState(
        categoryTitle = categoryLabel(state.selectedCategory, strings),
        activeChannelFocusRequester = activeChannelFocusRequester,
        onSelectAll = {
          onUserInteraction()
          onSelectCategory(CategoryKeys.ALL)
        },
        onOpenDrawer = {
          onUserInteraction()
          onSecondDpadLeft()
        },
        onCloseSidebar = onCloseSidebar,
        tokens = tokens,
        modifier = Modifier.fillMaxWidth().weight(1f),
      )
    } else {
      @OptIn(ExperimentalFoundationApi::class)
      CompositionLocalProvider(LocalBringIntoViewSpec provides EdgeOnlyBringIntoViewSpec) {
        LazyColumn(
          state = listState,
          contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
          itemsIndexed(
            items = displayedChannels,
            key = { _, ch -> ch.id },
            contentType = { _, _ -> "cinema_row" },
          ) { index, channel ->
            val isSelected = channel.id == activeId
            val isAnchor = if (hasActiveInList) isSelected else index == 0
            val isFirst = index == 0
            val isLast = index == displayedChannels.lastIndex
            val effectiveTimeshiftMs =
              if (isSelected &&
                state.playbackProgress.dvrWindowMs >= AppConstants.MIN_TIMESHIFT_WINDOW_MS
              ) {
                state.playbackProgress.dvrWindowMs
              } else {
                state.channelTimeshiftWindowsMs[channel.id] ?: 0L
              }
            val hasTimeshift = effectiveTimeshiftMs >= AppConstants.MIN_TIMESHIFT_WINDOW_MS
            val rowFocusRequester = remember(channel.id) {
              rowFocusRequesters.getOrPut(channel.id) { FocusRequester() }
            }
            val fallbackTitle = programTitleProvider(channel)
            val epgPreview = resolveChannelEpgPreview(channel, state, fallbackTitle)
            val openTimeshiftAction: (() -> Unit)? =
              if (hasTimeshift) {
                {
                  onUserInteraction()
                  timeshiftReturnChannelId = channel.id
                  timeshiftPickerChannel = channel
                }
              } else {
                null
              }

            CinemaTheaterRow(
              channel = channel,
              channelName = channel.displayName(language),
              epgPreview = epgPreview,
              isSelected = isSelected,
              hasTimeshift = hasTimeshift,
              timeshiftDesc =
                if (hasTimeshift) strings.sidebarTimeshiftOpenDesc(channel.displayName(language))
                else null,
              tokens = tokens,
              focusRequester = if (isAnchor) activeChannelFocusRequester else null,
              firstFocusRequester = if (isFirst) firstFocusRequester else null,
              lastFocusRequester = if (isLast) lastFocusRequester else null,
              rowFocusRequester = rowFocusRequester,
              onWrapUp =
                if (isFirst && displayedChannels.size > 1) {
                  {
                    scope.launch {
                      listState.scrollToItem(displayedChannels.lastIndex)
                      withFrameNanos { }
                      runCatching { lastFocusRequester.requestFocus() }
                    }
                  }
                } else {
                  null
                },
              onWrapDown =
                if (isLast && displayedChannels.size > 1) {
                  {
                    scope.launch {
                      listState.scrollToItem(0)
                      withFrameNanos { }
                      runCatching { firstFocusRequester.requestFocus() }
                    }
                  }
                } else {
                  null
                },
              onClick = {
                onUserInteraction()
                onSelectChannelId(channel.id)
              },
              onOpenTimeshift = openTimeshiftAction,
              onSecondLeft = {
                onUserInteraction()
                onSecondDpadLeft()
              },
              onCloseRight = openTimeshiftAction ?: onCloseSidebar,
              onFocused = {
                focusedChannelIndex = index
                UiSoundEffects.playFocusTick(context)
                onUserInteraction()
              },
              onFocusLost = {
                if (focusedChannelIndex == index) {
                  focusedChannelIndex = null
                }
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CinemaTheaterRow(
  channel: Channel,
  channelName: String,
  epgPreview: ChannelEpgPreview,
  isSelected: Boolean,
  hasTimeshift: Boolean,
  timeshiftDesc: String?,
  tokens: AppThemeTokens,
  focusRequester: FocusRequester?,
  firstFocusRequester: FocusRequester?,
  lastFocusRequester: FocusRequester?,
  rowFocusRequester: FocusRequester,
  onWrapUp: (() -> Unit)?,
  onWrapDown: (() -> Unit)?,
  onClick: () -> Unit,
  onOpenTimeshift: (() -> Unit)?,
  onSecondLeft: () -> Unit,
  onCloseRight: () -> Unit,
  onFocused: () -> Unit,
  onFocusLost: () -> Unit,
) {
  val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
  var isFocused by remember { mutableStateOf(false) }

  // Signature Cinema Transition: Spring forward horizontal slide-out toward video
  val slideX by animateDpAsState(
    targetValue = if (isFocused) 10.dp else 0.dp,
    animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
    label = "cinema_slide_x",
  )
  val scale by animateFloatAsState(
    targetValue = if (isFocused) tokens.focusScale else 1f,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
    label = "cinema_scale",
  )

  val containerColor =
    when {
      isFocused -> tokens.cardFocused
      isSelected -> tokens.cardSelected
      else -> tokens.cardSurface
    }
  val ink = if (isFocused) tokens.cardFocusedInk else tokens.textPrimary
  val subInk = if (isFocused) tokens.cardFocusedInk.copy(alpha = 0.80f) else tokens.textSecondary

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .zIndex(if (isFocused) 5f else if (isSelected) 2f else 0f)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
          translationX = if (isRtl) -slideX.toPx() else slideX.toPx()
        }
        .minimumInteractiveComponentSize()
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .then(if (firstFocusRequester != null) Modifier.focusRequester(firstFocusRequester) else Modifier)
        .then(if (lastFocusRequester != null) Modifier.focusRequester(lastFocusRequester) else Modifier)
        .focusRequester(rowFocusRequester)
        .onFocusChanged {
          isFocused = it.isFocused
          if (it.isFocused) onFocused() else onFocusLost()
        }
        .onPreviewKeyEvent { ev ->
          if (ev.type == KeyEventType.KeyDown) {
            when (ev.key) {
              Key.DirectionUp ->
                if (onWrapUp != null) {
                  onWrapUp()
                  true
                } else {
                  false
                }
              Key.DirectionDown ->
                if (onWrapDown != null) {
                  onWrapDown()
                  true
                } else {
                  false
                }
              Key.DirectionLeft -> {
                onSecondLeft()
                true
              }
              Key.DirectionRight -> {
                onCloseRight()
                true
              }
              else -> false
            }
          } else {
            false
          }
        }
        .onKeyEvent { ev ->
          if (ev.type == KeyEventType.KeyUp &&
            (ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter)
          ) {
            onClick()
            true
          } else {
            false
          }
        }
        .focusable()
        .clip(tokens.rowShape)
        .background(containerColor)
        .border(
          width = if (isFocused) 2.dp else 1.dp,
          color =
            when {
              isFocused -> tokens.borderFocused
              isSelected -> tokens.borderSelected
              else -> tokens.borderDefault
            },
          shape = tokens.rowShape,
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 8.dp)
        .testTag("sidebar_channel_${channel.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Vertical theater ribbon indicator
    Box(
      modifier =
        Modifier
          .size(width = 4.dp, height = 38.dp)
          .clip(CircleShape)
          .background(
            when {
              isFocused -> tokens.cardFocusedInk
              isSelected -> tokens.accentPrimary
              else -> Color.Transparent
            }
          ),
    )

    ChannelLogoBadge(
      logoUrl = channel.logoUrl,
      channelName = channelName,
      width = 52.dp,
      height = 38.dp,
      cornerRadius = tokens.logoCornerRadius,
      shapeOverride = tokens.logoShape,
      isCircular = false,
      isHighlighted = isFocused || isSelected,
      borderColorOverride = if (isFocused) tokens.cardFocusedInk else tokens.borderSelected,
      transparentBackground = tokens.logoTransparentBg,
    )

    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = channel.number.coerceAtLeast(1).toString().padStart(3, '0'),
          color = if (isFocused) tokens.cardFocusedInk.copy(alpha = 0.72f) else tokens.accentPrimary,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Black,
        )
        Text(
          text = channelName,
          color = ink,
          fontWeight = FontWeight.ExtraBold,
          fontSize = (15f * tokens.fontScaleMultiplier).sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
      }
      Text(
        text = epgPreview.title,
        color = subInk,
        fontSize = (11.5f * tokens.fontScaleMultiplier).sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      // Inline mini EPG progress bar on every Cinema Theater row
      LinearProgressIndicator(
        progress = { epgPreview.progress },
        color = if (isFocused) tokens.cardFocusedInk else tokens.accentPrimary,
        trackColor = if (isFocused) tokens.cardFocusedInk.copy(alpha = 0.20f) else tokens.progressTrackColor,
        modifier =
          Modifier
            .fillMaxWidth()
            .height(2.5.dp)
            .clip(CircleShape),
      )
    }

    if (hasTimeshift && onOpenTimeshift != null) {
      Box(
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .clip(tokens.pillShape)
            .focusProperties { canFocus = false }
            .clickable(onClick = onOpenTimeshift)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag("sidebar_timeshift_btn_${channel.id}"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          painter = painterResource(R.drawable.ic_schedule),
          contentDescription = timeshiftDesc,
          tint = if (isFocused) tokens.cardFocusedInk else tokens.timeshiftColor,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

/**
 * 2. Cyber Grid HUD (`NEON_CYBER_GRID`):
 * Wide 2-column chamfered tile matrix (`LazyVerticalGrid`) with top stream telemetry bar,
 * transparent channel badges, neon live hairline, and snappy spring Pop-Zoom (1.06x) transitions.
 */
@Composable
private fun NeonCyberGridChannelList(
  displayedChannels: List<Channel>,
  state: MubasherUiState,
  activeChannelFocusRequester: FocusRequester,
  programTitleProvider: (Channel) -> String,
  timeshiftProgramsProvider: (Channel) -> List<EpgProgram>,
  onSelectChannelId: (String) -> Unit,
  onPlayTimeshiftProgram: (Channel, EpgProgram) -> Unit,
  onPlayRecording: (RecordingItem) -> Unit,
  onDeleteRecording: (String) -> Unit,
  onSecondDpadLeft: () -> Unit,
  onCloseSidebar: () -> Unit,
  onSelectCategory: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onUserInteraction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val tokens = LocalAppThemeTokens.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val gridState = rememberLazyGridState()

  var timeshiftPickerChannel by remember { mutableStateOf<Channel?>(null) }
  var timeshiftReturnChannelId by remember { mutableStateOf<String?>(null) }
  var prevTimeshiftPickerChannel by remember { mutableStateOf<Channel?>(null) }
  val tileFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }

  LaunchedEffect(state.selectedCategory, state.isPlaylistDrawerVisible) {
    timeshiftPickerChannel = null
  }
  LaunchedEffect(timeshiftPickerChannel, state.isSidebarVisible, state.isPlaylistDrawerVisible) {
    val wasOpen = prevTimeshiftPickerChannel != null
    prevTimeshiftPickerChannel = timeshiftPickerChannel
    if (wasOpen &&
      timeshiftPickerChannel == null &&
      state.isSidebarVisible &&
      !state.isPlaylistDrawerVisible
    ) {
      withFrameNanos { }
      delay(16L)
      val target =
        timeshiftReturnChannelId?.let { tileFocusRequesters[it] } ?: activeChannelFocusRequester
      runCatching { target.requestFocus() }
    }
  }

  // Ensure grid scrolls cleanly to active channel when opened via DPAD_LEFT
  LaunchedEffect(state.focusRequestId) {
    if (state.focusRequestTarget == OsdFocusTarget.SIDEBAR_ACTIVE_CHANNEL &&
      state.isSidebarVisible &&
      displayedChannels.isNotEmpty()
    ) {
      val activeId = state.currentChannel?.id
      val idx = displayedChannels.indexOfFirst { it.id == activeId }.takeIf { it >= 0 } ?: 0
      gridState.scrollToItem((idx - 2).coerceAtLeast(0))
      withFrameNanos { }
      delay(24L)
      runCatching { activeChannelFocusRequester.requestFocus() }
    }
  }

  BackHandler(enabled = timeshiftPickerChannel != null) {
    onUserInteraction()
    timeshiftPickerChannel = null
  }

  BoxWithConstraints(modifier = modifier.fillMaxHeight()) {
    val columns = if (maxWidth < 430.dp) 1 else 2

    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .background(tokens.sidebarBrush)
          .border(
            width = if (tokens.showGlowBorder) 1.6.dp else 1.dp,
            color = tokens.borderSelected,
          )
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 12.dp, vertical = 12.dp)
          .focusGroup()
          .testTag("channel_sidebar_panel"),
      verticalArrangement = Arrangement.spacedBy(8.dp),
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

      // Cyber Telemetry HUD Header
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(tokens.rowShape)
            .background(tokens.cardElevated)
            .border(1.dp, tokens.accentPrimary.copy(alpha = 0.55f), tokens.rowShape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          onClick = {
            onUserInteraction()
            onSecondDpadLeft()
          },
          shape = tokens.pillShape,
          color = tokens.cardSurface,
          border = BorderStroke(1.dp, tokens.borderSelected),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("mobile_open_drawer_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Menu,
              contentDescription = strings.categoriesHeader,
              tint = tokens.accentPrimary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = categoryLabel(state.selectedCategory, strings),
              color = tokens.textPrimary,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Live Stream Telemetry Pill
        Row(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .background(tokens.cardSurface)
              .border(1.dp, tokens.accentSecondary.copy(alpha = 0.6f), tokens.pillShape)
              .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(tokens.liveDotColor),
          )
          Text(
            text = "${displayedChannels.size} CH • ${state.telemetry.resolutionLabel}",
            color = tokens.accentSecondary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
          )
        }

        Surface(
          onClick = {
            onUserInteraction()
            onOpenSettings()
          },
          shape = tokens.pillShape,
          color = tokens.cardSurface,
          border = BorderStroke(1.dp, tokens.borderDefault),
          modifier = Modifier.minimumInteractiveComponentSize().size(38.dp).testTag("sidebar_settings_button"),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
              imageVector = Icons.Rounded.Settings,
              contentDescription = strings.actionSettings,
              tint = tokens.textPrimary,
              modifier = Modifier.size(17.dp),
            )
          }
        }

        Surface(
          onClick = onCloseSidebar,
          shape = tokens.pillShape,
          color = tokens.cardSurface,
          border = BorderStroke(1.dp, tokens.borderDefault),
          modifier = Modifier.minimumInteractiveComponentSize().size(38.dp).testTag("sidebar_close_button"),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.actionClose,
              tint = tokens.textPrimary,
              modifier = Modifier.size(17.dp),
            )
          }
        }
      }

      if (state.selectedCategory == CategoryKeys.RECORDINGS) {
        RecordingsSidebarContent(
          state = state,
          activeChannelFocusRequester = activeChannelFocusRequester,
          onPlayRecording = onPlayRecording,
          onDeleteRecording = onDeleteRecording,
          onSelectCategory = onSelectCategory,
          onSecondDpadLeft = onSecondDpadLeft,
          onCloseSidebar = onCloseSidebar,
          onUserInteraction = onUserInteraction,
          modifier = Modifier.fillMaxWidth().weight(1f),
        )
        return@Column
      }

      val pickerChannel = timeshiftPickerChannel
      if (pickerChannel != null) {
        TimeshiftProgramsPickerContent(
          channel = pickerChannel,
          programs = timeshiftProgramsProvider(pickerChannel),
          state = state,
          onBack = {
            onUserInteraction()
            timeshiftPickerChannel = null
          },
          onPlayProgram = { prog ->
            onUserInteraction()
            timeshiftPickerChannel = null
            onPlayTimeshiftProgram(pickerChannel, prog)
          },
          onUserInteraction = onUserInteraction,
          modifier = Modifier.fillMaxWidth().weight(1f),
        )
        return@Column
      }

      if (displayedChannels.isEmpty()) {
        RichEmptyCategoryState(
          categoryTitle = categoryLabel(state.selectedCategory, strings),
          activeChannelFocusRequester = activeChannelFocusRequester,
          onSelectAll = {
            onUserInteraction()
            onSelectCategory(CategoryKeys.ALL)
          },
          onOpenDrawer = {
            onUserInteraction()
            onSecondDpadLeft()
          },
          onCloseSidebar = onCloseSidebar,
          tokens = tokens,
          modifier = Modifier.fillMaxWidth().weight(1f),
        )
      } else {
        val activeId = state.currentChannel?.id
        val hasActiveInList = displayedChannels.any { it.id == activeId }

        @OptIn(ExperimentalFoundationApi::class)
        CompositionLocalProvider(LocalBringIntoViewSpec provides EdgeOnlyBringIntoViewSpec) {
          LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            state = gridState,
            contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth().weight(1f),
          ) {
            itemsIndexed(
              items = displayedChannels,
              key = { _, ch -> ch.id },
              contentType = { _, _ -> "neon_grid_tile" },
            ) { index, channel ->
              val isSelected = channel.id == activeId
              val isAnchor = if (hasActiveInList) isSelected else index == 0
              val effectiveTimeshiftMs =
                if (isSelected &&
                  state.playbackProgress.dvrWindowMs >= AppConstants.MIN_TIMESHIFT_WINDOW_MS
                ) {
                  state.playbackProgress.dvrWindowMs
                } else {
                  state.channelTimeshiftWindowsMs[channel.id] ?: 0L
                }
              val hasTimeshift = effectiveTimeshiftMs >= AppConstants.MIN_TIMESHIFT_WINDOW_MS
              val tileRequester = remember(channel.id) {
                tileFocusRequesters.getOrPut(channel.id) { FocusRequester() }
              }
              val openTimeshiftAction: (() -> Unit)? =
                if (hasTimeshift) {
                  {
                    onUserInteraction()
                    timeshiftReturnChannelId = channel.id
                    timeshiftPickerChannel = channel
                  }
                } else {
                  null
                }
              val col = index % columns

              NeonGridTile(
                channel = channel,
                channelName = channel.displayName(language),
                programTitle = programTitleProvider(channel),
                isSelected = isSelected,
                hasTimeshift = hasTimeshift,
                timeshiftDesc =
                  if (hasTimeshift) strings.sidebarTimeshiftOpenDesc(channel.displayName(language))
                  else null,
                tokens = tokens,
                focusRequester = if (isAnchor) activeChannelFocusRequester else null,
                tileRequester = tileRequester,
                onStepLeft = {
                  if (col == 0) {
                    onUserInteraction()
                    onSecondDpadLeft()
                  } else {
                    val leftCh = displayedChannels[index - 1]
                    scope.launch {
                      runCatching { tileFocusRequesters[leftCh.id]?.requestFocus() }
                    }
                  }
                },
                onStepRight = {
                  if (col < columns - 1 && index + 1 < displayedChannels.size) {
                    val rightCh = displayedChannels[index + 1]
                    scope.launch {
                      runCatching { tileFocusRequesters[rightCh.id]?.requestFocus() }
                    }
                  } else if (openTimeshiftAction != null) {
                    openTimeshiftAction()
                  } else {
                    onCloseSidebar()
                  }
                },
                onStepUp =
                  if (index < columns && displayedChannels.size > columns) {
                    {
                      val targetIdx =
                        (((displayedChannels.lastIndex - col) / columns) * columns + col)
                          .coerceIn(0, displayedChannels.lastIndex)
                      val targetCh = displayedChannels[targetIdx]
                      scope.launch {
                        gridState.scrollToItem(targetIdx)
                        withFrameNanos { }
                        runCatching { tileFocusRequesters[targetCh.id]?.requestFocus() }
                      }
                    }
                  } else {
                    null
                  },
                onStepDown =
                  if (index + columns >= displayedChannels.size && displayedChannels.size > columns) {
                    {
                      val targetIdx = col.coerceIn(0, displayedChannels.lastIndex)
                      val targetCh = displayedChannels[targetIdx]
                      scope.launch {
                        gridState.scrollToItem(targetIdx)
                        withFrameNanos { }
                        runCatching { tileFocusRequesters[targetCh.id]?.requestFocus() }
                      }
                    }
                  } else {
                    null
                  },
                onClick = {
                  onUserInteraction()
                  onSelectChannelId(channel.id)
                },
                onOpenTimeshift = openTimeshiftAction,
                onFocused = {
                  UiSoundEffects.playFocusTick(context)
                  onUserInteraction()
                },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NeonGridTile(
  channel: Channel,
  channelName: String,
  programTitle: String,
  isSelected: Boolean,
  hasTimeshift: Boolean,
  timeshiftDesc: String?,
  tokens: AppThemeTokens,
  focusRequester: FocusRequester?,
  tileRequester: FocusRequester,
  onStepLeft: () -> Unit,
  onStepRight: () -> Unit,
  onStepUp: (() -> Unit)?,
  onStepDown: (() -> Unit)?,
  onClick: () -> Unit,
  onOpenTimeshift: (() -> Unit)?,
  onFocused: () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  // Signature Cyber Transition: Snappy Pop-Zoom + high-elevation neon border
  val popScale by animateFloatAsState(
    targetValue = if (isFocused) tokens.focusScale else 1f,
    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
    label = "neon_tile_pop",
  )

  val containerColor =
    when {
      isFocused -> tokens.cardFocused
      isSelected -> tokens.cardSelected
      else -> tokens.cardSurface
    }
  val titleInk = if (isFocused) tokens.cardFocusedInk else tokens.textPrimary
  val subInk = if (isFocused) tokens.cardFocusedInk.copy(alpha = 0.80f) else tokens.textSecondary

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(118.dp)
        .zIndex(if (isFocused) 6f else if (isSelected) 2f else 0f)
        .graphicsLayer {
          scaleX = popScale
          scaleY = popScale
        }
        .minimumInteractiveComponentSize()
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .focusRequester(tileRequester)
        .onFocusChanged {
          isFocused = it.isFocused
          if (it.isFocused) onFocused()
        }
        .onPreviewKeyEvent { ev ->
          if (ev.type == KeyEventType.KeyDown) {
            when (ev.key) {
              Key.DirectionLeft -> {
                onStepLeft()
                true
              }
              Key.DirectionRight -> {
                onStepRight()
                true
              }
              Key.DirectionUp ->
                if (onStepUp != null) {
                  onStepUp()
                  true
                } else {
                  false
                }
              Key.DirectionDown ->
                if (onStepDown != null) {
                  onStepDown()
                  true
                } else {
                  false
                }
              else -> false
            }
          } else {
            false
          }
        }
        .onKeyEvent { ev ->
          if (ev.type == KeyEventType.KeyUp &&
            (ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter)
          ) {
            onClick()
            true
          } else {
            false
          }
        }
        .focusable()
        .clip(tokens.cardShape)
        .background(containerColor)
        .drawBehind {
          if ((isFocused || isSelected) && tokens.showAccentHairline) {
            drawRect(
              brush = tokens.accentHairlineBrush,
              topLeft = Offset(0f, size.height - 2.dp.toPx()),
              size = Size(size.width, 2.dp.toPx()),
            )
          }
        }
        .border(
          width = if (isFocused) 2.dp else if (isSelected) 1.5.dp else 1.dp,
          color =
            when {
              isFocused -> tokens.borderFocused
              isSelected -> tokens.accentSecondary
              else -> tokens.borderDefault
            },
          shape = tokens.cardShape,
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 8.dp)
        .testTag("sidebar_channel_${channel.id}"),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Box(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .background(
                if (isFocused) tokens.cardFocusedInk.copy(alpha = 0.16f)
                else tokens.cardElevated
              )
              .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
          Text(
            text = "#${channel.number.coerceAtLeast(1).toString().padStart(2, '0')}",
            style = MaterialTheme.typography.labelSmall,
            color = if (isFocused) tokens.cardFocusedInk else tokens.accentPrimary,
            fontWeight = FontWeight.Black,
            fontSize = 10.sp,
          )
        }
        if (isSelected) {
          Box(
            modifier =
              Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (isFocused) tokens.cardFocusedInk else tokens.liveDotColor),
          )
        }
      }

      ChannelLogoBadge(
        logoUrl = channel.logoUrl,
        channelName = channelName,
        width = 48.dp,
        height = 34.dp,
        cornerRadius = tokens.logoCornerRadius,
        shapeOverride = tokens.logoShape,
        isCircular = false,
        isHighlighted = isFocused || isSelected,
        borderColorOverride = if (isFocused) tokens.cardFocusedInk else tokens.borderDefault,
        transparentBackground = tokens.logoTransparentBg,
      )

      if (hasTimeshift && onOpenTimeshift != null) {
        Box(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .focusProperties { canFocus = false }
              .clickable(onClick = onOpenTimeshift)
              .padding(2.dp)
              .testTag("sidebar_timeshift_btn_${channel.id}"),
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_schedule),
            contentDescription = timeshiftDesc,
            tint = if (isFocused) tokens.cardFocusedInk else tokens.timeshiftColor,
            modifier = Modifier.size(14.dp),
          )
        }
      } else {
        Spacer(modifier = Modifier.width(14.dp))
      }
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = channelName,
        color = titleInk,
        fontWeight = FontWeight.ExtraBold,
        fontSize = (13.5f * tokens.fontScaleMultiplier).sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = programTitle,
        color = subInk,
        fontSize = (11f * tokens.fontScaleMultiplier).sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun RichSidebarUtilityHeader(
  categoryTitle: String,
  channelCount: Int,
  tokens: AppThemeTokens,
  onOpenDrawer: () -> Unit,
  onOpenSettings: () -> Unit,
  onCloseSidebar: () -> Unit,
) {
  val strings = LocalAppStrings.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Surface(
      onClick = onOpenDrawer,
      shape = tokens.pillShape,
      color = tokens.cardElevated,
      border = BorderStroke(1.dp, tokens.borderSelected),
      modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("mobile_open_drawer_button"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Menu,
          contentDescription = strings.categoriesHeader,
          tint = tokens.accentPrimary,
          modifier = Modifier.size(17.dp),
        )
        Text(
          text = categoryTitle,
          color = tokens.textPrimary,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.ExtraBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .background(tokens.numberBadgeBrush)
              .padding(horizontal = 7.dp, vertical = 2.dp),
        ) {
          Text(
            text = channelCount.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = tokens.numberBadgeTextColor,
            fontWeight = FontWeight.Black,
          )
        }
      }
    }

    Surface(
      onClick = onOpenSettings,
      shape = tokens.pillShape,
      color = tokens.cardElevated,
      border = BorderStroke(1.dp, tokens.borderDefault),
      modifier = Modifier.minimumInteractiveComponentSize().size(42.dp).testTag("sidebar_settings_button"),
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Icon(
          imageVector = Icons.Rounded.Settings,
          contentDescription = strings.actionSettings,
          tint = tokens.textPrimary,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    Surface(
      onClick = onCloseSidebar,
      shape = tokens.pillShape,
      color = tokens.cardElevated,
      border = BorderStroke(1.dp, tokens.borderDefault),
      modifier = Modifier.minimumInteractiveComponentSize().size(42.dp).testTag("sidebar_close_button"),
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = strings.actionClose,
          tint = tokens.textPrimary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun RichQuickCategoryStrip(
  state: MubasherUiState,
  tokens: AppThemeTokens,
  onSelectCategory: (String) -> Unit,
) {
  val strings = LocalAppStrings.current
  val isVavoo =
    state.selectedCategory == CategoryKeys.VAVOO ||
      PlaylistRepository.VavooSubCategory.fromKey(state.selectedCategory) != null
  val cats =
    if (isVavoo) {
      PlaylistRepository.VavooSubCategory.entries.map { it.categoryKey }
    } else {
      state.availableCategories
    }
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    cats.forEach { category ->
      val selected = category == state.selectedCategory || (category == CategoryKeys.VAVOO && isVavoo)
      var isFocused by remember { mutableStateOf(false) }
      Surface(
        onClick = {
          onSelectCategory(if (category == CategoryKeys.VAVOO) CategoryKeys.VAVOO_GENERAL else category)
        },
        shape = tokens.pillShape,
        color =
          when {
            isFocused -> tokens.cardFocused
            selected -> tokens.cardSelected
            else -> tokens.cardSurface
          },
        border =
          BorderStroke(
            width = if (isFocused) 1.8.dp else 1.dp,
            color =
              when {
                isFocused -> tokens.borderFocused
                selected -> tokens.accentPrimary
                else -> tokens.borderDefault
              },
          ),
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .onFocusChanged { isFocused = it.isFocused }
            .testTag("mobile_chip_$category"),
      ) {
        Text(
          text = categoryLabel(category, strings),
          style = MaterialTheme.typography.labelSmall,
          color =
            when {
              isFocused -> tokens.cardFocusedInk
              selected -> tokens.accentPrimary
              else -> tokens.textPrimary
            },
          fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
        )
      }
    }
  }
}

@Composable
private fun RichEmptyCategoryState(
  categoryTitle: String,
  activeChannelFocusRequester: FocusRequester,
  onSelectAll: () -> Unit,
  onOpenDrawer: () -> Unit,
  onCloseSidebar: () -> Unit,
  tokens: AppThemeTokens,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  Column(
    modifier = modifier.padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
  ) {
    Text(
      text = categoryTitle,
      style = MaterialTheme.typography.titleMedium,
      color = tokens.textPrimary,
      fontWeight = FontWeight.Bold,
    )
    SidebarActionChipButton(
      label = strings.allChannelsCategory,
      focusRequester = activeChannelFocusRequester,
      onClick = onSelectAll,
      onLeft = onOpenDrawer,
      onRight = onCloseSidebar,
      testTag = "empty_category_all_channels_button",
    )
    SidebarActionChipButton(
      label = strings.categoriesHeader,
      focusRequester = null,
      onClick = onOpenDrawer,
      onLeft = onOpenDrawer,
      onRight = onCloseSidebar,
      testTag = "empty_category_drawer_button",
    )
  }
}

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.text.style.TextAlign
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
import com.example.model.RecordingItem
import com.example.ui.CategoryKeys
import com.example.ui.MubasherUiState
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LocalAppThemeTokens
import com.example.util.UiSoundEffects
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 3. Aurora Frosted Glass — tvOS / Arctic Bottom Panoramic Dock:
 * Anchored across the bottom edge leaving the top 55%+ of live video unobstructed,
 * featuring a frosted top control & category bar + horizontal LazyRow carousel where focused
 * channel cards float upward (-10.dp) and expand (1.09x).
 */
@Composable
internal fun AuroraCarouselChannelDock(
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
  val cardFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }
  val topDrawerButtonFocusRequester = remember { FocusRequester() }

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
        timeshiftReturnChannelId?.let { cardFocusRequesters[it] } ?: activeChannelFocusRequester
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

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 12.dp, vertical = 10.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    val isCompact = maxWidth < 600.dp
    val cardWidth = if (isCompact) 152.dp else 182.dp
    val cardHeight = if (isCompact) 122.dp else 136.dp

    Column(
      modifier =
        Modifier
          .fillMaxWidth(if (isCompact) 0.99f else 0.95f)
          .widthIn(max = 1180.dp)
          .clip(tokens.cardShape)
          .background(tokens.sidebarBrush)
          .border(
            width = 1.4.dp,
            brush =
              Brush.horizontalGradient(
                listOf(
                  tokens.accentPrimary.copy(alpha = 0.78f),
                  tokens.borderDefault,
                  tokens.accentSecondary.copy(alpha = 0.78f),
                )
              ),
            shape = tokens.cardShape,
          )
          .padding(horizontal = 14.dp, vertical = 10.dp)
          .focusGroup()
          .testTag("channel_sidebar_panel"),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Aurora Frosted Top Strip: Drawer button + Category Chips + Live Spotlight + Settings/Close
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AuroraHeaderPill(
          label = categoryLabel(state.selectedCategory, strings),
          icon = { tint ->
            Icon(
              imageVector = Icons.Rounded.Menu,
              contentDescription = strings.categoriesHeader,
              tint = tint,
              modifier = Modifier.size(16.dp),
            )
          },
          tokens = tokens,
          highlighted = true,
          focusRequester = topDrawerButtonFocusRequester,
          onDown = {
            if (displayedChannels.isNotEmpty()) {
              runCatching { activeChannelFocusRequester.requestFocus() }
            }
          },
          onClick = {
            onUserInteraction()
            onSecondDpadLeft()
          },
          testTag = "mobile_open_drawer_button",
        )

        Row(
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val isVavoo =
            state.selectedCategory == CategoryKeys.VAVOO ||
              PlaylistRepository.VavooSubCategory.fromKey(state.selectedCategory) != null
          val stripCategories =
            if (isVavoo) {
              PlaylistRepository.VavooSubCategory.entries.map { it.categoryKey }
            } else {
              state.availableCategories
            }
          stripCategories.forEach { cat ->
            val isCatSelected =
              cat == state.selectedCategory ||
                (cat == CategoryKeys.VAVOO && isVavoo)
            AuroraCategoryChip(
              label = categoryLabel(cat, strings),
              selected = isCatSelected,
              tokens = tokens,
              onClick = {
                onUserInteraction()
                onSelectCategory(if (cat == CategoryKeys.VAVOO) CategoryKeys.VAVOO_GENERAL else cat)
              },
              testTag = "mobile_chip_$cat",
            )
          }
        }

        if (!isCompact && spotlightChannel != null) {
          val spotlightProg = programTitleProvider(spotlightChannel)
          Row(
            modifier =
              Modifier
                .widthIn(max = 260.dp)
                .clip(tokens.pillShape)
                .background(tokens.cardElevated)
                .border(1.dp, tokens.borderDefault, tokens.pillShape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .size(7.dp)
                  .clip(CircleShape)
                  .background(tokens.liveDotColor),
            )
            Text(
              text = "${spotlightChannel.displayName(language)} • $spotlightProg",
              color = tokens.textPrimary,
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        AuroraIconPill(
          icon = Icons.Rounded.Settings,
          contentDescription = strings.actionSettings,
          tokens = tokens,
          onClick = {
            onUserInteraction()
            onOpenSettings()
          },
          testTag = "sidebar_settings_button",
        )
        AuroraIconPill(
          icon = Icons.Rounded.Close,
          contentDescription = strings.actionClose,
          tokens = tokens,
          onClick = onCloseSidebar,
          testTag = "sidebar_close_button",
        )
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
          modifier = Modifier.fillMaxWidth().height(if (isCompact) 220.dp else 250.dp),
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
          modifier = Modifier.fillMaxWidth().height(if (isCompact) 220.dp else 250.dp),
        )
        return@Column
      }

      if (displayedChannels.isEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SidebarActionChipButton(
            label = strings.allChannelsCategory,
            focusRequester = activeChannelFocusRequester,
            onClick = {
              onUserInteraction()
              onSelectCategory(CategoryKeys.ALL)
            },
            onLeft = {
              onUserInteraction()
              onSecondDpadLeft()
            },
            onRight = onCloseSidebar,
            testTag = "empty_category_all_channels_button",
            modifier = Modifier.widthIn(max = 220.dp),
          )
          SidebarActionChipButton(
            label = strings.categoriesHeader,
            focusRequester = null,
            onClick = {
              onUserInteraction()
              onSecondDpadLeft()
            },
            onLeft = {
              onUserInteraction()
              onSecondDpadLeft()
            },
            onRight = onCloseSidebar,
            testTag = "empty_category_drawer_button",
            modifier = Modifier.widthIn(max = 220.dp),
          )
        }
      } else {
        // Horizontal Panoramic Carousel (tvOS Floating Cards)
        @OptIn(ExperimentalFoundationApi::class)
        CompositionLocalProvider(
          LocalBringIntoViewSpec provides EdgeOnlyBringIntoViewSpec,
          LocalLayoutDirection provides LayoutDirection.Ltr,
        ) {
          LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            itemsIndexed(
              items = displayedChannels,
              key = { _, ch -> ch.id },
              contentType = { _, _ -> "aurora_card" },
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
              val cardRequester = remember(channel.id) {
                cardFocusRequesters.getOrPut(channel.id) { FocusRequester() }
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

              AuroraPanoramaCard(
                channelId = channel.id,
                channelNumber = channel.number,
                channelName = channel.displayName(language),
                logoUrl = channel.logoUrl,
                programTitle = programTitleProvider(channel),
                isSelected = isSelected,
                hasTimeshift = hasTimeshift,
                timeshiftDesc =
                  if (hasTimeshift) strings.sidebarTimeshiftOpenDesc(channel.displayName(language))
                  else null,
                tokens = tokens,
                cardWidth = cardWidth,
                cardHeight = cardHeight,
                focusRequester = if (isAnchor) activeChannelFocusRequester else null,
                cardRequester = cardRequester,
                onStepLeft = {
                  if (isFirst) {
                    onUserInteraction()
                    onSecondDpadLeft()
                  } else {
                    val prevChannel = displayedChannels[index - 1]
                    scope.launch {
                      listState.animateScrollToItem((index - 1).coerceAtLeast(0))
                      withFrameNanos { }
                      runCatching { cardFocusRequesters[prevChannel.id]?.requestFocus() }
                    }
                  }
                },
                onStepRight = {
                  if (isLast) {
                    if (displayedChannels.size > 1) {
                      val firstCh = displayedChannels.first()
                      scope.launch {
                        listState.animateScrollToItem(0)
                        withFrameNanos { }
                        runCatching { cardFocusRequesters[firstCh.id]?.requestFocus() }
                      }
                    } else {
                      onCloseSidebar()
                    }
                  } else {
                    val nextChannel = displayedChannels[index + 1]
                    scope.launch {
                      listState.animateScrollToItem(index + 1)
                      withFrameNanos { }
                      runCatching { cardFocusRequesters[nextChannel.id]?.requestFocus() }
                    }
                  }
                },
                onStepUp = {
                  runCatching { topDrawerButtonFocusRequester.requestFocus() }
                },
                onStepDown = {
                  if (openTimeshiftAction != null) {
                    openTimeshiftAction()
                  } else {
                    onCloseSidebar()
                  }
                },
                onOpenTimeshift = openTimeshiftAction,
                onClick = {
                  onUserInteraction()
                  onSelectChannelId(channel.id)
                },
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
}

@Composable
private fun AuroraPanoramaCard(
  channelId: String,
  channelNumber: Int,
  channelName: String,
  logoUrl: String,
  programTitle: String,
  isSelected: Boolean,
  hasTimeshift: Boolean,
  timeshiftDesc: String?,
  tokens: AppThemeTokens,
  cardWidth: androidx.compose.ui.unit.Dp,
  cardHeight: androidx.compose.ui.unit.Dp,
  focusRequester: FocusRequester?,
  cardRequester: FocusRequester,
  onStepLeft: () -> Unit,
  onStepRight: () -> Unit,
  onStepUp: () -> Unit,
  onStepDown: () -> Unit,
  onOpenTimeshift: (() -> Unit)?,
  onClick: () -> Unit,
  onFocused: () -> Unit,
  onFocusLost: () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }

  // Signature Aurora Transition: Card floats upward and swells with spring momentum
  val floatScale by animateFloatAsState(
    targetValue = if (isFocused) tokens.focusScale else if (isSelected) 1.02f else 1f,
    animationSpec = spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMediumLow),
    label = "aurora_card_scale",
  )
  val floatOffsetY by animateDpAsState(
    targetValue = if (isFocused) (-10).dp else 0.dp,
    animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
    label = "aurora_card_float",
  )

  val containerColor =
    when {
      isFocused -> tokens.cardFocused
      isSelected -> tokens.cardSelected
      else -> tokens.cardSurface
    }
  val titleInk = if (isFocused) tokens.cardFocusedInk else tokens.textPrimary
  val subInk = if (isFocused) tokens.cardFocusedInk.copy(alpha = 0.8f) else tokens.textSecondary

  Column(
    modifier =
      Modifier
        .width(cardWidth)
        .height(cardHeight)
        .zIndex(if (isFocused) 8f else if (isSelected) 3f else 1f)
        .graphicsLayer {
          scaleX = floatScale
          scaleY = floatScale
          translationY = floatOffsetY.toPx()
        }
        .minimumInteractiveComponentSize()
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .focusRequester(cardRequester)
        .onFocusChanged {
          isFocused = it.isFocused
          if (it.isFocused) onFocused() else onFocusLost()
        }
        .onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyDown) {
            when (event.key) {
              Key.DirectionLeft -> {
                onStepLeft()
                true
              }
              Key.DirectionRight -> {
                onStepRight()
                true
              }
              Key.DirectionUp -> {
                onStepUp()
                true
              }
              Key.DirectionDown -> {
                onStepDown()
                true
              }
              else -> false
            }
          } else {
            false
          }
        }
        .onKeyEvent { event ->
          if (event.type == KeyEventType.KeyUp &&
            (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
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
        .border(
          width = if (isFocused) 2.2.dp else if (isSelected) 1.5.dp else 1.dp,
          color =
            when {
              isFocused -> tokens.borderFocused
              isSelected -> tokens.borderSelected
              else -> tokens.borderDefault
            },
          shape = tokens.cardShape,
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 8.dp)
        .testTag("sidebar_channel_$channelId"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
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
          text = "#${channelNumber.coerceAtLeast(1).toString().padStart(2, '0')}",
          style = MaterialTheme.typography.labelSmall,
          color = if (isFocused) tokens.cardFocusedInk else tokens.accentPrimary,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 10.sp,
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (isSelected) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = if (isFocused) tokens.cardFocusedInk else tokens.accentPrimary,
            modifier = Modifier.size(14.dp),
          )
        }
        if (hasTimeshift && onOpenTimeshift != null) {
          Box(
            modifier =
              Modifier
                .clip(tokens.pillShape)
                .focusProperties { canFocus = false }
                .clickable(onClick = onOpenTimeshift)
                .padding(2.dp)
                .testTag("sidebar_timeshift_btn_$channelId"),
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_schedule),
              contentDescription = timeshiftDesc,
              tint = if (isFocused) tokens.cardFocusedInk else tokens.timeshiftColor,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }
    }

    ChannelLogoBadge(
      logoUrl = logoUrl,
      channelName = channelName,
      size = 44.dp,
      cornerRadius = tokens.logoCornerRadius,
      shapeOverride = tokens.logoShape,
      isCircular = false,
      isHighlighted = isFocused || isSelected,
      borderColorOverride = if (isFocused) tokens.cardFocusedInk else tokens.borderDefault,
      transparentBackground = tokens.logoTransparentBg,
    )

    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
      Text(
        text = channelName,
        color = titleInk,
        fontWeight = FontWeight.ExtraBold,
        fontSize = (13f * tokens.fontScaleMultiplier).sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = programTitle,
        color = subInk,
        fontSize = (10.5f * tokens.fontScaleMultiplier).sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AuroraHeaderPill(
  label: String,
  icon: @Composable (Color) -> Unit,
  tokens: AppThemeTokens,
  highlighted: Boolean,
  focusRequester: FocusRequester,
  onDown: () -> Unit,
  onClick: () -> Unit,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  Surface(
    onClick = onClick,
    shape = tokens.pillShape,
    color = if (isFocused) tokens.cardFocused else if (highlighted) tokens.cardElevated else tokens.cardSurface,
    border = BorderStroke(if (isFocused) 2.dp else 1.dp, if (isFocused) tokens.borderFocused else tokens.borderSelected),
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .focusRequester(focusRequester)
        .onFocusChanged { isFocused = it.isFocused }
        .onPreviewKeyEvent { ev ->
          if (ev.type == KeyEventType.KeyDown && ev.key == Key.DirectionDown) {
            onDown()
            true
          } else {
            false
          }
        }
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      val tint = if (isFocused) tokens.cardFocusedInk else tokens.accentPrimary
      icon(tint)
      Text(
        text = label,
        color = if (isFocused) tokens.cardFocusedInk else tokens.textPrimary,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AuroraCategoryChip(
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
        .testTag(testTag),
  ) {
    Text(
      text = label,
      color = if (isFocused) tokens.cardFocusedInk else if (selected) tokens.accentPrimary else tokens.textPrimary,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
    )
  }
}

@Composable
private fun AuroraIconPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  tokens: AppThemeTokens,
  onClick: () -> Unit,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  Surface(
    onClick = onClick,
    shape = tokens.pillShape,
    color = if (isFocused) tokens.cardFocused else tokens.cardElevated,
    border = BorderStroke(if (isFocused) 2.dp else 1.dp, if (isFocused) tokens.borderFocused else tokens.borderDefault),
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .size(40.dp)
        .onFocusChanged { isFocused = it.isFocused }
        .testTag(testTag),
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (isFocused) tokens.cardFocusedInk else tokens.textPrimary,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

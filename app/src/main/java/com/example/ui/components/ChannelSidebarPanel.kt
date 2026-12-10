package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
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
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.AppThemeMode
import com.example.model.Channel
import com.example.model.EpgProgram
import com.example.model.EpgTimeFormatter
import com.example.model.PlaylistSource
import com.example.model.RecordingItem
import com.example.ui.CategoryKeys
import com.example.ui.MubasherUiState
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastBorder
import com.example.ui.theme.BroadcastCardFocused
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastEmerald
import com.example.ui.theme.BroadcastLiveDot
import com.example.ui.theme.BroadcastOrange
import com.example.ui.theme.BroadcastSurface
import com.example.ui.theme.BroadcastSurfaceElevated
import com.example.ui.theme.BroadcastSurfaceGlass
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.LocalAppThemeMode
import com.example.ui.theme.LocalAppThemeTokens
import com.example.ui.theme.LocalReceiverThemeStyle
import com.example.ui.theme.ThemeActiveIndicatorStyle
import com.example.ui.theme.ThemeChannelListLayout
import com.example.ui.theme.ReceiverAccentGold
import com.example.ui.theme.ReceiverBadgeBg
import com.example.ui.theme.ReceiverBadgeBorder
import com.example.ui.theme.ReceiverBorderBlue
import com.example.ui.theme.ReceiverHeaderArrowBg
import com.example.ui.theme.ReceiverHeaderCenter
import com.example.ui.theme.ReceiverHeaderEnd
import com.example.ui.theme.ReceiverHeaderStart
import com.example.ui.theme.ReceiverHighlightInk
import com.example.ui.theme.ReceiverHighlightSubInk
import com.example.ui.theme.ReceiverPanelBottom
import com.example.ui.theme.ReceiverPanelLeft
import com.example.ui.theme.ReceiverPanelMid
import com.example.ui.theme.ReceiverPanelRight
import com.example.ui.theme.ReceiverPanelTop
import com.example.ui.theme.ReceiverRowActiveEnd
import com.example.ui.theme.ReceiverRowActiveStart
import com.example.ui.theme.ReceiverRowBg
import com.example.ui.theme.ReceiverRowBgMid
import com.example.ui.theme.ReceiverRowFocusBorder
import com.example.ui.theme.ReceiverRowFocusCenter
import com.example.ui.theme.ReceiverRowFocusEnd
import com.example.ui.theme.ReceiverRowFocusStart
import com.example.ui.theme.ReceiverRowPrecedingEnd
import com.example.ui.theme.ReceiverRowPrecedingStart
import com.example.ui.theme.ReceiverTextSecondary
import com.example.util.UiSoundEffects
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChannelSidebarPanel(
  visible: Boolean,
  drawerVisible: Boolean,
  state: MubasherUiState,
  listState: LazyListState,
  activeChannelFocusRequester: FocusRequester,
  drawerFocusRequester: FocusRequester,
  programTitleProvider: (Channel) -> String,
  timeshiftProgramsProvider: (Channel) -> List<EpgProgram> = { emptyList() },
  onSelectChannelId: (String) -> Unit,
  onPlayTimeshiftProgram: (Channel, EpgProgram) -> Unit = { _, _ -> },
  onPlayRecording: (RecordingItem) -> Unit = {},
  onDeleteRecording: (String) -> Unit = {},
  onSecondDpadLeft: () -> Unit,
  onStepBackToChannels: () -> Unit,
  onCloseSidebar: () -> Unit,
  onSelectPlaylist: (String) -> Unit,
  onSelectCategory: (String) -> Unit,
  onSelectCategoryFromHeader: (String) -> Unit = onSelectCategory,
  onOpenSettings: () -> Unit,
  onUserInteraction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!visible) return

  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val tokens = LocalAppThemeTokens.current
  val displayedChannels = state.sidebarChannels

  if (tokens.channelListLayout == ThemeChannelListLayout.AURORA_CAROUSEL_DOCK) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
      val isCompactPhone = maxWidth < 600.dp
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        if (isCompactPhone) {
          val compactPanelWidth = (maxWidth * 0.86f).coerceIn(260.dp, 360.dp)
          if (drawerVisible) {
            CompositionLocalProvider(LocalLayoutDirection provides language.layoutDirection) {
              PlaylistCategoryDrawer(
                playlists = state.playlistSources,
                activePlaylistId = state.activePlaylistId,
                categories = state.availableCategories,
                selectedCategory = state.selectedCategory,
                drawerFocusRequester = drawerFocusRequester,
                channelListFocusRequester = activeChannelFocusRequester,
                showCompactBackButton = true,
                onSelectPlaylist = onSelectPlaylist,
                onSelectCategory = onSelectCategory,
                onStepBackToChannels = onStepBackToChannels,
                onOpenSettings = onOpenSettings,
                onUserInteraction = onUserInteraction,
                modifier = Modifier.align(Alignment.CenterStart).widthIn(min = compactPanelWidth, max = compactPanelWidth),
              )
            }
          } else {
            CompositionLocalProvider(LocalLayoutDirection provides language.layoutDirection) {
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
                modifier = Modifier.align(Alignment.BottomCenter),
              )
            }
          }
        } else {
          AnimatedVisibility(
            visible = drawerVisible,
            enter = slideInHorizontally(tween(110), initialOffsetX = { -it }) + fadeIn(tween(110)),
            exit = slideOutHorizontally(tween(90), targetOffsetX = { -it }) + fadeOut(tween(90)),
            modifier = Modifier.align(Alignment.CenterStart).fillMaxHeight(),
          ) {
            CompositionLocalProvider(LocalLayoutDirection provides language.layoutDirection) {
              PlaylistCategoryDrawer(
                playlists = state.playlistSources,
                activePlaylistId = state.activePlaylistId,
                categories = state.availableCategories,
                selectedCategory = state.selectedCategory,
                drawerFocusRequester = drawerFocusRequester,
                channelListFocusRequester = activeChannelFocusRequester,
                showCompactBackButton = false,
                onSelectPlaylist = onSelectPlaylist,
                onSelectCategory = onSelectCategory,
                onStepBackToChannels = onStepBackToChannels,
                onOpenSettings = onOpenSettings,
                onUserInteraction = onUserInteraction,
              )
            }
          }

          CompositionLocalProvider(LocalLayoutDirection provides language.layoutDirection) {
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
              modifier =
                Modifier
                  .align(Alignment.BottomCenter)
                  .padding(start = if (drawerVisible) 280.dp else 0.dp),
            )
          }
        }
      }
    }
    return
  }

  BoxWithConstraints(modifier = modifier.fillMaxHeight()) {
    val isCompactPhone = maxWidth < 600.dp

    // Anchor physically on the LEFT side of the screen regardless of RTL/LTR locale,
    // while preserving the user's selected language LayoutDirection inside rows/cards.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      if (isCompactPhone) {
        // On compact phones, toggle cleanly between Drawer and Channel List instead of overflowing side-by-side
        val compactPanelWidth = (maxWidth * 0.86f).coerceIn(260.dp, 360.dp)
        CompositionLocalProvider(LocalLayoutDirection provides language.layoutDirection) {
          if (drawerVisible) {
            PlaylistCategoryDrawer(
              playlists = state.playlistSources,
              activePlaylistId = state.activePlaylistId,
              categories = state.availableCategories,
              selectedCategory = state.selectedCategory,
              drawerFocusRequester = drawerFocusRequester,
              channelListFocusRequester = activeChannelFocusRequester,
              showCompactBackButton = true,
              onSelectPlaylist = onSelectPlaylist,
              onSelectCategory = onSelectCategory,
              onStepBackToChannels = onStepBackToChannels,
              onOpenSettings = onOpenSettings,
              onUserInteraction = onUserInteraction,
              modifier = Modifier.widthIn(min = compactPanelWidth, max = compactPanelWidth),
            )
          } else if (tokens.isRichCustomTheme) {
            RichThemedChannelBrowser(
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
              modifier = Modifier.widthIn(min = compactPanelWidth, max = compactPanelWidth),
            )
          } else {
            ChannelListColumn(
              displayedChannels = displayedChannels,
              state = state,
              listState = listState,
              activeChannelFocusRequester = activeChannelFocusRequester,
              programTitleProvider = programTitleProvider,
              timeshiftProgramsProvider = timeshiftProgramsProvider,
              showCompactHeader = true,
              onSelectChannelId = onSelectChannelId,
              onPlayTimeshiftProgram = onPlayTimeshiftProgram,
              onPlayRecording = onPlayRecording,
              onDeleteRecording = onDeleteRecording,
              onSecondDpadLeft = onSecondDpadLeft,
              onCloseSidebar = onCloseSidebar,
              onSelectCategory = onSelectCategory,
              onSelectCategoryFromHeader = onSelectCategoryFromHeader,
              onOpenSettings = onOpenSettings,
              onUserInteraction = onUserInteraction,
              modifier = Modifier.widthIn(min = compactPanelWidth, max = compactPanelWidth),
            )
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxHeight(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Secondary Playlist & Category Drawer (slides in behind/beside channel list on 2nd DPAD_LEFT)
          AnimatedVisibility(
            visible = drawerVisible,
            enter = slideInHorizontally(tween(110), initialOffsetX = { -it }) + fadeIn(tween(110)),
            exit = slideOutHorizontally(tween(90), targetOffsetX = { -it }) + fadeOut(tween(90)),
            modifier = Modifier.fillMaxHeight(),
          ) {
            CompositionLocalProvider(LocalLayoutDirection provides language.layoutDirection) {
              PlaylistCategoryDrawer(
                playlists = state.playlistSources,
                activePlaylistId = state.activePlaylistId,
                categories = state.availableCategories,
                selectedCategory = state.selectedCategory,
                drawerFocusRequester = drawerFocusRequester,
                channelListFocusRequester = activeChannelFocusRequester,
                showCompactBackButton = false,
                onSelectPlaylist = onSelectPlaylist,
                onSelectCategory = onSelectCategory,
                onStepBackToChannels = onStepBackToChannels,
                onOpenSettings = onOpenSettings,
                onUserInteraction = onUserInteraction,
              )
            }
          }

          // Clean Primary Vertical Channel List (1st DPAD_LEFT) or Radical Rich Theme Browser
          val isReceiverPanel = LocalAppThemeMode.current == AppThemeMode.RECEIVER
          CompositionLocalProvider(LocalLayoutDirection provides language.layoutDirection) {
            if (tokens.isRichCustomTheme) {
              val richPanelModifier =
                when (tokens.channelListLayout) {
                  ThemeChannelListLayout.NEON_CYBER_GRID -> Modifier.widthIn(min = 470.dp, max = 590.dp)
                  else -> Modifier.widthIn(min = 380.dp, max = 490.dp)
                }
              RichThemedChannelBrowser(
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
                modifier = richPanelModifier,
              )
            } else {
              ChannelListColumn(
                displayedChannels = displayedChannels,
                state = state,
                listState = listState,
                activeChannelFocusRequester = activeChannelFocusRequester,
                programTitleProvider = programTitleProvider,
                timeshiftProgramsProvider = timeshiftProgramsProvider,
                showCompactHeader = false,
                onSelectChannelId = onSelectChannelId,
                onPlayTimeshiftProgram = onPlayTimeshiftProgram,
                onPlayRecording = onPlayRecording,
                onDeleteRecording = onDeleteRecording,
                onSecondDpadLeft = onSecondDpadLeft,
                onCloseSidebar = onCloseSidebar,
                onSelectCategory = onSelectCategory,
                onSelectCategoryFromHeader = onSelectCategoryFromHeader,
                onOpenSettings = onOpenSettings,
                onUserInteraction = onUserInteraction,
                modifier =
                  Modifier.widthIn(
                    min = if (isReceiverPanel) 320.dp else 290.dp,
                    max = if (isReceiverPanel) 392.dp else 352.dp,
                  ),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ChannelListColumn(
  displayedChannels: List<Channel>,
  state: MubasherUiState,
  listState: LazyListState,
  activeChannelFocusRequester: FocusRequester,
  programTitleProvider: (Channel) -> String,
  timeshiftProgramsProvider: (Channel) -> List<EpgProgram>,
  showCompactHeader: Boolean,
  onSelectChannelId: (String) -> Unit,
  onPlayTimeshiftProgram: (Channel, EpgProgram) -> Unit,
  onPlayRecording: (RecordingItem) -> Unit,
  onDeleteRecording: (String) -> Unit,
  onSecondDpadLeft: () -> Unit,
  onCloseSidebar: () -> Unit,
  onSelectCategory: (String) -> Unit,
  onSelectCategoryFromHeader: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onUserInteraction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val isReceiverTheme = LocalAppThemeMode.current == AppThemeMode.RECEIVER
  val tokens = LocalAppThemeTokens.current
  val isRichTheme = tokens.isRichCustomTheme
  var timeshiftPickerChannel by remember { mutableStateOf<Channel?>(null) }
  var timeshiftReturnChannelId by remember { mutableStateOf<String?>(null) }
  var prevTimeshiftPickerChannel by remember { mutableStateOf<Channel?>(null) }
  val channelRowFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }
  val headerFocusRequester = remember { FocusRequester() }
  val firstChannelFocusRequester = remember { FocusRequester() }
  val lastChannelFocusRequester = remember { FocusRequester() }
  val wrapScope = rememberCoroutineScope()
  var isHeaderFocused by remember { mutableStateOf(false) }
  var focusedChannelIndex by remember { mutableStateOf<Int?>(null) }
  val headerContext = LocalContext.current

  val headerCategories =
    remember(state.availableCategories, state.selectedCategory, state.recordings.size) {
      buildReceiverHeaderCategories(
        availableCategories = state.availableCategories,
        selectedCategory = state.selectedCategory,
        hasRecordings = state.recordings.isNotEmpty(),
      )
    }

  LaunchedEffect(state.selectedCategory, state.isPlaylistDrawerVisible) {
    timeshiftPickerChannel = null
  }

  LaunchedEffect(state.selectedCategory) {
    focusedChannelIndex = null
  }

  LaunchedEffect(state.selectedCategory, displayedChannels.size) {
    if (focusedChannelIndex != null && focusedChannelIndex !in displayedChannels.indices) {
      focusedChannelIndex = null
    }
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
        timeshiftReturnChannelId?.let { channelRowFocusRequesters[it] } ?: activeChannelFocusRequester
      runCatching { target.requestFocus() }
    }
  }

  BackHandler(enabled = timeshiftPickerChannel != null) {
    onUserInteraction()
    timeshiftPickerChannel = null
  }

  val panelBackgroundModifier =
    when {
      isReceiverTheme ->
        Modifier.background(
          Brush.horizontalGradient(
            0.0f to ReceiverPanelLeft,
            0.56f to ReceiverPanelMid,
            0.84f to ReceiverPanelRight,
            1.0f to Color.Transparent,
          )
        )
      isRichTheme ->
        Modifier
          .background(tokens.sidebarBrush)
          .border(if (tokens.showGlowBorder) 1.5.dp else 1.dp, tokens.borderSelected)
      else ->
        Modifier
          .background(BroadcastSurfaceGlass)
          .border(1.dp, BroadcastBorder)
    }

  Column(
    modifier =
      modifier
        .fillMaxHeight()
        .then(panelBackgroundModifier)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(
          start = if (isReceiverTheme) 4.dp else 10.dp,
          end = if (isReceiverTheme) 0.dp else 10.dp,
          top = 12.dp,
          bottom = 12.dp,
        )
        .focusGroup()
        .testTag("channel_sidebar_panel"),
    verticalArrangement = Arrangement.spacedBy(if (isReceiverTheme) 6.dp else 8.dp),
  ) {
    if (isRichTheme && tokens.showAccentHairline) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(2.5.dp)
            .clip(RoundedCornerShape(50))
            .background(tokens.accentHairlineBrush)
      )
    }
    if (isRichTheme && !showCompactHeader) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(tokens.rowShape)
            .background(tokens.cardElevated)
            .border(1.dp, tokens.borderDefault, tokens.rowShape)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("rich_theme_sidebar_header"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = categoryLabel(state.selectedCategory, strings),
          style = MaterialTheme.typography.titleSmall,
          color = tokens.textPrimary,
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
              .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Text(
            text = displayedChannels.size.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = tokens.numberBadgeTextColor,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }
    }
    if (isReceiverTheme) {
      val headerTitle = receiverBannerCategoryLabel(state.selectedCategory, strings)
      val stepCategory = { delta: Int ->
        onUserInteraction()
        UiSoundEffects.playFocusTick(headerContext)
        val nextCat = stepHeaderCategory(headerCategories, state.selectedCategory, delta)
        onSelectCategoryFromHeader(nextCat)
      }
      val enterChannelListFromHeader = {
        onUserInteraction()
        if (state.selectedCategory == CategoryKeys.VAVOO) {
          onSelectCategory(CategoryKeys.VAVOO_GENERAL)
        } else if (displayedChannels.isEmpty()) {
          runCatching { activeChannelFocusRequester.requestFocus() }
        } else {
          wrapScope.launch {
            listState.scrollToItem(0)
            withFrameNanos { }
            runCatching { firstChannelFocusRequester.requestFocus() }
          }
        }
      }

      val headerShape = RoundedCornerShape(8.dp)
      val headerBgBrush =
        if (isHeaderFocused) {
          Brush.horizontalGradient(
            0.0f to ReceiverRowFocusStart,
            0.5f to ReceiverRowFocusCenter,
            0.92f to ReceiverRowFocusEnd,
            1.0f to ReceiverRowFocusEnd.copy(alpha = 0.78f),
          )
        } else {
          Brush.horizontalGradient(
            0.0f to ReceiverHeaderStart,
            0.5f to ReceiverHeaderCenter,
            0.92f to ReceiverHeaderEnd,
            1.0f to ReceiverHeaderEnd.copy(alpha = 0.65f),
          )
        }
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 14.dp)
            .zIndex(if (isHeaderFocused) 5f else 1f)
            .graphicsLayer {
              if (isHeaderFocused) {
                scaleX = 1.025f
                scaleY = 1.04f
              }
            }
            .clip(headerShape)
            .background(headerBgBrush)
            .then(
              if (isHeaderFocused) {
                Modifier.border(2.dp, Color.White, headerShape)
              } else {
                Modifier
              }
            )
            .focusRequester(headerFocusRequester)
            .onFocusChanged { focusState ->
              isHeaderFocused = focusState.hasFocus
              if (focusState.hasFocus) {
                focusedChannelIndex = null
                UiSoundEffects.playFocusTick(headerContext)
                onUserInteraction()
              }
            }
            .onPreviewKeyEvent { event ->
              if (event.type == KeyEventType.KeyDown) {
                when (event.key) {
                  Key.DirectionLeft -> {
                    stepCategory(-1)
                    true
                  }
                  Key.DirectionRight -> {
                    stepCategory(+1)
                    true
                  }
                  Key.DirectionDown,
                  Key.DirectionCenter,
                  Key.Enter,
                  Key.NumPadEnter -> {
                    enterChannelListFromHeader()
                    true
                  }
                  Key.DirectionUp -> {
                    if (displayedChannels.isNotEmpty()) {
                      wrapScope.launch {
                        listState.scrollToItem(displayedChannels.lastIndex)
                        withFrameNanos { }
                        runCatching { lastChannelFocusRequester.requestFocus() }
                      }
                      true
                    } else {
                      false
                    }
                  }
                  else -> false
                }
              } else {
                false
              }
            }
            .clickable { enterChannelListFromHeader() }
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag("receiver_category_header_banner"),
      ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Box(
              modifier =
                Modifier
                  .size(width = 30.dp, height = 26.dp)
                  .clip(RoundedCornerShape(5.dp))
                  .background(
                    if (isHeaderFocused) ReceiverHighlightInk.copy(alpha = 0.16f)
                    else Color(0x80273042)
                  )
                  .focusProperties { canFocus = false }
                  .clickable { stepCategory(-1) }
                  .testTag("receiver_header_prev_btn"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.KeyboardArrowLeft,
                contentDescription = strings.categoriesHeader,
                tint = if (isHeaderFocused) ReceiverHighlightInk else ReceiverHeaderArrowBg,
                modifier = Modifier.size(20.dp),
              )
            }
            Text(
              text = headerTitle,
              style = MaterialTheme.typography.titleMedium,
              color = if (isHeaderFocused) ReceiverHighlightInk else Color.White,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 17.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
            Box(
              modifier =
                Modifier
                  .size(width = 30.dp, height = 26.dp)
                  .clip(RoundedCornerShape(5.dp))
                  .background(
                    if (isHeaderFocused) ReceiverHighlightInk.copy(alpha = 0.16f)
                    else Color(0x80273042)
                  )
                  .focusProperties { canFocus = false }
                  .clickable { stepCategory(+1) }
                  .testTag("receiver_header_next_btn"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.KeyboardArrowRight,
                contentDescription = strings.categoriesHeader,
                tint = if (isHeaderFocused) ReceiverHighlightInk else ReceiverHeaderArrowBg,
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }
    }

    if (showCompactHeader) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          onClick = {
            onUserInteraction()
            onSecondDpadLeft()
          },
          shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(10.dp),
          color =
            when {
              isReceiverTheme -> ReceiverHeaderStart
              isRichTheme -> tokens.cardElevated
              else -> BroadcastSurfaceElevated
            },
          border =
            BorderStroke(
              1.dp,
              when {
                isReceiverTheme -> ReceiverRowFocusBorder
                isRichTheme -> tokens.borderSelected
                else -> BroadcastBorder
              },
            ),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("mobile_open_drawer_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Menu,
              contentDescription = strings.categoriesHeader,
              tint = if (isRichTheme) tokens.accentPrimary else Color.White,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = categoryLabel(state.selectedCategory, strings),
              style = MaterialTheme.typography.labelMedium,
              color = if (isRichTheme) tokens.textPrimary else Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Surface(
          onClick = {
            onUserInteraction()
            onOpenSettings()
          },
          shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(10.dp),
          color =
            when {
              isReceiverTheme -> ReceiverBadgeBg
              isRichTheme -> tokens.cardElevated
              else -> BroadcastSurfaceElevated
            },
          border =
            BorderStroke(
              1.dp,
              when {
                isReceiverTheme -> ReceiverBorderBlue
                isRichTheme -> tokens.borderDefault
                else -> BroadcastBorder
              },
            ),
          modifier = Modifier.minimumInteractiveComponentSize().size(44.dp).testTag("sidebar_settings_button"),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
              imageVector = Icons.Rounded.Settings,
              contentDescription = strings.actionSettings,
              tint = if (isRichTheme) tokens.textPrimary else Color.White,
              modifier = Modifier.size(19.dp),
            )
          }
        }

        Surface(
          onClick = onCloseSidebar,
          shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(10.dp),
          color =
            when {
              isReceiverTheme -> ReceiverBadgeBg
              isRichTheme -> tokens.cardElevated
              else -> BroadcastSurfaceElevated
            },
          border =
            BorderStroke(
              1.dp,
              when {
                isReceiverTheme -> ReceiverBorderBlue
                isRichTheme -> tokens.borderDefault
                else -> BroadcastBorder
              },
            ),
          modifier = Modifier.minimumInteractiveComponentSize().size(44.dp).testTag("sidebar_close_button"),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.actionClose,
              tint = if (isRichTheme) tokens.textPrimary else Color.White,
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }

      // Quick one-tap category chips on mobile touch screens
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        state.availableCategories.forEach { category ->
          val isVavooGroup =
            category == CategoryKeys.VAVOO &&
              (state.selectedCategory == CategoryKeys.VAVOO ||
                PlaylistRepository.VavooSubCategory.fromKey(state.selectedCategory) != null)
          val isSelected = category == state.selectedCategory || isVavooGroup
          Surface(
            onClick = {
              onUserInteraction()
              onSelectCategory(
                if (category == CategoryKeys.VAVOO) CategoryKeys.VAVOO_GENERAL else category
              )
            },
            shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(50),
            color =
              when {
                isReceiverTheme && isSelected -> ReceiverRowFocusStart
                isReceiverTheme -> ReceiverBadgeBg
                isRichTheme && isSelected -> tokens.cardFocused
                isRichTheme -> tokens.cardElevated
                isSelected -> Color.White
                else -> BroadcastSurfaceElevated
              },
            border =
              BorderStroke(
                1.dp,
                when {
                  isReceiverTheme && isSelected -> ReceiverRowFocusBorder
                  isReceiverTheme -> ReceiverBorderBlue
                  isRichTheme && isSelected -> tokens.accentPrimary
                  isRichTheme -> tokens.borderDefault
                  isSelected -> Color.White
                  else -> BroadcastBorder
                },
              ),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("mobile_chip_$category"),
          ) {
            Text(
              text = categoryLabel(category, strings),
              style = MaterialTheme.typography.labelSmall,
              color =
                when {
                  isReceiverTheme && isSelected -> ReceiverHighlightInk
                  isRichTheme && isSelected -> tokens.cardFocusedInk
                  isRichTheme -> tokens.textPrimary
                  isSelected && !isReceiverTheme -> Color(0xFF090A0D)
                  else -> Color.White
                },
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }
      }

      val isVavooActive =
        state.selectedCategory == CategoryKeys.VAVOO ||
          PlaylistRepository.VavooSubCategory.fromKey(state.selectedCategory) != null
      if (isVavooActive) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          PlaylistRepository.VavooSubCategory.entries.forEach { sub ->
            val subSelected = state.selectedCategory == sub.categoryKey
            Surface(
              onClick = {
                onUserInteraction()
                onSelectCategory(sub.categoryKey)
              },
              shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(50),
              color =
                when {
                  isReceiverTheme && subSelected -> ReceiverRowFocusStart
                  isReceiverTheme -> ReceiverBadgeBg.copy(alpha = 0.85f)
                  isRichTheme && subSelected -> tokens.cardFocused
                  isRichTheme -> tokens.cardSurface
                  subSelected -> Color.White
                  else -> BroadcastSurfaceElevated
                },
              border =
                BorderStroke(
                  1.dp,
                  when {
                    subSelected && isRichTheme -> tokens.accentPrimary
                    subSelected -> Color.White
                    isReceiverTheme -> ReceiverBorderBlue
                    isRichTheme -> tokens.borderDefault
                    else -> BroadcastBorder
                  },
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("mobile_chip_${sub.categoryKey}"),
            ) {
              Text(
                text = categoryLabel(sub.categoryKey, strings),
                style = MaterialTheme.typography.labelSmall,
                color =
                  when {
                    isReceiverTheme && subSelected -> ReceiverHighlightInk
                    isRichTheme && subSelected -> tokens.cardFocusedInk
                    isRichTheme -> tokens.textPrimary
                    subSelected && !isReceiverTheme -> Color(0xFF090A0D)
                    else -> Color.White
                  },
                fontWeight = if (subSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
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

    val activeId = state.currentChannel?.id
    val activeChannelIndex =
      remember(displayedChannels, activeId) {
        displayedChannels.indexOfFirst { it.id == activeId }.takeIf { it >= 0 }
      }
    val hasActiveInList = activeChannelIndex != null
    val effectiveElevatedIndex =
      if (isReceiverTheme) {
        if (isHeaderFocused) null else (focusedChannelIndex ?: activeChannelIndex)
      } else {
        focusedChannelIndex ?: activeChannelIndex
      }

    if (displayedChannels.isEmpty()) {
      Column(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
      ) {
        Text(
          text =
            if (isReceiverTheme) receiverBannerCategoryLabel(state.selectedCategory, strings)
            else categoryLabel(state.selectedCategory, strings),
          style = MaterialTheme.typography.titleMedium,
          color = if (isRichTheme) tokens.textPrimary else BroadcastTextPrimary,
          fontWeight = FontWeight.Bold,
        )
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
          onUp =
            if (isReceiverTheme) {
              { runCatching { headerFocusRequester.requestFocus() } }
            } else {
              null
            },
          testTag = "empty_category_all_channels_button",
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
        )
      }
    } else {
      val channelContext = LocalContext.current
      @OptIn(ExperimentalFoundationApi::class)
      CompositionLocalProvider(LocalBringIntoViewSpec provides EdgeOnlyBringIntoViewSpec) {
        LazyColumn(
          state = listState,
          contentPadding = PaddingValues(vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(if (isReceiverTheme) 3.dp else 6.dp),
          modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
          itemsIndexed(
            items = displayedChannels,
            key = { _, ch -> ch.id },
            contentType = { _, _ -> "channel_row" },
          ) { index, channel ->
            val isSelected = channel.id == activeId
            val isAnchor = if (hasActiveInList) isSelected else index == 0
            val isFirst = index == 0
            val isLast = index == displayedChannels.lastIndex
            val isPrecedingElevated =
              isReceiverTheme && effectiveElevatedIndex != null && index == effectiveElevatedIndex - 1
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
              channelRowFocusRequesters.getOrPut(channel.id) { FocusRequester() }
            }

            val upFromFirstAction: (() -> Unit)? =
              when {
                isFirst && isReceiverTheme -> {
                  {
                    wrapScope.launch {
                      runCatching { headerFocusRequester.requestFocus() }
                    }
                  }
                }
                isFirst && displayedChannels.size > 1 -> {
                  {
                    wrapScope.launch {
                      listState.scrollToItem(displayedChannels.lastIndex)
                      withFrameNanos { }
                      runCatching { lastChannelFocusRequester.requestFocus() }
                    }
                  }
                }
                else -> null
              }
            val wrapDownAction: (() -> Unit)? =
              when {
                isLast && isReceiverTheme -> {
                  {
                    wrapScope.launch {
                      runCatching { headerFocusRequester.requestFocus() }
                    }
                  }
                }
                isLast && displayedChannels.size > 1 -> {
                  {
                    wrapScope.launch {
                      listState.scrollToItem(0)
                      withFrameNanos { }
                      runCatching { firstChannelFocusRequester.requestFocus() }
                    }
                  }
                }
                else -> null
              }
            val ensureVisibleAction: (() -> Unit)? =
              if (!isFirst) {
                {
                  wrapScope.launch {
                    val prevIdx = (index - 1).coerceAtLeast(0)
                    val layout = listState.layoutInfo
                    val prevVisible = layout.visibleItemsInfo.firstOrNull { it.index == prevIdx }
                    if (prevVisible == null || prevVisible.offset < 0) {
                      listState.scrollToItem(prevIdx)
                    }
                  }
                }
              } else {
                null
              }

            val timeshiftDesc =
              if (hasTimeshift) strings.sidebarTimeshiftOpenDesc(channel.displayName(language)) else null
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

            CleanNexTvChannelRow(
              channelId = channel.id,
              channelNumber = channel.number,
              channelName = channel.displayName(language),
              logoUrl = channel.logoUrl,
              programTitle = programTitleProvider(channel),
              isSelected = isSelected,
              isPrecedingFocused = isPrecedingElevated,
              showSelectedAsElevated = focusedChannelIndex == null && !isHeaderFocused,
              isReceiverElevatedOverride = isReceiverTheme && (effectiveElevatedIndex == index),
              hasTimeshift = hasTimeshift,
              timeshiftIconDesc = timeshiftDesc,
              focusRequester = if (isAnchor) activeChannelFocusRequester else null,
              firstFocusRequester = if (isFirst) firstChannelFocusRequester else null,
              lastFocusRequester = if (isLast) lastChannelFocusRequester else null,
              extraFocusRequester = rowFocusRequester,
              onWrapUpToLast = upFromFirstAction,
              onWrapDownToFirst = wrapDownAction,
              onEnsureVisibleOnUp = ensureVisibleAction,
              onClick = {
                if (isReceiverTheme) {
                  focusedChannelIndex = index
                }
                onUserInteraction()
                onSelectChannelId(channel.id)
              },
              onOpenTimeshift = openTimeshiftAction,
              onSecondLeft = {
                onUserInteraction()
                onSecondDpadLeft()
              },
              onCloseRight =
                if (openTimeshiftAction != null) {
                  openTimeshiftAction
                } else {
                  onCloseSidebar
                },
              onFocused = {
                focusedChannelIndex = index
                UiSoundEffects.playFocusTick(channelContext)
                onUserInteraction()
              },
              onFocusLost = {
                if (!isReceiverTheme && focusedChannelIndex == index) {
                  focusedChannelIndex = null
                }
              },
              testTag = "sidebar_channel_${channel.id}",
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun TimeshiftProgramsPickerContent(
  channel: Channel,
  programs: List<EpgProgram>,
  state: MubasherUiState,
  onBack: () -> Unit,
  onPlayProgram: (EpgProgram) -> Unit,
  onUserInteraction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val context = LocalContext.current
  val tokens = LocalAppThemeTokens.current
  val isRichTheme = tokens.isRichCustomTheme
  val backFocusRequester = remember { FocusRequester() }
  val firstProgramFocusRequester = remember { FocusRequester() }

  LaunchedEffect(channel.id, programs.size) {
    delay(24L)
    if (programs.isNotEmpty()) {
      runCatching { firstProgramFocusRequester.requestFocus() }
    } else {
      runCatching { backFocusRequester.requestFocus() }
    }
  }

  Column(
    modifier = modifier.testTag("sidebar_timeshift_picker_${channel.id}"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    var backFocused by remember { mutableStateOf(false) }
    Surface(
      onClick = onBack,
      shape = if (isRichTheme) tokens.rowShape else RoundedCornerShape(10.dp),
      color =
        when {
          isRichTheme && backFocused -> tokens.cardFocused
          isRichTheme -> tokens.cardElevated
          backFocused -> BroadcastCardFocused
          else -> BroadcastSurfaceElevated
        },
      border =
        BorderStroke(
          if (backFocused) 2.dp else 1.dp,
          when {
            backFocused -> Color.White
            isRichTheme -> tokens.timeshiftColor.copy(alpha = 0.72f)
            else -> BroadcastAmber.copy(alpha = 0.65f)
          },
        ),
      modifier =
        Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .focusRequester(backFocusRequester)
          .onFocusChanged {
            backFocused = it.isFocused
            if (it.isFocused) {
              UiSoundEffects.playFocusTick(context)
              onUserInteraction()
            }
          }
          .onPreviewKeyEvent { event ->
            if (event.type == KeyEventType.KeyDown &&
              (event.key == Key.Back || event.key == Key.Escape || event.key == Key.DirectionLeft)
            ) {
              onBack()
              true
            } else {
              false
            }
          }
          .testTag("timeshift_picker_back_button"),
    ) {
      val backInk =
        if (isRichTheme && backFocused) tokens.cardFocusedInk
        else if (isRichTheme) tokens.textPrimary
        else Color.White
      val accentTint =
        if (isRichTheme && backFocused) tokens.cardFocusedInk
        else if (isRichTheme) tokens.timeshiftColor
        else BroadcastAmber
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          painter = painterResource(R.drawable.ic_schedule),
          contentDescription = null,
          tint = accentTint,
          modifier = Modifier.size(18.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = channel.displayName(language),
            style = MaterialTheme.typography.labelLarge,
            color = backInk,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = strings.sidebarTimeshiftProgramsTitle,
            style = MaterialTheme.typography.labelSmall,
            color = accentTint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = strings.actionClose,
          tint = backInk,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    if (programs.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(16.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = strings.sidebarTimeshiftEmpty,
          style = MaterialTheme.typography.bodyMedium,
          color = if (isRichTheme) tokens.textSecondary else BroadcastTextSecondary,
          modifier = Modifier.testTag("timeshift_picker_empty_text"),
        )
      }
      return
    }

    @OptIn(ExperimentalFoundationApi::class)
    CompositionLocalProvider(LocalBringIntoViewSpec provides EdgeOnlyBringIntoViewSpec) {
      LazyColumn(
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) {
        itemsIndexed(
          items = programs,
          key = { _, prog -> "${prog.startMillis}_${prog.title}" },
        ) { idx, prog ->
          var itemFocused by remember { mutableStateOf(false) }
          val timeRange =
            EpgTimeFormatter.formatTimeRange(prog.startMillis, prog.endMillis, state.epgTimeZoneMode)
          Surface(
            onClick = { onPlayProgram(prog) },
            shape = if (isRichTheme) tokens.rowShape else RoundedCornerShape(10.dp),
            color =
              when {
                isRichTheme && itemFocused -> tokens.cardFocused
                isRichTheme -> tokens.cardSurface
                itemFocused -> BroadcastCardFocused
                else -> BroadcastSurfaceElevated.copy(alpha = 0.72f)
              },
            border =
              BorderStroke(
                width = if (itemFocused) 2.dp else 1.dp,
                color =
                  when {
                    itemFocused -> Color.White
                    isRichTheme -> tokens.borderDefault
                    else -> BroadcastBorder
                  },
              ),
            modifier =
              Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .then(if (idx == 0) Modifier.focusRequester(firstProgramFocusRequester) else Modifier)
                .onFocusChanged {
                  itemFocused = it.isFocused
                  if (it.isFocused) {
                    UiSoundEffects.playFocusTick(context)
                    onUserInteraction()
                  }
                }
                .onPreviewKeyEvent { event ->
                  if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.Back || event.key == Key.Escape || event.key == Key.DirectionLeft)
                  ) {
                    onBack()
                    true
                  } else {
                    false
                  }
                }
                .testTag("timeshift_program_item_${prog.startMillis}"),
          ) {
            val rowInk =
              if (isRichTheme && itemFocused) tokens.cardFocusedInk
              else if (isRichTheme) tokens.textPrimary
              else Color.White
            val subInk =
              if (isRichTheme && itemFocused) tokens.cardFocusedInk.copy(alpha = 0.8f)
              else if (isRichTheme) tokens.textSecondary
              else BroadcastTextSecondary
            val timeTint =
              if (isRichTheme && itemFocused) tokens.cardFocusedInk
              else if (isRichTheme) tokens.timeshiftColor
              else BroadcastAmber
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = if (itemFocused && !isRichTheme) Color.White else timeTint,
                modifier = Modifier.size(18.dp),
              )
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = timeRange,
                  style = MaterialTheme.typography.labelSmall,
                  color = timeTint,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
                Text(
                  text = prog.title,
                  style = MaterialTheme.typography.bodyMedium,
                  color = rowInk,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                if (prog.description.isNotBlank()) {
                  Text(
                    text = prog.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = subInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun SidebarActionChipButton(
  label: String,
  focusRequester: FocusRequester?,
  onClick: () -> Unit,
  onLeft: () -> Unit,
  onRight: () -> Unit,
  onUp: (() -> Unit)? = null,
  testTag: String,
  highlighted: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAppThemeTokens.current
  val isRichTheme = tokens.isRichCustomTheme
  var isFocused by remember { mutableStateOf(false) }
  Surface(
    onClick = onClick,
    shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(10.dp),
    color =
      when {
        isRichTheme && isFocused -> tokens.cardFocused
        isRichTheme && highlighted -> tokens.cardSelected
        isRichTheme -> tokens.cardElevated
        isFocused -> BroadcastCardFocused
        highlighted -> BroadcastCrimson.copy(alpha = 0.24f)
        else -> BroadcastSurfaceElevated
      },
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color =
          when {
            isFocused -> Color.White
            isRichTheme && highlighted -> tokens.accentPrimary
            isRichTheme -> tokens.borderDefault
            highlighted -> BroadcastCrimson
            else -> BroadcastBorder
          },
      ),
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .onFocusChanged { isFocused = it.isFocused }
        .onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyDown) {
            when (event.key) {
              Key.DirectionUp -> {
                if (onUp != null) {
                  onUp()
                  true
                } else {
                  false
                }
              }
              Key.DirectionLeft -> {
                onLeft()
                true
              }
              Key.DirectionRight -> {
                onRight()
                true
              }
              else -> false
            }
          } else {
            false
          }
        }
        .testTag(testTag),
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color =
          if (isRichTheme && isFocused) tokens.cardFocusedInk
          else if (isRichTheme) tokens.textPrimary
          else Color.White,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun RecordingsSidebarContent(
  state: MubasherUiState,
  activeChannelFocusRequester: FocusRequester,
  onPlayRecording: (RecordingItem) -> Unit,
  onDeleteRecording: (String) -> Unit,
  onSelectCategory: (String) -> Unit,
  onSecondDpadLeft: () -> Unit,
  onCloseSidebar: () -> Unit,
  onUserInteraction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val tokens = LocalAppThemeTokens.current
  val isRichTheme = tokens.isRichCustomTheme
  val groupedRecordings =
    remember(state.recordings, language) {
      state.recordings.groupBy { rec ->
        if (language == AppLanguage.ARABIC) {
          rec.channelNameAr.ifBlank { rec.channelNameEn }
        } else {
          rec.channelNameEn.ifBlank { rec.channelNameAr }
        }
      }
    }

  LaunchedEffect(state.recordings.size, state.isSidebarVisible, state.isPlaylistDrawerVisible) {
    if (state.isSidebarVisible && !state.isPlaylistDrawerVisible) {
      delay(24L)
      runCatching { activeChannelFocusRequester.requestFocus() }
    }
  }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Always expose quick exit/switch controls on both TV & phone so Recordings never traps navigation
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      var backFocused by remember { mutableStateOf(false) }
      Surface(
        onClick = {
          onUserInteraction()
          onSelectCategory(CategoryKeys.ALL)
        },
        shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(10.dp),
        color =
          when {
            isRichTheme && backFocused -> tokens.cardFocused
            isRichTheme -> tokens.cardElevated
            backFocused -> BroadcastCardFocused
            else -> BroadcastSurfaceElevated
          },
        border =
          BorderStroke(
            if (backFocused) 2.dp else 1.dp,
            if (backFocused) Color.White else if (isRichTheme) tokens.borderDefault else BroadcastBorder,
          ),
        modifier =
          Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .onFocusChanged { backFocused = it.isFocused }
            .onPreviewKeyEvent { event ->
              if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionLeft) {
                onSecondDpadLeft()
                true
              } else {
                false
              }
            }
            .testTag("recordings_back_to_all_button"),
      ) {
        Text(
          text = strings.allChannelsCategory,
          style = MaterialTheme.typography.labelMedium,
          color =
            if (isRichTheme && backFocused) tokens.cardFocusedInk
            else if (isRichTheme) tokens.textPrimary
            else Color.White,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        )
      }

      var catFocused by remember { mutableStateOf(false) }
      Surface(
        onClick = {
          onUserInteraction()
          onSecondDpadLeft()
        },
        shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(10.dp),
        color =
          when {
            isRichTheme && catFocused -> tokens.cardFocused
            isRichTheme -> tokens.cardElevated
            catFocused -> BroadcastCardFocused
            else -> BroadcastSurfaceElevated
          },
        border =
          BorderStroke(
            if (catFocused) 2.dp else 1.dp,
            if (catFocused) Color.White else if (isRichTheme) tokens.borderDefault else BroadcastBorder,
          ),
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .onFocusChanged { catFocused = it.isFocused }
            .testTag("recordings_categories_button"),
      ) {
        Text(
          text = strings.categoriesHeader,
          style = MaterialTheme.typography.labelMedium,
          color =
            if (isRichTheme && catFocused) tokens.cardFocusedInk
            else if (isRichTheme) tokens.accentPrimary
            else BroadcastOrange,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        )
      }

      var closeFocused by remember { mutableStateOf(false) }
      Surface(
        onClick = onCloseSidebar,
        shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(10.dp),
        color =
          when {
            isRichTheme && closeFocused -> tokens.cardFocused
            isRichTheme -> tokens.cardElevated
            closeFocused -> BroadcastCardFocused
            else -> BroadcastSurfaceElevated
          },
        border =
          BorderStroke(
            if (closeFocused) 2.dp else 1.dp,
            if (closeFocused) Color.White else if (isRichTheme) tokens.borderDefault else BroadcastBorder,
          ),
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .onFocusChanged { closeFocused = it.isFocused }
            .testTag("recordings_close_button"),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = strings.actionClose,
            tint =
              if (isRichTheme && closeFocused) tokens.cardFocusedInk
              else if (isRichTheme) tokens.textPrimary
              else Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    if (state.recordings.isEmpty()) {
      Column(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
      ) {
        Text(
          text = strings.noRecordingsMessage,
          style = MaterialTheme.typography.bodyMedium,
          color = if (isRichTheme) tokens.textSecondary else BroadcastTextSecondary,
        )
        SidebarActionChipButton(
          label = strings.allChannelsCategory,
          focusRequester = activeChannelFocusRequester,
          highlighted = true,
          onClick = {
            onUserInteraction()
            onSelectCategory(CategoryKeys.ALL)
          },
          onLeft = {
            onUserInteraction()
            onSecondDpadLeft()
          },
          onRight = onCloseSidebar,
          testTag = "recordings_empty_all_channels_button",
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
          testTag = "recordings_empty_categories_button",
        )
      }
      return
    }

  val recContext = LocalContext.current
  val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
  @OptIn(ExperimentalFoundationApi::class)
  CompositionLocalProvider(LocalBringIntoViewSpec provides EdgeOnlyBringIntoViewSpec) {
    LazyColumn(
      contentPadding = PaddingValues(vertical = 4.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth().weight(1f),
    ) {
      var globalIndex = 0
      groupedRecordings.forEach { (channelHeader, items) ->
        item(key = "rec_header_$channelHeader", contentType = "rec_header") {
          Text(
            text = "$channelHeader (${items.size})",
            style = MaterialTheme.typography.labelMedium,
            color = if (isRichTheme) tokens.accentPrimary else BroadcastOrange,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
          )
        }
        itemsIndexed(
          items = items,
          key = { _, rec -> rec.id },
          contentType = { _, _ -> "rec_row" },
        ) { _, rec ->
          val isAnchor = globalIndex == 0
          globalIndex++
          val isPlayingThis = state.playingRecording?.id == rec.id
          var isCardFocused by remember { mutableStateOf(false) }
          var isDeleteFocused by remember { mutableStateOf(false) }
          val cardFocusRequester = remember(rec.id) { FocusRequester() }
          val deleteFocusRequester = remember(rec.id) { FocusRequester() }
          val durSec = (rec.durationMillis / 1000L).coerceAtLeast(1L)
          val durStr = String.format(Locale.US, "%02d:%02d", durSec / 60L, durSec % 60L)
          val sizeMb = String.format(Locale.US, "%.1f MB", rec.fileSizeBytes / (1024f * 1024f))
          val dateStr = EpgTimeFormatter.formatDateTime(rec.startMillis, state.epgTimeZoneMode)
          val rowShape = if (isRichTheme) tokens.rowShape else RoundedCornerShape(12.dp)

          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(rowShape)
                .background(
                  when {
                    isRichTheme && isCardFocused -> tokens.cardFocused
                    isRichTheme && isPlayingThis -> tokens.cardSelected
                    isRichTheme -> tokens.cardSurface
                    isCardFocused -> BroadcastCardFocused
                    isPlayingThis -> Color.White.copy(alpha = 0.12f)
                    else -> BroadcastSurfaceElevated.copy(alpha = 0.65f)
                  }
                )
                .border(
                  width = if (isCardFocused) 2.dp else if (isDeleteFocused) 1.5.dp else 1.dp,
                  color =
                    when {
                      isCardFocused -> Color.White
                      isDeleteFocused -> BroadcastCrimson
                      isPlayingThis -> if (isRichTheme) tokens.accentPrimary else BroadcastEmerald
                      isRichTheme -> tokens.borderDefault
                      else -> BroadcastBorder
                    },
                  shape = rowShape,
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier =
                Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .focusRequester(cardFocusRequester)
                  .then(if (isAnchor) Modifier.focusRequester(activeChannelFocusRequester) else Modifier)
                  .focusProperties {
                    if (isRtl) left = deleteFocusRequester else right = deleteFocusRequester
                  }
                  .onFocusChanged {
                    isCardFocused = it.isFocused
                    if (it.isFocused) {
                      UiSoundEffects.playFocusTick(recContext)
                      onUserInteraction()
                    }
                  }
                  .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                      when (event.key) {
                        Key.DirectionLeft -> {
                          if (isRtl) {
                            runCatching { deleteFocusRequester.requestFocus() }
                          } else {
                            onSecondDpadLeft()
                          }
                          true
                        }
                        Key.DirectionRight -> {
                          if (isRtl) {
                            onCloseSidebar()
                          } else {
                            runCatching { deleteFocusRequester.requestFocus() }
                          }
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
                      onUserInteraction()
                      onPlayRecording(rec)
                      true
                    } else {
                      false
                    }
                  }
                  .focusable()
                  .clickable {
                    onUserInteraction()
                    onPlayRecording(rec)
                  }
                  .padding(horizontal = 4.dp, vertical = 4.dp)
                  .testTag("recording_item_${rec.id}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val playBoxShape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(8.dp)
              Box(
                modifier =
                  Modifier
                    .size(32.dp)
                    .clip(playBoxShape)
                    .background(
                      when {
                        isRichTheme && isCardFocused -> tokens.cardFocusedInk.copy(alpha = 0.14f)
                        isRichTheme && isPlayingThis -> tokens.accentPrimary.copy(alpha = 0.24f)
                        isRichTheme -> tokens.cardElevated
                        isPlayingThis -> BroadcastEmerald.copy(alpha = 0.24f)
                        else -> BroadcastSurface
                      }
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  tint =
                    when {
                      isRichTheme && isCardFocused -> tokens.cardFocusedInk
                      isRichTheme && isPlayingThis -> tokens.accentPrimary
                      isPlayingThis -> BroadcastEmerald
                      isRichTheme -> tokens.textPrimary
                      else -> Color.White
                    },
                  modifier = Modifier.size(18.dp),
                )
              }
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = rec.programTitle.ifBlank { channelHeader },
                  style = MaterialTheme.typography.bodyMedium,
                  color =
                    if (isRichTheme && isCardFocused) tokens.cardFocusedInk
                    else if (isRichTheme) tokens.textPrimary
                    else Color.White,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "$dateStr • $durStr • ${rec.qualityLabel.ifBlank { "TS" }} • $sizeMb",
                  style = MaterialTheme.typography.labelSmall,
                  color =
                    if (isRichTheme && isCardFocused) tokens.cardFocusedInk.copy(alpha = 0.78f)
                    else if (isRichTheme) tokens.textSecondary
                    else BroadcastTextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Surface(
              onClick = {
                onUserInteraction()
                onDeleteRecording(rec.id)
              },
              shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(10.dp),
              color =
                when {
                  isDeleteFocused -> BroadcastCrimson.copy(alpha = 0.30f)
                  isRichTheme -> tokens.cardElevated
                  else -> BroadcastSurface
                },
              border =
                BorderStroke(
                  width = if (isDeleteFocused) 2.dp else 1.dp,
                  color =
                    if (isDeleteFocused) Color.White
                    else if (isRichTheme) tokens.borderDefault
                    else BroadcastBorder,
                ),
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .size(48.dp)
                  .focusRequester(deleteFocusRequester)
                  .focusProperties {
                    if (isRtl) right = cardFocusRequester else left = cardFocusRequester
                  }
                  .onFocusChanged {
                    isDeleteFocused = it.isFocused
                    if (it.isFocused) {
                      UiSoundEffects.playFocusTick(recContext)
                      onUserInteraction()
                    }
                  }
                  .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                      when (event.key) {
                        Key.DirectionLeft -> {
                          if (isRtl) {
                            onSecondDpadLeft()
                            true
                          } else {
                            runCatching { cardFocusRequester.requestFocus() }
                            true
                          }
                        }
                        Key.DirectionRight -> {
                          if (isRtl) {
                            runCatching { cardFocusRequester.requestFocus() }
                            true
                          } else {
                            onCloseSidebar()
                            true
                          }
                        }
                        else -> false
                      }
                    } else {
                      false
                    }
                  }
                  .testTag("delete_recording_${rec.id}"),
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                  imageVector = Icons.Rounded.Delete,
                  contentDescription = strings.actionDelete,
                  tint = if (isDeleteFocused) Color.White else BroadcastCrimson,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }
    }
  }
  }
}

internal fun categoryLabel(category: String, strings: com.example.i18n.AppStrings): String =
  when (category) {
    CategoryKeys.ALL -> strings.allChannelsCategory
    CategoryKeys.FAVORITES -> strings.favoritesCategory
    CategoryKeys.RECORDINGS -> strings.recordingsCategory
    CategoryKeys.NEWS -> strings.newsCategory
    CategoryKeys.SNRT_MAROC -> strings.snrtMarocCategory
    CategoryKeys.FRANCE_TNT -> strings.franceTntCategory
    CategoryKeys.VAVOO -> strings.vavooCategory
    CategoryKeys.VAVOO_GENERAL -> strings.vavooSubGeneral
    CategoryKeys.VAVOO_CANAL_PLUS -> strings.vavooSubCanalPlus
    CategoryKeys.VAVOO_CANAL_LIVE -> strings.vavooSubCanalLive
    CategoryKeys.VAVOO_SPORTS -> strings.vavooSubSports
    CategoryKeys.VAVOO_ENFANTS -> strings.vavooSubEnfants
    CategoryKeys.VAVOO_MUSIQUE -> strings.vavooSubMusique
    CategoryKeys.VAVOO_DOCUMENTAIRES -> strings.vavooSubDocumentaires
    else -> category
  }

internal fun receiverBannerCategoryLabel(
  category: String,
  strings: com.example.i18n.AppStrings,
): String =
  when (category) {
    CategoryKeys.ALL -> "vavoo"
    else -> categoryLabel(category, strings)
  }

internal fun buildReceiverHeaderCategories(
  availableCategories: List<String>,
  selectedCategory: String = CategoryKeys.ALL,
  hasRecordings: Boolean,
): List<String> {
  val isInsideVavoo =
    selectedCategory == CategoryKeys.VAVOO ||
      PlaylistRepository.VavooSubCategory.fromKey(selectedCategory) != null
  if (isInsideVavoo) {
    return PlaylistRepository.VavooSubCategory.entries.map { it.categoryKey }
  }
  return availableCategories
    .filter { cat ->
      cat != CategoryKeys.VAVOO &&
        (cat != CategoryKeys.RECORDINGS || hasRecordings)
    }
    .ifEmpty { listOf(CategoryKeys.ALL) }
}

internal fun stepHeaderCategory(
  categories: List<String>,
  currentCategory: String,
  delta: Int,
): String {
  if (categories.isEmpty()) return CategoryKeys.ALL
  val idx = categories.indexOfFirst { it.equals(currentCategory, ignoreCase = true) }
  val startIdx = if (idx >= 0) idx else 0
  val nextIdx = ((startIdx + delta) % categories.size + categories.size) % categories.size
  return categories[nextIdx]
}

@Composable
private fun CleanNexTvChannelRow(
  channelId: String,
  channelNumber: Int,
  channelName: String,
  logoUrl: String,
  programTitle: String,
  isSelected: Boolean,
  isPrecedingFocused: Boolean = false,
  showSelectedAsElevated: Boolean = false,
  isReceiverElevatedOverride: Boolean = false,
  hasTimeshift: Boolean,
  timeshiftIconDesc: String?,
  focusRequester: FocusRequester?,
  firstFocusRequester: FocusRequester?,
  lastFocusRequester: FocusRequester?,
  extraFocusRequester: FocusRequester? = null,
  onWrapUpToLast: (() -> Unit)?,
  onWrapDownToFirst: (() -> Unit)?,
  onEnsureVisibleOnUp: (() -> Unit)?,
  onClick: () -> Unit,
  onOpenTimeshift: (() -> Unit)?,
  onSecondLeft: () -> Unit,
  onCloseRight: () -> Unit,
  onFocused: () -> Unit,
  onFocusLost: () -> Unit = {},
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val isReceiverTheme = LocalAppThemeMode.current == AppThemeMode.RECEIVER
  val receiverStyle = LocalReceiverThemeStyle.current
  val tokens = LocalAppThemeTokens.current
  val isRichTheme = tokens.isRichCustomTheme
  var isFocused by remember { mutableStateOf(false) }
  val isReceiverElevated = if (isReceiverTheme) isReceiverElevatedOverride else false
  val receiverHighlightColor = Color(receiverStyle.highlightTextColorArgb)
  val receiverNameColor = Color(receiverStyle.channelNameColorArgb)
  val receiverEpgColor = Color(receiverStyle.epgColorArgb)

  val scale by animateFloatAsState(
    targetValue =
      when {
        isReceiverElevated -> 1.036f
        isRichTheme && isFocused -> tokens.focusScale
        else -> 1f
      },
    animationSpec = tween(durationMillis = 120),
    label = "channel_row_scale",
  )

  val borderColor =
    when {
      isReceiverTheme -> Color.Transparent
      isRichTheme ->
        when {
          isFocused -> tokens.borderFocused
          isSelected -> tokens.borderSelected
          else -> tokens.borderDefault
        }
      else ->
        when {
          isFocused -> Color.White
          isSelected -> Color.White.copy(alpha = 0.65f)
          else -> BroadcastBorder.copy(alpha = 0.45f)
        }
    }

  val rowBgModifier =
    if (isReceiverTheme) {
      val brush =
        when {
          // Raised selected row with transparent left and right ends
          isReceiverElevated ->
            Brush.horizontalGradient(
              0.0f to Color.Transparent,
              0.08f to ReceiverRowFocusEnd.copy(alpha = 0.85f),
              0.24f to ReceiverRowFocusStart,
              0.52f to ReceiverRowFocusCenter,
              0.80f to ReceiverRowFocusEnd,
              0.93f to ReceiverRowFocusEnd.copy(alpha = 0.52f),
              1.0f to Color.Transparent,
            )
          // Row immediately preceding the selected row: 100% opaque cobalt blue (no transparency)
          isPrecedingFocused ->
            Brush.horizontalGradient(
              0.0f to ReceiverRowPrecedingStart,
              0.55f to ReceiverRowPrecedingEnd,
              1.0f to ReceiverRowPrecedingStart,
            )
          // Currently playing channel while focus is elsewhere
          isSelected ->
            Brush.horizontalGradient(
              0.0f to ReceiverRowActiveStart,
              0.68f to ReceiverRowActiveEnd,
              1.0f to Color.Transparent,
            )
          // Standard semi-transparent cobalt row fading smoothly toward transparent end
          else ->
            Brush.horizontalGradient(
              0.0f to ReceiverRowBg,
              0.68f to ReceiverRowBgMid,
              1.0f to Color.Transparent,
            )
        }
      Modifier
        .background(brush)
        .drawBehind {
          when {
            isReceiverElevated -> {
              // Subtle stepped shadow & glowing horizontal sheen hairlines fading cleanly to transparent ends
              val shadowBrush =
                Brush.horizontalGradient(
                  0.0f to Color.Transparent,
                  0.14f to Color(0x66020B20),
                  0.86f to Color(0x66020B20),
                  1.0f to Color.Transparent,
                )
              drawRect(
                brush = shadowBrush,
                topLeft = Offset(0f, size.height - 2.dp.toPx()),
                size = Size(size.width, 4.dp.toPx()),
              )
              val topGlowBrush =
                Brush.horizontalGradient(
                  0.0f to Color.Transparent,
                  0.10f to Color(0xD9FFFFFF),
                  0.52f to Color.White,
                  0.90f to Color(0xD9FFFFFF),
                  1.0f to Color.Transparent,
                )
              drawRect(
                brush = topGlowBrush,
                topLeft = Offset.Zero,
                size = Size(size.width, 1.5.dp.toPx()),
              )
              val bottomEdgeBrush =
                Brush.horizontalGradient(
                  0.0f to Color.Transparent,
                  0.12f to ReceiverRowFocusBorder,
                  0.88f to ReceiverRowFocusBorder,
                  1.0f to Color.Transparent,
                )
              drawRect(
                brush = bottomEdgeBrush,
                topLeft = Offset(0f, size.height - 1.5.dp.toPx()),
                size = Size(size.width, 1.5.dp.toPx()),
              )
            }
            isPrecedingFocused -> {
              // Crisp solid dark bottom ledge separating opaque row (index - 1) from raised row
              drawRect(
                color = Color(0xFF0A0D12),
                topLeft = Offset(0f, size.height - 2.dp.toPx()),
                size = Size(size.width, 2.dp.toPx()),
              )
            }
          }
        }
    } else if (isRichTheme) {
      val containerColor =
        when {
          isFocused -> tokens.cardFocused
          isSelected -> tokens.cardSelected
          else -> tokens.cardSurface
        }
      Modifier
        .background(containerColor)
        .drawBehind {
          if (isFocused && tokens.showAccentHairline) {
            drawRect(
              brush = tokens.accentHairlineBrush,
              topLeft = Offset.Zero,
              size = Size(size.width, 1.5.dp.toPx()),
            )
          }
        }
    } else {
      val containerColor =
        when {
          isFocused -> BroadcastCardFocused
          isSelected -> Color.White.copy(alpha = 0.10f)
          else -> BroadcastSurfaceElevated.copy(alpha = 0.60f)
        }
      Modifier.background(containerColor)
    }

  val cornerShape =
    when {
      isReceiverTheme -> RoundedCornerShape(0.dp)
      isRichTheme -> tokens.rowShape
      else -> RoundedCornerShape(12.dp)
    }

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .zIndex(
          when {
            isReceiverElevated -> 6f
            isPrecedingFocused -> 2f
            isRichTheme && isFocused -> 4f
            else -> 0f
          }
        )
        .padding(horizontal = 0.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = if (isReceiverElevated) 1.07f else scale
          translationY = if (isReceiverElevated) -2.dp.toPx() else 0f
        }
        .heightIn(min = if (isReceiverTheme) 58.dp else 66.dp)
        .minimumInteractiveComponentSize()
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .then(if (firstFocusRequester != null) Modifier.focusRequester(firstFocusRequester) else Modifier)
        .then(if (lastFocusRequester != null) Modifier.focusRequester(lastFocusRequester) else Modifier)
        .then(if (extraFocusRequester != null) Modifier.focusRequester(extraFocusRequester) else Modifier)
        .onFocusChanged {
          val gained = if (isReceiverTheme) it.hasFocus else it.isFocused
          isFocused = gained
          if (gained) {
            onFocused()
          } else {
            onFocusLost()
          }
        }
        .onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyDown) {
            when (event.key) {
              Key.DirectionUp -> {
                if (onWrapUpToLast != null) {
                  onWrapUpToLast()
                  true
                } else {
                  onEnsureVisibleOnUp?.invoke()
                  false
                }
              }
              Key.DirectionDown -> {
                if (onWrapDownToFirst != null) {
                  onWrapDownToFirst()
                  true
                } else {
                  false
                }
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
        .onKeyEvent { event ->
          if (
            event.type == KeyEventType.KeyUp &&
              (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
          ) {
            onClick()
            true
          } else {
            false
          }
        }
        .then(if (!isReceiverTheme) Modifier.focusable() else Modifier)
        .then(if (!isReceiverTheme) Modifier.clip(cornerShape) else Modifier)
        .then(rowBgModifier)
        .then(
          if (!isReceiverTheme) Modifier.border(if (isFocused) 2.dp else 1.dp, borderColor, cornerShape)
          else Modifier
        )
        .clickable(onClick = onClick)
        .padding(
          start = if (isReceiverTheme) 12.dp else 10.dp,
          top = if (isReceiverTheme) 7.dp else 9.dp,
          end = if (isReceiverTheme) 16.dp else 10.dp,
          bottom = if (isReceiverTheme) 7.dp else 9.dp,
        )
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(if (isReceiverTheme) 8.dp else 10.dp),
  ) {
    if (isReceiverTheme) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Box(
          modifier = Modifier.size(16.dp),
          contentAlignment = Alignment.Center,
        ) {
          if (isSelected) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = if (isReceiverElevated) receiverHighlightColor else ReceiverHeaderArrowBg,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        Text(
          text = channelNumber.coerceAtLeast(1).toString().padStart(4, '0'),
          style = MaterialTheme.typography.labelLarge,
          color = if (isReceiverElevated) receiverHighlightColor else Color.White,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 15.sp,
        )
      }
    } else if (isRichTheme) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val indicatorTint = if (isFocused) tokens.cardFocusedInk else tokens.accentPrimary
        when (tokens.activeIndicatorStyle) {
          ThemeActiveIndicatorStyle.CINEMA_GOLD_BAR ->
            Box(
              modifier =
                Modifier
                  .size(width = 3.5.dp, height = 30.dp)
                  .clip(RoundedCornerShape(50))
                  .background(if (isSelected || isFocused) indicatorTint else Color.Transparent),
            )
          ThemeActiveIndicatorStyle.NEON_PULSE_DOT ->
            Box(
              modifier =
                Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(if (isSelected || isFocused) indicatorTint else Color.Transparent),
            )
          ThemeActiveIndicatorStyle.AURORA_PILL ->
            Box(
              modifier =
                Modifier
                  .size(width = 4.dp, height = 26.dp)
                  .clip(CircleShape)
                  .background(if (isSelected || isFocused) indicatorTint else Color.Transparent),
            )
          else -> Unit
        }
        Box(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .background(
                when {
                  isFocused -> tokens.cardFocusedInk.copy(alpha = 0.16f)
                  isSelected -> tokens.accentPrimary.copy(alpha = 0.22f)
                  else -> tokens.cardElevated
                }
              )
              .padding(horizontal = 6.dp, vertical = 3.dp),
        ) {
          Text(
            text = channelNumber.coerceAtLeast(1).toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelSmall,
            color =
              when {
                isFocused -> tokens.cardFocusedInk
                isSelected -> tokens.accentPrimary
                else -> tokens.textSecondary
              },
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }
    }

    if (isReceiverTheme) {
      ChannelLogoBadge(
        logoUrl = logoUrl,
        channelName = channelName,
        width = 54.dp,
        height = 36.dp,
        cornerRadius = 4.dp,
        innerPadding = 0.dp,
        isCircular = false,
        isHighlighted = isReceiverElevated || isSelected,
        transparentBackground = true,
      )
    } else if (isRichTheme) {
      ChannelLogoBadge(
        logoUrl = logoUrl,
        channelName = channelName,
        size = 42.dp,
        cornerRadius = tokens.logoCornerRadius,
        shapeOverride = tokens.logoShape,
        isCircular = false,
        isHighlighted = isFocused || isSelected,
        borderColorOverride =
          when {
            isFocused -> tokens.cardFocusedInk
            isSelected -> tokens.accentPrimary
            else -> tokens.borderDefault
          },
        transparentBackground = tokens.logoTransparentBg,
      )
    } else {
      ChannelLogoBadge(
        logoUrl = logoUrl,
        channelName = channelName,
        size = 44.dp,
        isCircular = true,
        isHighlighted = isFocused || isSelected,
      )
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = channelName,
        style = MaterialTheme.typography.titleMedium,
        color =
          when {
            isReceiverElevated -> receiverHighlightColor
            isReceiverTheme -> receiverNameColor
            isRichTheme && isFocused -> tokens.cardFocusedInk
            isRichTheme -> tokens.textPrimary
            else -> Color.White
          },
        fontWeight = if (isReceiverTheme) FontWeight.ExtraBold else FontWeight.Bold,
        fontSize =
          when {
            isReceiverElevated -> receiverStyle.highlightNameSizeSp.sp
            isReceiverTheme -> receiverStyle.channelNameSizeSp.sp
            isRichTheme -> (15f * tokens.fontScaleMultiplier).sp
            else -> 15.sp
          },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = programTitle,
        style = MaterialTheme.typography.bodySmall,
        color =
          when {
            isReceiverElevated -> receiverHighlightColor.copy(alpha = 0.88f)
            isReceiverTheme -> receiverEpgColor
            isRichTheme && isFocused -> tokens.cardFocusedInk.copy(alpha = 0.82f)
            isRichTheme -> tokens.textSecondary
            isFocused -> Color.White.copy(alpha = 0.96f)
            else -> BroadcastTextSecondary
          },
        fontSize =
          when {
            isReceiverTheme -> receiverStyle.epgSizeSp.sp
            isRichTheme -> (12f * tokens.fontScaleMultiplier).sp
            else -> MaterialTheme.typography.bodySmall.fontSize
          },
        fontWeight = if (isReceiverElevated) FontWeight.SemiBold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    if (isReceiverTheme) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.padding(end = 6.dp),
      ) {
        if (hasTimeshift && onOpenTimeshift != null) {
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(8.dp))
                  .focusProperties { canFocus = false }
                  .clickable(onClick = onOpenTimeshift)
                  .padding(horizontal = 3.dp, vertical = 4.dp)
                  .testTag("sidebar_timeshift_btn_${channelId}"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                painter = painterResource(R.drawable.ic_schedule),
                contentDescription = timeshiftIconDesc,
                tint = if (isReceiverElevated) receiverHighlightColor else ReceiverAccentGold,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(
                if (isReceiverElevated) receiverHighlightColor.copy(alpha = 0.14f)
                else ReceiverBadgeBg.copy(alpha = 0.92f)
              )
              .border(
                1.dp,
                if (isReceiverElevated) receiverHighlightColor else ReceiverBadgeBorder,
                RoundedCornerShape(4.dp),
              )
              .padding(horizontal = 5.dp, vertical = 2.dp),
        ) {
          Text(
            text = "HD",
            style = MaterialTheme.typography.labelSmall,
            color = if (isReceiverElevated) receiverHighlightColor else Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
          )
        }
      }
    } else if (hasTimeshift && onOpenTimeshift != null) {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .clip(if (isRichTheme) tokens.pillShape else RoundedCornerShape(8.dp))
              .clickable(onClick = onOpenTimeshift)
              .padding(horizontal = 4.dp, vertical = 6.dp)
              .testTag("sidebar_timeshift_btn_${channelId}"),
          contentAlignment = Alignment.Center,
        ) {
          val tsTint =
            when {
              isRichTheme && isFocused -> tokens.cardFocusedInk
              isRichTheme -> tokens.timeshiftColor
              isFocused -> Color.White
              else -> BroadcastAmber
            }
          Row(
            horizontalArrangement = Arrangement.spacedBy(1.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_schedule),
              contentDescription = timeshiftIconDesc,
              tint = tsTint,
              modifier = Modifier.size(15.dp),
            )
            Icon(
              painter = painterResource(R.drawable.ic_chevron_right),
              contentDescription = null,
              tint = tsTint,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun PlaylistCategoryDrawer(
  playlists: List<PlaylistSource>,
  activePlaylistId: String,
  categories: List<String>,
  selectedCategory: String,
  drawerFocusRequester: FocusRequester,
  channelListFocusRequester: FocusRequester,
  showCompactBackButton: Boolean,
  onSelectPlaylist: (String) -> Unit,
  onSelectCategory: (String) -> Unit,
  onStepBackToChannels: () -> Unit,
  onOpenSettings: () -> Unit,
  onUserInteraction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val isReceiverTheme = LocalAppThemeMode.current == AppThemeMode.RECEIVER
  val tokens = LocalAppThemeTokens.current
  val isRichTheme = tokens.isRichCustomTheme
  val isVavooSelected =
    selectedCategory == CategoryKeys.VAVOO ||
      PlaylistRepository.VavooSubCategory.fromKey(selectedCategory) != null
  var isVavooExpanded by remember { mutableStateOf(isVavooSelected) }
  val drawerWrapScope = rememberCoroutineScope()
  val firstVavooSubFocusRequester = remember { FocusRequester() }
  val topCategories =
    remember(categories) {
      categories.filterNot {
        it == CategoryKeys.ALL || it == CategoryKeys.VAVOO
      }
    }

  val drawerBgModifier =
    when {
      isReceiverTheme ->
        Modifier.background(Brush.verticalGradient(listOf(ReceiverPanelTop, ReceiverPanelBottom)))
      isRichTheme ->
        Modifier
          .background(tokens.sidebarBrush)
          .border(1.dp, tokens.borderSelected)
      else ->
        Modifier
          .background(Color(0xF5090A0D))
          .border(1.dp, BroadcastBorder)
    }

  @OptIn(ExperimentalFoundationApi::class)
  CompositionLocalProvider(LocalBringIntoViewSpec provides EdgeOnlyBringIntoViewSpec) {
    Column(
      modifier =
        modifier
          .widthIn(min = 230.dp, max = 278.dp)
          .fillMaxHeight()
          .then(drawerBgModifier)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 12.dp, vertical = 14.dp)
          .verticalScroll(rememberScrollState())
          .focusGroup()
          .testTag("playlist_category_drawer"),
      verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
    if (isRichTheme && tokens.showAccentHairline) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(2.5.dp)
            .clip(RoundedCornerShape(50))
            .background(tokens.accentHairlineBrush)
      )
    }
    if (showCompactBackButton) {
      Surface(
        onClick = {
          isVavooExpanded = false
          onUserInteraction()
          onStepBackToChannels()
        },
        shape = if (isRichTheme) tokens.pillShape else RoundedCornerShape(10.dp),
        color =
          when {
            isReceiverTheme -> ReceiverHeaderStart
            isRichTheme -> tokens.cardElevated
            else -> BroadcastSurfaceElevated
          },
        border =
          BorderStroke(
            1.dp,
            when {
              isReceiverTheme -> ReceiverRowFocusBorder
              isRichTheme -> tokens.borderSelected
              else -> BroadcastBorder
            },
          ),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("drawer_back_to_channels_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = strings.actionChannels,
            style = MaterialTheme.typography.labelLarge,
            color = if (isRichTheme) tokens.textPrimary else Color.White,
            fontWeight = FontWeight.Bold,
          )
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = strings.actionClose,
            tint = if (isRichTheme) tokens.accentPrimary else Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    if (isReceiverTheme) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.horizontalGradient(listOf(ReceiverHeaderStart, ReceiverHeaderEnd)))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = strings.categoriesHeader,
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
          fontWeight = FontWeight.ExtraBold,
        )
      }
    } else if (isRichTheme) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(tokens.pillShape)
            .background(tokens.cardElevated)
            .border(1.dp, tokens.borderDefault, tokens.pillShape)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = strings.categoriesHeader,
          style = MaterialTheme.typography.labelLarge,
          color = tokens.accentPrimary,
          fontWeight = FontWeight.ExtraBold,
        )
      }
    }

    Text(
      text = strings.customPlaylistsHeader,
      style = MaterialTheme.typography.labelMedium,
      color = if (isRichTheme) tokens.textSecondary else Color.White,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 6.dp),
    )

    playlists.forEach { source ->
      val isActive = source.id == activePlaylistId
      DrawerItemRow(
        label = source.name,
        isSelected = isActive,
        iconPainter = painterResource(R.drawable.ic_playlist_play),
        focusRequester = if (isActive) drawerFocusRequester else null,
        channelListFocusRequester = channelListFocusRequester,
        onStepRight = {
          onStepBackToChannels()
        },
        onClick = {
          isVavooExpanded = false
          onUserInteraction()
          onSelectPlaylist(source.id)
        },
        onFocused = {
          isVavooExpanded = false
          onUserInteraction()
        },
        testTag = "drawer_playlist_${source.id}",
      )
    }

    HorizontalDivider(
      color =
        when {
          isReceiverTheme -> ReceiverBorderBlue.copy(alpha = 0.55f)
          isRichTheme -> tokens.borderDefault
          else -> BroadcastBorder
        },
      modifier = Modifier.padding(vertical = 6.dp),
    )

    // 1. All Channels
    DrawerItemRow(
      label = strings.allChannelsCategory,
      isSelected = selectedCategory == CategoryKeys.ALL,
      iconPainter = painterResource(R.drawable.ic_playlist_play),
      focusRequester = null,
      channelListFocusRequester = channelListFocusRequester,
      onStepRight = {
        onStepBackToChannels()
      },
      onClick = {
        isVavooExpanded = false
        onUserInteraction()
        onSelectCategory(CategoryKeys.ALL)
      },
      onFocused = {
        isVavooExpanded = false
        onUserInteraction()
      },
      testTag = "drawer_category_${CategoryKeys.ALL}",
    )

    // 2. Top-level categories: Favorites, Recordings, News, Moroccan TV, France TNT (+ any custom groups)
    topCategories.forEach { category ->
      val isSelected = category == selectedCategory
      val label = categoryLabel(category, strings)
      DrawerItemRow(
        label = label,
        isSelected = isSelected,
        iconPainter =
          when (category) {
            CategoryKeys.FAVORITES -> rememberVectorPainter(Icons.Rounded.Star)
            CategoryKeys.RECORDINGS -> painterResource(R.drawable.ic_schedule)
            else -> null
          },
        iconTint =
          when (category) {
            CategoryKeys.FAVORITES -> if (isRichTheme) tokens.timeshiftColor else BroadcastAmber
            CategoryKeys.RECORDINGS -> if (isRichTheme) tokens.liveDotColor else BroadcastLiveDot
            else -> if (isRichTheme) tokens.textPrimary else Color.White
          },
        focusRequester = null,
        channelListFocusRequester = channelListFocusRequester,
        onStepRight = {
          onStepBackToChannels()
        },
        onClick = {
          isVavooExpanded = false
          onUserInteraction()
          onSelectCategory(category)
        },
        onFocused = {
          isVavooExpanded = false
          onUserInteraction()
        },
        testTag = "drawer_category_$category",
      )
    }

    // 3. Expandable Vavoo category with 7 structured sub-categories
    DrawerItemRow(
      label = strings.vavooCategory,
      isSelected = isVavooSelected && !isVavooExpanded,
      iconPainter = rememberVectorPainter(Icons.Rounded.Menu),
      trailingIconPainter =
        rememberVectorPainter(
          if (isVavooExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown
        ),
      focusRequester = null,
      channelListFocusRequester = channelListFocusRequester,
      onStepRight = {
        onStepBackToChannels()
      },
      onClick = {
        val willExpand = !isVavooExpanded
        isVavooExpanded = willExpand
        onUserInteraction()
        if (willExpand) {
          drawerWrapScope.launch {
            withFrameNanos { }
            runCatching { firstVavooSubFocusRequester.requestFocus() }
          }
        }
      },
      onFocused = onUserInteraction,
      testTag = "drawer_category_${CategoryKeys.VAVOO}",
    )

    AnimatedVisibility(visible = isVavooExpanded) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(start = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        PlaylistRepository.VavooSubCategory.entries.forEachIndexed { subIdx, sub ->
          val subSelected = selectedCategory == sub.categoryKey
          DrawerItemRow(
            label = categoryLabel(sub.categoryKey, strings),
            isSelected = subSelected,
            iconPainter = rememberVectorPainter(Icons.Rounded.PlayArrow),
            iconTint =
              when {
                isReceiverTheme -> ReceiverHeaderArrowBg
                isRichTheme -> tokens.accentPrimary
                else -> BroadcastEmerald
              },
            focusRequester = if (subIdx == 0) firstVavooSubFocusRequester else null,
            channelListFocusRequester = channelListFocusRequester,
            onStepRight = {
              onStepBackToChannels()
            },
            onClick = {
              onUserInteraction()
              onSelectCategory(sub.categoryKey)
            },
            onFocused = onUserInteraction,
            testTag = "drawer_category_${sub.categoryKey}",
          )
        }
      }
    }

    HorizontalDivider(
      color =
        when {
          isReceiverTheme -> ReceiverBorderBlue.copy(alpha = 0.55f)
          isRichTheme -> tokens.borderDefault
          else -> BroadcastBorder
        },
      modifier = Modifier.padding(vertical = 6.dp),
    )

    // 4. Settings item (auto-collapses Vavoo sub-categories)
    DrawerItemRow(
      label = strings.actionSettings,
      isSelected = false,
      iconPainter = rememberVectorPainter(Icons.Rounded.Settings),
      iconTint = if (isRichTheme) tokens.textPrimary else Color.White,
      focusRequester = null,
      channelListFocusRequester = channelListFocusRequester,
      onStepRight = {
        onStepBackToChannels()
      },
      onClick = {
        isVavooExpanded = false
        onUserInteraction()
        onOpenSettings()
      },
      onFocused = {
        isVavooExpanded = false
        onUserInteraction()
      },
      testTag = "drawer_settings_button",
    )

    if (!showCompactBackButton) {
      Text(
        text = strings.drawerHint,
        style = MaterialTheme.typography.labelSmall,
        color =
          when {
            isReceiverTheme -> ReceiverTextSecondary
            isRichTheme -> tokens.textSecondary
            else -> BroadcastTextSecondary
          },
        modifier = Modifier.padding(top = 6.dp, start = 6.dp, end = 6.dp),
      )
    }
    }
  }
}

@Composable
private fun DrawerItemRow(
  label: String,
  isSelected: Boolean,
  iconPainter: Painter?,
  iconTint: Color = Color.White,
  trailingIconPainter: Painter? = null,
  focusRequester: FocusRequester?,
  channelListFocusRequester: FocusRequester,
  onStepRight: () -> Unit,
  onClick: () -> Unit,
  onFocused: () -> Unit,
  testTag: String,
) {
  val itemContext = LocalContext.current
  val isReceiverTheme = LocalAppThemeMode.current == AppThemeMode.RECEIVER
  val tokens = LocalAppThemeTokens.current
  val isRichTheme = tokens.isRichCustomTheme
  var isFocused by remember { mutableStateOf(false) }

  val scale by animateFloatAsState(
    targetValue =
      when {
        isReceiverTheme && isFocused -> 1.03f
        isRichTheme && isFocused -> tokens.focusScale
        else -> 1f
      },
    animationSpec = tween(durationMillis = 120),
    label = "drawer_item_scale",
  )

  val surfaceColor =
    when {
      isReceiverTheme ->
        when {
          isFocused -> ReceiverRowFocusStart
          isSelected -> ReceiverHeaderStart.copy(alpha = 0.55f)
          else -> ReceiverRowBg
        }
      isRichTheme ->
        when {
          isFocused -> tokens.cardFocused
          isSelected -> tokens.cardSelected
          else -> tokens.cardSurface
        }
      else ->
        when {
          isFocused -> BroadcastCardFocused
          isSelected -> Color.White.copy(alpha = 0.14f)
          else -> BroadcastSurfaceElevated
        }
    }

  val borderColor =
    when {
      isReceiverTheme ->
        when {
          isFocused -> ReceiverRowFocusBorder
          isSelected -> ReceiverRowFocusBorder.copy(alpha = 0.7f)
          else -> ReceiverBorderBlue.copy(alpha = 0.45f)
        }
      isRichTheme ->
        when {
          isFocused -> tokens.borderFocused
          isSelected -> tokens.borderSelected
          else -> tokens.borderDefault
        }
      else ->
        if (isFocused) Color.White else if (isSelected) Color.White.copy(alpha = 0.65f) else BroadcastBorder
    }

  Surface(
    onClick = onClick,
    shape = if (isRichTheme) tokens.rowShape else RoundedCornerShape(10.dp),
    color = surfaceColor,
    border =
      BorderStroke(
        width = if (isFocused || isSelected) 1.5.dp else 1.dp,
        color = borderColor,
      ),
    modifier =
      Modifier
        .fillMaxWidth()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .minimumInteractiveComponentSize()
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .focusProperties { right = channelListFocusRequester }
        .onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionRight) {
            onStepRight()
            true
          } else {
            false
          }
        }
        .onFocusChanged {
          isFocused = it.isFocused
          if (it.isFocused) {
            UiSoundEffects.playFocusTick(itemContext)
            onFocused()
          }
        }
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (iconPainter != null) {
        Icon(
          painter = iconPainter,
          contentDescription = null,
          tint =
            when {
              isReceiverTheme && isFocused -> ReceiverHighlightInk
              isRichTheme && isFocused -> tokens.cardFocusedInk
              isRichTheme && isSelected -> tokens.accentPrimary
              isSelected || isFocused || isReceiverTheme -> iconTint
              isRichTheme -> tokens.textSecondary
              else -> BroadcastTextSecondary
            },
          modifier = Modifier.size(18.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color =
          when {
            isReceiverTheme && isFocused -> ReceiverHighlightInk
            isRichTheme && isFocused -> tokens.cardFocusedInk
            isRichTheme -> tokens.textPrimary
            isFocused || isSelected || isReceiverTheme -> Color.White
            else -> BroadcastTextPrimary
          },
        fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      if (trailingIconPainter != null) {
        Icon(
          painter = trailingIconPainter,
          contentDescription = null,
          tint =
            when {
              isReceiverTheme && isFocused -> ReceiverHighlightInk
              isRichTheme && isFocused -> tokens.cardFocusedInk
              isRichTheme -> tokens.textSecondary
              isFocused || isReceiverTheme -> Color.White
              else -> BroadcastTextSecondary
            },
          modifier = Modifier.size(18.dp),
        )
      } else if (isSelected) {
        Icon(
          imageVector = Icons.Rounded.Check,
          contentDescription = null,
          tint =
            when {
              isReceiverTheme && isFocused -> ReceiverHighlightInk
              isRichTheme && isFocused -> tokens.cardFocusedInk
              isRichTheme -> tokens.accentPrimary
              isReceiverTheme -> Color.White
              else -> BroadcastEmerald
            },
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.BroadcastBorder
import com.example.ui.theme.BroadcastCardFocused
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastEmerald
import com.example.ui.theme.BroadcastOrange
import com.example.ui.theme.BroadcastSurfaceElevated
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.LocalAppThemeTokens
import com.example.util.AppLogger

@Composable
fun DebugLogOverlay(
  visible: Boolean,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!visible) return

  val logLines by AppLogger.logs.collectAsStateWithLifecycle()
  val scrollState = rememberScrollState()
  val closeFocusRequester = remember { FocusRequester() }
  val tokens = LocalAppThemeTokens.current
  val isRichTheme = tokens.isRichCustomTheme

  LaunchedEffect(visible, logLines.size) {
    if (visible) {
      scrollState.animateScrollTo(scrollState.maxValue)
    }
  }

  LaunchedEffect(visible) {
    if (visible) {
      runCatching { closeFocusRequester.requestFocus() }
    }
  }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(),
    exit = fadeOut(),
    modifier = modifier.fillMaxSize(),
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      val containerShape = if (isRichTheme) tokens.dialogShape else RoundedCornerShape(16.dp)
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier =
            Modifier
              .fillMaxSize()
              .widthIn(max = 920.dp)
              .clip(containerShape)
              .then(
                if (isRichTheme) Modifier.background(tokens.infoBarBrush)
                else Modifier.background(Color(0xE605080F))
              )
              .border(
                1.5.dp,
                if (isRichTheme) tokens.borderSelected else BroadcastOrange.copy(alpha = 0.7f),
                containerShape,
              )
              .padding(14.dp)
              .testTag("debug_log_overlay"),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (isRichTheme && tokens.showAccentHairline) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(2.dp)
                  .clip(RoundedCornerShape(50))
                  .background(tokens.accentHairlineBrush),
            )
          }
          // Console Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                painter = painterResource(R.drawable.ic_bug_report),
                contentDescription = "Debug Log Console",
                tint = if (isRichTheme) tokens.accentPrimary else BroadcastOrange,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = "LiveTV • Live Debug Console (${logLines.size})",
                style = MaterialTheme.typography.titleMedium,
                color = if (isRichTheme) tokens.textPrimary else BroadcastTextPrimary,
                fontWeight = FontWeight.Bold,
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ConsoleButton(
                label = "Clear",
                iconPainter = painterResource(R.drawable.ic_delete_sweep),
                testTag = "debug_log_clear_button",
                onClick = { AppLogger.clear() },
              )
              ConsoleButton(
                label = "Close",
                iconPainter = rememberVectorPainter(Icons.Rounded.Close),
                testTag = "debug_log_close_button",
                modifier = Modifier.focusRequester(closeFocusRequester),
                onClick = onClose,
              )
            }
          }

          // Scrollable Monospace Log Console
          val logBoxShape = if (isRichTheme) tokens.rowShape else RoundedCornerShape(10.dp)
          Box(
            modifier =
              Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(logBoxShape)
                .background(if (isRichTheme) tokens.cardSurface else Color(0xFF030509))
                .border(1.dp, if (isRichTheme) tokens.borderDefault else BroadcastBorder, logBoxShape)
                .padding(12.dp)
                .verticalScroll(scrollState)
                .testTag("debug_log_scroll_area"),
          ) {
            SelectionContainer {
              Text(
                text = logLines.joinToString(separator = "\n"),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = if (isRichTheme) tokens.accentPrimary else BroadcastEmerald,
              )
            }
          }

          Text(
            text = "Tip: Press INFO / MENU / Long-press OK on TV remote, or tap top-left corner on mobile to toggle.",
            style = MaterialTheme.typography.labelSmall,
            color = if (isRichTheme) tokens.textSecondary else Color(0xFF94A3B8),
          )
        }
      }
    }
  }
}

@Composable
private fun ConsoleButton(
  label: String,
  iconPainter: Painter,
  testTag: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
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
        isRichTheme -> tokens.cardElevated
        isFocused -> BroadcastCardFocused
        else -> BroadcastSurfaceElevated
      },
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color =
          when {
            isFocused && isRichTheme -> Color.White
            isFocused -> BroadcastCrimson
            isRichTheme -> tokens.borderDefault
            else -> BroadcastBorder
          },
      ),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .onFocusChanged { isFocused = it.isFocused }
        .testTag(testTag),
  ) {
    val ink =
      when {
        isRichTheme && isFocused -> tokens.cardFocusedInk
        isRichTheme -> tokens.textPrimary
        else -> BroadcastTextPrimary
      }
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        painter = iconPainter,
        contentDescription = label,
        tint = ink,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = ink,
      )
    }
  }
}

package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.example.model.AllCustomThemeStyles
import com.example.model.AppThemeMode
import com.example.model.ReceiverThemeStylePreferences

val LocalAppThemeMode = compositionLocalOf { AppThemeMode.DEFAULT }
val LocalReceiverThemeStyle = compositionLocalOf { ReceiverThemeStylePreferences() }
val LocalCustomThemeStyles = compositionLocalOf { AllCustomThemeStyles() }

private val MubasherDarkColorScheme =
  darkColorScheme(
    primary = BroadcastAccentWhite,
    onPrimary = Color(0xFF090A0D),
    primaryContainer = BroadcastCardFocused,
    onPrimaryContainer = BroadcastTextPrimary,
    secondary = BroadcastSurfaceElevated,
    onSecondary = BroadcastTextPrimary,
    background = BroadcastBackground,
    onBackground = BroadcastTextPrimary,
    surface = BroadcastSurface,
    onSurface = BroadcastTextPrimary,
    surfaceVariant = BroadcastSurfaceElevated,
    onSurfaceVariant = BroadcastTextSecondary,
    outline = BroadcastBorder,
  )

private val ReceiverBlueColorScheme =
  darkColorScheme(
    primary = ReceiverRowFocusBorder,
    onPrimary = Color(0xFF07111F),
    primaryContainer = ReceiverHeaderStart,
    onPrimaryContainer = Color.White,
    secondary = ReceiverPanelBottom,
    onSecondary = Color.White,
    background = BroadcastBackground,
    onBackground = Color.White,
    surface = ReceiverPanelTop,
    onSurface = Color.White,
    surfaceVariant = ReceiverBadgeBg,
    onSurfaceVariant = ReceiverTextSecondary,
    outline = ReceiverBorderBlue,
  )

@Composable
fun MubasherTvTheme(
  themeMode: AppThemeMode = AppThemeMode.DEFAULT,
  receiverThemeStyle: ReceiverThemeStylePreferences = ReceiverThemeStylePreferences(),
  customThemeStyles: AllCustomThemeStyles = AllCustomThemeStyles(),
  content: @Composable () -> Unit,
) {
  val tokens =
    remember(themeMode, customThemeStyles) {
      AppThemeTokens.resolve(themeMode, customThemeStyles)
    }
  val scheme =
    when (themeMode) {
      AppThemeMode.DEFAULT -> MubasherDarkColorScheme
      AppThemeMode.RECEIVER -> ReceiverBlueColorScheme
      AppThemeMode.CINEMA_OLED,
      AppThemeMode.NEON_PULSE,
      AppThemeMode.AURORA_GLASS ->
        darkColorScheme(
          primary = tokens.accentPrimary,
          onPrimary = tokens.cardFocusedInk,
          primaryContainer = tokens.cardSelected,
          onPrimaryContainer = tokens.textPrimary,
          secondary = tokens.accentSecondary,
          onSecondary = tokens.cardFocusedInk,
          background = tokens.panelBottomColor,
          onBackground = tokens.textPrimary,
          surface = tokens.cardSurface,
          onSurface = tokens.textPrimary,
          surfaceVariant = tokens.cardElevated,
          onSurfaceVariant = tokens.textSecondary,
          outline = tokens.borderDefault,
        )
    }
  CompositionLocalProvider(
    LocalAppThemeMode provides themeMode,
    LocalReceiverThemeStyle provides receiverThemeStyle,
    LocalCustomThemeStyles provides customThemeStyles,
    LocalAppThemeTokens provides tokens,
  ) {
    MaterialTheme(
      colorScheme = scheme,
      typography = MubasherTypography,
      content = content,
    )
  }
}

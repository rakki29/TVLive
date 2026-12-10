package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AppThemeMode
import com.example.model.ReceiverThemeStylePreferences

val LocalAppThemeMode = compositionLocalOf { AppThemeMode.DEFAULT }
val LocalReceiverThemeStyle = compositionLocalOf { ReceiverThemeStylePreferences() }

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
  content: @Composable () -> Unit,
) {
  val scheme =
    when (themeMode) {
      AppThemeMode.DEFAULT -> MubasherDarkColorScheme
      AppThemeMode.RECEIVER -> ReceiverBlueColorScheme
    }
  CompositionLocalProvider(
    LocalAppThemeMode provides themeMode,
    LocalReceiverThemeStyle provides receiverThemeStyle,
  ) {
    MaterialTheme(
      colorScheme = scheme,
      typography = MubasherTypography,
      content = content,
    )
  }
}

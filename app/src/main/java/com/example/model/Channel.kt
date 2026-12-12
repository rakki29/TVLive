package com.example.model

import com.example.i18n.AppLanguage

data class Channel(
  val number: Int,
  val id: String,
  val nameAr: String,
  val nameEn: String,
  val logoUrl: String,
  val streamUrl: String,
  val backupStreamUrl: String = "",
  val programTitle: String = "",
  val epgId: String,
  val category: String = "News",
  val country: String = "",
  val status: String = "online",
) {
  val hasPlayableStream: Boolean
    get() = streamUrl.isNotBlank() || backupStreamUrl.isNotBlank()

  fun displayName(language: AppLanguage): String =
    when (language) {
      AppLanguage.ARABIC -> nameAr.ifBlank { nameEn }
      AppLanguage.ENGLISH,
      AppLanguage.FRENCH -> nameEn.ifBlank { nameAr }
    }
}

data class PlaylistSource(
  val id: String,
  val name: String,
  val url: String,
  val isDefault: Boolean = false,
)

data class PlaylistData(
  val updatedAt: String,
  val epgUrl: String,
  val channels: List<Channel>,
)

data class MediaTrackOption(
  val id: String,
  val label: String,
  val language: String,
  val isSelected: Boolean,
  val groupIndex: Int,
  val trackIndex: Int,
  val isDisabledOption: Boolean = false,
)

data class VideoQualityOption(
  val id: String,
  val label: String,
  val height: Int,
  val bitrate: Int,
  val isSelected: Boolean,
  val groupIndex: Int,
  val trackIndex: Int,
  val isAutoOption: Boolean = false,
)

data class StreamTelemetry(
  val streamUrl: String = "",
  val resolutionLabel: String = "Adaptive HLS",
  val videoCodec: String = "H.264 / AVC",
  val audioCodec: String = "AAC",
  val bitrateLabel: String = "Auto",
  val frameRateLabel: String = "--",
  val bufferStateLabel: String = "Ready",
)

enum class DpadUpDownAction(val key: String) {
  PREV_NEXT("prev_next"),
  NEXT_PREV("next_prev"),
  OPEN_CHANNEL_LIST("open_channel_list");

  companion object {
    fun fromKey(raw: String?): DpadUpDownAction =
      entries.firstOrNull { it.key == raw } ?: PREV_NEXT
  }
}

enum class OkButtonAction(val key: String) {
  SHOW_INFO_BAR("show_info_bar"),
  OPEN_CHANNEL_LIST("open_channel_list");

  companion object {
    fun fromKey(raw: String?): OkButtonAction =
      entries.firstOrNull { it.key == raw } ?: SHOW_INFO_BAR
  }
}

enum class VideoQualityCap(val maxHeight: Int, val maxWidth: Int) {
  AUTO(0, 0),
  CAP_1080P(1080, 1920),
  CAP_720P(720, 1280),
  CAP_480P(480, 854),
  CAP_360P(360, 640);

  companion object {
    fun fromMaxHeight(height: Int): VideoQualityCap =
      entries.firstOrNull { it.maxHeight == height } ?: AUTO

    fun nearestForHeight(height: Int): VideoQualityCap =
      when {
        height <= 0 -> AUTO
        height <= 400 -> CAP_360P
        height <= 576 -> CAP_480P
        height <= 800 -> CAP_720P
        else -> CAP_1080P
      }
  }
}

data class RemotePreferences(
  val upDownAction: DpadUpDownAction = DpadUpDownAction.PREV_NEXT,
  val okAction: OkButtonAction = OkButtonAction.SHOW_INFO_BAR,
  val osdTimeoutSeconds: Int = 7,
  val uiFocusSoundEnabled: Boolean = true,
  val showPlayerTopIcons: Boolean = true,
  val defaultMaxVideoHeight: Int = 0,
)

enum class AppThemeMode(val key: String) {
  DEFAULT("default"),
  RECEIVER("receiver"),
  CINEMA_OLED("cinema_oled"),
  NEON_PULSE("neon_pulse"),
  AURORA_GLASS("aurora_glass");

  companion object {
    fun fromKey(raw: String?): AppThemeMode =
      entries.firstOrNull { it.key == raw } ?: DEFAULT
  }
}

data class ReceiverThemeStylePreferences(
  val channelNameSizeSp: Int = DEFAULT_CHANNEL_NAME_SIZE_SP,
  val channelNameColorArgb: Long = DEFAULT_CHANNEL_NAME_COLOR_ARGB,
  val epgSizeSp: Int = DEFAULT_EPG_SIZE_SP,
  val epgColorArgb: Long = DEFAULT_EPG_COLOR_ARGB,
  val highlightNameSizeSp: Int = DEFAULT_HIGHLIGHT_NAME_SIZE_SP,
  val highlightTextColorArgb: Long = DEFAULT_HIGHLIGHT_TEXT_COLOR_ARGB,
) {
  companion object {
    const val DEFAULT_CHANNEL_NAME_SIZE_SP = 17
    const val DEFAULT_CHANNEL_NAME_COLOR_ARGB = 0xFFFFFFFFL
    const val DEFAULT_EPG_SIZE_SP = 12
    const val DEFAULT_EPG_COLOR_ARGB = 0xFFAEB8C9L
    const val DEFAULT_HIGHLIGHT_NAME_SIZE_SP = 18
    const val DEFAULT_HIGHLIGHT_TEXT_COLOR_ARGB = 0xFF04142BL

    val CHANNEL_NAME_SIZE_OPTIONS = listOf(14, 16, 17, 19, 21)
    val EPG_SIZE_OPTIONS = listOf(10, 11, 12, 14, 15)
    val HIGHLIGHT_NAME_SIZE_OPTIONS = listOf(16, 18, 19, 21, 23)

    val CHANNEL_NAME_COLOR_OPTIONS =
      listOf(
        0xFFFFFFFFL, // Crisp White
        0xFFE2E8F0L, // Cool Silver
        0xFFFFD54FL, // Gold Amber
        0xFF47E5FFL, // Electric Cyan
        0xFF4ADE80L, // Emerald Green
        0xFFFF6B6BL, // Coral Red
      )

    val EPG_COLOR_OPTIONS =
      listOf(
        0xFFAEB8C9L, // Slate Gray (Default)
        0xFFFFFFFFL, // White
        0xFFFFD54FL, // Gold Amber
        0xFF7CE8FFL, // Ice Cyan
        0xFF86EFACL, // Mint Green
        0xFFFDA4AFL, // Soft Rose
      )

    val HIGHLIGHT_COLOR_OPTIONS =
      listOf(
        0xFF04142BL, // Deep Navy (Default)
        0xFF000000L, // Pure Black
        0xFF0F172AL, // Charcoal Ink
        0xFFFFFFFFL, // White
        0xFFFFD54FL, // Gold Amber
        0xFFFF3B30L, // Vivid Red
      )
  }
}

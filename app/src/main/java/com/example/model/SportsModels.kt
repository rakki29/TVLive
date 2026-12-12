package com.example.model

import androidx.compose.runtime.Immutable

enum class SportsLeague(
  val id: String,
  val countryName: String,
  val flashScorePath: String,
) {
  ALL("all", "", ""),
  PREMIER_LEAGUE("premier_league", "ENGLAND", "/football/england/premier-league/"),
  LIGUE_1("ligue_1", "FRANCE", "/football/france/ligue-1/"),
  BUNDESLIGA("bundesliga", "GERMANY", "/football/germany/bundesliga/"),
  SERIE_A("serie_a", "ITALY", "/football/italy/serie-a/"),
  EREDIVISIE("eredivisie", "NETHERLANDS", "/football/netherlands/eredivisie/"),
  BOTOLA_PRO("botola_pro", "MOROCCO", "/football/morocco/botola-pro/");

  companion object {
    val MAJOR_FIVE: List<SportsLeague> =
      listOf(PREMIER_LEAGUE, LIGUE_1, BUNDESLIGA, SERIE_A, EREDIVISIE, BOTOLA_PRO)

    fun fromId(id: String?): SportsLeague =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: ALL
  }
}

enum class MatchStatus {
  LIVE,
  FINISHED,
  SCHEDULED,
  POSTPONED,
}

enum class SportsDateTab(val dayOffset: Int) {
  YESTERDAY(-1),
  TODAY(0),
  TOMORROW(1),
}

@Immutable
data class SportsMatch(
  val id: String,
  val league: SportsLeague,
  val leagueRawName: String,
  val homeTeam: String,
  val awayTeam: String,
  val homeScore: Int? = null,
  val awayScore: Int? = null,
  val kickoffMillis: Long = 0L,
  val status: MatchStatus = MatchStatus.SCHEDULED,
  val minuteOrStatusText: String = "",
  val roundLabel: String = "",
)

@Immutable
data class MatchBroadcastMatch(
  val channel: Channel,
  val program: EpgProgram?,
  val confidenceScore: Int,
  val isExactEpgMatch: Boolean,
  val isCurrentlyAiring: Boolean,
  val isTimeshiftAvailable: Boolean,
  val matchedReason: String = "",
)

@Immutable
data class SportsUiState(
  val isVisible: Boolean = false,
  val selectedLeague: SportsLeague = SportsLeague.ALL,
  val selectedDateTab: SportsDateTab = SportsDateTab.TODAY,
  val matches: List<SportsMatch> = emptyList(),
  val isLoading: Boolean = false,
  val isRefreshingEpg: Boolean = false,
  val lastSyncedMillis: Long = 0L,
  val errorMessage: String? = null,
  val selectedMatch: SportsMatch? = null,
  val selectedMatchBroadcasts: List<MatchBroadcastMatch> = emptyList(),
  val matchChannelBadgeByMatchId: Map<String, String> = emptyMap(),
)

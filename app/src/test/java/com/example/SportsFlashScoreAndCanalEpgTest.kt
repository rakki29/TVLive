package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.FlashScoreRepository
import com.example.data.FrenchSportsEpgProvider
import com.example.data.MatchEpgResolver
import com.example.data.PlaylistRepository
import com.example.model.Channel
import com.example.model.MatchStatus
import com.example.model.RemotePreferences
import com.example.model.SportsLeague
import com.example.model.SportsMatch
import com.example.model.VideoQualityCap
import com.example.model.VideoQualityOption
import com.example.player.MubasherPlayerManager
import com.example.player.VavooQualityVariant
import java.io.ByteArrayInputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SportsFlashScoreAndCanalEpgTest {

  @Test
  fun `classifyLeague accepts the 5 major mens leagues and excludes women cups and 2nd tiers`() {
    assertEquals(SportsLeague.PREMIER_LEAGUE, FlashScoreRepository.classifyLeague("ENGLAND", "Premier League"))
    assertEquals(SportsLeague.LIGUE_1, FlashScoreRepository.classifyLeague("FRANCE", "Ligue 1 McDonald's"))
    assertEquals(SportsLeague.BUNDESLIGA, FlashScoreRepository.classifyLeague("GERMANY", "Bundesliga"))
    assertEquals(SportsLeague.SERIE_A, FlashScoreRepository.classifyLeague("ITALY", "Serie A Enilive"))
    assertEquals(SportsLeague.EREDIVISIE, FlashScoreRepository.classifyLeague("NETHERLANDS", "Eredivisie"))
    assertEquals(SportsLeague.BOTOLA_PRO, FlashScoreRepository.classifyLeague("MOROCCO", "Botola Pro"))

    assertNull(FlashScoreRepository.classifyLeague("ENGLAND", "Premier League 2"))
    assertNull(FlashScoreRepository.classifyLeague("FRANCE", "Ligue 2"))
    assertNull(FlashScoreRepository.classifyLeague("FRANCE", "Premiere Ligue Women"))
    assertNull(FlashScoreRepository.classifyLeague("GERMANY", "2. Bundesliga"))
    assertNull(FlashScoreRepository.classifyLeague("GERMANY", "DFB Pokal"))
    assertNull(FlashScoreRepository.classifyLeague("ITALY", "Serie B"))
    assertNull(FlashScoreRepository.classifyLeague("ITALY", "Coppa Italia"))
    assertNull(FlashScoreRepository.classifyLeague("NETHERLANDS", "Eerste Divisie"))
    assertNull(FlashScoreRepository.classifyLeague("MOROCCO", "Botola 2"))
    assertNull(FlashScoreRepository.classifyLeague("MOROCCO", "Coupe du Trone"))
    assertNull(FlashScoreRepository.classifyLeague("SPAIN", "LaLiga"))
  }

  @Test
  fun `parseNinjaFeed parses all 5 major leagues with live finished and scheduled matches`() {
    val rawFeed =
      buildString {
        append("ZA÷ENGLAND: Premier League¬ZY÷England~")
        append("AA÷match_pl_1¬AD÷1760032800¬AB÷2¬AO÷67¬AE÷Arsenal¬AF÷Liverpool¬AG÷2¬AH÷1~")
        append("ZA÷FRANCE: Ligue 1¬ZY÷France~")
        append("AA÷match_l1_1¬AD÷1760040000¬AB÷1¬AE÷PSG¬AF÷Marseille~")
        append("ZA÷GERMANY: Bundesliga¬ZY÷Germany~")
        append("AA÷match_bl_1¬AD÷1760018400¬AB÷3¬AE÷Bayern Munich¬AF÷Dortmund¬AG÷3¬AH÷1~")
        append("ZA÷ITALY: Serie A¬ZY÷Italy~")
        append("AA÷match_sa_1¬AD÷1760043600¬AB÷1¬AE÷Inter¬AF÷Juventus~")
        append("ZA÷NETHERLANDS: Eredivisie¬ZY÷Netherlands~")
        append("AA÷match_er_1¬AD÷1760025600¬AB÷3¬AE÷Ajax¬AF÷PSV¬AG÷1¬AH÷2~")
        append("ZA÷MOROCCO: Botola Pro¬ZY÷Morocco~")
        append("AA÷match_ma_1¬AD÷1760041800¬AB÷2¬AO÷52¬AE÷Raja Casablanca¬AF÷Wydad Casablanca¬AG÷1¬AH÷1~")
        append("ZA÷SPAIN: LaLiga¬ZY÷Spain~")
        append("AA÷match_es_1¬AD÷1760045000¬AB÷1¬AE÷Real Madrid¬AF÷Barcelona~")
      }

    val parsed = FlashScoreRepository.parseNinjaFeed(rawFeed)
    assertEquals(6, parsed.size)

    val pl = parsed.first { it.league == SportsLeague.PREMIER_LEAGUE }
    assertEquals(MatchStatus.LIVE, pl.status)
    assertEquals(2, pl.homeScore)
    assertEquals(1, pl.awayScore)
    assertEquals("67'", pl.minuteOrStatusText)

    val bl = parsed.first { it.league == SportsLeague.BUNDESLIGA }
    assertEquals(MatchStatus.FINISHED, bl.status)
    assertEquals("FT", bl.minuteOrStatusText)

    val sa = parsed.first { it.league == SportsLeague.SERIE_A }
    assertEquals(MatchStatus.SCHEDULED, sa.status)
  }

  @Test
  fun `parseFlashScoreMobiHtml extracts matches from fallback FlashScore mobile page`() {
    val html =
      """
      <h4>ITALY: Serie A</h4>
      <span>18:30</span> AC Milan - Napoli <a href="/match/m_sa_99/">2:1</a>
      <h4>NETHERLANDS: Eredivisie</h4>
      <span>20:00</span> Feyenoord - Ajax <a href="/match/m_nl_88/">-</a>
      <h4>SPAIN: LaLiga</h4>
      <span>21:00</span> Sevilla - Valencia <a href="/match/m_es_77/">1:0</a>
      """.trimIndent()

    val parsed = FlashScoreRepository.parseFlashScoreMobiHtml(html, dayOffset = 0)
    assertEquals(2, parsed.size)
    assertEquals(SportsLeague.SERIE_A, parsed[0].league)
    assertEquals("AC Milan", parsed[0].homeTeam)
    assertEquals("Napoli", parsed[0].awayTeam)
    assertEquals(MatchStatus.FINISHED, parsed[0].status)
    assertEquals(2, parsed[0].homeScore)
    assertEquals(1, parsed[0].awayScore)

    assertEquals(SportsLeague.EREDIVISIE, parsed[1].league)
    assertEquals(MatchStatus.SCHEDULED, parsed[1].status)
  }

  @Test
  fun `XMLTV and FrenchSportsEpgProvider distinguish numbered Canal+ Live 1 to 12 cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = PlaylistRepository(context)
    val now = System.currentTimeMillis()
    val fmt = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.US)
    val startStr = fmt.format(Date(now - 30L * 60_000L))
    val endStr = fmt.format(Date(now + 60L * 60_000L))

    val xml =
      """
      <?xml version="1.0" encoding="UTF-8"?>
      <tv>
        <channel id="CanalPlusLive1.fr"><display-name>CANAL+ LIVE 1</display-name></channel>
        <channel id="CanalPlusLive3.fr"><display-name>CANAL+ LIVE 3</display-name></channel>
        <channel id="CanalPlus.fr"><display-name>CANAL+</display-name></channel>
        <programme start="$startStr" stop="$endStr" channel="CanalPlusLive1.fr">
          <title>Arsenal / Liverpool</title>
          <desc>Premier League en direct</desc>
        </programme>
        <programme start="$startStr" stop="$endStr" channel="CanalPlusLive3.fr">
          <title>Bayern Munich / Dortmund</title>
          <desc>Bundesliga en direct</desc>
        </programme>
        <programme start="$startStr" stop="$endStr" channel="CanalPlus.fr">
          <title>PSG / Marseille</title>
          <desc>Ligue 1 McDonald's</desc>
        </programme>
      </tv>
      """.trimIndent()

    val epgMap = repo.parseXmlTv(xml)
    val cLive1 =
      Channel(
        number = 101,
        id = "fr_canalplus_live1",
        nameAr = "Canal+ Live 1",
        nameEn = "Canal+ Live 1",
        logoUrl = "",
        streamUrl = "https://example.com/live1.m3u8",
        epgId = "canalplus_live1.fr",
        category = "Vavoo",
      )
    val cLive3 =
      Channel(
        number = 103,
        id = "fr_canalplus_live3",
        nameAr = "Canal+ Live 3",
        nameEn = "Canal+ Live 3",
        logoUrl = "",
        streamUrl = "https://example.com/live3.m3u8",
        epgId = "canalplus_live3.fr",
        category = "Vavoo",
      )

    val found1 = PlaylistRepository.findEpgForChannel(cLive1, epgMap)
    val found3 = PlaylistRepository.findEpgForChannel(cLive3, epgMap)
    assertNotNull(found1)
    assertNotNull(found3)
    assertEquals("Arsenal / Liverpool", found1?.current?.title)
    assertEquals("Bayern Munich / Dortmund", found3?.current?.title)

    assertEquals("CanalPlusLive12.fr", FrenchSportsEpgProvider.mapFrenchChannelNameToEpgId("CANAL+ LIVE 12"))
    assertEquals("CanalPlusLive2.fr", FrenchSportsEpgProvider.mapFrenchChannelNameToEpgId("Canal+ Live 2"))
    assertEquals("CanalPlusFoot.fr", FrenchSportsEpgProvider.mapFrenchChannelNameToEpgId("Canal+ Foot"))
  }

  @Test
  fun `MatchEpgResolver finds broadcasting Canal+ Live channel for played live or upcoming match`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = PlaylistRepository(context)
    val now = System.currentTimeMillis()
    val fmt = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.US)
    val pastStart = fmt.format(Date(now - 3L * 3_600_000L))
    val pastStop = fmt.format(Date(now - 3_600_000L))
    val futureStart = fmt.format(Date(now + 2L * 3_600_000L))
    val futureStop = fmt.format(Date(now + 4L * 3_600_000L))

    val xml =
      """
      <?xml version="1.0" encoding="UTF-8"?>
      <tv>
        <programme start="$pastStart" stop="$pastStop" channel="CanalPlusLive4.fr">
          <title>Inter Milan / Juventus</title>
          <desc>Serie A Replay</desc>
        </programme>
        <programme start="$futureStart" stop="$futureStop" channel="CanalPlusFoot.fr">
          <title>Manchester City / Chelsea</title>
          <desc>Premier League</desc>
        </programme>
      </tv>
      """.trimIndent()

    val epgMap = repo.parseXmlTv(xml)
    val chLive4 =
      Channel(
        number = 104,
        id = "fr_canalplus_live4",
        nameAr = "Canal+ Live 4",
        nameEn = "Canal+ Live 4",
        logoUrl = "",
        streamUrl = "https://example.com/live4.m3u8",
        epgId = "canalplus_live4.fr",
        category = "Vavoo",
      )
    val chFoot =
      Channel(
        number = 120,
        id = "fr_canalplus_foot",
        nameAr = "Canal+ Foot",
        nameEn = "Canal+ Foot",
        logoUrl = "",
        streamUrl = "https://example.com/foot.m3u8",
        epgId = "canalplus_foot.fr",
        category = "Vavoo",
      )

    val playedMatch =
      SportsMatch(
        id = "m_played",
        league = SportsLeague.SERIE_A,
        leagueRawName = "Serie A",
        homeTeam = "Inter",
        awayTeam = "Juventus",
        homeScore = 2,
        awayScore = 0,
        kickoffMillis = now - 3L * 3_600_000L,
        status = MatchStatus.FINISHED,
        minuteOrStatusText = "FT",
      )
    val upcomingMatch =
      SportsMatch(
        id = "m_upcoming",
        league = SportsLeague.PREMIER_LEAGUE,
        leagueRawName = "Premier League",
        homeTeam = "Man City",
        awayTeam = "Chelsea",
        kickoffMillis = now + 2L * 3_600_000L,
        status = MatchStatus.SCHEDULED,
        minuteOrStatusText = "20:00",
      )

    val playedRes = MatchEpgResolver.resolveBroadcastChannels(playedMatch, listOf(chLive4, chFoot), epgMap, nowMillis = now)
    assertTrue(playedRes.first().isExactEpgMatch)
    assertEquals("fr_canalplus_live4", playedRes.first().channel.id)

    val upcomingRes = MatchEpgResolver.resolveBroadcastChannels(upcomingMatch, listOf(chLive4, chFoot), epgMap, nowMillis = now)
    assertTrue(upcomingRes.first().isExactEpgMatch)
    assertEquals("fr_canalplus_foot", upcomingRes.first().channel.id)

    val badges = MatchEpgResolver.computeMatchChannelBadges(listOf(playedMatch, upcomingMatch), listOf(chLive4, chFoot), epgMap)
    assertEquals("Canal+ Live 4", badges["m_played"])
    assertEquals("Canal+ Foot", badges["m_upcoming"])
  }

  @Test
  fun `Moroccan Botola Pro matches resolve exclusively to Arryadia without searching other channels`() {
    val chArryadia =
      Channel(
        number = 5,
        id = "snrt_arryadia",
        nameAr = "الرياضية",
        nameEn = "Arryadia",
        logoUrl = "",
        streamUrl = "https://cdn.live.easybroadcast.io/abr_corp/73_arryadia_k2tgcj0/playlist_dvr.m3u8",
        epgId = "Arryadia.ma",
        category = "Moroccan TV",
      )
    val chCanal =
      Channel(
        number = 101,
        id = "fr_canalplus",
        nameAr = "Canal+",
        nameEn = "Canal+",
        logoUrl = "",
        streamUrl = "https://example.com/cplus.m3u8",
        epgId = "CanalPlus.fr",
        category = "Vavoo",
      )

    val botolaMatch =
      SportsMatch(
        id = "botola_derby",
        league = SportsLeague.BOTOLA_PRO,
        leagueRawName = "Botola Pro",
        homeTeam = "Raja Casablanca",
        awayTeam = "Wydad Casablanca",
        kickoffMillis = System.currentTimeMillis() + 3_600_000L,
        status = MatchStatus.SCHEDULED,
        minuteOrStatusText = "20:00",
      )

    val resolved =
      MatchEpgResolver.resolveBroadcastChannels(
        match = botolaMatch,
        channels = listOf(chCanal, chArryadia),
        epgMap = emptyMap(),
      )
    assertEquals(1, resolved.size)
    assertEquals("snrt_arryadia", resolved.first().channel.id)
    assertTrue(resolved.first().isExactEpgMatch)

    val badges =
      MatchEpgResolver.computeMatchChannelBadges(
        matches = listOf(botolaMatch),
        channels = listOf(chCanal, chArryadia),
        epgMap = emptyMap(),
      )
    assertEquals("Arryadia", badges["botola_derby"])
  }

  @Test
  fun `RemotePreferences persists defaultMaxVideoHeight cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = PlaylistRepository(context)
    repo.saveRemotePreferences(RemotePreferences(defaultMaxVideoHeight = 720))
    assertEquals(720, repo.getRemotePreferences().defaultMaxVideoHeight)

    repo.saveRemotePreferences(RemotePreferences(defaultMaxVideoHeight = 9999))
    assertEquals(0, repo.getRemotePreferences().defaultMaxVideoHeight)

    repo.saveRemotePreferences(RemotePreferences(defaultMaxVideoHeight = 0))
    assertEquals(0, repo.getRemotePreferences().defaultMaxVideoHeight)
  }

  @Test
  fun `pickVavooVariantForMaxHeight chooses best variant within cap or falls back to lowest`() {
    val variants =
      listOf(
        VavooQualityVariant(id = "v1080", label = "1080p", height = 1080, bitrate = 6_000_000),
        VavooQualityVariant(id = "v720", label = "720p", height = 720, bitrate = 3_200_000),
        VavooQualityVariant(id = "v480", label = "480p", height = 480, bitrate = 1_500_000),
      )

    val picked720 = MubasherPlayerManager.pickVavooVariantForMaxHeight(variants, 720)
    assertNotNull(picked720)
    assertEquals("v720", picked720?.id)

    val picked360Fallback = MubasherPlayerManager.pickVavooVariantForMaxHeight(variants, 360)
    assertNotNull(picked360Fallback)
    assertEquals("v480", picked360Fallback?.id)

    assertNull(MubasherPlayerManager.pickVavooVariantForMaxHeight(variants, 0))
  }

  @Test
  fun `streaming parseXmlTv keeps near-term programmes and drops far-future entries`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = PlaylistRepository(context)
    val now = System.currentTimeMillis()
    val fmt = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.US)

    val nearStart = fmt.format(Date(now - 15L * 60_000L))
    val nearStop = fmt.format(Date(now + 45L * 60_000L))
    val farFutureStart = fmt.format(Date(now + 96L * 3_600_000L))
    val farFutureStop = fmt.format(Date(now + 98L * 3_600_000L))

    val xml =
      """
      <?xml version="1.0" encoding="UTF-8"?>
      <tv>
        <programme start="$nearStart" stop="$nearStop" channel="CanalPlus.fr">
          <title>Ligue 1 Live</title>
        </programme>
        <programme start="$farFutureStart" stop="$farFutureStop" channel="CanalPlus.fr">
          <title>Far Future Replay</title>
        </programme>
      </tv>
      """.trimIndent()

    val epgMap = repo.parseXmlTv(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)), nowMillis = now)
    val canalEpg = epgMap["CanalPlus.fr"]
    assertNotNull(canalEpg)
    assertEquals(1, canalEpg?.upcoming?.size)
    assertEquals("Ligue 1 Live", canalEpg?.current?.title)
  }

  @Test
  fun `corrupt JSON caches for FlashScore and FrenchSportsEpg recover cleanly and auto-delete`() {
    val tempDir = File(ApplicationProvider.getApplicationContext<Context>().cacheDir, "corrupt_cache_test_${System.nanoTime()}")
    tempDir.mkdirs()
    try {
      val corruptFlashScore = File(tempDir, "cached_flashscore_day_0_v1.json")
      corruptFlashScore.writeText("{not valid json", Charsets.UTF_8)
      assertNull(FlashScoreRepository.loadCachedDay(tempDir, dayOffset = 0))
      assertFalse(corruptFlashScore.exists())

      val corruptEpg = File(tempDir, "cached_french_sports_epg_v1.json")
      corruptEpg.writeText("{{{corrupted", Charsets.UTF_8)
      assertTrue(FrenchSportsEpgProvider.loadCachedFrenchSportsEpg(tempDir).isEmpty())
      assertFalse(corruptEpg.exists())
    } finally {
      tempDir.deleteRecursively()
    }
  }

  @Test
  fun `VideoQualityCap nearestForHeight and pickTrackForMaxHeight lock 720p instead of Auto`() {
    assertEquals(VideoQualityCap.AUTO, VideoQualityCap.nearestForHeight(0))
    assertEquals(VideoQualityCap.CAP_360P, VideoQualityCap.nearestForHeight(360))
    assertEquals(VideoQualityCap.CAP_480P, VideoQualityCap.nearestForHeight(480))
    assertEquals(VideoQualityCap.CAP_720P, VideoQualityCap.nearestForHeight(720))
    assertEquals(VideoQualityCap.CAP_720P, VideoQualityCap.nearestForHeight(724))
    assertEquals(VideoQualityCap.CAP_1080P, VideoQualityCap.nearestForHeight(1080))

    val alJazeeraLadder =
      listOf(
        VideoQualityOption(
          id = "video_auto",
          label = "Auto (Adaptive)",
          height = Int.MAX_VALUE,
          bitrate = Int.MAX_VALUE,
          isSelected = true,
          groupIndex = -1,
          trackIndex = -1,
          isAutoOption = true,
        ),
        VideoQualityOption(
          id = "video_0_0",
          label = "1080p • 4.5 Mbps",
          height = 1080,
          bitrate = 4_500_000,
          isSelected = false,
          groupIndex = 0,
          trackIndex = 0,
        ),
        VideoQualityOption(
          id = "video_0_1",
          label = "720p • 2.5 Mbps",
          height = 720,
          bitrate = 2_500_000,
          isSelected = false,
          groupIndex = 0,
          trackIndex = 1,
        ),
        VideoQualityOption(
          id = "video_0_2",
          label = "480p • 1.2 Mbps",
          height = 480,
          bitrate = 1_200_000,
          isSelected = false,
          groupIndex = 0,
          trackIndex = 2,
        ),
      )

    val picked720 = MubasherPlayerManager.pickTrackForMaxHeight(alJazeeraLadder, 720)
    assertNotNull(picked720)
    assertEquals("video_0_1", picked720?.id)
    assertEquals(720, picked720?.height)
  }

  @Test
  fun `ViewModel selectVideoQuality persists 720p and Auto across fresh repository restart`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.ui.MubasherViewModel(app)

    val option720 =
      VideoQualityOption(
        id = "video_0_1",
        label = "720p • 2.5 Mbps",
        height = 720,
        bitrate = 2_500_000,
        isSelected = false,
        groupIndex = 0,
        trackIndex = 1,
        isAutoOption = false,
      )
    vm.selectVideoQuality(option720)
    assertEquals(720, vm.uiState.value.remotePreferences.defaultMaxVideoHeight)
    assertEquals(720, PlaylistRepository(app).getRemotePreferences().defaultMaxVideoHeight)

    val optionAuto =
      VideoQualityOption(
        id = "video_auto",
        label = "Auto (Adaptive)",
        height = Int.MAX_VALUE,
        bitrate = Int.MAX_VALUE,
        isSelected = false,
        groupIndex = -1,
        trackIndex = -1,
        isAutoOption = true,
      )
    vm.selectVideoQuality(optionAuto)
    assertEquals(0, vm.uiState.value.remotePreferences.defaultMaxVideoHeight)
    assertEquals(0, PlaylistRepository(app).getRemotePreferences().defaultMaxVideoHeight)
  }
}

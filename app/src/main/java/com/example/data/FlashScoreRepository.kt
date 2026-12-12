package com.example.data

import com.example.config.AppConstants
import com.example.model.MatchStatus
import com.example.model.SportsLeague
import com.example.model.SportsMatch
import com.example.util.AppLogger
import java.io.File
import java.io.InputStream
import java.net.Proxy
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

data class FlashScoreFetchResult(
  val matches: List<SportsMatch>,
  val syncedAtMillis: Long,
  val isFromCache: Boolean,
  val errorMessage: String? = null,
)

/**
 * Synchronizes daily football fixtures, live scores, and final results for the 5 major European leagues
 * (Premier League, Ligue 1, Bundesliga, Serie A, Eredivisie) directly from FlashScore feeds.
 */
object FlashScoreRepository {
  private const val CACHE_PREFIX = "cached_flashscore_day_"
  private const val NINJA_FSIGN = "SW9D1eZo"
  private const val MAX_CACHE_FILE_BYTES = 2L * 1024L * 1024L
  private const val MAX_RESPONSE_BYTES = 1_200_000

  private fun buildFastSportsClient(base: OkHttpClient): OkHttpClient =
    base.newBuilder()
      .proxy(Proxy.NO_PROXY)
      .connectTimeout(5, TimeUnit.SECONDS)
      .readTimeout(7, TimeUnit.SECONDS)
      .callTimeout(9, TimeUnit.SECONDS)
      .build()

  suspend fun fetchMatchesForDay(
    httpClient: OkHttpClient,
    cacheDir: File,
    dayOffset: Int,
    forceRefresh: Boolean = false,
  ): FlashScoreFetchResult =
    withContext(Dispatchers.IO) {
      val now = System.currentTimeMillis()
      val cached = loadCachedDay(cacheDir, dayOffset)
      val tzHours = TimeZone.getDefault().getOffset(now) / 3_600_000
      val fastClient = buildFastSportsClient(httpClient)

      var anyNetworkSucceeded = false
      // Fetch primary Ninja feed + mirror + flashscore.mobi in bounded timeout
      val liveMatches: List<SportsMatch>? =
        withTimeoutOrNull(10_500L) {
          coroutineScope {
            val ninjaUrls =
              listOf(
                "https://d.flashscore.com/x/feed/f_1_${dayOffset}_${tzHours}_en_1",
                "https://local.flashscore.com/x/feed/f_1_${dayOffset}_${tzHours}_en_1",
              )

            val ninjaJob =
              async {
                for (url in ninjaUrls) {
                  val raw = runCatching { fetchFlashScoreFeed(fastClient, url) }.getOrNull()
                  if (raw != null) {
                    anyNetworkSucceeded = true
                    if (raw.isNotBlank()) {
                      val parsed = parseNinjaFeed(raw)
                      if (parsed.isNotEmpty() || raw.contains("ZA÷") || raw.contains("~AA÷")) {
                        return@async parsed
                      }
                    }
                  }
                }
                emptyList()
              }

            val mobiJob =
              async {
                val suffix =
                  when {
                    dayOffset < 0 -> "?d=${dayOffset.coerceAtLeast(-7)}"
                    dayOffset > 0 -> "?d=${dayOffset.coerceAtMost(7)}"
                    else -> ""
                  }
                val mobiHtml =
                  runCatching {
                    fetchSimpleHtml(fastClient, "https://www.flashscore.mobi/$suffix")
                  }.getOrNull()
                if (mobiHtml != null) {
                  anyNetworkSucceeded = true
                }
                if (!mobiHtml.isNullOrBlank()) {
                  parseFlashScoreMobiHtml(mobiHtml, dayOffset, now)
                } else {
                  emptyList()
                }
              }

            val ninja = runCatching { ninjaJob.await() }.getOrDefault(emptyList())
            val mobi = runCatching { mobiJob.await() }.getOrDefault(emptyList())
            mergeMatchLists(ninja, mobi, preferDirectNinja = ninja.isNotEmpty())
          }
        }

      if (!liveMatches.isNullOrEmpty()) {
        saveCachedDay(cacheDir, dayOffset, liveMatches, now)
        return@withContext FlashScoreFetchResult(
          matches = liveMatches,
          syncedAtMillis = now,
          isFromCache = false,
        )
      }

      if (cached != null) {
        return@withContext FlashScoreFetchResult(
          matches = cached.first,
          syncedAtMillis = cached.second,
          isFromCache = true,
        )
      }

      val statusError =
        when {
          liveMatches == null -> "FlashScore sync timed out — press Retry"
          !anyNetworkSucceeded -> "Unable to reach FlashScore — check network"
          forceRefresh -> "No fixtures found for the selected leagues"
          else -> null
        }

      return@withContext FlashScoreFetchResult(
        matches = emptyList(),
        syncedAtMillis = now,
        isFromCache = false,
        errorMessage = statusError,
      )
    }

  private fun fetchFlashScoreFeed(httpClient: OkHttpClient, url: String): String? {
    val req =
      Request.Builder()
        .url(url)
        .header("User-Agent", AppConstants.STREAM_USER_AGENT)
        .header("x-fsign", NINJA_FSIGN)
        .header("Origin", "https://www.flashscore.com")
        .header("Referer", "https://www.flashscore.com/")
        .header("Accept", "*/*")
        .header("Accept-Language", "en-US,en;q=0.9,fr;q=0.8")
        .build()
    return httpClient.newCall(req).execute().use { resp ->
      if (!resp.isSuccessful) null
      else resp.body?.byteStream()?.use { readBoundedUtf8(it, MAX_RESPONSE_BYTES) } ?: ""
    }
  }

  private fun fetchSimpleHtml(httpClient: OkHttpClient, url: String): String? {
    val req =
      Request.Builder()
        .url(url)
        .header("User-Agent", AppConstants.STREAM_USER_AGENT)
        .header("Referer", "https://www.flashscore.mobi/")
        .header("Accept", "text/html,application/xhtml+xml,*/*;q=0.8")
        .build()
    return httpClient.newCall(req).execute().use { resp ->
      if (!resp.isSuccessful) null
      else resp.body?.byteStream()?.use { readBoundedUtf8(it, MAX_RESPONSE_BYTES) } ?: ""
    }
  }

  private fun readBoundedUtf8(input: InputStream, maxBytes: Int): String {
    val buffer = ByteArray(8192)
    val out = java.io.ByteArrayOutputStream()
    var total = 0
    while (total < maxBytes) {
      val toRead = minOf(buffer.size, maxBytes - total)
      val read = input.read(buffer, 0, toRead)
      if (read <= 0) break
      out.write(buffer, 0, read)
      total += read
    }
    return out.toString("UTF-8")
  }

  internal fun parseNinjaFeed(raw: String): List<SportsMatch> {
    if (raw.isBlank()) return emptyList()
    val results = mutableListOf<SportsMatch>()
    val records = raw.split('~')

    var currentLeague: SportsLeague? = null
    var currentLeagueName = ""
    var currentCountry = ""

    for (rec in records) {
      if (rec.isBlank()) continue
      val fields = HashMap<String, String>(16)
      rec.split('¬').forEach { token ->
        val sepIdx = token.indexOf('÷')
        if (sepIdx > 0) {
          val k = token.substring(0, sepIdx).trim()
          val v = token.substring(sepIdx + 1).trim()
          fields[k] = v
        }
      }
      if (fields.isEmpty()) continue

      if (fields.containsKey("ZA") || fields.containsKey("ZE")) {
        val za = fields["ZA"].orEmpty()
        val splitIdx = za.indexOf(':')
        currentCountry =
          fields["ZY"].orEmpty().ifBlank {
            if (splitIdx > 0) za.substring(0, splitIdx).trim() else ""
          }
        currentLeagueName =
          if (splitIdx > 0) za.substring(splitIdx + 1).trim() else za.trim()
        currentLeague = classifyLeague(currentCountry, currentLeagueName)
        continue
      }

      val league = currentLeague ?: continue
      val matchId = fields["AA"]?.takeIf { it.isNotBlank() } ?: continue
      val homeTeam = (fields["AE"] ?: fields["CX"]).orEmpty().trim()
      val awayTeam = (fields["AF"] ?: fields["FH"]).orEmpty().trim()
      if (homeTeam.isEmpty() || awayTeam.isEmpty()) continue

      val kickoffSec = fields["AD"]?.toLongOrNull() ?: 0L
      val kickoffMillis = if (kickoffSec > 0L) kickoffSec * 1000L else 0L
      val abCode = fields["AB"].orEmpty()
      val acCode = fields["AC"].orEmpty()
      val homeScore = fields["AG"]?.toIntOrNull()
      val awayScore = fields["AH"]?.toIntOrNull()
      val liveMinute = (fields["AO"] ?: fields["AR"]).orEmpty().trim()
      val roundLabel = fields["ER"].orEmpty().trim()

      val status =
        when (abCode) {
          "2" -> MatchStatus.LIVE
          "3" -> MatchStatus.FINISHED
          "4", "5", "6", "7", "8" -> MatchStatus.POSTPONED
          else ->
            when (acCode) {
              "4", "5", "9", "36" -> MatchStatus.POSTPONED
              "3" -> MatchStatus.FINISHED
              "12", "13", "14", "38", "42" -> MatchStatus.LIVE
              else -> MatchStatus.SCHEDULED
            }
        }

      val statusDisplay =
        when (status) {
          MatchStatus.LIVE ->
            when {
              acCode == "38" -> "HT"
              liveMinute.isNotEmpty() -> if (liveMinute.endsWith("'")) liveMinute else "$liveMinute'"
              else -> "LIVE"
            }
          MatchStatus.FINISHED -> if (acCode == "10") "AET" else if (acCode == "11") "PEN" else "FT"
          MatchStatus.POSTPONED -> "PPD"
          MatchStatus.SCHEDULED -> formatKickoffClock(kickoffMillis)
        }

      results.add(
        SportsMatch(
          id = matchId,
          league = league,
          leagueRawName = currentLeagueName.ifBlank { league.id },
          homeTeam = cleanText(homeTeam),
          awayTeam = cleanText(awayTeam),
          homeScore = homeScore,
          awayScore = awayScore,
          kickoffMillis = kickoffMillis,
          status = status,
          minuteOrStatusText = statusDisplay,
          roundLabel = roundLabel,
        )
      )
    }

    return results.distinctBy { it.id }
  }

  internal fun parseFlashScoreMobiHtml(
    html: String,
    dayOffset: Int,
    nowMillis: Long = System.currentTimeMillis(),
  ): List<SportsMatch> {
    if (html.isBlank()) return emptyList()
    val results = mutableListOf<SportsMatch>()
    val baseDayCal =
      Calendar.getInstance().apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_YEAR, dayOffset)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }

    val h4Parts = html.split(Regex("(?i)<h4[^>]*>"))
    for (idx in 1 until h4Parts.size) {
      val part = h4Parts[idx]
      val closeH4 = part.indexOf("</h4>", ignoreCase = true)
      if (closeH4 <= 0) continue
      val headerText = cleanText(part.substring(0, closeH4))
      val colonIdx = headerText.indexOf(':')
      val country = if (colonIdx > 0) headerText.substring(0, colonIdx).trim() else ""
      val leagueName = if (colonIdx > 0) headerText.substring(colonIdx + 1).trim() else headerText
      val league = classifyLeague(country, leagueName) ?: continue

      val rest = part.substring(closeH4 + 5)
      val bottomCut =
        listOf(
          rest.indexOf("<div id=\"bottom", ignoreCase = true),
          rest.indexOf("<div id='bottom", ignoreCase = true),
          rest.indexOf("</body>", ignoreCase = true),
        ).filter { it >= 0 }.minOrNull() ?: rest.length
      val blockHtml = rest.substring(0, bottomCut.coerceAtMost(80_000))
      val rowRegex =
        Regex(
          """(?is)<span([^>]*)>\s*([^<]+?)\s*</span>\s*([^<]{2,90}?)\s*-\s*([^<]{2,90}?)\s*<a[^>]*href=["']/match/([^/"'?]+)[^"']*["'][^>]*>\s*([^<]*?)\s*</a>""",
        )

      rowRegex.findAll(blockHtml).forEach { row ->
        val spanAttrs = row.groupValues[1]
        val timeOrMin = cleanText(row.groupValues[2])
        val home = cleanText(row.groupValues[3])
        val away = cleanText(row.groupValues[4])
        val matchId = row.groupValues[5].trim()
        val scoreOrVersus = cleanText(row.groupValues[6])
        if (home.isEmpty() || away.isEmpty() || matchId.isEmpty()) return@forEach

        val scorePair = Regex("""^(\d+)\s*[:\-]\s*(\d+)$""").find(scoreOrVersus)
        val homeScore = scorePair?.groupValues?.get(1)?.toIntOrNull()
        val awayScore = scorePair?.groupValues?.get(2)?.toIntOrNull()

        val isLiveSpan =
          spanAttrs.contains("live", ignoreCase = true) ||
            timeOrMin.contains("'") ||
            timeOrMin.equals("HT", ignoreCase = true) ||
            timeOrMin.equals("Live", ignoreCase = true)

        val isPostponed =
          timeOrMin.contains("Postp", ignoreCase = true) ||
            timeOrMin.contains("Canc", ignoreCase = true) ||
            scoreOrVersus.contains("Postp", ignoreCase = true)

        val status =
          when {
            isPostponed -> MatchStatus.POSTPONED
            isLiveSpan -> MatchStatus.LIVE
            homeScore != null && awayScore != null -> MatchStatus.FINISHED
            else -> MatchStatus.SCHEDULED
          }

        val hmMatch = Regex("""(\d{1,2}):(\d{2})""").find(timeOrMin)
        val kickoffMs =
          if (hmMatch != null) {
            val cal = baseDayCal.clone() as Calendar
            cal.set(Calendar.HOUR_OF_DAY, hmMatch.groupValues[1].toInt().coerceIn(0, 23))
            cal.set(Calendar.MINUTE, hmMatch.groupValues[2].toInt().coerceIn(0, 59))
            cal.timeInMillis
          } else {
            baseDayCal.timeInMillis + 20L * 3_600_000L
          }

        val statusLabel =
          when (status) {
            MatchStatus.LIVE -> timeOrMin.ifBlank { "LIVE" }
            MatchStatus.FINISHED -> "FT"
            MatchStatus.POSTPONED -> "PPD"
            MatchStatus.SCHEDULED -> timeOrMin.ifBlank { formatKickoffClock(kickoffMs) }
          }

        results.add(
          SportsMatch(
            id = matchId,
            league = league,
            leagueRawName = leagueName,
            homeTeam = home,
            awayTeam = away,
            homeScore = homeScore,
            awayScore = awayScore,
            kickoffMillis = kickoffMs,
            status = status,
            minuteOrStatusText = statusLabel,
          )
        )
      }
    }

    return results.distinctBy { it.id }
  }

  internal fun classifyLeague(countryRaw: String, leagueRaw: String): SportsLeague? {
    val country = countryRaw.trim().uppercase(Locale.US)
    val league = leagueRaw.trim().lowercase(Locale.US)
    if (league.isEmpty()) return null

    // Reject youth, women, reserves, cup, and lower divisions strictly
    val excludedTokens =
      listOf(
        "women",
        "feminin",
        "féminin",
        "femminile",
        "frauen",
        "vrouwen",
        "u21",
        "u23",
        "u19",
        "u18",
        "u17",
        "primavera",
        "cup",
        "coupe",
        "pokal",
        "coppa",
        "beker",
        "play off",
        "play-off",
        "relegation",
        "super cup",
        "supercup",
        "trophée",
        "trophee",
        "throne",
        "trône",
        "trone",
        "botola 2",
        "gnf 2",
        "amateur",
        "excellence",
      )
    if (excludedTokens.any { token -> league.contains(token) }) return null

    return when {
      (country.contains("ENGLAND") || country.contains("ANGLETERRE")) &&
        (league == "premier league" || league.startsWith("premier league -") || league == "english premier league") ->
        SportsLeague.PREMIER_LEAGUE

      country.contains("FRANCE") &&
        (league == "ligue 1" || league.startsWith("ligue 1 ") || league.contains("ligue 1 mcdonald")) &&
        !league.contains("ligue 2") ->
        SportsLeague.LIGUE_1

      (country.contains("GERMANY") || country.contains("ALLEMAGNE")) &&
        (league == "bundesliga" || league.startsWith("bundesliga ")) &&
        !league.contains("2. bundesliga") &&
        !league.contains("3. liga") ->
        SportsLeague.BUNDESLIGA

      (country.contains("ITALY") || country.contains("ITALIE")) &&
        (league == "serie a" || league.startsWith("serie a ") || league.contains("serie a enilive")) &&
        !league.contains("serie b") &&
        !league.contains("serie c") ->
        SportsLeague.SERIE_A

      (country.contains("NETHERLANDS") || country.contains("PAYS-BAS") || country.contains("HOLLAND")) &&
        (league == "eredivisie" || league.startsWith("eredivisie ")) &&
        !league.contains("eerste") ->
        SportsLeague.EREDIVISIE

      (country.contains("MOROCCO") || country.contains("MAROC")) &&
        (league == "botola pro" || league.startsWith("botola pro") || league == "botola" || league == "botola 1") &&
        !league.contains("botola 2") &&
        !league.contains("botola pro 2") ->
        SportsLeague.BOTOLA_PRO

      else -> null
    }
  }

  private fun mergeMatchLists(
    primary: List<SportsMatch>,
    secondary: List<SportsMatch>,
    preferDirectNinja: Boolean,
  ): List<SportsMatch> {
    if (primary.isEmpty()) return secondary
    if (secondary.isEmpty()) return primary
    if (preferDirectNinja) return primary
    val merged = LinkedHashMap<String, SportsMatch>()
    primary.forEach { merged[it.id] = it }
    secondary.forEach { merged.putIfAbsent(it.id, it) }
    return merged.values.toList()
  }

  private fun formatKickoffClock(epochMillis: Long): String {
    if (epochMillis <= 0L) return "--:--"
    val sdf = SimpleDateFormat("HH:mm", Locale.US)
    return sdf.format(epochMillis)
  }

  private fun cleanText(raw: String): String =
    raw
      .replace(Regex("<[^>]+>"), " ")
      .replace("&amp;", "&")
      .replace("&apos;", "'")
      .replace("&#039;", "'")
      .replace("&quot;", "\"")
      .replace("&nbsp;", " ")
      .replace(Regex("\\s+"), " ")
      .trim()

  private fun cacheFileForDay(cacheDir: File, dayOffset: Int): File =
    File(cacheDir, "${CACHE_PREFIX}${dayOffset}_v1.json")

  fun loadCachedDay(cacheDir: File, dayOffset: Int): Pair<List<SportsMatch>, Long>? {
    val file = cacheFileForDay(cacheDir, dayOffset)
    if (!file.exists() || file.length() == 0L) return null
    if (file.length() > MAX_CACHE_FILE_BYTES) {
      runCatching { file.delete() }
      return null
    }
    return try {
      val root = JSONObject(file.readText(Charsets.UTF_8))
      val syncedAt = root.optLong("syncedAt", file.lastModified())
      val arr = root.optJSONArray("matches") ?: return null
      val list =
        buildList {
          for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val league = SportsLeague.fromId(o.optString("league", ""))
            if (league == SportsLeague.ALL) continue
            val status =
              runCatching { MatchStatus.valueOf(o.optString("status", "SCHEDULED")) }
                .getOrDefault(MatchStatus.SCHEDULED)
            add(
              SportsMatch(
                id = o.optString("id"),
                league = league,
                leagueRawName = o.optString("leagueRaw", league.id),
                homeTeam = o.optString("home"),
                awayTeam = o.optString("away"),
                homeScore = if (o.has("hs") && !o.isNull("hs")) o.optInt("hs") else null,
                awayScore = if (o.has("as") && !o.isNull("as")) o.optInt("as") else null,
                kickoffMillis = o.optLong("kickoff", 0L),
                status = status,
                minuteOrStatusText = o.optString("statusText", ""),
                roundLabel = o.optString("round", ""),
              )
            )
          }
        }
      if (list.isEmpty()) null else list to syncedAt
    } catch (t: Throwable) {
      AppLogger.logError("FlashScoreRepository.loadCachedDay($dayOffset)", t)
      runCatching { file.delete() }
      null
    }
  }

  private fun saveCachedDay(
    cacheDir: File,
    dayOffset: Int,
    matches: List<SportsMatch>,
    syncedAtMillis: Long,
  ) {
    runCatching {
      val arr = JSONArray()
      matches.forEach { m ->
        arr.put(
          JSONObject().apply {
            put("id", m.id)
            put("league", m.league.id)
            put("leagueRaw", m.leagueRawName)
            put("home", m.homeTeam)
            put("away", m.awayTeam)
            if (m.homeScore != null) put("hs", m.homeScore)
            if (m.awayScore != null) put("as", m.awayScore)
            put("kickoff", m.kickoffMillis)
            put("status", m.status.name)
            put("statusText", m.minuteOrStatusText)
            put("round", m.roundLabel)
          }
        )
      }
      val root =
        JSONObject().apply {
          put("syncedAt", syncedAtMillis)
          put("matches", arr)
        }
      cacheFileForDay(cacheDir, dayOffset).writeText(root.toString(), Charsets.UTF_8)
    }.onFailure {
      AppLogger.logError("FlashScoreRepository.saveCachedDay", it)
    }
  }
}

package com.example.data

import com.example.config.AppConstants
import com.example.model.ChannelEpg
import com.example.model.EpgProgram
import com.example.util.AppLogger
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

/**
 * High-precision supplemental EPG provider specifically targeting Canal+, Canal+ Live 1..12,
 * Canal+ Foot, Canal+ Sport, Canal+ Sport 360, beIN Sports 1..3, Infosport+, L'Équipe, and Eurosport.
 * Merges live Télérama / TVMag Le Figaro schedules and Canal+ Programme-TV JSON blocks.
 */
object FrenchSportsEpgProvider {
  private val FRANCE_PARIS_TIMEZONE: TimeZone
    get() = TimeZone.getTimeZone("Europe/Paris")

  private const val CACHE_FILE_NAME = "cached_french_sports_epg_v1.json"
  private const val CACHE_TTL_MILLIS = 90L * 60L * 1000L

  private data class ChannelGuideSource(
    val epgId: String,
    val teleramaSlug: String,
    val leFigaroUrl: String = "",
    val canalSlug: String = "",
  )

  private val SPORTS_CHANNEL_SOURCES =
    listOf(
      ChannelGuideSource(
        epgId = "CanalPlus.fr",
        teleramaSlug = "canal",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/34/tous-les-programmes-de-canal-",
        canalSlug = "canal-plus",
      ),
      ChannelGuideSource(
        epgId = "CanalPlusSport.fr",
        teleramaSlug = "canal-sport",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/35/tous-les-programmes-de-canal-sport",
        canalSlug = "canal-plus-sport",
      ),
      ChannelGuideSource(
        epgId = "CanalPlusFoot.fr",
        teleramaSlug = "canal-foot",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/1290/tous-les-programmes-de-canal-foot",
        canalSlug = "canal-plus-foot",
      ),
      ChannelGuideSource(
        epgId = "CanalPlusSport360.fr",
        teleramaSlug = "canal-sport-360",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/1291/tous-les-programmes-de-canal-sport-360",
        canalSlug = "canal-plus-sport-360",
      ),
      ChannelGuideSource(
        epgId = "beINSports1.fr",
        teleramaSlug = "bein-sports-1",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/732/tous-les-programmes-de-bein-sports-1",
      ),
      ChannelGuideSource(
        epgId = "beINSports2.fr",
        teleramaSlug = "bein-sports-2",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/733/tous-les-programmes-de-bein-sports-2",
      ),
      ChannelGuideSource(
        epgId = "beINSports3.fr",
        teleramaSlug = "bein-sports-3",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/788/tous-les-programmes-de-bein-sports-3",
      ),
      ChannelGuideSource(
        epgId = "Eurosport1.fr",
        teleramaSlug = "eurosport-1",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/76/tous-les-programmes-de-eurosport-1",
      ),
      ChannelGuideSource(
        epgId = "Eurosport2.fr",
        teleramaSlug = "eurosport-2",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/263/tous-les-programmes-de-eurosport-2",
      ),
      ChannelGuideSource(
        epgId = "InfosportPlus.fr",
        teleramaSlug = "infosport",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/107/tous-les-programmes-de-infosport",
      ),
      ChannelGuideSource(
        epgId = "LEquipe.fr",
        teleramaSlug = "l-equipe",
        leFigaroUrl = "https://tvmag.lefigaro.fr/programme-tv/chaine/492/tous-les-programmes-de-l-equipe",
      ),
    )

  private val CANAL_PROGRAMME_TV_URLS =
    listOf(
      "https://www.canalplus.com/programme-tv/",
      "https://www.canalplus.com/programme-tv/chaines/canal-plus-live/",
    )

  private data class ParsedFrenchSlot(
    val startMillis: Long,
    val endMillis: Long,
    val title: String,
    val description: String = "",
    val category: String = "",
  )

  fun loadCachedFrenchSportsEpg(
    cacheDir: File,
    nowMillis: Long = System.currentTimeMillis(),
  ): Map<String, ChannelEpg> {
    val cachedFile = File(cacheDir, CACHE_FILE_NAME)
    if (!cachedFile.exists() || cachedFile.length() == 0L) return emptyMap()
    return readCacheJson(cachedFile, nowMillis)
  }

  suspend fun fetchFrenchSportsEpgMap(
    httpClient: OkHttpClient,
    cacheDir: File,
    nowMillis: Long = System.currentTimeMillis(),
    forceRefresh: Boolean = false,
  ): Map<String, ChannelEpg> =
    withContext(Dispatchers.IO) {
      val cachedFile = File(cacheDir, CACHE_FILE_NAME)
      if (!forceRefresh && cachedFile.exists() && cachedFile.length() > 0L) {
        val age = nowMillis - cachedFile.lastModified()
        if (age in 0L until CACHE_TTL_MILLIS) {
          val fromCache = readCacheJson(cachedFile, nowMillis)
          if (fromCache.isNotEmpty()) {
            return@withContext fromCache
          }
        }
      }

      val result = LinkedHashMap<String, ChannelEpg>()
      try {
        coroutineScope {
          val canalPortalJobs =
            CANAL_PROGRAMME_TV_URLS.map { url ->
              async {
                runCatching {
                  val html = fetchUrlString(httpClient, url)
                  if (html.isNotBlank()) parseCanalProgrammeTvHtml(html, nowMillis) else emptyMap()
                }.getOrDefault(emptyMap())
              }
            }

          val perChannelJobs =
            SPORTS_CHANNEL_SOURCES.map { src ->
              async {
                val teleramaUrl = "https://television.telerama.fr/chaine/${src.teleramaSlug}"
                val candidateUrls =
                  buildList {
                    add(teleramaUrl)
                    if (src.leFigaroUrl.isNotBlank()) add(src.leFigaroUrl)
                  }
                for (url in candidateUrls) {
                  val html = runCatching { fetchUrlString(httpClient, url) }.getOrDefault("")
                  if (html.isBlank()) continue
                  val parsed = parseScheduleHtml(html, src.epgId, nowMillis)
                  if (parsed != null && parsed.upcoming.size >= 2) {
                    return@async src.epgId to parsed
                  }
                }
                null
              }
            }

          canalPortalJobs.awaitAll().forEach { portalMap ->
            portalMap.forEach { (epgId, chEpg) ->
              val prev = result[epgId]
              if (prev == null || chEpg.upcoming.size > prev.upcoming.size) {
                result[epgId] = chEpg
              }
            }
          }

          perChannelJobs.awaitAll().filterNotNull().forEach { (epgId, chEpg) ->
            val prev = result[epgId]
            if (prev == null || chEpg.upcoming.size > prev.upcoming.size) {
              result[epgId] = chEpg
            }
          }
        }

        if (result.isNotEmpty()) {
          writeCacheJson(cachedFile, result)
          AppLogger.log("FrenchSportsEpgProvider synced ${result.size} Canal+/Sports schedules")
        }
      } catch (t: Throwable) {
        AppLogger.logError("FrenchSportsEpgProvider.fetchFrenchSportsEpgMap", t)
      }

      if (result.isEmpty() && cachedFile.exists()) {
        return@withContext readCacheJson(cachedFile, nowMillis)
      }
      result
    }

  private fun fetchUrlString(httpClient: OkHttpClient, url: String): String {
    val req =
      Request.Builder()
        .url(url)
        .header("User-Agent", AppConstants.STREAM_USER_AGENT)
        .header("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")
        .header("Accept-Language", "fr-FR,fr;q=0.9,en;q=0.8")
        .build()
    return httpClient.newCall(req).execute().use { resp ->
      if (!resp.isSuccessful) "" else resp.body?.string().orEmpty()
    }
  }

  internal fun parseCanalProgrammeTvHtml(
    html: String,
    nowMillis: Long = System.currentTimeMillis(),
  ): Map<String, ChannelEpg> {
    if (html.isBlank()) return emptyMap()
    val output = LinkedHashMap<String, ChannelEpg>()

    // 1. Scan JSON-LD BroadcastEvent / TVSeries blocks or embedded __data JSON payloads
    val canalLiveMap = HashMap<String, MutableList<ParsedFrenchSlot>>()
    val jsonScriptRegex =
      Regex("""<script[^>]*>(.*?)</script>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))

    jsonScriptRegex.findAll(html).forEach { scriptMatch ->
      val body = scriptMatch.groupValues[1].trim()
      if (body.length < 40) return@forEach
      val looksLikeCanalSchedule =
        body.contains("canal", ignoreCase = true) &&
          (body.contains("startDate", ignoreCase = true) ||
            body.contains("startTime", ignoreCase = true) ||
            body.contains("beginTime", ignoreCase = true) ||
            body.contains("diffusions", ignoreCase = true))
      if (!looksLikeCanalSchedule) return@forEach

      val jsonStart = body.indexOf('{')
      val jsonEnd = body.lastIndexOf('}')
      if (jsonStart in 0 until jsonEnd) {
        runCatching {
          val cleanJson = body.substring(jsonStart, jsonEnd + 1)
          extractCanalProgramsRecursively(JSONObject(cleanJson), null, canalLiveMap)
        }
      }
    }

    canalLiveMap.forEach { (canonicalEpgId, rawSlots) ->
      buildChannelEpgFromSlots(canonicalEpgId, rawSlots, nowMillis)?.let { epg ->
        output[canonicalEpgId] = epg
      }
    }
    return output
  }

  private fun extractCanalProgramsRecursively(
    obj: JSONObject,
    inheritedChannelName: String?,
    collector: MutableMap<String, MutableList<ParsedFrenchSlot>>,
  ) {
    val candidateChName =
      listOf("channelName", "chaine", "serviceName", "channelTitle", "displayName", "station")
        .firstNotNullOfOrNull { key -> obj.optString(key, "").trim().takeIf { it.isNotEmpty() } }
        ?: (obj.optJSONObject("publishedOn")?.optString("name", "")?.trim()?.takeIf { it.isNotEmpty() })
        ?: inheritedChannelName

    val title =
      listOf("title", "name", "programTitle", "libelle", "headline")
        .firstNotNullOfOrNull { key -> obj.optString(key, "").trim().takeIf { it.isNotEmpty() } }
    val rawStart =
      listOf("startDate", "startTime", "beginTime", "dateDebut", "start")
        .firstNotNullOfOrNull { key -> obj.opt(key)?.toString()?.trim()?.takeIf { it.isNotEmpty() } }
    val rawEnd =
      listOf("endDate", "endTime", "dateFin", "end")
        .firstNotNullOfOrNull { key -> obj.opt(key)?.toString()?.trim()?.takeIf { it.isNotEmpty() } }

    if (!candidateChName.isNullOrBlank() && !title.isNullOrBlank() && !rawStart.isNullOrBlank()) {
      val startMs = parseFlexibleTimestamp(rawStart)
      if (startMs > 0L) {
        val parsedEnd = rawEnd?.let { parseFlexibleTimestamp(it) } ?: 0L
        val endMs = if (parsedEnd > startMs) parsedEnd else startMs + 90L * 60_000L
        val epgId = mapFrenchChannelNameToEpgId(candidateChName)
        if (epgId != null) {
          val subTitle = obj.optString("subTitle", "").trim()
          val desc = obj.optString("description", obj.optString("summary", "")).trim()
          val fullTitle =
            if (subTitle.isNotEmpty() && !title.contains(subTitle, ignoreCase = true)) {
              "$title — $subTitle"
            } else {
              title
            }
          val slots = collector.getOrPut(epgId) { mutableListOf() }
          slots.add(ParsedFrenchSlot(startMs, endMs, cleanHtmlText(fullTitle), cleanHtmlText(desc)))
        }
      }
    }

    val keys = obj.keys()
    while (keys.hasNext()) {
      val key = keys.next()
      when (val value = obj.opt(key)) {
        is JSONObject -> extractCanalProgramsRecursively(value, candidateChName, collector)
        is JSONArray -> {
          for (i in 0 until value.length()) {
            val child = value.optJSONObject(i)
            if (child != null) {
              extractCanalProgramsRecursively(child, candidateChName, collector)
            }
          }
        }
      }
    }
  }

  internal fun parseScheduleHtml(
    html: String,
    epgId: String,
    nowMillis: Long = System.currentTimeMillis(),
  ): ChannelEpg? {
    if (html.isBlank()) return null
    val slots = mutableListOf<ParsedFrenchSlot>()

    // 1. Embedded JSON-LD / JSON objects
    val jsonLdRegex =
      Regex("""<script[^>]*type=["']application/ld\+json["'][^>]*>(.*?)</script>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    jsonLdRegex.findAll(html).forEach { match ->
      val body = match.groupValues[1].trim()
      runCatching {
        val tempCollector = HashMap<String, MutableList<ParsedFrenchSlot>>()
        if (body.startsWith("[")) {
          val arr = JSONArray(body)
          for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let { extractCanalProgramsRecursively(it, epgId, tempCollector) }
          }
        } else if (body.startsWith("{")) {
          extractCanalProgramsRecursively(JSONObject(body), epgId, tempCollector)
        }
        tempCollector.values.forEach { slots.addAll(it) }
      }
    }

    // 2. HTML time markers ("20h45" / "20:45" followed by program title / subtitle)
    if (slots.size < 2) {
      val dayStartParis = startOfParisDayMillis(nowMillis)
      val htmlTimeTitleRegex =
        Regex(
          """(?is)(?:<time[^>]*>|\b)([0-2]?\d)[h:]([0-5]\d)(?:\s*</time>)?\s*(?:<[^>]+>\s*){0,6}([^<\n\r]{3,140})""",
        )
      val parsedPairs = mutableListOf<Pair<Int, String>>()
      htmlTimeTitleRegex.findAll(html).forEach { m ->
        val hh = m.groupValues[1].toIntOrNull() ?: return@forEach
        val mm = m.groupValues[2].toIntOrNull() ?: return@forEach
        if (hh !in 0..23 || mm !in 0..59) return@forEach
        val title = cleanHtmlText(m.groupValues[3])
        if (title.length < 3 ||
          title.contains("cookie", ignoreCase = true) ||
          title.contains("confidentialité", ignoreCase = true) ||
          title.contains("publicité", ignoreCase = true)
        ) {
          return@forEach
        }
        parsedPairs.add((hh * 60 + mm) to title)
      }

      if (parsedPairs.size >= 2) {
        val normalized = mutableListOf<Pair<Int, String>>()
        var dayOffsetMin = 0
        var lastMin = -1
        for ((minOfDay, title) in parsedPairs) {
          val adjusted = minOfDay + dayOffsetMin
          val finalMin =
            if (lastMin >= 0 && adjusted + 180 < lastMin) {
              dayOffsetMin += 24 * 60
              minOfDay + dayOffsetMin
            } else {
              adjusted
            }
          if (normalized.none { kotlin.math.abs(it.first - finalMin) < 5 && it.second == title }) {
            normalized.add(finalMin to title)
            lastMin = finalMin
          }
        }

        for (i in normalized.indices) {
          val startMin = normalized[i].first
          val nextMin = normalized.getOrNull(i + 1)?.first ?: (startMin + 90)
          val startMs = dayStartParis + startMin * 60_000L
          val endMs = (dayStartParis + nextMin * 60_000L).coerceAtLeast(startMs + 20L * 60_000L)
          slots.add(ParsedFrenchSlot(startMillis = startMs, endMillis = endMs, title = normalized[i].second))
        }
      }
    }

    return buildChannelEpgFromSlots(epgId, slots, nowMillis)
  }

  private fun buildChannelEpgFromSlots(
    epgId: String,
    rawSlots: List<ParsedFrenchSlot>,
    nowMillis: Long,
  ): ChannelEpg? {
    if (rawSlots.isEmpty()) return null
    val programs =
      rawSlots
        .filter { it.title.isNotBlank() && it.endMillis > it.startMillis }
        .distinctBy { "${it.startMillis}_${it.title.lowercase(Locale.US)}" }
        .sortedBy { it.startMillis }
        .map { slot ->
          EpgProgram(
            channelId = epgId,
            title = slot.title,
            description = slot.description,
            startMillis = slot.startMillis,
            endMillis = slot.endMillis,
            category = slot.category,
          )
        }
    if (programs.isEmpty()) return null
    val current = programs.firstOrNull { nowMillis in it.startMillis until it.endMillis }
    val next = programs.firstOrNull { it.startMillis > nowMillis }
    return ChannelEpg(
      current = current,
      next = next,
      upcoming = programs.take(72),
    )
  }

  internal fun mapFrenchChannelNameToEpgId(rawName: String): String? {
    val clean =
      rawName
        .trim()
        .lowercase(Locale.US)
        .replace("+", "plus")
        .replace(Regex("[^a-z0-9]"), "")
    if (clean.isEmpty()) return null

    // Match Canal+ Live 1..19 strictly by number first!
    val liveMatch = Regex("""canalplus(?:live|event)?0*(\d{1,2})""").find(clean)
    if (clean.contains("canallive") || clean.contains("canalpluslive") || clean.contains("canalplusevent")) {
      val numMatch = Regex("""(\d{1,2})$""").find(clean) ?: liveMatch
      val num = numMatch?.groupValues?.getOrNull(1)?.toIntOrNull()
      if (num != null && num in 1..19) {
        return "CanalPlusLive$num.fr"
      }
    }

    return when {
      clean == "canal" || clean == "canalplus" || clean == "canalplusfr" -> "CanalPlus.fr"
      clean.contains("canalplusfoot") || clean.contains("canalfoot") -> "CanalPlusFoot.fr"
      clean.contains("canalplussport360") || clean.contains("canalsport360") -> "CanalPlusSport360.fr"
      clean.contains("canalplussport") || clean.contains("canalsport") -> "CanalPlusSport.fr"
      clean.contains("infosport") -> "InfosportPlus.fr"
      clean.contains("beinsports1") || clean.contains("beinsport1") -> "beINSports1.fr"
      clean.contains("beinsports2") || clean.contains("beinsport2") -> "beINSports2.fr"
      clean.contains("beinsports3") || clean.contains("beinsport3") -> "beINSports3.fr"
      clean.contains("eurosport1") -> "Eurosport1.fr"
      clean.contains("eurosport2") -> "Eurosport2.fr"
      clean.contains("lequipe") || clean.contains("lachainelequipe") -> "LEquipe.fr"
      else -> null
    }
  }

  private fun parseFlexibleTimestamp(raw: String): Long {
    val clean = raw.trim()
    clean.toLongOrNull()?.let { numeric ->
      return if (numeric < 10_000_000_000L) numeric * 1000L else numeric
    }
    val patterns =
      listOf(
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd HH:mm:ss",
      )
    for (pattern in patterns) {
      runCatching {
        val sdf = SimpleDateFormat(pattern, Locale.US)
        if (!pattern.contains("XXX")) {
          sdf.timeZone = if (pattern.endsWith("'Z'")) TimeZone.getTimeZone("UTC") else FRANCE_PARIS_TIMEZONE
        }
        sdf.parse(clean)?.time?.let { return it }
      }
    }
    return 0L
  }

  private fun startOfParisDayMillis(nowMillis: Long): Long =
    Calendar.getInstance(FRANCE_PARIS_TIMEZONE).apply {
      timeInMillis = nowMillis
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis

  private fun cleanHtmlText(raw: String): String =
    raw
      .replace(Regex("<[^>]+>"), " ")
      .replace("&amp;", "&")
      .replace("&apos;", "'")
      .replace("&#039;", "'")
      .replace("&#39;", "'")
      .replace("&quot;", "\"")
      .replace("&nbsp;", " ")
      .replace(Regex("\\s+"), " ")
      .trim()

  private fun writeCacheJson(cacheFile: File, map: Map<String, ChannelEpg>) {
    runCatching {
      val root = JSONObject()
      map.forEach { (epgId, channelEpg) ->
        val arr = JSONArray()
        channelEpg.upcoming.forEach { prog ->
          arr.put(
            JSONObject().apply {
              put("t", prog.title)
              put("d", prog.description)
              put("s", prog.startMillis)
              put("e", prog.endMillis)
              put("c", prog.category)
            }
          )
        }
        root.put(epgId, arr)
      }
      cacheFile.writeText(root.toString(), Charsets.UTF_8)
    }
  }

  private fun readCacheJson(cacheFile: File, nowMillis: Long): Map<String, ChannelEpg> =
    runCatching {
      val root = JSONObject(cacheFile.readText(Charsets.UTF_8))
      val result = LinkedHashMap<String, ChannelEpg>()
      val keys = root.keys()
      while (keys.hasNext()) {
        val epgId = keys.next()
        val arr = root.optJSONArray(epgId) ?: continue
        val list =
          buildList {
            for (i in 0 until arr.length()) {
              val item = arr.optJSONObject(i) ?: continue
              val title = item.optString("t", "").trim()
              val start = item.optLong("s", 0L)
              val end = item.optLong("e", 0L)
              if (title.isNotEmpty() && end > start) {
                add(
                  EpgProgram(
                    channelId = epgId,
                    title = title,
                    description = item.optString("d", ""),
                    startMillis = start,
                    endMillis = end,
                    category = item.optString("c", ""),
                  )
                )
              }
            }
          }.sortedBy { it.startMillis }
        if (list.isNotEmpty()) {
          result[epgId] =
            ChannelEpg(
              current = list.firstOrNull { nowMillis in it.startMillis until it.endMillis },
              next = list.firstOrNull { it.startMillis > nowMillis },
              upcoming = list,
            )
        }
      }
      result
    }.getOrDefault(emptyMap())
}

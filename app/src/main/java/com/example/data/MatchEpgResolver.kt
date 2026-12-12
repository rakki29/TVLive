package com.example.data

import com.example.config.AppConstants
import com.example.model.Channel
import com.example.model.ChannelEpg
import com.example.model.EpgProgram
import com.example.model.MatchBroadcastMatch
import com.example.model.MatchStatus
import com.example.model.SportsLeague
import com.example.model.SportsMatch
import java.text.Normalizer
import java.util.Locale

/**
 * Resolves any FlashScore match (finished, live, or scheduled) to exact broadcasting TV channels
 * via real XMLTV / FrenchSports EPG schedules, with strong priority for Canal+, Canal+ Live 1..12,
 * Canal+ Foot, Canal+ Sport, and sports bouquets.
 */
object MatchEpgResolver {

  private val TEAM_ALIASES: Map<String, List<String>> =
    mapOf(
      // Premier League
      "arsenal" to listOf("arsenal", "أرسنال", "ارسنال"),
      "aston villa" to listOf("aston villa", "villa", "أستون فيلا"),
      "bournemouth" to listOf("bournemouth", "afc bournemouth", "بورنموث"),
      "brentford" to listOf("brentford", "برينتفورد"),
      "brighton" to listOf("brighton", "brighton & hove", "برايتون"),
      "chelsea" to listOf("chelsea", "تشيلسي"),
      "crystal palace" to listOf("crystal palace", "كريستال بالاس"),
      "everton" to listOf("everton", "إيفرتون", "ايفرتون"),
      "fulham" to listOf("fulham", "فولهام"),
      "ipswich" to listOf("ipswich", "ipswich town", "إبسويتش"),
      "leicester" to listOf("leicester", "leicester city", "ليستر"),
      "liverpool" to listOf("liverpool", "ليفربول"),
      "manchester city" to listOf("manchester city", "man city", "man. city", "مانشستر سيتي"),
      "manchester united" to listOf("manchester united", "manchester utd", "man united", "man utd", "man. united", "مانشستر يونايتد"),
      "newcastle" to listOf("newcastle", "newcastle united", "نيوكاسل"),
      "nottingham" to listOf("nottingham forest", "nottingham", "nottm forest", "نوتنغهام"),
      "southampton" to listOf("southampton", "ساوثهامبتون"),
      "tottenham" to listOf("tottenham", "tottenham hotspur", "spurs", "توتنهام"),
      "west ham" to listOf("west ham", "west ham united", "وست هام"),
      "wolves" to listOf("wolves", "wolverhampton", "وولفرهامبتون"),
      // Ligue 1
      "psg" to listOf("psg", "paris saint germain", "paris saint-germain", "paris sg", "paris", "باريس سان جيرمان"),
      "marseille" to listOf("marseille", "olympique marseille", "olympique de marseille", "om", "مارسيليا", "أولمبيك مرسيليا"),
      "lyon" to listOf("lyon", "olympique lyonnais", "ol", "ليون"),
      "monaco" to listOf("monaco", "as monaco", "موناكو"),
      "lille" to listOf("lille", "losc", "losc lille", "ليل"),
      "lens" to listOf("lens", "rc lens", "لانس"),
      "nice" to listOf("nice", "ogc nice", "نيس"),
      "rennes" to listOf("rennes", "stade rennais", "رين"),
      "brest" to listOf("brest", "stade brestois", "بريست"),
      "strasbourg" to listOf("strasbourg", "rc strasbourg", "ستراسبورغ"),
      "nantes" to listOf("nantes", "fc nantes", "نانت"),
      "toulouse" to listOf("toulouse", "toulouse fc", "تولوز"),
      "montpellier" to listOf("montpellier", "مونبلييه"),
      "reims" to listOf("reims", "stade de reims", "ريمس"),
      "auxerre" to listOf("auxerre", "aj auxerre", "أوكسير"),
      "angers" to listOf("angers", "angers sco", "أنجيه"),
      "le havre" to listOf("le havre", "hac", "لوهافر"),
      "saint etienne" to listOf("saint etienne", "saint-etienne", "saint-étienne", "st etienne", "asse", "سانت إتيان"),
      // Bundesliga
      "bayern munich" to listOf("bayern", "bayern munich", "bayern munchen", "bayern münchen", "fc bayern", "بايرن ميونخ"),
      "dortmund" to listOf("dortmund", "borussia dortmund", "bvb", "بوروسيا دورتموند", "دورتموند"),
      "leverkusen" to listOf("leverkusen", "bayer leverkusen", "bayer 04", "باير ليفركوزن", "ليفركوزن"),
      "rb leipzig" to listOf("leipzig", "rb leipzig", "لايبزيغ"),
      "stuttgart" to listOf("stuttgart", "vfb stuttgart", "شتوتغارت"),
      "eintracht frankfurt" to listOf("frankfurt", "eintracht frankfurt", "آينتراخت فرانكفورت"),
      "freiburg" to listOf("freiburg", "sc freiburg", "فرايبورغ"),
      "wolfsburg" to listOf("wolfsburg", "vfl wolfsburg", "فولفسبورغ"),
      "monchengladbach" to listOf("monchengladbach", "m'gladbach", "gladbach", "borussia monchengladbach", "بوروسيا مونشنغلادباخ"),
      "werder bremen" to listOf("werder bremen", "bremen", "فيردر بريمن"),
      "hoffenheim" to listOf("hoffenheim", "tsg hoffenheim", "هوفنهايم"),
      "mainz" to listOf("mainz", "mainz 05", "ماينز"),
      "augsburg" to listOf("augsburg", "أوغسبورغ"),
      "union berlin" to listOf("union berlin", "يونيون برلين"),
      "st pauli" to listOf("st pauli", "st. pauli", "سانت باولي"),
      "bochum" to listOf("bochum", "بوخوم"),
      "heidenheim" to listOf("heidenheim", "هايدنهايم"),
      // Serie A
      "inter" to listOf("inter", "inter milan", "internazionale", "fc inter", "إنتر ميلان", "انتر ميلان"),
      "ac milan" to listOf("ac milan", "milan", "ميلان", "إي سي ميلان"),
      "juventus" to listOf("juventus", "juve", "يوفنتوس"),
      "napoli" to listOf("napoli", "ssc napoli", "نابولي"),
      "atalanta" to listOf("atalanta", "أتالانتا"),
      "roma" to listOf("roma", "as roma", "روما"),
      "lazio" to listOf("lazio", "ss lazio", "لاتسيو"),
      "fiorentina" to listOf("fiorentina", "فيورنتينا"),
      "bologna" to listOf("bologna", "بولونيا"),
      "torino" to listOf("torino", "تورينو"),
      "udinese" to listOf("udinese", "أودينيزي"),
      "genoa" to listOf("genoa", "جنوى"),
      "cagliari" to listOf("cagliari", "كالياري"),
      "empoli" to listOf("empoli", "إمبولي"),
      "lecce" to listOf("lecce", "ليتشي"),
      "parma" to listOf("parma", "بارما"),
      "verona" to listOf("verona", "hellas verona", "هيلاس فيرونا"),
      "como" to listOf("como", "كومو"),
      "venezia" to listOf("venezia", "فينيزيا"),
      "monza" to listOf("monza", "مونزا"),
      // Eredivisie
      "ajax" to listOf("ajax", "afc ajax", "أياكس"),
      "psv" to listOf("psv", "psv eindhoven", "آيندهوفن"),
      "feyenoord" to listOf("feyenoord", "فينورد"),
      "az alkmaar" to listOf("az alkmaar", "az", "ألكمار"),
      "twente" to listOf("twente", "fc twente", "تفينتي"),
      "utrecht" to listOf("utrecht", "fc utrecht", "أوتريخت"),
      "sparta rotterdam" to listOf("sparta rotterdam", "سبارتا روتردام"),
      "go ahead eagles" to listOf("go ahead eagles", "جو أهيد إيجلز"),
      "nec" to listOf("nec", "nec nijmegen"),
      "heerenveen" to listOf("heerenveen", "sc heerenveen", "هيرينفين"),
      "groningen" to listOf("groningen", "fc groningen", "غرونينغن"),
      // Moroccan Botola Pro
      "raja casablanca" to listOf("raja", "raja casablanca", "rca", "الرجاء", "الرجاء الرياضي"),
      "wydad casablanca" to listOf("wydad", "wydad casablanca", "wac", "الوداد", "الوداد الرياضي"),
      "as far" to listOf("as far", "far rabat", "الجيش الملكي"),
      "rs berkane" to listOf("berkane", "rs berkane", "rsb", "نهضة بركان"),
      "fus rabat" to listOf("fus", "fus rabat", "الفتح الرباطي"),
      "maghreb fes" to listOf("maghreb fes", "mas fes", "المغرب الفاسي"),
      "olympic safi" to listOf("olympic safi", "ocs", "أولمبيك آسفي"),
      "ittihad tanger" to listOf("tanger", "ittihad tanger", "irt", "اتحاد طنجة"),
      "hassania agadir" to listOf("agadir", "hassania agadir", "husa", "حسنية أكادير"),
      "moghreb tetouan" to listOf("tetouan", "mat", "moghreb tetouan", "المغرب التطواني"),
      "union touarga" to listOf("touarga", "union touarga", "uts", "اتحاد تواركة"),
      "renaissance zemamra" to listOf("zemamra", "rcaz", "نهضة الزمامرة"),
      "codm meknes" to listOf("meknes", "codm", "النادي المكناسي"),
      "difaa el jadidi" to listOf("jadida", "difaa", "dhj", "الدفاع الحسني الجديدي"),
    )

  private val GENERIC_CLUB_TOKENS =
    setOf("fc", "sc", "as", "ac", "us", "rc", "ogc", "aj", "vfb", "vfl", "rb", "tsg", "fsv", "sv", "afc", "cf", "de", "la", "le", "les", "et", "st", "united", "city", "town")

  private fun leagueKeywords(league: SportsLeague): List<String> =
    when (league) {
      SportsLeague.PREMIER_LEAGUE -> listOf("premier league", "angleterre", "pl", "الدوري الإنجليزي")
      SportsLeague.LIGUE_1 -> listOf("ligue 1", "mcdonald", "l1", "الدوري الفرنسي")
      SportsLeague.BUNDESLIGA -> listOf("bundesliga", "allemagne", "الدوري الألماني")
      SportsLeague.SERIE_A -> listOf("serie a", "italie", "الدوري الإيطالي")
      SportsLeague.EREDIVISIE -> listOf("eredivisie", "pays-bas", "الدوري الهولندي")
      SportsLeague.BOTOLA_PRO -> listOf("botola", "البطولة", "morocco", "maroc", "الدوري المغربي")
      SportsLeague.ALL -> listOf("football", "direct", "live")
    }

  fun resolveBroadcastChannels(
    match: SportsMatch,
    channels: List<Channel>,
    epgMap: Map<String, ChannelEpg>,
    channelTimeshiftWindowsMs: Map<String, Long> = emptyMap(),
    nowMillis: Long = System.currentTimeMillis(),
  ): List<MatchBroadcastMatch> {
    if (channels.isEmpty()) return emptyList()

    // Moroccan Botola Pro is broadcast exclusively on Moroccan Arryadia (الرياضية المغربية):
    // skip searching any other channels completely.
    if (match.league == SportsLeague.BOTOLA_PRO) {
      return resolveExclusiveBotolaArryadia(
        match = match,
        channels = channels,
        epgMap = epgMap,
        channelTimeshiftWindowsMs = channelTimeshiftWindowsMs,
        nowMillis = nowMillis,
      )
    }

    val homeVariants = expandTeamVariants(match.homeTeam)
    val awayVariants = expandTeamVariants(match.awayTeam)
    val leagueTokens = leagueKeywords(match.league)
    val exactMatches = mutableListOf<MatchBroadcastMatch>()

    channels.forEach { ch ->
      val chEpg = PlaylistRepository.findEpgForChannel(ch, epgMap) ?: return@forEach
      val programs =
        buildList {
          chEpg.current?.let { add(it) }
          chEpg.next?.let { add(it) }
          addAll(chEpg.upcoming)
        }.distinctBy { "${it.startMillis}_${it.title}" }

      var bestProgram: EpgProgram? = null
      var bestScore = 0
      var bestReason = ""

      for (prog in programs) {
        val haystack = normalizeSearchText("${prog.title} ${prog.subtitle} ${prog.description} ${prog.category}")
        if (haystack.isEmpty()) continue

        val homeHit = matchesAnyTeamVariant(haystack, homeVariants)
        val awayHit = matchesAnyTeamVariant(haystack, awayVariants)
        val leagueHit = leagueTokens.any { haystack.contains(it) }

        if (!homeHit && !awayHit) continue

        var score = 0
        if (homeHit && awayHit) {
          score += 130
        } else {
          // Single team match is strong if kickoff also aligns OR league keyword appears
          val timeDeltaMs =
            if (match.kickoffMillis > 0L) kotlin.math.abs(prog.startMillis - match.kickoffMillis) else Long.MAX_VALUE
          if (leagueHit || timeDeltaMs <= 3L * 3_600_000L) {
            score += 75
          } else {
            score += 40
          }
        }

        if (leagueHit) score += 20

        // Time proximity scoring
        if (match.kickoffMillis > 0L) {
          val diffHours = kotlin.math.abs(prog.startMillis - match.kickoffMillis) / 3_600_000.0
          when {
            diffHours <= 0.6 -> score += 45
            diffHours <= 2.5 -> score += 25
            diffHours <= 14.0 -> score += 10
          }
        }

        // Priority channel scoring (Canal+ Live 1..12, Canal+, Canal+ Foot, Canal+ Sport, beIN Sports)
        score += channelSportsPriorityBonus(ch, match.league)

        if (score > bestScore) {
          bestScore = score
          bestProgram = prog
          bestReason =
            when {
              homeHit && awayHit -> "${match.homeTeam} vs ${match.awayTeam}"
              homeHit -> match.homeTeam
              else -> match.awayTeam
            }
        }
      }

      if (bestProgram != null && bestScore >= 70) {
        val isAiringNow =
          nowMillis in bestProgram.startMillis..bestProgram.endMillis ||
            (match.status == MatchStatus.LIVE && kotlin.math.abs(bestProgram.startMillis - nowMillis) <= 3L * 3_600_000L)
        val tsWindow = channelTimeshiftWindowsMs[ch.id] ?: 0L
        val timeshiftOk =
          tsWindow >= AppConstants.MIN_TIMESHIFT_WINDOW_MS &&
            bestProgram.startMillis < nowMillis &&
            bestProgram.endMillis > (nowMillis - tsWindow)

        exactMatches.add(
          MatchBroadcastMatch(
            channel = ch,
            program = bestProgram,
            confidenceScore = bestScore,
            isExactEpgMatch = true,
            isCurrentlyAiring = isAiringNow,
            isTimeshiftAvailable = timeshiftOk,
            matchedReason = bestReason,
          )
        )
      }
    }

    if (exactMatches.isNotEmpty()) {
      return exactMatches.sortedWith(
        compareByDescending<MatchBroadcastMatch> { it.isExactEpgMatch }
          .thenByDescending { it.isCurrentlyAiring }
          .thenByDescending { it.confidenceScore }
      )
    }

    // Fallback: When external XMLTV lacks fixture titles yet (common for Canal+ Live overflow feeds),
    // rank Canal+, Canal+ Live 1..12, Canal+ Foot, Canal+ Sport, and sports channels by league rights.
    return recommendedSportsChannelsForLeague(match.league, channels, epgMap, channelTimeshiftWindowsMs, nowMillis)
  }

  fun computeMatchChannelBadges(
    matches: List<SportsMatch>,
    channels: List<Channel>,
    epgMap: Map<String, ChannelEpg>,
  ): Map<String, String> {
    if (matches.isEmpty() || channels.isEmpty()) return emptyMap()
    val result = HashMap<String, String>(matches.size)
    val arryadiaName = findArryadiaChannel(channels)?.let { it.nameEn.ifBlank { it.nameAr } }
    for (match in matches) {
      if (match.league == SportsLeague.BOTOLA_PRO) {
        if (!arryadiaName.isNullOrBlank()) {
          result[match.id] = arryadiaName
        }
        continue
      }
      if (epgMap.isEmpty()) continue
      val topExact =
        resolveBroadcastChannels(match, channels, epgMap)
          .firstOrNull { it.isExactEpgMatch }
      if (topExact != null) {
        result[match.id] = topExact.channel.nameEn.ifBlank { topExact.channel.nameAr }
      }
    }
    return result
  }

  private fun findArryadiaChannel(channels: List<Channel>): Channel? =
    channels.firstOrNull { ch ->
      ch.id.equals("snrt_arryadia", ignoreCase = true) ||
        ch.epgId.equals("Arryadia.ma", ignoreCase = true) ||
        ch.nameEn.contains("arryadia", ignoreCase = true) ||
        ch.nameAr.contains("الرياضية")
    }

  private fun resolveExclusiveBotolaArryadia(
    match: SportsMatch,
    channels: List<Channel>,
    epgMap: Map<String, ChannelEpg>,
    channelTimeshiftWindowsMs: Map<String, Long>,
    nowMillis: Long,
  ): List<MatchBroadcastMatch> {
    val arryadia = findArryadiaChannel(channels) ?: return emptyList()
    val chEpg = PlaylistRepository.findEpgForChannel(arryadia, epgMap)
    val programs =
      chEpg?.let { epg ->
        buildList {
          epg.current?.let { add(it) }
          epg.next?.let { add(it) }
          addAll(epg.upcoming)
        }.distinctBy { "${it.startMillis}_${it.title}" }
      }.orEmpty()

    val homeVariants = expandTeamVariants(match.homeTeam)
    val awayVariants = expandTeamVariants(match.awayTeam)
    val matchedProgram =
      programs.firstOrNull { prog ->
        val haystack = normalizeSearchText("${prog.title} ${prog.subtitle} ${prog.description}")
        matchesAnyTeamVariant(haystack, homeVariants) || matchesAnyTeamVariant(haystack, awayVariants)
      }
        ?: if (match.kickoffMillis > 0L) {
          programs.minByOrNull { kotlin.math.abs(it.startMillis - match.kickoffMillis) }
            ?.takeIf { kotlin.math.abs(it.startMillis - match.kickoffMillis) <= 4L * 3_600_000L }
        } else {
          null
        }
        ?: chEpg?.atTime(nowMillis)?.current
        ?: programs.firstOrNull()

    val isAiringNow =
      match.status == MatchStatus.LIVE ||
        (matchedProgram != null && nowMillis in matchedProgram.startMillis..matchedProgram.endMillis)
    val tsWindow = channelTimeshiftWindowsMs[arryadia.id] ?: 0L
    val timeshiftOk =
      tsWindow >= AppConstants.MIN_TIMESHIFT_WINDOW_MS &&
        matchedProgram != null &&
        matchedProgram.startMillis < nowMillis &&
        matchedProgram.endMillis > (nowMillis - tsWindow)

    return listOf(
      MatchBroadcastMatch(
        channel = arryadia,
        program = matchedProgram,
        confidenceScore = 250,
        isExactEpgMatch = true,
        isCurrentlyAiring = isAiringNow,
        isTimeshiftAvailable = timeshiftOk,
        matchedReason = arryadia.nameEn.ifBlank { arryadia.nameAr },
      )
    )
  }

  private fun recommendedSportsChannelsForLeague(
    league: SportsLeague,
    channels: List<Channel>,
    epgMap: Map<String, ChannelEpg>,
    channelTimeshiftWindowsMs: Map<String, Long>,
    nowMillis: Long,
  ): List<MatchBroadcastMatch> {
    val preferredIds =
      when (league) {
        SportsLeague.PREMIER_LEAGUE ->
          listOf("fr_canalplus", "fr_canalplus_foot", "fr_canalplus_sport", "fr_canalplus_sport360") +
            (1..12).map { "fr_canalplus_live$it" } +
            listOf("fr_infosport")
        SportsLeague.LIGUE_1 ->
          listOf("fr_canalplus_foot", "fr_canalplus", "fr_canalplus_sport") +
            (1..12).map { "fr_canalplus_live$it" } +
            listOf("fr_bein_sports1", "fr_bein_sports2", "fr_infosport", "fr_lequipe")
        SportsLeague.BUNDESLIGA ->
          listOf("fr_bein_sports1", "fr_bein_sports2", "fr_bein_sports3", "fr_canalplus_foot", "fr_canalplus_sport") +
            (1..8).map { "fr_canalplus_live$it" }
        SportsLeague.SERIE_A,
        SportsLeague.EREDIVISIE ->
          listOf("fr_bein_sports1", "fr_bein_sports2", "fr_canalplus_foot", "fr_canalplus_sport") +
            (1..8).map { "fr_canalplus_live$it" } +
            listOf("fr_infosport", "fr_eurosport1")
        SportsLeague.BOTOLA_PRO ->
          listOf("snrt_arryadia")
        SportsLeague.ALL ->
          listOf("fr_canalplus", "fr_canalplus_foot", "fr_canalplus_sport", "fr_bein_sports1") +
            (1..12).map { "fr_canalplus_live$it" } +
            listOf("snrt_arryadia")
      }

    val byId = channels.associateBy { it.id.trim().lowercase(Locale.US) }
    val candidates =
      preferredIds.mapNotNull { byId[it] }
        .ifEmpty {
          channels.filter {
            it.id in PlaylistRepository.VAVOO_SPORTS_IDS || it.id in PlaylistRepository.VAVOO_CANAL_LIVE_IDS
          }
        }

    return candidates.take(16).mapIndexed { index, ch ->
      val chEpg = PlaylistRepository.findEpgForChannel(ch, epgMap)?.atTime(nowMillis)
      val currentProg = chEpg?.current
      val tsWindow = channelTimeshiftWindowsMs[ch.id] ?: 0L
      MatchBroadcastMatch(
        channel = ch,
        program = currentProg,
        confidenceScore = 50 - index,
        isExactEpgMatch = false,
        isCurrentlyAiring = currentProg != null,
        isTimeshiftAvailable = tsWindow >= AppConstants.MIN_TIMESHIFT_WINDOW_MS && currentProg != null,
      )
    }
  }

  private fun channelSportsPriorityBonus(channel: Channel, league: SportsLeague): Int {
    val id = channel.id.lowercase(Locale.US)
    var bonus = 0
    if (id.startsWith("fr_canalplus_live")) bonus += 32
    if (id == "fr_canalplus_foot" || id == "fr_canalplus_sport" || id == "fr_canalplus") bonus += 30
    if (id.startsWith("fr_bein_sports")) bonus += 26
    if (id == "fr_canalplus_sport360" || id == "fr_infosport" || id == "fr_lequipe") bonus += 18
    if (league == SportsLeague.PREMIER_LEAGUE && id.contains("canalplus")) bonus += 10
    if (league == SportsLeague.BUNDESLIGA && id.contains("bein")) bonus += 8
    return bonus
  }

  internal fun expandTeamVariants(teamName: String): List<String> {
    val norm = normalizeSearchText(teamName)
    if (norm.isEmpty()) return emptyList()
    val variants = LinkedHashSet<String>()
    variants.add(norm)

    TEAM_ALIASES.forEach { (key, aliases) ->
      val allGroup = aliases.map { normalizeSearchText(it) } + normalizeSearchText(key)
      if (allGroup.any { it == norm || (it.length >= 4 && norm.contains(it)) || (norm.length >= 4 && it.contains(norm)) }) {
        variants.addAll(allGroup.filter { it.length >= 3 })
      }
    }

    // Add significant words (>3 chars, non-generic) for broader XMLTV abbreviation matching
    norm.split(' ').filter { it.length >= 4 && it !in GENERIC_CLUB_TOKENS }.forEach { word ->
      variants.add(word)
    }
    return variants.toList()
  }

  private fun matchesAnyTeamVariant(normalizedHaystack: String, variants: List<String>): Boolean =
    variants.any { variant ->
      if (variant.length <= 3) {
        Regex("""\b${Regex.escape(variant)}\b""").containsMatchIn(normalizedHaystack)
      } else {
        normalizedHaystack.contains(variant)
      }
    }

  internal fun normalizeSearchText(raw: String): String {
    if (raw.isBlank()) return ""
    val nfd = Normalizer.normalize(raw, Normalizer.Form.NFD)
    return nfd
      .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
      .lowercase(Locale.US)
      .replace('-', ' ')
      .replace('.', ' ')
      .replace('\'', ' ')
      .replace(Regex("\\s+"), " ")
      .trim()
  }
}

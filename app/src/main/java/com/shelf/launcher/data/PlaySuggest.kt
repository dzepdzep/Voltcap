package com.shelf.launcher.data

/**
 * "What should I play?": scores every game in the category you're in and gives the best few, each
 * with the reason it was picked. Finished, dropped and mastered games are left out; a little
 * randomness keeps the answer fresh, and [exclude] lets "Something else" move on.
 *
 * 910 (Volt IQ, owner's wish): it can be asked for something ([Ask]: a mode, the time there is, the battery) and told what is known
 * about a game ([Facts]). Every reason and number comes from those facts; what isn't known isn't said. Asked for nothing, it answers
 * as it always did.
 */
object PlaySuggest {
    data class Pick(
        val game: Game, val reason: String,
        /** 910: the other things that spoke for it, best first (at most two). */
        val more: List<String> = emptyList(),
        /** 910: how long it usually takes and what it costs, and what stands in its way. */
        val plan: List<String> = emptyList(), val warn: String? = null
    )

    enum class Mode(val label: String, val line: String) {
        ANY("Anything", "A bit of everything"),
        CONTINUE("Continue Adventure", "Games you are in the middle of"),
        ACHIEVEMENTS("Achievement Hunter", "Closest to having them all"),
        BACKLOG("Backlog Killer", "Never started, the short ones first"),
        REDISCOVER("Rediscover", "Games you liked and left alone"),
        BATTERY("Battery Saver", "What uses the least battery here"),
        TRAVEL("Travel", "Ready to play without internet")
    }

    /** What is asked for. [minutes] 0 = no matter; [battery] percent left, or null (charging, or unknown). */
    data class Ask(val mode: Mode = Mode.ANY, val minutes: Int = 0, val battery: Int? = null)

    /** What Voltcap knows about one game. Null / empty = not known. */
    data class Facts(
        val drain: PlayMeasure.Drain? = null,
        val frames: PlayMeasure.Frames? = null,
        /** How long you usually play it at a time (minutes), from at least three sessions. */
        val usualMinutes: Int? = null,
        /** How long the story usually takes, hours (IGDB). */
        val hours: Double? = null,
        /** Unlocked / all, from RetroAchievements or Steam. */
        val achievements: Pair<Int, Int>? = null,
        /** Needs the internet to run (a streaming app). */
        val online: Boolean = false,
        /** An app of its own: Voltcap can't see whether it runs without internet. */
        val offlineUnknown: Boolean = false
    ) {
        companion object { val NONE = Facts() }
    }

    private const val DAY = 24L * 60 * 60 * 1000
    /** Rediscover: at least an hour played (or a favourite), and not touched for two months. */
    private const val LEFT_ALONE = 60

    fun pick(
        games: List<Game>,
        lastPlayed: Map<String, Long>,
        playtime: Map<String, Long>,
        favorites: Set<String>,
        statuses: Map<String, StatusEntry>,
        raCompletion: Map<Int, RaCompletionEntry>,
        exclude: Set<String> = emptySet(),
        count: Int = 3,
        random: kotlin.random.Random = kotlin.random.Random.Default,
        ask: Ask = Ask(),
        now: Long = System.currentTimeMillis(),
        facts: (Game) -> Facts = { Facts.NONE }
    ): List<Pick> {
        return games.asSequence()
            // Games only: plain apps (Settings, a browser…) are never a suggestion.
            .filter { it.stableKey !in exclude && (it.sourceType != SourceType.APP || it.platform != "App") }
            .mapNotNull { g ->
                val status = statuses[g.stableKey]?.status
                if (status == PlayStatus.DROPPED) return@mapNotNull null
                // (A finished game can still have achievements left, and be missed.)
                if (status == PlayStatus.FINISHED && ask.mode != Mode.ACHIEVEMENTS && ask.mode != Mode.REDISCOVER) return@mapNotNull null
                val ra = g.raGameId?.let { raCompletion[it] }
                val award = RaAward.from(ra?.HighestAwardKind)
                if ((award == RaAward.MASTERED || award == RaAward.COMPLETED) && ask.mode != Mode.REDISCOVER) return@mapNotNull null
                val f = facts(g)
                val last = lastPlayed[g.stableKey]
                val ms = playtime[g.stableKey] ?: 0L
                val ago = last?.let { daysAgo(it, now) }
                val max = ra?.MaxPossible?.takeIf { it > 0 } ?: f.achievements?.second ?: 0
                val earned = if (ra != null) maxOf(ra.NumAwarded ?: 0, ra.NumAwardedHardcore ?: 0) else f.achievements?.first ?: 0
                // (910: every achievement unlocked counts as mastered here too - a Steam game has no award of its own.)
                if (max > 0 && earned >= max && ask.mode != Mode.REDISCOVER) return@mapNotNull null
                val favourite = g.stableKey in favorites
                val reasons = ArrayList<Pair<Float, String>>()
                when (ask.mode) {
                    Mode.ANY -> Unit
                    Mode.CONTINUE -> {
                        if (last == null && status != PlayStatus.PLAYING) return@mapNotNull null
                        if (ago != null && ago <= 120) reasons += (8f - ago / 6f).coerceAtLeast(1f) to (if (ago < 1) "You played it today" else if (ago == 1) "You played it yesterday" else "Last played $ago days ago")
                    }
                    Mode.ACHIEVEMENTS -> {
                        if (max <= 0 || earned <= 0 || earned >= max) return@mapNotNull null
                        val left = max - earned
                        reasons += (4f + 6f * earned / max) to (if (left == 1) "One achievement left" else "$left of $max achievements left")
                    }
                    Mode.BACKLOG -> {
                        if (last != null || ms >= 10 * 60_000L) return@mapNotNull null
                        f.hours?.let { h -> reasons += (4f - (h / 12.0).toFloat()).coerceAtLeast(0.3f) to "Usually done in about ${hoursLabel(h)}" }
                    }
                    Mode.REDISCOVER -> {
                        if (ago == null || ago < LEFT_ALONE || (ms < 3_600_000L && !favourite)) return@mapNotNull null
                        reasons += (3f + (ms / 3_600_000f / 10f).coerceAtMost(2f)) to
                            (if (ms >= 3_600_000L) "${ms / 3_600_000} h together, then nothing for ${monthsLabel(ago)}" else "A favourite you left alone for ${monthsLabel(ago)}")
                    }
                    Mode.BATTERY -> f.drain?.takeIf { it.from != PlayMeasure.From.GAMES }?.let { d ->
                        // (Only what was measured on this handheld puts a game first; the rest come after, and say so.)
                        reasons += (12f - d.perHour.toFloat() / 2f).coerceIn(3f, 12f) to "Uses about ${percentLabel(d.perHour)} of the battery an hour"
                    }
                    Mode.TRAVEL -> { if (f.online) return@mapNotNull null; if (f.offlineUnknown) reasons += (-3f) to "May need the internet" }
                }
                if (status == PlayStatus.PLAYING) reasons += 3f to "You're playing it"
                if (status == PlayStatus.BACKLOG) reasons += 2.5f to "Next on your backlog"
                if (status == PlayStatus.WISHLIST) reasons += 1.5f to "On your wishlist"
                if (max > 0 && earned > 0 && earned < max) {
                    val pct = earned * 100 / max
                    reasons += (1f + pct / 50f) to "$pct % of the achievements done"
                }
                if (ago != null) {
                    if (ask.mode != Mode.CONTINUE) when {
                        ago < 1 -> reasons += (-1.5f) to "Played today"
                        ago in 3..21 -> reasons += 1.6f to "Last played $ago days ago"
                        ago > 60 && ask.mode != Mode.REDISCOVER -> reasons += 1f to "Not touched in ${ago / 30} months"
                    }
                } else reasons += 0.9f to "You haven't started it yet"
                if (ms > 60L * 60 * 1000 && last != null && (now - last) / DAY > 2 && ask.mode != Mode.REDISCOVER) reasons += 0.8f to "${ms / 3_600_000} h in already"
                if (favourite) reasons += 1.2f to "One of your favourites"
                // The time there is: a game whose usual session, or whose rest, fits it.
                val left = f.hours?.let { h -> h - ms / 3_600_000.0 }?.takeIf { it > 0.2 }
                if (ask.minutes > 0) {
                    val usual = f.usualMinutes
                    when {
                        left != null && last != null && left * 60 <= ask.minutes -> reasons += 3f to "You could finish it in that time"
                        usual != null && usual <= ask.minutes * 1.2 -> reasons += (1.5f + (usual.toFloat() / ask.minutes).coerceAtMost(1f)) to "You usually play it for about $usual min"
                        usual != null -> reasons += (-1.2f) to "You usually play it for longer"
                    }
                }
                // The battery there is.
                var warn: String? = null
                val plan = ArrayList<String>()
                f.drain?.let { d ->
                    val minutes = if (ask.minutes > 0) ask.minutes else 60
                    val needs = d.perHour * minutes / 60
                    if (ask.minutes > 0 || ask.battery == null) plan += "About ${percentLabel(needs)} battery for ${timeLabel(minutes)}" + basis(d, g)
                    else plan += "About ${timeLabel((ask.battery * 60 / d.perHour).toInt())} on this charge" + basis(d, g)
                    if (ask.battery != null && ask.minutes > 0 && needs > ask.battery) {
                        reasons += (-4f) to "The battery is too low"
                        warn = "The battery lasts about ${timeLabel((ask.battery * 60 / d.perHour).toInt())}"
                    }
                }
                f.frames?.let { fr ->
                    plan += "Ran at about ${Math.round(fr.average)} fps here"
                    if (fr.average < 20) reasons += (-1.5f) to "Slow on this handheld"
                }
                if (left != null && last != null && ms > 0) plan += "About ${hoursLabel(left)} of the story left"
                else if (f.hours != null && last == null && ask.mode != Mode.BACKLOG) plan += "Usually done in about ${hoursLabel(f.hours)}"
                val score = reasons.sumOf { it.first.toDouble() }.toFloat() + random.nextFloat() * 1.4f
                val good = reasons.filter { it.first > 0f }.sortedByDescending { it.first }.map { it.second }
                score to Pick(g, good.firstOrNull() ?: "A change of pace", good.drop(1).take(2), plan, warn)
            }
            .sortedByDescending { it.first }
            .take(count)
            .map { it.second }
            .toList()
    }

    private fun basis(d: PlayMeasure.Drain, g: Game) = when (d.from) {
        PlayMeasure.From.GAME -> ""
        PlayMeasure.From.CONSOLE -> " (from your other ${ConsoleNames.label(g.platform)} games)"
        PlayMeasure.From.GAMES -> " (from your other games)"
    }

    private fun percentLabel(p: Double) = if (p < 1) "1 %" else "${Math.round(p)} %"
    private fun monthsLabel(days: Int) = if (days < 720) "${days / 30} months" else "${days / 365} years"
    fun hoursLabel(h: Double): String = if (h < 1) "${Math.round(h * 60)} min" else if (h < 10 && Math.round(h * 2) % 2 == 1L) "${Math.round(h * 2) / 2}.5 h" else "${Math.round(h)} h"
    fun timeLabel(min: Int): String = if (min < 60) "$min min" else if (min % 60 < 5) "${min / 60} h" else "${min / 60} h ${min % 60} min"
}

package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** 910 (Volt IQ): what is asked for is what comes, every number comes from a measurement, and nothing is said that isn't known. */
class VoltIq910Test {
    private val day = 24 * 3_600_000L
    private val now = 1_800_000_000_000L
    private fun g(n: String, p: String = "PS2", ra: Int? = null) = Game(n, p, 1, SourceType.ROM, romPath = "/r/$n", raGameId = ra)
    private val adventure = g("adventure"); private val hunted = g("hunted", ra = 1); private val fresh = g("fresh"); private val long = g("long")
    private val loved = g("loved"); private val mastered = g("mastered", ra = 2); private val dropped = g("dropped")
    private val stream = Game("Remote", "PXPlay", 1, SourceType.APP, packageName = GameClients.PXPLAY)
    private val all = listOf(adventure, hunted, fresh, long, loved, mastered, dropped)
    private val last = mapOf(adventure.stableKey to now - 2 * day, hunted.stableKey to now - 30 * day, loved.stableKey to now - 400 * day, mastered.stableKey to now - 90 * day)
    private val time = mapOf(adventure.stableKey to 5 * 3_600_000L, hunted.stableKey to 20 * 3_600_000L, loved.stableKey to 40 * 3_600_000L, mastered.stableKey to 30 * 3_600_000L)
    private val ra = mapOf(1 to RaCompletionEntry(GameID = 1, MaxPossible = 40, NumAwarded = 38), 2 to RaCompletionEntry(GameID = 2, MaxPossible = 10, NumAwarded = 10, HighestAwardKind = "mastered"))
    private fun pick(mode: PlaySuggest.Mode, minutes: Int = 0, battery: Int? = null, games: List<Game> = all, count: Int = 9, facts: (Game) -> PlaySuggest.Facts = { PlaySuggest.Facts.NONE }) =
        PlaySuggest.pick(games, last, time, emptySet(), mapOf(dropped.stableKey to StatusEntry(PlayStatus.DROPPED, now)), ra, count = count, random = Random(1), ask = PlaySuggest.Ask(mode, minutes, battery), now = now, facts = facts)
    private fun names(l: List<PlaySuggest.Pick>) = l.map { it.game.name }

    @Test fun everyModeGivesWhatItSays() {
        assertEquals(listOf("adventure", "hunted"), names(pick(PlaySuggest.Mode.CONTINUE)).take(2))
        assertTrue("fresh" !in names(pick(PlaySuggest.Mode.CONTINUE)))
        assertEquals(listOf("hunted"), names(pick(PlaySuggest.Mode.ACHIEVEMENTS)))
        assertEquals("2 of 40 achievements left", pick(PlaySuggest.Mode.ACHIEVEMENTS).first().reason)
        assertEquals(setOf("fresh", "long"), names(pick(PlaySuggest.Mode.BACKLOG)).toSet())
        assertEquals(setOf("loved", "mastered"), names(pick(PlaySuggest.Mode.REDISCOVER)).toSet())
        assertTrue(pick(PlaySuggest.Mode.REDISCOVER).first { it.game == loved }.reason.startsWith("40 h together"))
    }

    @Test fun droppedNeverComesAndMasteredOnlyToRediscover() = PlaySuggest.Mode.values().forEach { m ->
        assertTrue(m.name, "dropped" !in names(pick(m)))
        if (m != PlaySuggest.Mode.REDISCOVER) assertTrue(m.name, "mastered" !in names(pick(m)))
    }

    @Test fun shortBacklogGamesComeFirst() {
        val l = pick(PlaySuggest.Mode.BACKLOG) { PlaySuggest.Facts(hours = if (it == long) 60.0 else 3.0) }
        assertEquals(listOf("fresh", "long"), names(l))
        assertEquals("Usually done in about 3 h", l.first().reason)
    }

    @Test fun nothingMeasuredNothingSaid() = PlaySuggest.Mode.values().forEach { m ->
        pick(m, 30, 40).forEach { p -> assertTrue("${m.name}: ${p.plan}", p.plan.isEmpty()); assertNull(p.warn); assertTrue(p.reason, "battery" !in p.reason && "fps" !in p.reason) }
    }

    @Test fun theBatteryThereIsDecides() {
        val heavy = PlayMeasure.Drain(30.0, PlayMeasure.From.GAME, 90.0); val light = PlayMeasure.Drain(6.0, PlayMeasure.From.GAME, 90.0)
        val facts = { x: Game -> PlaySuggest.Facts(drain = if (x == adventure) heavy else if (x == hunted) light else null) }
        assertEquals("hunted", names(pick(PlaySuggest.Mode.BATTERY, facts = facts)).first())
        val l = pick(PlaySuggest.Mode.CONTINUE, 60, 20, facts = facts)
        assertEquals("the battery lasts for it", "hunted", l.first().game.name)
        val a = l.first { it.game == adventure }
        assertEquals("The battery lasts about 40 min", a.warn)
        assertEquals(listOf("About 30 % battery for 1 h"), a.plan)
        // From other games it says so.
        val from = pick(PlaySuggest.Mode.ANY, 60, null, listOf(fresh)) { PlaySuggest.Facts(drain = PlayMeasure.Drain(12.0, PlayMeasure.From.GAMES, 90.0)) }.first()
        assertEquals("About 12 % battery for 1 h (from your other games)", from.plan.first())
        // And a console's or everyone's average never makes a game "the lightest one".
        assertTrue(pick(PlaySuggest.Mode.BATTERY, 0, null, listOf(fresh)) { PlaySuggest.Facts(drain = PlayMeasure.Drain(2.0, PlayMeasure.From.GAMES, 90.0)) }.first().reason.startsWith("You haven't started"))
    }

    @Test fun theTimeThereIsDecides() {
        val facts = { x: Game -> PlaySuggest.Facts(usualMinutes = if (x == adventure) 90 else if (x == hunted) 20 else null) }
        assertEquals("hunted", names(pick(PlaySuggest.Mode.ANY, 30, null, listOf(adventure, hunted), facts = facts)).first())
        val rest = pick(PlaySuggest.Mode.CONTINUE, 60, null, listOf(adventure)) { PlaySuggest.Facts(hours = 5.8) }.first()
        assertTrue(rest.toString(), "You could finish it in that time" in listOf(rest.reason) + rest.more)
        assertEquals(listOf("About 48 min of the story left"), rest.plan)
    }

    /** 955: the card's short facts are the same numbers, and never say again what the reason just said. */
    @Test fun shortFactsSayTheSameNumbers() {
        val p = pick(PlaySuggest.Mode.ACHIEVEMENTS, battery = 60) { PlaySuggest.Facts(drain = PlayMeasure.Drain(12.0, PlayMeasure.From.CONSOLE, 90.0), hours = 30.0) }.first()
        assertEquals("2 of 40 achievements left", p.reason)
        assertEquals(listOf("≈ 10 h" to "of the story left", "≈ 5 h" to "on this charge, by its console", "20 h" to "played"), p.bits.map { it.value to it.label })
        // Nothing known, nothing shown.
        assertTrue(pick(PlaySuggest.Mode.BACKLOG, games = listOf(fresh)).first().bits.isEmpty())
        // The time is the question: what it costs comes first.
        assertEquals(PlaySuggest.About.BATTERY, pick(PlaySuggest.Mode.ANY, 30, 60, listOf(adventure)) { PlaySuggest.Facts(drain = PlayMeasure.Drain(12.0, PlayMeasure.From.GAME, 90.0), hours = 30.0) }.first().bits.first().about)
    }

    @Test fun yourKindOfGameComesFirst() {
        val rpg = listOf("Role-playing (RPG)"); val race = listOf("Racing")
        val t = com.shelf.launcher.ui.IqFacts.Taste(mapOf("a" to rpg, "b" to rpg, "c" to race, "d" to rpg), mapOf("a" to 20 * 3_600_000L, "b" to 10 * 3_600_000L, "c" to 50 * 3_600_000L, "d" to 60_000L))
        assertEquals(30, t.of("new", rpg)!!.hours)
        assertNull("one long game is not a taste", t.of("new", race))
        assertNull("its own hours don't speak for it", t.of("b", rpg))
        val f = { x: Game -> PlaySuggest.Facts(taste = if (x == fresh) PlaySuggest.Taste("Role-playing (RPG)", 30, 1f) else null, critics = if (x == long) 60 else null) }
        val l = pick(PlaySuggest.Mode.BACKLOG, facts = f)
        assertEquals("fresh", l.first().game.name); assertEquals("Your kind of game: 30 h of Role-playing (RPG) so far", l.first().reason)
        assertTrue("a middling score is no reason", l.last().let { "Critics" !in it.reason && it.bits.single().value == "60 of 100" })
    }

    @Test fun travelLeavesStreamingAtHome() {
        assertTrue(PlayReady.online(stream))
        assertTrue("Remote" !in names(pick(PlaySuggest.Mode.TRAVEL, games = all + stream) { PlaySuggest.Facts(online = PlayReady.online(it)) }))
    }

    // ---- the measuring ----
    private fun open(plugged: Boolean = false, ticks: Int = 60, level: Float = 80f, charge: Long = 0, fps: Double = 0.0, looks: Int = 0) =
        PlayMeasure.Open("k", "PS2", now, level, charge, plugged, ticks, fps, looks)
    private fun after(o: PlayMeasure.Open, level: Float = 68f, plugged: Boolean = false, minutes: Int = 60, active: Long? = null, charge: Long = 0) =
        PlayMeasure.add(null, o, active, now + minutes * 60_000L, PlayMeasure.Battery(level, charge, plugged))

    @Test fun anHourOnTheBatteryIsMeasured() {
        val k = after(open())!!
        assertEquals(12.0, k.drop, 0.01); assertEquals(60.0, k.minutes, 0.01)
        val d = PlayMeasure.drain(mapOf("/r/a" to k), g("a"))!!
        assertEquals(12.0, d.perHour, 0.01); assertEquals(PlayMeasure.From.GAME, d.from)
        assertEquals(PlayMeasure.From.CONSOLE, PlayMeasure.drain(mapOf("/r/a" to k), g("b"))!!.from)
        assertEquals(PlayMeasure.From.GAMES, PlayMeasure.drain(mapOf("/r/a" to k), g("b", "GBA"))!!.from)
    }

    @Test fun whatCantBeTrustedIsNotCounted() {
        assertNull("charged at the start", after(open(plugged = true)))
        assertNull("charging at the end", after(open(), plugged = true))
        assertNull("fuller than before", after(open(), level = 90f))
        assertNull("Voltcap didn't see it", after(open(ticks = 10)))
        assertNull("the game was mostly behind something", after(open(), active = 20 * 60_000L))
        assertNull("too short", after(open(ticks = 3), minutes = 3))
        assertNull("too little to tell", PlayMeasure.drain(mapOf("/r/a" to after(open(ticks = 10), level = 79f, minutes = 10)!!), g("a")))
        assertNull(PlayMeasure.drain(emptyMap(), g("a")))
    }

    @Test fun theBatterysOwnCounterIsFinerUnlessItDisagrees() {
        assertEquals(12.5, after(open(charge = 4_000_000), charge = 3_375_000)!!.drop, 0.01)
        assertEquals(12.0, after(open(charge = 4_000_000), charge = 1_000_000)!!.drop, 0.01)
    }

    @Test fun framesCountEvenOnTheCharger() {
        val k = after(open(plugged = true, fps = 590.0, looks = 10))!!
        assertEquals(0.0, k.minutes, 0.0)
        assertEquals(59.0, PlayMeasure.frames(mapOf("k" to k), "k")!!.average, 0.01)
        assertNull(PlayMeasure.frames(mapOf("k" to k.copy(fpsCount = 4)), "k"))
        assertNotNull(k)
    }

    @Test fun aMissingBiosIsSaidOnlyWhenLookedFor() {
        val t = BiosTarget("A", "a", "PS1", emptyList(), any = "PS1", required = true)
        fun report(vararg s: BiosStatus) = BiosReport(s.toList(), emptyList(), emptyList(), emptyList(), emptyList())
        assertNull(PlayReady.biosNote("PS1", null))
        assertEquals(PlayReady.Level.CARE, PlayReady.biosNote("PS1", report(BiosStatus(t, emptyList())))!!.level)
        assertNull(PlayReady.biosNote("SNES", report(BiosStatus(t, emptyList()))))
        assertNull(PlayReady.biosNote("PS1", report(BiosStatus(t, emptyList()), BiosStatus(t.copy(required = false), emptyList())).let { it.copy(statuses = it.statuses.drop(1)) }))
    }
}

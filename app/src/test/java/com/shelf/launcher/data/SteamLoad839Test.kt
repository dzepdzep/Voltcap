package com.shelf.launcher.data

import com.shelf.launcher.data.SteamAchievements.Problem
import com.shelf.launcher.data.SteamAchievements.Reply
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.ConcurrentLinkedQueue

/** 839 (owner: "achievements take a lot of time to load Steam and the second time they didn't even load for Dead Cells"). Steam's answers are made up here, in the shapes it really gives. */
class SteamLoad839Test {
    private val you = SteamAchievements.Account("", "76561190000000001")
    private val keyed = SteamAchievements.Account("0123456789ABCDEF0123456789ABCDEF", "76561190000000001")
    private val asked = ConcurrentLinkedQueue<String>()
    private var before = SteamAchievements.http

    @Before fun start() { before = SteamAchievements.http; SteamAchievements.forgetPercents() }
    @After fun end() { SteamAchievements.http = before; SteamAchievements.forgetPercents() }

    private fun steam(answer: (String, Boolean) -> Reply) { SteamAchievements.http = { u, f -> asked += u; answer(u, f) } }
    private fun look(a: SteamAchievements.Account, app: Int, percents: Boolean = true) = runBlocking(Dispatchers.IO) { SteamAchievements.lookupFor(a, app, percents) }

    private fun page(vararg names: String, privacy: String = "public") = "<?xml version=\"1.0\"?><playerstats><privacyState>$privacy</privacyState><achievements>" +
        names.mapIndexed { i, n -> "<achievement closed=\"${if (i == 0) 1 else 0}\"><iconClosed><![CDATA[https://cdn.example/$n.jpg]]></iconClosed><name><![CDATA[Name $n]]></name><apiname><![CDATA[$n]]></apiname><description><![CDATA[]]></description>${if (i == 0) "<unlockTimestamp>1700000000</unlockTimestamp>" else ""}</achievement>" }.joinToString("") +
        "</achievements></playerstats>"
    private val shares = "{\"achievementpercentages\":{\"achievements\":[{\"name\":\"ACH_ONE\",\"percent\":\"81.5\"},{\"name\":\"ACH_TWO\",\"percent\":12.5}]}}"

    /** The page writes the names small, the shares as the game does. */
    @Test fun sharesFindTheirAchievementWhateverTheCase() {
        steam { u, _ -> if ("Percentages" in u) Reply(200, shares) else Reply(200, page("ach_one", "ach_two")) }
        val r = look(you, 588650)
        assertNull(r.problem)
        assertEquals(listOf(81.5f, 12.5f), r.list.map { it.percent })
        assertTrue(r.list[0].achieved)
    }

    /** Portal 2: sent on to a web page under the game's own name, without the xml. */
    @Test fun aStatsPageWithItsOwnNameIsRead() {
        steam { u, follow -> when {
            "Percentages" in u -> Reply(200, shares)
            "/stats/620/" in u -> { assertTrue("the way there must be read, not followed", !follow); Reply(302, null, "https://steamcommunity.com/id/you/stats/Portal2?tab=achievements") }
            "/stats/Portal2/achievements/?xml=1" in u -> Reply(200, page("ach_one", "ach_two"))
            else -> Reply(200, "<html></html>")
        } }
        val r = look(you, 620)
        assertNull(r.problem); assertEquals(2, r.list.size)
    }

    @Test fun whatStoodInTheWay() {
        steam { u, _ -> if ("Percentages" in u) Reply(200, "{}") else Reply(302, null, "https://steamcommunity.com/id/you") }
        assertEquals(Problem.NO_ACHIEVEMENTS, look(you, 70).problem)
        steam { u, _ -> if ("Percentages" in u) Reply(200, "{}") else Reply(200, "<playerstats><privacyState>friendsonly</privacyState></playerstats>") }
        assertEquals("only friends may see it", Problem.PRIVATE, look(you, 71).problem)
        steam { _, _ -> Reply(0) }
        assertEquals(Problem.NO_ANSWER, look(you, 72).problem)
    }

    /** The second try that didn't load: Steam busy for a moment. */
    @Test fun asksAgainWhenSteamIsBusy() {
        var n = 0
        steam { u, _ -> if ("Percentages" in u) Reply(200, shares) else if (n++ == 0) Reply(429) else Reply(200, page("ach_one")) }
        assertEquals(1, look(you, 588650).list.size)
    }

    /** The list is there although the shares take long; they come after it. */
    @Test fun theListDoesNotWaitForTheShares() {
        steam { u, _ -> if ("Percentages" in u) { Thread.sleep(3_500); Reply(200, shares) } else Reply(200, page("ach_one", "ach_two")) }
        val t = System.nanoTime()
        val r = look(you, 588777)
        assertTrue("took ${(System.nanoTime() - t) / 1_000_000} ms", (System.nanoTime() - t) / 1_000_000 < 3_000)
        assertTrue(r.percentsLate); assertNull(r.list[0].percent)
        val late = runBlocking { SteamAchievements.percentsOf(588777) }!!
        val d = SteamAchievements.detailsWithPercents(SteamAchievements.asDetails(r.list), r.list, late)
        assertEquals(listOf(81.5f, 12.5f), d.map { it.unlockPercent })
        // (842: this game's own requests - one an earlier test left on its way came through here too.)
        assertEquals("asked for once", 1, asked.count { "Percentages" in it && "588777" in it })
    }

    /** A key Steam refuses no longer means no achievements while your profile is public. */
    @Test fun aRefusedKeyFallsBackToThePublicPage() {
        steam { u, _ -> when { "Percentages" in u -> Reply(200, shares); "api.steampowered.com" in u -> Reply(403); else -> Reply(200, page("ach_one")) } }
        val r = look(keyed, 588650)
        assertNull(r.problem); assertEquals(1, r.list.size)
        steam { u, _ -> when { "Percentages" in u -> Reply(200, shares); "api.steampowered.com" in u -> Reply(403); else -> Reply(0) } }
        assertEquals(Problem.KEY_REFUSED, look(keyed, 588651).problem)
    }

    @Test fun withAKeyEverythingIsAskedAtTheSameTime() {
        steam { u, _ ->
            Thread.sleep(600)
            when {
                "Percentages" in u -> Reply(200, shares)
                "GetSchema" in u -> Reply(200, "{\"game\":{\"availableGameStats\":{\"achievements\":[{\"name\":\"ACH_ONE\",\"displayName\":\"One\"},{\"name\":\"ACH_TWO\",\"displayName\":\"Two\"}]}}}")
                else -> Reply(200, "{\"playerstats\":{\"achievements\":[{\"apiname\":\"ACH_TWO\",\"achieved\":1,\"unlocktime\":1700000000}]}}")
            }
        }
        val t = System.nanoTime()
        val r = look(keyed, 588650)
        assertTrue("took ${(System.nanoTime() - t) / 1_000_000} ms", (System.nanoTime() - t) / 1_000_000 < 1_500)
        assertEquals(listOf("Two", "One"), r.list.map { it.name }); assertEquals(12.5f, r.list[0].percent)
    }

    @Test fun pageNames() {
        assertEquals("Portal2", SteamAchievements.statsPageName("https://steamcommunity.com/id/you/stats/Portal2?tab=achievements"))
        assertEquals("588650", SteamAchievements.statsPageName("https://steamcommunity.com/id/you/stats/588650/achievements/"))
        assertEquals("440", SteamAchievements.statsPageName("https://steamcommunity.com/id/you/stats/appid/440/achievements"))
        assertNull(SteamAchievements.statsPageName("https://steamcommunity.com/id/you"))
    }

    /** 852 (D752): the public page stands in when the Web API is silent and writes the names in lower case: nothing is new for that. */
    @Test fun theOtherSpellingIsNoNewUnlock() {
        fun a(id: String, got: Boolean) = SteamAchievements.Achievement(id, id, "", null, null, got, 0L, null)
        val api = listOf(a("ACH_ONE", true), a("ACH_TWO", false)); val page = listOf(a("ach_one", true), a("ach_two", true))
        org.junit.Assert.assertEquals(listOf("ach_two"), SteamTrophies.fresh(api, page).map { it.id })
        org.junit.Assert.assertEquals(emptyList<String>(), SteamTrophies.fresh(page, api).map { it.id })
    }
}

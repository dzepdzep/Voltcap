package com.shelf.launcher.ui

import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.LauncherViewModel
import com.shelf.launcher.SpecialFilter
import com.shelf.launcher.data.CategoryStops
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * 893 (D899, Flip 2, Cube menu): a category you PICK (a tab, a list, a face) is the one that opens, also when it has no games - it landed in the
 * next one with games. L2 / R2 still pass over the empty ones.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w960dp-h600dp-land-mdpi", shadows = [AllFiles848::class])
internal class CategoryPick893Test {
    @Test fun aPickedEmptyCategoryOpens() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        com.shelf.launcher.data.FirstRun.markDone(ctx)
        Features.warmUiStores(); TestHooks.previewOnly = true
        val vm = LauncherViewModel(ctx)
        @Suppress("UNCHECKED_CAST")
        val flow = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>
        val games = listOf("GBA", "SNES", "PS1").mapIndexed { i, p -> Game("Game $i", p, 1, SourceType.ROM, romPath = "/r/$i.rom") }
        flow.value = flow.value.copy(games = games, libraryLoaded = true, specialFilter = null, platformFilter = null)
        val stops = CategoryStops.stops(flow.value)
        fun empty(p: Pair<SpecialFilter?, String?>) = flow.value.copy(specialFilter = p.first, platformFilter = p.second).visibleGames.isEmpty()
        fun at() = flow.value.specialFilter to flow.value.platformFilter
        val target = stops.indices.first { empty(stops[it]) && !empty(stops[(it - 1).mod(stops.size)]) }
        val from = stops[(target - 1).mod(stops.size)]
        fun back() { flow.value = flow.value.copy(specialFilter = from.first, platformFilter = from.second) }
        back(); vm.jumpCategory(1, exact = true)
        assertEquals("the picked one", stops[target], at())
        back(); vm.jumpCategory(1)
        assertTrue("L2 / R2 pass over the empty one: ${at()}", at() != stops[target] && !empty(at()))
    }

    /** The homes tell a pick from a step: `actions.category` is given one step only. */
    @Test fun aPickNeverGoesThroughTheStep() {
        val src = File("src/main/java/com/shelf/launcher/ui")
        val call = Regex("""actions\.category\((.*)""")
        val picks = src.walkTopDown().filter { it.extension == "kt" }.flatMap { f ->
            f.readLines().mapIndexedNotNull { i, l -> call.find(l)?.groupValues?.get(1)?.let { Triple(f.name, i + 1, it) } }
        }.filterNot { (_, _, a) -> a.startsWith("1)") || a.startsWith("-1)") || a.startsWith("d)") || Regex("""if \(.*?\) 1 else -1\)""").containsMatchIn(a) }.toList()
        assertTrue("picks that skip an empty category: $picks", picks.isEmpty())
    }

    /** 894 (D906, Thor, by touch): nor through a name given to the step (`val move by rememberUpdatedState(c.actions.category)`): one step there and back only. */
    @Test fun aPickNeverGoesThroughTheStepsOtherName() {
        val alias = Regex("""val (\w+) by rememberUpdatedState\(c\.actions\.category\)""")
        val picks = File("src/main/java/com/shelf/launcher/ui").walkTopDown().filter { it.extension == "kt" }.flatMap { f ->
            val text = f.readText()
            alias.findAll(text).map { it.groupValues[1] }.distinct().flatMap { n -> Regex("""(?<![.\w])$n\(([^)]*)\)""").findAll(text).filterNot { it.groupValues[1] in listOf("1", "-1") }.map { "${f.name}: ${it.value}" } }
        }.toList()
        assertTrue("picks that skip an empty category: $picks", picks.isEmpty())
    }
}

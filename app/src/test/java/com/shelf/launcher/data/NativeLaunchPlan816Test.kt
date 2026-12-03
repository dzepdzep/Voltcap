package com.shelf.launcher.data

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * 816 (native runtimes, hardware launch validation): the isolated QA app never starts a game, it logs the intents it would send
 * (GameLauncher.plannedRomIntents / describeIntent). These are the intents a person replays with `am start` on the handheld - so they
 * must be exactly the documented contract: Peanuts' fixed alias / Banana's component, the file's path in the extra `game`.
 */
@RunWith(RobolectricTestRunner::class)
class NativeLaunchPlan816Test {
    @get:Rule val tmp = TemporaryFolder()
    private val ctx get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test fun aNutshellPlansItsOwnAppsDocumentedLaunch() {
        val e = File(tmp.root, "switch/Game [0100F43008C44000].nutshell").apply { parentFile.mkdirs(); writeText("Peanuts Native ${NativeRuntimes.PEANUTS_PACKAGE}\n0100F43008C44000\n") }
        val g = Game("Game", "Switch", 1, SourceType.ROM, romPath = e.path)
        // the console's emulator is Eden - the entry still goes to Peanuts
        val eden = EmulatorConfig(platform = "Switch", mode = LaunchMode.EXPLICIT_INTENT, packageName = "dev.eden.eden_emulator",
            activityClassName = "org.yuzu.yuzu_emu.activities.EmulationActivity")
        val plan = GameLauncher.plannedRomIntents(ctx, g, eden, tmp.root.path)
        assertTrue("planned: ${plan.map { GameLauncher.describeIntent(it) }}", plan.isNotEmpty())
        val first = plan.first()
        assertEquals("${NativeRuntimes.PEANUTS_PACKAGE}/${NativeRuntimes.PEANUTS_ACTIVITY}", first.component?.flattenToString())
        assertEquals(e.path, first.getStringExtra(NativeRuntimes.GAME_EXTRA))
        val line = GameLauncher.describeIntent(first)
        assertTrue(line, line.contains("extra:game=${e.path}") && line.startsWith("cmp=${NativeRuntimes.PEANUTS_PACKAGE}/"))
    }

    @Test fun bananasEntryPlansBananasComponent() {
        val e = File(tmp.root, "Switch2/B [0400AAAA0000A000].nutshell").apply { parentFile.mkdirs(); writeText("Peanuts Native ${NativeRuntimes.BANANA_PACKAGE}\n0400AAAA0000A000\n") }
        val plan = GameLauncher.plannedRomIntents(ctx, Game("B", "Switch2", 1, SourceType.ROM, romPath = e.path), null, tmp.root.path)
        assertEquals("${NativeRuntimes.BANANA_PACKAGE}/${NativeRuntimes.BANANA_ACTIVITY}", plan.first().component?.flattenToString())
        assertEquals(e.path, plan.first().getStringExtra(NativeRuntimes.GAME_EXTRA))
    }

    @Test fun aDumpWithItsNupPlansTheNupForPeanuts() {
        val dir = File(tmp.root, "switch").apply { mkdirs() }
        val nsp = File(dir, "Game.nsp").apply { writeText("d") }; val nup = File(dir, "Game.nup").apply { writeText("u") }
        val peanuts = EmulatorRegistry.suggestionsFor("Switch").first { it.packageName == NativeRuntimes.PEANUTS_PACKAGE }
        val cfg = EmulatorConfig(platform = "Switch", mode = LaunchMode.EXPLICIT_INTENT, packageName = peanuts.packageName,
            activityClassName = NativeRuntimes.PEANUTS_ACTIVITY, romExtraKey = NativeRuntimes.GAME_EXTRA, romFormat = RomFormat.FILE_PATH)
        val plan = GameLauncher.plannedRomIntents(ctx, Game("Game", "Switch", 1, SourceType.ROM, romPath = nsp.path), cfg, tmp.root.path)
        assertEquals(nup.path, plan.first().getStringExtra(NativeRuntimes.GAME_EXTRA))
    }
}

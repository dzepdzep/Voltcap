package com.shelf.launcher.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * 806 (owner 1 Dec 2026: "Status Bar 2.0 is intended to completely replace the original status bar in v0.7.1 ... Do not maintain two
 * competing status bar systems permanently ... Preserve existing user preferences through proper settings migration"): the 790 preview
 * switch is gone and removed from saved settings once; every other status setting keeps its value; every layout gets its 2.0 placement -
 * the band is left only where a layout draws its own header (and Channel, with its own "Status bar" option on, floats now).
 */
@RunWith(RobolectricTestRunner::class)
class StatusBar2Replace806Test {
    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private fun src(rel: String) = listOf(File("src/main/java/com/shelf/launcher/$rel"), File("app/src/main/java/com/shelf/launcher/$rel")).first { it.exists() }.readText()

    @Test fun migrationRemovesOnlyThePreviewSwitch() {
        for (was in listOf(true, false)) {
            val p = ctx.getSharedPreferences("sb2migr_$was", Context.MODE_PRIVATE)
            p.edit().clear()
                .putBoolean(Features.OBSOLETE_STATUS_V2_PREVIEW, was)
                .putString("status_mode", "MINIMAL").putBoolean("status_matches_layout", false)
                .putString("status_v2_over", "CUBE=FLOATING").putInt("status_v2_reveal", 10)
                .putBoolean("chan_status_bar", true).commit()
            assertTrue("preview $was: removed", Features.migrateStatusBar2(p))
            assertFalse(p.contains(Features.OBSOLETE_STATUS_V2_PREVIEW))
            assertEquals("MINIMAL", p.getString("status_mode", null))
            assertEquals(false, p.getBoolean("status_matches_layout", true))
            assertEquals("CUBE=FLOATING", p.getString("status_v2_over", null))
            assertEquals(10, p.getInt("status_v2_reveal", -1))
            assertEquals(true, p.getBoolean("chan_status_bar", false))
            assertFalse("second start: nothing to do", Features.migrateStatusBar2(p))
        }
        // a new install never had it: nothing written
        val fresh = ctx.getSharedPreferences("sb2migr_fresh", Context.MODE_PRIVATE)
        fresh.edit().clear().commit()
        assertFalse(Features.migrateStatusBar2(fresh)); assertTrue(fresh.all.isEmpty())
    }

    @Test fun everyLayoutGetsItsPlacementWithoutASwitch() {
        val own = setOf(HomeLayout.CHAN, HomeLayout.POCKET, HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON)
        try {
            StatusV2Prefs.resetForTest()
            for (l in HomeLayout.entries - own) assertNotEquals("$l: no band", StatusPlacement.BAND, statusPlacementOf(l, chanBar = false))
            for (l in own) assertEquals("$l: its own header", StatusPlacement.BAND, statusPlacementOf(l, chanBar = false))
            assertEquals("Channel with Voltcap's bar floats", StatusPlacement.FLOATING, statusPlacementOf(HomeLayout.CHAN, chanBar = true))
            assertTrue("and starts under the cluster", HomeLayout.CHAN.statusStartsBelow())
            for (l in setOf(HomeLayout.POCKET, HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON))
                assertEquals(StatusPlacement.BAND, statusPlacementOf(l, chanBar = true))
            assertEquals(StatusPlacement.BAND, statusPlacementOf(null, chanBar = false))
            // overrides still apply (791), and still only where the layout allows them
            StatusV2Prefs.setOverride(HomeLayout.CUBE, StatusPlacement.CONTEXTUAL)
            assertEquals(StatusPlacement.CONTEXTUAL, statusPlacementOf(HomeLayout.CUBE, chanBar = false))
        } finally { StatusV2Prefs.resetForTest() }
    }

    @Test fun noSwitchNoSecondBarInTheSources() {
        val all = File(listOf("src/main/java", "app/src/main/java").first { File(it).exists() }).walkTopDown().filter { it.extension == "kt" }
            .joinToString("\n") { it.readText() }
        assertFalse("the preview pref is gone", Regex("BoolPref\\(\\s*\"status_v2_preview\"").containsMatchIn(all))
        assertFalse("nothing reads a preview switch", Regex("Features\\.statusV2\\b(?!Over|Reveal)").containsMatchIn(all))
        val settings = src("ui/SettingsDialog.kt")
        assertFalse("no 'Status bar 2.0 (preview)' switch", settings.contains("\"Status bar 2.0 (preview)\""))
        assertTrue("the placement / reveal card is always there", settings.contains("item { m -> StatusBar2Settings(appearance.homeLayout, m) }"))
        assertTrue("migration runs at start", src("data/Features.kt").contains("migrateStatusBar2(p)"))
        // the options the owner asked to keep
        val f = src("data/Features.kt")
        for (k in listOf("\"status_mode\"", "\"status_matches_layout\"", "\"status_v2_over\"", "\"status_v2_reveal\"")) assertTrue(k, f.contains(k))
        assertTrue(f.contains("FOLLOW(\"Follow layout\"), ALWAYS(\"Always\"), MINIMAL(\"Minimal\")"))
    }
}

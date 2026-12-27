package com.shelf.launcher.ui

import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.BackgroundStyle
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.LayoutPresetStore
import com.shelf.launcher.data.LayoutPresets
import com.shelf.launcher.data.PresetBackgrounds
import com.shelf.launcher.data.PresetFields
import com.shelf.launcher.ui.theme.AppTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 858: a background suggested with every built-in preset - never set by the preset itself, and one press from your own again. */
@RunWith(RobolectricTestRunner::class)
class PresetBackgrounds858Test {
    private lateinit var start: Map<String, String>
    private val mine = AppearanceSettings(backgroundStyle = BackgroundStyle.ANIMATED, sceneTheme = AppTheme.CAMPFIRE.name)
    private fun snap() = Features.snapshot().mapValues { it.value.toString() }

    @Before fun before() { Features.warmUiStores(); start = snap() }
    @After fun after() { Features.restore(start) }

    @Test fun everyPresetHasOne() {
        assertEquals(LayoutPresets.builtIns.map { it.id }.toSet(), PresetBackgrounds.presetIds)
        for (p in LayoutPresets.builtIns) {
            val b = PresetBackgrounds.of(p.id)!!
            assertTrue(p.id, b.name.isNotBlank() && b.why.isNotBlank())
            assertEquals("${p.id}: options the app knows", emptySet<String>(), b.options.keys - start.keys)
            // (One that follows music or shows lyrics stands still without them; one with the game's screenshots is too busy behind a home.)
            b.scene?.let { assertFalse("${p.id} ${it.name}", it.motif.reactive || it.motif.lyrics || it.motif.custom || it.motif.showcase) }
            assertEquals(p.id, b.scene != null, b.style == BackgroundStyle.ANIMATED)
        }
    }

    @Test fun thePresetItselfNeverTouchesTheBackground() {
        for (p in LayoutPresets.builtIns) {
            val a = p.apply(mine)
            assertEquals(p.id, BackgroundStyle.ANIMATED, a.backgroundStyle)
            assertEquals(p.id, AppTheme.CAMPFIRE.name, a.sceneTheme)
            assertFalse(p.id, "backgroundStyle" in p.keys!! || "sceneTheme" in p.keys!!)
        }
    }

    @Test fun takenAndBackAgain() {
        for (p in LayoutPresets.builtIns.filter { PresetBackgrounds.of(it.id)!!.pickable }) {
            Features.restore(start); Features.presetBackBefore.value = ""
            val b = PresetBackgrounds.of(p.id)!!
            val own = p.apply(mine); Features.restore(p.features)
            val was = snap()
            assertFalse(p.id, PresetBackgrounds.canGoBack(own))
            assertFalse("${p.id} is not what the preset shows already", PresetBackgrounds.isOn(b, own))
            val with = PresetBackgrounds.use(p.id, own)
            assertTrue(p.id, PresetBackgrounds.isOn(b, with))
            for ((k, v) in b.options) assertEquals("${p.id} $k", v, snap()[k])
            assertEquals(p.id, own, PresetBackgrounds.back(with))
            assertEquals(p.id, was, snap())
        }
    }

    @Test fun fromOneSuggestionToAnotherBackIsStillYours() {
        val was = snap()
        val a = PresetBackgrounds.use("caseflow_std", mine)
        assertEquals("false", snap()[Features.cfStage.key])
        val b = PresetBackgrounds.use("l_grid", a)
        assertEquals("the first one's option went back", was[Features.cfStage.key], snap()[Features.cfStage.key])
        assertEquals(mine, PresetBackgrounds.back(b))
        assertEquals(was, snap())
    }

    @Test fun aBackgroundPickedSinceIsLeftAlone() {
        val a = PresetBackgrounds.use("l_grid", mine).copy(sceneTheme = AppTheme.AURORA.name)
        assertFalse(PresetBackgrounds.canGoBack(a))
        assertEquals(a, PresetBackgrounds.back(a))
        // The next suggestion remembers the picked one.
        assertEquals(a, PresetBackgrounds.back(PresetBackgrounds.use("row_std", a)))
    }

    @Test fun undoBringsTheSceneBackToo() {
        val store = LayoutPresetStore(androidx.test.core.app.ApplicationProvider.getApplicationContext())
        val p = LayoutPresets.builtIns.first { it.id == "row_std" }
        val r = store.apply(p, mine, AppTheme.VOLT)
        val with = PresetBackgrounds.use(p.id, r.first)
        assertEquals(AppTheme.CHILL_MOON.name, with.sceneTheme)
        assertFalse("a background is no change to the preset", store.isModified(with, AppTheme.VOLT))
        val back = store.undo(with)!!.first
        assertEquals(BackgroundStyle.ANIMATED, back.backgroundStyle)
        assertEquals(AppTheme.CAMPFIRE.name, back.sceneTheme)
        assertFalse(PresetBackgrounds.canGoBack(back))
    }

    /** 862: more than one to pick from, each different, each taken and given back like the first. */
    @Test fun severalToPickFrom() {
        val mine = mine.copy(sceneTheme = AppTheme.VOLTCAP_PIXELS.name) // (never one of the suggested)
        for (p in LayoutPresets.builtIns) {
            Features.restore(start); Features.presetBackBefore.value = ""
            val all = PresetBackgrounds.all(p.id)
            assertEquals(p.id, PresetBackgrounds.of(p.id), all.first())
            if (!all.first().pickable) { assertEquals(p.id, 1, all.size); continue }
            // (A layout that is its own background has only its own colours to offer: two at the least.)
            assertTrue("${p.id}: ${all.size}", all.size >= if (all.first().scene == null && all.first().style == null) 2 else 3)
            assertEquals("${p.id}: names ${all.map { it.name }}", all.size, all.map { it.name }.toSet().size)
            for (i in all.indices) {
                Features.restore(start); Features.presetBackBefore.value = ""
                val own = p.apply(mine); Features.restore(p.features)
                val was = snap(); val b = all[i]; val id = "${p.id} $i ${b.name}"
                b.scene?.let { assertFalse(id, it.motif.reactive || it.motif.lyrics || it.motif.custom || it.motif.showcase) }
                assertEquals(id, emptySet<String>(), b.options.keys - start.keys)
                assertFalse("$id shows already", PresetBackgrounds.isOn(b, own))
                val with = PresetBackgrounds.use(p.id, own, i)
                assertTrue(id, PresetBackgrounds.isOn(b, with) && PresetBackgrounds.canGoBack(with))
                // (From this one to the next: "back" is still your own.)
                val next = PresetBackgrounds.use(p.id, with, (i + 1) % all.size)
                assertEquals(id, own, PresetBackgrounds.back(next))
                assertEquals(id, was, snap())
            }
        }
    }

    @Test fun aRemovedSceneIsNoScene() {
        assertEquals(null, PresetFields.write(mine, mapOf("sceneTheme" to "GONE")).sceneTheme)
        assertEquals(null, PresetFields.write(mine, mapOf("sceneTheme" to "")).sceneTheme)
    }
}

package com.shelf.launcher.ui

import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.LayoutPresets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 847: every home has presets, each really different from its siblings, and each option they set is one the app knows. */
@RunWith(RobolectricTestRunner::class)
class Presets847RoboTest {
    @Test fun everyHomeHasAPreset() {
        val without = HomeLayout.entries.filter { it != HomeLayout.CUSTOM && LayoutPresets.forLayout(it).isEmpty() }
        assertEquals(emptyList<HomeLayout>(), without)
        assertEquals("ids once", LayoutPresets.builtIns.size, LayoutPresets.builtIns.map { it.id }.toSet().size)
        for (l in HomeLayout.entries) LayoutPresets.forLayout(l).let { p -> assertEquals("$l names once", p.size, p.map { it.name }.toSet().size) }
    }

    @Test fun noTwoPresetsOfAHomeAreTheSame() {
        for (l in HomeLayout.entries) {
            val made = LayoutPresets.forLayout(l).map { Triple(it.apply(AppearanceSettings()), it.features, it.look to it.carousel) }
            assertEquals("$l", made.size, made.toSet().size)
        }
    }

    @Test fun everyOptionIsWrittenAndReadBack() {
        Features.warmUiStores()
        val before = Features.snapshot()
        for (p in LayoutPresets.builtIns) {
            assertEquals(p.id, emptySet<String>(), p.features.keys - before.keys)
            Features.restore(p.features)
            val now = Features.snapshot()
            for ((k, v) in p.features) assertEquals("${p.id} $k", v, now[k].toString())
        }
        Features.restore(before.mapValues { it.value.toString() })
        for (p in LayoutPresets.builtIns) for (k in listOf("classic_accent", "ribbon_accent")) p.features[k]?.let { a -> assertTrue("${p.id} $a", PocketAccent.values().any { it.name == a }) }
    }
}

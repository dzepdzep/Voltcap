package com.shelf.launcher.ui

import com.shelf.launcher.data.HomeLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 863 (D763): Settings search knows which options belong to one layout only, so a hit never opens a page without them. */
class SearchLayouts863Test {
    @Test fun aLayoutsOwnOptionsAreKnown() {
        val own = SettingsIndex.all.filter { it.subpage == "Layout options" }.associateWith { SettingsIndex.layoutOf(it) }
        assertEquals(HomeLayout.TILES, own.entries.first { it.key.label == "Collections as folders" }.value)
        assertTrue("many layouts have options of their own", own.values.filterNotNull().toSet().size > 10)
        for ((e, l) in own) if (e.foldKey?.startsWith("style_") == true) assertEquals(e.label, "style_" + l?.name, e.foldKey)
    }

    @Test fun everywhereElseEveryLayoutHasThem() {
        for (e in SettingsIndex.all) if (e.subpage != "Layout options") assertNull(e.label, SettingsIndex.layoutOf(e))
    }
}

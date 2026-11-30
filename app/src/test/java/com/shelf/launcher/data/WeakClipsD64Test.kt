package com.shelf.launcher.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * D64 (owner 30 Nov 2026): the idle-clip pause is on by default only on weak handhelds and only while no choice is saved
 * (Features init, the same once-only pattern as status_mode / picker_look). The device recognition, pinned.
 */
class WeakClipsD64Test {
    @Test fun recognisesThePocketClassicOnly() {
        assertTrue(Features.WeakClips.isPocketClassic("Retroid Pocket Classic"))
        assertTrue(Features.WeakClips.isPocketClassic("RP Classic"))
        assertFalse(Features.WeakClips.isPocketClassic("Retroid Pocket 5"))
        assertFalse(Features.WeakClips.isPocketClassic("Retroid Pocket Flip 2"))
        assertFalse(Features.WeakClips.isPocketClassic("AYN Thor"))
        assertFalse(Features.WeakClips.isPocketClassic("Odin 3"))
        assertFalse(Features.WeakClips.isPocketClassic(""))
    }

    @Test fun theSettingKeepsItsOwnDefaultAndKey() {
        // the stored key and the plain default are unchanged: only an UNSET key is given the weak-device default
        assertTrue(Features.clipIdlePause.key == "clip_idle_pause")
        assertFalse(Features.clipIdlePause.default)
        val src = java.io.File(listOf("src/main/java/com/shelf/launcher/data/Features.kt", "app/src/main/java/com/shelf/launcher/data/Features.kt").first { java.io.File(it).exists() }).readText()
        assertTrue(src.contains("if (!p.contains(\"clip_idle_pause\") && WeakClips.isWeak(context.applicationContext)) clipIdlePause.value = true"))
    }
}

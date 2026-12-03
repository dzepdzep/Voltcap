package com.shelf.launcher.data

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** 816: Joey64's documented frontend contract (github.com/JoeysRetroHandhelds/joey64, "Frontends") next to the existing N64 emulators. */
@RunWith(RobolectricTestRunner::class)
class Joey64816Test {
    @get:Rule val tmp = TemporaryFolder()
    private val ctx get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    @org.junit.Before fun installJoey64() {
        org.robolectric.Shadows.shadowOf(ctx.packageManager).addOrUpdateActivity(android.content.pm.ActivityInfo().apply {
            packageName = NativeRuntimes.JOEY64_PACKAGE; name = NativeRuntimes.JOEY64_ACTIVITY; exported = true
            applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = NativeRuntimes.JOEY64_PACKAGE }
        })
    }

    private fun plan(file: File, format: RomFormat? = null) = GameLauncher.plannedRomIntents(ctx, Game(file.nameWithoutExtension, "N64", 1, SourceType.ROM, romPath = file.path),
        EmulatorConfig(platform = "N64", mode = LaunchMode.EXPLICIT_INTENT, packageName = NativeRuntimes.JOEY64_PACKAGE, romFormat = format), tmp.root.path)

    private fun assertContract(i: Intent) {
        assertEquals(GameLauncher.describeIntent(i), Intent.ACTION_VIEW, i.action)
        assertEquals("content", i.data?.scheme)
        assertTrue("read grant", i.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertTrue("no extras: ${i.extras?.keySet()}", i.extras == null || i.extras!!.isEmpty)
    }

    @Test fun romsAnd64ddDisksGoToMainActivityAsAGrantedContentLinkWithoutExtras() {
        for (ext in listOf("z64", "n64", "v64", "zip", "7z", "ndd", "d64")) {
            val f = File(tmp.root, "N64/Game.$ext").apply { parentFile.mkdirs(); writeText("x") }
            val p = plan(f)
            assertEquals(ext, "${NativeRuntimes.JOEY64_PACKAGE}/${NativeRuntimes.JOEY64_ACTIVITY}", p.first().component?.flattenToString())
            p.forEach(::assertContract)
        }
    }

    @Test fun neverAFileLinkEvenWhenTheFormatSettingSaysFilePath() {
        val f = File(tmp.root, "N64/Game.z64").apply { parentFile.mkdirs(); writeText("x") }
        val p = plan(f, RomFormat.FILE_PATH)
        assertTrue(p.isNotEmpty())
        assertFalse(p.map { GameLauncher.describeIntent(it) }.toString(), p.any { it.data?.scheme == "file" })
        p.forEach(::assertContract)
    }

    @Test fun joey64IsOfferedForN64BesideTheExistingEmulators() {
        val pk = EmulatorRegistry.suggestionsFor("N64").map { it.packageName }
        assertTrue(pk.toString(), NativeRuntimes.JOEY64_PACKAGE in pk && "org.mupen64plusae.v3.fzurita" in pk && "com.retroarch" in pk)
        assertEquals("Joey64", EmulatorRegistry.displayNameFor(NativeRuntimes.JOEY64_PACKAGE))
        assertEquals(RomFormat.SHARED_URI, LaunchProfiles.find("org.mupen64plusae.v3.fzurita")?.format) // existing profile untouched
    }

    @Test fun diskImagesScanAsN64OnlyWhereTheyBelong() {
        val roms = tmp.newFolder("ROMs")
        File(roms, "n64dd/Mario Artist.ndd").apply { parentFile.mkdirs(); writeText("d") }
        File(roms, "64DD/Sim City.d64").apply { parentFile.mkdirs(); writeText("d") }
        File(roms, "c64/Elite.d64").apply { parentFile.mkdirs(); writeText("d") }
        File(roms, "Loose.ndd").writeText("d")
        val g = RomScanner.scanAll(listOf(roms.path), false).games.associate { File(it.romPath!!).name to it.platform }
        assertEquals("N64", g["Mario Artist.ndd"]); assertEquals("N64", g["Sim City.d64"]); assertEquals("N64", g["Loose.ndd"])
        assertEquals("C64", g["Elite.d64"])
    }
}

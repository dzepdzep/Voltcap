package com.shelf.launcher.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 816 (owner, 0.7.1): "Missing wide artwork" is Automatic for everyone who never chose; a stored choice is never changed. */
@RunWith(RobolectricTestRunner::class)
class MissingArtDefault816Test {
    private fun prefs(vararg kv: Pair<String, String>) = ApplicationProvider.getApplicationContext<Context>()
        .getSharedPreferences("missing_art_816_" + kv.joinToString { it.second }, Context.MODE_PRIVATE)
        .also { p -> p.edit().clear().apply { kv.forEach { putString(it.first, it.second) } }.commit() }

    @Test fun neverChosenIsAutomatic() = assertEquals(Features.MissingArt.AUTOMATIC, Features.missingArt.read(prefs()))
    @Test fun anExplicitAsDesignedStays() =
        assertEquals(Features.MissingArt.AS_DESIGNED, Features.missingArt.read(prefs("missing_art_777" to "AS_DESIGNED")))
    @Test fun anExplicitCropStays() = assertEquals(Features.MissingArt.CROP, Features.missingArt.read(prefs("missing_art_777" to "CROP")))
}

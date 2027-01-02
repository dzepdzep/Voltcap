package com.shelf.launcher.ui

import android.content.Context
import android.graphics.Bitmap
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.RaMatchStore
import com.shelf.launcher.museum.Boxed
import com.shelf.launcher.museum.ConsoleModels
import com.shelf.launcher.museum.Exhibit
import com.shelf.launcher.museum.Standing

/** 957: the museum's cases are the same ones as everywhere else in Voltcap: a console's measured case ([CaseCatalog]) and the side its 3D cases show. */
internal object MuseumCases {
    /** What a game without a retail case of its own (Steam, Android, an arcade board) stands in: a plain keep case. */
    private const val W = 135f
    private const val H = 190f
    private const val T = 14f

    private fun boxed(key: String, title: String, platform: String, spec: CaseSpec?): Boxed {
        // (A clear jewel case shows its card: the edge is the inlay's.)
        val edge = spec?.let { if (it.opacity < 0.5f) 0xFF2A2C31.toInt() else it.plastic } ?: when (platform) { "Steam" -> 0xFF16202D.toInt(); "Android" -> 0xFF1E3326.toInt(); else -> 0xFF17181C.toInt() }
        return Boxed(key, title, spec?.wMm ?: W, spec?.hMm ?: H, spec?.tMm ?: T, edge)
    }

    /** [g]'s case in its real size. */
    fun of(g: Game): Boxed = boxed(g.stableKey, gameDisplayName(g.name), g.platform, CaseCatalog.forGame(g))

    /** What stands under the glass beside a mastery: the game in its case; for one that is only in your account, its console's case, by the name RetroAchievements gives the console. */
    fun standing(context: Context, e: Exhibit, side: Bitmap?): Standing {
        val p = e.game?.platform ?: platformOf(e.console)
        val case = e.game?.let { of(it) } ?: boxed(e.key, e.title, p ?: "", CaseCatalog.of(p, CaseCatalog.regionOf(e.title)))
        return Standing(case, side, p?.let { ConsoleModels.of(it, context.assets) })
    }

    /** "PlayStation 2" to PS2, "Genesis/Mega Drive" to Genesis; null = not a console Voltcap knows. */
    fun platformOf(raName: String): String? =
        RaMatchStore.PLATFORM_TO_RA_CONSOLE.entries.firstOrNull { it.value.equals(raName, true) }?.key ?: raName.takeIf { ConsoleModels.name(it) != null || it == "Steam" }

    /** The side of its case: its own scan where there is one, else the one its 3D case has, else the console's with its name. [near] = only what is on the handheld. */
    suspend fun side(context: Context, g: Game?, title: String, platform: String, near: Boolean): Bitmap? {
        val box = g?.let { of(it) }
        if (g != null && box != null) {
            BoxTexture.realSpine(HomeScans.map[g.stableKey], g.platform)?.let { address -> picture(context, address, near)?.let { b -> return spineWhole(b, box.tMm / box.hMm) } }
            if (caseSideFor(g)) {
                val cover = HomeScans.cover?.invoke(g.stableKey)?.takeUnless { PartsMissing.gone(it) }?.let { picture(context, it, near) }
                val logo = HomeScans.labelArt?.invoke(g.stableKey)?.first?.takeUnless { PartsMissing.gone(it) }?.let { picture(context, it, near) }
                runCatching { CaseSpines.paint(context, g.platform, CaseCatalog.regionOf(g.romPath ?: g.name), title, CaseSpines.width(caseSideAspect(g)), cover, logo) }.getOrNull()?.let { return it }
            }
        }
        val spec = CaseCatalog.of(platform, CaseCatalog.regionOf(title))
        return runCatching { consoleSpine(context, platform, title, box?.let { it.tMm / it.hMm } ?: spec?.depth ?: (T / H)) }.getOrNull()
    }

    private suspend fun picture(context: Context, address: String, near: Boolean): Bitmap? = runCatching {
        val r = coil.request.ImageRequest.Builder(context).data(address).size(480, 480).precision(coil.size.Precision.INEXACT).allowHardware(false)
            .setParameter(com.shelf.launcher.data.AnimatedArt.PARAM_STILL, true)
            .apply { if (near) networkCachePolicy(coil.request.CachePolicy.DISABLED) }.build()
        drawableBitmap((coil.Coil.imageLoader(context).execute(r) as? coil.request.SuccessResult)?.drawable, 900)
    }.getOrElse { if (it is kotlinx.coroutines.CancellationException) throw it; null }
}

package com.shelf.launcher.museum

import android.content.Context
import android.graphics.Bitmap
import com.shelf.launcher.ui.drawableBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

/** Where an exhibit's picture comes from: the game's cover here, else RetroAchievements' icon ([small]). */
class PictureFrom(val address: Any, val small: Boolean)

/**
 * 911: makes the room you are in, the ones next door, and what shows through the door after that, and lets the others go: a hundred masteries take as much memory as twenty.
 * The covers kept on the handheld come at once; what has to be fetched hangs a name sheet until it is there.
 */
class MuseumLoader(
    private val plan: MuseumPlan, private val style: MuseumStyle, private val full: Boolean, private val volt: Boolean,
    private val nothing: Pair<String, List<String>>,
    /** The picture of an exhibit, [near] = only what is on the handheld. */
    private val picture: suspend (Exhibit, near: Boolean) -> Cover?,
    private val send: (Any) -> Unit,
    /** 957: what stands under the glass beside a mastery; [near] as above. */
    private val standing: suspend (Exhibit, near: Boolean) -> Standing? = { _, _ -> null },
    /** 958: the wood of the handhelds' table. */
    private val table: Bitmap? = null
) {
    /** Room to: made with everything (false = seen from far off only, through two doors: small pictures). */
    private val have = HashMap<Int, Boolean>()
    private val covers = HashMap<Int, Map<String, Cover>>()

    /** Runs as long as the museum is open; [here] = the room you are in. */
    suspend fun run(here: Flow<Int>) {
        send(withContext(Dispatchers.Default) { MuseumPack.materials(style, full) })
        here.distinctUntilChanged().collectLatest { r ->
            val want = (listOf(r) + plan.next(r)).filter { it in plan.rooms.indices }
            val far = plan.around(r, 2) - want.toSet()
            val gone = have.keys - want.toSet() - far.toSet()
            if (gone.isNotEmpty()) { have -= gone; covers -= gone; send(gone) }
            want.forEach { if (have[it] != true) { covers[it] = read(it, true); make(it) } }
            far.forEach { if (it !in have) make(it, read(it, true)) }
            want.forEach { id ->
                val got = covers[id].orEmpty()
                val missing = plan.rooms[id].slots.filter { it.exhibit.key !in got }
                if (missing.isNotEmpty()) {
                    val more = read(id, false, missing.map { it.exhibit })
                    if (more.isNotEmpty()) { covers[id] = got + more; make(id, near = false) }
                }
            }
        }
    }

    private suspend fun read(id: Int, near: Boolean, what: List<Exhibit> = plan.rooms[id].slots.map { it.exhibit }): Map<String, Cover> = coroutineScope {
        what.map { e -> async(Dispatchers.IO) { picture(e, near)?.let { e.key to it } } }.awaitAll().filterNotNull().toMap()
    }

    private suspend fun make(id: Int, far: Map<String, Cover>? = null, near: Boolean = true) {
        val stands = coroutineScope { plan.rooms[id].slots.map { it.exhibit }.filter { it.kind == RoomKind.MASTERY }.map { e -> async(Dispatchers.Default) { standing(e, near)?.let { e.key to it } } }.awaitAll().filterNotNull().toMap() }
        val pack = withContext(Dispatchers.Default) { MuseumPack.room(plan, plan.rooms[id], style, full && far == null, volt, nothing, far ?: covers[id].orEmpty(), stands, table) }
        have[id] = far == null
        send(pack)
    }

    companion object {
        /** A picture by its address, with Voltcap's own picture store; null = not there (or not reachable). */
        suspend fun load(context: Context, from: PictureFrom, near: Boolean, full: Boolean): Cover? = runCatching {
            val request = coil.request.ImageRequest.Builder(context).data(from.address)
                .size(if (from.small) 128 else if (full) 512 else 256).allowHardware(false)
                .setParameter(com.shelf.launcher.data.AnimatedArt.PARAM_STILL, true)
                .apply { if (near) networkCachePolicy(coil.request.CachePolicy.DISABLED) }.build()
            val b: Bitmap = drawableBitmap((coil.Coil.imageLoader(context).execute(request) as? coil.request.SuccessResult)?.drawable, 512) ?: return null
            // (A tiny picture stays small on the wall, on its own mat: never blown up.)
            Cover(b, from.small || maxOf(b.width, b.height) < 150)
        }.getOrElse { if (it is kotlinx.coroutines.CancellationException) throw it; null }
    }
}

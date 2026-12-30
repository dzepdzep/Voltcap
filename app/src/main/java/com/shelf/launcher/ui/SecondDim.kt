package com.shelf.launcher.ui

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import com.shelf.launcher.data.Features

/**
 * Update 188: the second screen dims when nobody uses it (Settings › Screens › Dim the second screen; also under
 * Settings › Device › Battery saver). After [Features.secondDimAfter] seconds without a touch there or a press on Voltcap,
 * a black layer fades part-way over it (update 189: the art goes black-and-white, see [secondDimArt]) and its backlight
 * is turned down. (Update 326: while a game is in front, Voltcap's second-screen window steps aside for the in-game one
 * and this waits — [hold].) The first touch on it only wakes it
 * (that touch doesn't press anything); a press on Voltcap wakes it too.
 *
 * Plain Android views, not Compose: while a game is in front Voltcap's Compose drawing is paused, but its second screen
 * window stays up, so the layer has to work without it.
 *
 * 895 (owner: "when there is a 2 screen device one times out, screensaver or dims, while the other doesn't"): the main screen dims and
 * wakes with it ([Features.screensTogether]), and neither dims while the screensaver has them ([saver]) or something is being read or
 * listened to full screen ([watch]). On the main screen a press or tap wakes and does what it does: nothing to press twice.
 */
internal object SecondDim {
    private val main by lazy { Handler(Looper.getMainLooper()) }
    private var layer: View? = null
    private var window: Window? = null
    private var activity: android.app.Activity? = null
    private var mainLayer: View? = null
    private var saverMain = false
    private var saverBoth = false
    private var watching = 0
    @Volatile private var last = SystemClock.elapsedRealtime()
    @Volatile var dimmed = false
        private set
    private val check = Runnable { tick() }

    /** The second screen's window and its black layer (over everything else there). Main thread. */
    fun attach(w: Window?, v: View, host: android.app.Activity? = null) {
        window = w
        activity = host
        layer = v
        dimmed = false
        v.alpha = 0f
        v.visibility = View.GONE
        v.isClickable = true
        // The touch that wakes it is used up by the layer (it doesn't press what's under it).
        v.setOnClickListener { poke() }
        poke()
    }

    /** The second screen went away. Main thread. */
    fun detach(v: View) {
        if (layer !== v) return
        main.removeCallbacks(check)
        layer = null
        window = null
        dimmed = false
        dimMain(false)
        activity = null
    }

    private fun afterMs(): Long = Features.secondDimAfter.value * 1000L

    /** Someone is using Voltcap (a touch on the second screen, a press or touch on the main one). Any thread. */
    fun poke() {
        last = SystemClock.elapsedRealtime()
        if (Looper.myLooper() == Looper.getMainLooper()) wakeAndSchedule() else main.post { wakeAndSchedule() }
    }

    /** 895: the screensaver is on both screens ([keep]: only on the main one, the second keeps its view and its dimming) or gone again. Main thread. */
    fun saver(on: Boolean, keep: Boolean = false) {
        saverMain = on
        saverBoth = on && !keep && Features.screensTogether.value
        if (on) dimMain(false)
        if (saverBoth) hold() else if (!on) poke()
    }

    /** 895: something full screen is being read or listened to (the player, a guide, a manual): with both screens together neither dims meanwhile. */
    fun watch(on: Boolean) { watching = (watching + if (on) 1 else -1).coerceAtLeast(0) }

    /** A setting changed: start over. */
    fun settingsChanged() = poke()

    /**
     * Update 326: Voltcap's second-screen window steps aside while Voltcap is stopped (a game in front — SecondScreenHost),
     * so its dimming stops too: no timer, its layer and the grey art cleared. The grey art is a shared value, and the
     * in-game second screen (CompanionActivity) reads it as well — it stayed black-and-white for the whole game, since
     * nothing there woke it. [poke] starts it again when Voltcap is back. Main thread.
     */
    fun hold() {
        main.removeCallbacks(check)
        if (dimmed) undim() else if (artGrey.floatValue != 0f) greyTo(0f, 0L)
        dimMain(false)
    }

    private fun wakeAndSchedule() {
        if (dimmed) undim() else backlight(false)
        main.removeCallbacks(check)
        val a = afterMs()
        if (a > 0 && layer != null && !saverBoth) main.postDelayed(check, a)
    }

    private fun tick() {
        val a = afterMs()
        if (a <= 0 || layer == null || saverBoth) return
        if (watching > 0 && Features.screensTogether.value) { main.postDelayed(check, 5_000L); return }
        val since = SystemClock.elapsedRealtime() - last
        if (since >= a) dim() else main.postDelayed(check, a - since)
    }

    /**
     * Update 189: how far the art has gone grey (0…1), read while drawing by [secondDimArt] — the game's pictures and
     * logos turn black-and-white and darker while the rest (buttons, text, icons) only dims with the layer, so the
     * screen stays readable and usable.
     */
    val artGrey = androidx.compose.runtime.mutableFloatStateOf(0f)
    private var greyAnim: android.animation.ValueAnimator? = null

    private fun greyTo(target: Float, ms: Long) {
        greyAnim?.cancel()
        if (ms <= 0L) { artGrey.floatValue = target; return }
        greyAnim = android.animation.ValueAnimator.ofFloat(artGrey.floatValue, target).apply {
            duration = ms
            addUpdateListener { artGrey.floatValue = it.animatedValue as Float }
            start()
        }
    }

    private fun dim() {
        val v = layer ?: return
        dimmed = true
        v.animate().cancel()
        v.visibility = View.VISIBLE
        // (Update 189: part-way dark, not blacked out: what's there stays readable and can be tapped.)
        v.animate().alpha(Features.secondDimLevel.value / 100f).setDuration(900L).start()
        greyTo(1f, 900L)
        backlight(true)
        dimMain(Features.screensTogether.value && !saverMain)
    }

    private fun undim() {
        dimmed = false
        layer?.let { v -> v.animate().cancel(); v.alpha = 0f; v.visibility = View.GONE }
        greyTo(0f, 0L)
        backlight(false)
        dimMain(false)
    }

    /** 895: the main screen as dark as the second one. A window of its own, so Settings and every popup dim too; it takes neither touches nor keys. */
    private fun dimMain(on: Boolean) {
        val a = activity
        if (!on || a == null || a.isFinishing) {
            val v = mainLayer ?: return
            mainLayer = null
            v.animate().cancel()
            runCatching { (v.context as android.app.Activity).windowManager.removeViewImmediate(v) }
            return
        }
        if (mainLayer != null) return
        val v = View(a).apply { setBackgroundColor(android.graphics.Color.BLACK); alpha = 0f; importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }
        val lp = WindowManager.LayoutParams(
            -1, -1, WindowManager.LayoutParams.TYPE_APPLICATION,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            android.graphics.PixelFormat.TRANSLUCENT
        ).apply {
            if (android.os.Build.VERSION.SDK_INT >= 28) layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            if (Features.secondDimBacklight.value) screenBrightness = lowLight(a)
            title = "VoltcapDim"
        }
        runCatching {
            a.windowManager.addView(v, lp)
            mainLayer = v
            v.animate().alpha(Features.secondDimLevel.value / 100f).setDuration(900L).start()
        }
    }

    /** The backlight while dimmed: 12 %, never brighter than it is now. */
    private fun lowLight(c: android.content.Context): Float {
        val now = runCatching { android.provider.Settings.System.getInt(c.contentResolver, android.provider.Settings.System.SCREEN_BRIGHTNESS) / 255f }.getOrDefault(1f)
        return if (now > 0f) minOf(0.12f, now) else 0.12f
    }

    /** 895: tests only: the main screen's layer. */
    @androidx.annotation.VisibleForTesting internal val mainLayerForTest: View? get() = mainLayer

    /** The second screen's own backlight down while dimmed (this window's brightness: only its display). */
    private fun backlight(low: Boolean) { window?.let { backlight(it, low) } }

    internal fun backlight(w: Window, low: Boolean) {
        runCatching {
            val lp = w.attributes
            // (D3, update 485: its own brightness when one is set — Settings › Screens — dimming never brightens it.)
            val own = Features.secondBrightness.value
            val want = when {
                low && Features.secondDimBacklight.value -> if (own > 0) minOf(0.12f, own / 100f) else lowLight(w.context)
                own > 0 -> own / 100f
                else -> WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
            if (lp.screenBrightness != want) { lp.screenBrightness = want; w.attributes = lp }
        }
    }
}

/**
 * 897: the same dimming for Voltcap's page beside an app ([CompanionActivity]). Its own timer: [SecondDim] belongs to the home screen's window,
 * which rests meanwhile. The page being read (a guide) moves under a finger, and that is use.
 */
internal class PageDim(private val a: android.app.Activity) {
    private val main = Handler(Looper.getMainLooper())
    private val layer = View(a).apply { setBackgroundColor(android.graphics.Color.BLACK); alpha = 0f; visibility = View.GONE; isClickable = true
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }
    private val go = Runnable {
        dimmed = true
        layer.visibility = View.VISIBLE
        layer.animate().alpha(Features.secondDimLevel.value / 100f).setDuration(900L).start()
        SecondDim.backlight(a.window, true)
    }
    var dimmed = false
        private set

    init { a.addContentView(layer, android.view.ViewGroup.LayoutParams(-1, -1)) }

    fun poke() {
        stop()
        val after = Features.secondDimAfter.value * 1000L
        if (after > 0) main.postDelayed(go, after)
    }

    fun stop() {
        main.removeCallbacks(go)
        dimmed = false
        layer.animate().cancel(); layer.alpha = 0f; layer.visibility = View.GONE
        SecondDim.backlight(a.window, false)
    }
}

/**
 * Update 189: a game picture or logo on the second screen: black-and-white and darker while the second screen is dimmed
 * ([SecondDim.artGrey], read while drawing — nothing recomposes). Android 12+: a colour filter on the layer; older: only
 * darker.
 */
internal fun androidx.compose.ui.Modifier.secondDimArt(): androidx.compose.ui.Modifier =
    if (android.os.Build.VERSION.SDK_INT >= 31) this.then(androidx.compose.ui.Modifier.graphicsLayerDimArt())
    else this.then(androidx.compose.ui.Modifier.drawWithContentDarken())

private fun androidx.compose.ui.Modifier.drawWithContentDarken(): androidx.compose.ui.Modifier =
    this.then(androidx.compose.ui.Modifier.drawWithContent {
        drawContent()
        val g = SecondDim.artGrey.floatValue
        if (g > 0.01f) drawRect(androidx.compose.ui.graphics.Color.Black, alpha = 0.35f * g)
    })

@androidx.annotation.RequiresApi(31)
private fun androidx.compose.ui.Modifier.graphicsLayerDimArt(): androidx.compose.ui.Modifier =
    this.then(androidx.compose.ui.Modifier.graphicsLayer {
        val g = SecondDim.artGrey.floatValue
        renderEffect = if (g < 0.02f) null else DimArtEffects.of(g)
    })

/** The art filter in 10 steps (made once each). */
@androidx.annotation.RequiresApi(31)
private object DimArtEffects {
    private val cache = arrayOfNulls<androidx.compose.ui.graphics.RenderEffect>(11)
    fun of(g: Float): androidx.compose.ui.graphics.RenderEffect {
        val i = (g.coerceIn(0f, 1f) * 10f).roundToIntSafe()
        cache[i]?.let { return it }
        val k = i / 10f
        val m = android.graphics.ColorMatrix().apply { setSaturation(1f - k) }
        val dark = 1f - 0.3f * k
        m.postConcat(android.graphics.ColorMatrix().apply { setScale(dark, dark, dark, 1f) })
        val e = android.graphics.RenderEffect.createColorFilterEffect(android.graphics.ColorMatrixColorFilter(m)).asComposeRenderEffect()
        cache[i] = e
        return e
    }
    private fun Float.roundToIntSafe(): Int = kotlin.math.round(this).toInt().coerceIn(0, 10)
}

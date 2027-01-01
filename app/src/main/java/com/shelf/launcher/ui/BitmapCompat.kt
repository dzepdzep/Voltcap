package com.shelf.launcher.ui

/**
 * Lint baseline work (12 Nov): `Bitmap.Config.HARDWARE` exists from Android 8 (API 26); Voltcap runs from Android 7 (minSdk 24),
 * where reading that enum field throws NoSuchFieldError. Every "is this a hardware bitmap?" check goes through here: the same
 * answer on 26+, and false before (there are no hardware bitmaps there).
 */
internal fun android.graphics.Bitmap.isHardwareBitmap(): Boolean =
    android.os.Build.VERSION.SDK_INT >= 26 && config == android.graphics.Bitmap.Config.HARDWARE

/** The same for a wanted config (Coil's `Options.config`), which may be asked on Android 7 too. */
internal fun android.graphics.Bitmap.Config?.isHardwareConfig(): Boolean =
    android.os.Build.VERSION.SDK_INT >= 26 && this == android.graphics.Bitmap.Config.HARDWARE

/** The same picture with pixels that can be read or drawn on a plain canvas: itself, or a copy of one kept in the graphics memory. */
internal fun android.graphics.Bitmap.readable(): android.graphics.Bitmap =
    if (!isHardwareBitmap()) this else copy(android.graphics.Bitmap.Config.ARGB_8888, false) ?: this

/**
 * 929 (D137, D965 - the Thor's measurement HW-122: 18 ms of every late frame in Case stacks went into sync + upload, gone without the floor
 * mirror or without the depth). Pictures Voltcap paints itself are changeable ones to Android: it pins every one of them on screen into the
 * graphics memory at the start of EVERY frame, and sends them over again whenever that memory (about 100 MB) is full - and forty case sides
 * with a buffer and a reflection for each case filled it. A finished picture is handed to the graphics memory once, here: never pinned, never
 * sent again, not counted there. Call it away from the screen's thread, after everything that reads its points. Null or failure: [b] itself.
 */
internal fun gpuPicture(b: android.graphics.Bitmap): android.graphics.Bitmap {
    if (android.os.Build.VERSION.SDK_INT < 28 || TestHooks.warmMode == "nogpu" || b.isRecycled || b.isHardwareBitmap()) return b
    if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) return b
    return runCatching { b.copy(android.graphics.Bitmap.Config.HARDWARE, false) }.getOrNull() ?: b
}

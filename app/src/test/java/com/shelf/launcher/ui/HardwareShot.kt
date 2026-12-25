package com.shelf.launcher.ui

/**
 * 821: the picture through the hardware renderer (render nodes), as a handheld draws it. View.draw on a plain bitmap goes through
 * Compose's software layers, which clip a half-transparent, turned or lifted layer to where it was laid out: Cards' picked card
 * cut in half, Cardboard box and Orbit without their games, Art library's last name missing - none of it real.
 */
internal fun hardwareShot(v: android.view.View): android.graphics.Bitmap {
    val w = v.width; val h = v.height
    val node = android.graphics.RenderNode("shot").apply { setPosition(0, 0, w, h) }
    v.draw(node.beginRecording(w, h)); node.endRecording()
    val reader = android.media.ImageReader.newInstance(w, h, android.graphics.PixelFormat.RGBA_8888, 1)
    val hw = android.graphics.HardwareRenderer().apply { setSurface(reader.surface); setContentRoot(node) }
    try {
        hw.createRenderRequest().setWaitForPresent(true).syncAndDraw()
        val img = reader.acquireNextImage()
        val p = img.planes[0]
        val wide = android.graphics.Bitmap.createBitmap(p.rowStride / p.pixelStride, h, android.graphics.Bitmap.Config.ARGB_8888)
        wide.copyPixelsFromBuffer(p.buffer)
        img.close()
        return android.graphics.Bitmap.createBitmap(wide, 0, 0, w, h)
    } finally { hw.destroy(); reader.close(); node.discardDisplayList() }
}

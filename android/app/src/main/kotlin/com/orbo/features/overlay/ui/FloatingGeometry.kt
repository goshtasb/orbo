package com.orbo.features.overlay.ui

/**
 * K2 placement rules in dp (design/v1/README.md K2). Pure so they are unit-tested without a window.
 * Y is clamped below the app's top bar and above the gesture area so Orbo never covers the app's back button
 * or the system buttons; engineering computes [topInset] / [bottomInset] from real window insets.
 */
data class FloatingBounds(
    val width: Float,
    val height: Float,
    val size: Float = 64f,
    val edgeInset: Float = 12f,
    val topInset: Float = 76f,
    val bottomInset: Float = 92f, // 780 − 688: Orbo's TOP edge never goes below 688 in the reference frame
) {
    val minY: Float get() = topInset
    val maxY: Float get() = (height - bottomInset).coerceAtLeast(minY)

    /** Start position (284, 640) in the 360×780 frame: right edge, 76 dp above the bottom. */
    fun start(): Pair<Float, Float> = snapX(width) to (height - 76f - size).coerceIn(minY, maxY)

    /** Snap to the nearest horizontal edge with the inset. */
    fun snapX(x: Float): Float = if (x + size / 2f < width / 2f) edgeInset else width - edgeInset - size

    fun clampY(y: Float): Float = y.coerceIn(minY, maxY)

    /** Which side of the screen center Orbo sits on; bubbles go on the side facing the center. */
    fun isOnLeft(x: Float): Boolean = x + size / 2f < width / 2f
}

/** Drag starts after 8 dp of movement (Motion.DRAG_SLOP_DP); a shorter movement counts as a tap. */
fun isDrag(dx: Float, dy: Float, slop: Float = 8f): Boolean = dx * dx + dy * dy >= slop * slop

/** X1 hold ring: 0 → 1 over 2000 ms, linear; cancels on release. */
fun holdProgress(elapsedMs: Long, holdMs: Long = 2000L): Float = (elapsedMs.toFloat() / holdMs).coerceIn(0f, 1f)

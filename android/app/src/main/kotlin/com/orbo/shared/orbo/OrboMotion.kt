// Keyframes from design/v1/motion/orbo-motion-spec.json. Pure functions so they are unit-testable without Compose.
package com.orbo.shared.orbo

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing

/** Body transform at one moment. translateX/Y are fractions of size; rotate in degrees; origin is (50, 90). */
data class BodyFrame(
    val translateX: Float = 0f, val translateY: Float = 0f,
    val scaleX: Float = 1f, val scaleY: Float = 1f,
    val rotate: Float = 0f, val opacity: Float = 1f,
)

internal data class Key(val t: Float, val frame: BodyFrame)

/** Gumdrop's motion personality: bouncy with springy overshoot (`cubic-bezier(.34,1.56,.64,1)`). */
val GumdropEase: Easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

internal data class StateMotion(val durationMs: Int, val keys: List<Key>, val loop: Boolean = true, val ease: Easing = GumdropEase)

internal val MOTION: Map<OrboState, StateMotion> = mapOf(
    OrboState.Idle to StateMotion(2800, listOf(
        Key(0f, BodyFrame()), Key(0.5f, BodyFrame(translateY = -0.06f, scaleX = 0.97f, scaleY = 1.04f)), Key(1f, BodyFrame()),
    )),
    OrboState.Listening to StateMotion(1400, listOf(
        Key(0f, BodyFrame(scaleX = 1.08f, scaleY = 1.08f)), Key(0.5f, BodyFrame(scaleX = 1.13f, scaleY = 1.09f)),
        Key(1f, BodyFrame(scaleX = 1.08f, scaleY = 1.08f)),
    )),
    OrboState.Thinking to StateMotion(1300, listOf(
        Key(0f, BodyFrame(rotate = -7f)), Key(0.5f, BodyFrame(rotate = 7f)), Key(1f, BodyFrame(rotate = -7f)),
    )),
    OrboState.Speaking to StateMotion(520, listOf(
        Key(0f, BodyFrame()), Key(0.35f, BodyFrame(scaleX = 1.07f, scaleY = 0.9f)),
        Key(0.7f, BodyFrame(translateY = -0.05f, scaleX = 0.95f, scaleY = 1.07f)), Key(1f, BodyFrame()),
    )),
    OrboState.Pointing to StateMotion(1400, listOf(
        Key(0f, BodyFrame(scaleX = 1.04f, scaleY = 0.97f)), Key(0.5f, BodyFrame(scaleX = 1.1f, scaleY = 0.93f, translateX = 0.05f)),
        Key(1f, BodyFrame(scaleX = 1.04f, scaleY = 0.97f)),
    )),
    OrboState.StepIn to StateMotion(700, listOf(
        Key(0f, BodyFrame(scaleX = 0.35f, scaleY = 0.35f, opacity = 0f)), Key(0.6f, BodyFrame(scaleX = 1.08f, scaleY = 0.94f)),
        Key(1f, BodyFrame()),
    ), loop = false),
    OrboState.Sleepy to StateMotion(3600, listOf(
        Key(0f, BodyFrame(translateY = 0.02f, scaleX = 1.02f, scaleY = 0.97f)),
        Key(0.5f, BodyFrame(translateY = 0.06f, scaleX = 1.06f, scaleY = 0.92f)),
        Key(1f, BodyFrame(translateY = 0.02f, scaleX = 1.02f, scaleY = 0.97f)),
    )),
    OrboState.Waving to StateMotion(2000, listOf(
        Key(0f, BodyFrame()), Key(0.5f, BodyFrame(translateY = -0.06f, scaleX = 0.97f, scaleY = 1.04f)), Key(1f, BodyFrame()),
    )),
)

/** Static pose when the phone's "Remove animations" is on (design/v1/README.md "Reduce motion"). */
fun staticFrame(state: OrboState): BodyFrame = when (state) {
    OrboState.Listening -> BodyFrame(scaleX = 1.1f, scaleY = 1.1f)
    OrboState.Thinking -> BodyFrame(rotate = -6f)
    OrboState.Sleepy -> BodyFrame(translateY = 0.04f, scaleX = 1.04f, scaleY = 0.94f)
    else -> BodyFrame()
}

/** Frame for [state] at normalized time [t] in 0..1; segments are eased with the state's easing. */
fun frameAt(state: OrboState, t: Float): BodyFrame {
    val m = MOTION.getValue(state)
    val tt = t.coerceIn(0f, 1f)
    val next = m.keys.indexOfFirst { it.t >= tt }.let { if (it <= 0) 1 else it }.coerceAtMost(m.keys.lastIndex)
    val a = m.keys[next - 1]
    val b = m.keys[next]
    val span = (b.t - a.t).takeIf { it > 0f } ?: return b.frame
    val p = m.ease.transform(((tt - a.t) / span).coerceIn(0f, 1f))
    fun lerp(x: Float, y: Float) = x + (y - x) * p
    return BodyFrame(
        lerp(a.frame.translateX, b.frame.translateX), lerp(a.frame.translateY, b.frame.translateY),
        lerp(a.frame.scaleX, b.frame.scaleX), lerp(a.frame.scaleY, b.frame.scaleY),
        lerp(a.frame.rotate, b.frame.rotate), lerp(a.frame.opacity, b.frame.opacity).coerceIn(0f, 1f),
    )
}

internal fun durationMs(state: OrboState): Int = MOTION.getValue(state).durationMs
internal fun loops(state: OrboState): Boolean = MOTION.getValue(state).loop

/** Blink: 4.2 s linear cycle; eyes scaleY 1 → 0.1 at 95% → 1. Returns eye height factor. */
fun blinkAt(cycleT: Float): Float = when {
    cycleT < 0.92f -> 1f
    cycleT < 0.95f -> 1f - 0.9f * ((cycleT - 0.92f) / 0.03f)
    else -> 0.1f + 0.9f * ((cycleT - 0.95f) / 0.05f)
}.coerceIn(0.1f, 1f)

/** Listening glow pulse: opacity 0.55 → 1 → 0.55 and scale 1 → 1.15 → 1 (ease-in-out). */
fun glowPulse(t: Float): Pair<Float, Float> {
    val p = if (t < 0.5f) t * 2f else (1f - t) * 2f
    val e = LinearEasing.transform(p)
    return (0.55f + 0.45f * e) to (1f + 0.15f * e)
}

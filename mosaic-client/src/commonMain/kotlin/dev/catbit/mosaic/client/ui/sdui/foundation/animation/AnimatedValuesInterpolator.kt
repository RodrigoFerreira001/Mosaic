package dev.catbit.mosaic.client.ui.sdui.foundation.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationKeyframeSchema

/**
 * The transform of one frame. A property is `null` when no set of the animation mentions it, in
 * which case the renderer must leave the layer's own default alone.
 */
data class ResolvedTransform(
    val alpha: Float?,
    val rotationX: Float?,
    val rotationY: Float?,
    val rotationZ: Float?,
    val scaleX: Float?,
    val scaleY: Float?,
    val translationX: Float?,
    val translationY: Float?,
)

private class Stop(val fraction: Float, val value: Float)

/**
 * Resolves the values at [progress] (0 at [from], 1 at [to]) through the [keyframes] sorted by
 * fraction. For each property the stops are [from] and [to] (a missing side takes the property's
 * neutral value) plus every keyframe that sets it; a property no set mentions resolves to `null`. A
 * [progress] outside 0..1 (a spring overshooting) extrapolates the first or last segment linearly.
 * A keyframe whose fraction is not strictly between 0 and 1 is ignored.
 */
fun resolveTransform(
    from: AnimatedValuesSchema,
    to: AnimatedValuesSchema,
    keyframes: List<AnimationKeyframeSchema>?,
    progress: Float,
): ResolvedTransform {
    val frames = keyframes.orEmpty()
        .filter { it.fraction > 0f && it.fraction < 1f }
        .sortedBy { it.fraction }

    fun property(
        neutral: Float,
        select: (AnimatedValuesSchema) -> Float?,
    ): Float? {
        val start = select(from)
        val end = select(to)
        val middle = frames.mapNotNull { frame -> select(frame.values)?.let { Stop(frame.fraction, it) } }
        if (start == null && end == null && middle.isEmpty()) return null
        val stops = listOf(Stop(0f, start ?: neutral)) + middle + Stop(1f, end ?: neutral)
        val segment = stops.indices.firstOrNull { it < stops.lastIndex && progress < stops[it + 1].fraction }
            ?: (stops.lastIndex - 1)
        val a = stops[segment]
        val b = stops[segment + 1]
        val span = b.fraction - a.fraction
        return a.value + (b.value - a.value) * ((progress - a.fraction) / span)
    }

    return ResolvedTransform(
        alpha = property(1f) { it.alpha },
        rotationX = property(0f) { it.rotationX },
        rotationY = property(0f) { it.rotationY },
        rotationZ = property(0f) { it.rotationZ },
        scaleX = property(1f) { it.scaleX },
        scaleY = property(1f) { it.scaleY },
        translationX = property(0f) { it.translationX },
        translationY = property(0f) { it.translationY },
    )
}

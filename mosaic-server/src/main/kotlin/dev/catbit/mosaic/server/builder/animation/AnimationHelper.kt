package dev.catbit.mosaic.server.builder.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.animation.AnimationKeyframeSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import kotlinx.collections.immutable.persistentListOf

/**
 * One set of values an `AnimatedTransform` interpolates between. Every parameter is optional; one
 * left `null` takes its neutral value on that side (alpha 1, rotation 0, scale 1, translation 0).
 *
 * @param alpha Opacity, 0 to 1.
 * @param rotationX Rotation around the horizontal axis, in degrees.
 * @param rotationY Rotation around the vertical axis, in degrees.
 * @param rotationZ Rotation in the plane of the screen, in degrees.
 * @param scaleX Horizontal scale factor.
 * @param scaleY Vertical scale factor.
 * @param translationX Horizontal shift, in dp.
 * @param translationY Vertical shift, in dp.
 */
fun animatedValues(
    alpha: Float? = null,
    rotationX: Float? = null,
    rotationY: Float? = null,
    rotationZ: Float? = null,
    scaleX: Float? = null,
    scaleY: Float? = null,
    translationX: Float? = null,
    translationY: Float? = null,
) = AnimatedValuesSchema(
    alpha = alpha,
    rotationX = rotationX,
    rotationY = rotationY,
    rotationZ = rotationZ,
    scaleX = scaleX,
    scaleY = scaleY,
    translationX = translationX,
    translationY = translationY,
)

/**
 * An intermediate point of an `AnimatedTransform`: at [fraction] (strictly between 0 and 1) of one
 * iteration the animated properties equal [values].
 */
fun animationKeyframe(fraction: Float, values: AnimatedValuesSchema) = AnimationKeyframeSchema(fraction, values)

/** Runs [count] iterations; a count of zero or less runs once. */
fun finiteIterations(count: Int) = AnimationIterations.Finite(count)

/** Runs without end, until a stop or pause event or until the tile leaves the screen. */
fun infiniteIterations() = AnimationIterations.Infinite

/** Every iteration goes from the `from` values to the `to` values. */
fun normalDirection() = AnimationDirection.Normal

/** Every iteration goes from the `to` values to the `from` values. */
fun reverseDirection() = AnimationDirection.Reverse

/** The first iteration is normal and every second one runs backwards. */
fun alternateDirection() = AnimationDirection.Alternate

/**
 * The animation parameters of a ready-made `AnimatedTransform` look, consumed by the
 * `AnimatedTransform(preset = ...)` overload. Build one with [pulse], [spin] or [shake].
 */
data class AnimationPreset(
    val from: AnimatedValuesSchema,
    val to: AnimatedValuesSchema,
    val keyframes: List<AnimationKeyframeSchema>,
    val spec: AnimationSpecSchema,
    val iterations: AnimationIterations,
    val direction: AnimationDirection,
)

/**
 * A heartbeat: scale grows from 1 to [maxScale] and back, forever, with an ease-in-out tween of
 * [durationMillis] per half cycle.
 *
 * @param maxScale Scale reached at the top of the pulse. Defaults to 1.15.
 * @param durationMillis Duration of one half cycle. Defaults to 600.
 */
fun pulse(maxScale: Float = 1.15f, durationMillis: Int = 600) = AnimationPreset(
    from = animatedValues(scaleX = 1f, scaleY = 1f),
    to = animatedValues(scaleX = maxScale, scaleY = maxScale),
    keyframes = emptyList(),
    spec = AnimationSpecSchema.Tween(durationMillis = durationMillis, easing = EasingType.EASE_IN_OUT),
    iterations = infiniteIterations(),
    direction = alternateDirection(),
)

/**
 * A full turn around the Z axis, forever, with a linear tween of [durationMillis] per turn.
 *
 * @param durationMillis Duration of one turn. Defaults to 1000.
 * @param clockwise Whether it turns clockwise. Defaults to true.
 */
fun spin(durationMillis: Int = 1000, clockwise: Boolean = true) = AnimationPreset(
    from = animatedValues(rotationZ = 0f),
    to = animatedValues(rotationZ = if (clockwise) 360f else -360f),
    keyframes = emptyList(),
    spec = AnimationSpecSchema.Tween(durationMillis = durationMillis, easing = EasingType.LINEAR),
    iterations = infiniteIterations(),
    direction = normalDirection(),
)

/**
 * A horizontal shake: four swings of [distance] dp around the resting position in one linear
 * tween of [durationMillis], run once per play.
 *
 * @param distance Size of each swing, in dp. Defaults to 10.
 * @param durationMillis Duration of the whole shake. Defaults to 500.
 */
fun shake(distance: Float = 10f, durationMillis: Int = 500) = AnimationPreset(
    from = animatedValues(translationX = 0f),
    to = animatedValues(translationX = 0f),
    keyframes = listOf(
        animationKeyframe(0.2f, animatedValues(translationX = -distance)),
        animationKeyframe(0.4f, animatedValues(translationX = distance)),
        animationKeyframe(0.6f, animatedValues(translationX = -distance)),
        animationKeyframe(0.8f, animatedValues(translationX = distance)),
    ),
    spec = AnimationSpecSchema.Tween(durationMillis = durationMillis, easing = EasingType.LINEAR),
    iterations = finiteIterations(1),
    direction = normalDirection(),
)

/**
 * The fade-through content transition for `AnimatedContent`: the old content fades out in the first
 * [durationMillis] / 4 and the new one fades in after it, so the two never overlap.
 *
 * @param durationMillis Total duration of the swap. Defaults to 300.
 */
fun fadeThrough(durationMillis: Int = 300): ContentTransitionSchema {
    val out = durationMillis / 4
    return ContentTransitionSchema(
        enter = persistentListOf(
            EnterTransitionSchema.FadeIn(
                animationSpec = AnimationSpecSchema.Tween(durationMillis = durationMillis - out, delayMillis = out)
            )
        ),
        exit = persistentListOf(
            ExitTransitionSchema.FadeOut(animationSpec = AnimationSpecSchema.Tween(durationMillis = out))
        ),
    )
}

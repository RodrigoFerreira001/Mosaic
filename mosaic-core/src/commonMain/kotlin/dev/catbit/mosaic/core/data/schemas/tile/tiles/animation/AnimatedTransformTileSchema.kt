package dev.catbit.mosaic.core.data.schemas.tile.tiles.animation

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.animation.AnimationKeyframeSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnAnimationCancelEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnAnimationEndEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnAnimationRepeatEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnAnimationStartEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Animates alpha, rotation, scale and translation of [tiles] between a [from] and a [to] set of
 * values, optionally through [keyframes]. It is time-driven: the tile starts when a
 * `PlayAnimation` event arrives (or on first composition when [autoPlay] is `true`) and can be
 * paused, resumed, stopped and sought by the `PauseAnimation`, `ResumeAnimation`,
 * `StopAnimation` and `SeekAnimation` events addressed to its `id`. With [iterations] set to
 * `AnimationIterations.Infinite` it covers spin, pulse and shake loops.
 *
 * **Progress model:** one iteration is a progress from 0 to 1 shaped by [spec] (a tween follows
 * its easing, a spring settles). Each property is interpolated linearly in progress between
 * consecutive sets in fraction order: [from] at 0, the [keyframes] sorted by fraction, [to] at 1.
 * A property absent from a set takes its neutral value there (alpha 1, rotation 0, scale 1,
 * translation 0); a property absent from every set is never touched. [direction] decides which way
 * each iteration runs ([AnimationDirection.Alternate] runs every second one backwards).
 * [AnimationIterations.Finite] with a count of zero or less runs once.
 *
 * **Drawing only:** the transform is applied in the draw phase, so the children keep their
 * measured size and position and are not recomposed on every frame.
 *
 * **Units:** translation is in dp (converted with the screen density), rotation in degrees,
 * scale and alpha are plain factors; alpha is clamped to 0..1 when drawn.
 *
 * **State:** idle (showing the [from] values), running, paused (frozen at the current progress)
 * and finished (showing the end values). `PlayAnimation` with its defaults restarts from the
 * beginning in every state. With `fromStart = false` a running animation is left alone, a paused
 * one resumes, an idle one continues from its current progress (firing the start trigger) and a
 * finished one restarts. `StopAnimation` with `reset = false` keeps the progress reached.
 * `SeekAnimation` moves the time position within the iteration (clamped to 0..1, NaN counts as 0)
 * and leaves the animation paused; resuming continues from there. A `speed` of zero, negative or
 * NaN counts as 1. Commands for a state they do not apply to (pause when idle, resume when not
 * paused, stop when not running) do nothing.
 *
 * @property from values at progress 0 of a normal iteration.
 * @property to values at progress 1 of a normal iteration.
 * @property keyframes intermediate sets, each at a fraction strictly between 0 and 1.
 * @property spec timing of one iteration; a [AnimationSpecSchema.Tween] honours `speed` of
 * `PlayAnimation`, a [AnimationSpecSchema.Spring] does not.
 * @property iterations how many iterations to run.
 * @property direction which way each iteration runs.
 * @property delayMillis wait before the first iteration of a run starts, in milliseconds.
 * @property autoPlay when `true` the animation starts on first composition; defaults to `false`.
 * @property transformOriginX horizontal pivot of rotation and scale as a fraction of the width.
 * @property transformOriginY vertical pivot of rotation and scale as a fraction of the height.
 * @property tiles the animated children.
 *
 * **Triggers dispatched:**
 * - `OnDisplayEventTrigger` — once, when the tile first enters composition.
 * - `OnAnimationStartEventTrigger` — when a run starts (a play event or [autoPlay]); not on resume.
 * - `OnAnimationRepeatEventTrigger` — at the start of every iteration after the first; the
 *   number of the iteration is passed as incoming data.
 * - `OnAnimationEndEventTrigger` — when a finite animation completes its last iteration.
 * - `OnAnimationCancelEventTrigger` — when a running animation is stopped or the tile leaves
 *   composition while running. A pause fires none of these.
 */
@Immutable
@Triggers(
    [
        OnDisplayEventTrigger::class,
        OnAnimationStartEventTrigger::class,
        OnAnimationRepeatEventTrigger::class,
        OnAnimationEndEventTrigger::class,
        OnAnimationCancelEventTrigger::class,
    ]
)
@Serializable
@SerialName("AnimatedTransform")
data class AnimatedTransformTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("from") val from: AnimatedValuesSchema = AnimatedValuesSchema(),
    @SerialName("to") val to: AnimatedValuesSchema = AnimatedValuesSchema(),
    @SerialName("keyframes") val keyframes: SerializableImmutableList<AnimationKeyframeSchema>? = null,
    @SerialName("spec") val spec: AnimationSpecSchema = AnimationSpecSchema.Tween(),
    @SerialName("iterations") val iterations: AnimationIterations = AnimationIterations.Finite(1),
    @SerialName("direction") val direction: AnimationDirection = AnimationDirection.Normal,
    @SerialName("delayMillis") val delayMillis: Int = 0,
    @SerialName("autoPlay") val autoPlay: Boolean = false,
    @SerialName("transformOriginX") val transformOriginX: Float = 0.5f,
    @SerialName("transformOriginY") val transformOriginY: Float = 0.5f,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
) : TileSchema

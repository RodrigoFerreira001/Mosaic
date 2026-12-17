package dev.catbit.mosaic.server.builder.tile.builders.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.animation.AnimationKeyframeSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedTransformTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.animation.AnimationPreset
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class AnimatedTransformTileSchemaBuilder(
    private val id: String,
    private val tiles: TileSchemaBuilderScope.() -> Unit,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val from: AnimatedValuesSchema,
    private val to: AnimatedValuesSchema,
    private val keyframes: List<AnimationKeyframeSchema>?,
    private val spec: AnimationSpecSchema,
    private val iterations: AnimationIterations,
    private val direction: AnimationDirection,
    private val delayMillis: Int,
    private val autoPlay: Boolean,
    private val transformOriginX: Float,
    private val transformOriginY: Float,
) : TileSchemaBuilder<AnimatedTransformTileSchema>() {

    override fun build() = AnimatedTransformTileSchema(
        id = id,
        tiles = TileSchemaBuilderScope().apply(tiles).build(),
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        from = from,
        to = to,
        keyframes = keyframes?.toImmutableList(),
        spec = spec,
        iterations = iterations,
        direction = direction,
        delayMillis = delayMillis,
        autoPlay = autoPlay,
        transformOriginX = transformOriginX,
        transformOriginY = transformOriginY,
    )
}

/**
 * Animates alpha, rotation, scale and translation of [tiles] between [from] and [to], optionally
 * through [keyframes]. The tile stays at [from] until a `PlayAnimation` event addressed to its
 * [id] arrives (or on first composition when [autoPlay] is true), and can be paused, resumed,
 * stopped and sought by the other animation events. Only the drawing of the children is
 * transformed: their size and position do not change and they are not recomposed per frame.
 * Dispatches `onDisplay` once when composed, `onAnimationStart` when a run starts,
 * `onAnimationRepeat` (iteration number as data) at each iteration after the first,
 * `onAnimationEnd` when a finite run completes and `onAnimationCancel` when a running animation is
 * stopped or the tile leaves composition.
 *
 * @param id Unique identifier of the tile, also the target of the animation events. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers.
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param from Values at progress 0 of a normal iteration; a property left `null` is neutral. Defaults to nothing animated.
 * @param to Values at progress 1 of a normal iteration; a property left `null` is neutral. Defaults to nothing animated.
 * @param keyframes Intermediate sets, each at a fraction strictly between 0 and 1. Defaults to none.
 * @param spec Timing of one iteration: a tween honours `PlayAnimation.speed`, a spring does not. Defaults to a 300 ms tween.
 * @param iterations How many iterations to run: `finiteIterations(n)` (n of zero or less runs once) or `infiniteIterations()`. Defaults to one.
 * @param direction Which way each iteration runs. Defaults to normal.
 * @param delayMillis Wait before the first iteration of a run, in milliseconds. Defaults to 0.
 * @param autoPlay Whether the animation starts on first composition. Defaults to false.
 * @param transformOriginX Horizontal pivot of rotation and scale as a fraction of the width. Defaults to 0.5.
 * @param transformOriginY Vertical pivot of rotation and scale as a fraction of the height. Defaults to 0.5.
 * @param tiles Child tiles being animated.
 */
fun TileSchemaBuilderScope.AnimatedTransform(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    from: AnimatedValuesSchema = AnimatedValuesSchema(),
    to: AnimatedValuesSchema = AnimatedValuesSchema(),
    keyframes: List<AnimationKeyframeSchema>? = null,
    spec: AnimationSpecSchema = AnimationSpecSchema.Tween(),
    iterations: AnimationIterations = AnimationIterations.Finite(1),
    direction: AnimationDirection = AnimationDirection.Normal,
    delayMillis: Int = 0,
    autoPlay: Boolean = false,
    transformOriginX: Float = 0.5f,
    transformOriginY: Float = 0.5f,
    tiles: TileSchemaBuilderScope.() -> Unit,
) {
    addBuilder(
        AnimatedTransformTileSchemaBuilder(
            id = id,
            tiles = tiles,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            from = from,
            to = to,
            keyframes = keyframes,
            spec = spec,
            iterations = iterations,
            direction = direction,
            delayMillis = delayMillis,
            autoPlay = autoPlay,
            transformOriginX = transformOriginX,
            transformOriginY = transformOriginY,
        )
    )
}

/**
 * [AnimatedTransform] with the animation parameters of a ready-made look ([dev.catbit.mosaic.server.builder.animation.pulse],
 * [dev.catbit.mosaic.server.builder.animation.spin] or [dev.catbit.mosaic.server.builder.animation.shake]) instead of
 * `from`, `to`, `keyframes`, `spec`, `iterations` and `direction`.
 *
 * @param preset The look to run.
 * @param autoPlay Whether the animation starts on first composition. Defaults to false.
 * @see AnimatedTransform
 */
fun TileSchemaBuilderScope.AnimatedTransform(
    preset: AnimationPreset,
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    delayMillis: Int = 0,
    autoPlay: Boolean = false,
    transformOriginX: Float = 0.5f,
    transformOriginY: Float = 0.5f,
    tiles: TileSchemaBuilderScope.() -> Unit,
) = AnimatedTransform(
    id = id,
    events = events,
    style = style,
    visibility = visibility,
    searchableTerms = searchableTerms,
    from = preset.from,
    to = preset.to,
    keyframes = preset.keyframes.ifEmpty { null },
    spec = preset.spec,
    iterations = preset.iterations,
    direction = preset.direction,
    delayMillis = delayMillis,
    autoPlay = autoPlay,
    transformOriginX = transformOriginX,
    transformOriginY = transformOriginY,
    tiles = tiles,
)

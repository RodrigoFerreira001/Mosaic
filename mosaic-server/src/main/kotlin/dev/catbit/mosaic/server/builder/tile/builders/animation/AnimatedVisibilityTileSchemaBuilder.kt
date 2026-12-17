package dev.catbit.mosaic.server.builder.tile.builders.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedVisibilityTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class AnimatedVisibilityTileSchemaBuilder(
    private val id: String,
    private val tiles: TileSchemaBuilderScope.() -> Unit,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val visible: Boolean,
    private val enter: List<EnterTransitionSchema>,
    private val exit: List<ExitTransitionSchema>,
    private val animateSize: AnimationSpecSchema?,
) : TileSchemaBuilder<AnimatedVisibilityTileSchema>() {

    override fun build() = AnimatedVisibilityTileSchema(
        id = id,
        tiles = TileSchemaBuilderScope().apply(tiles).build(),
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        visible = visible,
        enter = enter.toImmutableList(),
        exit = exit.toImmutableList(),
        animateSize = animateSize,
    )
}

/**
 * Shows or hides [tiles] with enter and exit transitions, like Compose's `AnimatedVisibility`.
 * While [visible] is true the children are composed; flipping it runs [enter] (false to true) or
 * [exit] (true to false) and the children leave composition when the exit transitions finish. A
 * tile first composed with [visible] true shows its children at once, without [enter]. A
 * `PlayAnimation` event addressed to its [id] shows the children (or hides them with
 * `reverse = true`). Dispatches `onDisplay` once when composed, `onAnimationStart` and
 * `onAnimationEnd` around each transition and `onAnimationCancel` when one is interrupted.
 *
 * @param id Unique identifier of the tile, also the target of `PlayAnimation`. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers.
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param visible Whether the children are shown. Defaults to true.
 * @param enter Transitions combined when the children appear. Defaults to none (they appear at once).
 * @param exit Transitions combined when the children disappear. Defaults to none (they disappear at once).
 * @param animateSize When set, the tile's measured height grows on show and shrinks on hide along this spec, in parallel with [enter] and [exit], pushing the tiles below progressively. Fade, slide and scale never change the layout. Defaults to null (the layout changes on the first frame).
 * @param tiles Child tiles shown and hidden.
 */
fun TileSchemaBuilderScope.AnimatedVisibility(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    visible: Boolean = true,
    enter: List<EnterTransitionSchema> = emptyList(),
    exit: List<ExitTransitionSchema> = emptyList(),
    animateSize: AnimationSpecSchema? = null,
    tiles: TileSchemaBuilderScope.() -> Unit,
) {
    addBuilder(
        AnimatedVisibilityTileSchemaBuilder(
            id = id,
            tiles = tiles,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            visible = visible,
            enter = enter,
            exit = exit,
            animateSize = animateSize,
        )
    )
}

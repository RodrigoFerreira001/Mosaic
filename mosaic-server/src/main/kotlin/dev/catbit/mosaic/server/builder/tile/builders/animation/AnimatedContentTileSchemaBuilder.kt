package dev.catbit.mosaic.server.builder.tile.builders.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedContentTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class AnimatedContentTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val currentKey: String,
    private val transition: ContentTransitionSchema,
    private val animateSize: AnimationSpecSchema?,
    private val entries: List<Pair<String, TileSchemaBuilderScope.() -> Unit>>,
) : TileSchemaBuilder<AnimatedContentTileSchema>() {

    override fun build() = AnimatedContentTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        currentKey = currentKey,
        contents = entries.map { (key, tiles) ->
            AnimatedContentTileSchema.Entry(key = key, tiles = TileSchemaBuilderScope().apply(tiles).build())
        }.toImmutableList(),
        transition = transition,
        animateSize = animateSize,
    )
}

/** Collects the keyed entries of an [AnimatedContent] tile. */
class AnimatedContentScope internal constructor() {
    internal val entries = mutableListOf<Pair<String, TileSchemaBuilderScope.() -> Unit>>()

    /** Adds the entry shown while `currentKey` equals [key]; with two entries of the same key the first one is used. */
    fun content(key: String, tiles: TileSchemaBuilderScope.() -> Unit) {
        entries += key to tiles
    }
}

/**
 * Swaps its content by key with a transition, like Compose's `AnimatedContent`. Renders the entry
 * declared with `content(key) { ... }` whose key equals [currentKey]; when [currentKey] changes to
 * another existing key the old entry leaves and the new one enters with [transition]. A
 * [currentKey] that matches no entry renders nothing and logs a warning. Dispatches `onDisplay`
 * once when composed, `onAnimationStart` and `onAnimationEnd` around each swap and
 * `onAnimationCancel` when one is interrupted.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers.
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param currentKey Key of the entry to show.
 * @param transition Enter and exit transitions of the swap; use `fadeThrough()` or a fade in plus a fade out for a crossfade. Defaults to none (the content is replaced at once).
 * @param animateSize When set, the tile's measured size animates along this spec between the size of the outgoing and the incoming entry, pushing the tiles below progressively. Defaults to null (the size changes at once).
 * @param contents Declares the keyed entries with `content(key) { ... }`.
 */
fun TileSchemaBuilderScope.AnimatedContent(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    currentKey: String,
    transition: ContentTransitionSchema = ContentTransitionSchema(),
    animateSize: AnimationSpecSchema? = null,
    contents: AnimatedContentScope.() -> Unit,
) {
    addBuilder(
        AnimatedContentTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            currentKey = currentKey,
            transition = transition,
            animateSize = animateSize,
            entries = AnimatedContentScope().apply(contents).entries,
        )
    )
}

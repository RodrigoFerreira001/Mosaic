package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CardTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class CardTileSchemaBuilder(
    private val id: String,
    private val tiles: TileSchemaBuilderScope.() -> Unit,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val kind: CardTileSchema.Kind,
    private val shape: ShapeSchema?,
    private val colors: CardColorsSchema?,
    private val elevation: CardElevationSchema?,
    private val border: BorderStrokeSchema?,
    private val enabled: Boolean?
) : TileSchemaBuilder<CardTileSchema>() {

    override fun build() = CardTileSchema(
        id = id,
        tiles = TileSchemaBuilderScope().apply(tiles).build(),
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        kind = kind,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        enabled = enabled
    )
}

/**
 * Renders a Material 3 card hosting [tiles] stacked vertically in a column scope. [kind] picks
 * the visual style — default, elevated or outlined. Children can use column scope modifiers such
 * as `weight`. Dispatches `onDisplay` once when composed, and `onClick` and `onLongPress` only when an
 * event for them is declared: a card with no event is not clickable (no ripple, click action or button
 * role), which is a change from before 2.0.0, when every card was.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (`onDisplay`, `onClick`, `onLongPress`).
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param kind Visual style of the card — [defaultCard], [elevatedCard] or [outlinedCard]. Defaults to default.
 * @param shape Shape of the card, any shape schema (`roundedCornerShape(...)`, `cutCornerShape(...)`, `themeShape(...)`, ...). Defaults to `null`, which keeps the shape of the kind.
 * @param colors Color overrides built with `cardColors(...)`; each color left out keeps the default of the kind. Defaults to none.
 * @param elevation Elevation overrides built with `cardElevation(...)`; each state left out keeps the default of the kind. Defaults to none.
 * @param border The card's own border built with `borderStroke(...)`, drawn along its shape; the outlined kind draws it instead of its default outline and the elevated kind ignores it. Not `style { border(...) }`, which wraps the whole tile box. Defaults to none.
 * @param enabled `false` turns the click of a card that declares `onClick` or `onLongPress` off and applies the disabled colors and elevation; no effect on a card with no event. Defaults to `null`, which is `true`.
 * @param tiles Child tiles stacked vertically inside the card.
 */
fun TileSchemaBuilderScope.Card(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    kind: CardTileSchema.Kind = defaultCard(),
    shape: ShapeSchema? = null,
    colors: CardColorsSchema? = null,
    elevation: CardElevationSchema? = null,
    border: BorderStrokeSchema? = null,
    enabled: Boolean? = null,
    tiles: TileSchemaBuilderScope.() -> Unit,
) {
    addBuilder(
        CardTileSchemaBuilder(
            id = id,
            tiles = tiles,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            kind = kind,
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border,
            enabled = enabled
        )
    )
}

/** Default card variant — flat, no shadow or border. */
fun defaultCard() = CardTileSchema.Kind.DEFAULT

/** Elevated card variant — shadowed surface-colored background. */
fun elevatedCard() = CardTileSchema.Kind.ELEVATED

/** Outlined card variant — flat with an outline border. */
fun outlinedCard() = CardTileSchema.Kind.OUTLINED

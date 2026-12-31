package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class SurfaceTileSchemaBuilder(
    private val id: String,
    private val tiles: TileSchemaBuilderScope.() -> Unit,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val shape: ShapeSchema?,
    private val color: ColorSchema?,
    private val contentColor: ColorSchema?,
    private val tonalElevation: ElevationSchema?,
    private val shadowElevation: ElevationSchema?,
    private val border: BorderStrokeSchema?,
    private val enabled: Boolean?,
    private val selected: Boolean?,
    private val checked: Boolean?
) : TileSchemaBuilder<SurfaceTileSchema>() {

    override fun build() = SurfaceTileSchema(
        id = id,
        tiles = TileSchemaBuilderScope().apply(tiles).build(),
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        shape = shape,
        color = color,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        border = border,
        enabled = enabled,
        selected = selected,
        checked = checked
    )
}

/**
 * Renders a Material 3 surface hosting [tiles] stacked like in a `Box`: a container with a shape, a color, a
 * content color, an elevation and a border. Use it instead of a `Box` plus `style` when children that use the
 * ambient content color (text and icons with no color of their own) must follow the surface color, or when the
 * surface must be tinted by a tonal elevation; use a `Card` for the card look in a column.
 *
 * The surface is plain with no `onClick` event and neither [selected] nor [checked]; clickable with an `onClick`
 * event; selectable with [selected]; toggleable with [checked], which wins over [selected]. Only `onClick`,
 * `onCheck`, `onUncheck` and `onCheckChanged` are dispatched, each by the modes that have it.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (`onClick`, `onCheck`, `onUncheck`, `onCheckChanged`).
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param shape Shape of the surface, any shape schema (`roundedCornerShape(...)`, `cutCornerShape(...)`, `themeShape(...)`, ...). Defaults to `null`, which is a rectangle.
 * @param color Color of the surface. Defaults to `null`, which is the `surface` color of the theme.
 * @param contentColor Color children that use the ambient content color draw with. Defaults to `null`, which is the color that contrasts with [color].
 * @param tonalElevation Elevation that tints [color], built with `elevation(...)`. Defaults to `null`, which is none.
 * @param shadowElevation Elevation of the shadow drawn along [shape], built with `elevation(...)`. Defaults to `null`, which is none.
 * @param border The surface's own border built with `borderStroke(...)`, drawn along its shape. Not `style { border(...) }`, which wraps the whole tile box. Defaults to none.
 * @param enabled `false` turns off the reaction of a clickable, selectable or toggleable surface; no effect on a plain one. Defaults to `null`, which is `true`.
 * @param selected Makes the surface selectable and sets its selected state. Defaults to `null`, which is not selectable.
 * @param checked Makes the surface toggleable and sets its checked state; wins over [selected]. A data read gets it from the tile. Defaults to `null`, which is not toggleable and exposes nothing.
 * @param tiles Child tiles stacked inside the surface.
 */
fun TileSchemaBuilderScope.Surface(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    shape: ShapeSchema? = null,
    color: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    tonalElevation: ElevationSchema? = null,
    shadowElevation: ElevationSchema? = null,
    border: BorderStrokeSchema? = null,
    enabled: Boolean? = null,
    selected: Boolean? = null,
    checked: Boolean? = null,
    tiles: TileSchemaBuilderScope.() -> Unit,
) {
    addBuilder(
        SurfaceTileSchemaBuilder(
            id = id,
            tiles = tiles,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            shape = shape,
            color = color,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            shadowElevation = shadowElevation,
            border = border,
            enabled = enabled,
            selected = selected,
            checked = checked
        )
    )
}

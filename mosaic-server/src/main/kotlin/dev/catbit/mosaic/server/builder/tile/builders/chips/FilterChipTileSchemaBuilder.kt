package dev.catbit.mosaic.server.builder.tile.builders.chips

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.FilterChipTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class FilterChipTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val text: String,
    private val selected: Boolean,
    private val leadingIcon: IconSchema?,
    private val trailingIcon: IconSchema?,
    private val enabled: Boolean,
    private val variant: FilterChipTileSchema.Variant,
    private val shape: ShapeSchema?,
    private val colors: FilterChipColorsSchema?,
    private val elevation: SelectableChipElevationSchema?,
    private val border: BorderStrokeSchema?,
    private val horizontalArrangement: ArrangementSchema.Horizontal?,
    private val contentPadding: PaddingSchema?
) : TileSchemaBuilder<FilterChipTileSchema>() {

    override fun build() = FilterChipTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        text = text,
        selected = selected,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        enabled = enabled,
        variant = variant,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        horizontalArrangement = horizontalArrangement,
        contentPadding = contentPadding
    )
}

/**
 * Renders a Material 3 filter chip with a toggleable [selected] state, [text] as its label and
 * optional [leadingIcon] / [trailingIcon]. [variant] picks the visual style — default (outlined)
 * or elevated. Tapping the chip flips [selected] locally on the client (no round trip needed for
 * the new value to take effect), then dispatches `onCheck` (when it becomes selected) or
 * `onUncheck` (when it becomes unselected), always followed by `onCheckChanged`. The current
 * [selected] value can be read from this tile by its [id] via `GetData`.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (`onCheck`, `onUncheck`, `onCheckChanged`).
 * @param style Layout/appearance modifiers (size, padding, background, etc). Defaults to wrapping its content.
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param text Label displayed on the chip.
 * @param selected Whether the chip starts selected. Defaults to false.
 * @param leadingIcon Optional icon rendered before the text. Defaults to none.
 * @param trailingIcon Optional icon rendered after the text. Defaults to none.
 * @param enabled Whether the chip is interactive. Defaults to true.
 * @param variant Visual style of the chip — [defaultFilterChip] (outlined) or [elevatedFilterChip]. Defaults to default.
 * @param shape Shape of the chip's container, any shape schema (`cutCornerShape(...)`, `themeShape(...)`, ...). Defaults to `null`, which keeps the default shape of the chip.
 * @param colors Color overrides built with `filterChipColors(...)`; each color left out keeps the default of the selected variant. Defaults to none.
 * @param elevation Elevation overrides built with `selectableChipElevation(...)`; each state left out keeps the default of the selected variant. `draggedElevation` has no visible effect: nothing puts a chip in that state. Defaults to none.
 * @param border The chip's own border built with `borderStroke(...)`, drawn along its shape. Defaults to the chip's own default border (an outline on the default variant while unselected, none while selected nor on the elevated one). Not `style { border(...) }`, which wraps the whole tile box.
 * @param horizontalArrangement How the icons and the label are laid out, built with the `arrangeHorizontally...` helpers. Defaults to the chip's own arrangement.
 * @param contentPadding Padding between the chip's container edge and its content, built with `paddingValues(...)`; not `style { padding(...) }`, which sits outside the container. The label keeps 8dp of its own on each side besides it. Defaults to the chip's own.
 */
fun TileSchemaBuilderScope.FilterChip(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {
        size(
            width = wrapHorizontally(),
            height = wrapVertically()
        )
    },
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    text: String,
    selected: Boolean = false,
    leadingIcon: IconSchema? = null,
    trailingIcon: IconSchema? = null,
    enabled: Boolean = true,
    variant: FilterChipTileSchema.Variant = defaultFilterChip(),
    shape: ShapeSchema? = null,
    colors: FilterChipColorsSchema? = null,
    elevation: SelectableChipElevationSchema? = null,
    border: BorderStrokeSchema? = null,
    horizontalArrangement: ArrangementSchema.Horizontal? = null,
    contentPadding: PaddingSchema? = null
) {
    addBuilder(
        FilterChipTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            text = text,
            selected = selected,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            enabled = enabled,
            variant = variant,
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border,
            horizontalArrangement = horizontalArrangement,
            contentPadding = contentPadding
        )
    )
}

/** Default filter chip variant — outlined. */
fun defaultFilterChip() = FilterChipTileSchema.Variant.DEFAULT

/** Elevated filter chip variant — shadowed surface-colored background. */
fun elevatedFilterChip() = FilterChipTileSchema.Variant.ELEVATED

package dev.catbit.mosaic.server.builder.tile.builders.chips

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.AssistChipTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class AssistChipTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val text: String,
    private val leadingIcon: IconSchema?,
    private val trailingIcon: IconSchema?,
    private val enabled: Boolean,
    private val variant: AssistChipTileSchema.Variant,
    private val shape: ShapeSchema?,
    private val colors: ChipColorsSchema?,
    private val elevation: ChipElevationSchema?,
    private val border: BorderStrokeSchema?,
    private val horizontalArrangement: ArrangementSchema.Horizontal?,
    private val contentPadding: PaddingSchema?
) : TileSchemaBuilder<AssistChipTileSchema>() {

    override fun build() = AssistChipTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        text = text,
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
 * Renders a Material 3 assist chip displaying [text] as its label, with optional [leadingIcon]
 * and [trailingIcon]. [variant] picks the visual style — default (outlined) or elevated. The
 * chip is stateless (no selected state) and both icons are purely decorative — tapping either
 * fires the same chip-level `onClick`. Dispatches `onClick` when tapped.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (e.g. `onClick`).
 * @param style Layout/appearance modifiers (size, padding, background, etc). Defaults to wrapping its content.
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param text Label displayed on the chip.
 * @param leadingIcon Optional icon rendered before the text. Defaults to none.
 * @param trailingIcon Optional icon rendered after the text. Defaults to none.
 * @param enabled Whether the chip is interactive. Defaults to true.
 * @param variant Visual style of the chip — [defaultAssistChip] (outlined) or [elevatedAssistChip]. Defaults to default.
 * @param shape Shape of the chip's container, any shape schema (`cutCornerShape(...)`, `themeShape(...)`, ...). Defaults to `null`, which keeps the default shape of the chip.
 * @param colors Color overrides built with `chipColors(...)`; each color left out keeps the default of the selected variant. Defaults to none.
 * @param elevation Elevation overrides built with `chipElevation(...)`; each state left out keeps the default of the selected variant. `draggedElevation` has no visible effect: nothing puts a chip in that state. Defaults to none.
 * @param border The chip's own border built with `borderStroke(...)`, drawn along its shape. Defaults to the chip's own default border (an outline on the default variant, none on the elevated one). Not `style { border(...) }`, which wraps the whole tile box.
 * @param horizontalArrangement How the icons and the label are laid out, built with the `arrangeHorizontally...` helpers. Defaults to the chip's own arrangement.
 * @param contentPadding Padding between the chip's container edge and its content, built with `paddingValues(...)`; not `style { padding(...) }`, which sits outside the container. The label keeps 8dp of its own on each side besides it. Defaults to the chip's own.
 */
fun TileSchemaBuilderScope.AssistChip(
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
    leadingIcon: IconSchema? = null,
    trailingIcon: IconSchema? = null,
    enabled: Boolean = true,
    variant: AssistChipTileSchema.Variant = defaultAssistChip(),
    shape: ShapeSchema? = null,
    colors: ChipColorsSchema? = null,
    elevation: ChipElevationSchema? = null,
    border: BorderStrokeSchema? = null,
    horizontalArrangement: ArrangementSchema.Horizontal? = null,
    contentPadding: PaddingSchema? = null
) {
    addBuilder(
        AssistChipTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            text = text,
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

/** Default assist chip variant — outlined. */
fun defaultAssistChip() = AssistChipTileSchema.Variant.DEFAULT

/** Elevated assist chip variant — shadowed surface-colored background. */
fun elevatedAssistChip() = AssistChipTileSchema.Variant.ELEVATED

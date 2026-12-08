package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SegmentedButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SingleChoiceSegmentedButtonRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SegmentedButtonItemSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.GenericBuilder
import dev.catbit.mosaic.server.builder.GenericBuilderScope
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class SingleChoiceSegmentedButtonRowTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val items: SegmentedButtonItemSchemaBuilderScope.() -> Unit,
    private val selectedItemId: String?,
    private val space: Int?
) : TileSchemaBuilder<SingleChoiceSegmentedButtonRowTileSchema>() {

    override fun build() = SingleChoiceSegmentedButtonRowTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        items = SegmentedButtonItemSchemaBuilderScope().apply(items).build(),
        selectedItemId = selectedItemId,
        space = space
    )
}

/**
 * Declares a `SingleChoiceSegmentedButtonRow` tile: Material 3 segmented buttons joined in a row.
 *
 * @param selectedItemId Id of the selected segment. Defaults to none selected.
 * @param space Overlap between neighbouring borders in dp. Defaults to `null`, the Compose default.
 * @param items Declares the segments with `item`; each gets the shape of its position.
 */
fun TileSchemaBuilderScope.SingleChoiceSegmentedButtonRow(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    selectedItemId: String? = null,
    space: Int? = null,
    items: SegmentedButtonItemSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        SingleChoiceSegmentedButtonRowTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            items = items,
            selectedItemId = selectedItemId,
            space = space
        )
    )
}

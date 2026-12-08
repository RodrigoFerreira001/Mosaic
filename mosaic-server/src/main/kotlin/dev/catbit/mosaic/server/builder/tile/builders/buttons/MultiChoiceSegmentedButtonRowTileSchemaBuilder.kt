package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SegmentedButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.MultiChoiceSegmentedButtonRowTileSchema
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

internal class MultiChoiceSegmentedButtonRowTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val items: SegmentedButtonItemSchemaBuilderScope.() -> Unit,
    private val checkedItemIds: List<String>?,
    private val space: Int?
) : TileSchemaBuilder<MultiChoiceSegmentedButtonRowTileSchema>() {

    override fun build() = MultiChoiceSegmentedButtonRowTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        items = SegmentedButtonItemSchemaBuilderScope().apply(items).build(),
        checkedItemIds = checkedItemIds?.toImmutableList(),
        space = space
    )
}

/**
 * Declares a `MultiChoiceSegmentedButtonRow` tile: Material 3 segmented buttons joined in a row.
 *
 * @param checkedItemIds Ids of the checked segments. Defaults to none checked.
 * @param space Overlap between neighbouring borders in dp. Defaults to `null`, the Compose default.
 * @param items Declares the segments with `item`; each gets the shape of its position.
 */
fun TileSchemaBuilderScope.MultiChoiceSegmentedButtonRow(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    checkedItemIds: List<String>? = null,
    space: Int? = null,
    items: SegmentedButtonItemSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        MultiChoiceSegmentedButtonRowTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            items = items,
            checkedItemIds = checkedItemIds,
            space = space
        )
    )
}

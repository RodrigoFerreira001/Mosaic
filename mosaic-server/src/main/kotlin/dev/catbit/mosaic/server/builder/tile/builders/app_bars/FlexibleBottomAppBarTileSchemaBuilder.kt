package dev.catbit.mosaic.server.builder.tile.builders.app_bars

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.FlexibleBottomAppBarTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class FlexibleBottomAppBarTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val content: TileSchemaBuilderScope.() -> Unit,
    private val containerColor: ColorSchema?,
    private val contentColor: ColorSchema?,
    private val contentPadding: PaddingSchema?,
    private val horizontalArrangement: ArrangementSchema.Horizontal?,
    private val expandedHeight: Int?,
    private val containerInsets: WindowInsetsSchema?
) : TileSchemaBuilder<FlexibleBottomAppBarTileSchema>() {

    override fun build() = FlexibleBottomAppBarTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        content = TileSchemaBuilderScope().apply(content).build(),
        containerColor = containerColor,
        contentColor = contentColor,
        contentPadding = contentPadding,
        horizontalArrangement = horizontalArrangement,
        expandedHeight = expandedHeight,
        containerInsets = containerInsets
    )
}

/**
 * Declares a `FlexibleBottomAppBar` tile: a Material 3 (expressive, experimental) bottom bar whose content is laid
 * out freely in a row. The bar dispatches no triggers; wire events on the content tiles.
 *
 * @param containerColor Color of the bar. Defaults to the Compose default.
 * @param contentColor Color of the bar content. Defaults to the color that contrasts with the container.
 * @param contentPadding Padding around the content. Defaults to the Compose default.
 * @param horizontalArrangement Placement of the content tiles along the row. Defaults to the Compose default.
 * @param expandedHeight Height of the bar in dp. Defaults to the Compose default.
 * @param containerInsets The bar's own window insets. Defaults to the Compose default.
 * @param content Declares the tiles laid out in the bar.
 */
fun TileSchemaBuilderScope.FlexibleBottomAppBar(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    contentPadding: PaddingSchema? = null,
    horizontalArrangement: ArrangementSchema.Horizontal? = null,
    expandedHeight: Int? = null,
    containerInsets: WindowInsetsSchema? = null,
    content: TileSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        FlexibleBottomAppBarTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            content = content,
            containerColor = containerColor,
            contentColor = contentColor,
            contentPadding = contentPadding,
            horizontalArrangement = horizontalArrangement,
            expandedHeight = expandedHeight,
            containerInsets = containerInsets
        )
    )
}

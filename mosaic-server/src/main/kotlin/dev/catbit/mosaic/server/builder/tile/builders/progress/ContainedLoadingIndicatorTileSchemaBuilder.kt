package dev.catbit.mosaic.server.builder.tile.builders.progress

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.ContainedLoadingIndicatorTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class ContainedLoadingIndicatorTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val progress: Float?,
    private val containerColor: ColorSchema?,
    private val indicatorColor: ColorSchema?,
    private val containerShape: ShapeSchema?
) : TileSchemaBuilder<ContainedLoadingIndicatorTileSchema>() {

    override fun build() = ContainedLoadingIndicatorTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        progress = progress,
        containerColor = containerColor,
        indicatorColor = indicatorColor,
        containerShape = containerShape
    )
}

/**
 * Declares a `ContainedLoadingIndicator` tile: the expressive loading indicator on a container.
 *
 * @param progress Fraction from `0f` to `1f` for the determinate form. Defaults to `null`, which is indeterminate.
 * @param containerColor Container color. Defaults to the Compose default.
 * @param indicatorColor Indicator color. Defaults to the Compose default.
 * @param containerShape Container shape. Defaults to the Compose default.
 */
fun TileSchemaBuilderScope.ContainedLoadingIndicator(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    progress: Float? = null,
    containerColor: ColorSchema? = null,
    indicatorColor: ColorSchema? = null,
    containerShape: ShapeSchema? = null
) {
    addBuilder(
        ContainedLoadingIndicatorTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            progress = progress,
            containerColor = containerColor,
            indicatorColor = indicatorColor,
            containerShape = containerShape
        )
    )
}

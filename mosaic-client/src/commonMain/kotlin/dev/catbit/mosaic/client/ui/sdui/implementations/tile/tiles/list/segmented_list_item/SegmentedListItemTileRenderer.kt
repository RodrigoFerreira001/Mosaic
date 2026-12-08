package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.segmented_list_item

import androidx.compose.runtime.Composable
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.RenderListItemFamily
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema

object SegmentedListItemTileRenderer : TileRenderer<SegmentedListItemTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: SegmentedListItemTileSchema
    ) {
        with(tileSchema) {
            RenderListItemFamily(
                segmented = true,
                isVisible = isVisible(),
                events = events,
                style = style,
                headline = headline,
                overline = overline,
                supporting = supporting,
                leading = leading,
                trailing = trailing,
                colors = colors,
                tonalElevation = null,
                shadowElevation = null,
                elevation = elevation,
                shapes = shapes,
                enabled = enabled,
                selected = selected,
                checked = checked,
                verticalAlignment = verticalAlignment,
                contentPadding = contentPadding,
                onLongClickLabel = onLongClickLabel
            )
        }
    }
}

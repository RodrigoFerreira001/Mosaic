package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.list_item

import androidx.compose.runtime.Composable
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.RenderListItemFamily
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.ListItemTileSchema

object ListItemTileRenderer : TileRenderer<ListItemTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: ListItemTileSchema
    ) {
        with(tileSchema) {
            RenderListItemFamily(
                segmented = false,
                isVisible = isVisible(),
                events = events,
                style = style,
                headline = headline,
                overline = overline,
                supporting = supporting,
                leading = leading,
                trailing = trailing,
                colors = colors,
                tonalElevation = tonalElevation,
                shadowElevation = shadowElevation,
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

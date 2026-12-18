package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.divider.vertical_divider

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.VerticalDividerTileSchema

object VerticalDividerTileRenderer : TileRenderer<VerticalDividerTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: VerticalDividerTileSchema
    ) {
        with(tileSchema) {
            VerticalDivider(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                thickness = thickness?.dp ?: DividerDefaults.Thickness,
                color = color?.toComposeColor() ?: DividerDefaults.color
            )
        }
    }
}

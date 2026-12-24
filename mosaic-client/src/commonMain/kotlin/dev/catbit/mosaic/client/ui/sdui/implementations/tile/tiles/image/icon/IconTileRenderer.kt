package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.material3.BadgedBox
import androidx.compose.foundation.layout.visible
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema

object IconTileRenderer : TileRenderer<IconTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: IconTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(
                    style = style,
                    onClick = onClick(events),
                    onLongClick = onLongPress(events)
                )

            val badgeTile = badge

            if (badgeTile != null) {
                BadgedBox(
                    modifier = modifier,
                    badge = { ProvideParentScope { RenderChild(badgeTile) } }
                ) {
                    Icon(
                        schema = icon,
                        contentDescription = contentDescription
                    )
                }
            } else {
                Icon(
                    modifier = modifier,
                    schema = icon,
                    contentDescription = contentDescription
                )
            }
        }
    }
}

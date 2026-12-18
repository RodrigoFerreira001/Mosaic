package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.badges.badge

import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toComposeColor
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.BadgeDefaults
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.Badge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.badges.BadgeTileSchema

object BadgeTileRenderer : TileRenderer<BadgeTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: BadgeTileSchema,
    ) {
        with(tileSchema) {
            val container = containerColor?.toComposeColor() ?: BadgeDefaults.containerColor

            Badge(
                containerColor = container,
                contentColor = contentColor?.toComposeColor() ?: contentColorFor(container),
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(
                        style = style,
                        onClick = onClick(events),
                        onLongClick = onLongPress(events)
                    ),
                content = content?.let { text -> { Text(text) } }
            )
        }
    }
}

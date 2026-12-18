package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.visible
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.extensions.toAlignment
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalRowScope
import androidx.compose.runtime.CompositionLocalProvider

object BoxTileRenderer : TileRenderer<BoxTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: BoxTileSchema,
    ) {

        OnDisplayEffect()

        with(tileSchema) {
            Box(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(
                        style = style,
                        onClick = onClick(events),
                        onLongClick = onLongPress(events)
                    ),
                contentAlignment = alignment.toAlignment()
            ) {
                CompositionLocalProvider(
                    LocalBoxScope provides this,
                    LocalColumnScope provides null,
                    LocalRowScope provides null
                ) {
                    RenderChildren(tiles)
                }
            }
        }
    }
}

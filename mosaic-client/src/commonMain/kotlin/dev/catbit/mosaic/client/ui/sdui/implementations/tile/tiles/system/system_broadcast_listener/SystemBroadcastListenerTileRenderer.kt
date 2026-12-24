package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.system.system_broadcast_listener

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.visible
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.observeSystemBroadcastChannel
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.system.SystemBroadcastListenerTileSchema

object SystemBroadcastListenerTileRenderer : TileRenderer<SystemBroadcastListenerTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: SystemBroadcastListenerTileSchema
    ) {
        with(tileSchema) {

            observeSystemBroadcastChannel(tileSchema) { data ->
                triggerEvent(
                    trigger = EventTriggers.onSystemBroadcast(data.broadcastId),
                    data = data.data
                )
            }

            Box(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
            ) {
                ProvideParentScope(boxScope = this) {
                    RenderChildren(tiles)
                }
            }
        }
    }
}

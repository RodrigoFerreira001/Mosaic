package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pull_to_refresh

import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toAlignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPullEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import androidx.compose.runtime.CompositionLocalProvider

object PullToRefreshTileRenderer : TileRenderer<PullToRefreshTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: PullToRefreshTileSchema,
    ) {

        OnDisplayEffect()

        with(tileSchema) {
            val pullState = rememberPullToRefreshState()
            PullToRefreshBox(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                isRefreshing = isRefreshing,
                contentAlignment = contentAlignment?.toAlignment() ?: Alignment.TopStart,
                enabled = enabled ?: true,
                threshold = threshold?.dp ?: PullToRefreshDefaults.PositionalThreshold,
                indicator = indicator?.let { slot ->
                    {
                        Box(Modifier.align(Alignment.TopCenter)) {
                            if (isRefreshing) RenderChild(slot)
                        }
                    }
                } ?: {
                    PullToRefreshDefaults.Indicator(
                        modifier = Modifier.align(Alignment.TopCenter),
                        isRefreshing = isRefreshing,
                        state = pullState
                    )
                },
                state = pullState,
                onRefresh = {
                    dispatchEvent(PullToRefreshTileEvents.OnRefreshStart)
                    triggerEvent(EventTriggers.onPull())
                }
            ) {
                CompositionLocalProvider(LocalBoxScope provides this) {
                    RenderChildren(tiles)
                }
            }
        }
    }
}

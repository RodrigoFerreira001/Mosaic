package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.vertical_pager

import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pager.PageCommands
import androidx.compose.runtime.remember
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toAlignment
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.observeScrollCommands
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger.Direction
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.VerticalPagerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema.PageSizeSchema
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pager.PagerTileScreenTilesBroadcastData
import kotlinx.coroutines.flow.drop

object VerticalPagerTileRenderer : TileRenderer<VerticalPagerTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(tileSchema: VerticalPagerTileSchema) {

        OnDisplayEffect()

        with(tileSchema) {
            val pagerState = rememberPagerState(pageCount = { tiles.size })

            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.currentPage }
                    .drop(1)
                    .collect { page ->
                        triggerEvent(EventTriggers.onPageChanged(Direction.Any), data = page)
                        if (page == 0) triggerEvent(EventTriggers.onPageChanged(Direction.Start), data = page)
                        if (page == pagerState.pageCount - 1) triggerEvent(EventTriggers.onPageChanged(Direction.End), data = page)
                        triggerEvent(EventTriggers.onPageChanged(Direction.Index(page)), data = page)
                    }
            }

            val pageCommands = remember { PageCommands() }

            observeScrollCommands<PagerTileScreenTilesBroadcastData> { data ->
                pageCommands.run(data, pagerState.currentPage, pagerState.pageCount - 1) { page ->
                    if (data.smoothly) pagerState.animateScrollToPage(page) else pagerState.scrollToPage(page)
                }
            }

            VerticalPager(
                state = pagerState,
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style = style, onLongClick = onLongPress(events)),
                pageSize = pageSize.toPageSize(),
                pageSpacing = pageSpacing.dp,
                contentPadding = PaddingValues(vertical = contentPadding.dp),
                beyondViewportPageCount = beyondViewportPageCount,
                horizontalAlignment = horizontalAlignment?.toAlignment() ?: Alignment.CenterHorizontally,
                userScrollEnabled = userScrollEnabled ?: true,
                reverseLayout = reverseLayout ?: false
            ) { page ->
                ProvideParentScope { RenderChild(tiles[page]) }
            }
        }
    }

    private fun PageSizeSchema.toPageSize(): PageSize = when (this) {
        PageSizeSchema.Fill -> PageSize.Fill
        is PageSizeSchema.Fixed -> PageSize.Fixed(value.dp)
    }
}

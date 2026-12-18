package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.column

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.ObserveScrollDirection
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.extensions.filteredBy
import dev.catbit.mosaic.client.extensions.observeScreenTileBroadcastChannel
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.extensions.toAlignment
import dev.catbit.mosaic.client.extensions.toArrangement
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.modifiers.thenIf
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalLazyItemScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnScrolledEventTrigger.ScrollDirection
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope

object ColumnTileRenderer : TileRenderer<ColumnTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: ColumnTileSchema
    ) {

        OnDisplayEffect()

        with(tileSchema) {
            val scrollState = rememberScrollState()

            observeScreenTileBroadcastChannel<ColumnTileScreenTilesBroadcastData> { data ->
                when (data) {
                    is ColumnTileScreenTilesBroadcastData.ScrollToTop -> if (data.smoothly)
                        scrollState.animateScrollTo(0)
                    else scrollState.scrollTo(0)

                    is ColumnTileScreenTilesBroadcastData.ScrollTo -> if (data.smoothly)
                        scrollState.animateScrollTo(data.index)
                    else scrollState.scrollTo(data.index)

                    is ColumnTileScreenTilesBroadcastData.ScrollToBottom -> if (data.smoothly)
                        scrollState.animateScrollTo(scrollState.maxValue)
                    else scrollState.scrollTo(scrollState.maxValue)
                }
            }

            scrollState.ObserveScrollDirection(
                onScrollForward = { triggerEvent(EventTriggers.onScrolled(ScrollDirection.Bottom)) },
                onScrollBackward = { triggerEvent(EventTriggers.onScrolled(ScrollDirection.Top)) }
            )

            val displayedTiles = tiles.filteredBy(filterChildrenByTerm)

            Column(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(
                        style = style,
                        onClick = onClick(events),
                        onLongClick = onLongPress(events)
                    )
                    .thenIf(scrollable) {
                        verticalScroll(scrollState)
                    },
                verticalArrangement = arrangement.toArrangement(),
                horizontalAlignment = alignment.toAlignment(),
            ) {
                CompositionLocalProvider(
                    LocalColumnScope provides this,
                    LocalLazyItemScope provides null,
                    LocalBoxScope provides null
                ) {
                    RenderChildren(displayedTiles)
                }
            }
        }
    }
}

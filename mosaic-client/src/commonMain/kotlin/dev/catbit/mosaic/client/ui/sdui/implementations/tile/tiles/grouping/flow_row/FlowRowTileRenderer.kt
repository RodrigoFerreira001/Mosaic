package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.flow_row

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toAlignment
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.FlowRowOverflow
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.visible
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.extensions.filteredBy
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.extensions.toArrangement
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalFlowRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalLazyItemScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlowRowTileSchema
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope

object FlowRowTileRenderer : TileRenderer<FlowRowTileSchema> {

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    override fun TileRenderingScope.Render(tileSchema: FlowRowTileSchema) {

        OnDisplayEffect()

        with(tileSchema) {

            val displayedTiles = tiles.filteredBy(filterChildrenByTerm)

            FlowRow(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(
                        style = style,
                        onClick = onClick(events),
                        onLongClick = onLongPress(events)
                    ),
                horizontalArrangement = horizontalArrangement.toArrangement(),
                verticalArrangement = verticalArrangement.toArrangement(),
                itemVerticalAlignment = itemVerticalAlignment?.toAlignment() ?: Alignment.Top,
                maxItemsInEachRow = maxItemsInEachRow,
                maxLines = maxLines ?: Int.MAX_VALUE,
                overflow = when (overflow) {
                    FlowRowTileSchema.FlowOverflowSchema.Visible -> FlowRowOverflow.Visible
                    FlowRowTileSchema.FlowOverflowSchema.Clip, null -> FlowRowOverflow.Clip
                }
            ) {
                CompositionLocalProvider(
                    LocalFlowRowScope provides this,
                    LocalRowScope provides null,
                    LocalLazyItemScope provides null,
                    LocalBoxScope provides null,
                ) {
                    RenderChildren(displayedTiles)
                }
            }
        }
    }
}

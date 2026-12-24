package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_horizontal_staggered_grid

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.lazy.staggeredgrid.LazyHorizontalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.extensions.filteredBy
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.style.GridCellsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalStaggeredGridTileSchema

object LazyHorizontalStaggeredGridTileRenderer : TileRenderer<LazyHorizontalStaggeredGridTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: LazyHorizontalStaggeredGridTileSchema
    ) {

        OnDisplayEffect()

        with(tileSchema) {
            val displayedTiles = tiles.filteredBy(filterChildrenByTerm)

            LazyHorizontalStaggeredGrid(
                rows = rows.toCells(),
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(
                        style = style,
                        onClick = onClick(events),
                        onLongClick = onLongPress(events)
                    ),
                state = rememberLazyStaggeredGridState(),
                contentPadding = contentPadding?.toPaddingValues() ?: PaddingValues(0.dp),
                reverseLayout = reverseLayout ?: false,
                horizontalItemSpacing = (horizontalSpacing ?: 0).dp,
                verticalArrangement = Arrangement.spacedBy((verticalSpacing ?: 0).dp),
                userScrollEnabled = userScrollEnabled ?: true
            ) {
                items(displayedTiles, key = { it.id }) { tileSchema ->
                    ProvideParentScope { RenderChild(tileSchema) }
                }
            }
        }
    }

    private fun GridCellsSchema.toCells(): StaggeredGridCells = when (this) {
        is GridCellsSchema.Fixed -> StaggeredGridCells.Fixed(count)
        is GridCellsSchema.Adaptive -> StaggeredGridCells.Adaptive(minSize.dp)
        is GridCellsSchema.FixedSize -> StaggeredGridCells.FixedSize(size.dp)
    }
}

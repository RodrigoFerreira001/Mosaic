package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_horizontal_grid

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalGridTileSchema

object LazyHorizontalGridTileRenderer : TileRenderer<LazyHorizontalGridTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: LazyHorizontalGridTileSchema
    ) {

        OnDisplayEffect()

        with(tileSchema) {
            val displayedTiles = tiles.filteredBy(filterChildrenByTerm)

            LazyHorizontalGrid(
                rows = rows.toCells(),
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(
                        style = style,
                        onClick = onClick(events),
                        onLongClick = onLongPress(events)
                    ),
                state = rememberLazyGridState(),
                contentPadding = contentPadding?.toPaddingValues() ?: PaddingValues(0.dp),
                reverseLayout = reverseLayout ?: false,
                verticalArrangement = Arrangement.spacedBy((verticalSpacing ?: 0).dp),
                horizontalArrangement = Arrangement.spacedBy(
                    (horizontalSpacing ?: 0).dp,
                    if (reverseLayout == true) Alignment.End else Alignment.Start
                ),
                userScrollEnabled = userScrollEnabled ?: true
            ) {
                items(displayedTiles, key = { it.id }) { tileSchema ->
                    ProvideParentScope { RenderChild(tileSchema) }
                }
            }
        }
    }

    private fun GridCellsSchema.toCells(): GridCells = when (this) {
        is GridCellsSchema.Fixed -> GridCells.Fixed(count)
        is GridCellsSchema.Adaptive -> GridCells.Adaptive(minSize.dp)
        is GridCellsSchema.FixedSize -> GridCells.FixedSize(size.dp)
    }
}

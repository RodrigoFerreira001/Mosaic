package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun TileRenderingScope.RenderChildrenInColumn(columnScope: ColumnScope, tiles: ImmutableList<TileSchema>) {
    ProvideParentScope(columnScope = columnScope) {
        RenderChildren(tiles)
    }
}

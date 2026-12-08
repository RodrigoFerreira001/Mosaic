package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalFlowRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalLazyItemScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun TileRenderingScope.RenderChildrenInColumn(columnScope: ColumnScope, tiles: ImmutableList<TileSchema>) {
    CompositionLocalProvider(
        LocalColumnScope provides columnScope,
        LocalBoxScope provides null,
        LocalRowScope provides null,
        LocalFlowRowScope provides null,
        LocalLazyItemScope provides null
    ) {
        RenderChildren(tiles)
    }
}

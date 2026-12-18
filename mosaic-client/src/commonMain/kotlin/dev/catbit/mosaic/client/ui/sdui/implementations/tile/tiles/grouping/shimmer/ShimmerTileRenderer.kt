package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.shimmer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.visible
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.valentinilk.shimmer.shimmer
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ShimmerTileSchema
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import androidx.compose.runtime.CompositionLocalProvider

object ShimmerTileRenderer : TileRenderer<ShimmerTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: ShimmerTileSchema,
    ) {

        OnDisplayEffect()

        with(tileSchema) {
            Box(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
                    .shimmer()
            ) {
                CompositionLocalProvider(LocalBoxScope provides this) {
                    RenderChildren(tiles)
                }
            }
        }
    }
}

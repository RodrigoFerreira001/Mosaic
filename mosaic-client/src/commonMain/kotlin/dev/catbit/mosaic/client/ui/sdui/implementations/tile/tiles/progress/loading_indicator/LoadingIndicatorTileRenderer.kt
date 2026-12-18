package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.loading_indicator

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LoadingIndicatorTileSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object LoadingIndicatorTileRenderer : TileRenderer<LoadingIndicatorTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: LoadingIndicatorTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)
            val indicatorColor = color?.toComposeColor() ?: LoadingIndicatorDefaults.indicatorColor

            progress?.let {
                LoadingIndicator(
                    progress = { it },
                    modifier = modifier,
                    color = indicatorColor
                )
            } ?: LoadingIndicator(
                modifier = modifier,
                color = indicatorColor
            )
        }
    }
}

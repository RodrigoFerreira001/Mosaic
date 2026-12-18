package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.contained_loading_indicator

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.ContainedLoadingIndicatorTileSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object ContainedLoadingIndicatorTileRenderer : TileRenderer<ContainedLoadingIndicatorTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: ContainedLoadingIndicatorTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)
            val container = containerColor?.toComposeColor() ?: LoadingIndicatorDefaults.containedContainerColor
            val indicator = indicatorColor?.toComposeColor() ?: LoadingIndicatorDefaults.containedIndicatorColor
            val shape = containerShape?.toComposeShape() ?: LoadingIndicatorDefaults.containerShape

            progress?.let {
                ContainedLoadingIndicator(
                    progress = { it },
                    modifier = modifier,
                    containerColor = container,
                    indicatorColor = indicator,
                    containerShape = shape
                )
            } ?: ContainedLoadingIndicator(
                modifier = modifier,
                containerColor = container,
                indicatorColor = indicator,
                containerShape = shape
            )
        }
    }
}

package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.linear_progress

import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toStrokeCap
import dev.catbit.mosaic.client.extensions.toComposeColor
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearProgressIndicatorTileSchema

object LinearProgressIndicatorTileRenderer : TileRenderer<LinearProgressIndicatorTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: LinearProgressIndicatorTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val indicatorColor = color?.toComposeColor() ?: ProgressIndicatorDefaults.linearColor
            val track = trackColor?.toComposeColor() ?: ProgressIndicatorDefaults.linearTrackColor
            val cap = strokeCap?.toStrokeCap() ?: ProgressIndicatorDefaults.LinearStrokeCap

            progress?.let {
                LinearProgressIndicator(
                    modifier = modifier,
                    progress = { it },
                    color = indicatorColor,
                    trackColor = track,
                    strokeCap = cap
                )
            } ?: run {
                LinearProgressIndicator(
                    modifier = modifier,
                    color = indicatorColor,
                    trackColor = track,
                    strokeCap = cap
                )
            }
        }
    }
}

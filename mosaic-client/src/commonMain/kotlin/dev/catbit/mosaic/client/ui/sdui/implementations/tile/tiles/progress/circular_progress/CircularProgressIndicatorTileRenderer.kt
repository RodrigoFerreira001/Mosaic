package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.circular_progress

import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toStrokeCap
import dev.catbit.mosaic.client.extensions.toComposeColor
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularProgressIndicatorTileSchema

object CircularProgressIndicatorTileRenderer : TileRenderer<CircularProgressIndicatorTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: CircularProgressIndicatorTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val indicatorColor = color?.toComposeColor() ?: ProgressIndicatorDefaults.circularColor
            val width = strokeWidth?.dp ?: ProgressIndicatorDefaults.CircularStrokeWidth

            progress?.let {
                CircularProgressIndicator(
                    modifier = modifier,
                    progress = { it },
                    color = indicatorColor,
                    strokeWidth = width,
                    trackColor = trackColor?.toComposeColor() ?: ProgressIndicatorDefaults.circularDeterminateTrackColor,
                    strokeCap = strokeCap?.toStrokeCap() ?: ProgressIndicatorDefaults.CircularDeterminateStrokeCap
                )
            } ?: run {
                CircularProgressIndicator(
                    modifier = modifier,
                    color = indicatorColor,
                    strokeWidth = width,
                    trackColor = trackColor?.toComposeColor() ?: ProgressIndicatorDefaults.circularIndeterminateTrackColor,
                    strokeCap = strokeCap?.toStrokeCap() ?: ProgressIndicatorDefaults.CircularIndeterminateStrokeCap
                )
            }
        }
    }
}

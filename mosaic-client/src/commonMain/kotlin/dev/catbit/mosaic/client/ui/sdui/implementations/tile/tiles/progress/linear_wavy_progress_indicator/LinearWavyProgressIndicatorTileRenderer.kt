package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.linear_wavy_progress_indicator

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearWavyProgressIndicatorTileSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object LinearWavyProgressIndicatorTileRenderer : TileRenderer<LinearWavyProgressIndicatorTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: LinearWavyProgressIndicatorTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)
            val density = LocalDensity.current
            val defaults = WavyProgressIndicatorDefaults
            val indicatorColor = color?.toComposeColor() ?: defaults.indicatorColor
            val track = trackColor?.toComposeColor() ?: defaults.trackColor
            val stroke = strokeWidth?.let { Stroke(with(density) { it.dp.toPx() }, cap = defaults.linearIndicatorStroke.cap) }
                ?: defaults.linearIndicatorStroke
            val trackStroke = trackStrokeWidth?.let { Stroke(with(density) { it.dp.toPx() }, cap = defaults.linearTrackStroke.cap) }
                ?: defaults.linearTrackStroke
            val gap = gapSize?.dp ?: defaults.LinearIndicatorTrackGapSize

            progress?.let {
                val length = wavelength?.dp ?: defaults.LinearDeterminateWavelength
                LinearWavyProgressIndicator(
                    progress = { it },
                    modifier = modifier,
                    color = indicatorColor,
                    trackColor = track,
                    stroke = stroke,
                    trackStroke = trackStroke,
                    gapSize = gap,
                    stopSize = stopSize?.dp ?: defaults.LinearTrackStopIndicatorSize,
                    amplitude = amplitude?.let { fixed -> { _: Float -> fixed } } ?: defaults.indicatorAmplitude,
                    wavelength = length,
                    waveSpeed = waveSpeed?.dp ?: length
                )
            } ?: run {
                val length = wavelength?.dp ?: defaults.LinearIndeterminateWavelength
                LinearWavyProgressIndicator(
                    modifier = modifier,
                    color = indicatorColor,
                    trackColor = track,
                    stroke = stroke,
                    trackStroke = trackStroke,
                    gapSize = gap,
                    amplitude = amplitude ?: 1f,
                    wavelength = length,
                    waveSpeed = waveSpeed?.dp ?: length
                )
            }
        }
    }
}

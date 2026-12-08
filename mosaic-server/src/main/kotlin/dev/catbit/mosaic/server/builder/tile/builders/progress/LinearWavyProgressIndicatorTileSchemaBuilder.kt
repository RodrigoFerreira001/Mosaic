package dev.catbit.mosaic.server.builder.tile.builders.progress

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearWavyProgressIndicatorTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class LinearWavyProgressIndicatorTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val progress: Float?,
    private val color: ColorSchema?,
    private val trackColor: ColorSchema?,
    private val strokeWidth: Int?,
    private val trackStrokeWidth: Int?,
    private val gapSize: Int?,
    private val amplitude: Float?,
    private val wavelength: Int?,
    private val waveSpeed: Int?,
    private val stopSize: Int?
) : TileSchemaBuilder<LinearWavyProgressIndicatorTileSchema>() {

    override fun build() = LinearWavyProgressIndicatorTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        progress = progress,
        color = color,
        trackColor = trackColor,
        strokeWidth = strokeWidth,
        trackStrokeWidth = trackStrokeWidth,
        gapSize = gapSize,
        amplitude = amplitude,
        wavelength = wavelength,
        waveSpeed = waveSpeed,
        stopSize = stopSize
    )
}

/**
 * Declares a `LinearWavyProgressIndicator` tile: the expressive linear progress indicator with a wavy stroke.
 *
 * @param progress Fraction from `0f` to `1f` for the determinate form. Defaults to `null`, which is indeterminate.
 * @param color Wave color. @param trackColor Track color. @param strokeWidth Wave thickness in dp. @param trackStrokeWidth Track thickness in dp.
 * @param gapSize Gap between wave and track in dp. @param amplitude Wave height from `0f` to `1f`. @param wavelength Wavelength in dp. @param waveSpeed Wave speed in dp per second.
 * @param stopSize Size in dp of the dot at the end of the determinate track.
 * Each left `null` keeps the Compose default.
 */
fun TileSchemaBuilderScope.LinearWavyProgressIndicator(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    progress: Float? = null,
    color: ColorSchema? = null,
    trackColor: ColorSchema? = null,
    strokeWidth: Int? = null,
    trackStrokeWidth: Int? = null,
    gapSize: Int? = null,
    amplitude: Float? = null,
    wavelength: Int? = null,
    waveSpeed: Int? = null,
    stopSize: Int? = null
) {
    addBuilder(
        LinearWavyProgressIndicatorTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            progress = progress,
            color = color,
            trackColor = trackColor,
            strokeWidth = strokeWidth,
            trackStrokeWidth = trackStrokeWidth,
            gapSize = gapSize,
            amplitude = amplitude,
            wavelength = wavelength,
            waveSpeed = waveSpeed,
            stopSize = stopSize
        )
    )
}

package dev.catbit.mosaic.server.builder.tile.builders.progress

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularProgressIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularWavyProgressIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.ContainedLoadingIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearProgressIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearWavyProgressIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LoadingIndicatorTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.gone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class ProgressTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun circularProgressIndicatorPutsEveryParameterInItsField() {
        val progressValue = 1058.5f
        val colorValue = ColorSchema.Hex("#000423")
        val trackColorValue = ColorSchema.Hex("#000424")
        val strokeWidthValue = 1061
        val strokeCapValue = StrokeCapSchema.SQUARE
        assertEquals(
            CircularProgressIndicatorTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                progress = progressValue,
                color = colorValue,
                trackColor = trackColorValue,
                strokeWidth = strokeWidthValue,
                strokeCap = strokeCapValue
            ),
            single {
                CircularProgressIndicator(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    progress = progressValue,
                    color = colorValue,
                    trackColor = trackColorValue,
                    strokeWidth = strokeWidthValue,
                    strokeCap = strokeCapValue
                )
            }
        )
    }

    @Test
    fun circularProgressIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            CircularProgressIndicatorTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().apply { size(width = fixedHorizontally(48), height = fixedVertically(48)) }.buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                progress = null,
                color = null,
                trackColor = null,
                strokeWidth = null,
                strokeCap = null
            ),
            single { CircularProgressIndicator(id = "t") }
        )
    }

    @Test
    fun circularWavyProgressIndicatorPutsEveryParameterInItsField() {
        val progressValue = 1068.5f
        val colorValue = ColorSchema.Hex("#00042D")
        val trackColorValue = ColorSchema.Hex("#00042E")
        val strokeWidthValue = 1071
        val trackStrokeWidthValue = 1072
        val gapSizeValue = 1073
        val amplitudeValue = 1074.5f
        val wavelengthValue = 1075
        val waveSpeedValue = 1076
        assertEquals(
            CircularWavyProgressIndicatorTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                progress = progressValue,
                color = colorValue,
                trackColor = trackColorValue,
                strokeWidth = strokeWidthValue,
                trackStrokeWidth = trackStrokeWidthValue,
                gapSize = gapSizeValue,
                amplitude = amplitudeValue,
                wavelength = wavelengthValue,
                waveSpeed = waveSpeedValue
            ),
            single {
                CircularWavyProgressIndicator(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    progress = progressValue,
                    color = colorValue,
                    trackColor = trackColorValue,
                    strokeWidth = strokeWidthValue,
                    trackStrokeWidth = trackStrokeWidthValue,
                    gapSize = gapSizeValue,
                    amplitude = amplitudeValue,
                    wavelength = wavelengthValue,
                    waveSpeed = waveSpeedValue
                )
            }
        )
    }

    @Test
    fun circularWavyProgressIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            CircularWavyProgressIndicatorTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                progress = null,
                color = null,
                trackColor = null,
                strokeWidth = null,
                trackStrokeWidth = null,
                gapSize = null,
                amplitude = null,
                wavelength = null,
                waveSpeed = null
            ),
            single { CircularWavyProgressIndicator(id = "t") }
        )
    }

    @Test
    fun containedLoadingIndicatorPutsEveryParameterInItsField() {
        val progressValue = 1082.5f
        val containerColorValue = ColorSchema.Hex("#00043B")
        val indicatorColorValue = ColorSchema.Hex("#00043C")
        val containerShapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(1085, 1085, 1085, 1085))
        assertEquals(
            ContainedLoadingIndicatorTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                progress = progressValue,
                containerColor = containerColorValue,
                indicatorColor = indicatorColorValue,
                containerShape = containerShapeValue
            ),
            single {
                ContainedLoadingIndicator(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    progress = progressValue,
                    containerColor = containerColorValue,
                    indicatorColor = indicatorColorValue,
                    containerShape = containerShapeValue
                )
            }
        )
    }

    @Test
    fun containedLoadingIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            ContainedLoadingIndicatorTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                progress = null,
                containerColor = null,
                indicatorColor = null,
                containerShape = null
            ),
            single { ContainedLoadingIndicator(id = "t") }
        )
    }

    @Test
    fun linearProgressIndicatorPutsEveryParameterInItsField() {
        val progressValue = 1091.5f
        val colorValue = ColorSchema.Hex("#000444")
        val trackColorValue = ColorSchema.Hex("#000445")
        val strokeCapValue = StrokeCapSchema.SQUARE
        assertEquals(
            LinearProgressIndicatorTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                progress = progressValue,
                color = colorValue,
                trackColor = trackColorValue,
                strokeCap = strokeCapValue
            ),
            single {
                LinearProgressIndicator(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    progress = progressValue,
                    color = colorValue,
                    trackColor = trackColorValue,
                    strokeCap = strokeCapValue
                )
            }
        )
    }

    @Test
    fun linearProgressIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            LinearProgressIndicatorTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                progress = null,
                color = null,
                trackColor = null,
                strokeCap = null
            ),
            single { LinearProgressIndicator(id = "t") }
        )
    }

    @Test
    fun linearWavyProgressIndicatorPutsEveryParameterInItsField() {
        val progressValue = 1100.5f
        val colorValue = ColorSchema.Hex("#00044D")
        val trackColorValue = ColorSchema.Hex("#00044E")
        val strokeWidthValue = 1103
        val trackStrokeWidthValue = 1104
        val gapSizeValue = 1105
        val amplitudeValue = 1106.5f
        val wavelengthValue = 1107
        val waveSpeedValue = 1108
        val stopSizeValue = 1109
        assertEquals(
            LinearWavyProgressIndicatorTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                progress = progressValue,
                color = colorValue,
                trackColor = trackColorValue,
                strokeWidth = strokeWidthValue,
                trackStrokeWidth = trackStrokeWidthValue,
                gapSize = gapSizeValue,
                amplitude = amplitudeValue,
                wavelength = wavelengthValue,
                waveSpeed = waveSpeedValue,
                stopSize = stopSizeValue
            ),
            single {
                LinearWavyProgressIndicator(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    progress = progressValue,
                    color = colorValue,
                    trackColor = trackColorValue,
                    strokeWidth = strokeWidthValue,
                    trackStrokeWidth = trackStrokeWidthValue,
                    gapSize = gapSizeValue,
                    amplitude = amplitudeValue,
                    wavelength = wavelengthValue,
                    waveSpeed = waveSpeedValue,
                    stopSize = stopSizeValue
                )
            }
        )
    }

    @Test
    fun linearWavyProgressIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            LinearWavyProgressIndicatorTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                progress = null,
                color = null,
                trackColor = null,
                strokeWidth = null,
                trackStrokeWidth = null,
                gapSize = null,
                amplitude = null,
                wavelength = null,
                waveSpeed = null,
                stopSize = null
            ),
            single { LinearWavyProgressIndicator(id = "t") }
        )
    }

    @Test
    fun loadingIndicatorPutsEveryParameterInItsField() {
        val progressValue = 1115.5f
        val colorValue = ColorSchema.Hex("#00045C")
        assertEquals(
            LoadingIndicatorTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                progress = progressValue,
                color = colorValue
            ),
            single {
                LoadingIndicator(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    progress = progressValue,
                    color = colorValue
                )
            }
        )
    }

    @Test
    fun loadingIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            LoadingIndicatorTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                progress = null,
                color = null
            ),
            single { LoadingIndicator(id = "t") }
        )
    }
}

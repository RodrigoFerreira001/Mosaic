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
import dev.catbit.mosaic.test.testCase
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
    fun circularProgressIndicatorPutsEveryParameterInItsField() = testCase {
        val progressValue = given { 1058.5f }
        val colorValue = given { ColorSchema.Hex("#000423") }
        val trackColorValue = given { ColorSchema.Hex("#000424") }
        val strokeWidthValue = given { 1061 }
        val strokeCapValue = given { StrokeCapSchema.SQUARE }

        val result = whenever {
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
        }

        then {
            assertEquals(CircularProgressIndicatorTileSchema(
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
                ), result)
        }
    }

    @Test
    fun circularProgressIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { CircularProgressIndicator(id = "t") } }

        then {
            assertEquals(CircularProgressIndicatorTileSchema(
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
                ), result)
        }
    }

    @Test
    fun circularWavyProgressIndicatorPutsEveryParameterInItsField() = testCase {
        val progressValue = given { 1068.5f }
        val colorValue = given { ColorSchema.Hex("#00042D") }
        val trackColorValue = given { ColorSchema.Hex("#00042E") }
        val strokeWidthValue = given { 1071 }
        val trackStrokeWidthValue = given { 1072 }
        val gapSizeValue = given { 1073 }
        val amplitudeValue = given { 1074.5f }
        val wavelengthValue = given { 1075 }
        val waveSpeedValue = given { 1076 }

        val result = whenever {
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
        }

        then {
            assertEquals(CircularWavyProgressIndicatorTileSchema(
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
                ), result)
        }
    }

    @Test
    fun circularWavyProgressIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { CircularWavyProgressIndicator(id = "t") } }

        then {
            assertEquals(CircularWavyProgressIndicatorTileSchema(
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
                ), result)
        }
    }

    @Test
    fun containedLoadingIndicatorPutsEveryParameterInItsField() = testCase {
        val progressValue = given { 1082.5f }
        val containerColorValue = given { ColorSchema.Hex("#00043B") }
        val indicatorColorValue = given { ColorSchema.Hex("#00043C") }
        val containerShapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(1085, 1085, 1085, 1085)) }

        val result = whenever {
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
        }

        then {
            assertEquals(ContainedLoadingIndicatorTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    progress = progressValue,
                    containerColor = containerColorValue,
                    indicatorColor = indicatorColorValue,
                    containerShape = containerShapeValue
                ), result)
        }
    }

    @Test
    fun containedLoadingIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { ContainedLoadingIndicator(id = "t") } }

        then {
            assertEquals(ContainedLoadingIndicatorTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    progress = null,
                    containerColor = null,
                    indicatorColor = null,
                    containerShape = null
                ), result)
        }
    }

    @Test
    fun linearProgressIndicatorPutsEveryParameterInItsField() = testCase {
        val progressValue = given { 1091.5f }
        val colorValue = given { ColorSchema.Hex("#000444") }
        val trackColorValue = given { ColorSchema.Hex("#000445") }
        val strokeCapValue = given { StrokeCapSchema.SQUARE }

        val result = whenever {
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
        }

        then {
            assertEquals(LinearProgressIndicatorTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    progress = progressValue,
                    color = colorValue,
                    trackColor = trackColorValue,
                    strokeCap = strokeCapValue
                ), result)
        }
    }

    @Test
    fun linearProgressIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { LinearProgressIndicator(id = "t") } }

        then {
            assertEquals(LinearProgressIndicatorTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    progress = null,
                    color = null,
                    trackColor = null,
                    strokeCap = null
                ), result)
        }
    }

    @Test
    fun linearWavyProgressIndicatorPutsEveryParameterInItsField() = testCase {
        val progressValue = given { 1100.5f }
        val colorValue = given { ColorSchema.Hex("#00044D") }
        val trackColorValue = given { ColorSchema.Hex("#00044E") }
        val strokeWidthValue = given { 1103 }
        val trackStrokeWidthValue = given { 1104 }
        val gapSizeValue = given { 1105 }
        val amplitudeValue = given { 1106.5f }
        val wavelengthValue = given { 1107 }
        val waveSpeedValue = given { 1108 }
        val stopSizeValue = given { 1109 }

        val result = whenever {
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
        }

        then {
            assertEquals(LinearWavyProgressIndicatorTileSchema(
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
                ), result)
        }
    }

    @Test
    fun linearWavyProgressIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { LinearWavyProgressIndicator(id = "t") } }

        then {
            assertEquals(LinearWavyProgressIndicatorTileSchema(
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
                ), result)
        }
    }

    @Test
    fun loadingIndicatorPutsEveryParameterInItsField() = testCase {
        val progressValue = given { 1115.5f }
        val colorValue = given { ColorSchema.Hex("#00045C") }

        val result = whenever {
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
        }

        then {
            assertEquals(LoadingIndicatorTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    progress = progressValue,
                    color = colorValue
                ), result)
        }
    }

    @Test
    fun loadingIndicatorWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { LoadingIndicator(id = "t") } }

        then {
            assertEquals(LoadingIndicatorTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    progress = null,
                    color = null
                ), result)
        }
    }
}

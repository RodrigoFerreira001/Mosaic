package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class BackgroundSchemaContractTest {

    @Test
    fun solidColorTravelsWithEveryField() = testCase {
        val schema = given {
            BackgroundSchema.SolidColor(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                alpha = 0.875f
            )
        }

        val wire = whenever { Contract.roundTrip(BackgroundSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "color", "alpha"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun solidColorFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"solid_color","color":{"type":"hex","value":"value"}}""" }

        val decoded = whenever { Contract.decode(BackgroundSchema.serializer(), payload) }

        then {
            assertEquals(
                BackgroundSchema.SolidColor(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    alpha = 1.0f
                ),
                decoded
            )
        }
    }

    @Test
    fun linearGradientTravelsWithEveryField() = testCase {
        val schema = given {
            BackgroundSchema.LinearGradient(
                colorStops = persistentListOf(ColorStopSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    stop = 0.125f
                )),
                start = OffsetSchema(
                    x = 2,
                    y = 3
                ),
                end = OffsetSchema(
                    x = 4,
                    y = 5
                ),
                tileMode = TileModeSchema.DECAL,
                alpha = 0.75f
            )
        }

        val wire = whenever { Contract.roundTrip(BackgroundSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "colorStops", "start", "end", "tileMode", "alpha"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun linearGradientFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"linear_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.875}]}""" }

        val decoded = whenever { Contract.decode(BackgroundSchema.serializer(), payload) }

        then {
            assertEquals(
                BackgroundSchema.LinearGradient(
                    colorStops = persistentListOf(ColorStopSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        stop = 0.875f
                    )),
                    start = OffsetSchema(
                        x = 0,
                        y = 0
                    ),
                    end = null,
                    tileMode = TileModeSchema.CLAMP,
                    alpha = 1.0f
                ),
                decoded
            )
        }
    }

    @Test
    fun horizontalGradientTravelsWithEveryField() = testCase {
        val schema = given {
            BackgroundSchema.HorizontalGradient(
                colorStops = persistentListOf(ColorStopSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    stop = 0.125f
                )),
                startX = 9,
                endX = 10,
                tileMode = TileModeSchema.DECAL,
                alpha = 0.5f
            )
        }

        val wire = whenever { Contract.roundTrip(BackgroundSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "colorStops", "startX", "endX", "tileMode", "alpha"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun horizontalGradientFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.625}]}""" }

        val decoded = whenever { Contract.decode(BackgroundSchema.serializer(), payload) }

        then {
            assertEquals(
                BackgroundSchema.HorizontalGradient(
                    colorStops = persistentListOf(ColorStopSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        stop = 0.625f
                    )),
                    startX = 0,
                    endX = null,
                    tileMode = TileModeSchema.CLAMP,
                    alpha = 1.0f
                ),
                decoded
            )
        }
    }

    @Test
    fun verticalGradientTravelsWithEveryField() = testCase {
        val schema = given {
            BackgroundSchema.VerticalGradient(
                colorStops = persistentListOf(ColorStopSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    stop = 0.75f
                )),
                startY = 5,
                endY = 6,
                tileMode = TileModeSchema.DECAL,
                alpha = 0.25f
            )
        }

        val wire = whenever { Contract.roundTrip(BackgroundSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "colorStops", "startY", "endY", "tileMode", "alpha"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun verticalGradientFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"vertical_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.375}]}""" }

        val decoded = whenever { Contract.decode(BackgroundSchema.serializer(), payload) }

        then {
            assertEquals(
                BackgroundSchema.VerticalGradient(
                    colorStops = persistentListOf(ColorStopSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        stop = 0.375f
                    )),
                    startY = 0,
                    endY = null,
                    tileMode = TileModeSchema.CLAMP,
                    alpha = 1.0f
                ),
                decoded
            )
        }
    }

    @Test
    fun radialGradientTravelsWithEveryField() = testCase {
        val schema = given {
            BackgroundSchema.RadialGradient(
                colorStops = persistentListOf(ColorStopSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    stop = 0.5f
                )),
                center = OffsetSchema(
                    x = 10,
                    y = 2
                ),
                radius = 3,
                tileMode = TileModeSchema.DECAL,
                alpha = 0.125f
            )
        }

        val wire = whenever { Contract.roundTrip(BackgroundSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "colorStops", "center", "radius", "tileMode", "alpha"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun radialGradientFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"radial_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.25}]}""" }

        val decoded = whenever { Contract.decode(BackgroundSchema.serializer(), payload) }

        then {
            assertEquals(
                BackgroundSchema.RadialGradient(
                    colorStops = persistentListOf(ColorStopSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        stop = 0.25f
                    )),
                    center = null,
                    radius = null,
                    tileMode = TileModeSchema.CLAMP,
                    alpha = 1.0f
                ),
                decoded
            )
        }
    }

    @Test
    fun sweepGradientTravelsWithEveryField() = testCase {
        val schema = given {
            BackgroundSchema.SweepGradient(
                colorStops = persistentListOf(ColorStopSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    stop = 0.375f
                )),
                center = OffsetSchema(
                    x = 7,
                    y = 8
                ),
                alpha = 0.75f
            )
        }

        val wire = whenever { Contract.roundTrip(BackgroundSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "colorStops", "center", "alpha"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun sweepGradientFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"sweep_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.875}]}""" }

        val decoded = whenever { Contract.decode(BackgroundSchema.serializer(), payload) }

        then {
            assertEquals(
                BackgroundSchema.SweepGradient(
                    colorStops = persistentListOf(ColorStopSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        stop = 0.875f
                    )),
                    center = null,
                    alpha = 1.0f
                ),
                decoded
            )
        }
    }
}

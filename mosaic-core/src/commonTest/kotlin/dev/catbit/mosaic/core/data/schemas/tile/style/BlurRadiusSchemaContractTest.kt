package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class BlurRadiusSchemaContractTest {

    @Test
    fun uniformTravelsWithEveryField() = testCase {
        val schema = given {
            BlurRadiusSchema.Uniform(
                radius = 2,
                radiusY = 3
            )
        }

        val wire = whenever { Contract.roundTrip(BlurRadiusSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "radius", "radiusY"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun uniformFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"uniform","radius":4}""" }

        val decoded = whenever { Contract.decode(BlurRadiusSchema.serializer(), payload) }

        then {
            assertEquals(
                BlurRadiusSchema.Uniform(
                    radius = 4,
                    radiusY = null
                ),
                decoded
            )
        }
    }

    @Test
    fun verticalGradientTravelsWithEveryField() = testCase {
        val schema = given {
            BlurRadiusSchema.VerticalGradient(
                stops = persistentListOf(BlurStopSchema(
                    fraction = 0.5f,
                    radius = 6
                ))
            )
        }

        val wire = whenever { Contract.roundTrip(BlurRadiusSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "stops"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun horizontalGradientTravelsWithEveryField() = testCase {
        val schema = given {
            BlurRadiusSchema.HorizontalGradient(
                stops = persistentListOf(BlurStopSchema(
                    fraction = 0.75f,
                    radius = 8
                ))
            )
        }

        val wire = whenever { Contract.roundTrip(BlurRadiusSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "stops"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun linearGradientTravelsWithEveryField() = testCase {
        val schema = given {
            BlurRadiusSchema.LinearGradient(
                stops = persistentListOf(BlurStopSchema(
                    fraction = 0.125f,
                    radius = 10
                )),
                start = OffsetSchema(
                    x = 2,
                    y = 3
                ),
                end = OffsetSchema(
                    x = 4,
                    y = 5
                )
            )
        }

        val wire = whenever { Contract.roundTrip(BlurRadiusSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "stops", "start", "end"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun linearGradientFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"linear_gradient","stops":[{"fraction":0.875,"radius":7}]}""" }

        val decoded = whenever { Contract.decode(BlurRadiusSchema.serializer(), payload) }

        then {
            assertEquals(
                BlurRadiusSchema.LinearGradient(
                    stops = persistentListOf(BlurStopSchema(
                        fraction = 0.875f,
                        radius = 7
                    )),
                    start = OffsetSchema(
                        x = 0,
                        y = 0
                    ),
                    end = null
                ),
                decoded
            )
        }
    }

    @Test
    fun radialGradientTravelsWithEveryField() = testCase {
        val schema = given {
            BlurRadiusSchema.RadialGradient(
                stops = persistentListOf(BlurStopSchema(
                    fraction = 0.25f,
                    radius = 9
                )),
                center = OffsetSchema(
                    x = 10,
                    y = 2
                ),
                fallOffRadius = 3
            )
        }

        val wire = whenever { Contract.roundTrip(BlurRadiusSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "stops", "center", "fallOffRadius"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun radialGradientFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"radial_gradient","stops":[{"fraction":0.875,"radius":5}]}""" }

        val decoded = whenever { Contract.decode(BlurRadiusSchema.serializer(), payload) }

        then {
            assertEquals(
                BlurRadiusSchema.RadialGradient(
                    stops = persistentListOf(BlurStopSchema(
                        fraction = 0.875f,
                        radius = 5
                    )),
                    center = null,
                    fallOffRadius = null
                ),
                decoded
            )
        }
    }
}

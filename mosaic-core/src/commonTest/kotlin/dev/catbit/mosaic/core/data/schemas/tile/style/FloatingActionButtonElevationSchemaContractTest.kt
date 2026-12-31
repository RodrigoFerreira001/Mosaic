package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class FloatingActionButtonElevationSchemaContractTest {

    @Test
    fun floatingActionButtonElevationSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            FloatingActionButtonElevationSchema(
                defaultElevation = ElevationSchema.Dp(
                    value = 10
                ),
                pressedElevation = ElevationSchema.Dp(
                    value = 2
                ),
                focusedElevation = ElevationSchema.Dp(
                    value = 3
                ),
                hoveredElevation = ElevationSchema.Dp(
                    value = 4
                )
            )
        }

        val wire = whenever { Contract.roundTrip(FloatingActionButtonElevationSchema.serializer(), schema) }

        then {
            assertEquals(setOf("defaultElevation", "pressedElevation", "focusedElevation", "hoveredElevation"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun floatingActionButtonElevationSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(FloatingActionButtonElevationSchema.serializer(), payload) }

        then {
            assertEquals(
                FloatingActionButtonElevationSchema(
                    defaultElevation = null,
                    pressedElevation = null,
                    focusedElevation = null,
                    hoveredElevation = null
                ),
                decoded
            )
        }
    }
}

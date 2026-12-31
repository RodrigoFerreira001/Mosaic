package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ButtonElevationSchemaContractTest {

    @Test
    fun buttonElevationSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ButtonElevationSchema(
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
                ),
                disabledElevation = ElevationSchema.Dp(
                    value = 5
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ButtonElevationSchema.serializer(), schema) }

        then {
            assertEquals(setOf("defaultElevation", "pressedElevation", "focusedElevation", "hoveredElevation", "disabledElevation"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun buttonElevationSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(ButtonElevationSchema.serializer(), payload) }

        then {
            assertEquals(
                ButtonElevationSchema(
                    defaultElevation = null,
                    pressedElevation = null,
                    focusedElevation = null,
                    hoveredElevation = null,
                    disabledElevation = null
                ),
                decoded
            )
        }
    }
}

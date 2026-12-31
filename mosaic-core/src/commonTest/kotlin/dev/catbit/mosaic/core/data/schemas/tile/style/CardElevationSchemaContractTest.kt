package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class CardElevationSchemaContractTest {

    @Test
    fun cardElevationSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            CardElevationSchema(
                defaultElevation = ElevationSchema.Dp(
                    value = 6
                ),
                pressedElevation = ElevationSchema.Dp(
                    value = 7
                ),
                focusedElevation = ElevationSchema.Dp(
                    value = 8
                ),
                hoveredElevation = ElevationSchema.Dp(
                    value = 9
                ),
                draggedElevation = ElevationSchema.Dp(
                    value = 10
                ),
                disabledElevation = ElevationSchema.Dp(
                    value = 2
                )
            )
        }

        val wire = whenever { Contract.roundTrip(CardElevationSchema.serializer(), schema) }

        then {
            assertEquals(setOf("defaultElevation", "pressedElevation", "focusedElevation", "hoveredElevation", "draggedElevation", "disabledElevation"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun cardElevationSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(CardElevationSchema.serializer(), payload) }

        then {
            assertEquals(
                CardElevationSchema(
                    defaultElevation = null,
                    pressedElevation = null,
                    focusedElevation = null,
                    hoveredElevation = null,
                    draggedElevation = null,
                    disabledElevation = null
                ),
                decoded
            )
        }
    }
}

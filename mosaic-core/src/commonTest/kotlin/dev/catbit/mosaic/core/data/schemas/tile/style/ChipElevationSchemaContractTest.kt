package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ChipElevationSchemaContractTest {

    @Test
    fun chipElevationSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ChipElevationSchema(
                elevation = ElevationSchema.Dp(
                    value = 3
                ),
                pressedElevation = ElevationSchema.Dp(
                    value = 4
                ),
                focusedElevation = ElevationSchema.Dp(
                    value = 5
                ),
                hoveredElevation = ElevationSchema.Dp(
                    value = 6
                ),
                draggedElevation = ElevationSchema.Dp(
                    value = 7
                ),
                disabledElevation = ElevationSchema.Dp(
                    value = 8
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ChipElevationSchema.serializer(), schema) }

        then {
            assertEquals(setOf("elevation", "pressedElevation", "focusedElevation", "hoveredElevation", "draggedElevation", "disabledElevation"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun chipElevationSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(ChipElevationSchema.serializer(), payload) }

        then {
            assertEquals(
                ChipElevationSchema(
                    elevation = null,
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

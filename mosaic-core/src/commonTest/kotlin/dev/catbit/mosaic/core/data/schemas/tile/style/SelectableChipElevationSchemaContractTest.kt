package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class SelectableChipElevationSchemaContractTest {

    @Test
    fun selectableChipElevationSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SelectableChipElevationSchema(
                elevation = ElevationSchema.Dp(
                    value = 9
                ),
                pressedElevation = ElevationSchema.Dp(
                    value = 10
                ),
                focusedElevation = ElevationSchema.Dp(
                    value = 2
                ),
                hoveredElevation = ElevationSchema.Dp(
                    value = 3
                ),
                draggedElevation = ElevationSchema.Dp(
                    value = 4
                ),
                disabledElevation = ElevationSchema.Dp(
                    value = 5
                )
            )
        }

        val wire = whenever { Contract.roundTrip(SelectableChipElevationSchema.serializer(), schema) }

        then {
            assertEquals(setOf("elevation", "pressedElevation", "focusedElevation", "hoveredElevation", "draggedElevation", "disabledElevation"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun selectableChipElevationSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(SelectableChipElevationSchema.serializer(), payload) }

        then {
            assertEquals(
                SelectableChipElevationSchema(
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

package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ListItemElevationSchemaContractTest {

    @Test
    fun listItemElevationSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ListItemElevationSchema(
                elevation = ElevationSchema.Dp(
                    value = 8
                ),
                draggedElevation = ElevationSchema.Dp(
                    value = 9
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ListItemElevationSchema.serializer(), schema) }

        then {
            assertEquals(setOf("elevation", "draggedElevation"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun listItemElevationSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(ListItemElevationSchema.serializer(), payload) }

        then {
            assertEquals(
                ListItemElevationSchema(
                    elevation = null,
                    draggedElevation = null
                ),
                decoded
            )
        }
    }
}

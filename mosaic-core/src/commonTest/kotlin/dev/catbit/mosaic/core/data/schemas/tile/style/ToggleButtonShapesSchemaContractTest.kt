package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ToggleButtonShapesSchemaContractTest {

    @Test
    fun toggleButtonShapesSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ToggleButtonShapesSchema(
                shape = ShapeSchema.Circle,
                pressedShape = ShapeSchema.Circle,
                checkedShape = ShapeSchema.Circle
            )
        }

        val wire = whenever { Contract.roundTrip(ToggleButtonShapesSchema.serializer(), schema) }

        then {
            assertEquals(setOf("shape", "pressedShape", "checkedShape"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun toggleButtonShapesSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(ToggleButtonShapesSchema.serializer(), payload) }

        then {
            assertEquals(
                ToggleButtonShapesSchema(
                    shape = null,
                    pressedShape = null,
                    checkedShape = null
                ),
                decoded
            )
        }
    }
}

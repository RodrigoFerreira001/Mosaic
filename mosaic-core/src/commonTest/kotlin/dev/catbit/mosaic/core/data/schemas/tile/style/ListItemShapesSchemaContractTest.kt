package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ListItemShapesSchemaContractTest {

    @Test
    fun listItemShapesSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ListItemShapesSchema(
                shape = ShapeSchema.Circle,
                selectedShape = ShapeSchema.Circle,
                pressedShape = ShapeSchema.Circle,
                focusedShape = ShapeSchema.Circle,
                hoveredShape = ShapeSchema.Circle,
                draggedShape = ShapeSchema.Circle
            )
        }

        val wire = whenever { Contract.roundTrip(ListItemShapesSchema.serializer(), schema) }

        then {
            assertEquals(setOf("shape", "selectedShape", "pressedShape", "focusedShape", "hoveredShape", "draggedShape"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun listItemShapesSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(ListItemShapesSchema.serializer(), payload) }

        then {
            assertEquals(
                ListItemShapesSchema(
                    shape = null,
                    selectedShape = null,
                    pressedShape = null,
                    focusedShape = null,
                    hoveredShape = null,
                    draggedShape = null
                ),
                decoded
            )
        }
    }
}

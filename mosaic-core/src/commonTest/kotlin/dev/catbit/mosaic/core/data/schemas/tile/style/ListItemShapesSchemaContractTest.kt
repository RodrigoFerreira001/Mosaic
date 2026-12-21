package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ListItemShapesSchemaContractTest {

    @Test
    fun listItemShapesSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ListItemShapesSchema.serializer(),
        ListItemShapesSchema(
            shape = ShapeSchema.Circle,
            selectedShape = ShapeSchema.Circle,
            pressedShape = ShapeSchema.Circle,
            focusedShape = ShapeSchema.Circle,
            hoveredShape = ShapeSchema.Circle,
            draggedShape = ShapeSchema.Circle
        ),
        "shape", "selectedShape", "pressedShape", "focusedShape", "hoveredShape", "draggedShape"
    )

    @Test
    fun listItemShapesSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ListItemShapesSchema.serializer(),
        ListItemShapesSchema(
            shape = null,
            selectedShape = null,
            pressedShape = null,
            focusedShape = null,
            hoveredShape = null,
            draggedShape = null
        ),
        """{}"""
    )
}

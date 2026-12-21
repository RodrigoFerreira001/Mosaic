package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ToggleButtonShapesSchemaContractTest {

    @Test
    fun toggleButtonShapesSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ToggleButtonShapesSchema.serializer(),
        ToggleButtonShapesSchema(
            shape = ShapeSchema.Circle,
            pressedShape = ShapeSchema.Circle,
            checkedShape = ShapeSchema.Circle
        ),
        "shape", "pressedShape", "checkedShape"
    )

    @Test
    fun toggleButtonShapesSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ToggleButtonShapesSchema.serializer(),
        ToggleButtonShapesSchema(
            shape = null,
            pressedShape = null,
            checkedShape = null
        ),
        """{}"""
    )
}

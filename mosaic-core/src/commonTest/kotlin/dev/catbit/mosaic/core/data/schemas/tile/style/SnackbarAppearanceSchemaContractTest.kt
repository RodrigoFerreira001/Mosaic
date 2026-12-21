package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class SnackbarAppearanceSchemaContractTest {

    @Test
    fun snackbarAppearanceSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        SnackbarAppearanceSchema.serializer(),
        SnackbarAppearanceSchema(
            containerColor = ColorSchema.Hex(
                value = "value"
            ),
            contentColor = ColorSchema.Hex(
                value = "value"
            ),
            actionContentColor = ColorSchema.Hex(
                value = "value"
            ),
            dismissActionContentColor = ColorSchema.Hex(
                value = "value"
            ),
            shape = ShapeSchema.Circle
        ),
        "containerColor", "contentColor", "actionContentColor", "dismissActionContentColor", "shape"
    )

    @Test
    fun snackbarAppearanceSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        SnackbarAppearanceSchema.serializer(),
        SnackbarAppearanceSchema(
            containerColor = null,
            contentColor = null,
            actionContentColor = null,
            dismissActionContentColor = null,
            shape = null
        ),
        """{}"""
    )
}

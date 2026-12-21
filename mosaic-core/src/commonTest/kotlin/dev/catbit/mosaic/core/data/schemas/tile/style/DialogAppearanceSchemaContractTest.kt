package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class DialogAppearanceSchemaContractTest {

    @Test
    fun dialogAppearanceSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        DialogAppearanceSchema.serializer(),
        DialogAppearanceSchema(
            shape = ShapeSchema.Circle,
            containerColor = ColorSchema.Hex(
                value = "value"
            ),
            contentColor = ColorSchema.Hex(
                value = "value"
            ),
            tonalElevation = ElevationSchema.Dp(
                value = 6
            )
        ),
        "shape", "containerColor", "contentColor", "tonalElevation"
    )

    @Test
    fun dialogAppearanceSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        DialogAppearanceSchema.serializer(),
        DialogAppearanceSchema(
            shape = null,
            containerColor = null,
            contentColor = null,
            tonalElevation = null
        ),
        """{}"""
    )
}

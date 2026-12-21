package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class SheetAppearanceSchemaContractTest {

    @Test
    fun sheetAppearanceSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        SheetAppearanceSchema.serializer(),
        SheetAppearanceSchema(
            shape = ShapeSchema.Circle,
            containerColor = ColorSchema.Hex(
                value = "value"
            ),
            contentColor = ColorSchema.Hex(
                value = "value"
            ),
            tonalElevation = ElevationSchema.Dp(
                value = 6
            ),
            scrimColor = ColorSchema.Hex(
                value = "value"
            ),
            maxWidth = 7,
            dragHandle = true
        ),
        "shape", "containerColor", "contentColor", "tonalElevation", "scrimColor", "maxWidth", "dragHandle"
    )

    @Test
    fun sheetAppearanceSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        SheetAppearanceSchema.serializer(),
        SheetAppearanceSchema(
            shape = null,
            containerColor = null,
            contentColor = null,
            tonalElevation = null,
            scrimColor = null,
            maxWidth = null,
            dragHandle = null
        ),
        """{}"""
    )
}

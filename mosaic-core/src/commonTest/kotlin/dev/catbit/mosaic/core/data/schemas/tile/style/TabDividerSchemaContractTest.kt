package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class TabDividerSchemaContractTest {

    @Test
    fun tabDividerSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        TabDividerSchema.serializer(),
        TabDividerSchema(
            visible = true,
            color = ColorSchema.Hex(
                value = "value"
            ),
            thickness = 2
        ),
        "visible", "color", "thickness"
    )

    @Test
    fun tabDividerSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        TabDividerSchema.serializer(),
        TabDividerSchema(
            visible = null,
            color = null,
            thickness = null
        ),
        """{}"""
    )
}

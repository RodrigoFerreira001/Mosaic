package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class TopAppBarColorsSchemaContractTest {

    @Test
    fun topAppBarColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        TopAppBarColorsSchema.serializer(),
        TopAppBarColorsSchema(
            containerColor = ColorSchema.Hex(
                value = "value"
            ),
            scrolledContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            navigationIconContentColor = ColorSchema.Hex(
                value = "value"
            ),
            titleContentColor = ColorSchema.Hex(
                value = "value"
            ),
            actionIconContentColor = ColorSchema.Hex(
                value = "value"
            ),
            subtitleContentColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "containerColor", "scrolledContainerColor", "navigationIconContentColor", "titleContentColor", "actionIconContentColor", "subtitleContentColor"
    )

    @Test
    fun topAppBarColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        TopAppBarColorsSchema.serializer(),
        TopAppBarColorsSchema(
            containerColor = null,
            scrolledContainerColor = null,
            navigationIconContentColor = null,
            titleContentColor = null,
            actionIconContentColor = null,
            subtitleContentColor = null
        ),
        """{}"""
    )
}

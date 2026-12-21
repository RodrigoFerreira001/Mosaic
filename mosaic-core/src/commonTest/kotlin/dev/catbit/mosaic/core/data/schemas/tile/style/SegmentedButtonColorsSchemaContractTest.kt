package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class SegmentedButtonColorsSchemaContractTest {

    @Test
    fun segmentedButtonColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        SegmentedButtonColorsSchema.serializer(),
        SegmentedButtonColorsSchema(
            activeContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            activeContentColor = ColorSchema.Hex(
                value = "value"
            ),
            activeBorderColor = ColorSchema.Hex(
                value = "value"
            ),
            inactiveContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            inactiveContentColor = ColorSchema.Hex(
                value = "value"
            ),
            inactiveBorderColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledActiveContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledActiveContentColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledActiveBorderColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledInactiveContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledInactiveContentColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledInactiveBorderColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "activeContainerColor", "activeContentColor", "activeBorderColor", "inactiveContainerColor", "inactiveContentColor", "inactiveBorderColor", "disabledActiveContainerColor", "disabledActiveContentColor", "disabledActiveBorderColor", "disabledInactiveContainerColor", "disabledInactiveContentColor", "disabledInactiveBorderColor"
    )

    @Test
    fun segmentedButtonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        SegmentedButtonColorsSchema.serializer(),
        SegmentedButtonColorsSchema(
            activeContainerColor = null,
            activeContentColor = null,
            activeBorderColor = null,
            inactiveContainerColor = null,
            inactiveContentColor = null,
            inactiveBorderColor = null,
            disabledActiveContainerColor = null,
            disabledActiveContentColor = null,
            disabledActiveBorderColor = null,
            disabledInactiveContainerColor = null,
            disabledInactiveContentColor = null,
            disabledInactiveBorderColor = null
        ),
        """{}"""
    )
}

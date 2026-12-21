package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class FilterChipColorsSchemaContractTest {

    @Test
    fun filterChipColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        FilterChipColorsSchema.serializer(),
        FilterChipColorsSchema(
            containerColor = ColorSchema.Hex(
                value = "value"
            ),
            labelColor = ColorSchema.Hex(
                value = "value"
            ),
            iconColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledLabelColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledLeadingIconColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledTrailingIconColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledSelectedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedLabelColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedLeadingIconColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedTrailingIconColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "containerColor", "labelColor", "iconColor", "disabledContainerColor", "disabledLabelColor", "disabledLeadingIconColor", "disabledTrailingIconColor", "selectedContainerColor", "disabledSelectedContainerColor", "selectedLabelColor", "selectedLeadingIconColor", "selectedTrailingIconColor"
    )

    @Test
    fun filterChipColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        FilterChipColorsSchema.serializer(),
        FilterChipColorsSchema(
            containerColor = null,
            labelColor = null,
            iconColor = null,
            disabledContainerColor = null,
            disabledLabelColor = null,
            disabledLeadingIconColor = null,
            disabledTrailingIconColor = null,
            selectedContainerColor = null,
            disabledSelectedContainerColor = null,
            selectedLabelColor = null,
            selectedLeadingIconColor = null,
            selectedTrailingIconColor = null
        ),
        """{}"""
    )
}

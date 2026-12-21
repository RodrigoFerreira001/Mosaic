package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ListItemColorsSchemaContractTest {

    @Test
    fun listItemColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ListItemColorsSchema.serializer(),
        ListItemColorsSchema(
            containerColor = ColorSchema.Hex(
                value = "value"
            ),
            contentColor = ColorSchema.Hex(
                value = "value"
            ),
            leadingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            trailingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            overlineContentColor = ColorSchema.Hex(
                value = "value"
            ),
            supportingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledContentColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledLeadingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledTrailingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledOverlineContentColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledSupportingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedContentColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedLeadingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedTrailingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedOverlineContentColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedSupportingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            draggedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            draggedContentColor = ColorSchema.Hex(
                value = "value"
            ),
            draggedLeadingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            draggedTrailingContentColor = ColorSchema.Hex(
                value = "value"
            ),
            draggedOverlineContentColor = ColorSchema.Hex(
                value = "value"
            ),
            draggedSupportingContentColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "containerColor", "contentColor", "leadingContentColor", "trailingContentColor", "overlineContentColor", "supportingContentColor", "disabledContainerColor", "disabledContentColor", "disabledLeadingContentColor", "disabledTrailingContentColor", "disabledOverlineContentColor", "disabledSupportingContentColor", "selectedContainerColor", "selectedContentColor", "selectedLeadingContentColor", "selectedTrailingContentColor", "selectedOverlineContentColor", "selectedSupportingContentColor", "draggedContainerColor", "draggedContentColor", "draggedLeadingContentColor", "draggedTrailingContentColor", "draggedOverlineContentColor", "draggedSupportingContentColor"
    )

    @Test
    fun listItemColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ListItemColorsSchema.serializer(),
        ListItemColorsSchema(
            containerColor = null,
            contentColor = null,
            leadingContentColor = null,
            trailingContentColor = null,
            overlineContentColor = null,
            supportingContentColor = null,
            disabledContainerColor = null,
            disabledContentColor = null,
            disabledLeadingContentColor = null,
            disabledTrailingContentColor = null,
            disabledOverlineContentColor = null,
            disabledSupportingContentColor = null,
            selectedContainerColor = null,
            selectedContentColor = null,
            selectedLeadingContentColor = null,
            selectedTrailingContentColor = null,
            selectedOverlineContentColor = null,
            selectedSupportingContentColor = null,
            draggedContainerColor = null,
            draggedContentColor = null,
            draggedLeadingContentColor = null,
            draggedTrailingContentColor = null,
            draggedOverlineContentColor = null,
            draggedSupportingContentColor = null
        ),
        """{}"""
    )
}

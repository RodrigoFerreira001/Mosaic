package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class TimePickerColorsSchemaContractTest {

    @Test
    fun timePickerColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        TimePickerColorsSchema.serializer(),
        TimePickerColorsSchema(
            clockDialColor = ColorSchema.Hex(
                value = "value"
            ),
            clockDialSelectedContentColor = ColorSchema.Hex(
                value = "value"
            ),
            clockDialUnselectedContentColor = ColorSchema.Hex(
                value = "value"
            ),
            selectorColor = ColorSchema.Hex(
                value = "value"
            ),
            containerColor = ColorSchema.Hex(
                value = "value"
            ),
            periodSelectorBorderColor = ColorSchema.Hex(
                value = "value"
            ),
            periodSelectorSelectedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            periodSelectorUnselectedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            periodSelectorSelectedContentColor = ColorSchema.Hex(
                value = "value"
            ),
            periodSelectorUnselectedContentColor = ColorSchema.Hex(
                value = "value"
            ),
            timeSelectorSelectedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            timeSelectorUnselectedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            timeSelectorSelectedContentColor = ColorSchema.Hex(
                value = "value"
            ),
            timeSelectorUnselectedContentColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "clockDialColor", "clockDialSelectedContentColor", "clockDialUnselectedContentColor", "selectorColor", "containerColor", "periodSelectorBorderColor", "periodSelectorSelectedContainerColor", "periodSelectorUnselectedContainerColor", "periodSelectorSelectedContentColor", "periodSelectorUnselectedContentColor", "timeSelectorSelectedContainerColor", "timeSelectorUnselectedContainerColor", "timeSelectorSelectedContentColor", "timeSelectorUnselectedContentColor"
    )

    @Test
    fun timePickerColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        TimePickerColorsSchema.serializer(),
        TimePickerColorsSchema(
            clockDialColor = null,
            clockDialSelectedContentColor = null,
            clockDialUnselectedContentColor = null,
            selectorColor = null,
            containerColor = null,
            periodSelectorBorderColor = null,
            periodSelectorSelectedContainerColor = null,
            periodSelectorUnselectedContainerColor = null,
            periodSelectorSelectedContentColor = null,
            periodSelectorUnselectedContentColor = null,
            timeSelectorSelectedContainerColor = null,
            timeSelectorUnselectedContainerColor = null,
            timeSelectorSelectedContentColor = null,
            timeSelectorUnselectedContentColor = null
        ),
        """{}"""
    )
}

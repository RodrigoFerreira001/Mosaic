package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class TimePickerColorsSchemaContractTest {

    @Test
    fun timePickerColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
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
            )
        }

        val wire = whenever { Contract.roundTrip(TimePickerColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("clockDialColor", "clockDialSelectedContentColor", "clockDialUnselectedContentColor", "selectorColor", "containerColor", "periodSelectorBorderColor", "periodSelectorSelectedContainerColor", "periodSelectorUnselectedContainerColor", "periodSelectorSelectedContentColor", "periodSelectorUnselectedContentColor", "timeSelectorSelectedContainerColor", "timeSelectorUnselectedContainerColor", "timeSelectorSelectedContentColor", "timeSelectorUnselectedContentColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun timePickerColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(TimePickerColorsSchema.serializer(), payload) }

        then {
            assertEquals(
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
                decoded
            )
        }
    }
}

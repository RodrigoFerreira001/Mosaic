package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class SegmentedButtonColorsSchemaContractTest {

    @Test
    fun segmentedButtonColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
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
            )
        }

        val wire = whenever { Contract.roundTrip(SegmentedButtonColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("activeContainerColor", "activeContentColor", "activeBorderColor", "inactiveContainerColor", "inactiveContentColor", "inactiveBorderColor", "disabledActiveContainerColor", "disabledActiveContentColor", "disabledActiveBorderColor", "disabledInactiveContainerColor", "disabledInactiveContentColor", "disabledInactiveBorderColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun segmentedButtonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(SegmentedButtonColorsSchema.serializer(), payload) }

        then {
            assertEquals(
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
                decoded
            )
        }
    }
}

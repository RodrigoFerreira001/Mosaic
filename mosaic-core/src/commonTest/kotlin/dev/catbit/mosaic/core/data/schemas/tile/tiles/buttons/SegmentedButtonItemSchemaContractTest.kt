package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SegmentedButtonColorsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class SegmentedButtonItemSchemaContractTest {

    @Test
    fun segmentedButtonItemSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SegmentedButtonItemSchema(
                id = "id",
                label = "label",
                icon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 3,
                    style = IconSchema.Style.SHARP
                ),
                enabled = true,
                colors = SegmentedButtonColorsSchema(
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
                border = BorderStrokeSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    thickness = 4
                ),
                contentPadding = PaddingSchema(
                    top = 5,
                    end = 6,
                    bottom = 7,
                    start = 8
                )
            )
        }

        val wire = whenever { Contract.roundTrip(SegmentedButtonItemSchema.serializer(), schema) }

        then {
            assertEquals(setOf("id", "label", "icon", "enabled", "colors", "border", "contentPadding"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun segmentedButtonItemSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"id":"id"}""" }

        val decoded = whenever { Contract.decode(SegmentedButtonItemSchema.serializer(), payload) }

        then {
            assertEquals(
                SegmentedButtonItemSchema(
                    id = "id",
                    label = null,
                    icon = null,
                    enabled = null,
                    colors = null,
                    border = null,
                    contentPadding = null
                ),
                decoded
            )
        }
    }
}

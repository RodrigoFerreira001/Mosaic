package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class SheetAppearanceSchemaContractTest {

    @Test
    fun sheetAppearanceSchemaTravelsWithEveryField() = testCase {
        val schema = given {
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
            )
        }

        val wire = whenever { Contract.roundTrip(SheetAppearanceSchema.serializer(), schema) }

        then {
            assertEquals(setOf("shape", "containerColor", "contentColor", "tonalElevation", "scrimColor", "maxWidth", "dragHandle"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun sheetAppearanceSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(SheetAppearanceSchema.serializer(), payload) }

        then {
            assertEquals(
                SheetAppearanceSchema(
                    shape = null,
                    containerColor = null,
                    contentColor = null,
                    tonalElevation = null,
                    scrimColor = null,
                    maxWidth = null,
                    dragHandle = null
                ),
                decoded
            )
        }
    }
}

package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class DialogAppearanceSchemaContractTest {

    @Test
    fun dialogAppearanceSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DialogAppearanceSchema(
                shape = ShapeSchema.Circle,
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
                    value = "value"
                ),
                tonalElevation = ElevationSchema.Dp(
                    value = 6
                )
            )
        }

        val wire = whenever { Contract.roundTrip(DialogAppearanceSchema.serializer(), schema) }

        then {
            assertEquals(setOf("shape", "containerColor", "contentColor", "tonalElevation"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun dialogAppearanceSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(DialogAppearanceSchema.serializer(), payload) }

        then {
            assertEquals(
                DialogAppearanceSchema(
                    shape = null,
                    containerColor = null,
                    contentColor = null,
                    tonalElevation = null
                ),
                decoded
            )
        }
    }
}

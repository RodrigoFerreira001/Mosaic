package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class SnackbarAppearanceSchemaContractTest {

    @Test
    fun snackbarAppearanceSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SnackbarAppearanceSchema(
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
                    value = "value"
                ),
                actionContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                dismissActionContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                shape = ShapeSchema.Circle
            )
        }

        val wire = whenever { Contract.roundTrip(SnackbarAppearanceSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "contentColor", "actionContentColor", "dismissActionContentColor", "shape"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun snackbarAppearanceSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(SnackbarAppearanceSchema.serializer(), payload) }

        then {
            assertEquals(
                SnackbarAppearanceSchema(
                    containerColor = null,
                    contentColor = null,
                    actionContentColor = null,
                    dismissActionContentColor = null,
                    shape = null
                ),
                decoded
            )
        }
    }
}

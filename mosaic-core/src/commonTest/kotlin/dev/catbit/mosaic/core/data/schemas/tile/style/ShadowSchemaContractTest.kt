package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ShadowSchemaContractTest {

    @Test
    fun shadowSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ShadowSchema(
                elevation = ElevationSchema.Dp(
                    value = 6
                ),
                shape = ShapeSchema.Circle,
                clip = true,
                ambientColor = ColorSchema.Hex(
                    value = "value"
                ),
                spotColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ShadowSchema.serializer(), schema) }

        then {
            assertEquals(setOf("elevation", "shape", "clip", "ambientColor", "spotColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun shadowSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"elevation":{"type":"dp","value":7}}""" }

        val decoded = whenever { Contract.decode(ShadowSchema.serializer(), payload) }

        then {
            assertEquals(
                ShadowSchema(
                    elevation = ElevationSchema.Dp(
                        value = 7
                    ),
                    shape = null,
                    clip = null,
                    ambientColor = null,
                    spotColor = null
                ),
                decoded
            )
        }
    }
}

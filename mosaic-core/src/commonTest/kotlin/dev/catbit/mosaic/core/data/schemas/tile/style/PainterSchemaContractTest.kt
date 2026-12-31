package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class PainterSchemaContractTest {

    @Test
    fun resourceTravelsWithEveryField() = testCase {
        val schema = given {
            PainterSchema.Resource(
                resourceName = "resourceName"
            )
        }

        val wire = whenever { Contract.roundTrip(PainterSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "resourceName"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun colorTravelsWithEveryField() = testCase {
        val schema = given {
            PainterSchema.Color(
                color = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PainterSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "color"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}

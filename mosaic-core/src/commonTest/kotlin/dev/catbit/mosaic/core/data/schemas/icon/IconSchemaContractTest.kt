package dev.catbit.mosaic.core.data.schemas.icon

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable

class IconSchemaContractTest {

    @Test
    fun iconSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            IconSchema(
                name = "name",
                color = ColorSchema.Hex(
                    value = "value"
                ),
                size = 7,
                style = IconSchema.Style.SHARP
            )
        }

        val wire = whenever { Contract.roundTrip(IconSchema.serializer(), schema) }

        then {
            assertEquals(setOf("name", "color", "size", "style"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun iconSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"name":"name"}""" }

        val decoded = whenever { Contract.decode(IconSchema.serializer(), payload) }

        then {
            assertEquals(
                IconSchema(
                    name = "name",
                    color = null,
                    size = null,
                    style = IconSchema.Style.OUTLINED
                ),
                decoded
            )
        }
    }

    @Test
    fun styleTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(StyleWire.serializer(), ::StyleWire, StyleWire::value, IconSchema.Style.entries) }

        then {
            assertEquals(
                mapOf(
                    IconSchema.Style.OUTLINED to "OUTLINED",
                    IconSchema.Style.ROUNDED to "ROUNDED",
                    IconSchema.Style.SHARP to "SHARP"
                ),
                wire.names
            )
            assertEquals(IconSchema.Style.entries, wire.decoded)
        }
    }

    @Serializable
    private class StyleWire(val value: IconSchema.Style)
}

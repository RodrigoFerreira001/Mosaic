package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class TextAlignSchemaContractTest {

    @Test
    fun textAlignSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<TextAlignSchema>(), TextAlignSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    TextAlignSchema.LEFT to "LEFT",
                    TextAlignSchema.RIGHT to "RIGHT",
                    TextAlignSchema.CENTER to "CENTER",
                    TextAlignSchema.JUSTIFY to "JUSTIFY",
                    TextAlignSchema.START to "START",
                    TextAlignSchema.END to "END"
                ),
                wire.names
            )
            assertEquals(TextAlignSchema.entries, wire.decoded)
        }
    }
}

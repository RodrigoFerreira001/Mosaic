package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class FontStyleSchemaContractTest {

    @Test
    fun fontStyleSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<FontStyleSchema>(), FontStyleSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    FontStyleSchema.NORMAL to "NORMAL",
                    FontStyleSchema.ITALIC to "ITALIC"
                ),
                wire.names
            )
            assertEquals(FontStyleSchema.entries, wire.decoded)
        }
    }
}

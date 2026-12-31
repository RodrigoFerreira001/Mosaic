package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class FontFamilySchemaContractTest {

    @Test
    fun fontFamilySchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<FontFamilySchema>(), FontFamilySchema.entries) }

        then {
            assertEquals(
                mapOf(
                    FontFamilySchema.DEFAULT to "DEFAULT",
                    FontFamilySchema.SERIF to "SERIF",
                    FontFamilySchema.SANS_SERIF to "SANS_SERIF",
                    FontFamilySchema.MONOSPACE to "MONOSPACE",
                    FontFamilySchema.CURSIVE to "CURSIVE"
                ),
                wire.names
            )
            assertEquals(FontFamilySchema.entries, wire.decoded)
        }
    }
}

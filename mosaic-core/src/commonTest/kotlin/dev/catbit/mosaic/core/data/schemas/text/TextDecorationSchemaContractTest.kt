package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class TextDecorationSchemaContractTest {

    @Test
    fun textDecorationSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<TextDecorationSchema>(), TextDecorationSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    TextDecorationSchema.NONE to "NONE",
                    TextDecorationSchema.UNDERLINE to "UNDERLINE",
                    TextDecorationSchema.LINE_THROUGH to "LINE_THROUGH"
                ),
                wire.names
            )
            assertEquals(TextDecorationSchema.entries, wire.decoded)
        }
    }
}

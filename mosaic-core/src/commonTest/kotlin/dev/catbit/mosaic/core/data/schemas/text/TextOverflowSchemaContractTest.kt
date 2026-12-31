package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class TextOverflowSchemaContractTest {

    @Test
    fun textOverflowSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<TextOverflowSchema>(), TextOverflowSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    TextOverflowSchema.CLIP to "CLIP",
                    TextOverflowSchema.ELLIPSIS to "ELLIPSIS",
                    TextOverflowSchema.VISIBLE to "VISIBLE"
                ),
                wire.names
            )
            assertEquals(TextOverflowSchema.entries, wire.decoded)
        }
    }
}

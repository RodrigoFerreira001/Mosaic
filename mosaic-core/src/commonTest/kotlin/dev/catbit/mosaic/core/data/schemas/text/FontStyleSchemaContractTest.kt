package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class FontStyleSchemaContractTest {

    @Test
    fun fontStyleSchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<FontStyleSchema>(),
        FontStyleSchema.entries,
        FontStyleSchema.NORMAL to "NORMAL",
        FontStyleSchema.ITALIC to "ITALIC"
    )
}

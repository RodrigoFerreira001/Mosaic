package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class TextAlignSchemaContractTest {

    @Test
    fun textAlignSchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<TextAlignSchema>(),
        TextAlignSchema.entries,
        TextAlignSchema.LEFT to "LEFT",
        TextAlignSchema.RIGHT to "RIGHT",
        TextAlignSchema.CENTER to "CENTER",
        TextAlignSchema.JUSTIFY to "JUSTIFY",
        TextAlignSchema.START to "START",
        TextAlignSchema.END to "END"
    )
}

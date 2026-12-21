package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class TextDecorationSchemaContractTest {

    @Test
    fun textDecorationSchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<TextDecorationSchema>(),
        TextDecorationSchema.entries,
        TextDecorationSchema.NONE to "NONE",
        TextDecorationSchema.UNDERLINE to "UNDERLINE",
        TextDecorationSchema.LINE_THROUGH to "LINE_THROUGH"
    )
}

package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class TextOverflowSchemaContractTest {

    @Test
    fun textOverflowSchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<TextOverflowSchema>(),
        TextOverflowSchema.entries,
        TextOverflowSchema.CLIP to "CLIP",
        TextOverflowSchema.ELLIPSIS to "ELLIPSIS",
        TextOverflowSchema.VISIBLE to "VISIBLE"
    )
}

package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class FontFamilySchemaContractTest {

    @Test
    fun fontFamilySchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<FontFamilySchema>(),
        FontFamilySchema.entries,
        FontFamilySchema.DEFAULT to "DEFAULT",
        FontFamilySchema.SERIF to "SERIF",
        FontFamilySchema.SANS_SERIF to "SANS_SERIF",
        FontFamilySchema.MONOSPACE to "MONOSPACE",
        FontFamilySchema.CURSIVE to "CURSIVE"
    )
}

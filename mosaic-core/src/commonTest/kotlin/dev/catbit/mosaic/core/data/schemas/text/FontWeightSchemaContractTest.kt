package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class FontWeightSchemaContractTest {

    @Test
    fun fontWeightSchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<FontWeightSchema>(),
        FontWeightSchema.entries,
        FontWeightSchema.THIN to "THIN",
        FontWeightSchema.EXTRA_LIGHT to "EXTRA_LIGHT",
        FontWeightSchema.LIGHT to "LIGHT",
        FontWeightSchema.NORMAL to "NORMAL",
        FontWeightSchema.MEDIUM to "MEDIUM",
        FontWeightSchema.SEMI_BOLD to "SEMI_BOLD",
        FontWeightSchema.BOLD to "BOLD",
        FontWeightSchema.EXTRA_BOLD to "EXTRA_BOLD",
        FontWeightSchema.BLACK to "BLACK"
    )
}

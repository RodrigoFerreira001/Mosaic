package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class FilterQualitySchemaContractTest {

    @Test
    fun filterQualitySchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<FilterQualitySchema>(),
        FilterQualitySchema.entries,
        FilterQualitySchema.NONE to "NONE",
        FilterQualitySchema.LOW to "LOW",
        FilterQualitySchema.MEDIUM to "MEDIUM",
        FilterQualitySchema.HIGH to "HIGH"
    )
}

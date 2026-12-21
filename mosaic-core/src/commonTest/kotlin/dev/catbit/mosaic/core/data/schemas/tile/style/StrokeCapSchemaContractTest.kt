package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class StrokeCapSchemaContractTest {

    @Test
    fun strokeCapSchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<StrokeCapSchema>(),
        StrokeCapSchema.entries,
        StrokeCapSchema.BUTT to "butt",
        StrokeCapSchema.ROUND to "round",
        StrokeCapSchema.SQUARE to "square"
    )
}

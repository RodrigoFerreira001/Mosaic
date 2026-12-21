package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class NavigationItemIconPositionSchemaContractTest {

    @Test
    fun navigationItemIconPositionSchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<NavigationItemIconPositionSchema>(),
        NavigationItemIconPositionSchema.entries,
        NavigationItemIconPositionSchema.TOP to "top",
        NavigationItemIconPositionSchema.START to "start"
    )
}

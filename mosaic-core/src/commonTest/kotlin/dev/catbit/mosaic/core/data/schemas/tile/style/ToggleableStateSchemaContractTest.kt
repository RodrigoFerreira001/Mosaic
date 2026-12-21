package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class ToggleableStateSchemaContractTest {

    @Test
    fun toggleableStateSchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<ToggleableStateSchema>(),
        ToggleableStateSchema.entries,
        ToggleableStateSchema.ON to "on",
        ToggleableStateSchema.OFF to "off",
        ToggleableStateSchema.INDETERMINATE to "indeterminate"
    )
}

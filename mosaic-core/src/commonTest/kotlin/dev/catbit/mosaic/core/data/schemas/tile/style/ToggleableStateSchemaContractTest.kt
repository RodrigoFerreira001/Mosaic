package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class ToggleableStateSchemaContractTest {

    @Test
    fun toggleableStateSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<ToggleableStateSchema>(), ToggleableStateSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    ToggleableStateSchema.ON to "on",
                    ToggleableStateSchema.OFF to "off",
                    ToggleableStateSchema.INDETERMINATE to "indeterminate"
                ),
                wire.names
            )
            assertEquals(ToggleableStateSchema.entries, wire.decoded)
        }
    }
}

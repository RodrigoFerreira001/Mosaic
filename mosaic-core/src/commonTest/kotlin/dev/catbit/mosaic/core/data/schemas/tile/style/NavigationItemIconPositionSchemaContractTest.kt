package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class NavigationItemIconPositionSchemaContractTest {

    @Test
    fun navigationItemIconPositionSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<NavigationItemIconPositionSchema>(), NavigationItemIconPositionSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    NavigationItemIconPositionSchema.TOP to "top",
                    NavigationItemIconPositionSchema.START to "start"
                ),
                wire.names
            )
            assertEquals(NavigationItemIconPositionSchema.entries, wire.decoded)
        }
    }
}

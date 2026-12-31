package dev.catbit.mosaic.core.data.schemas.navigation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

class DeepLinkSchemaContractTest {

    @Test
    fun deepLinkSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DeepLinkSchema(
                pattern = "pattern",
                route = persistentListOf(RouteStep(
                    screenId = "screenId",
                    navigatorId = "navigatorId",
                    arguments = persistentMapOf("key" to "value")
                ))
            )
        }

        val wire = whenever { Contract.roundTrip(DeepLinkSchema.serializer(), schema) }

        then {
            assertEquals(setOf("pattern", "route"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}

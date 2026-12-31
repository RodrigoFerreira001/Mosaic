package dev.catbit.mosaic.core.data.schemas.event.data

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class AccessModeSchemaContractTest {

    @Test
    fun batchTravelsWithEveryField() = testCase {
        val schema = given {
            AccessModeSchema.Batch(
                dataIds = persistentListOf("dataIds"),
                allowMissingData = true,
                unwrapValuesToList = true
            )
        }

        val wire = whenever { Contract.roundTrip(AccessModeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "dataIds", "allowMissingData", "unwrapValuesToList"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun singleTravelsWithEveryField() = testCase {
        val schema = given {
            AccessModeSchema.Single(
                dataId = "dataId"
            )
        }

        val wire = whenever { Contract.roundTrip(AccessModeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "dataId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}

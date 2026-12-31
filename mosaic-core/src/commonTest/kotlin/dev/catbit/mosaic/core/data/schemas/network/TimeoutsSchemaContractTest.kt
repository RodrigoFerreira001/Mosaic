package dev.catbit.mosaic.core.data.schemas.network

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class TimeoutsSchemaContractTest {

    @Test
    fun timeoutsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TimeoutsSchema(
                requestTimeoutMillis = 8L,
                connectTimeoutMillis = 9L,
                socketTimeoutMillis = 10L
            )
        }

        val wire = whenever { Contract.roundTrip(TimeoutsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("requestTimeoutMillis", "connectTimeoutMillis", "socketTimeoutMillis"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun timeoutsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(TimeoutsSchema.serializer(), payload) }

        then {
            assertEquals(
                TimeoutsSchema(
                    requestTimeoutMillis = null,
                    connectTimeoutMillis = null,
                    socketTimeoutMillis = null
                ),
                decoded
            )
        }
    }
}

package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.assertEquals
import kotlin.test.Test

class XhrTimeoutsTest {

    @Test
    fun onlyTheWholeRequestHasALimitWithinWhatTheBrowserTakes() = testCase {
        val limits = given {
            mapOf(
                null to 20_000,
                TimeoutsSchema(connectTimeoutMillis = 1, socketTimeoutMillis = 2) to 20_000,
                TimeoutsSchema(requestTimeoutMillis = 1_500) to 1_500,
                TimeoutsSchema(requestTimeoutMillis = 0) to 0,
                TimeoutsSchema(requestTimeoutMillis = -1) to 0,
                TimeoutsSchema(requestTimeoutMillis = Long.MAX_VALUE) to Int.MAX_VALUE
            )
        }

        forEachCase(limits) { (timeouts, limit) ->
            val millis = whenever { timeouts.toXhrTimeoutMillis() }

            then { assertEquals(limit, millis) }
        }
    }
}

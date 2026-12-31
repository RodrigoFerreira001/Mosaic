package dev.catbit.mosaic.server.builder.event.builders.networking

import dev.catbit.mosaic.core.data.schemas.event.events.networking.SendNetworkRequestEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SendNetworkRequestTimeoutsTest {

    private val serializer = MosaicSerializer()

    private fun roundTrip(event: SendNetworkRequestEventSchema) = serializer.json.decodeFromJsonElement(
        SendNetworkRequestEventSchema.serializer(),
        serializer.encodeEventToJsonElement(event)
    )

    private fun buildRequest(timeouts: TimeoutsSchema?) = EventSchemaBuilderScope()
        .apply {
            SendNetworkRequest(
                id = "request",
                trigger = EventTriggers.onClick(),
                url = "https://example.com",
                method = httpPut(),
                timeouts = timeouts
            )
        }
        .build()
        .single() as SendNetworkRequestEventSchema

    @Test
    fun `timeout builder maps every value`() = testCase {
        val result = whenever {
            timeout(
                    requestTimeoutMillis = 1,
                    connectTimeoutMillis = 2,
                    socketTimeoutMillis = 3
                )
        }

        then {
            assertEquals(TimeoutsSchema(
                    requestTimeoutMillis = 1,
                    connectTimeoutMillis = 2,
                    socketTimeoutMillis = 3
                ), result)
        }
    }

    @Test
    fun `timeouts survive a serialization round trip`() = testCase {
        val event = given {
            buildRequest(
                timeouts = timeout(
                    requestTimeoutMillis = 60_000,
                    socketTimeoutMillis = 60_000
                )
            )
        }

        val json = given { serializer.encodeEventToJsonElement(event) }

        val timeoutsJson = whenever { json.jsonObject.getValue("timeouts").jsonObject }

        then {
            assertEquals(60_000, timeoutsJson.getValue("requestTimeoutMillis").jsonPrimitive.long)
            assertEquals(60_000, timeoutsJson.getValue("socketTimeoutMillis").jsonPrimitive.long)
            assertEquals(event, roundTrip(event))
        }
    }

    @Test
    fun `missing timeouts decode as null`() = testCase {
        val event = whenever { buildRequest(timeouts = null) }

        then { assertNull(roundTrip(event).timeouts) }
    }
}

package dev.catbit.mosaic.core.data.schemas.event.events.networking

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class DownloadFileToMemoryEventSchemaContractTest {

    @Test
    fun downloadFileToMemoryEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DownloadFileToMemoryEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                url = "url",
                method = HttpMethod.QUERY,
                body = "any-body",
                headers = persistentMapOf("key" to "value"),
                timeouts = TimeoutsSchema(
                    requestTimeoutMillis = 8L,
                    connectTimeoutMillis = 9L,
                    socketTimeoutMillis = 10L
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "url", "method", "body", "headers", "timeouts"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun downloadFileToMemoryEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DownloadFileToMemory","id":"id","trigger":{"type":"OnClick"},"method":"QUERY"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                DownloadFileToMemoryEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    url = null,
                    method = HttpMethod.QUERY,
                    body = null,
                    headers = null,
                    timeouts = null
                ),
                decoded
            )
        }
    }
}

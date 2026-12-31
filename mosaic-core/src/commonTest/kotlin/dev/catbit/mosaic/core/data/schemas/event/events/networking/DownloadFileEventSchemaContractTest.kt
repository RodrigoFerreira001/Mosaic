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

class DownloadFileEventSchemaContractTest {

    @Test
    fun downloadFileEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DownloadFileEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                url = "url",
                method = HttpMethod.QUERY,
                body = "any-body",
                headers = persistentMapOf("key" to "value"),
                targetFileName = "targetFileName",
                mimeType = "mimeType",
                timeouts = TimeoutsSchema(
                    requestTimeoutMillis = 2L,
                    connectTimeoutMillis = 3L,
                    socketTimeoutMillis = 4L
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "url", "method", "body", "headers", "targetFileName", "mimeType", "timeouts"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun downloadFileEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DownloadFile","id":"id","trigger":{"type":"OnClick"},"method":"QUERY","targetFileName":"targetFileName"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                DownloadFileEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    url = null,
                    method = HttpMethod.QUERY,
                    body = null,
                    headers = null,
                    targetFileName = "targetFileName",
                    mimeType = null,
                    timeouts = null
                ),
                decoded
            )
        }
    }
}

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

class DownloadFileToDiskEventSchemaContractTest {

    @Test
    fun downloadFileToDiskEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DownloadFileToDiskEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                url = "url",
                method = HttpMethod.QUERY,
                body = "any-body",
                headers = persistentMapOf("key" to "value"),
                targetFileName = "targetFileName",
                timeouts = TimeoutsSchema(
                    requestTimeoutMillis = 5L,
                    connectTimeoutMillis = 6L,
                    socketTimeoutMillis = 7L
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "url", "method", "body", "headers", "targetFileName", "timeouts"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun downloadFileToDiskEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DownloadFileToDisk","id":"id","trigger":{"type":"OnClick"},"method":"QUERY","targetFileName":"targetFileName"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                DownloadFileToDiskEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    url = null,
                    method = HttpMethod.QUERY,
                    body = null,
                    headers = null,
                    targetFileName = "targetFileName",
                    timeouts = null
                ),
                decoded
            )
        }
    }
}

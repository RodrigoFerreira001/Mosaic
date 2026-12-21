package dev.catbit.mosaic.core.data.schemas.event.events.networking

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class DownloadFileToMemoryEventSchemaContractTest {

    @Test
    fun downloadFileToMemoryEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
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
        ),
        "type", "id", "trigger", "events", "url", "method", "body", "headers", "timeouts"
    )

    @Test
    fun downloadFileToMemoryEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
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
        """{"type":"DownloadFileToMemory","id":"id","trigger":{"type":"OnClick"},"method":"QUERY"}"""
    )
}

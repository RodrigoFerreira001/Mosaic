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

class DownloadFileEventSchemaContractTest {

    @Test
    fun downloadFileEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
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
        ),
        "type", "id", "trigger", "events", "url", "method", "body", "headers", "targetFileName", "mimeType", "timeouts"
    )

    @Test
    fun downloadFileEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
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
        """{"type":"DownloadFile","id":"id","trigger":{"type":"OnClick"},"method":"QUERY","targetFileName":"targetFileName"}"""
    )
}

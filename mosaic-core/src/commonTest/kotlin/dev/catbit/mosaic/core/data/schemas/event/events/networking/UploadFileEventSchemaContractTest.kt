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

class UploadFileEventSchemaContractTest {

    @Test
    fun uploadFileEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        UploadFileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            url = "url",
            method = HttpMethod.QUERY,
            headers = persistentMapOf("key" to "value"),
            contentType = "contentType",
            timeouts = TimeoutsSchema(
                requestTimeoutMillis = 5L,
                connectTimeoutMillis = 6L,
                socketTimeoutMillis = 7L
            )
        ),
        "type", "id", "trigger", "events", "url", "method", "headers", "contentType", "timeouts"
    )

    @Test
    fun uploadFileEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        UploadFileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            url = null,
            method = HttpMethod.QUERY,
            headers = null,
            contentType = null,
            timeouts = null
        ),
        """{"type":"UploadFile","id":"id","trigger":{"type":"OnClick"},"method":"QUERY"}"""
    )
}

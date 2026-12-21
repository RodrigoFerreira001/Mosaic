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

class SendNetworkRequestEventSchemaContractTest {

    @Test
    fun sendNetworkRequestEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        SendNetworkRequestEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            url = "url",
            method = HttpMethod.QUERY,
            body = "any-body",
            headers = persistentMapOf("key" to "value"),
            timeouts = TimeoutsSchema(
                requestTimeoutMillis = 2L,
                connectTimeoutMillis = 3L,
                socketTimeoutMillis = 4L
            )
        ),
        "type", "id", "trigger", "events", "url", "method", "body", "headers", "timeouts"
    )

    @Test
    fun sendNetworkRequestEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        SendNetworkRequestEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            url = null,
            method = HttpMethod.QUERY,
            body = null,
            headers = null,
            timeouts = null
        ),
        """{"type":"SendNetworkRequest","id":"id","trigger":{"type":"OnClick"},"method":"QUERY"}"""
    )
}

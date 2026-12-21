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

class DownloadFileToDiskEventSchemaContractTest {

    @Test
    fun downloadFileToDiskEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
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
        ),
        "type", "id", "trigger", "events", "url", "method", "body", "headers", "targetFileName", "timeouts"
    )

    @Test
    fun downloadFileToDiskEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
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
        """{"type":"DownloadFileToDisk","id":"id","trigger":{"type":"OnClick"},"method":"QUERY","targetFileName":"targetFileName"}"""
    )
}

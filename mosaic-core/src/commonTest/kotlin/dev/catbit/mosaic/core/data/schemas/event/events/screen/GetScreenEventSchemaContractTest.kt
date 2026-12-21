package dev.catbit.mosaic.core.data.schemas.event.events.screen

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class GetScreenEventSchemaContractTest {

    @Test
    fun getScreenEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        GetScreenEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            method = HttpMethod.QUERY,
            body = "any-body",
            headers = persistentMapOf("key" to "value"),
            timeouts = TimeoutsSchema(
                requestTimeoutMillis = 4L,
                connectTimeoutMillis = 5L,
                socketTimeoutMillis = 6L
            ),
            sendNavigationData = false,
            navigationDataKeys = persistentListOf("navigationDataKeys")
        ),
        "type", "id", "trigger", "events", "method", "body", "headers", "timeouts", "sendNavigationData", "navigationDataKeys"
    )

    @Test
    fun getScreenEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        GetScreenEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            method = HttpMethod.GET,
            body = null,
            headers = null,
            timeouts = null,
            sendNavigationData = true,
            navigationDataKeys = null
        ),
        """{"type":"GetScreen","id":"id","trigger":{"type":"OnClick"}}"""
    )
}

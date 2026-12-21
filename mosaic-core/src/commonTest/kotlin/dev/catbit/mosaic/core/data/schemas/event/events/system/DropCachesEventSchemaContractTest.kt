package dev.catbit.mosaic.core.data.schemas.event.events.system

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DropCachesEventSchemaContractTest {

    @Test
    fun dropCachesEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        DropCachesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            dropScreensCache = true,
            dropInitialGraphCache = true,
            dropVersionCache = true
        ),
        "type", "id", "trigger", "events", "dropScreensCache", "dropInitialGraphCache", "dropVersionCache"
    )

    @Test
    fun dropCachesEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        DropCachesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            dropScreensCache = true,
            dropInitialGraphCache = true,
            dropVersionCache = true
        ),
        """{"type":"DropCaches","id":"id","trigger":{"type":"OnClick"},"dropScreensCache":true,"dropInitialGraphCache":true,"dropVersionCache":true}"""
    )
}

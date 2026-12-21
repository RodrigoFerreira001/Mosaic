package dev.catbit.mosaic.core.data.schemas.event.events.system

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class OpenExternalLinkEventSchemaContractTest {

    @Test
    fun openExternalLinkEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        OpenExternalLinkEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            url = "url"
        ),
        "type", "id", "trigger", "events", "url"
    )

    @Test
    fun openExternalLinkEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        OpenExternalLinkEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            url = "url"
        ),
        """{"type":"OpenExternalLink","id":"id","trigger":{"type":"OnClick"},"url":"url"}"""
    )
}

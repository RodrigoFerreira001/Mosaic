package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class TransformDataEventSchemaContractTest {

    @Test
    fun transformDataEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        TransformDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            template = "any-template",
            applyPerItem = true
        ),
        "type", "id", "trigger", "events", "template", "applyPerItem"
    )

    @Test
    fun transformDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        TransformDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            template = "any-template",
            applyPerItem = false
        ),
        """{"type":"TransformData","id":"id","trigger":{"type":"OnClick"},"template":"any-template"}"""
    )
}

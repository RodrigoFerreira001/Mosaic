package dev.catbit.mosaic.core.data.schemas.event.events.animation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class SeekAnimationEventSchemaContractTest {

    @Test
    fun seekAnimationEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        SeekAnimationEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            tileId = "tileId",
            fraction = 0.25f
        ),
        "type", "id", "trigger", "events", "tileId", "fraction"
    )

    @Test
    fun seekAnimationEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        SeekAnimationEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            tileId = "tileId",
            fraction = 0.375f
        ),
        """{"type":"SeekAnimation","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId","fraction":0.375}"""
    )
}

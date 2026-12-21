package dev.catbit.mosaic.core.data.schemas.event.events.animation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class PauseAnimationEventSchemaContractTest {

    @Test
    fun pauseAnimationEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        PauseAnimationEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            tileId = "tileId"
        ),
        "type", "id", "trigger", "events", "tileId"
    )

    @Test
    fun pauseAnimationEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        PauseAnimationEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            tileId = "tileId"
        ),
        """{"type":"PauseAnimation","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId"}"""
    )
}

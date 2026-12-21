package dev.catbit.mosaic.core.data.schemas.event.events.animation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class PlayAnimationEventSchemaContractTest {

    @Test
    fun playAnimationEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        PlayAnimationEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            tileId = "tileId",
            fromStart = false,
            reverse = true,
            speed = 0.125f
        ),
        "type", "id", "trigger", "events", "tileId", "fromStart", "reverse", "speed"
    )

    @Test
    fun playAnimationEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        PlayAnimationEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            tileId = "tileId",
            fromStart = true,
            reverse = false,
            speed = 1.0f
        ),
        """{"type":"PlayAnimation","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId"}"""
    )
}

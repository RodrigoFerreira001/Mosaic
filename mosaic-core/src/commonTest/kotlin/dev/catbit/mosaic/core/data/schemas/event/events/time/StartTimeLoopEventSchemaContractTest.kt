package dev.catbit.mosaic.core.data.schemas.event.events.time

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class StartTimeLoopEventSchemaContractTest {

    @Test
    fun startTimeLoopEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        StartTimeLoopEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            timeData = StartTimeLoopEventSchema.TimeData.Milliseconds(
                delay = 3L
            )
        ),
        "type", "id", "trigger", "events", "timeData"
    )

    @Test
    fun startTimeLoopEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        StartTimeLoopEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            timeData = StartTimeLoopEventSchema.TimeData.Milliseconds(
                delay = 4L
            )
        ),
        """{"type":"StartTimeLoop","id":"id","trigger":{"type":"OnClick"},"timeData":{"type":"Milliseconds","delay":4}}"""
    )

    @Test
    fun timeDataMillisecondsTravelsWithEveryField() = Contract.assertRoundTrip(
        StartTimeLoopEventSchema.TimeData.serializer(),
        StartTimeLoopEventSchema.TimeData.Milliseconds(
            delay = 5L
        ),
        "type", "delay"
    )

    @Test
    fun timeDataSecondsTravelsWithEveryField() = Contract.assertRoundTrip(
        StartTimeLoopEventSchema.TimeData.serializer(),
        StartTimeLoopEventSchema.TimeData.Seconds(
            delay = 6
        ),
        "type", "delay"
    )
}

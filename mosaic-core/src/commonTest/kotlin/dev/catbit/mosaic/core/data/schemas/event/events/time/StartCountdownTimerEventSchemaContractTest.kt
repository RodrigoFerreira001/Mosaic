package dev.catbit.mosaic.core.data.schemas.event.events.time

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class StartCountdownTimerEventSchemaContractTest {

    @Test
    fun startCountdownTimerEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        StartCountdownTimerEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            timerData = StartCountdownTimerEventSchema.TimerData.Milliseconds(
                initial = 4L,
                step = 5L
            )
        ),
        "type", "id", "trigger", "events", "timerData"
    )

    @Test
    fun startCountdownTimerEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        StartCountdownTimerEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            timerData = StartCountdownTimerEventSchema.TimerData.Milliseconds(
                initial = 6L,
                step = 7L
            )
        ),
        """{"type":"StartCountdownTimer","id":"id","trigger":{"type":"OnClick"},"timerData":{"type":"Milliseconds","initial":6,"step":7}}"""
    )

    @Test
    fun timerDataMillisecondsTravelsWithEveryField() = Contract.assertRoundTrip(
        StartCountdownTimerEventSchema.TimerData.serializer(),
        StartCountdownTimerEventSchema.TimerData.Milliseconds(
            initial = 8L,
            step = 9L
        ),
        "type", "initial", "step"
    )

    @Test
    fun timerDataSecondsTravelsWithEveryField() = Contract.assertRoundTrip(
        StartCountdownTimerEventSchema.TimerData.serializer(),
        StartCountdownTimerEventSchema.TimerData.Seconds(
            initial = 10,
            step = 2
        ),
        "type", "initial", "step"
    )
}

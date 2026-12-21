package dev.catbit.mosaic.core.data.schemas.event.events.screen

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ChangeScreenStateEventSchemaContractTest {

    @Test
    fun changeScreenStateEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        ChangeScreenStateEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            state = ChangeScreenStateEventSchema.State.Failure
        ),
        "type", "id", "trigger", "events", "state"
    )

    @Test
    fun changeScreenStateEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        ChangeScreenStateEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            state = ChangeScreenStateEventSchema.State.Failure
        ),
        """{"type":"ChangeScreenState","id":"id","trigger":{"type":"OnClick"},"state":{"type":"Failure"}}"""
    )

    @Test
    fun stateSuccessTravelsWithEveryField() = Contract.assertRoundTrip(
        ChangeScreenStateEventSchema.State.serializer(),
        ChangeScreenStateEventSchema.State.Success(
            data = ChangeScreenStateEventSchema.State.Success.ScreenData(
                tiles = persistentListOf(Contract.tile),
                navigationDrawerTiles = persistentListOf(Contract.tile),
                events = persistentListOf(Contract.event)
            )
        ),
        "type", "data"
    )

    @Test
    fun stateSuccessFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ChangeScreenStateEventSchema.State.serializer(),
        ChangeScreenStateEventSchema.State.Success(
            data = null
        ),
        """{"type":"Success"}"""
    )

    @Test
    fun stateSuccessScreenDataTravelsWithEveryField() = Contract.assertRoundTrip(
        ChangeScreenStateEventSchema.State.Success.ScreenData.serializer(),
        ChangeScreenStateEventSchema.State.Success.ScreenData(
            tiles = persistentListOf(Contract.tile),
            navigationDrawerTiles = persistentListOf(Contract.tile),
            events = persistentListOf(Contract.event)
        ),
        "tiles", "navigationDrawerTiles", "events"
    )

    @Test
    fun stateSuccessScreenDataFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ChangeScreenStateEventSchema.State.Success.ScreenData.serializer(),
        ChangeScreenStateEventSchema.State.Success.ScreenData(
            tiles = persistentListOf(Contract.tile),
            navigationDrawerTiles = null,
            events = null
        ),
        """{"tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}]}"""
    )
}

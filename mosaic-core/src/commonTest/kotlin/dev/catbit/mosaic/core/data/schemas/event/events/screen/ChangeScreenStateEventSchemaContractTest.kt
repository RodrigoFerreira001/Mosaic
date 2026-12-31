package dev.catbit.mosaic.core.data.schemas.event.events.screen

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ChangeScreenStateEventSchemaContractTest {

    @Test
    fun changeScreenStateEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ChangeScreenStateEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                state = ChangeScreenStateEventSchema.State.Failure
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "state"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun changeScreenStateEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ChangeScreenState","id":"id","trigger":{"type":"OnClick"},"state":{"type":"Failure"}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                ChangeScreenStateEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    state = ChangeScreenStateEventSchema.State.Failure
                ),
                decoded
            )
        }
    }

    @Test
    fun stateSuccessTravelsWithEveryField() = testCase {
        val schema = given {
            ChangeScreenStateEventSchema.State.Success(
                data = ChangeScreenStateEventSchema.State.Success.ScreenData(
                    tiles = persistentListOf(Contract.tile),
                    navigationDrawerTiles = persistentListOf(Contract.tile),
                    events = persistentListOf(Contract.event)
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ChangeScreenStateEventSchema.State.serializer(), schema) }

        then {
            assertEquals(setOf("type", "data"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun stateSuccessFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Success"}""" }

        val decoded = whenever { Contract.decode(ChangeScreenStateEventSchema.State.serializer(), payload) }

        then {
            assertEquals(
                ChangeScreenStateEventSchema.State.Success(
                    data = null
                ),
                decoded
            )
        }
    }

    @Test
    fun stateSuccessScreenDataTravelsWithEveryField() = testCase {
        val schema = given {
            ChangeScreenStateEventSchema.State.Success.ScreenData(
                tiles = persistentListOf(Contract.tile),
                navigationDrawerTiles = persistentListOf(Contract.tile),
                events = persistentListOf(Contract.event)
            )
        }

        val wire = whenever { Contract.roundTrip(ChangeScreenStateEventSchema.State.Success.ScreenData.serializer(), schema) }

        then {
            assertEquals(setOf("tiles", "navigationDrawerTiles", "events"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun stateSuccessScreenDataFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}]}""" }

        val decoded = whenever { Contract.decode(ChangeScreenStateEventSchema.State.Success.ScreenData.serializer(), payload) }

        then {
            assertEquals(
                ChangeScreenStateEventSchema.State.Success.ScreenData(
                    tiles = persistentListOf(Contract.tile),
                    navigationDrawerTiles = null,
                    events = null
                ),
                decoded
            )
        }
    }
}

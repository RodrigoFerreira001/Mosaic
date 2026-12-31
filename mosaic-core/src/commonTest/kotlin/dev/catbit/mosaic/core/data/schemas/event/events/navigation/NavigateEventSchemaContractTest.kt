package dev.catbit.mosaic.core.data.schemas.event.events.navigation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class NavigateEventSchemaContractTest {

    @Test
    fun navigateEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            NavigateEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                destination = "destination",
                navigatorId = "navigatorId",
                popUpTo = NavigateEventSchema.PopUpTo(
                    destination = "destination",
                    inclusive = true
                ),
                launchSingleTop = false,
                data = persistentMapOf("key" to "any-value")
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "destination", "navigatorId", "popUpTo", "launchSingleTop", "data"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun navigateEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Navigate","id":"id","trigger":{"type":"OnClick"},"destination":"destination","navigatorId":"navigatorId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                NavigateEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    destination = "destination",
                    navigatorId = "navigatorId",
                    popUpTo = null,
                    launchSingleTop = true,
                    data = null
                ),
                decoded
            )
        }
    }

    @Test
    fun popUpToTravelsWithEveryField() = testCase {
        val schema = given {
            NavigateEventSchema.PopUpTo(
                destination = "destination",
                inclusive = true
            )
        }

        val wire = whenever { Contract.roundTrip(NavigateEventSchema.PopUpTo.serializer(), schema) }

        then {
            assertEquals(setOf("destination", "inclusive"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}

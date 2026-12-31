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

class NavigateClearingStackEventSchemaContractTest {

    @Test
    fun navigateClearingStackEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            NavigateClearingStackEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                destination = "destination",
                navigatorId = "navigatorId",
                launchSingleTop = false,
                data = persistentMapOf("key" to "any-value")
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "destination", "navigatorId", "launchSingleTop", "data"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun navigateClearingStackEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"NavigateClearingStack","id":"id","trigger":{"type":"OnClick"},"destination":"destination","navigatorId":"navigatorId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                NavigateClearingStackEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    destination = "destination",
                    navigatorId = "navigatorId",
                    launchSingleTop = true,
                    data = null
                ),
                decoded
            )
        }
    }
}

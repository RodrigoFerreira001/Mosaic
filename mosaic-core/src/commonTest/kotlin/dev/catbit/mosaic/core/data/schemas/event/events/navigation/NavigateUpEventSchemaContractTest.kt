package dev.catbit.mosaic.core.data.schemas.event.events.navigation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class NavigateUpEventSchemaContractTest {

    @Test
    fun navigateUpEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            NavigateUpEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                navigatorId = "navigatorId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "navigatorId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun navigateUpEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"NavigateUp","id":"id","trigger":{"type":"OnClick"},"navigatorId":"navigatorId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                NavigateUpEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    navigatorId = "navigatorId"
                ),
                decoded
            )
        }
    }
}

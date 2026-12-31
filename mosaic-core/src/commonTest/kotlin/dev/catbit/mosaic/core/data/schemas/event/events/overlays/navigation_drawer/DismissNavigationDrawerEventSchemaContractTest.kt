package dev.catbit.mosaic.core.data.schemas.event.events.overlays.navigation_drawer

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DismissNavigationDrawerEventSchemaContractTest {

    @Test
    fun dismissNavigationDrawerEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DismissNavigationDrawerEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event)
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun dismissNavigationDrawerEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DismissNavigationDrawer","id":"id","trigger":{"type":"OnClick"}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                DismissNavigationDrawerEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null
                ),
                decoded
            )
        }
    }
}

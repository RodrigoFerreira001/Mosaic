package dev.catbit.mosaic.core.data.schemas.event.events.menu

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ToggleMenuEventSchemaContractTest {

    @Test
    fun toggleMenuEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ToggleMenuEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                menuId = "menuId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "menuId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun toggleMenuEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ToggleMenu","id":"id","trigger":{"type":"OnClick"},"menuId":"menuId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                ToggleMenuEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    menuId = "menuId"
                ),
                decoded
            )
        }
    }
}

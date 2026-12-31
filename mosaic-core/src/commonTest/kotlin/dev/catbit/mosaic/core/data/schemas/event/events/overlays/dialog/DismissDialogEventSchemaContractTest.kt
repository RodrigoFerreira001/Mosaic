package dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DismissDialogEventSchemaContractTest {

    @Test
    fun dismissDialogEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DismissDialogEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                dialogId = "dialogId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "dialogId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun dismissDialogEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DismissDialog","id":"id","trigger":{"type":"OnClick"},"dialogId":"dialogId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                DismissDialogEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    dialogId = "dialogId"
                ),
                decoded
            )
        }
    }
}

package dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DismissModalBottomSheetEventSchemaContractTest {

    @Test
    fun dismissModalBottomSheetEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DismissModalBottomSheetEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                modalBottomSheetId = "modalBottomSheetId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "modalBottomSheetId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun dismissModalBottomSheetEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DismissModalBottomSheet","id":"id","trigger":{"type":"OnClick"},"modalBottomSheetId":"modalBottomSheetId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                DismissModalBottomSheetEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    modalBottomSheetId = "modalBottomSheetId"
                ),
                decoded
            )
        }
    }
}

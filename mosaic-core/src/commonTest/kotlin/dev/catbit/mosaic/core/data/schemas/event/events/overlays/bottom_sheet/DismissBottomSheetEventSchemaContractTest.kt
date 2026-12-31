package dev.catbit.mosaic.core.data.schemas.event.events.overlays.bottom_sheet

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DismissBottomSheetEventSchemaContractTest {

    @Test
    fun dismissBottomSheetEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DismissBottomSheetEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                bottomSheetId = "bottomSheetId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "bottomSheetId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun dismissBottomSheetEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DismissBottomSheet","id":"id","trigger":{"type":"OnClick"},"bottomSheetId":"bottomSheetId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                DismissBottomSheetEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    bottomSheetId = "bottomSheetId"
                ),
                decoded
            )
        }
    }
}

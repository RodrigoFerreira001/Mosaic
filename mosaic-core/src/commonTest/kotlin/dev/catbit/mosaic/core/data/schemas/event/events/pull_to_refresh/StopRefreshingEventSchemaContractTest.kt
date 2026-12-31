package dev.catbit.mosaic.core.data.schemas.event.events.pull_to_refresh

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class StopRefreshingEventSchemaContractTest {

    @Test
    fun stopRefreshingEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            StopRefreshingEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                tileId = "tileId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "tileId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun stopRefreshingEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"StopRefreshing","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                StopRefreshingEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    tileId = "tileId"
                ),
                decoded
            )
        }
    }
}

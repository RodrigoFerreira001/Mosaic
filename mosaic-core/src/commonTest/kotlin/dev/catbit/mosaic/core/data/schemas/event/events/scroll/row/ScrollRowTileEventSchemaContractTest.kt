package dev.catbit.mosaic.core.data.schemas.event.events.scroll.row

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ScrollRowTileEventSchemaContractTest {

    @Test
    fun scrollRowTileEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ScrollRowTileEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                tileId = "tileId",
                where = ScrollRowTileEventSchema.Where.End,
                smoothly = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "tileId", "where", "smoothly"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun scrollRowTileEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ScrollRow","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId","where":{"type":"End"},"smoothly":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                ScrollRowTileEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    tileId = "tileId",
                    where = ScrollRowTileEventSchema.Where.End,
                    smoothly = true
                ),
                decoded
            )
        }
    }

    @Test
    fun whereToTravelsWithEveryField() = testCase {
        val schema = given {
            ScrollRowTileEventSchema.Where.To(
                index = 2
            )
        }

        val wire = whenever { Contract.roundTrip(ScrollRowTileEventSchema.Where.serializer(), schema) }

        then {
            assertEquals(setOf("type", "index"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}

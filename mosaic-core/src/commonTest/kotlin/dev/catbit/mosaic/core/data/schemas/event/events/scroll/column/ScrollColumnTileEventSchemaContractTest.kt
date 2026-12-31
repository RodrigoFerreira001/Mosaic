package dev.catbit.mosaic.core.data.schemas.event.events.scroll.column

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ScrollColumnTileEventSchemaContractTest {

    @Test
    fun scrollColumnTileEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ScrollColumnTileEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                tileId = "tileId",
                where = ScrollColumnTileEventSchema.Where.Bottom,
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
    fun scrollColumnTileEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ScrollColumn","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId","where":{"type":"Bottom"},"smoothly":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                ScrollColumnTileEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    tileId = "tileId",
                    where = ScrollColumnTileEventSchema.Where.Bottom,
                    smoothly = true
                ),
                decoded
            )
        }
    }

    @Test
    fun whereToTravelsWithEveryField() = testCase {
        val schema = given {
            ScrollColumnTileEventSchema.Where.To(
                index = 10
            )
        }

        val wire = whenever { Contract.roundTrip(ScrollColumnTileEventSchema.Where.serializer(), schema) }

        then {
            assertEquals(setOf("type", "index"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}

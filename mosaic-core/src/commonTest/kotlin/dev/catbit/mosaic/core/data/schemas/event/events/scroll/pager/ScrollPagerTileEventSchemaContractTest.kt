package dev.catbit.mosaic.core.data.schemas.event.events.scroll.pager

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ScrollPagerTileEventSchemaContractTest {

    @Test
    fun scrollPagerTileEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ScrollPagerTileEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                tileId = "tileId",
                where = ScrollPagerTileEventSchema.Where.Begin,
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
    fun scrollPagerTileEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ScrollPager","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId","where":{"type":"Begin"},"smoothly":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                ScrollPagerTileEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    tileId = "tileId",
                    where = ScrollPagerTileEventSchema.Where.Begin,
                    smoothly = true
                ),
                decoded
            )
        }
    }
}

package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ReloadLazyTilesEventSchemaContractTest {

    @Test
    fun reloadLazyTilesEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ReloadLazyTilesEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                lazyTileId = "lazyTileId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "lazyTileId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun reloadLazyTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ReloadLazyTiles","id":"id","trigger":{"type":"OnClick"},"lazyTileId":"lazyTileId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                ReloadLazyTilesEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    lazyTileId = "lazyTileId"
                ),
                decoded
            )
        }
    }
}

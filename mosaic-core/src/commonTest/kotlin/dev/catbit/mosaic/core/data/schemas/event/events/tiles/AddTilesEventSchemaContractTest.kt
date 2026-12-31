package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class AddTilesEventSchemaContractTest {

    @Test
    fun addTilesEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            AddTilesEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                groupingTileId = "groupingTileId",
                tiles = persistentListOf(Contract.tile),
                position = AddTilesEventSchema.InsertionPosition.AfterTile(
                    tileId = "tileId"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "groupingTileId", "tiles", "position"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun addTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"AddTiles","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"position":{"type":"AfterTile","tileId":"tileId"}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                AddTilesEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    groupingTileId = "groupingTileId",
                    tiles = persistentListOf(Contract.tile),
                    position = AddTilesEventSchema.InsertionPosition.AfterTile(
                        tileId = "tileId"
                    )
                ),
                decoded
            )
        }
    }

    @Test
    fun insertionPositionBeforeTileTravelsWithEveryField() = testCase {
        val schema = given {
            AddTilesEventSchema.InsertionPosition.BeforeTile(
                tileId = "tileId"
            )
        }

        val wire = whenever { Contract.roundTrip(AddTilesEventSchema.InsertionPosition.serializer(), schema) }

        then {
            assertEquals(setOf("type", "tileId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun insertionPositionAfterTileTravelsWithEveryField() = testCase {
        val schema = given {
            AddTilesEventSchema.InsertionPosition.AfterTile(
                tileId = "tileId"
            )
        }

        val wire = whenever { Contract.roundTrip(AddTilesEventSchema.InsertionPosition.serializer(), schema) }

        then {
            assertEquals(setOf("type", "tileId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun insertionPositionAtIndexTravelsWithEveryField() = testCase {
        val schema = given {
            AddTilesEventSchema.InsertionPosition.AtIndex(
                index = 3
            )
        }

        val wire = whenever { Contract.roundTrip(AddTilesEventSchema.InsertionPosition.serializer(), schema) }

        then {
            assertEquals(setOf("type", "index"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}

package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles

import dev.catbit.mosaic.client.test.support.SchemaSamples
import dev.catbit.mosaic.client.test.support.addTilesEvent
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.triggerEvent
import dev.catbit.mosaic.core.data.schemas.event.events.event.UpdateEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.ExperimentalSerializationApi
import kotlin.test.Test
import kotlin.test.assertEquals

/** What holds for every registered tile on a screen. A new tile is covered as soon as it is registered. */
@OptIn(ExperimentalSerializationApi::class)
class DeclaredTilesTest {

    @Test
    fun aTileKeepsItsDataWhenOneOfItsEventsChanges() = eventTest { harness ->
        forEachCase(MosaicSerializer.defaultTileSerializers.values.associateBy { it.descriptor.serialName }) { (name, tile) ->
            fun declared(changed: Boolean): TileSchema = SchemaSamples(
                event = triggerEvent("inner $name", if (changed) "after" else "before").copy(events = persistentListOf()),
                tile = checkbox("inner $name tile", events = emptyList())
            ).of(tile)

            given { harness.run(addTilesEvent("add", "group", column("host $name", declared(changed = false)))) }

            whenever {
                harness.run(
                    UpdateEventsEventSchema(
                        "updateEvents", EventTriggers.onClick(), null,
                        persistentListOf(UpdateEventsEventSchema.Update("inner $name", mapOf("eventId" to "after")))
                    )
                )
            }

            then { assertEquals<List<TileSchema>?>(listOf(declared(changed = true)), (harness.screen.find("host $name") as ColumnTileSchema).tiles) }
        }
    }
}

package dev.catbit.mosaic.client.ui.sdui.implementations.event.events

import dev.catbit.mosaic.client.test.support.SchemaSamples
import dev.catbit.mosaic.client.test.support.addTilesEvent
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.triggerEvent
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.UpdateEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.ExperimentalSerializationApi
import kotlin.test.Test
import kotlin.test.assertEquals

/** What holds for every registered event once a tile declares it. A new event is covered as soon as it is registered. */
@OptIn(ExperimentalSerializationApi::class)
class DeclaredEventsTest {

    @Test
    fun anEventKeepsItsDataWhenTheEventsAndTilesItHoldsChange() = eventTest { harness ->
        forEachCase(MosaicSerializer.defaultEventSerializers.values.associateBy { it.descriptor.serialName }) { (name, event) ->
            fun declared(changed: Boolean): EventSchema = SchemaSamples(
                event = triggerEvent("inner $name", if (changed) "after" else "before").copy(events = persistentListOf()),
                tile = checkbox("inner $name tile", changed, emptyList())
            ).of(event)

            given { harness.run(addTilesEvent("add", "group", column("host $name", events = listOf(declared(changed = false))))) }

            whenever {
                harness.run(
                    UpdateEventsEventSchema(
                        "updateEvents", EventTriggers.onClick(), null,
                        persistentListOf(UpdateEventsEventSchema.Update("inner $name", mapOf("eventId" to "after")))
                    ),
                    UpdateTilesEventSchema(
                        "updateTiles", EventTriggers.onClick(), null,
                        persistentListOf(Update("inner $name tile", UpdateData.Inline(mapOf("checked" to true))))
                    )
                )
            }

            then { assertEquals<List<EventSchema>?>(listOf(declared(changed = true)), harness.screen.find("host $name")?.events) }
        }
    }
}

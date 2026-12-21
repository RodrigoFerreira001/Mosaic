package dev.catbit.mosaic.server.builder.tile.builders.system

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.system.SystemBroadcastListenerTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class SystemTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun systemBroadcastListenerPutsEveryParameterInItsField() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            SystemBroadcastListenerTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                tiles = TileSchemaBuilderScope().apply(tiles).build()
            ),
            single {
                SystemBroadcastListener(
                    id = "t",
                    events = events,
                    style = style,
                    searchableTerms = terms,
                    visibility = gone(),
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun systemBroadcastListenerWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            SystemBroadcastListenerTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                tiles = TileSchemaBuilderScope().apply(tiles).build()
            ),
            single { SystemBroadcastListener(id = "t", tiles = tiles) }
        )
    }
}

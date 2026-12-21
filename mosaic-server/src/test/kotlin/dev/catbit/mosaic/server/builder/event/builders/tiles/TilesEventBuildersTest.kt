package dev.catbit.mosaic.server.builder.event.builders.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema.InsertionPosition
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.CheckIfTileContainsChildrenEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.GetTileChildrenCountEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.ReloadLazyTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.RemoveTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.ReplaceTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.WipeTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.divider.HorizontalDivider
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TilesEventBuildersTest {

    private fun build(block: EventSchemaBuilderScope.() -> Unit) = EventSchemaBuilderScope().apply(block).build()

    private val child = TriggerEventEventSchema(id = "next", trigger = EventTriggers.onSuccess(), events = persistentListOf(), eventId = "save")

    private val children: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
    }

    private val lines: TileSchemaBuilderScope.() -> Unit = {
        HorizontalDivider(id = "first")
        HorizontalDivider(id = "second")
    }

    private val builtLines = TileSchemaBuilderScope().apply(lines).build()

    @Test
    fun addTilesCarriesEveryParameterWithTheTilesInOrder() {
        assertEquals(
            listOf<EventSchema>(
                AddTilesEventSchema(
                    id = "add",
                    trigger = EventTriggers.onClick(),
                    events = persistentListOf(child),
                    groupingTileId = "list",
                    tiles = builtLines,
                    position = InsertionPosition.AtIndex(2)
                )
            ),
            build { AddTiles(id = "add", trigger = EventTriggers.onClick(), groupingTileId = "list", position = insertAtIndex(2), events = children, tiles = lines) }
        )
        assertEquals(listOf("first", "second"), builtLines.map { it.id })
    }

    @Test
    fun addTilesInsertsAtTheEndByDefault() {
        val event = build { AddTiles(trigger = EventTriggers.onClick(), groupingTileId = "list", tiles = lines) }.single() as AddTilesEventSchema

        assertEquals(InsertionPosition.End, event.position)
        assertEquals<List<EventSchema>?>(emptyList(), event.events)
    }

    @Test
    fun everyInsertionPositionHelperBuildsItsPosition() {
        listOf(
            insertAtStart() to InsertionPosition.Start,
            insertAtEnd() to InsertionPosition.End,
            insertBeforeTile("a") to InsertionPosition.BeforeTile("a"),
            insertAfterTile("b") to InsertionPosition.AfterTile("b"),
            insertAtIndex(3) to InsertionPosition.AtIndex(3)
        ).forEach { (built, expected) -> assertEquals<InsertionPosition>(expected, built) }
    }

    @Test
    fun theTileEventsCarryEveryParameter() {
        assertEquals(
            listOf<EventSchema>(
                CheckIfTileContainsChildrenEventSchema(id = "check", trigger = EventTriggers.onClick(), events = persistentListOf(child), groupingTileId = "list", childrenIds = persistentListOf("a", "b")),
                GetTileChildrenCountEventSchema(id = "count", trigger = EventTriggers.onClick(), events = persistentListOf(child), groupingTileId = "grid"),
                ReloadLazyTilesEventSchema(id = "reload", trigger = EventTriggers.onClick(), events = persistentListOf(child), lazyTileId = "feed"),
                RemoveTilesEventSchema(id = "remove", trigger = EventTriggers.onClick(), events = persistentListOf(child), groupingTileId = "column", tileIds = persistentListOf("c", "d")),
                ReplaceTilesEventSchema(id = "replace", trigger = EventTriggers.onClick(), events = persistentListOf(child), groupingTileId = "row", tiles = builtLines),
                WipeTilesEventSchema(id = "wipe", trigger = EventTriggers.onClick(), events = persistentListOf(child), groupingTileId = "box")
            ),
            build {
                CheckIfTileContainsChildren(id = "check", trigger = EventTriggers.onClick(), events = children, groupingTileId = "list", childrenIds = listOf("a", "b"))
                GetTileChildrenCount(id = "count", trigger = EventTriggers.onClick(), events = children, groupingTileId = "grid")
                ReloadLazyTiles(id = "reload", trigger = EventTriggers.onClick(), events = children, lazyTileId = "feed")
                RemoveTiles(id = "remove", trigger = EventTriggers.onClick(), events = children, groupingTileId = "column", tileIds = listOf("c", "d"))
                ReplaceTiles(id = "replace", trigger = EventTriggers.onClick(), events = children, groupingTileId = "row", tiles = lines)
                WipeTiles(id = "wipe", trigger = EventTriggers.onClick(), events = children, groupingTileId = "box")
            }
        )
    }

    @Test
    fun updateTilesKeepsEveryUpdateInOrder() {
        assertEquals(
            listOf<EventSchema>(
                UpdateTilesEventSchema(
                    id = "update",
                    trigger = EventTriggers.onClick(),
                    events = persistentListOf(child),
                    updates = persistentListOf(
                        UpdateTilesEventSchema.Update("name", UpdateData.Incoming),
                        UpdateTilesEventSchema.Update("email", UpdateData.Inline(mapOf("text" to "a@b.c")))
                    )
                )
            ),
            build {
                UpdateTiles(id = "update", trigger = EventTriggers.onClick(), events = children) {
                    update("name", incomingTileUpdateData())
                    update("email", inlineTileUpdateData(mapOf("text" to "a@b.c")))
                }
            }
        )
    }

    @Test
    fun everyTileUpdateDataHelperBuildsItsValue() {
        listOf(
            incomingTileUpdateData() to UpdateData.Incoming,
            inlineTileUpdateData(mapOf("text" to "a", "hint" to null)) to UpdateData.Inline(mapOf("text" to "a", "hint" to null)),
            inlineTileUpdateData("text" to "a", "hint" to null) to UpdateData.Inline(mapOf("text" to "a", "hint" to null)),
            mappedIncomingTileUpdateData(mapOf("text" to "{name}")) to UpdateData.Mapped(mapOf("text" to "{name}")),
            mappedIncomingTileUpdateData("text" to "{name}", "hint" to "{email}") to UpdateData.Mapped(mapOf("text" to "{name}", "hint" to "{email}"))
        ).forEach { (built, expected) -> assertEquals<UpdateData>(expected, built) }
    }

    @Test
    fun withOnlyTheRequiredParametersEachEventGetsARandomIdAndNoChildren() {
        val events = build {
            AddTiles(trigger = EventTriggers.onClick(), groupingTileId = "list", tiles = lines)
            CheckIfTileContainsChildren(trigger = EventTriggers.onClick(), groupingTileId = "list", childrenIds = listOf("a"))
            GetTileChildrenCount(trigger = EventTriggers.onClick(), groupingTileId = "list")
            ReloadLazyTiles(trigger = EventTriggers.onClick(), lazyTileId = "feed")
            RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "list", tileIds = listOf("a"))
            ReplaceTiles(trigger = EventTriggers.onClick(), groupingTileId = "list", tiles = lines)
            UpdateTiles(trigger = EventTriggers.onClick()) { update("name", incomingTileUpdateData()) }
            WipeTiles(trigger = EventTriggers.onClick(), groupingTileId = "list")
        }

        assertTrue(events.all { it.id.isNotBlank() && it.events == emptyList<EventSchema>() }, events.toString())
        assertEquals(events.size, events.map { it.id }.toSet().size)
    }
}

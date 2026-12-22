package dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager

import dev.catbit.mosaic.client.exceptions.EventNotFoundException
import dev.catbit.mosaic.client.exceptions.TileNotFoundException
import dev.catbit.mosaic.client.test.support.RecordingLogger
import dev.catbit.mosaic.client.test.support.mosaicTestKoin
import dev.catbit.mosaic.client.test.support.addTilesEvent
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.radio
import dev.catbit.mosaic.client.test.support.triggerEvent
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.client.ui.sdui.foundation.models.InsertionPosition
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.checkbox.CheckboxTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.radio_button.RadioButtonTileGroupEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RadioButtonTileSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import dev.catbit.mosaic.core.extensions.toAny
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.client.logger.MosaicLogger
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TilesManagerTest {

    private val koin = mosaicTestKoin(logger = RecordingLogger()).koin
    private val logger = koin.get<MosaicLogger>() as RecordingLogger

    private var screens = 0

    private inner class Screen(
        tiles: List<TileSchema>,
        events: List<EventSchema>? = null,
        parent: TilesManager? = null
    ) {
        val published = mutableListOf<ScreenTileSchema>()
        val manager = TilesManager(
            parent = parent,
            tileHolderBuilderManager = koin.get(),
            eventHolderBuilderManager = koin.get(),
            serializer = koin.get(),
            koinScope = koin.createScope<Any>("screen-${screens++}")
        ).apply {
            setup(
                tiles = tiles.toPersistentList(),
                events = events?.toPersistentList(),
                onUpdateStateRequest = { published += it as ScreenTileSchema },
                state = ScreenTileSchema.State.DISPLAYING
            )
        }

        val last get() = published.last()
        fun rootIds() = last.tiles.map { it.id }
        fun find(id: String, tiles: List<TileSchema> = last.tiles): TileSchema? = tiles.firstNotNullOfOrNull {
            if (it.id == id) it else (it as? ColumnTileSchema)?.let { column -> find(id, column.tiles) }
        }
        fun childIds(id: String) = (find(id) as ColumnTileSchema).tiles.map { it.id }
        fun checked(id: String) = (find(id) as CheckboxTileSchema).checked
    }

    @Test
    fun setupPublishesTheScreenWithItsTilesEventsAndState() {
        val screen = Screen(listOf(checkbox("a"), column("b")), events = listOf(triggerEvent("e", "x")))

        assertEquals(1, screen.published.size)
        assertEquals(listOf("a", "b"), screen.rootIds())
        assertEquals(listOf("e"), screen.last.events?.map { it.id })
        assertEquals(ScreenTileSchema.State.DISPLAYING, screen.last.state)
    }

    @Test
    fun setupWithATileNoBuilderKnowsLogsTheErrorAndPublishesNothing() {
        val unknown = object : TileSchema {
            override val id = "unknown"
            override val events: SerializableImmutableList<EventSchema>? = null
            override val style = StyleSchema.default()
            override val visibility = TileSchema.Visibility.VISIBLE
            override val searchableTerms: SerializableImmutableList<String>? = null
        }

        val screen = Screen(listOf(unknown))

        assertTrue(screen.published.isEmpty())
        assertTrue(logger.errors.single().startsWith("TilesManager.setup"), logger.errors.toString())
    }

    @Test
    fun aTileAddedToTheScreenLandsWhereItsPositionSays() {
        fun idsAfterAdding(where: InsertionPosition) = Screen(listOf(checkbox("a"), checkbox("b"))).run {
            assertTrue(manager.addTile(checkbox("new"), where).isSuccess)
            rootIds()
        }

        assertEquals(listOf("new", "a", "b"), idsAfterAdding(InsertionPosition.Start))
        assertEquals(listOf("a", "b", "new"), idsAfterAdding(InsertionPosition.End))
        assertEquals(listOf("a", "new", "b"), idsAfterAdding(InsertionPosition.AtIndex(1)))
        assertEquals(listOf("new", "a", "b"), idsAfterAdding(InsertionPosition.AtIndex(-4)))
        assertEquals(listOf("a", "b", "new"), idsAfterAdding(InsertionPosition.AtIndex(9)))
        assertEquals(listOf("a", "new", "b"), idsAfterAdding(InsertionPosition.BeforeTile("b")))
        assertEquals(listOf("a", "b", "new"), idsAfterAdding(InsertionPosition.BeforeTile("missing")))
        assertEquals(listOf("a", "new", "b"), idsAfterAdding(InsertionPosition.AfterTile("a")))
        assertEquals(listOf("a", "b", "new"), idsAfterAdding(InsertionPosition.AfterTile("missing")))
    }

    @Test
    fun tilesAddedTogetherKeepTheirOrderAtThePosition() {
        val screen = Screen(listOf(checkbox("a"), column("group", checkbox("x"))))

        assertTrue(screen.manager.addTiles(listOf(checkbox("n1"), checkbox("n2")), InsertionPosition.Start).isSuccess)
        assertTrue(screen.manager.addTiles(listOf(checkbox("g1"), checkbox("g2")), "group", InsertionPosition.Start).isSuccess)

        assertEquals(listOf("n1", "n2", "a", "group"), screen.rootIds())
        assertEquals(listOf("g1", "g2", "x"), screen.childIds("group"))
    }

    @Test
    fun aTileAddedToAGroupingTileLandsAmongItsChildren() {
        val screen = Screen(listOf(column("outer", column("inner", checkbox("x")))))

        assertTrue(screen.manager.addTile(checkbox("new"), "inner", InsertionPosition.AfterTile("x")).isSuccess)

        assertEquals(listOf("x", "new"), screen.childIds("inner"))
        assertEquals(2, screen.published.size)
    }

    @Test
    fun addingToALeafTileChangesNothingButStillSucceeds() {
        val screen = Screen(listOf(checkbox("leaf")))

        assertTrue(screen.manager.addTile(checkbox("new"), "leaf", InsertionPosition.End).isSuccess)

        assertEquals(listOf("leaf"), screen.rootIds())
    }

    @Test
    fun everyGroupOperationOnAMissingGroupFailsNamingTheGroupAndPublishesNothing() {
        val screen = Screen(listOf(column("group", checkbox("x"))))
        val operations = mapOf<String, () -> Result<Unit>>(
            "addTile" to { screen.manager.addTile(checkbox("n"), "nope", InsertionPosition.End) },
            "addTiles" to { screen.manager.addTiles(listOf(checkbox("n")), "nope", InsertionPosition.End) },
            "removeTile" to { screen.manager.removeTile("x", "nope") },
            "removeTiles" to { screen.manager.removeTiles(listOf("x"), "nope") },
            "replaceTiles" to { screen.manager.replaceTiles(listOf(checkbox("n")), "nope") },
            "wipeTiles" to { screen.manager.wipeTiles("nope") },
        )

        operations.forEach { (name, operation) ->
            val failure = operation().exceptionOrNull()
            assertIs<TileNotFoundException>(failure, name)
            assertEquals("No tile with id 'nope' found", failure.message, name)
        }
        assertEquals(1, screen.published.size)
        assertEquals(listOf("x"), screen.childIds("group"))
    }

    @Test
    fun removingTakesOnlyTheNamedTilesOutOfTheScreenOrTheGroup() {
        val screen = Screen(listOf(checkbox("a"), checkbox("b"), checkbox("c"), column("group", checkbox("x"), checkbox("y"), checkbox("z"))))

        assertTrue(screen.manager.removeTile("b").isSuccess)
        assertEquals(listOf("a", "c", "group"), screen.rootIds())
        assertTrue(screen.manager.removeTiles(listOf("a", "missing")).isSuccess)
        assertEquals(listOf("c", "group"), screen.rootIds())
        assertTrue(screen.manager.removeTile("y", "group").isSuccess)
        assertEquals(listOf("x", "z"), screen.childIds("group"))
        assertTrue(screen.manager.removeTiles(listOf("x", "z"), "group").isSuccess)
        assertEquals(emptyList(), screen.childIds("group"))
    }

    @Test
    fun aNestedTileIsNotRemovedFromTheScreenLevel() {
        val screen = Screen(listOf(column("group", checkbox("x"))))

        assertTrue(screen.manager.removeTile("x").isSuccess)

        assertEquals(listOf("x"), screen.childIds("group"))
    }

    @Test
    fun replacingSwapsEveryChildAndWipingLeavesTheGroupEmpty() {
        val screen = Screen(listOf(checkbox("a"), column("group", checkbox("x"), checkbox("y"))))

        assertTrue(screen.manager.replaceTiles(listOf(checkbox("p"), checkbox("q")), "group").isSuccess)
        assertEquals(listOf("p", "q"), screen.childIds("group"))
        assertTrue(screen.manager.wipeTiles("group").isSuccess)
        assertEquals(emptyList(), screen.childIds("group"))
        assertTrue(screen.manager.replaceTiles(listOf(checkbox("only"))).isSuccess)
        assertEquals(listOf("only"), screen.rootIds())
    }

    @Test
    fun anUpdatePatchesTheTileAndKeepsWhatItDoesNotName() {
        val screen = Screen(listOf(column("group", checkbox("c", events = listOf(triggerEvent("e", "x"))))))

        assertTrue(screen.manager.updateTile("c", mapOf("checked" to true)).isSuccess)

        val updated = screen.find("c") as CheckboxTileSchema
        assertTrue(updated.checked)
        assertEquals(listOf("e"), updated.events?.map { it.id })
        assertEquals(wrapStyle, updated.style)
    }

    @Test
    fun aStylePatchIsMergedOntoTheCurrentStyle() {
        val screen = Screen(listOf(checkbox("c")))

        assertTrue(screen.manager.updateTile("c", mapOf("style" to mapOf("alpha" to 0.5))).isSuccess)

        val style = screen.find("c")!!.style
        assertEquals(0.5f, style.alpha)
        assertEquals(wrapStyle.size, style.size)
    }

    @Test
    fun anUpdateThatReplacesTheEventsRebuildsThem() {
        val screen = Screen(listOf(checkbox("c", events = listOf(triggerEvent("old", "x")))))
        val replacement = koin.get<MosaicSerializer>()
            .encodeToJsonElement(PolymorphicSerializer(EventSchema::class), triggerEvent("new", "y"))
            .toAny()

        val result = screen.manager.updateTile("c", mapOf("events" to listOf(replacement)))
        assertTrue(result.isSuccess, result.exceptionOrNull()?.stackTraceToString()?.take(600))

        assertEquals(listOf("new"), screen.find("c")!!.events?.map { it.id })
        assertEquals("new", screen.manager.getEventSchema("new")?.id)
        assertNull(screen.manager.getEventSchema("old"))
    }

    @Test
    fun anUpdateThatCannotBeDecodedFailsLogsAndKeepsTheTile() {
        val screen = Screen(listOf(checkbox("c", checked = true)))

        val result = screen.manager.updateTile("c", mapOf("checked" to "not a boolean"))

        assertTrue(result.isFailure)
        assertTrue(screen.checked("c"))
        assertEquals(1, screen.published.size)
        assertTrue(logger.errors.single().startsWith("TileHolder.update"), logger.errors.toString())
    }

    @Test
    fun anUpdateReachesATileHeldInsideAnEventAndFailsForAnUnknownId() {
        val screen = Screen(listOf(checkbox("c", events = listOf(addTilesEvent("add", "nowhere", checkbox("pending"))))))

        assertTrue(screen.manager.updateTile("pending", mapOf("checked" to true)).isSuccess)
        val held = (screen.manager.getEventSchema("add") as AddTilesEventSchema).tiles.single() as CheckboxTileSchema
        assertTrue(held.checked)

        val missing = screen.manager.updateTile("nope", mapOf("checked" to true)).exceptionOrNull()
        assertIs<TileNotFoundException>(missing)
        assertEquals("No tile with id 'nope' found", missing.message)
    }

    @Test
    fun childrenChecksOnlyLookAtDirectChildren() {
        val screen = Screen(listOf(column("group", checkbox("x"), column("inner", checkbox("deep"))), checkbox("leaf")))

        assertTrue(screen.manager.checkIfTileHasChildren("group", listOf("x", "inner")))
        assertTrue(screen.manager.checkIfTileHasChildren("group", emptyList()))
        assertFalse(screen.manager.checkIfTileHasChildren("group", listOf("deep")))
        assertFalse(screen.manager.checkIfTileHasChildren("leaf", emptyList()))
        assertFalse(screen.manager.checkIfTileHasChildren("nope", emptyList()))
        assertEquals(2, screen.manager.getTileChildrenCount("group"))
        assertEquals(1, screen.manager.getTileChildrenCount("inner"))
        assertNull(screen.manager.getTileChildrenCount("leaf"))
        assertNull(screen.manager.getTileChildrenCount("nope"))
    }

    @Test
    fun aTileEventChangesTheTileLocalStateAndFailsForAnUnknownTile() {
        val screen = Screen(listOf(column("group", checkbox("c"))))

        assertTrue(screen.manager.onEvent("c", CheckboxTileEvents.OnCheckChanged(true)).isSuccess)
        assertTrue(screen.checked("c"))
        assertEquals(2, screen.published.size)

        assertIs<TileNotFoundException>(screen.manager.onEvent("nope", CheckboxTileEvents.OnCheckChanged(true)).exceptionOrNull())
    }

    @Test
    fun aGroupEventReachesEveryTileOfTheGroupWhereverItSits() {
        val screen = Screen(
            listOf(
                radio("r1", "g", selected = true),
                column("group", radio("r2", "g"), radio("other", "h", selected = true)),
            )
        )

        assertTrue(screen.manager.onGroupEvent(RadioButtonTileGroupEvents.OnRadioSelected("r2", "g")).isSuccess)

        assertFalse((screen.find("r1") as RadioButtonTileSchema).selected)
        assertTrue((screen.find("r2") as RadioButtonTileSchema).selected)
        assertTrue((screen.find("other") as RadioButtonTileSchema).selected)
    }

    @Test
    fun aGroupEventNoTileHandlesFails() {
        val screen = Screen(listOf(checkbox("c")))

        val failure = screen.manager.onGroupEvent(RadioButtonTileGroupEvents.OnRadioSelected("r", "g")).exceptionOrNull()

        assertIs<TileNotFoundException>(failure)
        assertEquals(1, screen.published.size)
    }

    @Test
    fun eventsAreFoundByIdAnywhereInTheTree() {
        val screen = Screen(
            listOf(column("group", checkbox("c", events = listOf(triggerEvent("nested", "x"))))),
            events = listOf(triggerEvent("own", "x"))
        )

        assertEquals("nested", screen.manager.getEventSchema("nested")?.id)
        assertEquals("own", screen.manager.getEventSchema("own")?.id)
        assertNull(screen.manager.getEventSchema("nope"))
    }

    @Test
    fun anEventUpdateIsPublishedAndAnUnknownEventFails() {
        val screen = Screen(listOf(checkbox("c", events = listOf(triggerEvent("e", "before")))))

        assertTrue(screen.manager.updateEventHolder("e", mapOf("eventId" to "after")).isSuccess)
        assertEquals("after", (screen.find("c")!!.events!!.single() as TriggerEventEventSchema).eventId)

        val missing = screen.manager.updateEventHolder("nope", mapOf("eventId" to "x")).exceptionOrNull()
        assertIs<EventNotFoundException>(missing)
        assertEquals("No event with id 'nope' found", missing.message)
    }

    @Test
    fun anEventUpdateThatCannotBeDecodedFailsLogsAndKeepsTheEvent() {
        val screen = Screen(listOf(checkbox("c", events = listOf(triggerEvent("e", "before")))))

        assertTrue(screen.manager.updateEventHolder("e", mapOf("eventId" to listOf(1))).isFailure)

        assertEquals("before", (screen.manager.getEventSchema("e") as TriggerEventEventSchema).eventId)
        assertTrue(logger.errors.single().startsWith("EventHolder.update"), logger.errors.toString())
    }

    @Test
    fun aTileValueIsReadThroughItsKey() {
        val screen = Screen(listOf(column("group", checkbox("c", checked = true))))

        assertEquals(mapOf("value" to true), screen.manager.getValueWithKey("c", "value"))
        assertNull(screen.manager.getValueWithKey("group", "value"))
        assertNull(screen.manager.getValueWithKey("nope", "value"))
    }

    @Test
    fun aChildScreenReachesTilesAndEventsOfItsParentAndPublishesThroughIt() {
        val parent = Screen(
            listOf(column("shared", checkbox("c")), radio("r", "g")),
            events = listOf(triggerEvent("parentEvent", "x"))
        )
        val child = Screen(listOf(checkbox("own")), parent = parent.manager)

        assertTrue(child.manager.addTile(checkbox("fromChild"), "shared", InsertionPosition.End).isSuccess)
        assertTrue(child.manager.onEvent("c", CheckboxTileEvents.OnCheckChanged(true)).isSuccess)
        assertTrue(child.manager.onGroupEvent(RadioButtonTileGroupEvents.OnRadioSelected("r", "g")).isSuccess)
        assertTrue(child.manager.updateEventHolder("parentEvent", mapOf("eventId" to "y")).isSuccess)

        assertEquals(listOf("c", "fromChild"), parent.childIds("shared"))
        assertTrue(parent.checked("c"))
        assertTrue((parent.find("r") as RadioButtonTileSchema).selected)
        assertEquals("y", (child.manager.getEventSchema("parentEvent") as TriggerEventEventSchema).eventId)
        assertTrue(child.manager.checkIfTileHasChildren("shared", listOf("fromChild")))
        assertEquals(listOf("own"), child.rootIds())
        assertEquals(1, child.published.size)
    }
}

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
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.SerializationException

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
    fun setupPublishesTheScreenWithItsTilesEventsAndState() = testCase {
        val screen = whenever { Screen(listOf(checkbox("a"), column("b")), events = listOf(triggerEvent("e", "x"))) }

        then {
            assertEquals(1, screen.published.size)
            assertEquals(listOf("a", "b"), screen.rootIds())
            assertEquals(listOf("e"), screen.last.events?.map { it.id })
            assertEquals(ScreenTileSchema.State.DISPLAYING, screen.last.state)
        }
    }

    @Test
    fun setupWithATileNoBuilderKnowsLogsTheErrorAndPublishesNothing() = testCase {
        val unknown = given {
            object : TileSchema {
                override val id = "unknown"
                override val events: SerializableImmutableList<EventSchema>? = null
                override val style = StyleSchema.default()
                override val visibility = TileSchema.Visibility.VISIBLE
                override val searchableTerms: SerializableImmutableList<String>? = null
            }
        }

        val screen = whenever { Screen(listOf(unknown)) }

        then {
            assertTrue(screen.published.isEmpty())
            assertTrue(logger.errors.single().startsWith("TilesManager.setup"), logger.errors.toString())
        }
    }

    @Test
    fun aTileAddedToTheScreenLandsWhereItsPositionSays() = testCase {
        fun idsAfterAdding(where: InsertionPosition) = Screen(listOf(checkbox("a"), checkbox("b"))).run {
            manager.addTile(checkbox("new"), where).getOrThrow()
            rootIds()
        }

        val results = whenever {
            listOf(
                idsAfterAdding(InsertionPosition.Start),
                idsAfterAdding(InsertionPosition.End),
                idsAfterAdding(InsertionPosition.AtIndex(1)),
                idsAfterAdding(InsertionPosition.AtIndex(-4)),
                idsAfterAdding(InsertionPosition.AtIndex(9)),
                idsAfterAdding(InsertionPosition.BeforeTile("b")),
                idsAfterAdding(InsertionPosition.BeforeTile("missing")),
                idsAfterAdding(InsertionPosition.AfterTile("a")),
                idsAfterAdding(InsertionPosition.AfterTile("missing"))
            )
        }

        then {
            assertEquals(
                listOf(
                    listOf("new", "a", "b"),
                    listOf("a", "b", "new"),
                    listOf("a", "new", "b"),
                    listOf("new", "a", "b"),
                    listOf("a", "b", "new"),
                    listOf("a", "new", "b"),
                    listOf("a", "b", "new"),
                    listOf("a", "new", "b"),
                    listOf("a", "b", "new")
                ),
                results
            )
        }
    }

    @Test
    fun tilesAddedTogetherKeepTheirOrderAtThePosition() = testCase {
        val screen = given { Screen(listOf(checkbox("a"), column("group", checkbox("x")))) }

        val results = whenever {
            listOf(
                screen.manager.addTiles(listOf(checkbox("n1"), checkbox("n2")), InsertionPosition.Start).isSuccess,
                screen.manager.addTiles(listOf(checkbox("g1"), checkbox("g2")), "group", InsertionPosition.Start).isSuccess,
                screen.rootIds(),
                screen.childIds("group")
            )
        }

        then { assertEquals(listOf(true, true, listOf("n1", "n2", "a", "group"), listOf("g1", "g2", "x")), results) }
    }

    @Test
    fun aTileAddedToAGroupingTileLandsAmongItsChildren() = testCase {
        val screen = given { Screen(listOf(column("outer", column("inner", checkbox("x"))))) }

        val result = whenever { screen.manager.addTile(checkbox("new"), "inner", InsertionPosition.AfterTile("x")) }

        then {
            assertTrue(result.isSuccess)
            assertEquals(listOf("x", "new"), screen.childIds("inner"))
            assertEquals(2, screen.published.size)
        }
    }

    @Test
    fun addingToALeafTileChangesNothingButStillSucceeds() = testCase {
        val screen = given { Screen(listOf(checkbox("leaf"))) }

        val results = whenever { listOf(screen.manager.addTile(checkbox("new"), "leaf", InsertionPosition.End).isSuccess, screen.rootIds()) }

        then { assertEquals(listOf(true, listOf("leaf")), results) }
    }

    @Test
    fun everyGroupOperationOnAMissingGroupFailsNamingTheGroupAndPublishesNothing() = testCase {
        val screen = given { Screen(listOf(column("group", checkbox("x")))) }

        val operations = given {
            mapOf<String, () -> Result<Unit>>(
                "addTile" to { screen.manager.addTile(checkbox("n"), "nope", InsertionPosition.End) },
                "addTiles" to { screen.manager.addTiles(listOf(checkbox("n")), "nope", InsertionPosition.End) },
                "removeTile" to { screen.manager.removeTile("x", "nope") },
                "removeTiles" to { screen.manager.removeTiles(listOf("x"), "nope") },
                "replaceTiles" to { screen.manager.replaceTiles(listOf(checkbox("n")), "nope") },
                "wipeTiles" to { screen.manager.wipeTiles("nope") },
            )
        }

        forEachCase(operations) { (name, operation) ->
            val failure = whenever { operation().exceptionOrNull() }

            then {
                assertIs<TileNotFoundException>(failure, name)
                assertEquals("No tile with id 'nope' found", failure.message, name)
            }
        }

        then {
            assertEquals(1, screen.published.size)
            assertEquals(listOf("x"), screen.childIds("group"))
        }
    }

    @Test
    fun removingTakesOnlyTheNamedTilesOutOfTheScreenOrTheGroup() = testCase {
        val screen = given { Screen(listOf(checkbox("a"), checkbox("b"), checkbox("c"), column("group", checkbox("x"), checkbox("y"), checkbox("z")))) }

        val steps = given {
            listOf<Triple<() -> Result<Unit>, List<String>, List<String>>>(
                Triple({ screen.manager.removeTile("b") }, listOf("a", "c", "group"), listOf("x", "y", "z")),
                Triple({ screen.manager.removeTiles(listOf("a", "missing")) }, listOf("c", "group"), listOf("x", "y", "z")),
                Triple({ screen.manager.removeTile("y", "group") }, listOf("c", "group"), listOf("x", "z")),
                Triple({ screen.manager.removeTiles(listOf("x", "z"), "group") }, listOf("c", "group"), emptyList())
            )
        }

        forEachCase(steps) { (remove, roots, children) ->
            val result = whenever { remove() }

            then {
                assertTrue(result.isSuccess)
                assertEquals(roots to children, screen.rootIds() to screen.childIds("group"))
            }
        }
    }

    @Test
    fun aNestedTileIsNotRemovedFromTheScreenLevel() = testCase {
        val screen = given { Screen(listOf(column("group", checkbox("x")))) }

        val results = whenever { listOf(screen.manager.removeTile("x").isSuccess, screen.childIds("group")) }

        then { assertEquals(listOf(true, listOf("x")), results) }
    }

    @Test
    fun replacingSwapsEveryChildAndWipingLeavesTheGroupEmpty() = testCase {
        val screen = given { Screen(listOf(checkbox("a"), column("group", checkbox("x"), checkbox("y")))) }

        case("a replacement in the group") {
            val result = whenever { screen.manager.replaceTiles(listOf(checkbox("p"), checkbox("q")), "group") }

            then {
                assertTrue(result.isSuccess)
                assertEquals(listOf("p", "q"), screen.childIds("group"))
            }
        }

        case("a wipe of the group") {
            val result = whenever { screen.manager.wipeTiles("group") }

            then {
                assertTrue(result.isSuccess)
                assertEquals(emptyList(), screen.childIds("group"))
            }
        }

        case("a replacement in the screen") {
            val result = whenever { screen.manager.replaceTiles(listOf(checkbox("only"))) }

            then {
                assertTrue(result.isSuccess)
                assertEquals(listOf("only"), screen.rootIds())
            }
        }
    }

    @Test
    fun anUpdatePatchesTheTileAndKeepsWhatItDoesNotName() = testCase {
        val screen = given { Screen(listOf(column("group", checkbox("c", events = listOf(triggerEvent("e", "x")))))) }

        val updated = whenever {
            screen.manager.updateTile("c", mapOf("checked" to true)).getOrThrow()
            screen.find("c") as CheckboxTileSchema
        }

        then {
            assertTrue(updated.checked)
            assertEquals(listOf("e"), updated.events?.map { it.id })
            assertEquals(wrapStyle, updated.style)
        }
    }

    @Test
    fun aStylePatchIsMergedOntoTheCurrentStyle() = testCase {
        val screen = given { Screen(listOf(checkbox("c"))) }

        val style = whenever {
            screen.manager.updateTile("c", mapOf("style" to mapOf("alpha" to 0.5))).getOrThrow()
            screen.find("c")!!.style
        }

        then {
            assertEquals(0.5f, style.alpha)
            assertEquals(wrapStyle.size, style.size)
        }
    }

    @Test
    fun anUpdateThatReplacesTheEventsRebuildsThem() = testCase {
        val screen = given { Screen(listOf(checkbox("c", events = listOf(triggerEvent("old", "x"))))) }

        val replacement = given {
            koin.get<MosaicSerializer>()
                .encodeToJsonElement(PolymorphicSerializer(EventSchema::class), triggerEvent("new", "y"))
                .toAny()
        }

        val result = whenever { screen.manager.updateTile("c", mapOf("events" to listOf(replacement))) }

        then {
            assertTrue(result.isSuccess, result.exceptionOrNull()?.stackTraceToString()?.take(600))
            assertEquals(listOf("new"), screen.find("c")!!.events?.map { it.id })
            assertEquals("new", screen.manager.getEventSchema("new")?.id)
            assertNull(screen.manager.getEventSchema("old"))
        }
    }

    @Test
    fun anUpdateThatCannotBeDecodedFailsLogsAndKeepsTheTile() = testCase {
        val screen = given { Screen(listOf(checkbox("c", checked = true))) }

        val result = whenever { screen.manager.updateTile("c", mapOf("checked" to "not a boolean")) }

        then {
            assertIs<SerializationException>(result.exceptionOrNull())
            assertTrue(screen.checked("c"))
            assertEquals(1, screen.published.size)
            assertTrue(logger.errors.single().startsWith("TileHolder.update"), logger.errors.toString())
        }
    }

    @Test
    fun anUpdateReachesATileHeldInsideAnEvent() = testCase {
        val screen = given { Screen(listOf(checkbox("c", events = listOf(addTilesEvent("add", "nowhere", checkbox("pending")))))) }

        given { assertTrue(screen.manager.updateTile("pending", mapOf("checked" to true)).isSuccess) }

        val held = whenever { (screen.manager.getEventSchema("add") as AddTilesEventSchema).tiles.single() as CheckboxTileSchema }

        then { assertTrue(held.checked) }
    }

    @Test
    fun anUpdateOfAnUnknownIdFails() = testCase {
        val screen = given { Screen(listOf(checkbox("c", events = listOf(addTilesEvent("add", "nowhere", checkbox("pending")))))) }

        val missing = whenever { screen.manager.updateTile("nope", mapOf("checked" to true)).exceptionOrNull() }

        then {
            assertIs<TileNotFoundException>(missing)
            assertEquals("No tile with id 'nope' found", missing.message)
        }
    }

    @Test
    fun childrenChecksOnlyLookAtDirectChildren() = testCase {
        val screen = given { Screen(listOf(column("group", checkbox("x"), column("inner", checkbox("deep"))), checkbox("leaf"))) }

        val results = whenever {
            listOf(
                screen.manager.checkIfTileHasChildren("group", listOf("x", "inner")),
                screen.manager.checkIfTileHasChildren("group", emptyList()),
                screen.manager.checkIfTileHasChildren("group", listOf("deep")),
                screen.manager.checkIfTileHasChildren("leaf", emptyList()),
                screen.manager.checkIfTileHasChildren("nope", emptyList()),
                screen.manager.getTileChildrenCount("group"),
                screen.manager.getTileChildrenCount("inner"),
                screen.manager.getTileChildrenCount("leaf"),
                screen.manager.getTileChildrenCount("nope")
            )
        }

        then { assertEquals(listOf(true, true, false, false, false, 2, 1, null, null), results) }
    }

    @Test
    fun aTileEventChangesTheTileLocalStateAndFailsForAnUnknownTile() = testCase {
        val screen = given { Screen(listOf(column("group", checkbox("c")))) }

        val (known, unknown) = whenever { listOf("c", "nope").map { screen.manager.onEvent(it, CheckboxTileEvents.OnCheckChanged(true)) } }

        then {
            assertTrue(known.isSuccess)
            assertTrue(screen.checked("c"))
            assertEquals(2, screen.published.size)
            assertIs<TileNotFoundException>(unknown.exceptionOrNull())
        }
    }

    @Test
    fun aTileWithoutLocalStateAcceptsATileEventAndStaysAsItIs() = testCase {
        val screen = given { Screen(listOf(column("plain", checkbox("c"), events = emptyList()))) }

        val before = given { screen.find("plain") }

        val result = whenever { screen.manager.onEvent("plain", CheckboxTileEvents.OnCheckChanged(true)) }

        then {
            assertTrue(result.isSuccess, "$result")
            assertEquals(before, screen.find("plain"))
        }
    }

    @Test
    fun aGroupEventReachesEveryTileOfTheGroupWhereverItSits() = testCase {
        val screen = given {
            Screen(
                listOf(
                    radio("r1", "g", selected = true),
                    column("group", radio("r2", "g"), radio("other", "h", selected = true)),
                )
            )
        }

        val results = whenever {
            listOf(
                screen.manager.onGroupEvent(RadioButtonTileGroupEvents.OnRadioSelected("r2", "g")).isSuccess,
                (screen.find("r1") as RadioButtonTileSchema).selected,
                (screen.find("r2") as RadioButtonTileSchema).selected,
                (screen.find("other") as RadioButtonTileSchema).selected
            )
        }

        then { assertEquals(listOf(true, false, true, true), results) }
    }

    @Test
    fun aGroupEventNoTileHandlesFails() = testCase {
        val screen = given { Screen(listOf(checkbox("c"))) }

        val failure = whenever { screen.manager.onGroupEvent(RadioButtonTileGroupEvents.OnRadioSelected("r", "g")).exceptionOrNull() }

        then {
            assertIs<TileNotFoundException>(failure)
            assertEquals(1, screen.published.size)
        }
    }

    @Test
    fun eventsAreFoundByIdAnywhereInTheTree() = testCase {
        val screen = given {
            Screen(
                listOf(column("group", checkbox("c", events = listOf(triggerEvent("nested", "x"))))),
                events = listOf(triggerEvent("own", "x"))
            )
        }

        val results = whenever {
            listOf(
                screen.manager.getEventSchema("nested")?.id,
                screen.manager.getEventSchema("own")?.id,
                screen.manager.getEventSchema("nope")
            )
        }

        then { assertEquals(listOf("nested", "own", null), results) }
    }

    @Test
    fun anEventUpdateIsPublishedAndAnUnknownEventFails() = testCase {
        val screen = given { Screen(listOf(checkbox("c", events = listOf(triggerEvent("e", "before"))))) }

        given {
            assertTrue(screen.manager.updateEventHolder("e", mapOf("eventId" to "after")).isSuccess)
            assertEquals("after", (screen.find("c")!!.events!!.single() as TriggerEventEventSchema).eventId)
        }

        val missing = whenever { screen.manager.updateEventHolder("nope", mapOf("eventId" to "x")).exceptionOrNull() }

        then {
            assertIs<EventNotFoundException>(missing)
            assertEquals("No event with id 'nope' found", missing.message)
        }
    }

    @Test
    fun anEventUpdateThatCannotBeDecodedFailsLogsAndKeepsTheEvent() = testCase {
        val screen = given { Screen(listOf(checkbox("c", events = listOf(triggerEvent("e", "before"))))) }

        val result = whenever { screen.manager.updateEventHolder("e", mapOf("eventId" to listOf(1))) }

        then {
            assertIs<SerializationException>(result.exceptionOrNull())
            assertEquals("before", (screen.manager.getEventSchema("e") as TriggerEventEventSchema).eventId)
            assertTrue(logger.errors.single().startsWith("EventHolder.update"), logger.errors.toString())
        }
    }

    @Test
    fun aTileValueIsReadThroughItsKey() = testCase {
        val screen = given { Screen(listOf(column("group", checkbox("c", checked = true)))) }

        val results = whenever {
            listOf(
                screen.manager.getValueWithKey("c", "value"),
                screen.manager.getValueWithKey("group", "value"),
                screen.manager.getValueWithKey("nope", "value")
            )
        }

        then { assertEquals(listOf(mapOf("value" to true), null, null), results) }
    }

    @Test
    fun aChildScreenReachesTilesAndEventsOfItsParentAndPublishesThroughIt() = testCase {
        val parent = given {
            Screen(
                listOf(column("shared", checkbox("c")), radio("r", "g")),
                events = listOf(triggerEvent("parentEvent", "x"))
            )
        }

        val child = given { Screen(listOf(checkbox("own")), parent = parent.manager) }

        val results = whenever {
            listOf(
                child.manager.addTile(checkbox("fromChild"), "shared", InsertionPosition.End).isSuccess,
                child.manager.onEvent("c", CheckboxTileEvents.OnCheckChanged(true)).isSuccess,
                child.manager.onGroupEvent(RadioButtonTileGroupEvents.OnRadioSelected("r", "g")).isSuccess,
                child.manager.updateEventHolder("parentEvent", mapOf("eventId" to "y")).isSuccess
            )
        }

        then {
            assertEquals(List(4) { true }, results)
            assertEquals(listOf("c", "fromChild"), parent.childIds("shared"))
            assertTrue(parent.checked("c"))
            assertTrue((parent.find("r") as RadioButtonTileSchema).selected)
            assertEquals("y", (child.manager.getEventSchema("parentEvent") as TriggerEventEventSchema).eventId)
            assertTrue(child.manager.checkIfTileHasChildren("shared", listOf("fromChild")))
            assertEquals(listOf("own"), child.rootIds())
            assertEquals(1, child.published.size)
        }
    }
}

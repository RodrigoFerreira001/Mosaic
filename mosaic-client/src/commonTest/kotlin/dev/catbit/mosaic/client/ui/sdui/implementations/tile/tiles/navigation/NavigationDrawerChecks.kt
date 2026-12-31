package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** What the sheet of a drawer looks like; a `null` is left out of the tile. */
data class Sheet(
    val shape: ShapeSchema? = null,
    val container: ColorSchema? = null,
    val content: ColorSchema? = null,
    val elevation: ElevationSchema? = null
)

private val red = ColorSchema.Hex("#FF0000")
private val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)
private val primary = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)

val drawerListeners = listOf(listener("open", EventTriggers.onDrawerOpen()), listener("close", EventTriggers.onDrawerClose()))

/** Whether the tile [tag] is inside the bounds of the drawer tile. */
@OptIn(ExperimentalTestApi::class)
fun TileScreen.isInView(tag: String): Boolean = onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
    .any { it.positionInRoot.x + it.size.width > node().fetchSemanticsNode().positionInRoot.x && it.layoutInfo.isPlaced }

/** The server opens and closes the drawer, which tells each change once it is over, and a drawer that starts open tells nothing. */
suspend fun TestCase<TileScreen>.theServerOpensAndClosesTheDrawer(make: (Boolean?, List<EventSchema>) -> TileSchema) {
    forEachCase(listOf(null, false)) { opened ->
        whenever { show(make(opened, drawerListeners)) }

        then {
            assertFalse(isInView("inside"), "opened = $opened")
            assertEquals(emptyList(), harness.ran)
        }
    }

    case("the server opens it") {
        whenever { update("opened" to true) }

        then { assertTrue(isInView("inside")) }
    }

    case("the server closes it") {
        whenever { update("opened" to false) }

        then {
            assertFalse(isInView("inside"))
            assertEquals<List<Pair<String, Any?>>>(listOf("open" to null, "close" to null), harness.received)
        }
    }

    case("opened from the start") {
        whenever { show(make(true, drawerListeners)) }

        then {
            assertTrue(isInView("inside"))
            assertEquals(emptyList(), harness.ran)
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun TileScreen.swipeDrawer(from: Float, to: Float) {
    node().performTouchInput { swipe(Offset(from, 250f), Offset(to, 250f), durationMillis = 200) }
    waitForIdle()
}

/** A swipe opens and closes the drawer, whose state the holder keeps, unless the gestures are off. */
suspend fun TestCase<TileScreen>.aSwipeOpensAndClosesTheDrawer(openedIn: (TileSchema?) -> Boolean?, make: (Boolean?, Boolean?) -> TileSchema) {
    forEachCase(listOf(null, true)) { gestures ->
        given {
            show(make(null, gestures))
            swipeDrawer(10f, 500f)
            assertTrue(isInView("inside"), "gesturesEnabled = $gestures")
            assertEquals(true, openedIn(harness.screen.find(TILE)))
        }

        whenever { swipeDrawer(500f, 10f) }

        then {
            assertFalse(isInView("inside"), "gesturesEnabled = $gestures")
            assertEquals(false, openedIn(harness.screen.find(TILE)))
            assertEquals(listOf("open", "close"), harness.ran)
        }
    }

    case("a swipe on a closed one without gestures") {
        given { show(make(null, false)) }

        whenever { swipeDrawer(10f, 500f) }

        then { assertFalse(isInView("inside")) }
    }

    case("a swipe on an open one without gestures") {
        given { show(make(true, false)) }

        whenever { swipeDrawer(500f, 10f) }

        then {
            assertTrue(isInView("inside"))
            assertEquals(emptyList(), harness.ran)
        }
    }
}

/** An event of the drawer can undo what the user did: the drawer that is closed opens again. */
suspend fun TestCase<TileScreen>.anEventCanReopenTheDrawer(openedIn: (TileSchema?) -> Boolean?, make: (List<EventSchema>) -> TileSchema) {
    given {
        show(make(listOf(UpdateTilesEventSchema("reopen", EventTriggers.onDrawerClose(), null, persistentListOf(Update(TILE, UpdateData.Inline(mapOf("opened" to true))))))))
    }

    whenever { swipeDrawer(500f, 10f) }

    then {
        assertEquals(true, openedIn(harness.screen.find(TILE)))
        assertTrue(isInView("inside"))
    }
}

/** How far, in pixels, the spring of Material goes past the end of the drawer. */
private const val SPRING = 4f

/** Once let go, the drawer goes straight to where the swipe sends it, frame by frame, without a step back. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theDrawerSettlesWithoutAStepBack(make: (Boolean) -> TileSchema) {
    forEachCase(listOf(true, false)) { opened ->
        given {
            show(make(opened))
            val way = if (opened) -1 else 1
            node().performTouchInput {
                down(Offset(if (opened) 500f else 10f, 250f))
                repeat(20) { moveBy(Offset(way * 9f, 0f)) }
            }
            mainClock.autoAdvance = false
        }

        val places = whenever {
            node().performTouchInput { up() }
            List(90) {
                mainClock.advanceTimeByFrame()
                node("inside").fetchSemanticsNode().let { inside -> inside.positionInRoot.x.takeIf { inside.layoutInfo.isPlaced } }
            }.also {
                mainClock.autoAdvance = true
                waitForIdle()
            }
        }

        then {
            assertEquals(!opened, isInView("inside"))
            assertTrue(places.filterNotNull().distinct().size > 3, "it is seen moving: $places")
            assertTrue(places.filterNotNull().zipWithNext().all { (before, after) -> if (opened) after <= before + SPRING else after >= before - SPRING }, "opened = $opened: $places")
        }
    }
}

/** The Escape key and the dismiss action of accessibility close the drawer, also with the gestures off. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.escapeAndDismissCloseItWithoutGestures(make: () -> TileSchema) {
    case("escape") {
        given {
            onKeyboard = true
            show(make())
        }

        whenever {
            onRoot().performKeyInput { pressKey(Key.Escape) }
            waitForIdle()
        }

        then {
            assertFalse(isInView("inside"))
            assertEquals(listOf("close"), harness.ran)
        }
    }

    case("dismiss") {
        given { show(make()) }

        whenever {
            onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss), useUnmergedTree = true).performSemanticsAction(SemanticsActions.Dismiss)
            waitForIdle()
        }

        then {
            assertFalse(isInView("inside"))
            assertEquals(listOf("close"), harness.ran)
        }
    }
}

/** Both columns give their tiles the scope of a column, and `UpdateTiles` reaches the tiles of both. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.bothSidesAreColumnsOfLiveTiles(make: (drawer: List<TileSchema>, content: List<TileSchema>) -> TileSchema) {
    fun TileScreen.weighted(id: String, weight: Float) = checkbox(id).copy(
        style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Weight(weight)))
    )

    fun TileScreen.height(tag: String) = node(tag).fetchSemanticsNode().size.height.toFloat()

    given { show(make(listOf(weighted("d1", 1f), weighted("d3", 3f)), listOf(weighted("c1", 1f), weighted("c3", 3f)))) }

    forEachCase(listOf("d1" to "d3", "c1" to "c3")) { (one, three) ->
        given {
            assertTrue(height(one) > 40, "$one is ${height(one)} high")
            assertEquals(3f, height(three) / height(one), 0.1f)
            node(three).assertIsOff()
        }

        whenever { update("checked" to true, id = three) }

        then { node(three).assertIsOn() }
    }
}

/** The sheet takes its colors, elevation and shape, and by default those of the theme, with [container] behind. */
suspend fun TestCase<TileScreen>.theSheetLooksAsAsked(container: Color, squareByDefault: Boolean, make: (Sheet) -> TileSchema) {
    fun TileScreen.shownContainer() = pixels().at(200, 280)

    fun TileScreen.shownContent() = label("text").layoutInput.style.color

    suspend fun TileScreen.cornerIsRed(shape: ShapeSchema?): Boolean {
        show(make(Sheet(shape = shape, container = red)))
        val pixels = pixels()
        val right = (0 until pixels.width).last { pixels.at(it, 150) == redColor }
        return pixels.at(right, 0) == redColor
    }

    case("the default colors") {
        whenever { show(make(Sheet())) }

        then {
            assertSameColor(container, shownContainer(), "the container")
            assertSameColor(themeColor { onSurface }, shownContent(), "the content")
        }
    }

    case("a container of its own") {
        whenever { show(make(Sheet(container = primary))) }

        then {
            assertSameColor(themeColor { primary }, shownContainer(), "the container")
            assertSameColor(themeColor { onPrimary }, shownContent(), "the content that goes with it")
        }
    }

    case("a content of its own") {
        whenever { show(make(Sheet(container = primary, content = red))) }

        then { assertEquals(redColor, shownContent()) }
    }

    case("the elevation tints only a surface") {
        val raised = given { ElevationSchema.Dp(12) }

        val (flat, tinted, colored) = whenever {
            listOf(Sheet(container = surface, elevation = ElevationSchema.Dp(0)), Sheet(container = surface, elevation = raised), Sheet(container = red, elevation = raised))
                .map { looks(make(it)).at(200, 280) }
        }

        then {
            assertNotEquals(flat, tinted)
            assertEquals(redColor, colored)
        }
    }

    case("the shape") {
        val corners = whenever { listOf(null, ShapeSchema.Rectangle, ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE)).map { cornerIsRed(it) } }

        then { assertEquals(listOf(squareByDefault, true, false), corners, "the default, a rectangle and a rounded one") }
    }
}

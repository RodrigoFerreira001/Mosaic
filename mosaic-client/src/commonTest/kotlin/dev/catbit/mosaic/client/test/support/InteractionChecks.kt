package dev.catbit.mosaic.client.test.support

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.text.TextLayoutResult
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** What a user can be doing to a button. */
enum class Interaction { NONE, PRESSED, FOCUSED, HOVERED }

private const val ROOM = "room"

/** How many pixels around [tile] its shadow changes, during [interaction]. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.shadowOf(tile: TileSchema, interaction: Interaction = Interaction.NONE): Int = shadowDuring(
    tile = tile,
    start = {
        when (interaction) {
            Interaction.NONE -> Unit
            Interaction.PRESSED -> node().performTouchInput { down(center) }
            Interaction.FOCUSED -> node().requestFocus()
            Interaction.HOVERED -> node().performMouseInput { moveTo(center) }
        }
    },
    end = {
        if (interaction == Interaction.PRESSED) node().performTouchInput { up() }
        if (interaction == Interaction.HOVERED) node().performMouseInput { exit() }
    }
)

/** How many pixels around [tile] its shadow changes, between [start] and [end]. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.shadowDuring(tile: TileSchema, start: () -> Unit, end: () -> Unit): Int {
    onKeyboard = true
    show(
        BoxTileSchema(
            id = ROOM, events = null, tiles = persistentListOf(tile), style = fixedStyle(240, 160), searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.Center
        )
    )
    start()
    mainClock.advanceTimeBy(500)
    waitForIdle()
    val button = node().fetchSemanticsNode().boundsInRoot
    val room = node(ROOM).fetchSemanticsNode().boundsInRoot
    val pixels = pixels(ROOM)
    val changed = (0 until pixels.height).sumOf { y ->
        (0 until pixels.width).count { x ->
            !button.contains(Offset(room.left + x, room.top + y)) && pixels[x, y] != pixels[0, 0]
        }
    }
    end()
    waitForIdle()
    return changed
}

/** Checks that each interaction uses the elevation [make] is given for it, and no other's. */
suspend fun TestCase<TileScreen>.eachInteractionHasItsOwnElevation(make: (Map<Interaction, ElevationSchema>) -> TileSchema) {
    fun TileScreen.elevations(ofInteraction: Int, ofTheOthers: Int, interaction: Interaction): Map<Interaction, ElevationSchema> =
        Interaction.entries.associateWith { ElevationSchema.Dp(if (it == interaction) ofInteraction else ofTheOthers) }

    forEachCase(Interaction.entries) { interaction ->
        val (raisedOnlyThen, flatOnlyThen) = whenever {
            listOf(elevations(12, 0, interaction), elevations(0, 12, interaction)).map { shadowOf(make(it), interaction) }
        }

        then {
            assertTrue(raisedOnlyThen > 0, "raised only when $interaction, during it")
            assertEquals(0, flatOnlyThen, "flat only when $interaction, during it")
        }
    }
}

/** Checks that the button [make] builds fires `OnClick`, and only it, once per tap and without data. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.aTapFiresOnClickOnce(make: (List<EventSchema>) -> TileSchema) {
    case("a tap") {
        given { show(make(listOf(listener("click", EventTriggers.onClick()), listener("long", EventTriggers.onLongPress())))) }

        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("click" to null), harness.received) }
    }

    case("another tap") {
        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then { assertEquals(listOf("click", "click"), harness.ran) }
    }
}

/** Checks that the button [tile] is announced as disabled and that a tap on it does nothing. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.isDisabledForReal(tile: TileSchema) {
    given {
        show(tile)
        node().assertIsNotEnabled()
    }

    whenever {
        node().performTouchInput { click() }
        waitForIdle()
    }

    then { assertEquals(emptyList(), harness.ran) }
}

/** The text layout of the label [text], which carries the content color it is drawn in. */
@OptIn(ExperimentalTestApi::class)
fun TileScreen.label(text: String): TextLayoutResult = mutableListOf<TextLayoutResult>().also { results ->
    runOnIdle { onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results) }
}.single()

/** Where the label [text] is, relative to the left of the tile. */
@OptIn(ExperimentalTestApi::class)
fun TileScreen.labelStart(text: String): Float =
    onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left - node().fetchSemanticsNode().boundsInRoot.left

/** The space after the label [text], up to the right of the tile. */
@OptIn(ExperimentalTestApi::class)
fun TileScreen.spaceAfterLabel(text: String): Float =
    node().fetchSemanticsNode().boundsInRoot.right - onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.right

/** The color of the container: a pixel inside its left edge, halfway down. */
fun PixelMap.container(): Color = at(4, height / 2)

/** How far from the left the button starts on its first row, which grows with the corner radius. */
fun PixelMap.corner(): Int = themeColor { background }.let { background -> (0 until width).first { x -> at(x, 0) != background } }

/** As [corner], for a button whose shadow falls on its corners: where [color], its container, starts. */
fun PixelMap.cornerOf(color: Color): Int = (0 until width).first { x -> at(x, 0) == color }

/** The value the tile exposes to a data read at the moment the event [id] runs, for each time it runs. */
fun TileScreen.valuesReadBy(id: String): List<Any?> = mutableListOf<Any?>().also { values ->
    harness.scripts[id] = { values += tilesValueProducer.getValueWithKey(TILE, "value")?.get("value") }
}

/** The events of a tile with a checked state, each named after its trigger. */
val checkListeners = listOf(
    listener("check", EventTriggers.onCheck()), listener("uncheck", EventTriggers.onUncheck()), listener("changed", EventTriggers.onCheckChanged())
)

/** Checks that the toggle [make] builds, unchecked, flips on each tap, fires its triggers without data, and exposes its state. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.flipsAndTellsOnEachTap(checkedOf: (TileSchema?) -> Boolean, make: (List<EventSchema>) -> TileSchema) {
    given { show(make(checkListeners)) }

    val read = given { valuesReadBy("changed") }

    case("a tap") {
        given { node().assertIsOff() }

        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then {
            node().assertIsOn()
            assertEquals<List<Pair<String, Any?>>>(listOf("check" to null, "changed" to null), harness.received)
            assertEquals(true, checkedOf(harness.screen.find(TILE)))
        }
    }

    case("another tap") {
        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then {
            node().assertIsOff()
            assertEquals(listOf("check", "changed", "uncheck", "changed"), harness.ran)
            assertEquals<List<Any?>>(listOf(true, false), read)
        }
    }

    case("a change from the server") {
        whenever { update("checked" to true) }

        then {
            node().assertIsOn()
            assertEquals(4, harness.ran.size, "a change from the server fires nothing")
        }
    }
}

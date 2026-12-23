package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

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
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.update
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** What a user can be doing to a button. */
enum class Interaction { NONE, PRESSED, FOCUSED, HOVERED }

private const val ROOM = "room"

/** How many pixels around [tile] its shadow changes, during [interaction]. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.shadowOf(tile: TileSchema, interaction: Interaction = Interaction.NONE): Int {
    onKeyboard = true
    show(
        BoxTileSchema(
            id = ROOM, events = null, tiles = persistentListOf(tile), style = fixedStyle(240, 160), searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.Center
        )
    )
    when (interaction) {
        Interaction.NONE -> Unit
        Interaction.PRESSED -> node().performTouchInput { down(center) }
        Interaction.FOCUSED -> node().requestFocus()
        Interaction.HOVERED -> node().performMouseInput { moveTo(center) }
    }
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
    if (interaction == Interaction.PRESSED) node().performTouchInput { up() }
    if (interaction == Interaction.HOVERED) node().performMouseInput { exit() }
    waitForIdle()
    return changed
}

/** Checks that each interaction uses the elevation [make] is given for it, and no other's. */
suspend fun TileScreen.eachInteractionHasItsOwnElevation(make: (Map<Interaction, ElevationSchema>) -> TileSchema) {
    fun elevations(ofInteraction: Int, ofTheOthers: Int, interaction: Interaction): Map<Interaction, ElevationSchema> =
        Interaction.entries.associateWith { ElevationSchema.Dp(if (it == interaction) ofInteraction else ofTheOthers) }

    Interaction.entries.forEach { interaction ->
        assertTrue(shadowOf(make(elevations(12, 0, interaction)), interaction) > 0, "raised only when $interaction, during it")
        assertEquals(0, shadowOf(make(elevations(0, 12, interaction)), interaction), "flat only when $interaction, during it")
    }
}

/** Checks that the button [make] builds fires `OnClick`, and only it, once per tap and without data. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.aTapFiresOnClickOnce(make: (List<EventSchema>) -> TileSchema) {
    show(make(listOf(listener("click", EventTriggers.onClick()), listener("long", EventTriggers.onLongPress()))))

    node().performTouchInput { click() }
    waitForIdle()
    assertEquals<List<Pair<String, Any?>>>(listOf("click" to null), harness.received)

    node().performTouchInput { click() }
    waitForIdle()
    assertEquals(listOf("click", "click"), harness.ran)
}

/** Checks that the button [tile] is announced as disabled and that a tap on it does nothing. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.isDisabledForReal(tile: TileSchema) {
    show(tile)
    node().assertIsNotEnabled().performTouchInput { click() }
    waitForIdle()
    assertEquals(emptyList(), harness.ran)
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
suspend fun TileScreen.flipsAndTellsOnEachTap(checkedOf: (TileSchema?) -> Boolean, make: (List<EventSchema>) -> TileSchema) {
    show(make(checkListeners))
    val read = valuesReadBy("changed")
    node().assertIsOff()

    node().performTouchInput { click() }
    waitForIdle()
    node().assertIsOn()
    assertEquals<List<Pair<String, Any?>>>(listOf("check" to null, "changed" to null), harness.received)
    assertEquals(true, checkedOf(harness.screen.find(TILE)))

    node().performTouchInput { click() }
    waitForIdle()
    node().assertIsOff()
    assertEquals(listOf("check", "changed", "uncheck", "changed"), harness.ran)
    assertEquals<List<Any?>>(listOf(true, false), read)

    update("checked" to true)
    node().assertIsOn()
    assertEquals(4, harness.ran.size, "a change from the server fires nothing")
}

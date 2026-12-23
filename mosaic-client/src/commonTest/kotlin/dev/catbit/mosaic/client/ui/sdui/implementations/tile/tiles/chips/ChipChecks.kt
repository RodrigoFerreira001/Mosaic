package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.aTapFiresOnClickOnce
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.labelStart
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.shadowDuring
import dev.catbit.mosaic.client.test.support.spaceAfterLabel
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The label of every chip under test. */
const val LABEL = "Near the beach"

/** The space a chip keeps on each side of its label, besides the content padding. */
private const val LABEL_PADDING = 8

/** The parts of a chip that have a color of their own. */
enum class Part { CONTAINER, LABEL, LEADING, TRAILING }

/** The states a chip has colors for. */
enum class ChipState(val enabled: Boolean, val selected: Boolean) {
    ENABLED(true, false), DISABLED(false, false), SELECTED(true, true), DISABLED_SELECTED(false, true)
}

/** A color set to red: the [parts] it is meant to paint, and the [states] it is meant to paint them in. */
class RedColor<C>(val name: String, val colors: C, val parts: Set<Part>, val states: Set<ChipState>)

/** An icon without a color of its own, so that it takes the one the chip gives it. */
val plainIcon = IconSchema(name = "star", size = 24)

/** The color of each part of the chip shown now, on screen; the trailing one only when it has a trailing icon. */
fun TileScreen.colorsShown(): Map<Part, Color> {
    val pixels = pixels()
    val container = pixels.at(2, pixels.height / 2)
    fun iconIn(columns: IntRange) = columns
        .flatMap { x -> (4 until pixels.height - 4).map { y -> pixels.at(x, y) } }
        .maxBy { abs(it.red - container.red) + abs(it.green - container.green) + abs(it.blue - container.blue) }

    return buildMap {
        put(Part.CONTAINER, container)
        put(Part.LABEL, label(LABEL).layoutInput.style.color)
        put(Part.LEADING, iconIn(2 until labelStart(LABEL).toInt()))
        if (spaceAfterLabel(LABEL) > 24) put(Part.TRAILING, iconIn((pixels.width - spaceAfterLabel(LABEL)).toInt() + 1 until pixels.width - 2))
    }
}

/** Checks two colors are the same but for the rounding of blending them. */
fun assertSameColor(expected: Color, actual: Color, message: String) = assertTrue(
    abs(expected.red - actual.red) < 0.015f && abs(expected.green - actual.green) < 0.015f && abs(expected.blue - actual.blue) < 0.015f,
    "$message: expected $expected, was $actual"
)

/** Checks that each of [reds] paints its parts, in its states, and changes nothing else in any of [states]. */
suspend fun <C> TileScreen.eachColorPaintsOnlyItsPart(states: List<ChipState>, reds: List<RedColor<C>>, make: (ChipState, C?) -> TileSchema) {
    states.forEach { state ->
        show(make(state, null))
        val default = colorsShown()
        reds.forEach { red ->
            show(make(state, red.colors))
            val shown = colorsShown()
            val painted = if (state in red.states) red.parts else emptySet()
            painted.forEach { assertSameColor(redColor, shown.getValue(it), "${red.name} while $state: $it") }
            // A disabled icon is translucent, so on another container it shows another color.
            val comparable = if (Part.CONTAINER in painted) setOf(Part.LABEL) else default.keys
            (comparable - painted).forEach { assertSameColor(default.getValue(it), shown.getValue(it), "${red.name} while $state leaves $it") }
        }
    }
}

/** Checks the shape and the border of the chip [make] builds, filled with red and without elevation. */
suspend fun TileScreen.theShapeAndTheBorderAreItsOwn(name: String, make: (ShapeSchema?, BorderStrokeSchema?) -> TileSchema) {
    val blue = BorderStrokeSchema(ColorSchema.Hex("#0000FF"), 3)
    val background = themeColor { background }

    val default = looks(make(null, null)).corner()
    assertTrue(default in 1..5, "$name: slightly rounded by default, starts at $default")
    assertEquals(0, looks(make(ShapeSchema.Rectangle, null)).corner(), "$name: rectangle")

    val cut = looks(make(ShapeSchema.CutCornerRectangle(RadiusSchema(12, 12, 12, 12)), blue))
    assertEquals(12f, cut.corner().toFloat(), 2f, "$name: cut corner")
    assertEquals(background, cut.at(3, 3), "$name: the corner is cut off")
    assertEquals(blueColor, cut.at(7, 7), "$name: the border follows the cut")
    assertEquals(listOf(blueColor, redColor), listOf(cut.at(cut.width / 2, 2), cut.at(cut.width / 2, 4)), "$name: the border is 3 dp")
}

/** Whether the chip [tile], a red rectangle, has a line of another color around it. */
suspend fun TileScreen.isOutlined(tile: TileSchema): Boolean = looks(tile).let { it.at(it.width / 2, 0) != redColor }

/** Checks that the content padding [make] is given is the space around the content, where the label keeps a padding of its own. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.theContentPaddingIsTheSpaceAroundTheContent(name: String, make: (PaddingSchema) -> TileSchema) {
    show(make(PaddingSchema(top = 30, end = 50, bottom = 40, start = 5)))

    val label = onNodeWithText(LABEL, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val tile = node().fetchSemanticsNode().boundsInRoot
    assertEquals(5f + LABEL_PADDING, label.left - tile.left, 1f, "$name start")
    assertEquals(50f + LABEL_PADDING, tile.right - label.right, 1f, "$name end")
    assertEquals(30f, label.top - tile.top, 1f, "$name top")
    assertEquals(40f, tile.bottom - label.bottom, 1f, "$name bottom")
}

/** The shadow of [tile] while a finger drags over it. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.shadowWhileDragged(tile: TileSchema): Int = shadowDuring(
    tile = tile,
    start = {
        node().performTouchInput {
            down(center)
            moveBy(Offset(30f, 0f))
        }
    },
    end = { node().performTouchInput { up() } }
)

/** Checks that a tap on the label and on each icon of the chip [make] builds does the same: fires `OnClick`, once and without data. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.aTapAnywhereFiresOnClickOnce(make: (List<EventSchema>) -> TileSchema) {
    aTapFiresOnClickOnce(make)

    show(make(listOf(listener("click", EventTriggers.onClick()))))
    node().performTouchInput { click(Offset(16f, centerY)) }
    waitForIdle()
    assertEquals(listOf("click"), harness.ran, "on the start")
    node().performTouchInput { click(Offset(right - 16f, centerY)) }
    waitForIdle()
    assertEquals(listOf("click", "click"), harness.ran, "on the end")
}

/** Checks that the unselected chip [make] builds flips on each tap, wherever it lands, tells it, and exposes its state. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.selectsAndTellsOnEachTap(selectedOf: (TileSchema?) -> Boolean, make: (List<EventSchema>) -> TileSchema) {
    show(make(checkListeners))
    val read = valuesReadBy("changed")
    node().assertIsNotSelected()

    node().performTouchInput { click() }
    waitForIdle()
    node().assertIsSelected()
    assertEquals<List<Pair<String, Any?>>>(listOf("check" to null, "changed" to null), harness.received)
    assertEquals(true, selectedOf(harness.screen.find(TILE)))

    node().performTouchInput { click(Offset(right - 16f, centerY)) }
    waitForIdle()
    node().assertIsNotSelected()
    assertEquals(listOf("check", "changed", "uncheck", "changed"), harness.ran)
    assertEquals<List<Any?>>(listOf(true, false), read)

    update("selected" to true)
    node().assertIsSelected()
    assertEquals(4, harness.ran.size, "a change from the server fires nothing")
}

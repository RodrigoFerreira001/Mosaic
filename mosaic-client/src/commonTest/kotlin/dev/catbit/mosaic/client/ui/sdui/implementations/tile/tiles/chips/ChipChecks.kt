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
import dev.catbit.mosaic.client.test.support.drawnOver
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
import dev.catbit.mosaic.test.TestCase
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

/** An icon without a color of its own, so that it takes the one the chip gives it. */
val plainIcon = IconSchema(name = "star", size = 24)

/** The color of each part of the chip shown now, on screen; the trailing one only when it has a trailing icon. */
fun TileScreen.colorsShown(): Map<Part, Color> {
    val pixels = pixels()
    val container = pixels.at(2, pixels.height / 2)
    fun iconIn(columns: IntRange) = pixels.drawnOver(container, columns, 4 until pixels.height - 4)

    return buildMap {
        put(Part.CONTAINER, container)
        put(Part.LABEL, label(LABEL).layoutInput.style.color)
        put(Part.LEADING, iconIn(2 until labelStart(LABEL).toInt()))
        if (spaceAfterLabel(LABEL) > 24) put(Part.TRAILING, iconIn((pixels.width - spaceAfterLabel(LABEL)).toInt() + 1 until pixels.width - 2))
    }
}

/** The icons of a disabled chip are translucent, so on another container they show another color. */
val iconsOverContainer = mapOf(Part.CONTAINER to setOf(Part.LEADING, Part.TRAILING))

/** Checks the shape and the border of the chip [make] builds, filled with red and without elevation. */
suspend fun TestCase<TileScreen>.theShapeAndTheBorderAreItsOwn(name: String, make: (ShapeSchema?, BorderStrokeSchema?) -> TileSchema) {
    val blue = given { BorderStrokeSchema(ColorSchema.Hex("#0000FF"), 3) }

    val background = given { themeColor { background } }

    case("the default") {
        val default = whenever { looks(make(null, null)).corner() }

        then {
            assertTrue(default in 1..5, "$name: slightly rounded by default, starts at $default")
            assertEquals(0, looks(make(ShapeSchema.Rectangle, null)).corner(), "$name: rectangle")
        }
    }

    case("a cut corner") {
        val cut = whenever { looks(make(ShapeSchema.CutCornerRectangle(RadiusSchema(12, 12, 12, 12)), blue)) }

        then {
            assertEquals(12f, cut.corner().toFloat(), 2f, "$name: cut corner")
            assertEquals(background, cut.at(3, 3), "$name: the corner is cut off")
            assertEquals(blueColor, cut.at(7, 7), "$name: the border follows the cut")
            assertEquals(listOf(blueColor, redColor), listOf(cut.at(cut.width / 2, 2), cut.at(cut.width / 2, 4)), "$name: the border is 3 dp")
        }
    }
}

/** Whether the chip [tile], a red rectangle, has a line of another color around it. */
suspend fun TileScreen.isOutlined(tile: TileSchema): Boolean = looks(tile).let { it.at(it.width / 2, 0) != redColor }

/** Checks that the content padding [make] is given is the space around the content, where the label keeps a padding of its own. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theContentPaddingIsTheSpaceAroundTheContent(name: String, make: (PaddingSchema) -> TileSchema) {
    given { show(make(PaddingSchema(top = 30, end = 50, bottom = 40, start = 5))) }

    val label = given { onNodeWithText(LABEL, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot }

    val tile = whenever { node().fetchSemanticsNode().boundsInRoot }

    then {
        assertEquals(5f + LABEL_PADDING, label.left - tile.left, 1f, "$name start")
        assertEquals(50f + LABEL_PADDING, tile.right - label.right, 1f, "$name end")
        assertEquals(30f, label.top - tile.top, 1f, "$name top")
        assertEquals(40f, tile.bottom - label.bottom, 1f, "$name bottom")
    }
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
suspend fun TestCase<TileScreen>.aTapAnywhereFiresOnClickOnce(make: (List<EventSchema>) -> TileSchema) {
    aTapFiresOnClickOnce(make)

    given { show(make(listOf(listener("click", EventTriggers.onClick())))) }

    case("a tap on the start") {
        whenever {
            node().performTouchInput { click(Offset(16f, centerY)) }
            waitForIdle()
        }

        then { assertEquals(listOf("click"), harness.ran) }
    }

    case("a tap on the end") {
        whenever {
            node().performTouchInput { click(Offset(right - 16f, centerY)) }
            waitForIdle()
        }

        then { assertEquals(listOf("click", "click"), harness.ran) }
    }
}

/** Checks that the unselected chip [make] builds flips on each tap, wherever it lands, tells it, and exposes its state. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.selectsAndTellsOnEachTap(selectedOf: (TileSchema?) -> Boolean, make: (List<EventSchema>) -> TileSchema) {
    given { show(make(checkListeners)) }

    val read = given { valuesReadBy("changed") }

    case("a tap") {
        given { node().assertIsNotSelected() }

        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then {
            node().assertIsSelected()
            assertEquals<List<Pair<String, Any?>>>(listOf("check" to null, "changed" to null), harness.received)
            assertEquals(true, selectedOf(harness.screen.find(TILE)))
        }
    }

    case("another tap") {
        whenever {
            node().performTouchInput { click(Offset(right - 16f, centerY)) }
            waitForIdle()
        }

        then {
            node().assertIsNotSelected()
            assertEquals(listOf("check", "changed", "uncheck", "changed"), harness.ran)
            assertEquals<List<Any?>>(listOf(true, false), read)
        }
    }

    case("a change from the server") {
        whenever { update("selected" to true) }

        then {
            node().assertIsSelected()
            assertEquals(4, harness.ran.size, "a change from the server fires nothing")
        }
    }
}

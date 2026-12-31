package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SegmentedButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SegmentedButtonItemSchema
import dev.catbit.mosaic.test.TestCase
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val red = ColorSchema.Hex("#FF0000")
private val blue = ColorSchema.Hex("#0000FF")
private val green = ColorSchema.Hex("#00FF00")

val dayWeekMonth = listOf("day" to "Day", "week" to "Week", "month" to "Month").map { (id, label) -> SegmentedButtonItemSchema(id, label) }

fun TileScreen.segment(id: String) = node(itemTestTag(TILE, id))

private fun TileScreen.place(id: String): Rect = segment(id).fetchSemanticsNode().boundsInRoot

private fun TileScreen.drawnSegment(id: String) = pixels(itemTestTag(TILE, id))

@OptIn(ExperimentalTestApi::class)
fun TileScreen.tapSegment(id: String) {
    segment(id).performTouchInput { click() }
    waitForIdle()
}

/** What both segmented rows do alike, for the row [make] builds of the given segments, selected ids and space. */
@OptIn(ExperimentalTestApi::class)
class SegmentChecks(private val make: (List<SegmentedButtonItemSchema>, String?, Int?) -> TileSchema) {

    suspend fun TestCase<TileScreen>.eachSegmentHasTheShapeOfItsPosition() {
        whenever { show(make(dayWeekMonth.map { it.copy(colors = SegmentedButtonColorsSchema(inactiveContainerColor = red, inactiveBorderColor = red)) }, null, null)) }

        then {
            val corners = dayWeekMonth.map { item ->
                val drawn = drawnSegment(item.id)
                val top = (0 until drawn.height).first { drawn.at(drawn.width / 2, it) == redColor }
                (drawn.at(1, top) == redColor) to (drawn.at(drawn.width - 2, top) == redColor)
            }
            assertEquals(listOf(false to true, true to true, true to false), corners, "a corner is filled only where it is square")
        }
    }

    suspend fun TestCase<TileScreen>.theSpaceIsTheOverlapOfTheBorders() {
        forEachCase(listOf(null to 1f, 0 to 0f, 12 to 12f)) { (space, overlap) ->
            whenever { show(make(dayWeekMonth, null, space)) }

            then { assertEquals(overlap, place("day").right - place("week").left, 0.5f) }
        }
    }

    suspend fun TestCase<TileScreen>.eachStateHasItsOwnColors() {
        val states = given {
            mapOf(
                (true to true) to SegmentedButtonColorsSchema(activeContainerColor = red, activeContentColor = blue, activeBorderColor = green),
                (true to false) to SegmentedButtonColorsSchema(inactiveContainerColor = red, inactiveContentColor = blue, inactiveBorderColor = green),
                (false to true) to SegmentedButtonColorsSchema(disabledActiveContainerColor = red, disabledActiveContentColor = blue, disabledActiveBorderColor = green),
                (false to false) to SegmentedButtonColorsSchema(disabledInactiveContainerColor = red, disabledInactiveContentColor = blue, disabledInactiveBorderColor = green)
            )
        }

        forEachCase(states.keys) { (enabled, selected) ->
            forEachCase(states) { (state, colors) ->
                whenever { show(make(listOf(dayWeekMonth[0].copy(enabled = enabled, colors = colors)), "day".takeIf { selected }, null)) }

                then {
                    val drawn = drawnSegment("day")
                    val applied = state == (enabled to selected)
                    val name = "colors of $state, enabled $enabled, selected $selected"
                    assertEquals(applied, drawn.at(drawn.width / 2, drawn.height - 8) == redColor || drawn.at(6, drawn.height / 2) == redColor, "$name: container")
                    assertEquals(applied, label("Day").layoutInput.style.color == blueColor, "$name: content")
                    assertEquals(applied, drawn.boundsOf(Color(0xFF00FF00)) != null, "$name: border")
                }
            }
        }
    }

    suspend fun TestCase<TileScreen>.theBorderAndThePaddingReplaceTheDefaults() {
        case("the border") {
            whenever { show(make(listOf(dayWeekMonth[0].copy(border = BorderStrokeSchema(blue, 4))), null, null)) }

            then {
                val drawn = drawnSegment("day")
                assertEquals(4, (0 until drawn.height / 2).count { drawn.at(drawn.width / 2, it) == blueColor })
            }
        }

        case("the padding") {
            given { show(make(listOf(dayWeekMonth[0]), null, null)) }

            val before = given { place("day") }

            whenever { show(make(listOf(dayWeekMonth[0].copy(contentPadding = PaddingSchema(top = 30, end = 50, bottom = 40, start = 20))), null, null)) }

            then {
                val label = onNodeWithText("Day", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
                assertEquals(listOf(30f, 40f), listOf(label.top - place("day").top, place("day").bottom - label.bottom))
                assertTrue(place("day").width > before.width)
            }
        }
    }

    suspend fun TestCase<TileScreen>.theIconGivesWayToACheckMarkWhileSelected() {
        fun TileScreen.iconOf(id: String) = drawnSegment(id).boundsOf(redColor)

        case("the size of the icon") {
            val (default, regular, large) = whenever {
                listOf(null, 18, 36).map { size ->
                    show(make(listOf(dayWeekMonth[0].copy(icon = IconSchema("home", red, size))), null, null))
                    iconOf("day")?.let { it[2] - it[0] } ?: 0
                }
            }

            then {
                assertTrue(default > 0, "the icon is drawn")
                assertEquals(regular, default, "18 dp without a size")
                assertTrue(large > default * 3 / 2)
            }
        }

        case("selected with an icon") {
            whenever { show(make(listOf(dayWeekMonth[0].copy(icon = IconSchema("home", red, 24))), "day", null)) }

            then { assertNull(iconOf("day"), "the check mark replaces it") }
        }

        case("selected without an icon nor a label") {
            val bare = given {
                val colors = SegmentedButtonColorsSchema(activeContainerColor = red, activeBorderColor = red, inactiveContainerColor = red, inactiveBorderColor = red)
                listOf(dayWeekMonth[0].copy(label = null, colors = colors))
            }
            val empty = given { show(make(bare, null, null)).let { drawnSegment("day") } }

            whenever { show(make(bare, "day", null)) }

            then { assertFalse(empty.sameAs(drawnSegment("day")), "only the check mark is drawn") }
        }
    }

    suspend fun TestCase<TileScreen>.aDisabledSegmentFiresNothing() {
        case("a tap on the disabled one") {
            given {
                show(make(listOf(dayWeekMonth[0].copy(enabled = false), dayWeekMonth[1]), null, null))
                segment("day").assertIsNotEnabled()
            }

            whenever { tapSegment("day") }

            then { assertEquals(emptyList(), harness.ran) }
        }

        case("a tap on the enabled one") {
            whenever { tapSegment("week") }

            then { assertTrue(harness.ran.isNotEmpty()) }
        }
    }
}

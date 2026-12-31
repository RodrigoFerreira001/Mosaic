package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import dev.catbit.mosaic.client.test.support.countInColumn
import androidx.compose.ui.unit.toSize
import androidx.compose.foundation.layout.height
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation3.runtime.NavBackStack
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.drawnOver
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.menuItemIcon
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationController
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.max
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** An item of a bar or a rail, whichever tile it goes in. */
data class Destination(
    val id: String,
    val label: String? = id,
    val icon: IconSchema = menuItemIcon,
    val enabled: Boolean? = null,
    val badgeText: String? = null,
    val selectedIcon: IconSchema? = null,
    val screenId: String? = null,
    val navigatorId: String? = null
)

enum class DestinationPart { ICON, LABEL, INDICATOR }

enum class DestinationState { SELECTED, UNSELECTED, DISABLED }

/** A tile of destinations: how to build it, the trigger of its items and the item its holder keeps selected. */
class DestinationsTile(
    val build: (items: List<Destination>, selected: String, events: List<EventSchema>) -> TileSchema,
    val clickOn: (String) -> EventTrigger,
    val selectedIn: (TileSchema?) -> String,
    val selectedField: String = "selectedItemId"
) {
    val two = listOf(Destination("a"), Destination("b"))

    fun make(items: List<Destination>, events: List<EventSchema> = emptyList(), selected: String = "a") = build(items, selected, events)
}

fun item(id: String) = itemTestTag(TILE, id)

/** Where the item [id] is, from the top start of the tile, whether or not it is on screen. */
@OptIn(ExperimentalTestApi::class)
fun TileScreen.itemPlace(id: String): Rect = node(item(id)).fetchSemanticsNode().let {
    Rect(it.positionInRoot - node().fetchSemanticsNode().positionInRoot, it.size.toSize())
}

@OptIn(ExperimentalTestApi::class)
fun TileScreen.tapItem(id: String) {
    node(item(id)).performClick()
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
fun TileScreen.onlySelected(id: String, among: List<String> = listOf("a", "b")) = among.forEach {
    if (it == id) node(item(it)).assertIsSelected() else node(item(it)).assertIsNotSelected()
}

/** A tap selects the item and tells its own trigger, without data, also when it was already selected; the server selects in silence. */
suspend fun TestCase<TileScreen>.aTapSelectsAndTells(tile: DestinationsTile) {
    case("a tap on another item") {
        given {
            show(tile.make(tile.two, listOf(listener("a", tile.clickOn("a")), listener("b", tile.clickOn("b")))))
            onlySelected("a")
        }

        whenever { tapItem("b") }

        then {
            onlySelected("b")
            assertEquals("b", tile.selectedIn(harness.screen.find(TILE)))
            assertEquals<List<Pair<String, Any?>>>(listOf("b" to null), harness.received)
        }
    }

    case("a tap on the selected item") {
        whenever { tapItem("b") }

        then {
            onlySelected("b")
            assertEquals(listOf("b", "b"), harness.ran)
        }
    }

    case("the server selects") {
        whenever { update(tile.selectedField to "a") }

        then {
            onlySelected("a")
            assertEquals(listOf("b", "b"), harness.ran)
        }
    }
}

/** An event of the tap has the last word about what ends up selected. */
suspend fun TestCase<TileScreen>.anEventOfTheTapDecidesTheSelection(tile: DestinationsTile) {
    given {
        val back = UpdateTilesEventSchema(
            "back", tile.clickOn("b"), null, persistentListOf(Update(TILE, UpdateData.Inline(mapOf(tile.selectedField to "a"))))
        )
        show(tile.make(tile.two, listOf(listener("b", tile.clickOn("b")), back)))
    }

    whenever { tapItem("b") }

    then {
        assertEquals(listOf("b"), harness.ran)
        assertEquals("a", tile.selectedIn(harness.screen.find(TILE)))
        onlySelected("a")
    }
}

/** A disabled item is announced as such, and a tap on it neither tells nor selects. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.aDisabledItemDoesNothing(tile: DestinationsTile) {
    given {
        show(tile.make(listOf(Destination("a"), Destination("b", enabled = false)), listOf(listener("b", tile.clickOn("b")))))
        node(item("a")).assertIsEnabled()
        node(item("b")).assertIsNotEnabled()
    }

    whenever { tapItem("b") }

    then {
        assertEquals(emptyList(), harness.ran)
        onlySelected("a")
    }
}

/** Items of the same width fill the tile side by side, whatever its style says of the width and whatever holds it. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theItemsShareTheWidth(make: (StyleSchema) -> TileSchema, width: (Float) -> Float) {
    val fixed = given { fixedStyle(width = 400) }

    val fill = given { fixed.copy(size = SizeSchema(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Wrap)) }

    forEachCase(listOf(fixed, fill, fill.copy(size = SizeSchema(SizeSchema.Behavior.Horizontal.Fill(max = 300), SizeSchema.Behavior.Vertical.Wrap)), fixedStyle())) { style ->
        given { show(column("holder", make(style))) }

        val bar = whenever { node().fetchSemanticsNode().size.width.toFloat() }

        then {
            assertEquals(width(bar), itemPlace("a").width, 1f, "a in ${style.size}")
            assertEquals(width(bar), itemPlace("b").width, 1f, "b in ${style.size}")
            assertTrue(itemPlace("a").right <= itemPlace("b").left + 8f && itemPlace("b").right <= bar, "${itemPlace("a")} ${itemPlace("b")} in $bar")
        }
    }
}

/** A `null` badge draws nothing, an empty one a dot and any other its text, in the error color. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theBadgeIsNothingADotOrAText(tile: DestinationsTile) {
    val error = given { themeColor { error } }

    suspend fun TileScreen.size(badge: String?): Int = show(tile.make(listOf(Destination("a", badgeText = badge)))).let {
        pixels(item("a")).boundsOf(error)?.let { (left, _, right, _) -> right - left + 1 } ?: 0
    }

    val (none, dot, text) = whenever { listOf(null, "", "12").map { size(it) } }

    then {
        assertEquals(0, none)
        assertTrue(dot in 4..8, "the dot is $dot wide")
        assertTrue(text > dot)
        onNodeWithText("12", useUnmergedTree = true).assertIsDisplayed()
    }
}

/** The icon is filled while its item is selected, or replaced by `selectedIcon` when it has one. */
suspend fun TestCase<TileScreen>.theSelectedItemHasItsOwnIcon(tile: DestinationsTile) {
    fun PixelMap.inked(): Int = (0 until width).sumOf { countInColumn(it, Color.Green) }

    suspend fun TileScreen.look(icon: String, selectedIcon: String?, selected: Boolean): PixelMap {
        val item = Destination("a", icon = IconSchema(icon, color = green), selectedIcon = selectedIcon?.let { IconSchema(it, color = green) })
        show(tile.make(listOf(item, Destination("b")), selected = if (selected) "a" else "b"))
        return pixels(item("a"))
    }

    case("selected with an icon of its own") {
        val own = whenever { look("home", "search", true) }

        then {
            assertTrue(own.sameAs(look("star", "search", true)), "it replaces the other one")
            assertFalse(own.sameAs(look("home", "home", true)))
        }
    }

    case("selected without an icon of its own") {
        val filled = whenever { look("home", null, true) }

        then { assertTrue(look("home", "home", true).inked() < filled.inked(), "the icon is filled") }
    }

    case("not selected") {
        val kept = whenever { look("home", "search", false) }

        then { assertTrue(kept.sameAs(look("home", null, false)), "the icon is kept") }
    }
}

/** The item bound to the screen on top of its navigator is the selected one, and it follows the navigation. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theSelectionFollowsTheNavigator(tile: DestinationsTile) {
    val stack = given { NavBackStack(ScreenNavKey("first")) }

    given {
        show(tile.make(listOf(Destination("a", screenId = "first", navigatorId = "inner"), Destination("b", screenId = "second", navigatorId = "inner"))))
        runOnIdle { harness.screen.koin.get<NavigatorsHolder>().registerNavigator("inner", NavigationController(stack)) }
        onlySelected("a")
    }

    case("another screen on top") {
        whenever { runOnIdle { stack.add(ScreenNavKey("second")) } }

        then { onlySelected("b") }
    }

    case("a tap on an item that does not navigate") {
        whenever { tapItem("a") }

        then { onlySelected("b") }
    }

    case("back to the first screen") {
        whenever { runOnIdle { stack.removeAt(1) } }

        then { onlySelected("a") }
    }
}

private val green = ColorSchema.Hex("#00FF00")

/**
 * Checks that each of [reds] paints its part of an item, in its states, and changes nothing else. [make] builds the
 * tile with the given items, selected item and colors.
 */
@OptIn(ExperimentalTestApi::class)
suspend fun <C> TestCase<TileScreen>.eachItemColorPaintsOnlyItsPart(
    reds: List<RedColor<C, DestinationPart, DestinationState>>,
    make: (List<Destination>, String, C?) -> TileSchema
) = forEachCase(DestinationState.entries) { state ->
    val selected = given { if (state == DestinationState.SELECTED) "a" else "b" }

    val enabled = given { state != DestinationState.DISABLED }

    val (left, top, right, bottom) = given {
        show(make(listOf(Destination("a", icon = menuItemIcon.copy(color = green), enabled = enabled), Destination("b")), selected, null))
        checkNotNull(pixels(item("a")).boundsOf(Color.Green)) { "no icon while $state" }
    }

    eachColorPaintsOnlyItsPart(
        states = listOf(state),
        reds = reds,
        partsShown = {
            val pixels = pixels(item("a"))
            val behind = pixels.at(left - 6, (top + bottom) / 2)
            mapOf(
                DestinationPart.ICON to pixels.drawnOver(behind, left..right, top..bottom),
                DestinationPart.LABEL to label("a").layoutInput.style.color,
                DestinationPart.INDICATOR to behind
            )
        },
        make = { _, colors -> make(listOf(Destination("a", enabled = enabled), Destination("b")), selected, colors) }
    )
}

/** How many pixels are closer to red than to anything else. */
fun PixelMap.reddish(): Int = (0 until height).sumOf { y -> (0 until width).count { x -> at(x, y).let { it.red > it.green + 0.3f && it.red > it.blue + 0.3f } } }

val gestures = listOf(listener("click", EventTriggers.onClick()), listener("long", EventTriggers.onLongPress()))

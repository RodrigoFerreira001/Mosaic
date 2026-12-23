package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import androidx.compose.foundation.layout.visible
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.type
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.countInColumn
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabDividerSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabIndicatorSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.TabsTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TabsTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val green = ColorSchema.Hex("#00FF00")
    private val kinds = TabsTileSchema.Type.entries.flatMap { type -> listOf(type to false, type to true) }

    private fun tabs(
        items: List<Destination> = listOf(Destination("a"), Destination("b")),
        selected: String = "a",
        events: List<EventSchema> = emptyList(),
        kind: Pair<TabsTileSchema.Type, Boolean> = TabsTileSchema.Type.PRIMARY to false,
        icons: Boolean = true
    ) = TabsTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(width = 400), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, selectedTabId = selected, tabType = kind.first, scrollable = kind.second,
        tabItems = items.map { TabsTileSchema.TabItem(it.id, it.label, it.icon.takeIf { icons }, it.badgeText, it.enabled, it.screenId, it.navigatorId) }.toPersistentList()
    )

    private fun kindOf(kind: Pair<TabsTileSchema.Type, Boolean>, position: TabsTileSchema.IconPosition? = null) = DestinationsTile(
        { items, selected, events -> tabs(items, selected, events, kind).copy(iconPosition = position) },
        EventTriggers::onTabItemClick,
        { (it as TabsTileSchema).selectedTabId },
        "selectedTabId"
    )

    private val tile = kindOf(kinds.first())

    @Test
    fun aTapSelectsAndTellsInEveryKindOfRow() = tileScreenTest {
        kinds.forEach { aTapSelectsAndTells(kindOf(it)) }
        aTapSelectsAndTells(kindOf(kinds.first(), TabsTileSchema.IconPosition.START))
    }

    @Test
    fun anEventOfTheTapDecidesTheSelection() = tileScreenTest { anEventOfTheTapDecidesTheSelection(tile) }

    @Test
    fun aDisabledTabDoesNothing() = tileScreenTest {
        aDisabledItemDoesNothing(tile)
        aDisabledItemDoesNothing(kindOf(kinds.first(), TabsTileSchema.IconPosition.START))
    }

    @Test
    fun aDisabledTabLooksLikeTheOthers() = tileScreenTest {
        val colored = tabs().copy(unselectedContentColor = green)
        val enabled = looks(colored)
        assertTrue(enabled.sameAs(looks(colored.copy(tabItems = persistentListOf(colored.tabItems[0], colored.tabItems[1].copy(enabled = false))))))
    }

    @Test
    fun theBadgeIsNothingADotOrATextWithAndWithoutAnIcon() = tileScreenTest {
        theBadgeIsNothingADotOrAText(tile)
        theBadgeIsNothingADotOrAText(DestinationsTile({ items, selected, events -> tabs(items, selected, events, icons = false) }, EventTriggers::onTabItemClick, { "" }))
    }

    @Test
    fun theSelectionFollowsTheNavigator() = tileScreenTest { theSelectionFollowsTheNavigator(tile) }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { tabs().copy(visibility = it) } }

    @Test
    fun anUnknownSelectionPutsTheIndicatorUnderTheFirstTabAndSelectsNone() = tileScreenTest {
        suspend fun indicator(selected: String) = looks(tabs(selected = selected).copy(indicator = TabIndicatorSchema(color = red))).boundsOf(redColor)

        assertEquals(indicator("a"), indicator("gone"))
        assertFalse(indicator("a") == indicator("b"))
        show(tabs(selected = "gone"))
        onlySelected("gone")
    }

    @Test
    fun withoutTabsItIsNotThere() = tileScreenTest {
        show(column("root", tabs(emptyList())))
        node().assertDoesNotExist()
    }

    @Test
    fun aTabCanHaveOnlyALabelOrOnlyAnIcon() = tileScreenTest {
        listOf(null, TabsTileSchema.IconPosition.START).forEach { position ->
            show(tabs(listOf(Destination("a", label = null), Destination("b")), icons = true).copy(iconPosition = position))
            onNodeWithText("a", useUnmergedTree = true).assertDoesNotExist()
            assertTrue(pixels(item("a")).let { map -> (10 until 38).any { y -> (0 until map.width).any { map.at(it, y) != map.at(0, 0) } } }, "the icon is drawn")
            show(tabs(icons = false).copy(iconPosition = position))
            onNodeWithText("a", useUnmergedTree = true).assertIsDisplayed()
        }
    }

    @Test
    fun theIconGoesAboveItsLabelOrBeforeIt() = tileScreenTest {
        suspend fun height(position: TabsTileSchema.IconPosition?) = show(tabs().copy(iconPosition = position)).let { itemPlace("a").height }

        assertEquals(72f, height(null))
        assertEquals(72f, height(TabsTileSchema.IconPosition.TOP))
        assertEquals(48f, height(TabsTileSchema.IconPosition.START))
    }

    @Test
    fun theRowTakesItsColorsInEveryKind() = tileScreenTest {
        kinds.forEach { kind ->
            assertSameColor(themeColor { surface }, looks(tabs(kind = kind)).at(2, 2), "$kind")
            assertEquals(redColor, looks(tabs(kind = kind).copy(containerColor = red)).at(2, 2), "$kind")
            show(tabs(kind = kind))
            val default = label("b").layoutInput.style.color
            assertSameColor(if (kind.first == TabsTileSchema.Type.PRIMARY) themeColor { primary } else themeColor { onSurface }, default, "$kind content")
            show(tabs(kind = kind).copy(contentColor = red))
            assertEquals(listOf(redColor, redColor), listOf("a", "b").map { label(it).layoutInput.style.color }, "$kind")
        }
    }

    @Test
    fun theSelectedTabAndTheOthersHaveTheirOwnColors() = tileScreenTest {
        suspend fun colors(selected: ColorSchema?, unselected: ColorSchema?): List<Color> {
            show(tabs().copy(contentColor = ColorSchema.Hex("#0000FF"), selectedContentColor = selected, unselectedContentColor = unselected))
            return listOf("a", "b").map { label(it).layoutInput.style.color }
        }

        assertEquals(listOf(redColor, Color.Green), colors(red, green))
        assertEquals(listOf(redColor, redColor), colors(red, null))
        assertEquals(listOf(blueColor, Color.Green), colors(null, green))
    }

    @Test
    fun theIndicatorIsTheGivenOneInEveryKind() = tileScreenTest {
        kinds.forEach { kind ->
            suspend fun size(indicator: TabIndicatorSchema) = checkNotNull(looks(tabs(kind = kind).copy(indicator = indicator)).boundsOf(redColor)).let { (left, top, right, bottom) -> right - left + 1 to bottom - top + 1 }
            val square = ShapeSchema.Rectangle

            assertEquals(3, size(TabIndicatorSchema(color = red, shape = square)).second, "$kind default height")
            val wide = size(TabIndicatorSchema(color = red, width = 60, height = 8, shape = square))
            assertEquals(8, wide.second, "$kind")
            if (kind.first == TabsTileSchema.Type.PRIMARY) assertEquals(60, wide.first, "$kind")
            else assertEquals(itemPlace("a").width.toInt(), wide.first, "$kind spans its tab")
        }
    }

    @Test
    fun theIndicatorOfAPrimaryRowHasItsShape() = tileScreenTest {
        suspend fun top(shape: ShapeSchema?): Int = looks(tabs().copy(indicator = TabIndicatorSchema(color = red, width = 60, height = 20, shape = shape))).let { map ->
            val (_, top, _, _) = checkNotNull(map.boundsOf(redColor))
            (0 until map.width).count { map.at(it, top) == redColor }
        }

        assertEquals(60, top(ShapeSchema.Rectangle))
        assertTrue(top(null) in 50..58, "${top(null)}")
        assertTrue(top(ShapeSchema.Circle) < top(null))
    }

    @Test
    fun theDividerIsTheGivenOneInEveryKind() = tileScreenTest {
        val color = themeColor { outlineVariant }
        kinds.forEach { kind ->
            suspend fun height(divider: TabDividerSchema?, of: Color) =
                looks(tabs(kind = kind).copy(divider = divider)).let { it.countInColumn(it.width - 1, of) }

            assertEquals(1, height(null, color), "$kind")
            assertEquals(1, height(TabDividerSchema(), color), "$kind")
            assertEquals(0, height(TabDividerSchema(visible = false), color), "$kind")
            assertEquals(4, height(TabDividerSchema(color = red, thickness = 4), redColor), "$kind")
        }
    }

    @Test
    fun edgePaddingAndMinTabWidthAreForAScrollableRow() = tileScreenTest {
        TabsTileSchema.Type.entries.forEach { type ->
            suspend fun first(scrollable: Boolean, padding: Int?, width: Int?): Rect {
                show(tabs(kind = type to scrollable).copy(edgePadding = padding, minTabWidth = width))
                return itemPlace("a")
            }

            assertEquals(52f to 90f, first(true, null, null).let { it.left to it.width }, "$type")
            assertEquals(20f to 150f, first(true, 20, 150).let { it.left to it.width }, "$type")
            assertEquals(0f to 200f, first(false, 20, 150).let { it.left to it.width }, "$type")
        }
    }

    @Test
    fun aScrollableRowBringsTheSelectedTabIntoView() = tileScreenTest {
        val many = List(12) { Destination("t$it") }
        show(tabs(many, "t0", kind = TabsTileSchema.Type.PRIMARY to true))
        assertTrue(itemPlace("t11").left > 400)

        update("selectedTabId" to "t11")
        assertTrue(itemPlace("t11").right <= 400, "${itemPlace("t11")}")
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        show(decodeTile("""{"type":"Tabs",$REQUIRED,"selectedTabId":"a","tabItems":[{"id":"a","label":"One"}],"tabType":"PRIMARY","scrollable":false}"""))
        node(item("a")).assertIsSelected().assertIsEnabled()
    }
}

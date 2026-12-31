package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import androidx.compose.foundation.layout.visible
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.type
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.IntSize
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.countInColumn
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
import kotlin.test.assertNotEquals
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
        forEachCase(kinds) { kind ->
            aTapSelectsAndTells(kindOf(kind))
        }

        aTapSelectsAndTells(kindOf(kinds.first(), TabsTileSchema.IconPosition.START))
    }

    @Test
    fun anEventOfTheTapDecidesTheSelection() = tileScreenTest {
        anEventOfTheTapDecidesTheSelection(tile)
    }

    @Test
    fun aDisabledTabDoesNothing() = tileScreenTest {
        case("an icon above the text") { aDisabledItemDoesNothing(tile) }

        case("an icon beside the text") { aDisabledItemDoesNothing(kindOf(kinds.first(), TabsTileSchema.IconPosition.START)) }
    }

    @Test
    fun aDisabledTabLooksLikeTheOthers() = tileScreenTest {
        val colored = given { tabs().copy(unselectedContentColor = green) }
        val enabled = given { looks(colored) }

        val disabled = whenever { looks(colored.copy(tabItems = persistentListOf(colored.tabItems[0], colored.tabItems[1].copy(enabled = false)))) }

        then { assertTrue(enabled.sameAs(disabled)) }
    }

    @Test
    fun theBadgeIsNothingADotOrATextWithAndWithoutAnIcon() = tileScreenTest {
        case("with an icon") { theBadgeIsNothingADotOrAText(tile) }

        case("without an icon") { theBadgeIsNothingADotOrAText(DestinationsTile({ items, selected, events -> tabs(items, selected, events, icons = false) }, EventTriggers::onTabItemClick, { "" })) }
    }

    @Test
    fun theSelectionFollowsTheNavigator() = tileScreenTest { theSelectionFollowsTheNavigator(tile) }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { tabs().copy(visibility = it) }
    }

    @Test
    fun anUnknownSelectionPutsTheIndicatorUnderTheFirstTabAndSelectsNone() = tileScreenTest {
        val (first, second, unknown) = whenever {
            listOf("a", "b", "gone").map { looks(tabs(selected = it).copy(indicator = TabIndicatorSchema(color = red))).boundsOf(redColor) }
        }

        then {
            assertEquals(first, unknown)
            assertNotEquals(first, second)
            onlySelected("gone")
        }
    }

    @Test
    fun withoutTabsItIsNotThere() = tileScreenTest {
        whenever { show(column("root", tabs(emptyList()))) }

        then { node().assertDoesNotExist() }
    }

    @Test
    fun aTabCanHaveOnlyALabelOrOnlyAnIcon() = tileScreenTest {
        forEachCase(listOf(null, TabsTileSchema.IconPosition.START)) { position ->
            given {
                show(tabs(listOf(Destination("a", label = null), Destination("b")), icons = true).copy(iconPosition = position))
                onNodeWithText("a", useUnmergedTree = true).assertDoesNotExist()
                assertTrue(pixels(item("a")).let { map -> (10 until 38).any { y -> (0 until map.width).any { map.at(it, y) != map.at(0, 0) } } }, "the icon is drawn")
            }

            whenever { show(tabs(icons = false).copy(iconPosition = position)) }

            then { onNodeWithText("a", useUnmergedTree = true).assertIsDisplayed() }
        }
    }

    @Test
    fun theIconGoesAboveItsLabelOrBeforeIt() = tileScreenTest {
        suspend fun TileScreen.height(position: TabsTileSchema.IconPosition?) = show(tabs().copy(iconPosition = position)).let { itemPlace("a").height }

        val results = whenever { listOf(height(null), height(TabsTileSchema.IconPosition.TOP), height(TabsTileSchema.IconPosition.START)) }

        then { assertEquals(listOf(72f, 72f, 48f), results) }
    }

    @Test
    fun theContainerIsTheSurfaceUnlessAnotherColorIsGiven() = tileScreenTest {
        forEachCase(kinds) { kind ->
            val (default, colored) = whenever { listOf(null, red).map { looks(tabs(kind = kind).copy(containerColor = it)).at(2, 2) } }

            then {
                assertSameColor(themeColor { surface }, default, "$kind")
                assertEquals(redColor, colored)
            }
        }
    }

    @Test
    fun theContentHasTheColorOfItsTypeUnlessAnotherIsGiven() = tileScreenTest {
        val defaults = given { mapOf(TabsTileSchema.Type.PRIMARY to themeColor { primary }, TabsTileSchema.Type.SECONDARY to themeColor { onSurface }) }

        forEachCase(kinds) { kind ->
            given {
                show(tabs(kind = kind))
                assertSameColor(defaults.getValue(kind.first), label("b").layoutInput.style.color, "$kind by default")
            }

            whenever { show(tabs(kind = kind).copy(contentColor = red)) }

            then { assertEquals(listOf(redColor, redColor), listOf("a", "b").map { label(it).layoutInput.style.color }, "$kind") }
        }
    }

    @Test
    fun theSelectedTabAndTheOthersHaveTheirOwnColors() = tileScreenTest {
        suspend fun TileScreen.colors(selected: ColorSchema?, unselected: ColorSchema?): List<Color> {
            show(tabs().copy(contentColor = ColorSchema.Hex("#0000FF"), selectedContentColor = selected, unselectedContentColor = unselected))
            return listOf("a", "b").map { label(it).layoutInput.style.color }
        }

        val results = whenever { listOf(colors(red, green), colors(red, null), colors(null, green)) }

        then { assertEquals(listOf(listOf(redColor, Color.Green), listOf(redColor, redColor), listOf(blueColor, Color.Green)), results) }
    }

    @Test
    fun theIndicatorIsThreeDpHighUnlessAnotherHeightIsGiven() = tileScreenTest {
        forEachCase(kinds) { kind ->
            val results = whenever {
                mapOf(
                    "$kind by default" to indicatorSize(kind, TabIndicatorSchema(color = red, shape = ShapeSchema.Rectangle)).height,
                    "$kind" to indicatorSize(kind, TabIndicatorSchema(color = red, height = 8, shape = ShapeSchema.Rectangle)).height
                )
            }

            then {
                assertEquals(
                    mapOf(
                        "$kind by default" to 3,
                        "$kind" to 8
                    ),
                    results
                )
            }
        }
    }

    @Test
    fun theIndicatorOfPrimaryTabsTakesAWidth() = tileScreenTest {
        forEachCase(kinds.filter { it.first == TabsTileSchema.Type.PRIMARY }) { kind ->
            val result = whenever { indicatorSize(kind, TabIndicatorSchema(color = red, width = 60, shape = ShapeSchema.Rectangle)).width }

            then { assertEquals(60, result, "$kind") }
        }
    }

    @Test
    fun theIndicatorOfSecondaryTabsSpansItsTabWhateverTheWidth() = tileScreenTest {
        forEachCase(kinds.filter { it.first == TabsTileSchema.Type.SECONDARY }) { kind ->
            val shown = whenever { indicatorSize(kind, TabIndicatorSchema(color = red, width = 60, shape = ShapeSchema.Rectangle)) }

            then { assertEquals(itemPlace("a").width.toInt(), shown.width, "$kind") }
        }
    }

    private suspend fun TileScreen.indicatorSize(kind: Pair<TabsTileSchema.Type, Boolean>, indicator: TabIndicatorSchema): IntSize {
        val (left, top, right, bottom) = checkNotNull(looks(tabs(kind = kind).copy(indicator = indicator)).boundsOf(redColor))
        return IntSize(right - left + 1, bottom - top + 1)
    }

    @Test
    fun theIndicatorOfAPrimaryRowHasItsShape() = tileScreenTest {
        suspend fun TileScreen.top(shape: ShapeSchema?): Int = looks(tabs().copy(indicator = TabIndicatorSchema(color = red, width = 60, height = 20, shape = shape))).let { map ->
            val (_, top, _, _) = checkNotNull(map.boundsOf(redColor))
            (0 until map.width).count { map.at(it, top) == redColor }
        }

        val (rectangle, default, circle) = whenever { listOf(ShapeSchema.Rectangle, null, ShapeSchema.Circle).map { top(it) } }

        then {
            assertEquals(60, rectangle)
            assertTrue(default in 50..58, "$default")
            assertTrue(circle < default, "$circle")
        }
    }

    @Test
    fun theDividerIsTheGivenOneInEveryKind() = tileScreenTest {
        val dividers = given {
            val default = themeColor { outlineVariant }
            listOf(
                Triple(null, default, 1),
                Triple(TabDividerSchema(), default, 1),
                Triple(TabDividerSchema(visible = false), default, 0),
                Triple(TabDividerSchema(color = red, thickness = 4), redColor, 4)
            )
        }

        forEachCase(kinds) { kind ->
            forEachCase(dividers) { (divider, color, height) ->
                val drawn = whenever { looks(tabs(kind = kind).copy(divider = divider)) }

                then { assertEquals(height, drawn.countInColumn(drawn.width - 1, color)) }
            }
        }
    }

    @Test
    fun edgePaddingAndMinTabWidthAreForAScrollableRow() = tileScreenTest {
        val table = given { listOf(Triple(true, null, 52f to 90f), Triple(true, 20 to 150, 20f to 150f), Triple(false, 20 to 150, 0f to 200f)) }

        forEachCase(TabsTileSchema.Type.entries) { type ->
            forEachCase(table) { (scrollable, sizes, expected) ->
                whenever { show(tabs(kind = type to scrollable).copy(edgePadding = sizes?.first, minTabWidth = sizes?.second)) }

                then { assertEquals(expected, itemPlace("a").let { it.left to it.width }) }
            }
        }
    }

    @Test
    fun aScrollableRowBringsTheSelectedTabIntoView() = tileScreenTest {
        val many = given { List(12) { Destination("t$it") } }

        given {
            show(tabs(many, "t0", kind = TabsTileSchema.Type.PRIMARY to true))
            assertTrue(itemPlace("t11").left > 400)
        }

        whenever { update("selectedTabId" to "t11") }

        then { assertTrue(itemPlace("t11").right <= 400, "${itemPlace("t11")}") }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        whenever {
            show(decodeTile("""{"type":"Tabs",$REQUIRED,"selectedTabId":"a","tabItems":[{"id":"a","label":"One"}],"tabType":"PRIMARY","scrollable":false}"""))
        }

        then { node(item("a")).assertIsSelected().assertIsEnabled() }
    }
}

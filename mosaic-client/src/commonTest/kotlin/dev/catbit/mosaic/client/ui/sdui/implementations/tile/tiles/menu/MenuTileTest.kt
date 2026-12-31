package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.menu

import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.MenuItemPart
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertReddish
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.menuItemColors
import dev.catbit.mosaic.client.test.support.menuItemIcon
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.events.menu.ToggleMenuEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.menu.MenuTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MenuTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private val entries = listOf("a" to "Apple", "b" to "Banana", "c" to "Cherry").map { (id, label) -> MenuTileSchema.MenuItem(id, label) }

    private val toggle = ToggleMenuEventSchema("toggle", EventTriggers.onClick(), null, TILE)

    private fun menu(
        expanded: Boolean = true,
        items: List<MenuTileSchema.MenuItem> = entries,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = MenuTileSchema(
        id = TILE,
        events = entries.map { listener("pick ${it.id}", EventTriggers.onMenuItemClick(it.id)) }.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        tiles = persistentListOf(checkbox("anchor", events = listOf(ToggleMenuEventSchema("open", EventTriggers.onCheckChanged(), null, TILE)))),
        items = items.toPersistentList(),
        expanded = expanded
    )

    private fun TileScreen.item(id: String) = node(itemTestTag(TILE, id))

    private fun TileScreen.isOpen() = onAllNodes(isPopup()).fetchSemanticsNodes().isNotEmpty()

    private fun TileScreen.isExpanded() = (harness.screen.find(TILE) as MenuTileSchema).expanded

    private suspend fun TileScreen.dropdownOf(tile: MenuTileSchema): PixelMap {
        show(tile)
        return onNode(isPopup()).captureToImage().toPixelMap()
    }

    private suspend fun TileScreen.itemOf(tile: MenuTileSchema, id: String = "b"): PixelMap {
        show(tile)
        return pixels(itemTestTag(TILE, id))
    }

    private fun TileScreen.tapOutside() {
        tapOutsidePopup(Offset(700f, 600f))
        waitForIdle()
    }

    @Test
    fun theAnchorOpensItWithEveryItem() = tileScreenTest {
        given {
            show(menu(expanded = false))
            assertFalse(isOpen())
        }

        whenever {
            node("anchor").performTouchInput { click() }
            waitForIdle()
        }

        then {
            assertTrue(isOpen())
            assertTrue(isExpanded())
            entries.forEach { onNodeWithText(it.label, useUnmergedTree = true).assertExists() }
        }
    }

    @Test
    fun pickingAnItemTellsWhichWithoutClosingIt() = tileScreenTest {
        given {
            show(menu(expanded = false))
            node("anchor").performTouchInput { click() }
            waitForIdle()
        }

        whenever {
            entries.forEach { entry ->
                item(entry.id).performTouchInput { click() }
                waitForIdle()
            }
        }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("pick a" to null, "pick b" to null, "pick c" to null), harness.received)
            assertTrue(isOpen(), "picking an item does not close it")
        }
    }

    @Test
    fun anItemCanCloseItWithToggleMenu() = tileScreenTest {
        val close = given { ToggleMenuEventSchema("close", EventTriggers.onMenuItemClick("b"), null, TILE) }

        given {
            show(menu().copy(events = persistentListOf(close)))
            item("a").performTouchInput { click() }
            waitForIdle()
            assertTrue(isOpen())
        }

        whenever {
            item("b").performTouchInput { click() }
            waitForIdle()
        }

        then {
            assertFalse(isOpen())
            assertFalse(isExpanded())
        }
    }

    @Test
    fun aTapOutsideClosesItSilently() = tileScreenTest {
        given { show(menu()) }

        whenever { tapOutside() }

        then {
            assertFalse(isOpen())
            assertFalse(isExpanded())
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun itOpensAgainAfterATapOutside() = tileScreenTest {
        given {
            show(menu())
            tapOutside()
        }

        whenever { run(toggle) }

        then { assertTrue(isOpen()) }
    }

    @Test
    fun aTapOutsideClosesItAgain() = tileScreenTest {
        given {
            show(menu())
            tapOutside()
            run(toggle)
        }

        whenever { tapOutside() }

        then { assertFalse(isOpen()) }
    }

    @Test
    fun aSecondTapOutsideWhileItClosesDoesNotOpenItAgain() = tileScreenTest {
        given {
            show(menu())
            mainClock.autoAdvance = false
            tapOutside()
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeByFrame()
            assertTrue(isOpen(), "still fading out")
        }

        whenever {
            tapOutside()
            mainClock.autoAdvance = true
            waitForIdle()
        }

        then {
            assertFalse(isExpanded())
            assertFalse(isOpen())
        }
    }

    @Test
    fun goingBackClosesIt() = tileScreenTest {
        given { show(menu()) }

        whenever { goBack() }

        then {
            assertFalse(isOpen())
            assertFalse(isExpanded())
        }
    }

    @Test
    fun withTheTapOutsideTurnedOffOnlyGoingBackClosesIt() = tileScreenTest {
        given {
            show(menu().copy(dismissOnClickOutside = false))
            tapOutside()
            assertTrue(isOpen(), "after a tap outside")
        }

        whenever { goBack() }

        then { assertFalse(isOpen(), "after going back") }
    }

    @Test
    fun withGoingBackTurnedOffOnlyATapOutsideClosesIt() = tileScreenTest {
        given {
            show(menu().copy(dismissOnBackPress = false))
            goBack()
            assertTrue(isOpen(), "after going back")
        }

        whenever { tapOutside() }

        then { assertFalse(isOpen(), "after a tap outside") }
    }

    @Test
    fun theServerOpensAndClosesItByItsExpandedField() = tileScreenTest {
        given {
            show(menu(expanded = false))
            update("expanded" to true)
            assertTrue(isOpen())
        }

        whenever { update("expanded" to false) }

        then {
            assertFalse(isOpen())
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun aDisabledItemFiresNothingAndTheOthersStillDo() = tileScreenTest {
        given { show(menu(items = listOf(entries[0].copy(enabled = true), entries[1].copy(enabled = false), entries[2]))) }

        given {
            item("b").assertIsNotEnabled()
            listOf("a", "c").forEach { item(it).assertIsEnabled() }
        }

        whenever {
            listOf("b", "a", "c").forEach {
                item(it).performTouchInput { click() }
                waitForIdle()
            }
        }

        then { assertEquals(listOf("pick a", "pick c"), harness.ran) }
    }

    @Test
    fun updateTilesChangesItsItemsAndItsAnchor() = tileScreenTest {
        given { show(menu()) }

        whenever {
            update("items" to listOf(mapOf("id" to "z", "label" to "Zucchini")))
            update("checked" to true, id = "anchor")
        }

        then {
            item("z").assertExists()
            item("a").assertDoesNotExist()
            node("anchor").assertIsOn()
        }
    }

    @Test
    fun theOffsetMovesItFromItsAnchor() = tileScreenTest {
        suspend fun TileScreen.place(x: Int?, y: Int?): Offset {
            show(menu().copy(offsetX = x, offsetY = y))
            return item("a").fetchSemanticsNode().positionOnScreen
        }

        val plain = whenever { place(null, null) }

        then {
            assertEquals(Offset(plain.x + 24, plain.y), place(24, null))
            assertEquals(Offset(plain.x, plain.y + 100), place(null, 100))
        }
    }

    @Test
    fun itHasItsOwnColorShapeAndBorder() = tileScreenTest {
        suspend fun TileScreen.corner(shape: ShapeSchema?): Int {
            val pixels = dropdownOf(menu().copy(containerColor = red, shape = shape, shadowElevation = ElevationSchema.Dp(0)))
            val (left, top) = assertNotNull(pixels.boundsOf(redColor))
            return (left until pixels.width).first { pixels.at(it, top) == redColor } - left
        }

        case("the color") {
            val drawn = whenever { itemOf(menu()) }

            then { assertEquals(themeColor { surfaceContainer }, drawn.at(drawn.width - 4, drawn.height / 2)) }
        }

        case("the shape") {
            val (square, large, default, extraLarge) = whenever {
                listOf(ShapeSchema.Rectangle, ShapeSchema.Theme(ShapeSchema.Theme.Shape.LARGE), null, ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE)).map { corner(it) }
            }

            then {
                assertEquals(0, square)
                assertTrue(large > 0)
                assertEquals(large, default, "the large theme shape is the default")
                assertTrue(extraLarge > large)
            }
        }

        case("the border") {
            val (without, bordered) = whenever {
                listOf(null, BorderStrokeSchema(ColorSchema.Hex("#0000FF"), 3)).map { dropdownOf(menu().copy(border = it)) }
            }

            then {
                assertNull(without.boundsOf(blueColor))
                assertNotNull(bordered.boundsOf(blueColor))
            }
        }
    }

    @Test
    fun theTonalElevationTintsASurfaceColoredMenu() = tileScreenTest {
        val surface = given { menu().copy(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)) }

        val (flat, omitted, raised) = whenever {
            listOf(0, null, 12).map { dp -> itemOf(surface.copy(tonalElevation = dp?.let { ElevationSchema.Dp(it) })).let { it.at(it.width - 4, it.height / 2) } }
        }

        then {
            assertEquals(themeColor { this.surface }, flat)
            assertEquals(flat, omitted)
            assertNotEquals(flat, raised)
        }
    }

    @Test
    fun aLongMenuStopsAt400DpAndScrolls() = tileScreenTest {
        given {
            show(menu(items = List(20) { MenuTileSchema.MenuItem("i$it", "Item $it") }))
            assertTrue(onNode(hasScrollAction()).fetchSemanticsNode().size.height <= 400)
        }

        whenever { item("i19").performScrollTo() }

        then { item("i19").assertIsDisplayed() }
    }

    @Test
    fun theIconsAreAroundTheLabel() = tileScreenTest {
        suspend fun TileScreen.starOf(leading: IconSchema?, trailing: IconSchema?): List<Int>? =
            itemOf(menu(items = listOf(MenuTileSchema.MenuItem("b", "Banana", leading, trailing)))).boundsOf(redColor)

        fun TileScreen.label() = onNodeWithText("Banana", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.translate(-item("b").fetchSemanticsNode().boundsInRoot.topLeft)

        val results = whenever {
            listOf(
                starOf(null, null),
                assertNotNull(starOf(IconSchema("star", red), null))[2] < label().left,
                assertNotNull(starOf(null, IconSchema("star", red)))[0] > label().right
            )
        }

        then { assertEquals(listOf(null, true, true), results) }
    }

    @Test
    fun eachItemColorPaintsOnlyItsPartInItsState() = tileScreenTest {
        val whileEnabled = given { setOf(true) }

        val whileDisabled = given { setOf(false) }

        val reds = given {
            listOf(
                RedColor("textColor", MenuItemColorsSchema(textColor = red), setOf(MenuItemPart.LABEL), whileEnabled),
                RedColor("leadingIconColor", MenuItemColorsSchema(leadingIconColor = red), setOf(MenuItemPart.LEADING), whileEnabled),
                RedColor("trailingIconColor", MenuItemColorsSchema(trailingIconColor = red), setOf(MenuItemPart.TRAILING), whileEnabled),
                RedColor("disabledTextColor", MenuItemColorsSchema(disabledTextColor = red), setOf(MenuItemPart.LABEL), whileDisabled),
                RedColor("disabledLeadingIconColor", MenuItemColorsSchema(disabledLeadingIconColor = red), setOf(MenuItemPart.LEADING), whileDisabled),
                RedColor("disabledTrailingIconColor", MenuItemColorsSchema(disabledTrailingIconColor = red), setOf(MenuItemPart.TRAILING), whileDisabled)
            )
        }

        eachColorPaintsOnlyItsPart(listOf(true, false), reds, { menuItemColors(itemTestTag(TILE, "b"), "HHH") }, assertPainted = ::assertReddish) { enabled, colors ->
            menu(items = listOf(MenuTileSchema.MenuItem("b", "HHH", menuItemIcon, menuItemIcon, enabled))).copy(colors = colors)
        }
    }

    @Test
    fun theContentPaddingIsTheSpaceAroundTheContentOfEachItem() = tileScreenTest {
        fun TileScreen.start(id: String, label: String) =
            onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left - item(id).fetchSemanticsNode().boundsInRoot.left

        val default = given { itemOf(menu()).height }

        given { assertEquals(12f, start("b", "Banana")) }

        val padded = whenever { itemOf(menu().copy(contentPadding = PaddingSchema(top = 24, end = 12, bottom = 24, start = 40))).height }

        then {
            assertEquals(listOf(40f, 40f), listOf(start("a", "Apple"), start("b", "Banana")))
            assertTrue(padded > default, "$default $padded")
        }
    }

    @Test
    fun hidingTheAnchorDoesNotHideAnOpenMenuButRemovingItDoes() = tileScreenTest {
        given {
            show(menu(visibility = TileSchema.Visibility.INVISIBLE))
            assertTrue(isOpen())
        }

        whenever { show(menu(visibility = TileSchema.Visibility.GONE)) }

        then { assertFalse(isOpen()) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAMenuWithTheDefaultLooks() = tileScreenTest {
        val decoded = given {
            MosaicSerializer().decodeFromString(
                PolymorphicSerializer(TileSchema::class),
                """{"type":"Menu","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","tiles":[],
                   "items":[{"id":"a","label":"Apple"},{"id":"b","label":"Banana"},{"id":"c","label":"Cherry"}],"expanded":true}"""
            ) as MenuTileSchema
        }

        given { assertTrue(dropdownOf(decoded).sameAs(dropdownOf(menu().copy(events = null, tiles = persistentListOf())))) }

        whenever { tapOutside() }

        then { assertFalse(isOpen()) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { menu(expanded = false, visibility = it) }
    }
}

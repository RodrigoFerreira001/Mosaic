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
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertReddish
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkbox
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
    fun theAnchorOpensItAndPickingAnItemTellsWhichWithoutClosingIt() = tileScreenTest {
        show(menu(expanded = false))
        assertFalse(isOpen())

        node("anchor").performTouchInput { click() }
        waitForIdle()
        assertTrue(isOpen())
        assertTrue(isExpanded())
        entries.forEach { onNodeWithText(it.label, useUnmergedTree = true).assertExists() }

        entries.forEach { entry ->
            item(entry.id).performTouchInput { click() }
            waitForIdle()
        }
        assertEquals<List<Pair<String, Any?>>>(listOf("pick a" to null, "pick b" to null, "pick c" to null), harness.received)
        assertTrue(isOpen(), "picking an item does not close it")
    }

    @Test
    fun anItemCanCloseItWithToggleMenu() = tileScreenTest {
        val close = ToggleMenuEventSchema("close", EventTriggers.onMenuItemClick("b"), null, TILE)
        show(menu().copy(events = persistentListOf(close)))

        item("a").performTouchInput { click() }
        waitForIdle()
        assertTrue(isOpen())
        item("b").performTouchInput { click() }
        waitForIdle()

        assertFalse(isOpen())
        assertFalse(isExpanded())
    }

    @Test
    fun aTapOutsideClosesItAndItOpensAgain() = tileScreenTest {
        show(menu())

        tapOutside()
        assertFalse(isOpen())
        assertFalse(isExpanded())
        assertEquals(emptyList(), harness.ran)

        run(toggle)
        assertTrue(isOpen())
        tapOutside()
        assertFalse(isOpen())
    }

    @Test
    fun aSecondTapOutsideWhileItClosesDoesNotOpenItAgain() = tileScreenTest {
        show(menu())
        mainClock.autoAdvance = false

        tapOutside()
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        assertTrue(isOpen(), "still fading out")
        tapOutside()
        mainClock.autoAdvance = true
        waitForIdle()

        assertFalse(isExpanded())
        assertFalse(isOpen())
    }

    @Test
    fun goingBackClosesIt() = tileScreenTest {
        show(menu())

        goBack()

        assertFalse(isOpen())
        assertFalse(isExpanded())
    }

    @Test
    fun eachWayOutCanBeTurnedOff() = tileScreenTest {
        show(menu().copy(dismissOnClickOutside = false))
        tapOutside()
        assertTrue(isOpen(), "a tap outside")
        goBack()
        assertFalse(isOpen(), "back still closes it")

        show(menu().copy(dismissOnBackPress = false))
        goBack()
        assertTrue(isOpen(), "back")
        tapOutside()
        assertFalse(isOpen(), "a tap outside still closes it")
    }

    @Test
    fun theServerOpensAndClosesItByItsExpandedField() = tileScreenTest {
        show(menu(expanded = false))

        update("expanded" to true)
        assertTrue(isOpen())
        update("expanded" to false)
        assertFalse(isOpen())
        assertEquals(emptyList(), harness.ran)
    }

    @Test
    fun aDisabledItemFiresNothingAndTheOthersStillDo() = tileScreenTest {
        show(menu(items = listOf(entries[0].copy(enabled = true), entries[1].copy(enabled = false), entries[2])))

        item("b").assertIsNotEnabled().performTouchInput { click() }
        waitForIdle()
        assertEquals(emptyList(), harness.ran)

        listOf("a", "c").forEach { id ->
            item(id).assertIsEnabled().performTouchInput { click() }
            waitForIdle()
        }
        assertEquals(listOf("pick a", "pick c"), harness.ran)
    }

    @Test
    fun updateTilesChangesItsItemsAndItsAnchor() = tileScreenTest {
        show(menu())

        update("items" to listOf(mapOf("id" to "z", "label" to "Zucchini")))
        update("checked" to true, id = "anchor")

        item("z").assertExists()
        item("a").assertDoesNotExist()
        node("anchor").assertIsOn()
    }

    @Test
    fun theOffsetMovesItFromItsAnchor() = tileScreenTest {
        suspend fun place(x: Int?, y: Int?): Offset {
            show(menu().copy(offsetX = x, offsetY = y))
            return item("a").fetchSemanticsNode().positionOnScreen
        }

        val plain = place(null, null)
        assertEquals(Offset(plain.x + 24, plain.y), place(24, null))
        assertEquals(Offset(plain.x, plain.y + 100), place(null, 100))
    }

    @Test
    fun itHasItsOwnColorShapeAndBorder() = tileScreenTest {
        assertEquals(themeColor { surfaceContainer }, itemOf(menu()).let { it.at(it.width - 4, it.height / 2) })

        suspend fun corner(shape: ShapeSchema?): Int {
            val pixels = dropdownOf(menu().copy(containerColor = red, shape = shape, shadowElevation = ElevationSchema.Dp(0)))
            val (left, top) = assertNotNull(pixels.boundsOf(redColor))
            return (left until pixels.width).first { pixels.at(it, top) == redColor } - left
        }
        assertEquals(0, corner(ShapeSchema.Rectangle))
        val large = corner(ShapeSchema.Theme(ShapeSchema.Theme.Shape.LARGE))
        assertTrue(large > 0)
        assertEquals(large, corner(null), "the large theme shape is the default")
        assertTrue(corner(ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE)) > large)

        assertNull(dropdownOf(menu()).boundsOf(blueColor))
        assertNotNull(dropdownOf(menu().copy(border = BorderStrokeSchema(ColorSchema.Hex("#0000FF"), 3))).boundsOf(blueColor))
    }

    @Test
    fun theTonalElevationTintsASurfaceColoredMenu() = tileScreenTest {
        val surface = menu().copy(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE))
        suspend fun color(dp: Int?) = itemOf(surface.copy(tonalElevation = dp?.let { ElevationSchema.Dp(it) })).let { it.at(it.width - 4, it.height / 2) }

        assertEquals(themeColor { this.surface }, color(0))
        assertEquals(color(0), color(null))
        assertNotEquals(color(0), color(12))
    }

    @Test
    fun aLongMenuStopsAt400DpAndScrolls() = tileScreenTest {
        show(menu(items = List(20) { MenuTileSchema.MenuItem("i$it", "Item $it") }))

        assertTrue(onNode(hasScrollAction()).fetchSemanticsNode().size.height <= 400)
        item("i19").performScrollTo().assertIsDisplayed().performTouchInput { click() }
    }

    @Test
    fun theIconsAreAroundTheLabel() = tileScreenTest {
        suspend fun starOf(leading: IconSchema?, trailing: IconSchema?): List<Int>? =
            itemOf(menu(items = listOf(MenuTileSchema.MenuItem("b", "Banana", leading, trailing)))).boundsOf(redColor)
        fun label() = onNodeWithText("Banana", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.translate(-item("b").fetchSemanticsNode().boundsInRoot.topLeft)

        assertNull(starOf(null, null))
        assertTrue(assertNotNull(starOf(IconSchema("star", red), null))[2] < label().left)
        assertTrue(assertNotNull(starOf(null, IconSchema("star", red)))[0] > label().right)
    }

    @Test
    fun eachItemColorPaintsOnlyItsPartInItsState() = tileScreenTest {
        val reds = listOf(
            Triple(MenuItemPart.LABEL, true, MenuItemColorsSchema(textColor = red)),
            Triple(MenuItemPart.LEADING, true, MenuItemColorsSchema(leadingIconColor = red)),
            Triple(MenuItemPart.TRAILING, true, MenuItemColorsSchema(trailingIconColor = red)),
            Triple(MenuItemPart.LABEL, false, MenuItemColorsSchema(disabledTextColor = red)),
            Triple(MenuItemPart.LEADING, false, MenuItemColorsSchema(disabledLeadingIconColor = red)),
            Triple(MenuItemPart.TRAILING, false, MenuItemColorsSchema(disabledTrailingIconColor = red))
        )
        listOf(true, false).forEach { enabled ->
            suspend fun parts(colors: MenuItemColorsSchema?): Map<MenuItemPart, Color> {
                show(menu(items = listOf(MenuTileSchema.MenuItem("b", "HHH", menuItemIcon, menuItemIcon, enabled))).copy(colors = colors))
                return menuItemColors(itemTestTag(TILE, "b"), "HHH")
            }

            val default = parts(null)
            reds.forEach { (painted, whenEnabled, colors) ->
                parts(colors).forEach { (part, color) ->
                    val name = "color of $painted, enabled $whenEnabled, on $part of an item enabled $enabled"
                    if (part == painted && enabled == whenEnabled) assertReddish(color, name) else assertSameColor(default.getValue(part), color, name)
                }
            }
        }
    }

    @Test
    fun theContentPaddingIsTheSpaceAroundTheContentOfEachItem() = tileScreenTest {
        fun start(id: String, label: String) =
            onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left - item(id).fetchSemanticsNode().boundsInRoot.left

        val default = itemOf(menu()).height
        assertEquals(12f, start("b", "Banana"))
        val padded = itemOf(menu().copy(contentPadding = PaddingSchema(top = 24, end = 12, bottom = 24, start = 40))).height
        assertEquals(listOf(40f, 40f), listOf(start("a", "Apple"), start("b", "Banana")))
        assertTrue(padded > default, "$default $padded")
    }

    @Test
    fun hidingTheAnchorDoesNotHideAnOpenMenuButRemovingItDoes() = tileScreenTest {
        show(menu(visibility = TileSchema.Visibility.INVISIBLE))
        assertTrue(isOpen())

        show(menu(visibility = TileSchema.Visibility.GONE))
        assertFalse(isOpen())
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAMenuWithTheDefaultLooks() = tileScreenTest {
        val decoded = MosaicSerializer().decodeFromString(
            PolymorphicSerializer(TileSchema::class),
            """{"type":"Menu","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","tiles":[],
               "items":[{"id":"a","label":"Apple"},{"id":"b","label":"Banana"},{"id":"c","label":"Cherry"}],"expanded":true}"""
        ) as MenuTileSchema

        assertTrue(dropdownOf(decoded).sameAs(dropdownOf(menu().copy(events = null, tiles = persistentListOf()))))
        tapOutside()
        assertFalse(isOpen())
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { menu(expanded = false, visibility = it) } }
}

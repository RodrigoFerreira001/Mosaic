package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertReddish
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.drawnOver
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DropdownListTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DropdownListTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private val options = listOf("a" to "Apple", "b" to "Banana", "c" to "Cherry").map { (id, label) -> DropdownListTileSchema.SelectOption(id, label) }

    private val listeners = listOf(listener("open", EventTriggers.onDropdownListOpen()), listener("close", EventTriggers.onDropdownListClose())) +
        options.map { listener("pick ${it.id}", EventTriggers.onDropdownListItemSelected(it.id)) }

    private fun dropdown(
        expanded: Boolean = false,
        selected: String = "a",
        kind: DropdownListTileSchema.Kind = DropdownListTileSchema.Kind.OUTLINED,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = DropdownListTileSchema(
        id = TILE,
        events = listeners.toPersistentList(),
        style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(280), SizeSchema.Behavior.Vertical.Wrap)),
        searchableTerms = null,
        visibility = visibility,
        expanded = expanded,
        options = options.toPersistentList(),
        selectedOptionId = selected,
        enabled = true,
        kind = kind,
        supportingText = null,
        state = DropdownListTileSchema.State.NORMAL
    )

    private fun TileScreen.item(id: String) = node(itemTestTag(TILE, id))

    private fun TileScreen.isOpen() = onAllNodes(hasTestTag(itemTestTag(TILE, "b")), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun TileScreen.tapField() {
        node().performTouchInput { click() }
        waitForIdle()
    }

    private fun TileScreen.menu(): PixelMap = onNode(isPopup()).captureToImage().toPixelMap()

    private suspend fun TileScreen.menuOf(tile: DropdownListTileSchema): PixelMap {
        show(tile)
        return menu()
    }

    private suspend fun TileScreen.itemOf(tile: DropdownListTileSchema, id: String = "b"): PixelMap {
        show(tile)
        return pixels(itemTestTag(TILE, id))
    }

    @Test
    fun theFieldShowsTheLabelOfTheSelectedOption() = tileScreenTest {
        DropdownListTileSchema.Kind.entries.forEach { kind ->
            show(dropdown(selected = "b", kind = kind))
            assertEquals("Banana", fieldValue())
            show(dropdown(selected = "nope", kind = kind))
            assertEquals("", fieldValue(), "$kind")
        }
    }

    @Test
    fun openingAndPickingKeepsTheChoiceAndTellsEachStep() = tileScreenTest {
        DropdownListTileSchema.Kind.entries.forEach { kind ->
            show(dropdown(kind = kind))
            assertFalse(isOpen())
            tapField()
            assertTrue(isOpen(), "$kind")
            options.forEach { item(it.id).assertExists() }
            val read = valuesReadBy("pick b")
            val readAtTheEnd = valuesReadBy("close")

            item("b").performTouchInput { click() }
            waitForIdle()

            assertFalse(isOpen())
            assertEquals("Banana", fieldValue())
            assertEquals<List<Pair<String, Any?>>>(listOf("open" to null, "pick b" to null, "close" to null), harness.received, "$kind")
            assertEquals<List<Any?>>(listOf("b"), read, "its events already read the new choice")
            assertEquals<List<Any?>>(listOf("b"), readAtTheEnd)
        }
    }

    @Test
    fun aTapOutsideClosesItAndKeepsTheChoice() = tileScreenTest {
        show(dropdown())
        tapField()

        tapOutsidePopup(Offset(300f, 500f))
        waitForIdle()

        assertFalse(isOpen())
        assertEquals(listOf("open", "close"), harness.ran)
        assertEquals("Apple", fieldValue())
        tapField()
        assertTrue(isOpen(), "it opens again")
    }

    @Test
    fun aTapOnTheFieldWhileItIsOpenClosesItOnce() = tileScreenTest {
        show(dropdown())
        tapField()
        tapField()

        assertFalse(isOpen())
        assertEquals(listOf("open", "close"), harness.ran)
    }

    @Test
    fun aDisabledOneDoesNotOpen() = tileScreenTest {
        show(dropdown().copy(enabled = false))
        node().assertIsNotEnabled()
        tapField()

        assertFalse(isOpen())
        assertEquals(emptyList(), harness.ran)
    }

    @Test
    fun theServerCanOpenItAndChooseWithoutFiringAnything() = tileScreenTest {
        show(dropdown())

        update("expanded" to true)
        assertTrue(isOpen())
        update("expanded" to false, "selectedOptionId" to "c")

        assertFalse(isOpen())
        assertEquals("Cherry", fieldValue())
        assertEquals(emptyList(), harness.ran - "update")
    }

    @Test
    fun theFieldTextsShowOnlyWhenSetAndOnlyTheErrorStateIsAnError() = tileScreenTest {
        DropdownListTileSchema.Kind.entries.forEach { kind ->
            show(dropdown(kind = kind, selected = ""))
            listOf("Fruit", "Pick one", "Help").forEach { assertFalse(shows(it), "$kind $it") }
            assertFalse(isInError())

            show(dropdown(kind = kind).copy(label = "Fruit", supportingText = "Help", state = DropdownListTileSchema.State.ERROR))
            assertTrue(shows("Fruit") && shows("Help"), "$kind")
            assertTrue(isInError())
            show(dropdown(kind = kind, selected = "").copy(placeholder = "Pick one"))
            assertTrue(shows("Pick one"), "$kind")
        }
    }

    @Test
    fun theShapeAndTheColorsOfTheFieldAreItsOwn() = tileScreenTest {
        DropdownListTileSchema.Kind.entries.forEach { kind ->
            theFieldTakesItsShapeAndColors(listOf(FieldState.UNFOCUSED, FieldState.DISABLED, FieldState.ERROR)) { state, shape, colors ->
                dropdown(kind = kind).copy(
                    enabled = state.enabled, state = if (state.error) DropdownListTileSchema.State.ERROR else DropdownListTileSchema.State.NORMAL,
                    shape = shape, colors = colors
                )
            }
        }
    }

    @Test
    fun theMenuHasItsOwnColorShapeAndBorder() = tileScreenTest {
        val plain = dropdown(expanded = true)
        assertEquals(themeColor { surfaceContainer }, itemOf(plain).let { it.at(it.width - 4, it.height / 2) })

        val rectangle = menuOf(plain.copy(menuContainerColor = red, menuShape = ShapeSchema.Rectangle))
        val rounded = menuOf(plain.copy(menuContainerColor = red, menuShape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE)))
        val (left, top) = assertNotNull(rectangle.boundsOf(redColor))
        assertEquals(redColor, rectangle.at(left, top))
        val (roundedLeft, roundedTop) = assertNotNull(rounded.boundsOf(redColor))
        assertNotEquals(redColor, rounded.at(roundedLeft, roundedTop))

        assertNull(menuOf(plain).boundsOf(blueColor))
        assertNotNull(menuOf(plain.copy(menuBorder = BorderStrokeSchema(ColorSchema.Hex("#0000FF"), 3))).boundsOf(blueColor))
    }

    @Test
    fun theTonalElevationTintsASurfaceColoredMenu() = tileScreenTest {
        val surface = dropdown(expanded = true).copy(menuContainerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE))
        suspend fun color(dp: Int) = itemOf(surface.copy(menuTonalElevation = ElevationSchema.Dp(dp))).let { it.at(it.width - 4, it.height / 2) }

        assertEquals(themeColor { this.surface }, color(0))
        assertNotEquals(color(0), color(12))
    }

    @Test
    fun theMenuIsAsWideAsTheFieldUnlessToldNotTo() = tileScreenTest {
        suspend fun width(match: Boolean?): Int {
            show(dropdown(expanded = true).copy(menuMatchAnchorWidth = match))
            return item("b").fetchSemanticsNode().size.width
        }

        assertEquals(280, width(null))
        assertEquals(280, width(true))
        assertTrue(width(false) < 200)
    }

    @Test
    fun theOptionIconsAreAroundItsLabel() = tileScreenTest {
        suspend fun starOf(leading: IconSchema?, trailing: IconSchema?): List<Int>? =
            itemOf(dropdown(expanded = true).copy(options = persistentListOf(DropdownListTileSchema.SelectOption("b", "Banana", leading, trailing)))).boundsOf(redColor)

        assertNull(starOf(null, null))
        assertTrue(assertNotNull(starOf(IconSchema("star", red), null))[2] < 48)
        assertTrue(assertNotNull(starOf(null, IconSchema("star", red)))[0] > 280 - 48)
    }

    @Test
    fun eachItemColorPaintsOnlyItsPart() = tileScreenTest {
        val open = dropdown(expanded = true).copy(
            options = persistentListOf(DropdownListTileSchema.SelectOption("b", "HHH", IconSchema("stop"), IconSchema("stop")))
        )
        suspend fun parts(colors: MenuItemColorsSchema?): List<Color> = itemOf(open.copy(itemColors = colors)).let { pixels ->
            val background = pixels.at(pixels.width - 4, pixels.height / 2)
            val label = onNodeWithText("HHH", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.translate(-item("b").fetchSemanticsNode().boundsInRoot.topLeft)
            val lines = label.top.toInt() until label.bottom.toInt()
            listOf(label.left.toInt() until label.right.toInt(), 0 until label.left.toInt(), pixels.width - 48 until pixels.width - 4)
                .map { pixels.drawnOver(background, it, lines) }
        }

        val default = parts(null)
        listOf(
            MenuItemColorsSchema(textColor = red), MenuItemColorsSchema(leadingIconColor = red), MenuItemColorsSchema(trailingIconColor = red)
        ).forEachIndexed { painted, colors ->
            parts(colors).forEachIndexed { part, color ->
                if (part == painted) assertReddish(color, "color $painted") else assertSameColor(default[part], color, "color $painted, part $part")
            }
        }
        parts(MenuItemColorsSchema(disabledTextColor = red, disabledLeadingIconColor = red, disabledTrailingIconColor = red)).forEachIndexed { part, color ->
            assertSameColor(default[part], color, "an option is never disabled, part $part")
        }
    }

    @Test
    fun theItemPaddingIsTheSpaceAroundItsContent() = tileScreenTest {
        fun start() = onNodeWithText("Banana", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left - item("b").fetchSemanticsNode().boundsInRoot.left

        val default = itemOf(dropdown(expanded = true)).height
        assertEquals(12f, start())
        val padded = itemOf(dropdown(expanded = true).copy(itemContentPadding = PaddingSchema(top = 24, end = 12, bottom = 24, start = 40))).height
        assertEquals(40f, start())
        assertTrue(padded > default, "$default $padded")
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAClosedListWithTheDefaultLooks() = tileScreenTest {
        val decoded = looks(
            plainPayload(
                "DropdownList",
                """"expanded":false,"options":[{"id":"a","label":"Apple"}],"selectedOptionId":"a","enabled":true,"kind":"OUTLINED","supportingText":null,"state":"NORMAL""""
            )
        )

        assertFalse(isOpen())
        assertTrue(looks(dropdown().copy(style = wrapStyle, label = null, placeholder = null, shape = null, colors = null)).sameAs(decoded))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { dropdown(visibility = it) } }
}

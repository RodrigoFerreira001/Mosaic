package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.blueColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.dropdown_list.DropdownListTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.redColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.themeColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DropdownListTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DropdownListTileRendererTest {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val editable = SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)

    private fun dropdown(
        expanded: Boolean = true,
        options: List<DropdownListTileSchema.SelectOption> = listOf(
            DropdownListTileSchema.SelectOption("a", "A"),
            DropdownListTileSchema.SelectOption("b", "B")
        ),
        events: List<EventSchema>? = null,
        label: String? = null,
        placeholder: String? = null,
        colors: TextFieldColorsSchema? = null,
        shape: ShapeSchema? = null,
        menuShape: ShapeSchema? = null,
        menuContainerColor: ColorSchema? = null,
        menuTonalElevation: ElevationSchema? = null,
        menuBorder: BorderStrokeSchema? = null,
        menuMatchAnchorWidth: Boolean? = null,
        itemColors: MenuItemColorsSchema? = null,
        itemContentPadding: PaddingSchema? = null
    ) = DropdownListTileSchema(
        id = "dropdown",
        events = events?.let { persistentListOf(*it.toTypedArray()) },
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        expanded = expanded,
        options = persistentListOf(*options.toTypedArray()),
        selectedOptionId = "a",
        enabled = true,
        kind = DropdownListTileSchema.Kind.OUTLINED,
        supportingText = null,
        state = DropdownListTileSchema.State.NORMAL,
        label = label,
        placeholder = placeholder,
        shape = shape,
        colors = colors,
        menuShape = menuShape,
        menuContainerColor = menuContainerColor,
        menuTonalElevation = menuTonalElevation,
        menuBorder = menuBorder,
        menuMatchAnchorWidth = menuMatchAnchorWidth,
        itemColors = itemColors,
        itemContentPadding = itemContentPadding
    )

    private fun ComposeUiTest.itemB() = onNode(hasText("B"))

    private fun <T> withMenu(tile: DropdownListTileSchema, block: ComposeUiTest.() -> T): T {
        var result: T? = null
        runComposeUiTest {
            renderTile(DropdownListTileRenderer, tile)
            result = block()
        }
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    private fun itemPixels(tile: DropdownListTileSchema): PixelMap = withMenu(tile) { itemB().captureToImage().toPixelMap() }

    private fun popupPixels(tile: DropdownListTileSchema): PixelMap = withMenu(tile) {
        onAllNodes(isRoot()).let { it[it.fetchSemanticsNodes().lastIndex].captureToImage().toPixelMap() }
    }

    private fun PixelMap.matching(color: Color): List<Pair<Int, Int>> =
        (0 until height).flatMap { y -> (0 until width).filter { x -> at(x, y) == color }.map { x -> x to y } }

    @Test
    fun theAnchorShowsItsLabelAndPlaceholder() {
        withMenu(dropdown(expanded = false, label = "Plan")) {
            onAllNodes(hasText("Plan"))[0].assertExists()
        }
    }

    @Test
    fun theAnchorContainerColorFromColorsPaintsTheField() {
        val pixels = withMenu(dropdown(expanded = false, colors = TextFieldColorsSchema(unfocusedContainerColor = red))) {
            onNode(editable).captureToImage().toPixelMap()
        }

        assertEquals(redColor, pixels.at(pixels.width - 6, pixels.height / 2))
    }

    @Test
    fun anAnchorShapeReachesTheFilledCorner() {
        val colors = TextFieldColorsSchema(unfocusedContainerColor = red)
        val rectangle = withMenu(dropdown(expanded = false, colors = colors, shape = ShapeSchema.Rectangle)) {
            onNode(editable).captureToImage().toPixelMap()
        }
        val default = withMenu(dropdown(expanded = false, colors = colors)) {
            onNode(editable).captureToImage().toPixelMap()
        }

        assertEquals(redColor, rectangle.at(1, 1))
        assertNotEquals(redColor, default.at(1, 1))
    }

    @Test
    fun theMenuContainerColorPaintsTheOpenedMenu() {
        val pixels = itemPixels(dropdown(menuContainerColor = red))

        assertEquals(redColor, pixels.at(pixels.width - 4, pixels.height / 2))
    }

    @Test
    fun aMenuWithoutAContainerColorKeepsTheDefault() {
        val default = themeColor { surfaceContainer }
        val pixels = itemPixels(dropdown())

        assertEquals(default, pixels.at(pixels.width - 4, pixels.height / 2))
    }

    @Test
    fun theMenuShapeReachesTheMenuCorner() {
        val rectangle = popupPixels(dropdown(menuContainerColor = red, menuShape = ShapeSchema.Rectangle)).matching(redColor)
        val rounded = popupPixels(
            dropdown(menuContainerColor = red, menuShape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE))
        ).matching(redColor)

        val rectangleCorner = rectangle.minOf { it.first } to rectangle.minOf { it.second }
        val roundedCorner = rounded.minOf { it.first } to rounded.minOf { it.second }
        assertTrue(rectangle.contains(rectangleCorner))
        assertTrue(!rounded.contains(roundedCorner))
    }

    @Test
    fun theMenuBorderIsDrawnAroundTheMenu() {
        val withBorder = popupPixels(dropdown(menuContainerColor = red, menuBorder = BorderStrokeSchema(blue, 3)))
        val withoutBorder = popupPixels(dropdown(menuContainerColor = red))

        assertTrue(withBorder.matching(blueColor).isNotEmpty())
        assertTrue(withoutBorder.matching(blueColor).isEmpty())
    }

    @Test
    fun theMenuTonalElevationTintsASurfaceColoredMenu() {
        val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)
        val flat = itemPixels(dropdown(menuContainerColor = surface, menuTonalElevation = ElevationSchema.Dp(0)))
        val raised = itemPixels(dropdown(menuContainerColor = surface, menuTonalElevation = ElevationSchema.Dp(12)))

        assertNotEquals(flat.at(flat.width - 4, flat.height / 2), raised.at(raised.width - 4, raised.height / 2))
    }

    @Test
    fun theItemTextColorReachesTheItems() {
        val colored = itemPixels(dropdown(itemColors = MenuItemColorsSchema(textColor = red)))
        val default = itemPixels(dropdown())

        assertTrue(colored.matching(redColor).isNotEmpty())
        assertTrue(default.matching(redColor).isEmpty())
    }

    @Test
    fun anOptionLeadingIconIsDrawnBeforeItsLabel() {
        val withIcon = itemPixels(
            dropdown(
                options = listOf(
                    DropdownListTileSchema.SelectOption("a", "A"),
                    DropdownListTileSchema.SelectOption("b", "B", leadingIcon = IconSchema(name = "star"))
                )
            )
        )
        val plain = itemPixels(dropdown())

        assertTrue((0 until 36).any { x -> (0 until plain.height).any { y -> withIcon.at(x, y) != plain.at(x, y) } })
    }

    @Test
    fun anOptionTrailingIconIsDrawnAfterItsLabel() {
        val withIcon = itemPixels(
            dropdown(
                options = listOf(
                    DropdownListTileSchema.SelectOption("a", "A"),
                    DropdownListTileSchema.SelectOption("b", "B", trailingIcon = IconSchema(name = "check"))
                )
            )
        )
        val plain = itemPixels(dropdown())
        val background = plain.at(plain.width - 40, 2)

        assertTrue((plain.width - 36 until plain.width).all { x -> (0 until plain.height).all { y -> plain.at(x, y) == background } })
        assertTrue((withIcon.width - 36 until withIcon.width).any { x -> (0 until withIcon.height).any { y -> withIcon.at(x, y) != background } })
    }

    @Test
    fun theMenuIsNarrowerWhenItDoesNotMatchTheAnchorWidth() {
        val matching = withMenu(dropdown(menuMatchAnchorWidth = true)) { itemB().fetchSemanticsNode().size.width }
        val byContent = withMenu(dropdown(menuMatchAnchorWidth = false)) { itemB().fetchSemanticsNode().size.width }

        assertTrue(byContent < matching, "$byContent < $matching")
    }

    @Test
    fun theItemContentPaddingChangesTheItemSize() {
        val default = withMenu(dropdown()) { itemB().fetchSemanticsNode().size.height }
        val padded = withMenu(dropdown(itemContentPadding = PaddingSchema(top = 24, end = 12, bottom = 24, start = 12))) {
            itemB().fetchSemanticsNode().size.height
        }

        assertTrue(padded > default, "$padded > $default")
    }

    @Test
    fun pickingAnItemInAStyledMenuStillFiresItsTrigger() {
        val received = mutableListOf<UIEvent>()
        val onSelected = TriggerEventEventSchema("e", EventTriggers.onDropdownListItemSelected("b"), null, "target")

        runComposeUiTest {
            renderTile(
                DropdownListTileRenderer,
                dropdown(events = listOf(onSelected), menuContainerColor = red, itemColors = MenuItemColorsSchema(textColor = blue)),
                onEvent = { received += it }
            )
            itemB().performClick()
        }

        val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().filter { it.events.toList().isNotEmpty() }
        assertTrue(fired.isNotEmpty())
        fired.forEach { assertEquals(listOf<EventSchema>(onSelected), it.events.toList()) }
    }
}

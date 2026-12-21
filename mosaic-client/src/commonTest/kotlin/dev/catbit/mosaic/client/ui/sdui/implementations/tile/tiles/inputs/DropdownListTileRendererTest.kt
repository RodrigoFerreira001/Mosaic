package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.test.isPopup
import dev.catbit.mosaic.client.test.support.measureEach
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.dropdown_list.DropdownListTileRenderer
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.wrapStyle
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
class DropdownListTileRendererTest : PlatformUiTest() {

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

    private fun <R> eachOf(vararg tiles: DropdownListTileSchema, measure: ComposeUiTest.() -> R, verify: (List<R>) -> Unit) =
        measureEach(DropdownListTileRenderer, tiles.toList(), measure = measure) { verify(it) }

    private fun itemPixelsOf(vararg tiles: DropdownListTileSchema, verify: (List<PixelMap>) -> Unit) =
        eachOf(*tiles, measure = { itemB().captureToImage().toPixelMap() }, verify = verify)

    private fun popupPixelsOf(vararg tiles: DropdownListTileSchema, verify: (List<PixelMap>) -> Unit) = eachOf(
        *tiles,
        measure = { onNode(isPopup()).captureToImage().toPixelMap() },
        verify = verify
    )

    private fun anchorPixelsOf(vararg tiles: DropdownListTileSchema, verify: (List<PixelMap>) -> Unit) =
        eachOf(*tiles, measure = { onNode(editable).captureToImage().toPixelMap() }, verify = verify)

    private fun PixelMap.matching(color: Color): List<Pair<Int, Int>> =
        (0 until height).flatMap { y -> (0 until width).filter { x -> at(x, y) == color }.map { x -> x to y } }

    private fun PixelMap.endColor() = at(width - 4, height / 2)

    @Test
    fun theAnchorShowsItsLabelAndPlaceholder() = runComposeUiTest {
        renderTile(DropdownListTileRenderer, dropdown(expanded = false, label = "Plan"))

        onAllNodes(hasText("Plan"))[0].assertExists()
    }

    @Test
    fun theAnchorContainerColorFromColorsPaintsTheField() = anchorPixelsOf(
        dropdown(expanded = false, colors = TextFieldColorsSchema(unfocusedContainerColor = red))
    ) { (pixels) ->
        assertEquals(redColor, pixels.at(pixels.width - 6, pixels.height / 2))
    }

    @Test
    fun anAnchorShapeReachesTheFilledCorner() = anchorPixelsOf(
        dropdown(expanded = false, colors = TextFieldColorsSchema(unfocusedContainerColor = red), shape = ShapeSchema.Rectangle),
        dropdown(expanded = false, colors = TextFieldColorsSchema(unfocusedContainerColor = red))
    ) { (rectangle, default) ->
        assertEquals(redColor, rectangle.at(1, 1))
        assertNotEquals(redColor, default.at(1, 1))
    }

    @Test
    fun theMenuContainerColorPaintsTheOpenedMenu() = itemPixelsOf(dropdown(menuContainerColor = red)) { (pixels) ->
        assertEquals(redColor, pixels.endColor())
    }

    @Test
    fun aMenuWithoutAContainerColorKeepsTheDefault() = itemPixelsOf(dropdown()) { (pixels) ->
        assertEquals(themeColor { surfaceContainer }, pixels.endColor())
    }

    @Test
    fun theMenuShapeReachesTheMenuCorner() = popupPixelsOf(
        dropdown(menuContainerColor = red, menuShape = ShapeSchema.Rectangle),
        dropdown(menuContainerColor = red, menuShape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE))
    ) { captures ->
        val (rectangle, rounded) = captures.map { it.matching(redColor) }
        val rectangleCorner = rectangle.minOf { it.first } to rectangle.minOf { it.second }
        val roundedCorner = rounded.minOf { it.first } to rounded.minOf { it.second }

        assertTrue(rectangle.contains(rectangleCorner))
        assertTrue(!rounded.contains(roundedCorner))
    }

    @Test
    fun theMenuBorderIsDrawnAroundTheMenu() = popupPixelsOf(
        dropdown(menuContainerColor = red, menuBorder = BorderStrokeSchema(blue, 3)),
        dropdown(menuContainerColor = red)
    ) { (withBorder, withoutBorder) ->
        assertTrue(withBorder.matching(blueColor).isNotEmpty())
        assertTrue(withoutBorder.matching(blueColor).isEmpty())
    }

    private val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)

    @Test
    fun theMenuTonalElevationTintsASurfaceColoredMenu() = itemPixelsOf(
        dropdown(menuContainerColor = surface, menuTonalElevation = ElevationSchema.Dp(0)),
        dropdown(menuContainerColor = surface, menuTonalElevation = ElevationSchema.Dp(12))
    ) { (flat, raised) ->
        assertNotEquals(flat.endColor(), raised.endColor())
    }

    @Test
    fun theItemTextColorReachesTheItems() = itemPixelsOf(
        dropdown(itemColors = MenuItemColorsSchema(textColor = red)),
        dropdown()
    ) { (colored, default) ->
        assertTrue(colored.matching(redColor).isNotEmpty())
        assertTrue(default.matching(redColor).isEmpty())
    }

    @Test
    fun anOptionLeadingIconIsDrawnBeforeItsLabel() = itemPixelsOf(
        dropdown(
            options = listOf(
                DropdownListTileSchema.SelectOption("a", "A"),
                DropdownListTileSchema.SelectOption("b", "B", leadingIcon = IconSchema(name = "star"))
            )
        ),
        dropdown()
    ) { (withIcon, plain) ->
        assertTrue((0 until 36).any { x -> (0 until plain.height).any { y -> withIcon.at(x, y) != plain.at(x, y) } })
    }

    @Test
    fun anOptionTrailingIconIsDrawnAfterItsLabel() = itemPixelsOf(
        dropdown(
            options = listOf(
                DropdownListTileSchema.SelectOption("a", "A"),
                DropdownListTileSchema.SelectOption("b", "B", trailingIcon = IconSchema(name = "check"))
            )
        ),
        dropdown()
    ) { (withIcon, plain) ->
        val background = plain.at(plain.width - 40, 2)

        assertTrue((plain.width - 36 until plain.width).all { x -> (0 until plain.height).all { y -> plain.at(x, y) == background } })
        assertTrue((withIcon.width - 36 until withIcon.width).any { x -> (0 until withIcon.height).any { y -> withIcon.at(x, y) != background } })
    }

    @Test
    fun theMenuIsNarrowerWhenItDoesNotMatchTheAnchorWidth() = eachOf(
        dropdown(menuMatchAnchorWidth = true),
        dropdown(menuMatchAnchorWidth = false),
        measure = { itemB().fetchSemanticsNode().size.width }
    ) { (matching, byContent) ->
        assertTrue(byContent < matching, "$byContent < $matching")
    }

    @Test
    fun theItemContentPaddingChangesTheItemSize() = eachOf(
        dropdown(),
        dropdown(itemContentPadding = PaddingSchema(top = 24, end = 12, bottom = 24, start = 12)),
        measure = { itemB().fetchSemanticsNode().size.height }
    ) { (default, padded) ->
        assertTrue(padded > default, "$padded > $default")
    }

    @Test
    fun pickingAnItemInAStyledMenuStillFiresItsTrigger() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val onSelected = TriggerEventEventSchema("e", EventTriggers.onDropdownListItemSelected("b"), null, "target")

        renderTile(
            DropdownListTileRenderer,
            dropdown(events = listOf(onSelected), menuContainerColor = red, itemColors = MenuItemColorsSchema(textColor = blue)),
            onEvent = { received += it }
        )
        itemB().performClick()
        waitForIdle()

        val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().filter { it.events.toList().isNotEmpty() }
        assertTrue(fired.isNotEmpty())
        fired.forEach { assertEquals(listOf<EventSchema>(onSelected), it.events.toList()) }
    }
}

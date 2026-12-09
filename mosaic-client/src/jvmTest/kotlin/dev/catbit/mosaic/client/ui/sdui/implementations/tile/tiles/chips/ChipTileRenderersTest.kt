package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.blueColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.assist_chip.AssistChipTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.filter_chip.FilterChipTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.input_chip.InputChipTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.suggestion_chip.SuggestionChipTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.clickablePixels
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.redColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.themeColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.AssistChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.FilterChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.InputChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.SuggestionChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ChipTileRenderersTest {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val rectangle = ShapeSchema.Rectangle

    private fun assist(
        variant: AssistChipTileSchema.Variant = AssistChipTileSchema.Variant.DEFAULT,
        leadingIcon: IconSchema? = null,
        colors: ChipColorsSchema? = null,
        shape: ShapeSchema? = null,
        border: BorderStrokeSchema? = null,
        elevation: ChipElevationSchema? = null,
        arrangement: ArrangementSchema.Horizontal? = null,
        padding: PaddingSchema? = null,
        events: List<EventSchema>? = null
    ) = AssistChipTileSchema(
        id = "assist", events = events?.let { persistentListOf(*it.toTypedArray()) }, style = wrapStyle,
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, text = "Assist", enabled = true,
        leadingIcon = leadingIcon, variant = variant, colors = colors, shape = shape, border = border,
        elevation = elevation, horizontalArrangement = arrangement, contentPadding = padding
    )

    private fun suggestion(
        variant: SuggestionChipTileSchema.Variant = SuggestionChipTileSchema.Variant.DEFAULT,
        colors: ChipColorsSchema? = null,
        shape: ShapeSchema? = null,
        border: BorderStrokeSchema? = null
    ) = SuggestionChipTileSchema(
        id = "suggestion", events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, text = "Suggestion", enabled = true,
        variant = variant, colors = colors, shape = shape, border = border
    )

    private fun filter(
        variant: FilterChipTileSchema.Variant = FilterChipTileSchema.Variant.DEFAULT,
        selected: Boolean = false,
        colors: FilterChipColorsSchema? = null,
        shape: ShapeSchema? = null,
        border: BorderStrokeSchema? = null,
        events: List<EventSchema>? = null
    ) = FilterChipTileSchema(
        id = "filter", events = events?.let { persistentListOf(*it.toTypedArray()) }, style = wrapStyle,
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, text = "Filter", selected = selected,
        enabled = true, variant = variant, colors = colors, shape = shape, border = border
    )

    private fun input(
        selected: Boolean = false,
        colors: InputChipColorsSchema? = null,
        shape: ShapeSchema? = null,
        avatar: TileSchema? = null
    ) = InputChipTileSchema(
        id = "input", events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, text = "Input", selected = selected, enabled = true,
        colors = colors, shape = shape, avatar = avatar
    )

    private fun <T : TileSchema> pixels(
        renderer: TileRenderer<T>,
        tile: T,
        childRenderers: Map<kotlin.reflect.KClass<out TileSchema>, TileRenderer<*>> = emptyMap()
    ): PixelMap {
        lateinit var result: PixelMap
        runComposeUiTest {
            renderTile(renderer, tile, childRenderers = childRenderers)
            result = clickablePixels()
        }
        return result
    }

    private fun <T : TileSchema> widthOf(renderer: TileRenderer<T>, tile: T): Float {
        var width = 0f
        runComposeUiTest {
            renderTile(renderer, tile)
            val bounds = onNode(hasClickAction()).getUnclippedBoundsInRoot()
            width = (bounds.right - bounds.left).value
        }
        return width
    }

    private fun PixelMap.contains(color: Color) =
        (0 until width).any { x -> (0 until height).any { y -> at(x, y) == color } }

    @Test
    fun containerColorAppliesToEveryChipAndVariant() {
        val samples = listOf(
            "assist" to pixels(AssistChipTileRenderer, assist(colors = ChipColorsSchema(containerColor = red))),
            "assist elevated" to pixels(
                AssistChipTileRenderer,
                assist(AssistChipTileSchema.Variant.ELEVATED, colors = ChipColorsSchema(containerColor = red))
            ),
            "suggestion" to pixels(SuggestionChipTileRenderer, suggestion(colors = ChipColorsSchema(containerColor = red))),
            "suggestion elevated" to pixels(
                SuggestionChipTileRenderer,
                suggestion(SuggestionChipTileSchema.Variant.ELEVATED, colors = ChipColorsSchema(containerColor = red))
            ),
            "filter" to pixels(FilterChipTileRenderer, filter(colors = FilterChipColorsSchema(containerColor = red))),
            "filter elevated" to pixels(
                FilterChipTileRenderer,
                filter(FilterChipTileSchema.Variant.ELEVATED, colors = FilterChipColorsSchema(containerColor = red))
            ),
            "input" to pixels(InputChipTileRenderer, input(colors = InputChipColorsSchema(containerColor = red)))
        )

        samples.forEach { (name, px) -> assertEquals(redColor, px.at(6, px.height / 2), name) }
    }

    @Test
    fun aColorLeftOutKeepsTheVariantDefault() {
        val elevatedDefault = themeColor { surfaceContainerLow }
        val elevated = pixels(
            AssistChipTileRenderer,
            assist(AssistChipTileSchema.Variant.ELEVATED, colors = ChipColorsSchema(labelColor = red))
        )
        val flat = pixels(AssistChipTileRenderer, assist(colors = ChipColorsSchema(labelColor = red)))

        assertEquals(elevatedDefault, elevated.at(6, elevated.height / 2))
        assertEquals(Color.White, flat.at(6, flat.height / 2))
    }

    @Test
    fun theSelectedContainerColorAppliesOnlyWhileSelected() {
        val secondaryContainer = themeColor { secondaryContainer }
        val colors = FilterChipColorsSchema(selectedContainerColor = red)
        val selected = pixels(FilterChipTileRenderer, filter(selected = true, colors = colors))
        val unselected = pixels(FilterChipTileRenderer, filter(selected = false, colors = colors))
        val selectedDefault = pixels(FilterChipTileRenderer, filter(selected = true))

        assertEquals(redColor, selected.at(6, selected.height / 2))
        assertEquals(Color.White, unselected.at(6, unselected.height / 2))
        assertEquals(secondaryContainer, selectedDefault.at(6, selectedDefault.height / 2))
    }

    @Test
    fun theShapeAppliesToEveryChipAndEachKeepsItsDefault() {
        val container = ChipColorsSchema(containerColor = red)
        val cases = listOf(
            "assist" to (pixels(AssistChipTileRenderer, assist(AssistChipTileSchema.Variant.ELEVATED, colors = container, shape = rectangle)) to
                pixels(AssistChipTileRenderer, assist(AssistChipTileSchema.Variant.ELEVATED, colors = container))),
            "suggestion" to (pixels(SuggestionChipTileRenderer, suggestion(SuggestionChipTileSchema.Variant.ELEVATED, colors = container, shape = rectangle)) to
                pixels(SuggestionChipTileRenderer, suggestion(SuggestionChipTileSchema.Variant.ELEVATED, colors = container))),
            "filter" to (pixels(FilterChipTileRenderer, filter(FilterChipTileSchema.Variant.ELEVATED, colors = FilterChipColorsSchema(containerColor = red), shape = rectangle)) to
                pixels(FilterChipTileRenderer, filter(FilterChipTileSchema.Variant.ELEVATED, colors = FilterChipColorsSchema(containerColor = red)))),
            "input" to (pixels(InputChipTileRenderer, input(colors = InputChipColorsSchema(containerColor = red), shape = rectangle)) to
                pixels(InputChipTileRenderer, input(colors = InputChipColorsSchema(containerColor = red))))
        )

        cases.forEach { (name, pair) ->
            assertEquals(redColor, pair.first.at(1, 1), name)
            assertNotEquals(redColor, pair.second.at(1, 1), name)
        }
    }

    @Test
    fun aBorderIsDrawnAlongTheShapeOnAnElevatedChipAndAbsentMeansNone() {
        val colors = ChipColorsSchema(containerColor = red)
        val withBorder = pixels(
            AssistChipTileRenderer,
            assist(AssistChipTileSchema.Variant.ELEVATED, colors = colors, shape = rectangle, border = BorderStrokeSchema(blue, 2))
        )
        val without = pixels(AssistChipTileRenderer, assist(AssistChipTileSchema.Variant.ELEVATED, colors = colors, shape = rectangle))

        assertEquals(blueColor, withBorder.at(withBorder.width / 2, 0))
        assertEquals(redColor, without.at(without.width / 2, 0))
    }

    @Test
    fun aBorderReplacesTheDefaultOutlineOfAFlatChip() {
        val custom = pixels(AssistChipTileRenderer, assist(shape = rectangle, border = BorderStrokeSchema(blue, 2)))
        val default = pixels(AssistChipTileRenderer, assist(shape = rectangle))

        assertEquals(blueColor, custom.at(custom.width / 2, 0))
        assertNotEquals(Color.White, default.at(default.width / 2, 0))
        assertNotEquals(blueColor, default.at(default.width / 2, 0))
    }

    @Test
    fun theBorderOfASelectableChipFollowsItsSelectedStateWhenAbsent() {
        val unselected = pixels(FilterChipTileRenderer, filter(selected = false, shape = rectangle))
        val selected = pixels(
            FilterChipTileRenderer,
            filter(selected = true, shape = rectangle, colors = FilterChipColorsSchema(selectedContainerColor = red))
        )

        assertNotEquals(Color.White, unselected.at(unselected.width / 2, 0))
        assertEquals(redColor, selected.at(selected.width / 2, 0))
    }

    @Test
    fun contentPaddingChangesTheChipSize() {
        val tight = widthOf(AssistChipTileRenderer, assist(padding = PaddingSchema(0, 0, 0, 0)))
        val default = widthOf(AssistChipTileRenderer, assist())
        val wide = widthOf(AssistChipTileRenderer, assist(padding = PaddingSchema(0, 48, 0, 48)))

        assertTrue(tight < default, "tight=$tight default=$default")
        assertTrue(default < wide, "default=$default wide=$wide")
    }

    @Test
    fun theHorizontalArrangementChangesTheGapBetweenIconAndLabel() {
        val icon = IconSchema(name = "star")
        val spaced = widthOf(
            AssistChipTileRenderer,
            assist(leadingIcon = icon, arrangement = ArrangementSchema.Horizontal.SpacedBy(40, AlignmentSchema.Horizontal.Start))
        )
        val default = widthOf(AssistChipTileRenderer, assist(leadingIcon = icon))

        assertTrue(spaced > default, "spaced=$spaced default=$default")
    }

    @Test
    fun anElevationSchemaRendersTheChip() {
        val px = pixels(
            AssistChipTileRenderer,
            assist(
                colors = ChipColorsSchema(containerColor = red),
                elevation = ChipElevationSchema(draggedElevation = ElevationSchema.Dp(9), elevation = ElevationSchema.Dp(0))
            )
        )

        assertEquals(redColor, px.at(6, px.height / 2))
    }

    @Test
    fun anAssistChipTapFiresTheOnClickTrigger() {
        val received = mutableListOf<UIEvent>()
        val event = TriggerEventEventSchema("e", EventTriggers.onClick(), null, "target")

        runComposeUiTest {
            renderTile(AssistChipTileRenderer, assist(events = listOf(event)), onEvent = { received += it })
            onNode(hasClickAction()).performClick()
        }

        val fired = received.single() as UIEvent.EventSchemaHolderUIEvent
        assertEquals(listOf<EventSchema>(event), fired.events.toList())
    }

    @Test
    fun aStyledFilterChipStillFiresCheckThenCheckChanged() {
        val received = mutableListOf<UIEvent>()
        val check = TriggerEventEventSchema("c", EventTriggers.onCheck(), null, "t")
        val changed = TriggerEventEventSchema("cc", EventTriggers.onCheckChanged(), null, "t")

        runComposeUiTest {
            renderTile(
                FilterChipTileRenderer,
                filter(selected = false, colors = FilterChipColorsSchema(containerColor = red), shape = rectangle, events = listOf(check, changed)),
                onEvent = { received += it }
            )
            onNode(hasClickAction()).performClick()
        }

        val triggers: List<EventTrigger> = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().map { it.events.single().trigger }
        assertEquals(listOf(EventTriggers.onCheck(), EventTriggers.onCheckChanged()), triggers)
        assertTrue(received.any { it is UIEvent.TileEventHolderUIEvent })
    }

    private fun avatarTile() = IconTileSchema(
        id = "avatar", events = null, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        icon = IconSchema(name = "person"),
        style = StyleSchema(
            size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(24), SizeSchema.Behavior.Vertical.Fixed(24)),
            background = BackgroundSchema.SolidColor(red)
        )
    )

    @Test
    fun theInputChipAvatarIsDrawnAtTheStartOfTheChip() {
        val children = mapOf<kotlin.reflect.KClass<out TileSchema>, TileRenderer<*>>(IconTileSchema::class to IconTileRenderer)
        val withAvatar = pixels(InputChipTileRenderer, input(avatar = avatarTile()), children)
        val without = pixels(InputChipTileRenderer, input(), children)

        assertTrue(withAvatar.contains(redColor), "the avatar tile should be drawn")
        assertTrue(!without.contains(redColor), "no avatar, no red")
    }
}

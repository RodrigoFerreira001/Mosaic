package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips

import kotlinx.coroutines.test.TestResult
import dev.catbit.mosaic.client.test.support.anyTileRenderer
import kotlin.reflect.KClass
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.assist_chip.AssistChipTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.filter_chip.FilterChipTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.input_chip.InputChipTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.suggestion_chip.SuggestionChipTileRenderer
import dev.catbit.mosaic.client.test.support.clickablePixels
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileRenderer
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.wrapStyle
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
class ChipTileRenderersTest : PlatformUiTest() {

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

    private val chipRenderers = mapOf<KClass<out TileSchema>, TileRenderer<*>>(
        AssistChipTileSchema::class to AssistChipTileRenderer,
        SuggestionChipTileSchema::class to SuggestionChipTileRenderer,
        FilterChipTileSchema::class to FilterChipTileRenderer,
        InputChipTileSchema::class to InputChipTileRenderer,
        IconTileSchema::class to IconTileRenderer
    )

    private fun pixelsOfEach(vararg tiles: TileSchema, verify: (List<PixelMap>) -> Unit) = runComposeUiTest {
        val show = renderTile(anyTileRenderer, tiles.first(), childRenderers = chipRenderers)
        verify(tiles.map { show(it); clickablePixels() })
    }

    private fun widthsOfEach(vararg tiles: TileSchema, verify: (List<Float>) -> Unit) = runComposeUiTest {
        val show = renderTile(anyTileRenderer, tiles.first(), childRenderers = chipRenderers)
        verify(
            tiles.map {
                show(it)
                val bounds = onNode(hasClickAction()).getUnclippedBoundsInRoot()
                (bounds.right - bounds.left).value
            }
        )
    }

    private fun PixelMap.contains(color: Color) =
        (0 until width).any { x -> (0 until height).any { y -> at(x, y) == color } }

    private fun PixelMap.startColor() = at(6, height / 2)

    private fun PixelMap.topCenter() = at(width / 2, 0)

    private val redContainer = ChipColorsSchema(containerColor = red)

    @Test
    fun containerColorAppliesToEveryChipAndVariant(): TestResult {
        val samples = listOf(
            "assist" to assist(colors = redContainer),
            "assist elevated" to assist(AssistChipTileSchema.Variant.ELEVATED, colors = redContainer),
            "suggestion" to suggestion(colors = redContainer),
            "suggestion elevated" to suggestion(SuggestionChipTileSchema.Variant.ELEVATED, colors = redContainer),
            "filter" to filter(colors = FilterChipColorsSchema(containerColor = red)),
            "filter elevated" to filter(FilterChipTileSchema.Variant.ELEVATED, colors = FilterChipColorsSchema(containerColor = red)),
            "input" to input(colors = InputChipColorsSchema(containerColor = red))
        )

        return pixelsOfEach(*samples.map { it.second }.toTypedArray()) { captures ->
            samples.zip(captures).forEach { (sample, px) -> assertEquals(redColor, px.startColor(), sample.first) }
        }
    }

    @Test
    fun aColorLeftOutKeepsTheVariantDefault() = pixelsOfEach(
        assist(AssistChipTileSchema.Variant.ELEVATED, colors = ChipColorsSchema(labelColor = red)),
        assist(colors = ChipColorsSchema(labelColor = red))
    ) { (elevated, flat) ->
        assertEquals(themeColor { surfaceContainerLow }, elevated.startColor())
        assertEquals(Color.White, flat.startColor())
    }

    @Test
    fun theSelectedContainerColorAppliesOnlyWhileSelected() = pixelsOfEach(
        filter(selected = true, colors = FilterChipColorsSchema(selectedContainerColor = red)),
        filter(selected = false, colors = FilterChipColorsSchema(selectedContainerColor = red)),
        filter(selected = true)
    ) { (selected, unselected, selectedDefault) ->
        assertEquals(redColor, selected.startColor())
        assertEquals(Color.White, unselected.startColor())
        assertEquals(themeColor { secondaryContainer }, selectedDefault.startColor())
    }

    @Test
    fun theShapeAppliesToEveryChipAndEachKeepsItsDefault(): TestResult {
        val cases = listOf(
            "assist" to listOf(
                assist(AssistChipTileSchema.Variant.ELEVATED, colors = redContainer, shape = rectangle),
                assist(AssistChipTileSchema.Variant.ELEVATED, colors = redContainer)
            ),
            "suggestion" to listOf(
                suggestion(SuggestionChipTileSchema.Variant.ELEVATED, colors = redContainer, shape = rectangle),
                suggestion(SuggestionChipTileSchema.Variant.ELEVATED, colors = redContainer)
            ),
            "filter" to listOf(
                filter(FilterChipTileSchema.Variant.ELEVATED, colors = FilterChipColorsSchema(containerColor = red), shape = rectangle),
                filter(FilterChipTileSchema.Variant.ELEVATED, colors = FilterChipColorsSchema(containerColor = red))
            ),
            "input" to listOf(
                input(colors = InputChipColorsSchema(containerColor = red), shape = rectangle),
                input(colors = InputChipColorsSchema(containerColor = red))
            )
        )

        return pixelsOfEach(*cases.flatMap { it.second }.toTypedArray()) { captures ->
            cases.zip(captures.chunked(2)).forEach { (case, pair) ->
                assertEquals(redColor, pair[0].at(1, 1), case.first)
                assertNotEquals(redColor, pair[1].at(1, 1), case.first)
            }
        }
    }

    @Test
    fun aBorderIsDrawnAlongTheShapeOnAnElevatedChipAndAbsentMeansNone() = pixelsOfEach(
        assist(AssistChipTileSchema.Variant.ELEVATED, colors = redContainer, shape = rectangle, border = BorderStrokeSchema(blue, 2)),
        assist(AssistChipTileSchema.Variant.ELEVATED, colors = redContainer, shape = rectangle)
    ) { (withBorder, without) ->
        assertEquals(blueColor, withBorder.topCenter())
        assertEquals(redColor, without.topCenter())
    }

    @Test
    fun aBorderReplacesTheDefaultOutlineOfAFlatChip() = pixelsOfEach(
        assist(shape = rectangle, border = BorderStrokeSchema(blue, 2)),
        assist(shape = rectangle)
    ) { (custom, default) ->
        assertEquals(blueColor, custom.topCenter())
        assertNotEquals(Color.White, default.topCenter())
        assertNotEquals(blueColor, default.topCenter())
    }

    @Test
    fun theBorderOfASelectableChipFollowsItsSelectedStateWhenAbsent() = pixelsOfEach(
        filter(selected = false, shape = rectangle),
        filter(selected = true, shape = rectangle, colors = FilterChipColorsSchema(selectedContainerColor = red))
    ) { (unselected, selected) ->
        assertNotEquals(Color.White, unselected.topCenter())
        assertEquals(redColor, selected.topCenter())
    }

    @Test
    fun contentPaddingChangesTheChipSize() = widthsOfEach(
        assist(padding = PaddingSchema(0, 0, 0, 0)),
        assist(),
        assist(padding = PaddingSchema(0, 48, 0, 48))
    ) { (tight, default, wide) ->
        assertTrue(tight < default, "tight=$tight default=$default")
        assertTrue(default < wide, "default=$default wide=$wide")
    }

    @Test
    fun theHorizontalArrangementChangesTheGapBetweenIconAndLabel() = widthsOfEach(
        assist(leadingIcon = IconSchema(name = "star"), arrangement = ArrangementSchema.Horizontal.SpacedBy(40, AlignmentSchema.Horizontal.Start)),
        assist(leadingIcon = IconSchema(name = "star"))
    ) { (spaced, default) ->
        assertTrue(spaced > default, "spaced=$spaced default=$default")
    }

    @Test
    fun anElevationSchemaRendersTheChip() = pixelsOfEach(
        assist(
            colors = redContainer,
            elevation = ChipElevationSchema(draggedElevation = ElevationSchema.Dp(9), elevation = ElevationSchema.Dp(0))
        )
    ) { (px) ->
        assertEquals(redColor, px.startColor())
    }

    @Test
    fun anAssistChipTapFiresTheOnClickTrigger() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val event = TriggerEventEventSchema("e", EventTriggers.onClick(), null, "target")

        renderTile(AssistChipTileRenderer, assist(events = listOf(event)), onEvent = { received += it })
        onNode(hasClickAction()).performClick()
        waitForIdle()

        val fired = received.single() as UIEvent.EventSchemaHolderUIEvent
        assertEquals(listOf<EventSchema>(event), fired.events.toList())
    }

    @Test
    fun aStyledFilterChipStillFiresCheckThenCheckChanged() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val check = TriggerEventEventSchema("c", EventTriggers.onCheck(), null, "t")
        val changed = TriggerEventEventSchema("cc", EventTriggers.onCheckChanged(), null, "t")

        renderTile(
            FilterChipTileRenderer,
            filter(selected = false, colors = FilterChipColorsSchema(containerColor = red), shape = rectangle, events = listOf(check, changed)),
            onEvent = { received += it }
        )
        onNode(hasClickAction()).performClick()
        waitForIdle()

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
    fun theInputChipAvatarIsDrawnAtTheStartOfTheChip() = pixelsOfEach(
        input(avatar = avatarTile()),
        input()
    ) { (withAvatar, without) ->
        assertTrue(withAvatar.contains(redColor), "the avatar tile should be drawn")
        assertTrue(!without.contains(redColor), "no avatar, no red")
    }
}

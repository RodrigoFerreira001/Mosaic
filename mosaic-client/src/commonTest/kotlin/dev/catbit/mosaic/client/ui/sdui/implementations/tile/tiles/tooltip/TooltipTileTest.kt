package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.tooltip

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntSize
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertReddish
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.drawnOver
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip.TooltipTileSchema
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
class TooltipTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val square = ShapeSchema.Rectangle

    private fun box(id: String, width: Int, height: Int, vararg tiles: TileSchema) = BoxTileSchema(
        id = id, events = null, tiles = tiles.toList().toPersistentList(), style = fixedStyle(width, height),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun tooltip(
        text: String = "Hint",
        events: List<EventSchema> = emptyList(),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        anchor: TileSchema = box("anchor", 80, 80)
    ) = TooltipTileSchema(
        id = TILE, events = events.toPersistentList(), style = wrapStyle, searchableTerms = null, visibility = visibility,
        tiles = persistentListOf(anchor), text = text, position = TooltipTileSchema.Position.BELOW, spacing = null, showCaret = false,
        maxWidth = null, shape = null, contentColor = null, containerColor = null
    )

    private fun TileScreen.isShown() = onAllNodesWithText("Hint", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun TileScreen.longPress() {
        node("anchor").performTouchInput { longClick() }
        waitForIdle()
    }

    /** Keeps the tooltip of [tile] on screen, which a hover does for as long as it lasts, with its entrance finished. */
    private suspend fun TileScreen.hover(tile: TooltipTileSchema) {
        show(box("room", 500, 400, tile))
        node("anchor").performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
    }

    /** The tooltip itself: on some platforms its popup is as large as the window. */
    private fun TileScreen.surface() = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle) and SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))

    private suspend fun TileScreen.surfaceOf(tile: TooltipTileSchema): PixelMap {
        hover(tile)
        return surface().captureToImage().toPixelMap()
    }

    /** Where the tooltip is from the top left of its anchor, in pixels, and its size. */
    private suspend fun TileScreen.place(tile: TooltipTileSchema): Pair<Offset, IntSize> {
        hover(tile)
        val tooltip = surface().fetchSemanticsNode()
        return tooltip.positionOnScreen - node("anchor").fetchSemanticsNode().positionOnScreen to tooltip.size
    }

    @Test
    fun aLongPressShowsItAndItGoesAwayByItselfSilently() = tileScreenTest {
        show(tooltip(events = listOf(listener("dismissed", EventTriggers.onTooltipDismiss()))))
        assertFalse(isShown())
        mainClock.autoAdvance = false

        node("anchor").performTouchInput { longClick() }
        mainClock.advanceTimeBy(300)
        assertTrue(isShown())
        mainClock.autoAdvance = true
        awaitUntil { !isShown() }

        assertEquals(emptyList(), harness.ran)
    }

    @Test
    fun aHoverShowsItForAsLongAsItLasts() = tileScreenTest {
        hover(tooltip())
        mainClock.advanceTimeBy(5_000)
        assertTrue(isShown())

        node("anchor").performMouseInput { exit() }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        assertFalse(isShown())
    }

    @Test
    fun aTapOnTheAnchorStillReachesIt() = tileScreenTest {
        show(tooltip(anchor = checkbox("anchor")))

        node("anchor").performTouchInput { click() }
        waitForIdle()

        node("anchor").assertIsOn()
    }

    @Test
    fun theServerCanTurnTheGesturesOffAndOnAgain() = tileScreenTest {
        hover(tooltip().copy(enableUserInput = false))
        assertFalse(isShown())
        node("anchor").performMouseInput { exit() }

        update("enableUserInput" to true)
        node("anchor").performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(1_000)
        assertTrue(isShown())
    }

    @Test
    fun withUserInputOffALongPressDoesNotShowItEither() = tileScreenTest {
        show(tooltip().copy(enableUserInput = false))
        mainClock.autoAdvance = false

        node("anchor").performTouchInput { longClick() }
        mainClock.advanceTimeBy(300)

        assertFalse(isShown())
    }

    /** Shows [tile] by a long press and dismisses it before it would go away by itself. */
    private suspend fun TileScreen.dismiss(tile: TooltipTileSchema) {
        show(tile)
        mainClock.autoAdvance = false
        node("anchor").performTouchInput { longClick() }
        mainClock.advanceTimeBy(300)
        assertTrue(isShown())
        tapOutsidePopup(Offset(700f, 600f))
        mainClock.advanceTimeBy(500)
        assertFalse(isShown())
    }

    @Test
    fun aTapOutsideDismissesItSilently() = tileScreenTest {
        dismiss(tooltip())

        assertEquals(emptyList(), harness.fired)
    }

    @Test
    fun aTapOutsideTellsWhoDeclaredTheTrigger() = tileScreenTest {
        dismiss(tooltip(events = listOf(listener("dismissed", EventTriggers.onTooltipDismiss()), listener("never", EventTriggers.onClick()))))

        assertEquals<List<Pair<String, Any?>>>(listOf("dismissed" to null), harness.received)
    }

    @Test
    fun theTextFollowsTheServer() = tileScreenTest {
        hover(tooltip())

        update("text" to "Another hint")

        onAllNodesWithText("Another hint", useUnmergedTree = true).assertCountEquals(1)
        assertFalse(isShown())
    }

    @Test
    fun eachPositionIsOnItsSideOfTheAnchorCenteredOnTheOther() = tileScreenTest {
        val gap = 10f
        TooltipTileSchema.Position.entries.forEach { position ->
            val (place, size) = place(tooltip().copy(position = position, spacing = 10))
            val across = Offset((80 - size.width) / 2f, (80 - size.height) / 2f)
            val expected = when (position) {
                TooltipTileSchema.Position.ABOVE -> Offset(across.x, -size.height - gap)
                TooltipTileSchema.Position.BELOW -> Offset(across.x, 80 + gap)
                TooltipTileSchema.Position.LEFT, TooltipTileSchema.Position.START -> Offset(-size.width - gap, across.y)
                TooltipTileSchema.Position.RIGHT, TooltipTileSchema.Position.END -> Offset(80 + gap, across.y)
            }
            assertTrue((place - expected).getDistance() <= 1f, "$position is at $place, not at $expected")
        }
    }

    @Test
    fun theSpacingIsInDpAndMaterialsWhenAbsent() = tileScreenTest(density = 2f) {
        assertEquals(160f + 40f, place(tooltip().copy(spacing = 20)).first.y)
        assertEquals(160f + 8f, place(tooltip()).first.y, "4dp")
    }

    @Test
    fun aLongTextWrapsAtTheMaxWidthAndMaterialsIs200() = tileScreenTest {
        val long = tooltip(text = "a hint that is long enough to need more than one line whatever the font")

        assertTrue(place(long).second.width in 150..200)
        assertTrue(place(long.copy(maxWidth = 100)).second.width in 60..100)
        assertTrue(place(long.copy(maxWidth = 400)).second.width > 200)
    }

    @Test
    fun theSurfaceHasItsOwnShapeAndColors() = tileScreenTest {
        val filled = tooltip().copy(containerColor = red)
        suspend fun corner(shape: ShapeSchema?): Int = surfaceOf(filled.copy(shape = shape)).let { pixels ->
            val (left, top) = assertNotNull(pixels.boundsOf(redColor))
            (left until pixels.width).first { pixels.at(it, top) == redColor } - left
        }
        assertEquals(0, corner(square))
        val default = corner(null)
        assertTrue(default > 0)
        assertEquals(corner(ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_SMALL)), default, "the extra small theme shape is the default")
        assertTrue(corner(ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM)) > default)

        suspend fun background(tile: TooltipTileSchema) = surfaceOf(tile).let { it.at(4, it.height / 2) }
        assertEquals(themeColor { inverseSurface }, background(tooltip()))
        assertNull(surfaceOf(tooltip()).boundsOf(redColor))
        surfaceOf(tooltip(text = "HHH").copy(contentColor = red)).let { pixels ->
            assertReddish(pixels.drawnOver(pixels.at(4, pixels.height / 2), 0 until pixels.width, 4 until pixels.height - 4), "text")
        }
    }

    @Test
    fun theTonalElevationTintsASurfaceColoredTooltip() = tileScreenTest {
        val surface = tooltip().copy(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE))
        suspend fun color(dp: Int?) = surfaceOf(surface.copy(tonalElevation = dp?.let { ElevationSchema.Dp(it) })).let { it.at(4, it.height / 2) }

        assertEquals(themeColor { this.surface }, color(0))
        assertEquals(color(0), color(null))
        assertNotEquals(color(0), color(12))
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsATooltipWithTheDefaultLooks() = tileScreenTest {
        val decoded = MosaicSerializer().decodeFromString(
            PolymorphicSerializer(TileSchema::class),
            """{"type":"Tooltip","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE",
               "tiles":[],"text":"Hint","position":"below","showCaret":false}"""
        ) as TooltipTileSchema

        assertTrue(surfaceOf(decoded.copy(tiles = persistentListOf(box("anchor", 80, 80)))).sameAs(surfaceOf(tooltip())))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { tooltip(visibility = it, anchor = checkbox("anchor")) } }
}

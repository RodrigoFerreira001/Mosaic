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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
import dev.catbit.mosaic.test.TestCase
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
    fun aLongPressShowsIt() = tileScreenTest {
        given {
            show(tooltip(events = listOf(listener("dismissed", EventTriggers.onTooltipDismiss()))))
            assertFalse(isShown())
        }

        whenever {
            mainClock.autoAdvance = false
            node("anchor").performTouchInput { longClick() }
            mainClock.advanceTimeBy(300)
        }

        then { assertTrue(isShown()) }
    }

    @Test
    fun itGoesAwayByItselfSilently() = tileScreenTest {
        given {
            show(tooltip(events = listOf(listener("dismissed", EventTriggers.onTooltipDismiss()))))
            mainClock.autoAdvance = false
            node("anchor").performTouchInput { longClick() }
            mainClock.advanceTimeBy(300)
        }

        whenever {
            mainClock.autoAdvance = true
            awaitUntil { !isShown() }
        }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun aHoverShowsItForAsLongAsItLasts() = tileScreenTest {
        given {
            hover(tooltip())
            mainClock.advanceTimeBy(5_000)
            assertTrue(isShown())
        }

        whenever {
            node("anchor").performMouseInput { exit() }
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
        }

        then { assertFalse(isShown()) }
    }

    @Test
    fun aTapOnTheAnchorStillReachesIt() = tileScreenTest {
        given { show(tooltip(anchor = checkbox("anchor"))) }

        whenever {
            node("anchor").performTouchInput { click() }
            waitForIdle()
        }

        then { node("anchor").assertIsOn() }
    }

    @Test
    fun theServerCanTurnTheGesturesOffAndOnAgain() = tileScreenTest {
        given {
            hover(tooltip().copy(enableUserInput = false))
            assertFalse(isShown())
            node("anchor").performMouseInput { exit() }
        }

        whenever {
            update("enableUserInput" to true)
            node("anchor").performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(1_000)
        }

        then { assertTrue(isShown()) }
    }

    @Test
    fun withUserInputOffALongPressDoesNotShowItEither() = tileScreenTest {
        given {
            show(tooltip().copy(enableUserInput = false))
            mainClock.autoAdvance = false
        }

        whenever {
            node("anchor").performTouchInput { longClick() }
            mainClock.advanceTimeBy(300)
        }

        then { assertFalse(isShown()) }
    }

    /** Checks that a tap outside of [tile], shown by a long press, dismisses it before it would go away by itself and fires only [told]. */
    private suspend fun TestCase<TileScreen>.isDismissedByATapOutside(tile: TooltipTileSchema, told: List<Pair<String, Any?>>) {
        given {
            show(tile)
            mainClock.autoAdvance = false
            node("anchor").performTouchInput { longClick() }
            mainClock.advanceTimeBy(300)
            assertTrue(isShown())
        }

        whenever {
            tapOutsidePopup(Offset(700f, 600f))
            mainClock.advanceTimeBy(500)
        }

        then {
            assertFalse(isShown())
            assertEquals(told, harness.received)
        }
    }

    @Test
    fun aTapOutsideDismissesItSilently() = tileScreenTest {
        isDismissedByATapOutside(tooltip(), told = emptyList())
    }

    @Test
    fun aTapOutsideTellsWhoDeclaredTheTrigger() = tileScreenTest {
        isDismissedByATapOutside(
            tooltip(events = listOf(listener("dismissed", EventTriggers.onTooltipDismiss()), listener("never", EventTriggers.onClick()))),
            told = listOf("dismissed" to null)
        )
    }

    @Test
    fun theTextFollowsTheServer() = tileScreenTest {
        given { hover(tooltip()) }

        whenever { update("text" to "Another hint") }

        then {
            onAllNodesWithText("Another hint", useUnmergedTree = true).assertCountEquals(1)
            assertFalse(isShown())
        }
    }

    @Test
    fun eachPositionIsOnItsSideOfTheAnchorCenteredOnTheOther() = tileScreenTest {
        val (_, size) = given { place(tooltip()) }

        val centered = given { Offset((80 - size.width) / 2f, (80 - size.height) / 2f) }

        val before = given { Offset(-size.width - 10f, centered.y) }

        val after = given { Offset(90f, centered.y) }

        forEachCase(mapOf(
            TooltipTileSchema.Position.ABOVE to Offset(centered.x, -size.height - 10f), TooltipTileSchema.Position.BELOW to Offset(centered.x, 90f),
            TooltipTileSchema.Position.LEFT to before, TooltipTileSchema.Position.START to before,
            TooltipTileSchema.Position.RIGHT to after, TooltipTileSchema.Position.END to after
        )) { (position, expected) ->
            val (place, _) = whenever { place(tooltip().copy(position = position, spacing = 10)) }

            then { assertTrue((place - expected).getDistance() <= 1f, "$position is at $place, not at $expected") }
        }
    }

    @Test
    fun theSpacingIsInDpAndMaterialsWhenAbsent() = tileScreenTest(density = 2f) {
        forEachCase(mapOf(20 to 40f, null to 8f)) { (spacing, distance) ->
            val top = whenever { place(tooltip().copy(spacing = spacing)).first.y }

            then { assertEquals(160f + distance, top) }
        }
    }

    @Test
    fun aLongTextWrapsAtTheMaxWidthAndMaterialsIs200() = tileScreenTest {
        val long = given { tooltip(text = "a hint that is long enough to need more than one line whatever the font") }

        forEachCase(mapOf(null to 150..200, 100 to 60..100, 400 to 201..400)) { (maxWidth, expected) ->
            val width = whenever { place(long.copy(maxWidth = maxWidth)).second.width }

            then { assertTrue(width in expected, "$width") }
        }
    }

    @Test
    fun theSurfaceHasItsOwnShapeAndColors() = tileScreenTest {
        val filled = given { tooltip().copy(containerColor = red) }

        suspend fun TileScreen.corner(shape: ShapeSchema?): Int = surfaceOf(filled.copy(shape = shape)).let { pixels ->
            val (left, top) = assertNotNull(pixels.boundsOf(redColor))
            (left until pixels.width).first { pixels.at(it, top) == redColor } - left
        }

        case("the shape") {
            val (square, small, default, medium) = whenever {
                listOf(square, ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_SMALL), null, ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM)).map { corner(it) }
            }

            then {
                assertEquals(0, square)
                assertTrue(small > 0)
                assertEquals(small, default, "the extra small theme shape is the default")
                assertTrue(medium > default)
            }
        }

        case("the container color") {
            val drawn = whenever { surfaceOf(tooltip()) }

            then {
                assertEquals(themeColor { inverseSurface }, drawn.at(4, drawn.height / 2))
                assertNull(drawn.boundsOf(redColor))
            }
        }

        case("the content color") {
            val drawn = whenever { surfaceOf(tooltip(text = "HHH").copy(contentColor = red)) }

            then { assertReddish(drawn.drawnOver(drawn.at(4, drawn.height / 2), 0 until drawn.width, 4 until drawn.height - 4), "text") }
        }
    }

    @Test
    fun theTonalElevationTintsASurfaceColoredTooltip() = tileScreenTest {
        val surface = given { tooltip().copy(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)) }

        val (flat, omitted, raised) = whenever {
            listOf(0, null, 12).map { dp -> surfaceOf(surface.copy(tonalElevation = dp?.let { ElevationSchema.Dp(it) })).let { it.at(4, it.height / 2) } }
        }

        then {
            assertEquals(themeColor { this.surface }, flat)
            assertEquals(flat, omitted)
            assertNotEquals(flat, raised)
        }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsATooltipWithTheDefaultLooks() = tileScreenTest {
        val decoded = whenever {
            MosaicSerializer().decodeFromString(
                PolymorphicSerializer(TileSchema::class),
                """{"type":"Tooltip","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE",
                   "tiles":[],"text":"Hint","position":"below","showCaret":false}"""
            ) as TooltipTileSchema
        }

        then { assertTrue(surfaceOf(decoded.copy(tiles = persistentListOf(box("anchor", 80, 80)))).sameAs(surfaceOf(tooltip()))) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { tooltip(visibility = it, anchor = checkbox("anchor")) }
    }
}

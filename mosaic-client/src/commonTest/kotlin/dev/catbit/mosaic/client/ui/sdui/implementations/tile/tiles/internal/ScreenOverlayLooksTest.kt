package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.IntSize
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertReddish
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.drawnOver
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.block
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.isShown
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.sized
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.text
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.bottom_sheet.DisplayBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DisplayDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet.DisplayModalBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar.DismissSnackbarEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar.DisplaySnackbarEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DialogAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SnackbarAppearanceSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf

/** What the overlays of a screen look like and what the user can do with them. */
@OptIn(ExperimentalTestApi::class)
class ScreenOverlayLooksTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)
    private val sheets = listOf(OverlayKind.BOTTOM_SHEET, OverlayKind.MODAL_BOTTOM_SHEET)

    /** The looks both kinds of overlay have; the sheets have a few more. */
    private class Looks(val shape: ShapeSchema? = null, val container: ColorSchema? = null, val content: ColorSchema? = null, val elevation: ElevationSchema? = null)

    private val behind = block("behind", 200, 200, "#FFFFFF", events = listOf(listener("behind", EventTriggers.onClick())))

    /** A tile as wide as the overlay lets it and that draws nothing, so what is seen in it is the overlay. */
    private fun clear(height: Int = 100) = block("inside", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fixed(height)))

    private fun sheetOf(looks: Looks, handle: Boolean? = false) = SheetAppearanceSchema(looks.shape, looks.container, looks.content, looks.elevation, dragHandle = handle)

    private suspend fun TileScreen.open(
        kind: OverlayKind,
        tile: TileSchema = clear(),
        cancellable: Boolean = true,
        fill: Boolean = false,
        partial: Boolean = false,
        platformWidth: Boolean = false,
        looks: Looks = Looks(),
        sheet: SheetAppearanceSchema? = sheetOf(looks)
    ) {
        show(behind)
        val tiles = persistentListOf(tile)
        val events = persistentListOf<EventSchema>(listener("dismissed", EventTriggers.onDismiss()))
        val on = EventTriggers.onClick()
        run(
            when (kind) {
                OverlayKind.DIALOG -> DisplayDialogEventSchema("open", on, events, "o", tiles, cancellable, platformWidth, DialogAppearanceSchema(looks.shape, looks.container, looks.content, looks.elevation))
                OverlayKind.BOTTOM_SHEET -> DisplayBottomSheetEventSchema("open", on, events, "o", tiles, cancellable, fill, partial, sheet)
                OverlayKind.MODAL_BOTTOM_SHEET -> DisplayModalBottomSheetEventSchema("open", on, events, "o", tiles, cancellable, fill, partial, sheet)
            }
        )
    }

    private fun TileScreen.window(): IntSize = onAllNodes(isRoot())[0].fetchSemanticsNode().size

    private fun TileScreen.top(id: String = "inside") = node(id).fetchSemanticsNode().positionOnScreen.y

    private fun TileScreen.width() = node("inside").fetchSemanticsNode().size.width

    private fun TileScreen.middle(): Color = pixels("inside").let { it.at(it.width / 2, it.height / 2) }

    private fun TileScreen.swipeInside(by: Float, millis: Long = 200) {
        node("inside").performTouchInput { swipe(center, center + Offset(0f, by), durationMillis = millis) }
        waitForIdle()
    }

    @Test
    fun theContainerHasItsColorAndItsElevation() = tileScreenTest {
        OverlayKind.entries.forEach { kind ->
            open(kind)
            assertSameColor(if (kind == OverlayKind.DIALOG) themeColor { surface } else themeColor { surfaceContainerLow }, middle(), "$kind by default")
            open(kind, looks = Looks(container = red))
            assertSameColor(Color.Red, middle(), "$kind")

            open(kind, looks = Looks(container = surface, elevation = ElevationSchema.Dp(0)))
            val flat = middle()
            assertSameColor(themeColor { surface }, flat, "$kind, flat")
            open(kind, looks = Looks(container = surface, elevation = ElevationSchema.Dp(12)))
            assertNotEquals(flat, middle(), "$kind, raised")
        }
    }

    @Test
    fun theContentHasItsColor() = tileScreenTest {
        fun TileScreen.ink() = pixels("inside").let { it.drawnOver(middleOf(it), 0 until it.width, 0 until it.height) }
        OverlayKind.entries.forEach { kind ->
            open(kind, text("inside", "Hello", 40), looks = Looks(shape = ShapeSchema.Rectangle))
            assertSameColor(themeColor { onSurface }, ink(), "$kind by default")
            open(kind, text("inside", "Hello", 40), looks = Looks(shape = ShapeSchema.Rectangle, content = red))
            assertReddish(ink(), "$kind")
        }
    }

    private fun middleOf(map: PixelMap) = map.at(map.width - 1, 0)

    @Test
    fun theShapeCutsItsCorners() = tileScreenTest {
        suspend fun corner(kind: OverlayKind, shape: ShapeSchema?): Color {
            open(kind, clear(300), looks = Looks(shape = shape, container = red))
            return pixels("inside").at(0, 0)
        }
        assertSameColor(Color.Red, corner(OverlayKind.DIALOG, null), "a dialog, whose padding is wider than its corner")
        assertNotEquals(Color.Red, corner(OverlayKind.DIALOG, ShapeSchema.RoundedCornerRectangle(RadiusSchema(140, 140, 140, 140))))
        sheets.forEach { kind ->
            assertNotEquals(Color.Red, corner(kind, null), "$kind by default")
            assertSameColor(Color.Red, corner(kind, ShapeSchema.Rectangle), "$kind")
        }
    }

    /** How wide the dialog around [tile] is, which is centered in the window with 24 of padding. */
    private suspend fun TileScreen.dialogAround(tile: TileSchema, platformWidth: Boolean): Float {
        open(OverlayKind.DIALOG, tile, platformWidth = platformWidth)
        return window().width - 2 * (node("inside").fetchSemanticsNode().positionOnScreen.x - 24)
    }

    @Test
    fun aDialogIsAsWideAsItsContentFrom280To560() = tileScreenTest {
        assertEquals(280f, dialogAround(block("inside", 40, 40), platformWidth = false))
        val widest = minOf(window().width, 560).toFloat()
        assertEquals(348f, dialogAround(block("inside", 300, 40), platformWidth = false))
        assertEquals(widest, dialogAround(clear(), platformWidth = false))
        assertEquals(widest.toInt() - 48, width())
        assertEquals(widest, dialogAround(block("inside", 900, 40), platformWidth = false))
    }

    @Test
    fun aDialogWithThePlatformWidthIgnoresItsContent() = tileScreenTest {
        val widths = listOf(block("inside", 40, 40), clear()).map { dialogAround(it, platformWidth = true) }
        assertEquals(widths.last(), widths.first())
        assertTrue(widths.first() > 280f, "was ${widths.first()}")
    }

    @Test
    fun aSheetIsAsWideAsToldOr400() = tileScreenTest {
        sheets.forEach { kind ->
            open(kind)
            assertEquals(minOf(window().width, 400), width(), "$kind")
            open(kind, sheet = SheetAppearanceSchema(maxWidth = 250))
            assertEquals(250, width(), "$kind")
        }
    }

    @Test
    fun theTopOfASheetHasAHandleASpaceOrNothing() = tileScreenTest {
        sheets.forEach { kind ->
            suspend fun top(handle: Boolean?, cancellable: Boolean): Float {
                open(kind, cancellable = cancellable, fill = true, sheet = SheetAppearanceSchema(dragHandle = handle))
                return top()
            }
            val bare = top(false, cancellable = true)
            assertEquals(bare, top(false, cancellable = false), "$kind")
            val withHandle = top(true, cancellable = false)
            assertTrue(withHandle > bare, "$kind")
            assertEquals(withHandle, top(null, cancellable = true), "$kind")
            assertEquals(bare + 44f, top(null, cancellable = false), "$kind")
        }
    }

    @Test
    fun aSheetIsAsTallAsItsContentOrTheWindow() = tileScreenTest {
        sheets.forEach { kind ->
            open(kind)
            val bottom = window().height
            assertTrue(top() >= bottom - 100f - 60f, "$kind at the bottom, was ${top()} of $bottom")
            open(kind, fill = true)
            assertTrue(top() < bottom / 4f, "$kind up to the top, was ${top()} of $bottom")
        }
    }

    @Test
    fun aSheetCanStopHalfwayFirst() = tileScreenTest {
        sheets.forEach { kind ->
            open(kind, fill = true)
            val expanded = top()
            open(kind, fill = true, partial = true)
            assertTrue(top() > window().height / 3f, "$kind, was ${top()}")
            swipeInside(-window().height / 3f, millis = 1000)
            assertEquals(expanded, top(), "$kind after a swipe up")
        }
    }

    @Test
    fun onlyTheScrimOfAModalSheetHasAColor() = tileScreenTest {
        fun TileScreen.cutCorner() = pixels("inside").at(0, 0)
        open(OverlayKind.MODAL_BOTTOM_SHEET, sheet = SheetAppearanceSchema(scrimColor = red, dragHandle = false))
        assertReddish(cutCorner(), "modal")
        open(OverlayKind.BOTTOM_SHEET, sheet = SheetAppearanceSchema(scrimColor = red, dragHandle = false))
        assertSameColor(themeColor { surface }, cutCorner(), "not modal")
    }

    @Test
    fun aCancellableOneIsClosedByTheUserInEachOfItsWays() = tileScreenTest {
        val outside: TileScreen.() -> Unit = { tapOutsidePopup(Offset(5f, 5f)); waitForIdle() }
        val back: TileScreen.() -> Unit = { goBack() }
        val swipe: TileScreen.() -> Unit = { swipeInside(300f) }
        val ways = mapOf(
            OverlayKind.DIALOG to mapOf("outside" to outside, "back" to back),
            OverlayKind.MODAL_BOTTOM_SHEET to mapOf("outside" to outside, "back" to back, "swipe" to swipe),
            OverlayKind.BOTTOM_SHEET to mapOf("back" to back, "swipe" to swipe)
        )
        ways.forEach { (kind, closings) ->
            closings.forEach { (name, close) ->
                open(kind)
                close()
                assertFalse(isShown("inside"), "$kind by $name")
                assertEquals<List<Pair<String, Any?>>>(listOf("dismissed" to null), harness.received, "$kind by $name")

                open(kind, cancellable = false)
                close()
                assertTrue(isShown("inside"), "$kind by $name, not cancellable")
                assertEquals(emptyList(), harness.ran, "$kind by $name, not cancellable")
            }
        }
    }

    @Test
    fun whatIsBehindASheetWorksOnlyWhenItIsNotModal() = tileScreenTest {
        open(OverlayKind.BOTTOM_SHEET)
        node("behind").performTouchInput { click(Offset(5f, 5f)) }
        waitForIdle()
        assertEquals(listOf("behind"), harness.ran)
        assertTrue(isShown("inside"))
    }

    private fun snackbar(appearance: SnackbarAppearanceSchema? = null) = DisplaySnackbarEventSchema(
        "snackbar", EventTriggers.onClick(), null, "Saved", DisplaySnackbarEventSchema.SnackbarDuration.Indefinite, "Undo", appearance
    )

    private fun TileScreen.textPixels(text: String) = onNodeWithText(text, useUnmergedTree = true).captureToImage().toPixelMap()

    private fun TileScreen.inkOf(text: String) = textPixels(text).let { it.drawnOver(middleOf(it), 0 until it.width, 0 until it.height) }

    @Test
    fun aSnackbarHasItsColors() = tileScreenTest {
        show(behind)
        run(snackbar())
        assertSameColor(themeColor { inverseSurface }, middleOf(textPixels("Saved")), "the container by default")
        assertSameColor(themeColor { inverseOnSurface }, inkOf("Saved"), "the message by default")
        assertSameColor(themeColor { inversePrimary }, inkOf("Undo"), "the action by default")

        val green = ColorSchema.Hex("#00FF00")
        val blue = ColorSchema.Hex("#0000FF")
        show(behind)
        run(snackbar(SnackbarAppearanceSchema(containerColor = red, contentColor = green, actionContentColor = blue)))
        assertSameColor(Color.Red, middleOf(textPixels("Saved")), "the container")
        inkOf("Saved").let { assertTrue(it.green > 0.6f && it.red < 0.4f, "the message was $it") }
        inkOf("Undo").let { assertTrue(it.blue > 0.6f && it.red < 0.4f, "the action was $it") }
    }

    @Test
    fun aSnackbarIsAtTheBottomOverTheOverlaysAndLeavesThemWorking() = tileScreenTest {
        open(OverlayKind.BOTTOM_SHEET, tile = block("inside", 100, 300, events = listOf(listener("inside", EventTriggers.onClick()))))
        run(snackbar())

        val message = onNodeWithText("Saved", useUnmergedTree = true).fetchSemanticsNode()
        val bottom = window().height - message.positionOnScreen.y - message.size.height
        assertTrue(bottom in 45f..70f, "it ends $bottom above the end")
        node("inside").performTouchInput { click(Offset(50f, 5f)) }
        waitForIdle()
        assertEquals(listOf("inside"), harness.ran)
    }

    @Test
    fun snackbarsWaitForEachOther() = tileScreenTest {
        show(behind)
        run(snackbar(), snackbar().copy(id = "second", message = "Sent"))
        fun shown() = listOf("Saved", "Sent").filter { onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        assertEquals(listOf("Saved"), shown())

        run(DismissSnackbarEventSchema("dismiss", EventTriggers.onClick(), null))
        assertEquals(listOf("Sent"), shown())
    }
}

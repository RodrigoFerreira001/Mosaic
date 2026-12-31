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
    fun theContainerHasTheColorOfItsKindUnlessAnotherIsGiven() = tileScreenTest {
        val defaults = given {
            mapOf(
                OverlayKind.DIALOG to themeColor { surface },
                OverlayKind.BOTTOM_SHEET to themeColor { surfaceContainerLow },
                OverlayKind.MODAL_BOTTOM_SHEET to themeColor { surfaceContainerLow }
            )
        }

        forEachCase(defaults) { (kind, default) ->
            given {
                open(kind)
                assertSameColor(default, middle(), "$kind by default")
            }

            whenever { open(kind, looks = Looks(container = red)) }

            then { assertSameColor(Color.Red, middle(), "$kind") }
        }
    }

    @Test
    fun theElevationTintsTheContainerOfEveryKind() = tileScreenTest {
        forEachCase(OverlayKind.entries) { kind ->
            given { open(kind, looks = Looks(container = surface, elevation = ElevationSchema.Dp(0))) }

            val flat = given { middle() }

            given { assertSameColor(themeColor { surface }, flat, "$kind, flat") }

            whenever { open(kind, looks = Looks(container = surface, elevation = ElevationSchema.Dp(12))) }

            then { assertNotEquals(flat, middle(), "$kind, raised") }
        }
    }

    @Test
    fun theContentHasItsColor() = tileScreenTest {
        fun TileScreen.ink() = pixels("inside").let { it.drawnOver(middleOf(it), 0 until it.width, 0 until it.height) }

        forEachCase(OverlayKind.entries) { kind ->
            given {
                open(kind, text("inside", "Hello", 40), looks = Looks(shape = ShapeSchema.Rectangle))
                assertSameColor(themeColor { onSurface }, ink(), "$kind by default")
            }

            whenever { open(kind, text("inside", "Hello", 40), looks = Looks(shape = ShapeSchema.Rectangle, content = red)) }

            then { assertReddish(ink(), "$kind") }
        }
    }

    private fun middleOf(map: PixelMap) = map.at(map.width - 1, 0)

    @Test
    fun theShapeCutsItsCorners() = tileScreenTest {
        suspend fun TileScreen.corner(kind: OverlayKind, shape: ShapeSchema?): Color {
            open(kind, clear(300), looks = Looks(shape = shape, container = red))
            return pixels("inside").at(0, 0)
        }

        case("a dialog, whose padding is wider than its default corner") {
            val (default, rounded) = whenever {
                listOf(null, ShapeSchema.RoundedCornerRectangle(RadiusSchema(140, 140, 140, 140))).map { corner(OverlayKind.DIALOG, it) }
            }

            then {
                assertSameColor(Color.Red, default, "by default")
                assertNotEquals(Color.Red, rounded)
            }
        }

        forEachCase(sheets) { kind ->
            val (default, rectangle) = whenever { listOf(null, ShapeSchema.Rectangle).map { corner(kind, it) } }

            then {
                assertNotEquals(Color.Red, default)
                assertSameColor(Color.Red, rectangle, "$kind")
            }
        }
    }

    /** How wide the dialog around [tile] is, which is centered in the window with 24 of padding. */
    private suspend fun TileScreen.dialogAround(tile: TileSchema, platformWidth: Boolean): Float {
        open(OverlayKind.DIALOG, tile, platformWidth = platformWidth)
        return window().width - 2 * (node("inside").fetchSemanticsNode().positionOnScreen.x - 24)
    }

    @Test
    fun aDialogIsAsWideAsItsContentFrom280To560() = tileScreenTest {
        val widest = given {
            dialogAround(block("inside", 40, 40), platformWidth = false)
            minOf(window().width, 560).toFloat()
        }

        forEachCase(mapOf(block("inside", 40, 40) to 280f, block("inside", 300, 40) to 348f, block("inside", 900, 40) to widest)) { (content, expected) ->
            val width = whenever { dialogAround(content, platformWidth = false) }

            then { assertEquals(expected, width) }
        }

        case("a content that fills it") {
            val width = whenever { dialogAround(clear(), platformWidth = false) }

            then {
                assertEquals(widest, width)
                assertEquals(widest.toInt() - 48, width())
            }
        }
    }

    @Test
    fun aDialogWithThePlatformWidthIgnoresItsContent() = tileScreenTest {
        val widths = whenever { listOf(block("inside", 40, 40), clear()).map { dialogAround(it, platformWidth = true) } }

        then {
            assertEquals(widths.last(), widths.first())
            assertTrue(widths.first() > 280f, "was ${widths.first()}")
        }
    }

    @Test
    fun aSheetIsAsWideAsToldOr400() = tileScreenTest {
        forEachCase(sheets) { kind ->
            given {
                open(kind)
                assertEquals(minOf(window().width, 400), width(), "$kind")
            }

            whenever { open(kind, sheet = SheetAppearanceSchema(maxWidth = 250)) }

            then { assertEquals(250, width(), "$kind") }
        }
    }

    @Test
    fun theTopOfASheetHasAHandleASpaceOrNothing() = tileScreenTest {
        forEachCase(sheets) { kind ->
            suspend fun TileScreen.top(handle: Boolean?, cancellable: Boolean): Float {
                open(kind, cancellable = cancellable, fill = true, sheet = SheetAppearanceSchema(dragHandle = handle))
                return top()
            }

            val bare = given { top(false, cancellable = true) }

            given { assertEquals(bare, top(false, cancellable = false), "$kind") }

            val withHandle = whenever { top(true, cancellable = false) }

            then {
                assertTrue(withHandle > bare, "$kind")
                assertEquals(withHandle, top(null, cancellable = true), "$kind")
                assertEquals(bare + 44f, top(null, cancellable = false), "$kind")
            }
        }
    }

    @Test
    fun aSheetIsAsTallAsItsContentOrTheWindow() = tileScreenTest {
        forEachCase(sheets) { kind ->
            given { open(kind) }

            val bottom = given { window().height }

            given { assertTrue(top() >= bottom - 100f - 60f, "$kind at the bottom, was ${top()} of $bottom") }

            whenever { open(kind, fill = true) }

            then { assertTrue(top() < bottom / 4f, "$kind up to the top, was ${top()} of $bottom") }
        }
    }

    @Test
    fun aSheetCanStopHalfwayFirst() = tileScreenTest {
        forEachCase(sheets) { kind ->
            given { open(kind, fill = true) }

            val expanded = given { top() }

            given {
                open(kind, fill = true, partial = true)
                assertTrue(top() > window().height / 3f, "$kind, was ${top()}")
            }

            whenever { swipeInside(-window().height / 3f, millis = 1000) }

            then { assertEquals(expanded, top(), "$kind after a swipe up") }
        }
    }

    @Test
    fun onlyTheScrimOfAModalSheetHasAColor() = tileScreenTest {
        fun TileScreen.cutCorner() = pixels("inside").at(0, 0)

        given {
            open(OverlayKind.MODAL_BOTTOM_SHEET, sheet = SheetAppearanceSchema(scrimColor = red, dragHandle = false))
            assertReddish(cutCorner(), "modal")
        }

        whenever { open(OverlayKind.BOTTOM_SHEET, sheet = SheetAppearanceSchema(scrimColor = red, dragHandle = false)) }

        then { assertSameColor(themeColor { surface }, cutCorner(), "not modal") }
    }

    @Test
    fun aCancellableOneIsClosedByTheUserInEachOfItsWays() = tileScreenTest {
        val outside: TileScreen.() -> Unit = given { { tapOutsidePopup(Offset(5f, 5f)); waitForIdle() } }

        val back: TileScreen.() -> Unit = given { { goBack() } }

        val swipe: TileScreen.() -> Unit = given { { swipeInside(300f) } }

        val ways = given {
            mapOf(
                OverlayKind.DIALOG to mapOf("outside" to outside, "back" to back),
                OverlayKind.MODAL_BOTTOM_SHEET to mapOf("outside" to outside, "back" to back, "swipe" to swipe),
                OverlayKind.BOTTOM_SHEET to mapOf("back" to back, "swipe" to swipe)
            )
        }

        forEachCase(ways) { (kind, closings) ->
            forEachCase(closings) { (name, close) ->
                given {
                    open(kind)
                    close()
                    assertFalse(isShown("inside"), "$kind by $name")
                    assertEquals<List<Pair<String, Any?>>>(listOf("dismissed" to null), harness.received, "$kind by $name")
                }

                whenever {
                    open(kind, cancellable = false)
                    close()
                }

                then {
                    assertTrue(isShown("inside"), "$kind by $name, not cancellable")
                    assertEquals(emptyList(), harness.ran, "$kind by $name, not cancellable")
                }
            }
        }
    }

    @Test
    fun whatIsBehindASheetWorksOnlyWhenItIsNotModal() = tileScreenTest {
        whenever {
            open(OverlayKind.BOTTOM_SHEET)
            node("behind").performTouchInput { click(Offset(5f, 5f)) }
            waitForIdle()
        }

        then {
            assertEquals(listOf("behind"), harness.ran)
            assertTrue(isShown("inside"))
        }
    }

    private fun snackbar(appearance: SnackbarAppearanceSchema? = null) = DisplaySnackbarEventSchema(
        "snackbar", EventTriggers.onClick(), null, "Saved", DisplaySnackbarEventSchema.SnackbarDuration.Indefinite, "Undo", appearance
    )

    private fun TileScreen.textPixels(text: String) = onNodeWithText(text, useUnmergedTree = true).captureToImage().toPixelMap()

    private fun TileScreen.inkOf(text: String) = textPixels(text).let { it.drawnOver(middleOf(it), 0 until it.width, 0 until it.height) }

    @Test
    fun aSnackbarHasItsColors() = tileScreenTest {
        given {
            show(behind)
            run(snackbar())
            assertSameColor(themeColor { inverseSurface }, middleOf(textPixels("Saved")), "the container by default")
            assertSameColor(themeColor { inverseOnSurface }, inkOf("Saved"), "the message by default")
            assertSameColor(themeColor { inversePrimary }, inkOf("Undo"), "the action by default")
        }

        val green = given { ColorSchema.Hex("#00FF00") }
        val blue = given { ColorSchema.Hex("#0000FF") }

        given { show(behind) }

        whenever { run(snackbar(SnackbarAppearanceSchema(containerColor = red, contentColor = green, actionContentColor = blue))) }

        then {
            assertSameColor(Color.Red, middleOf(textPixels("Saved")), "the container")
            inkOf("Saved").let { assertTrue(it.green > 0.6f && it.red < 0.4f, "the message was $it") }
            inkOf("Undo").let { assertTrue(it.blue > 0.6f && it.red < 0.4f, "the action was $it") }
        }
    }

    @Test
    fun aSnackbarIsAtTheBottomOverTheOverlaysAndLeavesThemWorking() = tileScreenTest {
        given {
            open(OverlayKind.BOTTOM_SHEET, tile = block("inside", 100, 300, events = listOf(listener("inside", EventTriggers.onClick()))))
            run(snackbar())
        }

        val message = given { onNodeWithText("Saved", useUnmergedTree = true).fetchSemanticsNode() }
        val bottom = given { window().height - message.positionOnScreen.y - message.size.height }

        given { assertTrue(bottom in 45f..70f, "it ends $bottom above the end") }

        whenever {
            node("inside").performTouchInput { click(Offset(50f, 5f)) }
            waitForIdle()
        }

        then { assertEquals(listOf("inside"), harness.ran) }
    }

    @Test
    fun snackbarsWaitForEachOther() = tileScreenTest {
        fun TileScreen.shown() = listOf("Saved", "Sent").filter { onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }

        given {
            show(behind)
            run(snackbar(), snackbar().copy(id = "second", message = "Sent"))
            assertEquals(listOf("Saved"), shown())
        }

        whenever { run(DismissSnackbarEventSchema("dismiss", EventTriggers.onClick(), null)) }

        then { assertEquals(listOf("Sent"), shown()) }
    }
}

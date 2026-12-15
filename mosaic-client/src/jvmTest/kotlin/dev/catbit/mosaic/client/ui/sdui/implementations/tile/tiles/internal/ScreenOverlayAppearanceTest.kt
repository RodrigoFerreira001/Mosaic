package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayDisplayCallbackHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DialogAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SnackbarAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.runBlocking
import org.koin.dsl.module
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ScreenOverlayAppearanceTest {

    private val container = Color(0xFF336699)
    private val scrim = Color(0xFF00FF00)

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private val koin = module {
        single { SystemBroadcastChannel() }
        single { OverlayDisplayCallbackHolder() }
    }

    private val marker = Color(0xFFFF00FF)

    private val content = BoxTileSchema(
        id = "content", tiles = persistentListOf(), events = null,
        style = StyleSchema(
            size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(60), SizeSchema.Behavior.Vertical.Fixed(30)),
            background = dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema.SolidColor(ColorSchema.Hex("#FF00FF"))
        ),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun screen(vararg overlays: Pair<String, ScreenTileSchema.StackableOverlay>) = ScreenTileSchema(
        id = "screen", tiles = persistentListOf(), events = null, navigationDrawerTiles = null,
        state = ScreenTileSchema.State.DISPLAYING, stackableOverlays = overlays.map { (id, overlay) -> ScreenTileSchema.OverlayEntry(id, overlay) }.toImmutableList()
    )

    private fun dialog(a: DialogAppearanceSchema?) =
        "d" to ScreenTileSchema.StackableOverlay.Dialog(persistentListOf(content), true, false, false, a)

    private fun modal(a: SheetAppearanceSchema?, cancellable: Boolean = true) =
        "m" to ScreenTileSchema.StackableOverlay.ModalBottomSheet(persistentListOf(content), cancellable, false, true, false, a)

    private fun ComposeUiTest.show(screen: ScreenTileSchema, channel: ScreenTilesBroadcastChannel = ScreenTilesBroadcastChannel()) =
        renderTile(ScreenTileRenderer, screen, childRenderers = childRenderers, density = 1f, koinModule = koin, broadcastChannel = channel)

    private fun ComposeUiTest.shot(): PixelMap {
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        return onAllNodes(isRoot())[0].captureToImage().toPixelMap()
    }

    private fun PixelMap.count(color: Color): Int {
        var n = 0
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) n++
        return n
    }

    @Test
    fun theDialogSurfaceTakesItsContainerColorAndAnUntouchedOneDoesNot() {
        runComposeUiTest {
            show(screen(dialog(DialogAppearanceSchema(containerColor = ColorSchema.Hex("#336699")))))
            assertTrue(shot().count(container) > 200)
        }
        runComposeUiTest {
            show(screen(dialog(null)))
            assertEquals(0, shot().count(container))
        }
    }

    @Test
    fun theDialogShapeChangesTheCorners() {
        fun corner(shape: dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema?): Int {
            var n = 0
            runComposeUiTest {
                show(screen(dialog(DialogAppearanceSchema(shape = shape, containerColor = ColorSchema.Hex("#336699")))))
                n = shot().count(container)
            }
            return n
        }

        assertTrue(corner(dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema.Rectangle) > corner(null))
    }

    @Test
    fun aModalSheetTakesItsContainerAndItsScrimColors() = runComposeUiTest {
        show(screen(modal(SheetAppearanceSchema(containerColor = ColorSchema.Hex("#336699"), scrimColor = ColorSchema.Hex("#00FF00")))))
        val map = shot()

        assertTrue(map.count(container) > 200, "sheet color")
        assertTrue(map.count(scrim) > 200 || map.count(Color(0.0f, 1.0f, 0.0f, 0.32f).compositeOver(Color.White)) > 200, "scrim color")
    }

    @Test
    fun theThreeDragHandleValuesBehaveAsTheRuleSays() {
        fun contentTop(handle: Boolean?, cancellable: Boolean): Float {
            var top = 0f
            runComposeUiTest {
                show(screen(modal(SheetAppearanceSchema(dragHandle = handle), cancellable)))
                mainClock.advanceTimeBy(1_500)
                waitForIdle()
                val map = onAllNodes(isRoot())[0].captureToImage().toPixelMap()
                var firstRow = -1
                for (y in 0 until map.height) {
                    if ((0 until map.width).any { map.at(it, y) == marker }) { firstRow = y; break }
                }
                top = firstRow.toFloat()
            }
            return top
        }

        val noHandle = contentTop(false, cancellable = true)
        val handle = contentTop(true, cancellable = false)
        val spacerWhenLocked = contentTop(null, cancellable = false)
        val handleWhenCancellable = contentTop(null, cancellable = true)

        assertTrue(noHandle < handle, "no handle $noHandle, handle $handle")
        assertEquals(handleWhenCancellable, contentTop(true, cancellable = true))
        assertTrue(spacerWhenLocked > noHandle, "a locked sheet keeps its 44dp spacer")
    }

    @Test
    fun aStyledSnackbarTakesItsColorAndAnUntouchedOneDoesNot() {
        fun count(appearance: SnackbarAppearanceSchema?): Int {
            var n = 0
            runComposeUiTest {
                val channel = ScreenTilesBroadcastChannel()
                show(screen(), channel)
                runBlocking { channel.broadcast(ScreenTileScreenTilesBroadcastData.DisplaySnackbar(message = "Hello", appearance = appearance)) }
                n = shot().count(container)
            }
            return n
        }

        assertTrue(count(SnackbarAppearanceSchema(containerColor = ColorSchema.Hex("#336699"))) > 200)
        assertEquals(0, count(null))
    }

}

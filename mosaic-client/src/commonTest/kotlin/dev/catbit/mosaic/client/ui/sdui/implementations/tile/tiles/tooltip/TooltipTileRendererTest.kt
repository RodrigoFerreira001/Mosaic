package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.tooltip

import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import kotlinx.coroutines.test.TestResult
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip.TooltipTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TooltipTileRendererTest : PlatformUiTest() {

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private val anchor = BoxTileSchema(
        id = "anchor", tiles = persistentListOf(), events = null,
        style = StyleSchema(size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(80), SizeSchema.Behavior.Vertical.Fixed(80))),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun tooltip(
        withDismissEvent: Boolean = false,
        enableUserInput: Boolean? = null,
        tonalElevation: ElevationSchema? = null,
        shadowElevation: ElevationSchema? = null,
        focusable: Boolean? = null,
        hasAction: Boolean? = null
    ) = TooltipTileSchema(
        id = "tip",
        events = if (withDismissEvent) persistentListOf(TriggerEventEventSchema("dismiss", EventTriggers.onTooltipDismiss(), null, "target")) else null,
        style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        tiles = persistentListOf(anchor), text = "Hint", position = TooltipTileSchema.Position.BELOW,
        spacing = null, showCaret = false, maxWidth = null, shape = null, contentColor = null, containerColor = null,
        tonalElevation = tonalElevation, shadowElevation = shadowElevation, focusable = focusable,
        enableUserInput = enableUserInput, hasAction = hasAction
    )

    private suspend fun ComposeUiTest.show(tile: TooltipTileSchema, received: MutableList<UIEvent> = mutableListOf()) =
        renderTile(TooltipTileRenderer, tile, onEvent = { received += it }, childRenderers = childRenderers, density = 1f)

    private fun tooltipTest(block: suspend TileSwitcher<TooltipTileSchema>.(received: MutableList<UIEvent>) -> Unit): TestResult {
        val received = mutableListOf<UIEvent>()
        return tileTest(TooltipTileRenderer, onEvent = { received += it }, childRenderers = childRenderers, density = 1f) {
            block(received)
        }
    }

    private fun ComposeUiTest.longPressAnchor() {
        onAllNodes(isRoot())[0].performTouchInput { longClick(Offset(48f, 48f)) }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
    }

    @Test
    fun aLongPressShowsTheTooltipByDefault() = runComposeUiTest {
        show(tooltip())
        longPressAnchor()

        onAllNodesWithText("Hint").assertCountEquals(1)
    }

    @Test
    fun disablingUserInputKeepsTheTooltipHidden() = runComposeUiTest {
        show(tooltip(enableUserInput = false))
        longPressAnchor()

        onAllNodesWithText("Hint").assertCountEquals(0)
    }

    @Test
    fun tappingOutsideAShownTooltipFiresTheDismissTriggerOnlyWhenDeclared() = tooltipTest { received ->
        suspend fun dismissals(declared: Boolean): Int {
            received.clear()
            show(tooltip(withDismissEvent = declared))
            longPressAnchor()
            tapOutsidePopup(Offset(400f, 400f))
            mainClock.advanceTimeBy(500)
            waitForIdle()
            return received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().sumOf { holder -> holder.events.count { it.id == "dismiss" } }
        }

        assertEquals(1, dismissals(true))
        assertEquals(0, dismissals(false))
    }

    @Test
    fun theElevationsAndTheOtherFlagsAreAcceptedWithoutChangingTheAnchor() = runComposeUiTest {
        show(tooltip(tonalElevation = ElevationSchema.Dp(2), shadowElevation = ElevationSchema.Dp(4), focusable = true, hasAction = true))
        longPressAnchor()

        onAllNodesWithText("Hint").assertCountEquals(1)
    }
}

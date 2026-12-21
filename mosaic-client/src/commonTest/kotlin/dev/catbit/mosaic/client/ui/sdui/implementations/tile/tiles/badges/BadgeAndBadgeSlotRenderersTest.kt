package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.badges

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.badges.badge.BadgeTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.badges.badge.BadgeTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_button.IconButtonTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_button.IconButtonTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.badges.BadgeTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BadgeAndBadgeSlotRenderersTest : PlatformUiTest() {

    private val red = Color(0xFFFF0000)
    private val green = Color(0xFF00FF00)

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BadgeTileSchema::class to BadgeTileRenderer)

    private fun badge(id: String = "badge", content: String? = null, container: ColorSchema? = ColorSchema.Hex("#FF0000"), contentColor: ColorSchema? = null) =
        BadgeTileSchema(
            id = id, events = null, style = wrapStyle, searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE, content = content,
            containerColor = container, contentColor = contentColor
        )

    private fun icon(badge: TileSchema? = null) = IconTileSchema(
        id = "icon", events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = "mail", size = 48),
        contentDescription = "host", badge = badge
    )

    private fun iconButton(badge: TileSchema? = null, withEvent: Boolean = true) = IconButtonTileSchema(
        id = "button",
        events = if (withEvent) persistentListOf(TriggerEventEventSchema("click", EventTriggers.onClick(), null, "target")) else null,
        style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        icon = IconSchema(name = "mail", size = 48), enabled = true, badge = badge
    )

    private suspend fun <T : TileSchema> ComposeUiTest.render(renderer: TileRenderer<T>, tile: T, onEvent: (UIEvent) -> Unit = {}) =
        renderTile(renderer, tile, onEvent = onEvent, childRenderers = childRenderers, density = 1f)

    private fun ComposeUiTest.pixels(): PixelMap = onRoot().captureToImage().toPixelMap()

    private fun PixelMap.bounds(color: Color): IntArray? {
        var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) {
            left = minOf(left, x); top = minOf(top, y); right = maxOf(right, x); bottom = maxOf(bottom, y)
        }
        return if (right < 0) null else intArrayOf(left, top, right, bottom)
    }

    @Test
    fun theBadgeTakesItsContainerColorAndItsContentColor() = runComposeUiTest {
        render(BadgeTileRenderer, badge(content = "88", contentColor = ColorSchema.Hex("#00FF00")))
        val map = pixels()

        assertNotNull(map.bounds(red))
        assertNotNull(map.bounds(green))
    }

    @Test
    fun aBadgeWithNoColorsKeepsTheDefaultContainerColor() = runComposeUiTest {
        render(BadgeTileRenderer, badge(container = null))

        assertNull(pixels().bounds(red))
    }

    @Test
    fun theBadgeIsDrawnAtTheTopEndOfAnIcon() = runComposeUiTest {
        render(IconTileRenderer, icon(badge("badge")))
        val b = assertNotNull(pixels().bounds(red))

        assertTrue((b[0] + b[2]) / 2 > 8 + 24, "badge is in the right half: ${b.toList()}")
        assertTrue((b[1] + b[3]) / 2 < 8 + 24, "badge is in the top half: ${b.toList()}")
    }

    @Test
    fun theBadgeDoesNotChangeTheSizeOrPositionOfTheIcon() = runComposeUiTest {
        val show = render(IconTileRenderer, icon())
        val plain = onNodeWithContentDescription("host").fetchSemanticsNode().boundsInRoot

        show(icon(badge("badge")))

        assertEquals(plain, onNodeWithContentDescription("host").fetchSemanticsNode().boundsInRoot)
    }

    @Test
    fun theBadgeIsDrawnOnAnIconButtonAndTheButtonStillFires() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val show = render(IconButtonTileRenderer, iconButton(badge(content = "9")), onEvent = { received += it })
        assertNotNull(pixels().bounds(red))

        show(iconButton())
        assertNull(pixels().bounds(red))

        show(iconButton(badge("badge")))
        onNode(hasClickAction()).performClick()
        assertTrue(received.isNotEmpty())
    }

    @Test
    fun theIconAndIconButtonHoldersKeepAndReturnTheirBadge() {
        val scope = BuilderScope(
            tileHolderBuilderManager = TileHolderBuilderManager(
                mapOf(
                    IconTileSchema::class to IconTileHolderBuilder,
                    IconButtonTileSchema::class to IconButtonTileHolderBuilder,
                    BadgeTileSchema::class to BadgeTileHolderBuilder
                )
            ),
            eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
            serializer = MosaicSerializer(),
            koinScope = koinApplication { }.koin.createScope<Any>("badge-slot-holder-test")
        )

        val iconHolder = with(scope) { with(IconTileHolderBuilder) { build(icon(badge("iconBadge"))) } }
        val buttonHolder = with(scope) { with(IconButtonTileHolderBuilder) { build(iconButton(badge("buttonBadge"), withEvent = false)) } }

        assertEquals("iconBadge", iconHolder.get().badge?.id)
        assertEquals("iconBadge", iconHolder.getTileHolder("iconBadge")?.id)
        assertEquals("buttonBadge", buttonHolder.get().badge?.id)
        assertEquals("buttonBadge", buttonHolder.getTileHolder("buttonBadge")?.id)
        assertNull(with(scope) { with(IconTileHolderBuilder) { build(icon()) } }.get().badge)
    }
}

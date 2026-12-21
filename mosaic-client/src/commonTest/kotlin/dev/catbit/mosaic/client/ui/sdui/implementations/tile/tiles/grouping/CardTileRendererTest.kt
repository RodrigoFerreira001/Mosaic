package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import kotlinx.coroutines.test.TestResult
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.card.CardTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CardTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CardTileRendererTest : PlatformUiTest() {

    private val container = Color(0xFF336699)
    private val red = Color(0xFFFF0000)
    private val white = Color.White

    private val cardStyle = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Fixed(100),
            height = SizeSchema.Behavior.Vertical.Fixed(100)
        )
    )

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private fun events(vararg triggers: EventTrigger): List<EventSchema> =
        triggers.mapIndexed { index, trigger -> TriggerEventEventSchema("e$index", trigger, null, "target") }

    private fun card(
        kind: CardTileSchema.Kind = CardTileSchema.Kind.DEFAULT,
        list: List<EventSchema> = emptyList(),
        children: List<TileSchema> = emptyList(),
        shape: ShapeSchema? = null,
        colors: CardColorsSchema? = CardColorsSchema(containerColor = ColorSchema.Hex("#336699")),
        border: BorderStrokeSchema? = null,
        enabled: Boolean? = null
    ) = CardTileSchema(
        id = "card",
        tiles = persistentListOf(*children.toTypedArray()),
        events = persistentListOf(*list.toTypedArray()),
        style = cardStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        kind = kind,
        shape = shape,
        colors = colors,
        border = border,
        enabled = enabled
    )

    private fun cardTest(block: suspend TileSwitcher<CardTileSchema>.(received: MutableList<UIEvent>) -> Unit): TestResult {
        val received = mutableListOf<UIEvent>()
        return tileTest(CardTileRenderer, onEvent = { received += it }, childRenderers = childRenderers, density = 1f) { block(received) }
    }

    private suspend fun TileSwitcher<CardTileSchema>.pixels(tile: CardTileSchema) = withTile(tile) { onRoot().captureToImage().toPixelMap() }

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    @Test
    fun aCardWithoutEventsHasNoClickAction() = cardTest {
        CardTileSchema.Kind.entries.forEach { kind ->
            show(card(kind))
            onAllNodes(hasClickAction()).assertCountEquals(0)
            waitForIdle()
        }
    }

    @Test
    fun aTapFiresOnClickOnEveryKind() = cardTest { received ->
        CardTileSchema.Kind.entries.forEach { kind ->
            received.clear()
            val onClick = events(EventTriggers.onClick())

            show(card(kind, onClick))
            onNode(hasClickAction()).performClick()
            waitForIdle()

            assertEquals(onClick, fired(received), kind.name)
        }
    }

    @Test
    fun aCardWithOnlyOnLongPressFiresOnALongPressAndNotOnATap() = cardTest { received ->
        CardTileSchema.Kind.entries.forEach { kind ->
            received.clear()
            val onLongPress = events(EventTriggers.onLongPress())

            show(card(kind, onLongPress))
            onNode(hasClickAction()).performClick()
            assertTrue(fired(received).isEmpty(), "tap on $kind")
            onNode(hasClickAction()).performTouchInput { longClick() }
            waitForIdle()

            assertEquals(onLongPress, fired(received), kind.name)
        }
    }

    @Test
    fun aCardWithBothEventsFiresEachOnItsOwnGesture() = cardTest { received ->
        val both = events(EventTriggers.onClick(), EventTriggers.onLongPress())

        show(card(list = both))
        onNode(hasClickAction()).performClick()
        assertEquals(listOf(both[0]), fired(received))
        onNode(hasClickAction()).performTouchInput { longClick() }
        waitForIdle()

        assertEquals(listOf(both[0], both[1]), fired(received))
    }

    @Test
    fun aDisabledCardFiresNeitherGesture() = cardTest { received ->
        listOf(events(EventTriggers.onClick()), events(EventTriggers.onLongPress())).forEach { list ->
            received.clear()

            show(card(list = list, enabled = false))
            onRoot().performTouchInput { click() }
            onRoot().performTouchInput { longClick() }
            waitForIdle()

            assertTrue(fired(received).isEmpty(), list.toString())
        }
    }

    @Test
    fun theContainerColorOfEachKindIsTheOverriddenOne() = cardTest {
        CardTileSchema.Kind.entries.forEach { kind ->
            with(pixels(card(kind))) { assertEquals(container, at(58, 58), kind.name) }
        }
    }

    @Test
    fun aCardWithoutColorsKeepsTheDefaultOfItsKind() = cardTest {
        with(pixels(card(colors = null))) { assertNotEquals(container, at(58, 58)) }
    }

    @Test
    fun aRectangleShapeKeepsTheCornerPixelAndTheDefaultRoundsIt() = cardTest {
        with(pixels(card(shape = ShapeSchema.Rectangle))) { assertEquals(container, at(8, 8)) }
        with(pixels(card())) { assertEquals(white, at(8, 8)) }
    }

    @Test
    fun theOutlinedCardDrawsTheGivenBorderAndTheElevatedOneIgnoresIt() = cardTest {
        val border = BorderStrokeSchema(ColorSchema.Hex("#FF0000"), 4)

        with(pixels(card(CardTileSchema.Kind.OUTLINED, shape = ShapeSchema.Rectangle, border = border))) {
            assertEquals(red, at(10, 58))
        }
        with(pixels(card(CardTileSchema.Kind.ELEVATED, shape = ShapeSchema.Rectangle, border = border))) {
            assertEquals(container, at(10, 58))
        }
    }

    @Test
    fun theCardStillGivesItsChildrenAColumnScope() = cardTest {
        fun swatch(id: String, height: SizeSchema.Behavior.Vertical, color: Color) = BoxTileSchema(
            id = id,
            tiles = persistentListOf(),
            events = null,
            style = StyleSchema(
                size = SizeSchema(width = SizeSchema.Behavior.Horizontal.Fixed(20), height = height),
                background = BackgroundSchema.SolidColor(color = ColorSchema.Hex("#FF0000"))
            ),
            searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE,
            alignment = AlignmentSchema.TwoDimensional.Center
        )

        val tile = card(
            colors = null,
            children = listOf(swatch("weighted", SizeSchema.Behavior.Vertical.Weight(1f), red))
        )

        with(pixels(tile)) {
            var top = Int.MAX_VALUE
            var bottom = -1
            for (y in 0 until height) for (x in 0 until width) if (at(x, y) == red) {
                top = minOf(top, y)
                bottom = maxOf(bottom, y)
            }
            assertTrue(bottom - top + 1 > 90, "weighted child is ${bottom - top + 1}dp tall")
        }
    }
}

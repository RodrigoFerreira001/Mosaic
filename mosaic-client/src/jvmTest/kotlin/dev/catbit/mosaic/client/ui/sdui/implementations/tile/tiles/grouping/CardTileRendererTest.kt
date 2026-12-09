package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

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
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.card.CardTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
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
class CardTileRendererTest {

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

    private fun ComposeUiTest.show(tile: CardTileSchema, received: MutableList<UIEvent> = mutableListOf()) =
        renderTile(CardTileRenderer, tile, onEvent = { received += it }, childRenderers = childRenderers, density = 1f)

    private fun pixels(tile: CardTileSchema, check: PixelMap.() -> Unit) = runComposeUiTest {
        show(tile)
        onRoot().captureToImage().toPixelMap().check()
    }

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    @Test
    fun aCardWithoutEventsHasNoClickAction() {
        CardTileSchema.Kind.entries.forEach { kind ->
            runComposeUiTest {
                show(card(kind))
                onAllNodes(hasClickAction()).assertCountEquals(0)
            }
        }
    }

    @Test
    fun aTapFiresOnClickOnEveryKind() {
        CardTileSchema.Kind.entries.forEach { kind ->
            val received = mutableListOf<UIEvent>()
            val onClick = events(EventTriggers.onClick())

            runComposeUiTest {
                show(card(kind, onClick), received)
                onNode(hasClickAction()).performClick()
            }

            assertEquals(onClick, fired(received), kind.name)
        }
    }

    @Test
    fun aCardWithOnlyOnLongPressFiresOnALongPressAndNotOnATap() {
        CardTileSchema.Kind.entries.forEach { kind ->
            val received = mutableListOf<UIEvent>()
            val onLongPress = events(EventTriggers.onLongPress())

            runComposeUiTest {
                show(card(kind, onLongPress), received)
                onNode(hasClickAction()).performClick()
                assertTrue(fired(received).isEmpty(), "tap on $kind")
                onNode(hasClickAction()).performTouchInput { longClick() }
            }

            assertEquals(onLongPress, fired(received), kind.name)
        }
    }

    @Test
    fun aCardWithBothEventsFiresEachOnItsOwnGesture() {
        val received = mutableListOf<UIEvent>()
        val both = events(EventTriggers.onClick(), EventTriggers.onLongPress())

        runComposeUiTest {
            show(card(list = both), received)
            onNode(hasClickAction()).performClick()
            assertEquals(listOf(both[0]), fired(received))
            onNode(hasClickAction()).performTouchInput { longClick() }
        }

        assertEquals(listOf(both[0], both[1]), fired(received))
    }

    @Test
    fun aDisabledCardFiresNeitherGesture() {
        listOf(events(EventTriggers.onClick()), events(EventTriggers.onLongPress())).forEach { list ->
            val received = mutableListOf<UIEvent>()

            runComposeUiTest {
                show(card(list = list, enabled = false), received)
                onRoot().performTouchInput { click() }
                onRoot().performTouchInput { longClick() }
            }

            assertTrue(fired(received).isEmpty(), list.toString())
        }
    }

    @Test
    fun theContainerColorOfEachKindIsTheOverriddenOne() {
        CardTileSchema.Kind.entries.forEach { kind ->
            pixels(card(kind)) { assertEquals(container, at(58, 58), kind.name) }
        }
    }

    @Test
    fun aCardWithoutColorsKeepsTheDefaultOfItsKind() {
        pixels(card(colors = null)) { assertNotEquals(container, at(58, 58)) }
    }

    @Test
    fun aRectangleShapeKeepsTheCornerPixelAndTheDefaultRoundsIt() {
        pixels(card(shape = ShapeSchema.Rectangle)) { assertEquals(container, at(8, 8)) }
        pixels(card()) { assertEquals(white, at(8, 8)) }
    }

    @Test
    fun theOutlinedCardDrawsTheGivenBorderAndTheElevatedOneIgnoresIt() {
        val border = BorderStrokeSchema(ColorSchema.Hex("#FF0000"), 4)

        pixels(card(CardTileSchema.Kind.OUTLINED, shape = ShapeSchema.Rectangle, border = border)) {
            assertEquals(red, at(10, 58))
        }
        pixels(card(CardTileSchema.Kind.ELEVATED, shape = ShapeSchema.Rectangle, border = border)) {
            assertEquals(container, at(10, 58))
        }
    }

    @Test
    fun theCardStillGivesItsChildrenAColumnScope() {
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

        pixels(tile) {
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

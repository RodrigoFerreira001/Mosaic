package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list

import dev.catbit.mosaic.client.test.support.anyTileRenderer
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
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.list_item.ListItemTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.list_item.ListItemTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.segmented_list_item.SegmentedListItemTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.segmented_list_item.SegmentedListItemTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.ListItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ListItemRenderersTest : PlatformUiTest() {

    private val red = Color(0xFFFF0000)
    private val green = Color(0xFF00FF00)
    private val blue = Color(0xFF0000FF)
    private val cyan = Color(0xFF00FFFF)
    private val magenta = Color(0xFFFF00FF)
    private val container = Color(0xFF336699)
    private val white = Color.White

    private val itemStyle = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(300), SizeSchema.Behavior.Vertical.Wrap)
    )

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private fun swatch(id: String, hex: String) = BoxTileSchema(
        id = id, tiles = persistentListOf(), events = null,
        style = StyleSchema(
            size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(24), SizeSchema.Behavior.Vertical.Fixed(24)),
            background = BackgroundSchema.SolidColor(color = ColorSchema.Hex(hex))
        ),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun events(vararg triggers: EventTrigger): List<EventSchema> =
        triggers.mapIndexed { index, trigger -> TriggerEventEventSchema("e$index", trigger, null, "target") }

    private fun listItem(
        list: List<EventSchema> = emptyList(),
        allSlots: Boolean = false,
        colors: ListItemColorsSchema? = null,
        shapes: ListItemShapesSchema? = null,
        enabled: Boolean? = null,
        selected: Boolean? = null,
        checked: Boolean? = null
    ) = ListItemTileSchema(
        id = "item", events = persistentListOf(*list.toTypedArray()), style = itemStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, headline = swatch("headline", "#0000FF"),
        overline = swatch("overline", "#00FFFF").takeIf { allSlots }, supporting = swatch("supporting", "#FF00FF").takeIf { allSlots },
        leading = swatch("leading", "#FF0000").takeIf { allSlots }, trailing = swatch("trailing", "#00FF00").takeIf { allSlots },
        colors = colors, shapes = shapes, enabled = enabled, selected = selected, checked = checked
    )

    private fun segmented(
        list: List<EventSchema> = emptyList(),
        colors: ListItemColorsSchema? = null,
        shapes: ListItemShapesSchema = ListItemShapesSchema(),
        enabled: Boolean? = null,
        selected: Boolean? = null,
        checked: Boolean? = null
    ) = SegmentedListItemTileSchema(
        id = "segmented", events = persistentListOf(*list.toTypedArray()), style = itemStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, headline = swatch("headline", "#0000FF"),
        shapes = shapes, colors = colors, enabled = enabled, selected = selected, checked = checked
    )

    private val renderers = childRenderers + mapOf(
        ListItemTileSchema::class to ListItemTileRenderer,
        SegmentedListItemTileSchema::class to SegmentedListItemTileRenderer
    )

    private fun listTest(block: suspend TileSwitcher<TileSchema>.(received: MutableList<UIEvent>) -> Unit): TestResult {
        val received = mutableListOf<UIEvent>()
        return tileTest(anyTileRenderer, onEvent = { received += it }, childRenderers = renderers, density = 1f) { block(received) }
    }

    private suspend fun TileSwitcher<TileSchema>.pixels(tile: TileSchema) = withTile(tile) { onRoot().captureToImage().toPixelMap() }

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    private fun PixelMap.bounds(color: Color): IntArray? {
        var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) {
            left = minOf(left, x); top = minOf(top, y); right = maxOf(right, x); bottom = maxOf(bottom, y)
        }
        return if (right < 0) null else intArrayOf(left, top, right, bottom)
    }

    private suspend fun TileSwitcher<TileSchema>.act(
        tile: TileSchema,
        received: MutableList<UIEvent>,
        gesture: ComposeUiTest.() -> Unit
    ): List<EventSchema> {
        received.clear()
        show(tile)
        gesture()
        waitForIdle()
        return fired(received)
    }

    private suspend fun TileSwitcher<TileSchema>.tap(tile: TileSchema, received: MutableList<UIEvent>) =
        act(tile, received) { onNode(hasClickAction()).performClick() }

    @Test
    fun everySlotIsPlacedWhereComposePutsIt() = listTest { received ->
        with(pixels(listItem(allSlots = true))) {
            val leading = assertNotNull(bounds(red))
            val trailing = assertNotNull(bounds(green))
            val headline = assertNotNull(bounds(blue))
            val overline = assertNotNull(bounds(cyan))
            val supporting = assertNotNull(bounds(magenta))
            assertTrue(leading[2] < headline[0] && headline[2] < trailing[0], "start, middle, end")
            assertTrue(overline[3] < headline[1] && headline[3] < supporting[1], "overline, headline, supporting")
        }
    }

    @Test
    fun aSlotLeftOutTakesNoSpace() = listTest { received ->
        var headlineOnly = 0
        var withSlots = 0
        with(pixels(listItem())) { headlineOnly = height }
        with(pixels(listItem(allSlots = true))) { withSlots = height }

        assertTrue(headlineOnly < withSlots, "$headlineOnly < $withSlots")
    }

    @Test
    fun theContainerColorIsAppliedOnEveryForm() = listTest { received ->
        val colors = ListItemColorsSchema(containerColor = ColorSchema.Hex("#336699"))

        with(pixels(listItem(colors = colors))) { assertEquals(container, at(9, 9)) }
        with(pixels(listItem(list = events(EventTriggers.onClick()), colors = colors))) { assertEquals(container, at(9, 9)) }
        with(pixels(segmented(colors = colors))) { assertEquals(container, at(9, 9)) }
    }

    @Test
    fun aColorLeftOutKeepsTheDefaultAndTheStateColorsApply() = listTest { received ->
        var plain: Color? = null
        with(pixels(listItem(list = events(EventTriggers.onClick())))) { plain = at(9, 9) }
        with(pixels(listItem(list = events(EventTriggers.onClick()), colors = ListItemColorsSchema()))) { assertEquals(plain, at(9, 9)) }
        with(pixels(
            listItem(list = events(EventTriggers.onClick()), enabled = false, colors = ListItemColorsSchema(disabledContainerColor = ColorSchema.Hex("#FF0000")))
        )) { assertEquals(red, at(9, 9)) }
        with(pixels(listItem(selected = true, colors = ListItemColorsSchema(selectedContainerColor = ColorSchema.Hex("#00FF00"))))) {
            assertEquals(green, at(250, 20))
        }
    }

    @Test
    fun theShapesDecideTheCornersAndTheSelectedShape() = listTest { received ->
        val colors = ListItemColorsSchema(containerColor = ColorSchema.Hex("#336699"), selectedContainerColor = ColorSchema.Hex("#336699"))
        val shapes = ListItemShapesSchema(shape = ShapeSchema.Circle, selectedShape = ShapeSchema.Rectangle)

        with(pixels(listItem(list = events(EventTriggers.onClick()), colors = colors, shapes = shapes))) { assertEquals(white, at(8, 8)) }
        with(pixels(listItem(selected = true, colors = colors, shapes = shapes))) { assertEquals(container, at(8, 8)) }
        with(pixels(segmented(colors = colors, shapes = ListItemShapesSchema(shape = ShapeSchema.Circle)))) { assertEquals(white, at(8, 8)) }
    }

    @Test
    fun theStableFormHasNoClickActionAndShowsNoRipple() = listTest {
        show(listItem(allSlots = true))
        onAllNodes(hasClickAction()).assertCountEquals(0)
    }

    @Test
    fun aClickableRowFiresOnClickAndOnLongPress() = listTest { received ->
        val onClick = events(EventTriggers.onClick())
        val onLongPress = events(EventTriggers.onLongPress())

        assertEquals(onClick, tap(listItem(onClick), received))
        assertEquals(onLongPress, act(listItem(onLongPress), received) { onNode(hasClickAction()).performTouchInput { longClick() } })
    }

    @Test
    fun aSelectableRowFiresOnClick() = listTest { received ->
        val onClick = events(EventTriggers.onClick())

        assertEquals(onClick, tap(listItem(onClick, selected = true), received))
    }

    @Test
    fun aToggleableRowFiresTheCheckTriggersAndCheckedWinsOverSelected() = listTest { received ->
        val list = events(EventTriggers.onCheck(), EventTriggers.onUncheck(), EventTriggers.onCheckChanged(), EventTriggers.onClick())

        assertEquals(listOf(list[0], list[2]), tap(listItem(list, checked = false), received))
        assertEquals(listOf(list[1], list[2]), tap(listItem(list, checked = true), received))
        assertEquals(listOf(list[0], list[2]), tap(listItem(list, selected = true, checked = false), received))
    }

    @Test
    fun aDisabledRowFiresNothing() = listTest { received ->
        val list = events(EventTriggers.onClick(), EventTriggers.onCheck(), EventTriggers.onCheckChanged())

        listOf(listItem(list, enabled = false), listItem(list, enabled = false, selected = true), listItem(list, enabled = false, checked = false))
            .forEach { assertTrue(tap(it, received).isEmpty()) }
    }

    @Test
    fun theSegmentedRowFiresItsTriggersAndAnEventlessOneDoesNothing() = listTest { received ->
        val onClick = events(EventTriggers.onClick())
        val toggle = events(EventTriggers.onCheck(), EventTriggers.onCheckChanged())

        assertEquals(onClick, tap(segmented(onClick), received))
        assertEquals(onClick, tap(segmented(onClick, selected = true), received))
        assertEquals(toggle, tap(segmented(toggle, checked = false), received))
        assertTrue(tap(segmented(), received).isEmpty())
        assertTrue(tap(segmented(onClick, enabled = false), received).isEmpty())
    }

    @Test
    fun theHolderKeepsTheSlotsFindsThemByIdAndReflectsAnUpdate() {
        val scope = BuilderScope(
            tileHolderBuilderManager = TileHolderBuilderManager(
                mapOf(
                    ListItemTileSchema::class to ListItemTileHolderBuilder,
                    SegmentedListItemTileSchema::class to SegmentedListItemTileHolderBuilder,
                    BoxTileSchema::class to BoxTileHolderBuilder
                )
            ),
            eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
            serializer = MosaicSerializer(),
            koinScope = koinApplication { }.koin.createScope<Any>("list-item-holder-test")
        )

        val holder = with(scope) { with(ListItemTileHolderBuilder) { build(listItem(allSlots = true)) } }
        val back = holder.get()

        listOf("headline", "overline", "supporting", "leading", "trailing").forEach { assertEquals(it, holder.getTileHolder(it)?.id) }
        assertEquals(listOf("overline", "supporting", "leading", "trailing"), listOf(back.overline, back.supporting, back.leading, back.trailing).map { it?.id })

        holder.getTileHolder("supporting")?.markAsDirty()
        assertEquals("supporting", holder.get().supporting?.id)

        val bare = with(scope) { with(ListItemTileHolderBuilder) { build(listItem()) } }.get()
        assertNull(bare.overline)
        assertNull(bare.leading)
        assertNotEquals(null, with(scope) { with(SegmentedListItemTileHolderBuilder) { build(segmented()) } }.getTileHolder("headline"))
    }
}

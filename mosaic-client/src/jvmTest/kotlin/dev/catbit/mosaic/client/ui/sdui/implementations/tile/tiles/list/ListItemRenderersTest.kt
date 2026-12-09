package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list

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
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.list_item.ListItemTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.list_item.ListItemTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.segmented_list_item.SegmentedListItemTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.segmented_list_item.SegmentedListItemTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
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
class ListItemRenderersTest {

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

    private fun ComposeUiTest.show(tile: ListItemTileSchema, received: MutableList<UIEvent> = mutableListOf()) =
        renderTile(ListItemTileRenderer, tile, onEvent = { received += it }, childRenderers = childRenderers, density = 1f)

    private fun ComposeUiTest.show(tile: SegmentedListItemTileSchema, received: MutableList<UIEvent> = mutableListOf()) =
        renderTile(SegmentedListItemTileRenderer, tile, onEvent = { received += it }, childRenderers = childRenderers, density = 1f)

    private fun pixels(tile: ListItemTileSchema, check: PixelMap.() -> Unit) = runComposeUiTest {
        show(tile)
        onRoot().captureToImage().toPixelMap().check()
    }

    private fun pixels(tile: SegmentedListItemTileSchema, check: PixelMap.() -> Unit) = runComposeUiTest {
        show(tile)
        onRoot().captureToImage().toPixelMap().check()
    }

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    private fun PixelMap.bounds(color: Color): IntArray? {
        var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) {
            left = minOf(left, x); top = minOf(top, y); right = maxOf(right, x); bottom = maxOf(bottom, y)
        }
        return if (right < 0) null else intArrayOf(left, top, right, bottom)
    }

    private fun act(tile: ListItemTileSchema, gesture: ComposeUiTest.() -> Unit): List<EventSchema> {
        val received = mutableListOf<UIEvent>()
        runComposeUiTest {
            show(tile, received)
            gesture()
        }
        return fired(received)
    }

    private fun tap(tile: ListItemTileSchema) = act(tile) { onNode(hasClickAction()).performClick() }

    @Test
    fun everySlotIsPlacedWhereComposePutsIt() {
        pixels(listItem(allSlots = true)) {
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
    fun aSlotLeftOutTakesNoSpace() {
        var headlineOnly = 0
        var withSlots = 0
        pixels(listItem()) { headlineOnly = height }
        pixels(listItem(allSlots = true)) { withSlots = height }

        assertTrue(headlineOnly < withSlots, "$headlineOnly < $withSlots")
    }

    @Test
    fun theContainerColorIsAppliedOnEveryForm() {
        val colors = ListItemColorsSchema(containerColor = ColorSchema.Hex("#336699"))

        pixels(listItem(colors = colors)) { assertEquals(container, at(9, 9)) }
        pixels(listItem(list = events(EventTriggers.onClick()), colors = colors)) { assertEquals(container, at(9, 9)) }
        pixels(segmented(colors = colors)) { assertEquals(container, at(9, 9)) }
    }

    @Test
    fun aColorLeftOutKeepsTheDefaultAndTheStateColorsApply() {
        var plain: Color? = null
        pixels(listItem(list = events(EventTriggers.onClick()))) { plain = at(9, 9) }
        pixels(listItem(list = events(EventTriggers.onClick()), colors = ListItemColorsSchema())) { assertEquals(plain, at(9, 9)) }
        pixels(
            listItem(list = events(EventTriggers.onClick()), enabled = false, colors = ListItemColorsSchema(disabledContainerColor = ColorSchema.Hex("#FF0000")))
        ) { assertEquals(red, at(9, 9)) }
        pixels(listItem(selected = true, colors = ListItemColorsSchema(selectedContainerColor = ColorSchema.Hex("#00FF00")))) {
            assertEquals(green, at(250, 20))
        }
    }

    @Test
    fun theShapesDecideTheCornersAndTheSelectedShape() {
        val colors = ListItemColorsSchema(containerColor = ColorSchema.Hex("#336699"), selectedContainerColor = ColorSchema.Hex("#336699"))
        val shapes = ListItemShapesSchema(shape = ShapeSchema.Circle, selectedShape = ShapeSchema.Rectangle)

        pixels(listItem(list = events(EventTriggers.onClick()), colors = colors, shapes = shapes)) { assertEquals(white, at(8, 8)) }
        pixels(listItem(selected = true, colors = colors, shapes = shapes)) { assertEquals(container, at(8, 8)) }
        pixels(segmented(colors = colors, shapes = ListItemShapesSchema(shape = ShapeSchema.Circle))) { assertEquals(white, at(8, 8)) }
    }

    @Test
    fun theStableFormHasNoClickActionAndShowsNoRipple() {
        runComposeUiTest {
            show(listItem(allSlots = true))
            onAllNodes(hasClickAction()).assertCountEquals(0)
        }
    }

    @Test
    fun aClickableRowFiresOnClickAndOnLongPress() {
        val onClick = events(EventTriggers.onClick())
        val onLongPress = events(EventTriggers.onLongPress())

        assertEquals(onClick, tap(listItem(onClick)))
        assertEquals(onLongPress, act(listItem(onLongPress)) { onNode(hasClickAction()).performTouchInput { longClick() } })
    }

    @Test
    fun aSelectableRowFiresOnClick() {
        val onClick = events(EventTriggers.onClick())

        assertEquals(onClick, tap(listItem(onClick, selected = true)))
    }

    @Test
    fun aToggleableRowFiresTheCheckTriggersAndCheckedWinsOverSelected() {
        val list = events(EventTriggers.onCheck(), EventTriggers.onUncheck(), EventTriggers.onCheckChanged(), EventTriggers.onClick())

        assertEquals(listOf(list[0], list[2]), tap(listItem(list, checked = false)))
        assertEquals(listOf(list[1], list[2]), tap(listItem(list, checked = true)))
        assertEquals(listOf(list[0], list[2]), tap(listItem(list, selected = true, checked = false)))
    }

    @Test
    fun aDisabledRowFiresNothing() {
        val list = events(EventTriggers.onClick(), EventTriggers.onCheck(), EventTriggers.onCheckChanged())

        listOf(listItem(list, enabled = false), listItem(list, enabled = false, selected = true), listItem(list, enabled = false, checked = false))
            .forEach { assertTrue(tap(it).isEmpty()) }
    }

    @Test
    fun theSegmentedRowFiresItsTriggersAndAnEventlessOneDoesNothing() {
        val onClick = events(EventTriggers.onClick())
        val toggle = events(EventTriggers.onCheck(), EventTriggers.onCheckChanged())
        fun tapSegmented(tile: SegmentedListItemTileSchema): List<EventSchema> {
            val received = mutableListOf<UIEvent>()
            runComposeUiTest {
                show(tile, received)
                onNode(hasClickAction()).performClick()
            }
            return fired(received)
        }

        assertEquals(onClick, tapSegmented(segmented(onClick)))
        assertEquals(onClick, tapSegmented(segmented(onClick, selected = true)))
        assertEquals(toggle, tapSegmented(segmented(toggle, checked = false)))
        assertTrue(tapSegmented(segmented()).isEmpty())
        assertTrue(tapSegmented(segmented(onClick, enabled = false)).isEmpty())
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

package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider.RangeSliderTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider.RangeSliderTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider.RangeSliderTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider.SliderTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider.SliderTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider.SliderTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox.TriStateCheckboxTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox.TriStateCheckboxTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox.TriStateCheckboxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RangeSliderTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SliderTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TriStateCheckboxTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ValueControlRenderersTest {

    private val red = Color(0xFFFF0000)
    private val redSchema = ColorSchema.Hex("#FF0000")
    private val green = Color(0xFF00FF00)
    private val greenSchema = ColorSchema.Hex("#00FF00")
    private val blueSchema = ColorSchema.Hex("#0000FF")

    private val sliderStyle = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(300), SizeSchema.Behavior.Vertical.Wrap)
    )
    private val boxStyle = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)
    )

    private val setProgress = SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)

    private fun events(vararg triggers: EventTrigger): List<EventSchema> =
        triggers.mapIndexed { index, trigger -> TriggerEventEventSchema("e$index", trigger, null, "target") }

    private fun slider(
        value: Float = 0.5f,
        valueRange: FloatRangeSchema? = null,
        steps: Int? = null,
        enabled: Boolean? = null,
        colors: SliderColorsSchema? = null,
        events: List<EventSchema> = emptyList()
    ) = SliderTileSchema(
        id = "slider", events = persistentListOf(*events.toTypedArray()), style = sliderStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, value = value, valueRange = valueRange, steps = steps,
        enabled = enabled, colors = colors
    )

    private fun range(
        value: FloatRangeSchema = FloatRangeSchema(0.2f, 0.8f),
        enabled: Boolean? = null,
        colors: SliderColorsSchema? = null,
        events: List<EventSchema> = emptyList()
    ) = RangeSliderTileSchema(
        id = "range", events = persistentListOf(*events.toTypedArray()), style = sliderStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, value = value, valueRange = null, steps = null, enabled = enabled,
        colors = colors
    )

    private fun triState(
        state: ToggleableStateSchema,
        enabled: Boolean? = null,
        colors: CheckboxColorsSchema? = null,
        events: List<EventSchema> = emptyList()
    ) = TriStateCheckboxTileSchema(
        id = "tri", events = persistentListOf(*events.toTypedArray()), style = boxStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, state = state, enabled = enabled, colors = colors
    )

    private val thumbRed = SliderColorsSchema(thumbColor = redSchema, disabledThumbColor = redSchema)

    private fun PixelMap.xsOf(color: Color): List<Int> =
        (0 until width).filter { x -> (0 until height).any { y -> at(x, y) == color } }

    private fun PixelMap.centroid(color: Color): Double = xsOf(color).average()

    private fun PixelMap.clusters(color: Color): Int =
        xsOf(color).fold(emptyList<Int>()) { acc, x -> if (acc.isEmpty() || x - acc.last() > 1) acc + x else acc.dropLast(1) + x }.size

    private fun PixelMap.hasColor(color: Color) = xsOf(color).isNotEmpty()

    private fun pixels(tile: SliderTileSchema) = shot { renderTile(SliderTileRenderer, tile, density = 1f) }

    private fun shot(show: ComposeUiTest.() -> Unit): PixelMap {
        lateinit var map: PixelMap
        runComposeUiTest {
            show()
            map = onRoot().captureToImage().toPixelMap()
        }
        return map
    }

    private fun androidx.compose.ui.test.TouchInjectionScope.drag() {
        down(Offset(width * 0.1f, centerY))
        repeat(8) { moveBy(Offset(width * 0.1f, 0f)) }
        up()
    }

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>()

    @Test
    fun theSliderThumbSitsAtTheValue() {
        val quarter = pixels(slider(0.25f, colors = thumbRed)).centroid(red)
        val threeQuarters = pixels(slider(0.75f, colors = thumbRed)).centroid(red)

        assertTrue(threeQuarters - quarter > 100, "$quarter $threeQuarters")
    }

    @Test
    fun aValueOutsideTheRangeIsCoercedIntoIt() {
        val over = pixels(slider(5f, colors = thumbRed)).centroid(red)
        val end = pixels(slider(1f, colors = thumbRed)).centroid(red)

        assertEquals(end, over, 1.0)
    }

    @Test
    fun aRangeWhoseStartIsNotBelowItsEndFallsBackToZeroToOne() {
        val bad = pixels(slider(0.5f, valueRange = FloatRangeSchema(5f, 1f), colors = thumbRed)).centroid(red)
        val default = pixels(slider(0.5f, colors = thumbRed)).centroid(red)

        assertEquals(default, bad, 1.0)
    }

    @Test
    fun aCustomRangePlacesTheThumbWithinIt() {
        val middle = pixels(slider(5f, valueRange = FloatRangeSchema(0f, 10f), colors = thumbRed)).centroid(red)
        val half = pixels(slider(0.5f, colors = thumbRed)).centroid(red)

        assertEquals(half, middle, 1.0)
    }

    @Test
    fun stepsSnapTheThumbToTheNearestStop() {
        val snapped = pixels(slider(0.4f, steps = 1, colors = thumbRed)).centroid(red)
        val half = pixels(slider(0.5f, colors = thumbRed)).centroid(red)

        assertEquals(half, snapped, 1.0)
    }

    @Test
    fun aSingleColorChangesOnlyThatColor() {
        val colors = SliderColorsSchema(activeTrackColor = greenSchema, thumbColor = redSchema)
        val map = pixels(slider(0.5f, colors = colors))

        assertTrue(map.hasColor(green))
        assertTrue(map.hasColor(red))
    }

    @Test
    fun aDisabledSliderUsesTheDisabledThumbColor() {
        val enabled = pixels(slider(0.5f, enabled = true, colors = SliderColorsSchema(disabledThumbColor = redSchema)))
        val disabled = pixels(slider(0.5f, enabled = false, colors = SliderColorsSchema(disabledThumbColor = redSchema)))

        assertTrue(!enabled.hasColor(red))
        assertTrue(disabled.hasColor(red))
    }

    @Test
    fun draggingFiresOnValueChangedThenOnValueChangeFinishedWithTheFinalValue() {
        val received = mutableListOf<UIEvent>()
        val tile = slider(0f, events = events(EventTriggers.onValueChanged(), EventTriggers.onValueChangeFinished()))
        runComposeUiTest {
            renderTile(SliderTileRenderer, tile, onEvent = { received += it }, density = 1f)
            onNode(setProgress).performTouchInput { drag() }
        }

        val all = fired(received)
        val changed = all.filter { it.events.single().id == "e0" }
        val finished = all.filter { it.events.single().id == "e1" }
        assertTrue(changed.isNotEmpty())
        assertEquals(1, finished.size)
        assertEquals(all.last(), finished.single())
        assertEquals(changed.last().data, finished.single().data)
        assertTrue((finished.single().data as Float) > 0.8f, "${finished.single().data}")
        assertTrue(received.any { it is UIEvent.TileEventHolderUIEvent && it.event is SliderTileEvents.OnValueChanged })
    }

    @Test
    fun aDisabledSliderFiresNothing() {
        val received = mutableListOf<UIEvent>()
        val tile = slider(0f, enabled = false, events = events(EventTriggers.onValueChanged(), EventTriggers.onValueChangeFinished()))
        runComposeUiTest {
            renderTile(SliderTileRenderer, tile, onEvent = { received += it }, density = 1f)
            onNode(setProgress).performTouchInput { drag() }
        }

        assertTrue(received.isEmpty(), "$received")
    }

    @Test
    fun aRangeSliderDrawsTwoThumbsAtTheStartAndTheEnd() {
        val map = shot { renderTile(RangeSliderTileRenderer, range(colors = thumbRed), density = 1f) }

        assertEquals(2, map.clusters(red))
        val xs = map.xsOf(red)
        assertTrue(xs.last() - xs.first() > 100)
    }

    @Test
    fun draggingTheEndThumbFiresTheRangeAsAListOfTwoNumbers() {
        val received = mutableListOf<UIEvent>()
        val tile = range(events = events(EventTriggers.onValueChanged(), EventTriggers.onValueChangeFinished()))
        runComposeUiTest {
            renderTile(RangeSliderTileRenderer, tile, onEvent = { received += it }, density = 1f)
            onAllNodes(setProgress)[1].performTouchInput { down(center); moveBy(Offset(-60f, 0f)); up() }
        }

        val all = fired(received)
        val finished = all.last { it.events.single().id == "e1" }
        val data = finished.data as List<*>
        assertEquals(2, data.size)
        assertEquals(0.2f, data[0] as Float, 0.02f)
        assertTrue((data[1] as Float) < 0.8f)
        assertTrue(received.any { it is UIEvent.TileEventHolderUIEvent && it.event is RangeSliderTileEvents.OnValueChanged })
    }

    private fun boxPixels(state: ToggleableStateSchema, colors: CheckboxColorsSchema? = null) =
        shot { renderTile(TriStateCheckboxTileRenderer, triState(state, colors = colors), density = 1f) }

    @Test
    fun theTriStateCheckboxFillsItsBoxWhenOnOrIndeterminateAndNotWhenOff() {
        val colors = CheckboxColorsSchema(checkedBoxColor = redSchema)

        assertTrue(boxPixels(ToggleableStateSchema.ON, colors).hasColor(red))
        assertTrue(boxPixels(ToggleableStateSchema.INDETERMINATE, colors).hasColor(red))
        assertTrue(!boxPixels(ToggleableStateSchema.OFF, colors).hasColor(red))
    }

    private fun tap(state: ToggleableStateSchema, enabled: Boolean? = null): List<UIEvent> {
        val received = mutableListOf<UIEvent>()
        val tile = triState(
            state, enabled = enabled,
            events = events(EventTriggers.onCheck(), EventTriggers.onUncheck(), EventTriggers.onCheckChanged())
        )
        runComposeUiTest {
            renderTile(TriStateCheckboxTileRenderer, tile, onEvent = { received += it }, density = 1f)
            onNode(hasClickAction()).performClick()
        }
        return received
    }

    private fun ids(received: List<UIEvent>) = fired(received).map { it.events.single().id }

    @Test
    fun tappingAnOffOrIndeterminateCheckboxTurnsItOn() {
        listOf(ToggleableStateSchema.OFF, ToggleableStateSchema.INDETERMINATE).forEach {
            val received = tap(it)

            assertEquals(listOf("e0", "e2"), ids(received))
            assertEquals("on", fired(received).last().data)
            assertTrue(received.contains(UIEvent.TileEventHolderUIEvent("tri", TriStateCheckboxTileEvents.OnStateChanged(ToggleableStateSchema.ON))))
        }
    }

    @Test
    fun tappingAnOnCheckboxTurnsItOff() {
        val received = tap(ToggleableStateSchema.ON)

        assertEquals(listOf("e1", "e2"), ids(received))
        assertEquals("off", fired(received).last().data)
        assertTrue(received.contains(UIEvent.TileEventHolderUIEvent("tri", TriStateCheckboxTileEvents.OnStateChanged(ToggleableStateSchema.OFF))))
    }

    @Test
    fun aDisabledCheckboxFiresNothing() {
        assertTrue(tap(ToggleableStateSchema.OFF, enabled = false).isEmpty())
    }

    private fun scope() = BuilderScope(
        tileHolderBuilderManager = TileHolderBuilderManager(emptyMap()),
        eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
        serializer = MosaicSerializer(),
        koinScope = koinApplication { }.koin.createScope<Any>("value-control-holder-test")
    )

    @Test
    fun theSliderHolderKeepsTheDraggedValueAndExposesIt() {
        val scope = scope()
        val holder = with(scope) { with(SliderTileHolderBuilder) { build(slider(0.2f)) } }

        with(holder) { TileEventScope(scope).onTileEvent(SliderTileEvents.OnValueChanged(0.7f)) }
        holder.markAsDirty()

        assertEquals(0.7f, holder.get().value)
        assertEquals(mapOf("k" to 0.7f), holder.produceValueWithKey("k"))
    }

    @Test
    fun theRangeSliderHolderKeepsTheRangeAndExposesItAsAList() {
        val scope = scope()
        val holder = with(scope) { with(RangeSliderTileHolderBuilder) { build(range()) } }

        with(holder) { TileEventScope(scope).onTileEvent(RangeSliderTileEvents.OnValueChanged(0.1f, 0.9f)) }
        holder.markAsDirty()

        assertEquals(FloatRangeSchema(0.1f, 0.9f), holder.get().value)
        assertEquals(mapOf("k" to listOf(0.1f, 0.9f)), holder.produceValueWithKey("k"))
    }

    @Test
    fun theTriStateHolderKeepsTheStateAndExposesItsName() {
        val scope = scope()
        val holder = with(scope) { with(TriStateCheckboxTileHolderBuilder) { build(triState(ToggleableStateSchema.INDETERMINATE)) } }
        assertEquals(mapOf("k" to "indeterminate"), holder.produceValueWithKey("k"))

        with(holder) { TileEventScope(scope).onTileEvent(TriStateCheckboxTileEvents.OnStateChanged(ToggleableStateSchema.ON)) }
        holder.markAsDirty()

        assertEquals(ToggleableStateSchema.ON, holder.get().state)
        assertEquals(mapOf("k" to "on"), holder.produceValueWithKey("k"))
    }
}

package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import dev.catbit.mosaic.client.test.PlatformUiTest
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
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider.RangeSliderTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider.RangeSliderTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider.RangeSliderTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider.SliderTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider.SliderTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider.SliderTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox.TriStateCheckboxTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox.TriStateCheckboxTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox.TriStateCheckboxTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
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
class ValueControlRenderersTest : PlatformUiTest() {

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

    private fun ComposeUiTest.rootPixels(): PixelMap = onRoot().captureToImage().toPixelMap()

    private fun slidersPixels(vararg tiles: SliderTileSchema, verify: (List<PixelMap>) -> Unit) = runComposeUiTest {
        val show = renderTile(SliderTileRenderer, tiles.first(), density = 1f)
        verify(tiles.map { show(it); rootPixels() })
    }

    private fun androidx.compose.ui.test.TouchInjectionScope.drag() {
        down(Offset(width * 0.1f, centerY))
        repeat(8) { moveBy(Offset(width * 0.1f, 0f)) }
        up()
    }

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>()

    @Test
    fun theSliderThumbSitsAtTheValue() = slidersPixels(
        slider(0.25f, colors = thumbRed),
        slider(0.75f, colors = thumbRed)
    ) { (quarter, threeQuarters) ->
        val (q, t) = quarter.centroid(red) to threeQuarters.centroid(red)
        assertTrue(t - q > 100, "$q $t")
    }

    @Test
    fun aValueOutsideTheRangeIsCoercedIntoIt() = slidersPixels(
        slider(5f, colors = thumbRed),
        slider(1f, colors = thumbRed)
    ) { (over, end) ->
        assertEquals(end.centroid(red), over.centroid(red), 1.0)
    }

    @Test
    fun aRangeWhoseStartIsNotBelowItsEndFallsBackToZeroToOne() = slidersPixels(
        slider(0.5f, valueRange = FloatRangeSchema(5f, 1f), colors = thumbRed),
        slider(0.5f, colors = thumbRed)
    ) { (bad, default) ->
        assertEquals(default.centroid(red), bad.centroid(red), 1.0)
    }

    @Test
    fun aCustomRangePlacesTheThumbWithinIt() = slidersPixels(
        slider(5f, valueRange = FloatRangeSchema(0f, 10f), colors = thumbRed),
        slider(0.5f, colors = thumbRed)
    ) { (middle, half) ->
        assertEquals(half.centroid(red), middle.centroid(red), 1.0)
    }

    @Test
    fun stepsSnapTheThumbToTheNearestStop() = slidersPixels(
        slider(0.4f, steps = 1, colors = thumbRed),
        slider(0.5f, colors = thumbRed)
    ) { (snapped, half) ->
        assertEquals(half.centroid(red), snapped.centroid(red), 1.0)
    }

    @Test
    fun aSingleColorChangesOnlyThatColor() = slidersPixels(
        slider(0.5f, colors = SliderColorsSchema(activeTrackColor = greenSchema, thumbColor = redSchema))
    ) { (map) ->
        assertTrue(map.hasColor(green))
        assertTrue(map.hasColor(red))
    }

    @Test
    fun aDisabledSliderUsesTheDisabledThumbColor() = slidersPixels(
        slider(0.5f, enabled = true, colors = SliderColorsSchema(disabledThumbColor = redSchema)),
        slider(0.5f, enabled = false, colors = SliderColorsSchema(disabledThumbColor = redSchema))
    ) { (enabled, disabled) ->
        assertTrue(!enabled.hasColor(red))
        assertTrue(disabled.hasColor(red))
    }

    @Test
    fun draggingFiresOnValueChangedThenOnValueChangeFinishedWithTheFinalValue() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val tile = slider(0f, events = events(EventTriggers.onValueChanged(), EventTriggers.onValueChangeFinished()))
        renderTile(SliderTileRenderer, tile, onEvent = { received += it }, density = 1f)
        onNode(setProgress).performTouchInput { drag() }
        waitForIdle()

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
    fun aDisabledSliderFiresNothing() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val tile = slider(0f, enabled = false, events = events(EventTriggers.onValueChanged(), EventTriggers.onValueChangeFinished()))
        renderTile(SliderTileRenderer, tile, onEvent = { received += it }, density = 1f)
        onNode(setProgress).performTouchInput { drag() }
        waitForIdle()

        assertTrue(received.isEmpty(), "$received")
    }

    @Test
    fun aRangeSliderDrawsTwoThumbsAtTheStartAndTheEnd() = runComposeUiTest {
        renderTile(RangeSliderTileRenderer, range(colors = thumbRed), density = 1f)
        val map = rootPixels()

        assertEquals(2, map.clusters(red))
        val xs = map.xsOf(red)
        assertTrue(xs.last() - xs.first() > 100)
    }

    @Test
    fun draggingTheEndThumbFiresTheRangeAsAListOfTwoNumbers() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val tile = range(events = events(EventTriggers.onValueChanged(), EventTriggers.onValueChangeFinished()))
        renderTile(RangeSliderTileRenderer, tile, onEvent = { received += it }, density = 1f)
        onAllNodes(setProgress)[1].performTouchInput { down(center); moveBy(Offset(-60f, 0f)); up() }
        waitForIdle()

        val all = fired(received)
        val finished = all.last { it.events.single().id == "e1" }
        val data = finished.data as List<*>
        assertEquals(2, data.size)
        assertEquals(0.2f, data[0] as Float, 0.02f)
        assertTrue((data[1] as Float) < 0.8f)
        assertTrue(received.any { it is UIEvent.TileEventHolderUIEvent && it.event is RangeSliderTileEvents.OnValueChanged })
    }

    @Test
    fun theTriStateCheckboxFillsItsBoxWhenOnOrIndeterminateAndNotWhenOff() = runComposeUiTest {
        val colors = CheckboxColorsSchema(checkedBoxColor = redSchema)
        val show = renderTile(TriStateCheckboxTileRenderer, triState(ToggleableStateSchema.ON, colors = colors), density = 1f)
        assertTrue(rootPixels().hasColor(red))

        show(triState(ToggleableStateSchema.INDETERMINATE, colors = colors))
        assertTrue(rootPixels().hasColor(red))

        show(triState(ToggleableStateSchema.OFF, colors = colors))
        assertTrue(!rootPixels().hasColor(red))
    }

    private fun checkable(state: ToggleableStateSchema, enabled: Boolean? = null) = triState(
        state, enabled = enabled,
        events = events(EventTriggers.onCheck(), EventTriggers.onUncheck(), EventTriggers.onCheckChanged())
    )

    private suspend fun ComposeUiTest.tap(show: suspend (TriStateCheckboxTileSchema) -> Unit, received: MutableList<UIEvent>, tile: TriStateCheckboxTileSchema): List<UIEvent> {
        show(tile)
        received.clear()
        onNode(hasClickAction()).performClick()
        waitForIdle()
        return received.toList()
    }

    private fun ids(received: List<UIEvent>) = fired(received).map { it.events.single().id }

    @Test
    fun tappingAnOffOrIndeterminateCheckboxTurnsItOn() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val show = renderTile(TriStateCheckboxTileRenderer, checkable(ToggleableStateSchema.OFF), onEvent = { received += it }, density = 1f)

        listOf(ToggleableStateSchema.OFF, ToggleableStateSchema.INDETERMINATE).forEach {
            val events = tap(show, received, checkable(it))

            assertEquals(listOf("e0", "e2"), ids(events), it.name)
            assertEquals("on", fired(events).last().data)
            assertTrue(events.contains(UIEvent.TileEventHolderUIEvent("tri", TriStateCheckboxTileEvents.OnStateChanged(ToggleableStateSchema.ON))))
        }
    }

    @Test
    fun tappingAnOnCheckboxTurnsItOff() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val show = renderTile(TriStateCheckboxTileRenderer, checkable(ToggleableStateSchema.ON), onEvent = { received += it }, density = 1f)
        val events = tap(show, received, checkable(ToggleableStateSchema.ON))

        assertEquals(listOf("e1", "e2"), ids(events))
        assertEquals("off", fired(events).last().data)
        assertTrue(events.contains(UIEvent.TileEventHolderUIEvent("tri", TriStateCheckboxTileEvents.OnStateChanged(ToggleableStateSchema.OFF))))
    }

    @Test
    fun aDisabledCheckboxFiresNothing() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val tile = checkable(ToggleableStateSchema.OFF, enabled = false)
        val show = renderTile(TriStateCheckboxTileRenderer, tile, onEvent = { received += it }, density = 1f)

        assertTrue(tap(show, received, tile).isEmpty())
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

package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.drawnOver
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import io.ktor.client.request.get

/** The parts of a slider that have a color of their own. */
enum class SliderPart { THUMB, ACTIVE_TRACK, INACTIVE_TRACK, ACTIVE_TICK, INACTIVE_TICK }

/** The width the sliders under test have. */
const val SLIDER_WIDTH = 240

/** The pixels per dp the colors of a slider are read at. */
const val SLIDER_ZOOM = 2f

/** The color of each part of the slider shown now at [SLIDER_ZOOM], whose stops are at 0, 1/4, 1/2, 3/4 and 1 and whose thumb is at [thumb], from 1/4 (exclusive) on. */
fun TileScreen.sliderColors(thumb: Float, active: Float, inactive: Float, activeTick: Float, inactiveTick: Float): Map<SliderPart, Color> = pixels().let { pixels ->
    val middle = pixels.height / 2
    val width = SLIDER_WIDTH * SLIDER_ZOOM
    fun colorAt(fraction: Float) = pixels.at((width * fraction).toInt(), middle)
    fun tick(fraction: Float, over: Color): Color {
        val x = (width * fraction).toInt()
        val around = (width / 40).toInt()
        return pixels.drawnOver(over, x - around..x + around, middle - 1..middle + 1)
    }
    mapOf(
        SliderPart.THUMB to colorAt(thumb),
        SliderPart.ACTIVE_TRACK to colorAt(active),
        SliderPart.INACTIVE_TRACK to colorAt(inactive),
        SliderPart.ACTIVE_TICK to tick(activeTick, colorAt(active)),
        SliderPart.INACTIVE_TICK to tick(inactiveTick, colorAt(inactive))
    )
}

/** A red for each of the slider colors; the states are whether it is enabled. */
val sliderReds: List<RedColor<SliderColorsSchema, SliderPart, Boolean>> = ColorSchema.Hex("#FF0000").let { red ->
    listOf(
        RedColor("thumbColor", SliderColorsSchema(thumbColor = red), setOf(SliderPart.THUMB), setOf(true)),
        RedColor("activeTrackColor", SliderColorsSchema(activeTrackColor = red), setOf(SliderPart.ACTIVE_TRACK), setOf(true)),
        RedColor("activeTickColor", SliderColorsSchema(activeTickColor = red), setOf(SliderPart.ACTIVE_TICK), setOf(true)),
        RedColor("inactiveTrackColor", SliderColorsSchema(inactiveTrackColor = red), setOf(SliderPart.INACTIVE_TRACK), setOf(true)),
        RedColor("inactiveTickColor", SliderColorsSchema(inactiveTickColor = red), setOf(SliderPart.INACTIVE_TICK), setOf(true)),
        RedColor("disabledThumbColor", SliderColorsSchema(disabledThumbColor = red), setOf(SliderPart.THUMB), setOf(false)),
        RedColor("disabledActiveTrackColor", SliderColorsSchema(disabledActiveTrackColor = red), setOf(SliderPart.ACTIVE_TRACK), setOf(false)),
        RedColor("disabledActiveTickColor", SliderColorsSchema(disabledActiveTickColor = red), setOf(SliderPart.ACTIVE_TICK), setOf(false)),
        RedColor("disabledInactiveTrackColor", SliderColorsSchema(disabledInactiveTrackColor = red), setOf(SliderPart.INACTIVE_TRACK), setOf(false)),
        RedColor("disabledInactiveTickColor", SliderColorsSchema(disabledInactiveTickColor = red), setOf(SliderPart.INACTIVE_TICK), setOf(false))
    )
}

/** Disabled ticks may be translucent, over the track. */
val ticksOverTrack = mapOf(
    SliderPart.ACTIVE_TRACK to setOf(SliderPart.ACTIVE_TICK), SliderPart.INACTIVE_TRACK to setOf(SliderPart.INACTIVE_TICK)
)

/** The colors a slider has when none is set. */
val defaultSliderColors
    get() = mapOf(
        SliderPart.THUMB to themeColor { primary }, SliderPart.ACTIVE_TRACK to themeColor { primary },
        SliderPart.INACTIVE_TRACK to themeColor { secondaryContainer }, SliderPart.ACTIVE_TICK to themeColor { secondaryContainer },
        SliderPart.INACTIVE_TICK to themeColor { primary }
    )

/** The listeners of what a slider fires. */
val valueListeners = listOf(listener("change", EventTriggers.onValueChanged()), listener("finish", EventTriggers.onValueChangeFinished()))

/** What the slider [node] announces: its value, range and steps. */
fun TileScreen.progress(node: SemanticsNodeInteraction): ProgressBarRangeInfo = node.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]

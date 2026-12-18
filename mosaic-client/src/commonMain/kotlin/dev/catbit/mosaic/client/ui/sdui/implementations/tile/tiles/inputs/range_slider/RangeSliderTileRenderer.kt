package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toValueRange
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RangeSliderTileSchema

object RangeSliderTileRenderer : TileRenderer<RangeSliderTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: RangeSliderTileSchema,
    ) {
        with(tileSchema) {
            val range = valueRange.toValueRange()
            val current = minOf(value.start, value.end).coerceIn(range)..maxOf(value.start, value.end).coerceIn(range)
            var last by remember(value) { mutableStateOf(current) }
            RangeSlider(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                enabled = enabled ?: true,
                value = current,
                valueRange = range,
                steps = (steps ?: 0).coerceAtLeast(0),
                colors = colors.resolve(SliderDefaults.colors()),
                onValueChange = { newValue ->
                    last = newValue
                    dispatchEvent(RangeSliderTileEvents.OnValueChanged(newValue.start, newValue.endInclusive))
                    triggerEvent(
                        trigger = EventTriggers.onValueChanged(),
                        data = listOf(newValue.start, newValue.endInclusive)
                    )
                },
                onValueChangeFinished = {
                    triggerEvent(
                        trigger = EventTriggers.onValueChangeFinished(),
                        data = listOf(last.start, last.endInclusive)
                    )
                }
            )
        }
    }
}

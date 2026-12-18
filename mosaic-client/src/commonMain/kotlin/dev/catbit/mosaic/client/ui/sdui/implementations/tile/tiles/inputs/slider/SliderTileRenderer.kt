package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SliderTileSchema

object SliderTileRenderer : TileRenderer<SliderTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: SliderTileSchema,
    ) {
        with(tileSchema) {
            val range = valueRange.toValueRange()
            var lastValue by remember(value) { mutableFloatStateOf(value) }
            Slider(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                enabled = enabled ?: true,
                value = value.coerceIn(range),
                valueRange = range,
                steps = (steps ?: 0).coerceAtLeast(0),
                colors = colors.resolve(SliderDefaults.colors()),
                onValueChange = { newValue ->
                    lastValue = newValue
                    dispatchEvent(SliderTileEvents.OnValueChanged(newValue))
                    triggerEvent(trigger = EventTriggers.onValueChanged(), data = newValue)
                },
                onValueChangeFinished = {
                    triggerEvent(trigger = EventTriggers.onValueChangeFinished(), data = lastValue)
                }
            )
        }
    }
}

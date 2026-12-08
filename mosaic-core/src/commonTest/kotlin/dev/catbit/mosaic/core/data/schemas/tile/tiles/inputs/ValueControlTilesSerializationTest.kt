package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ValueControlTilesSerializationTest {

    private val json = MosaicSerializer().json
    private val tileSerializer = PolymorphicSerializer(TileSchema::class)
    private val triggerSerializer = PolymorphicSerializer(EventTrigger::class)

    private fun slider(
        value: Float = 0.25f,
        valueRange: FloatRangeSchema? = null,
        steps: Int? = null,
        enabled: Boolean? = null,
        colors: SliderColorsSchema? = null
    ) = SliderTileSchema(
        id = "s", events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, value = value, valueRange = valueRange, steps = steps,
        enabled = enabled, colors = colors
    )

    private fun rangeSlider(
        value: FloatRangeSchema = FloatRangeSchema(0.2f, 0.8f),
        valueRange: FloatRangeSchema? = null,
        steps: Int? = null,
        enabled: Boolean? = null,
        colors: SliderColorsSchema? = null
    ) = RangeSliderTileSchema(
        id = "r", events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, value = value, valueRange = valueRange, steps = steps,
        enabled = enabled, colors = colors
    )

    private fun triState(
        state: ToggleableStateSchema = ToggleableStateSchema.INDETERMINATE,
        enabled: Boolean? = null,
        colors: CheckboxColorsSchema? = null
    ) = TriStateCheckboxTileSchema(
        id = "t", events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, state = state, enabled = enabled, colors = colors
    )

    private fun roundTrip(tile: TileSchema) =
        json.decodeFromString(tileSerializer, json.encodeToString(tileSerializer, tile))

    private val sliderColors = SliderColorsSchema(
        thumbColor = ColorSchema.Hex("#010203"), activeTrackColor = ColorSchema.Hex("#040506"),
        disabledInactiveTickColor = ColorSchema.Hex("#070809")
    )

    @Test
    fun aSliderWithEveryFieldRoundTrips() {
        val tile = slider(0.5f, FloatRangeSchema(0f, 10f), 4, false, sliderColors)

        assertEquals(tile, roundTrip(tile))
    }

    @Test
    fun anUntouchedSliderEncodesNoneOfTheOptionalFields() {
        val encoded = json.encodeToString(tileSerializer, slider())

        listOf("valueRange", "steps", "enabled", "colors").forEach { assertFalse(encoded.contains("\"$it\""), it) }
        assertTrue(encoded.contains("\"Slider\""))
        assertEquals(slider(), roundTrip(slider()))
    }

    @Test
    fun aRangeSliderWithEveryFieldRoundTrips() {
        val tile = rangeSlider(FloatRangeSchema(2f, 6f), FloatRangeSchema(0f, 10f), 9, true, sliderColors)

        assertEquals(tile, roundTrip(tile))
    }

    @Test
    fun anUntouchedRangeSliderEncodesNoneOfTheOptionalFields() {
        val encoded = json.encodeToString(tileSerializer, rangeSlider())

        listOf("valueRange", "steps", "enabled", "colors").forEach { assertFalse(encoded.contains("\"$it\""), it) }
        assertTrue(encoded.contains("\"RangeSlider\""))
        assertEquals(rangeSlider(), roundTrip(rangeSlider()))
    }

    @Test
    fun anEmptySliderColorsRoundTrips() {
        val tile = slider(colors = SliderColorsSchema())

        assertEquals(tile, roundTrip(tile))
    }

    @Test
    fun aTriStateCheckboxRoundTripsInEveryState() {
        ToggleableStateSchema.entries.forEach {
            val tile = triState(it, false, CheckboxColorsSchema(checkedBoxColor = ColorSchema.Hex("#112233")))
            assertEquals(tile, roundTrip(tile))
        }
    }

    @Test
    fun theStatesUseLowercaseNamesOnTheWire() {
        val encoded = json.encodeToString(tileSerializer, triState(ToggleableStateSchema.INDETERMINATE))

        assertTrue(encoded.contains("\"state\":\"indeterminate\""), encoded)
        assertTrue(encoded.contains("\"TriStateCheckbox\""))
    }

    @Test
    fun anUntouchedTriStateCheckboxEncodesNoneOfTheOptionalFields() {
        val encoded = json.encodeToString(tileSerializer, triState())

        listOf("enabled", "colors").forEach { assertFalse(encoded.contains("\"$it\""), it) }
        assertEquals(triState(), roundTrip(triState()))
    }

    @Test
    fun theValueTriggersSerializeByTheirWireNames() {
        val changed = json.encodeToString(triggerSerializer, EventTriggers.onValueChanged())
        val finished = json.encodeToString(triggerSerializer, EventTriggers.onValueChangeFinished())

        assertTrue(changed.contains("OnValueChanged"), changed)
        assertTrue(finished.contains("OnValueChangeFinished"), finished)
        assertEquals(EventTriggers.onValueChanged(), json.decodeFromString(triggerSerializer, changed))
        assertEquals(EventTriggers.onValueChangeFinished(), json.decodeFromString(triggerSerializer, finished))
    }
}

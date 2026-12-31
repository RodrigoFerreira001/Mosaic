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
import dev.catbit.mosaic.test.testCase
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
    fun aSliderWithEveryFieldRoundTrips() = testCase {
        val tile = given { slider(0.5f, FloatRangeSchema(0f, 10f), 4, false, sliderColors) }

        val result = whenever { roundTrip(tile) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun anUntouchedSliderEncodesNoneOfTheOptionalFields() = testCase {
        val encoded = whenever { json.encodeToString(tileSerializer, slider()) }

        then {
            listOf("valueRange", "steps", "enabled", "colors").forEach { assertFalse(encoded.contains("\"$it\""), it) }
            assertTrue(encoded.contains("\"Slider\""))
            assertEquals(slider(), roundTrip(slider()))
        }
    }

    @Test
    fun aRangeSliderWithEveryFieldRoundTrips() = testCase {
        val tile = given { rangeSlider(FloatRangeSchema(2f, 6f), FloatRangeSchema(0f, 10f), 9, true, sliderColors) }

        val result = whenever { roundTrip(tile) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun anUntouchedRangeSliderEncodesNoneOfTheOptionalFields() = testCase {
        val encoded = whenever { json.encodeToString(tileSerializer, rangeSlider()) }

        then {
            listOf("valueRange", "steps", "enabled", "colors").forEach { assertFalse(encoded.contains("\"$it\""), it) }
            assertTrue(encoded.contains("\"RangeSlider\""))
            assertEquals(rangeSlider(), roundTrip(rangeSlider()))
        }
    }

    @Test
    fun anEmptySliderColorsRoundTrips() = testCase {
        val tile = given { slider(colors = SliderColorsSchema()) }

        val result = whenever { roundTrip(tile) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun aTriStateCheckboxRoundTripsInEveryState() = testCase {
        forEachCase(ToggleableStateSchema.entries) { state ->
            val tile = given { triState(state, false, CheckboxColorsSchema(checkedBoxColor = ColorSchema.Hex("#112233"))) }

            val result = whenever { roundTrip(tile) }

            then { assertEquals(tile, result, "$state") }
        }
    }

    @Test
    fun theStatesUseLowercaseNamesOnTheWire() = testCase {
        val encoded = whenever { json.encodeToString(tileSerializer, triState(ToggleableStateSchema.INDETERMINATE)) }

        then {
            assertTrue(encoded.contains("\"state\":\"indeterminate\""), encoded)
            assertTrue(encoded.contains("\"TriStateCheckbox\""))
        }
    }

    @Test
    fun anUntouchedTriStateCheckboxEncodesNoneOfTheOptionalFields() = testCase {
        val encoded = whenever { json.encodeToString(tileSerializer, triState()) }

        then {
            listOf("enabled", "colors").forEach { assertFalse(encoded.contains("\"$it\""), it) }
            assertEquals(triState(), roundTrip(triState()))
        }
    }

    @Test
    fun theValueTriggersSerializeByTheirWireNames() = testCase {
        val changed = given { json.encodeToString(triggerSerializer, EventTriggers.onValueChanged()) }

        val finished = whenever { json.encodeToString(triggerSerializer, EventTriggers.onValueChangeFinished()) }

        then {
            assertTrue(changed.contains("OnValueChanged"), changed)
            assertTrue(finished.contains("OnValueChangeFinished"), finished)
            assertEquals(EventTriggers.onValueChanged(), json.decodeFromString(triggerSerializer, changed))
            assertEquals(EventTriggers.onValueChangeFinished(), json.decodeFromString(triggerSerializer, finished))
        }
    }
}

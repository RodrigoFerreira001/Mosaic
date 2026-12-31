package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RangeSliderTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SliderTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TriStateCheckboxTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.style.checkboxColors
import dev.catbit.mosaic.server.builder.style.floatRange
import dev.catbit.mosaic.server.builder.style.sliderColors
import dev.catbit.mosaic.server.builder.style.toggleableIndeterminate
import dev.catbit.mosaic.server.builder.style.toggleableOff
import dev.catbit.mosaic.server.builder.style.toggleableOn
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ValueControlTileSchemaBuildersTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun anUntouchedSliderHasOnlyItsValue() = testCase {
        val s = whenever { build { Slider() } as SliderTileSchema }

        then {
            assertEquals(0f, s.value)
            listOf(s.valueRange, s.steps, s.enabled, s.colors).forEach { assertNull(it) }
        }
    }

    @Test
    fun everySliderParameterReachesTheSchema() = testCase {
        val colors = given { sliderColors(thumbColor = color(themeColorPrimary())) }

        val s = whenever {
            build {
                Slider(id = "s", value = 3f, valueRange = floatRange(0f, 10f), steps = 4, enabled = false, colors = colors)
            } as SliderTileSchema
        }

        then {
            assertEquals("s", s.id)
            assertEquals(3f, s.value)
            assertEquals(FloatRangeSchema(0f, 10f), s.valueRange)
            assertEquals(4, s.steps)
            assertEquals(false, s.enabled)
            assertEquals(colors, s.colors)
        }
    }

    @Test
    fun everyRangeSliderParameterReachesTheSchema() = testCase {
        val colors = given { sliderColors(activeTrackColor = color(themeColorPrimary())) }

        val r = whenever {
            build {
                RangeSlider(
                    id = "r", value = floatRange(2f, 6f), valueRange = floatRange(0f, 10f), steps = 9, enabled = true,
                    colors = colors
                )
            } as RangeSliderTileSchema
        }

        then {
            assertEquals(FloatRangeSchema(2f, 6f), r.value)
            assertEquals(FloatRangeSchema(0f, 10f), r.valueRange)
            assertEquals(9, r.steps)
            assertEquals(true, r.enabled)
            assertEquals(colors, r.colors)
        }
    }

    @Test
    fun anUntouchedTriStateCheckboxIsOffWithNoOptionalField() = testCase {
        val t = whenever { build { TriStateCheckbox() } as TriStateCheckboxTileSchema }

        then {
            assertEquals(ToggleableStateSchema.OFF, t.state)
            assertNull(t.enabled)
            assertNull(t.colors)
        }
    }

    @Test
    fun everyTriStateCheckboxParameterReachesTheSchema() = testCase {
        val colors = given { checkboxColors(checkedBoxColor = color(themeColorPrimary())) }

        val t = whenever {
            build {
                TriStateCheckbox(id = "t", state = toggleableIndeterminate(), enabled = false, colors = colors)
            } as TriStateCheckboxTileSchema
        }

        then {
            assertEquals(ToggleableStateSchema.INDETERMINATE, t.state)
            assertEquals(false, t.enabled)
            assertEquals(colors, t.colors)
        }
    }

    @Test
    fun theStateHelpersReturnTheirStates() = testCase {
        val results = whenever { listOf(toggleableOn(), toggleableOff(), toggleableIndeterminate()) }

        then { assertEquals(listOf(ToggleableStateSchema.ON, ToggleableStateSchema.OFF, ToggleableStateSchema.INDETERMINATE), results) }
    }
}

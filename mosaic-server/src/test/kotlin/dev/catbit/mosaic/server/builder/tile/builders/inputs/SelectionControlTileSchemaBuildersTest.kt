package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadioButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SwitchColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RadioButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SwitchTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.style.checkboxColors
import dev.catbit.mosaic.server.builder.style.radioButtonColors
import dev.catbit.mosaic.server.builder.style.switchColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SelectionControlTileSchemaBuildersTest {

    private val serializer = MosaicSerializer()

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun aCheckboxWithoutAppearanceHasNoOptionalFields() = testCase {
        val checkbox = whenever { build<CheckboxTileSchema> { Checkbox() } }

        then {
            assertNull(checkbox.colors)
            assertEquals(emptyList(), listOf("colors", "thumbIcon").filter { "\"$it\"" in serializer.json.encodeToString(CheckboxTileSchema.serializer(), checkbox) })
        }
    }

    @Test
    fun aSwitchWithoutAppearanceHasNoOptionalFields() = testCase {
        val switch = whenever { build<SwitchTileSchema> { Switch() } }

        then {
            assertNull(switch.colors)
            assertNull(switch.thumbIcon)
            assertEquals(emptyList(), listOf("colors", "thumbIcon").filter { "\"$it\"" in serializer.json.encodeToString(SwitchTileSchema.serializer(), switch) })
        }
    }

    @Test
    fun aRadioButtonWithoutAppearanceHasNoOptionalFields() = testCase {
        val radio = whenever { build<RadioButtonTileSchema> { RadioButton(groupId = "g") } }

        then {
            assertNull(radio.colors)
            assertEquals(emptyList(), listOf("colors", "thumbIcon").filter { "\"$it\"" in serializer.json.encodeToString(RadioButtonTileSchema.serializer(), radio) })
        }
    }


    @Test
    fun checkboxColorsReachTheSchema() = testCase {
        val tile = whenever {
            build<CheckboxTileSchema> {
                Checkbox(colors = checkboxColors(checkedBoxColor = color(themeColorPrimary())))
            }
        }

        then { assertEquals(CheckboxColorsSchema(checkedBoxColor = color(themeColorPrimary())), tile.colors) }
    }

    @Test
    fun switchColorsAndThumbIconReachTheSchema() = testCase {
        val tile = whenever {
            build<SwitchTileSchema> {
                Switch(
                    colors = switchColors(checkedTrackColor = color(themeColorTertiary())),
                    thumbIcon = IconSchema(name = "check")
                )
            }
        }

        then {
            assertEquals(SwitchColorsSchema(checkedTrackColor = color(themeColorTertiary())), tile.colors)
            assertEquals(IconSchema(name = "check"), tile.thumbIcon)
        }
    }

    @Test
    fun radioButtonColorsReachTheSchema() = testCase {
        val tile = whenever {
            build<RadioButtonTileSchema> {
                RadioButton(groupId = "g", colors = radioButtonColors(selectedColor = color(themeColorPrimary())))
            }
        }

        then { assertEquals(RadioButtonColorsSchema(selectedColor = color(themeColorPrimary())), tile.colors) }
    }
}

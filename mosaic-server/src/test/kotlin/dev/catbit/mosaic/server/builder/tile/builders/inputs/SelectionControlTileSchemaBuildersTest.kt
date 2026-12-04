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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class SelectionControlTileSchemaBuildersTest {

    private val serializer = MosaicSerializer()

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun controlsWithoutAppearanceHaveNoneOfTheNewFields() {
        val checkbox = build<CheckboxTileSchema> { Checkbox() }
        val switch = build<SwitchTileSchema> { Switch() }
        val radio = build<RadioButtonTileSchema> { RadioButton(groupId = "g") }

        assertNull(checkbox.colors)
        assertNull(switch.colors)
        assertNull(switch.thumbIcon)
        assertNull(radio.colors)
        val jsons = listOf(
            serializer.json.encodeToString(CheckboxTileSchema.serializer(), checkbox),
            serializer.json.encodeToString(SwitchTileSchema.serializer(), switch),
            serializer.json.encodeToString(RadioButtonTileSchema.serializer(), radio)
        )
        jsons.forEach { json ->
            assertFalse(json.contains("\"colors\""), json)
            assertFalse(json.contains("\"thumbIcon\""), json)
        }
    }

    @Test
    fun checkboxColorsReachTheSchema() {
        val tile = build<CheckboxTileSchema> {
            Checkbox(colors = checkboxColors(checkedBoxColor = color(themeColorPrimary())))
        }

        assertEquals(CheckboxColorsSchema(checkedBoxColor = color(themeColorPrimary())), tile.colors)
    }

    @Test
    fun switchColorsAndThumbIconReachTheSchema() {
        val tile = build<SwitchTileSchema> {
            Switch(
                colors = switchColors(checkedTrackColor = color(themeColorTertiary())),
                thumbIcon = IconSchema(name = "check")
            )
        }

        assertEquals(SwitchColorsSchema(checkedTrackColor = color(themeColorTertiary())), tile.colors)
        assertEquals(IconSchema(name = "check"), tile.thumbIcon)
    }

    @Test
    fun radioButtonColorsReachTheSchema() {
        val tile = build<RadioButtonTileSchema> {
            RadioButton(groupId = "g", colors = radioButtonColors(selectedColor = color(themeColorPrimary())))
        }

        assertEquals(RadioButtonColorsSchema(selectedColor = color(themeColorPrimary())), tile.colors)
    }
}

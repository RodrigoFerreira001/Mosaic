package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.buttonColors
import dev.catbit.mosaic.server.builder.style.buttonElevation
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class ButtonTileSchemaBuilderTest {

    private val serializer = MosaicSerializer()

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as ButtonTileSchema

    @Test
    fun aButtonWithoutAppearanceHasNoneOfTheNewFields() {
        val tile = build { Button(text = "Go") }

        assertNull(tile.shape)
        assertNull(tile.colors)
        assertNull(tile.elevation)
        assertNull(tile.border)
        assertNull(tile.contentPadding)
        val json = serializer.json.encodeToString(ButtonTileSchema.serializer(), tile)
        listOf("colors", "elevation", "border", "contentPadding", "shape").forEach { assertFalse(json.contains("\"$it\""), json) }
    }

    @Test
    fun everyNewParameterReachesTheSchema() {
        val padding = PaddingSchema(top = 4, end = 16, bottom = 4, start = 16)

        val tile = build {
            Button(
                text = "Go",
                shape = cutCornerShape(all = 8),
                colors = buttonColors(containerColor = color(themeColorPrimary())),
                elevation = buttonElevation(pressedElevation = elevation(4)),
                border = borderStroke(color(themeColorOutline()), 2),
                contentPadding = padding
            )
        }

        assertEquals(cutCornerShape(all = 8), tile.shape)
        assertEquals(ButtonColorsSchema(containerColor = color(themeColorPrimary())), tile.colors)
        assertEquals(ButtonElevationSchema(pressedElevation = elevation(4)), tile.elevation)
        assertEquals(borderStroke(color(themeColorOutline()), 2), tile.border)
        assertEquals(padding, tile.contentPadding)
    }

    @Test
    fun anyShapeSchemaIsAccepted() {
        val shape: ShapeSchema = themeShape(themeShapeMedium())

        assertEquals(shape, build { Button(text = "Go", shape = shape) }.shape)
    }

    @Test
    fun theFormerShapeHelpersNoLongerExist() {
        val exposed = Class.forName("dev.catbit.mosaic.server.builder.tile.builders.buttons.ButtonTileSchemaBuilderKt")
            .declaredMethods.map { it.name }

        assertFalse("squareButton" in exposed)
        assertFalse("roundedButton" in exposed)
    }
}

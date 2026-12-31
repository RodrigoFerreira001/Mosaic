package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.iconButtonColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class IconButtonTileSchemaBuilderTest {

    private val serializer = MosaicSerializer()
    private val star = IconSchema(name = "star")

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as IconButtonTileSchema

    @Test
    fun anIconButtonWithoutAppearanceHasNoOptionalFields() = testCase {
        val tile = whenever { build { IconButton(icon = star) } }

        then {
            assertNull(tile.colors)
            assertNull(tile.shape)
            assertNull(tile.border)
            val json = serializer.json.encodeToString(IconButtonTileSchema.serializer(), tile)
            listOf("colors", "shape", "border").forEach { assertFalse(json.contains("\"$it\""), json) }
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val tile = whenever {
            build {
                IconButton(
                    icon = star,
                    buttonType = outlinedIconButton(),
                    colors = iconButtonColors(contentColor = color(themeColorPrimary())),
                    shape = circleShape(),
                    border = borderStroke(color(themeColorOutline()), 2)
                )
            }
        }

        then {
            assertEquals(IconButtonColorsSchema(contentColor = color(themeColorPrimary())), tile.colors)
            assertEquals(circleShape(), tile.shape)
            assertEquals(borderStroke(color(themeColorOutline()), 2), tile.border)
            assertEquals(IconButtonTileSchema.Type.OUTLINED, tile.buttonType)
        }
    }
}

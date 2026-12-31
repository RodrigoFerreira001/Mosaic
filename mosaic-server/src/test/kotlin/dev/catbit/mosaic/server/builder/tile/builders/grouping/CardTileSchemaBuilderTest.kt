package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CardTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.cardColors
import dev.catbit.mosaic.server.builder.style.cardElevation
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class CardTileSchemaBuilderTest {

    private val serializer = MosaicSerializer()

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as CardTileSchema

    @Test
    fun aCardWithoutAppearanceHasNoOptionalFields() = testCase {
        val tile = whenever { build { Card { } } }

        then {
            assertNull(tile.shape)
            assertNull(tile.colors)
            assertNull(tile.elevation)
            assertNull(tile.border)
            assertNull(tile.enabled)
            val json = serializer.json.encodeToString(CardTileSchema.serializer(), tile)
            listOf("shape", "colors", "elevation", "border", "enabled").forEach { assertFalse(json.contains("\"$it\""), json) }
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val colors = given { cardColors(containerColor = color(themeColorPrimaryContainer())) }
        val elevation = given { cardElevation(defaultElevation = elevation(4)) }
        val border = given { borderStroke(color(themeColorOutline()), 2) }

        val tile = whenever {
            build {
                Card(
                    shape = themeShape(themeShapeLarge()),
                    colors = colors,
                    elevation = elevation,
                    border = border,
                    enabled = false
                ) { }
            }
        }

        then {
            assertEquals(ShapeSchema.Theme(ShapeSchema.Theme.Shape.LARGE), tile.shape)
            assertEquals(colors, tile.colors)
            assertEquals(elevation, tile.elevation)
            assertEquals(border, tile.border)
            assertEquals(false, tile.enabled)
        }
    }
}

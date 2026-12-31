package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.floatingActionButtonElevation
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class FloatingActionButtonTileSchemaBuilderTest {

    private val serializer = MosaicSerializer()
    private val add = IconSchema(name = "add")

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as FloatingActionButtonTileSchema

    @Test
    fun aFabWithoutAppearanceHasNoOptionalFields() = testCase {
        val tile = whenever { build { FloatingActionButton(icon = add) } }

        then {
            assertNull(tile.shape)
            assertNull(tile.containerColor)
            assertNull(tile.contentColor)
            assertNull(tile.elevation)
            val json = serializer.json.encodeToString(FloatingActionButtonTileSchema.serializer(), tile)
            listOf("shape", "containerColor", "contentColor", "elevation").forEach { assertFalse(json.contains("\"$it\""), json) }
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val tile = whenever {
            build {
                FloatingActionButton(
                    icon = add,
                    size = largeFloatingActionButton(),
                    shape = cutCornerShape(all = 16),
                    containerColor = color(themeColorTertiary()),
                    contentColor = color(themeColorOnTertiary()),
                    elevation = floatingActionButtonElevation(hoveredElevation = elevation(10))
                )
            }
        }

        then {
            assertEquals(cutCornerShape(all = 16), tile.shape)
            assertEquals(color(themeColorTertiary()), tile.containerColor)
            assertEquals(color(themeColorOnTertiary()), tile.contentColor)
            assertEquals(floatingActionButtonElevation(hoveredElevation = elevation(10)), tile.elevation)
            assertEquals(FloatingActionButtonTileSchema.Size.LARGE, tile.size)
        }
    }

    @Test
    fun everyMaterial3SizeHelperPicksItsSizeAndScalesTheIcon() = testCase {
        val expected = given {
            listOf(
                smallFloatingActionButton() to (FloatingActionButtonTileSchema.Size.SMALL to 24),
                standardFloatingActionButton() to (FloatingActionButtonTileSchema.Size.STANDARD to 24),
                expressiveMediumFloatingActionButton() to (FloatingActionButtonTileSchema.Size.EXPRESSIVE_MEDIUM to 28),
                largeFloatingActionButton() to (FloatingActionButtonTileSchema.Size.LARGE to 36),
            )
        }

        forEachCase(expected) { (helper, sizeAndIcon) ->
            val tile = whenever { build { FloatingActionButton(icon = add, size = helper) } }

            then {
                assertEquals(sizeAndIcon.first, tile.size, "${sizeAndIcon.first}")
                assertEquals(sizeAndIcon.second, tile.icon.size, "${sizeAndIcon.first}")
            }
        }
    }

    @Test
    fun theOriginalSizesScaleTheIconLikeTheirMaterial3Twins() = testCase {
        val results = whenever {
            listOf(
                build { FloatingActionButton(icon = add, size = FloatingActionButtonTileSchema.Size.DEFAULT) }.icon.size,
                build { FloatingActionButton(icon = add, size = FloatingActionButtonTileSchema.Size.MEDIUM) }.icon.size
            )
        }

        then { assertEquals(listOf(24, 28), results) }
    }

    @Suppress("DEPRECATION")
    @Test
    fun theMisspelledHelpersStillReturnTheOriginalSizes() = testCase {
        val results = whenever { listOf(defaultFloatingActionButon(), mediumFloatingActionButon(), largeFloatingActionButon()) }

        then {
            assertEquals(
                listOf(
                    FloatingActionButtonTileSchema.Size.DEFAULT,
                    FloatingActionButtonTileSchema.Size.MEDIUM,
                    FloatingActionButtonTileSchema.Size.LARGE
                ),
                results
            )
        }
    }
}

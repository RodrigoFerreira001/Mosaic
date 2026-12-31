package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorSecondary
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.divider.HorizontalDivider
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class SurfaceTileSchemaBuilderTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as SurfaceTileSchema

    @Test
    fun anUntouchedSurfaceHasNoneOfTheOptionalFields() = testCase {
        val s = whenever { build { Surface {} } }

        then {
            assertEquals(
                List(9) { null },
                listOf(s.shape, s.color, s.contentColor, s.tonalElevation, s.shadowElevation, s.border, s.enabled, s.selected, s.checked)
            )
        }
    }

    @Test
    fun everyParameterReachesTheSchema() = testCase {
        val s = whenever {
            build {
                Surface(
                    id = "s", shape = rectangleShape(), color = color(themeColorPrimary()), contentColor = color(themeColorSecondary()),
                    tonalElevation = elevation(2), shadowElevation = elevation(4),
                    border = borderStroke(color(themeColorPrimary()), 1), enabled = false, selected = true, checked = false
                ) {
                    HorizontalDivider(id = "d1")
                    HorizontalDivider(id = "d2")
                }
            }
        }

        then {
            assertEquals("s", s.id)
            assertEquals(color(themeColorPrimary()), s.color)
            assertEquals(color(themeColorSecondary()), s.contentColor)
            assertEquals(ElevationSchema.Dp(2), s.tonalElevation)
            assertEquals(ElevationSchema.Dp(4), s.shadowElevation)
            assertEquals(false, s.enabled)
            assertEquals(true, s.selected)
            assertEquals(false, s.checked)
            assertEquals(listOf("d1", "d2"), s.tiles.map { it.id })
        }
    }
}

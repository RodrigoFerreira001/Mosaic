package dev.catbit.mosaic.server.builder.tile.builders.menu

import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.menu.MenuTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.menuItemColors
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MenuTileSchemaBuilderTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as MenuTileSchema

    @Test
    fun anUntouchedMenuHasNoOptionalFields() = testCase {
        val m = whenever { build { Menu(items = { addMenuItem("a", "A") }) { } } }

        then {
            listOf(m.offsetX, m.offsetY, m.focusable, m.dismissOnBackPress, m.dismissOnClickOutside, m.shape, m.containerColor,
                m.tonalElevation, m.shadowElevation, m.border, m.colors, m.contentPadding, m.items.single().enabled).forEach { assertNull(it) }
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val colors = given { menuItemColors(textColor = color(themeColorPrimary())) }

        val m = whenever {
            build {
                Menu(
                    offsetX = 4, offsetY = 8, focusable = false, dismissOnBackPress = false, dismissOnClickOutside = false,
                    shape = rectangleShape(), containerColor = color(themeColorPrimary()),
                    tonalElevation = elevation(2), shadowElevation = elevation(6),
                    border = borderStroke(color(themeColorPrimary()), 2), colors = colors,
                    contentPadding = paddingValues(all = 4),
                    items = { addMenuItem("a", "A", enabled = false) }
                ) { }
            }
        }

        then {
            assertEquals(4, m.offsetX)
            assertEquals(8, m.offsetY)
            assertEquals(false, m.dismissOnClickOutside)
            assertEquals(ElevationSchema.Dp(6), m.shadowElevation)
            assertEquals(colors, m.colors)
            assertEquals(PaddingSchema(4, 4, 4, 4), m.contentPadding)
            assertEquals(false, m.items.single().enabled)
        }
    }
}

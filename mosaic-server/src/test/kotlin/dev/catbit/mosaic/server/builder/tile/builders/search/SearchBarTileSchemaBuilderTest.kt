package dev.catbit.mosaic.server.builder.tile.builders.search

import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SearchBarTileSchemaBuilderTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as SearchBarTileSchema

    @Test
    fun anUntouchedSearchBarHasNoOptionalFields() = testCase {
        val s = whenever { build { SearchBar() } }

        then {
            listOf(s.shape, s.containerColor, s.contentColor, s.tonalElevation, s.shadowElevation, s.border, s.suggestions, s.expanded).forEach { assertNull(it) }
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val s = whenever {
            build {
                SearchBar(
                    shape = rectangleShape(), containerColor = color(themeColorPrimary()), contentColor = color(themeColorPrimary()),
                    tonalElevation = elevation(2), shadowElevation = elevation(4),
                    border = borderStroke(color(themeColorPrimary()), 1),
                    suggestions = { Icon(id = "s1", icon = icon("history")); Icon(id = "s2", icon = icon("history")) },
                    expanded = true
                )
            }
        }

        then {
            assertEquals(ElevationSchema.Dp(4), s.shadowElevation)
            assertEquals(true, s.expanded)
            assertEquals(listOf("s1", "s2"), s.suggestions?.map { it.id })
        }
    }
}

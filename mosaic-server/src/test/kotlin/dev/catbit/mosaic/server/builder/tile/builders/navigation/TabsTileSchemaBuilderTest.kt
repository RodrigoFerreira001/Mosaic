package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabDividerSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabIndicatorSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.TabsTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TabsTileSchemaBuilderTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as TabsTileSchema

    @Test
    fun anUntouchedTileAndTabHaveNoOptionalFields() = testCase {
        val t = whenever { build { Tabs(selectedTabId = "a") { addTab("a", "A") } } }

        then {
            listOf(t.containerColor, t.contentColor, t.selectedContentColor, t.unselectedContentColor, t.indicator, t.divider,
                t.iconPosition, t.edgePadding, t.minTabWidth, t.tabItems.single().enabled).forEach { assertNull(it) }
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val t = whenever {
            build {
                Tabs(
                    selectedTabId = "a",
                    scrollable = true,
                    containerColor = color(themeColorPrimary()),
                    contentColor = ColorSchema.Hex("#112233"),
                    selectedContentColor = ColorSchema.Hex("#445566"),
                    unselectedContentColor = ColorSchema.Hex("#778899"),
                    indicator = tabIndicator(color = color(themeColorPrimary()), width = 24, height = 4, shape = rectangleShape()),
                    divider = tabDivider(visible = false, thickness = 2),
                    iconPosition = iconBeforeLabel(),
                    edgePadding = 16,
                    minTabWidth = 80
                ) { addTab("a", "A", enabled = false) }
            }
        }

        then {
            assertEquals(TabIndicatorSchema(color(themeColorPrimary()), 24, 4, ShapeSchema.Rectangle), t.indicator)
            assertEquals(TabDividerSchema(visible = false, thickness = 2), t.divider)
            assertEquals(TabsTileSchema.IconPosition.START, t.iconPosition)
            assertEquals(16, t.edgePadding)
            assertEquals(80, t.minTabWidth)
            assertEquals(ColorSchema.Hex("#445566"), t.selectedContentColor)
            assertEquals(false, t.tabItems.single().enabled)
        }
    }

    @Test
    fun theIconPositionHelpersMapToTheirValues() = testCase {
        val results = whenever { listOf(iconAboveLabel(), iconBeforeLabel()) }

        then { assertEquals(listOf(TabsTileSchema.IconPosition.TOP, TabsTileSchema.IconPosition.START), results) }
    }
}

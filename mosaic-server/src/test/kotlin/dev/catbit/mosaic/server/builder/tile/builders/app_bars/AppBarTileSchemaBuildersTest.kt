package dev.catbit.mosaic.server.builder.tile.builders.app_bars

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.BottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.style.containerInsetsNavigationBar
import dev.catbit.mosaic.server.builder.style.containerInsetsStatusBar
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.topAppBarColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppBarTileSchemaBuildersTest {

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun anUntouchedTopAppBarHasNoOptionalFields() = testCase {
        val t = whenever { build<TopAppBarTileSchema> { TopAppBar { SimpleText(text = "t") } } }

        then {
            listOf(t.colors, t.containerInsets, t.expandedHeight, t.collapsedHeight, t.contentPadding, t.subtitle, t.titleHorizontalAlignment,
                t.scrollBehavior).forEach { assertNull(it) }
        }
    }

    @Test
    fun anUntouchedBottomAppBarHasNoOptionalFields() = testCase {
        val b = whenever { build<BottomAppBarTileSchema> { BottomAppBar { } } }

        then { listOf(b.containerColor, b.contentColor, b.tonalElevation, b.contentPadding, b.containerInsets).forEach { assertNull(it) } }
    }

    @Test
    fun everyTopBarParameterReachesTheSchema() = testCase {
        val colors = given { topAppBarColors(containerColor = color(themeColorPrimary())) }
        val padding = given { paddingValues(horizontal = 8, vertical = 2) }

        val t = whenever {
            build<TopAppBarTileSchema> {
                TopAppBar(
                    colors = colors,
                    containerInsets = containerInsetsStatusBar(),
                    expandedHeight = 80,
                    collapsedHeight = 56,
                    contentPadding = padding,
                    subtitle = { SimpleText(id = "sub", text = "s") },
                    titleHorizontalAlignment = alignHorizontallyToCenter(),
                    scrollBehavior = exitUntilCollapsedScrollBehavior()
                ) { SimpleText(text = "t") }
            }
        }

        then {
            assertEquals(colors, t.colors)
            assertEquals(WindowInsetsSchema.StatusBar, t.containerInsets)
            assertEquals(80, t.expandedHeight)
            assertEquals(56, t.collapsedHeight)
            assertEquals(padding, t.contentPadding)
            assertEquals("sub", t.subtitle?.id)
            assertEquals(AlignmentSchema.Horizontal.Center, t.titleHorizontalAlignment)
            assertEquals(TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED, t.scrollBehavior)
        }
    }

    @Test
    fun theScrollBehaviorHelpersMapToTheirValues() = testCase {
        val results = whenever { listOf(pinnedScrollBehavior(), enterAlwaysScrollBehavior(), exitUntilCollapsedScrollBehavior()) }

        then {
            assertEquals(
                listOf(
                    TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.PINNED,
                    TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.ENTER_ALWAYS,
                    TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED
                ),
                results
            )
        }
    }

    @Test
    fun everyBottomBarParameterReachesTheSchema() = testCase {
        val b = whenever {
            build<BottomAppBarTileSchema> {
                BottomAppBar(
                    containerColor = color(themeColorPrimary()),
                    contentColor = ColorSchema.Hex("#FFFFFF"),
                    tonalElevation = elevation(6),
                    contentPadding = paddingValues(all = 4),
                    containerInsets = containerInsetsNavigationBar()
                ) { }
            }
        }

        then {
            assertEquals(color(themeColorPrimary()), b.containerColor)
            assertEquals(ColorSchema.Hex("#FFFFFF"), b.contentColor)
            assertEquals(ElevationSchema.Dp(6), b.tonalElevation)
            assertEquals(PaddingSchema(4, 4, 4, 4), b.contentPadding)
            assertEquals(WindowInsetsSchema.NavigationBar, b.containerInsets)
        }
    }
}

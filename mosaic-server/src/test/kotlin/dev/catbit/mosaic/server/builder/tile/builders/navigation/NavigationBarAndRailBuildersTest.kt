package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationRailTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.containerInsetsNavigationBar
import dev.catbit.mosaic.server.builder.style.containerInsetsStatusBar
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.navigationBarItemColors
import dev.catbit.mosaic.server.builder.style.navigationRailItemColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NavigationBarAndRailBuildersTest {

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun anUntouchedBarAndItsItemHaveNoOptionalFields() = testCase {
        val b = whenever { build<NavigationBarTileSchema> { NavigationBar(selectedItemId = "a") { item("a", icon("home"), "Home") } } }

        then {
            listOf(b.containerColor, b.contentColor, b.tonalElevation, b.containerInsets, b.colors, b.alwaysShowLabel,
                b.items.single().enabled, b.items.single().badgeText, b.items.single().selectedIcon).forEach { assertNull(it) }
        }
    }

    @Test
    fun anUntouchedRailAndItsItemHaveNoOptionalFields() = testCase {
        val r = whenever { build<NavigationRailTileSchema> { NavigationRail(selectedItemId = "a") { addItem("a", icon("home"), "Home") } } }

        then {
            listOf(r.containerColor, r.contentColor, r.containerInsets, r.colors, r.alwaysShowLabel, r.items.single().enabled,
                r.items.single().badgeText, r.items.single().selectedIcon).forEach { assertNull(it) }
        }
    }

    @Test
    fun everyNavigationBarParameterReachesTheSchema() = testCase {
        val colors = given { navigationBarItemColors(indicatorColor = color(themeColorPrimary())) }

        val b = whenever {
            build<NavigationBarTileSchema> {
                NavigationBar(
                    selectedItemId = "a",
                    containerColor = color(themeColorPrimary()),
                    contentColor = color(themeColorPrimary()),
                    tonalElevation = elevation(6),
                    containerInsets = containerInsetsNavigationBar(),
                    colors = colors,
                    alwaysShowLabel = false
                ) {
                    item("a", icon("home"), "Home", enabled = false, badgeText = "3", selectedIcon = icon("house"))
                }
            }
        }

        then {
            assertEquals(color(themeColorPrimary()), b.containerColor)
            assertEquals(ElevationSchema.Dp(6), b.tonalElevation)
            assertEquals(WindowInsetsSchema.NavigationBar, b.containerInsets)
            assertEquals(colors, b.colors)
            assertEquals(false, b.alwaysShowLabel)
            val item = b.items.single()
            assertEquals(false, item.enabled)
            assertEquals("3", item.badgeText)
            assertEquals(icon("house"), item.selectedIcon)
        }
    }

    @Test
    fun everyNavigationRailParameterReachesTheSchema() = testCase {
        val colors = given { navigationRailItemColors(indicatorColor = color(themeColorPrimary())) }

        val r = whenever {
            build<NavigationRailTileSchema> {
                NavigationRail(
                    selectedItemId = "a",
                    containerColor = color(themeColorPrimary()),
                    containerInsets = containerInsetsStatusBar(),
                    colors = colors,
                    alwaysShowLabel = true
                ) {
                    addItem("a", icon("home"), "Home", enabled = false, badgeText = "", selectedIcon = icon("house"))
                }
            }
        }

        then {
            assertEquals(WindowInsetsSchema.StatusBar, r.containerInsets)
            assertEquals(colors, r.colors)
            assertEquals(true, r.alwaysShowLabel)
            assertEquals("", r.items.single().badgeText)
            assertEquals(false, r.items.single().enabled)
        }
    }
}

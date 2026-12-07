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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NavigationBarAndRailBuildersTest {

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun untouchedTilesAndItemsHaveNoneOfTheNewFields() {
        val b = build<NavigationBarTileSchema> { NavigationBar(selectedItemId = "a") { item("a", icon("home"), "Home") } }
        val r = build<NavigationRailTileSchema> { NavigationRail(selectedItemId = "a") { addItem("a", icon("home"), "Home") } }

        listOf(b.containerColor, b.contentColor, b.tonalElevation, b.containerInsets, b.colors, b.alwaysShowLabel,
            b.items.single().enabled, b.items.single().badgeText, b.items.single().selectedIcon,
            r.containerColor, r.contentColor, r.containerInsets, r.colors, r.alwaysShowLabel,
            r.items.single().enabled, r.items.single().badgeText, r.items.single().selectedIcon).forEach { assertNull(it) }
    }

    @Test
    fun everyNavigationBarParameterReachesTheSchema() {
        val colors = navigationBarItemColors(indicatorColor = color(themeColorPrimary()))

        val b = build<NavigationBarTileSchema> {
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

    @Test
    fun everyNavigationRailParameterReachesTheSchema() {
        val colors = navigationRailItemColors(indicatorColor = color(themeColorPrimary()))

        val r = build<NavigationRailTileSchema> {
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

        assertEquals(WindowInsetsSchema.StatusBar, r.containerInsets)
        assertEquals(colors, r.colors)
        assertEquals(true, r.alwaysShowLabel)
        assertEquals("", r.items.single().badgeText)
        assertEquals(false, r.items.single().enabled)
    }
}

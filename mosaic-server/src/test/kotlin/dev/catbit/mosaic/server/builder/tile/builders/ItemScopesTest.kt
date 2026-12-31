package dev.catbit.mosaic.server.builder.tile.builders

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationRailTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.TabsTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ButtonGroupItemSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.FabMenuItemSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.SplitButtonItemSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationBarItemSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationRailItemSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ShortNavigationBarItemSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.TabItemSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.WideNavigationRailItemSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ItemScopesTest {

    private val home = icon("home")
    private val homeFilled = icon("home_filled")
    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    @Test
    fun splitButtonItemsKeepEveryFieldInOrderAndLeaveTheOptionalOnesNull() = testCase {
        val result = whenever {
            SplitButtonItemSchemaBuilderScope().apply {
                    item(id = "a", label = "A", icon = home, enabled = false)
                    item(id = "b", label = "B")
                }.build()
        }

        then {
            assertEquals(listOf(
                    SplitButtonTileSchema.SplitButtonItem(id = "a", label = "A", icon = home, enabled = false),
                    SplitButtonTileSchema.SplitButtonItem(id = "b", label = "B", icon = null, enabled = null)
                ), result)
        }
    }

    @Test
    fun fabMenuItemsKeepEveryFieldInOrderAndLeaveTheColorsNull() = testCase {
        val result = whenever {
            FabMenuItemSchemaBuilderScope().apply {
                    item(id = "a", label = "A", icon = home, containerColor = red, contentColor = blue)
                    item(id = "b", label = "B", icon = homeFilled)
                }.build()
        }

        then {
            assertEquals(listOf(
                    FloatingActionButtonMenuTileSchema.FabMenuItem(id = "a", label = "A", icon = home, containerColor = red, contentColor = blue),
                    FloatingActionButtonMenuTileSchema.FabMenuItem(id = "b", label = "B", icon = homeFilled, containerColor = null, contentColor = null)
                ), result)
        }
    }

    @Test
    fun buttonGroupClickableItemsAreNeverCheckedAndToggleableItemsCarryTheirState() = testCase {
        val result = whenever {
            ButtonGroupItemSchemaBuilderScope().apply {
                    clickableItem(id = "a", label = "A", icon = home, weight = 2f, enabled = false)
                    clickableItem(id = "b", label = "B")
                    toggleableItem(id = "c", label = "C", checked = true, icon = homeFilled, weight = 3f, enabled = true)
                    toggleableItem(id = "d", label = "D", checked = false)
                }.build()
        }

        then {
            assertEquals(listOf(
                    ButtonGroupTileSchema.ButtonGroupItem(id = "a", label = "A", icon = home, checked = null, weight = 2f, enabled = false),
                    ButtonGroupTileSchema.ButtonGroupItem(id = "b", label = "B", icon = null, checked = null, weight = null, enabled = null),
                    ButtonGroupTileSchema.ButtonGroupItem(id = "c", label = "C", icon = homeFilled, checked = true, weight = 3f, enabled = true),
                    ButtonGroupTileSchema.ButtonGroupItem(id = "d", label = "D", icon = null, checked = false, weight = null, enabled = null)
                ), result)
        }
    }

    @Test
    fun navigationBarItemsKeepEveryField() = testCase {
        val result = whenever {
            NavigationBarItemSchemaBuilderScope().apply {
                    item(id = "a", icon = home, label = "A", enabled = false, badgeText = "3", selectedIcon = homeFilled, screenId = "s", navigatorId = "n")
                    item(id = "b", icon = home)
                }.build()
        }

        then {
            assertEquals(listOf(
                    NavigationBarTileSchema.NavigationBarItem(id = "a", icon = home, label = "A", enabled = false, badgeText = "3", selectedIcon = homeFilled, screenId = "s", navigatorId = "n"),
                    NavigationBarTileSchema.NavigationBarItem(id = "b", icon = home, label = null, enabled = null, badgeText = null, selectedIcon = null, screenId = null, navigatorId = null)
                ), result)
        }
    }

    @Test
    fun navigationRailItemsKeepEveryField() = testCase {
        val result = whenever {
            NavigationRailItemSchemaBuilderScope().apply {
                    addItem(id = "a", icon = home, label = "A", enabled = false, badgeText = "3", selectedIcon = homeFilled, screenId = "s", navigatorId = "n")
                    addItem(id = "b", icon = home)
                }.build()
        }

        then {
            assertEquals(listOf(
                    NavigationRailTileSchema.NavigationRailItem(id = "a", icon = home, label = "A", enabled = false, badgeText = "3", selectedIcon = homeFilled, screenId = "s", navigatorId = "n"),
                    NavigationRailTileSchema.NavigationRailItem(id = "b", icon = home, label = null, enabled = null, badgeText = null, selectedIcon = null, screenId = null, navigatorId = null)
                ), result)
        }
    }

    @Test
    fun wideNavigationRailItemsKeepEveryField() = testCase {
        val result = whenever {
            WideNavigationRailItemSchemaBuilderScope().apply {
                    addItem(id = "a", icon = home, label = "A", enabled = false, badgeText = "3", selectedIcon = homeFilled, screenId = "s", navigatorId = "n")
                    addItem(id = "b", icon = home)
                }.build()
        }

        then {
            assertEquals(listOf(
                    WideNavigationRailTileSchema.WideNavigationRailItem(id = "a", icon = home, label = "A", enabled = false, badgeText = "3", selectedIcon = homeFilled, screenId = "s", navigatorId = "n"),
                    WideNavigationRailTileSchema.WideNavigationRailItem(id = "b", icon = home, label = null, enabled = null, badgeText = null, selectedIcon = null, screenId = null, navigatorId = null)
                ), result)
        }
    }

    @Test
    fun shortNavigationBarItemsKeepEveryField() = testCase {
        val result = whenever {
            ShortNavigationBarItemSchemaBuilderScope().apply {
                    addItem(id = "a", icon = home, label = "A", enabled = false, badgeText = "3", selectedIcon = homeFilled, screenId = "s", navigatorId = "n")
                    addItem(id = "b", icon = home)
                }.build()
        }

        then {
            assertEquals(listOf(
                    ShortNavigationBarTileSchema.ShortNavigationBarItem(id = "a", icon = home, label = "A", enabled = false, badgeText = "3", selectedIcon = homeFilled, screenId = "s", navigatorId = "n"),
                    ShortNavigationBarTileSchema.ShortNavigationBarItem(id = "b", icon = home, label = null, enabled = null, badgeText = null, selectedIcon = null, screenId = null, navigatorId = null)
                ), result)
        }
    }

    @Test
    fun tabItemsKeepEveryFieldAndMayHaveNeitherLabelNorIcon() = testCase {
        val result = whenever {
            TabItemSchemaBuilderScope().apply {
                    addTab(id = "a", label = "A", icon = home, badgeText = "3", enabled = false, screenId = "s", navigatorId = "n")
                    addTab(id = "b")
                }.build()
        }

        then {
            assertEquals(listOf(
                    TabsTileSchema.TabItem(id = "a", label = "A", icon = home, badgeText = "3", enabled = false, screenId = "s", navigatorId = "n"),
                    TabsTileSchema.TabItem(id = "b", label = null, icon = null, badgeText = null, enabled = null, screenId = null, navigatorId = null)
                ), result)
        }
    }
}

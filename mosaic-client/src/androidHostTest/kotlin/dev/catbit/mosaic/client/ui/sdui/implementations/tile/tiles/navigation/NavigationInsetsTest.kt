package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import android.graphics.Insets
import android.view.WindowInsets
import android.view.inspector.WindowInspector
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.BottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.FlexibleBottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationRailTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

/** The system areas a bar or a rail makes room for, which only Android can be given in a test. */
@OptIn(ExperimentalTestApi::class)
class NavigationInsetsTest : PlatformUiTest() {

    private val icon = IconSchema("home")

    private fun bar(insets: WindowInsetsSchema?): TileSchema = NavigationBarTileSchema(
        id = TILE, events = null, style = fixedStyle(width = 400), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        items = persistentListOf(NavigationBarTileSchema.NavigationBarItem("a", icon, "a")), selectedItemId = "a", containerInsets = insets
    )

    private fun shortBar(insets: WindowInsetsSchema?): TileSchema = ShortNavigationBarTileSchema(
        id = TILE, events = null, style = fixedStyle(width = 400), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        items = persistentListOf(ShortNavigationBarTileSchema.ShortNavigationBarItem("a", icon, "a")), selectedItemId = "a", containerInsets = insets
    )

    private fun rail(insets: WindowInsetsSchema?): TileSchema = NavigationRailTileSchema(
        id = TILE, events = null, style = fixedStyle(height = 400), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        items = persistentListOf(NavigationRailTileSchema.NavigationRailItem("a", icon, "a")), selectedItemId = "a", containerInsets = insets
    )

    private fun wideRail(insets: WindowInsetsSchema?): TileSchema = WideNavigationRailTileSchema(
        id = TILE, events = null, style = fixedStyle(height = 400), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        items = persistentListOf(WideNavigationRailTileSchema.WideNavigationRailItem("a", icon, "a")), selectedItemId = "a", containerInsets = insets
    )

    /** The height of the tile and where its item starts, on a phone with a status bar of 30 px and a navigation bar of 20 px. */
    private suspend fun TileScreen.room(tile: TileSchema): Pair<Int, Float> {
        show(tile)
        runOnIdle {
            WindowInspector.getGlobalWindowViews().forEach { view ->
                view.dispatchApplyWindowInsets(
                    WindowInsets.Builder()
                        .setInsets(WindowInsets.Type.statusBars(), Insets.of(0, 30, 0, 0))
                        .setInsets(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, 20))
                        .build()
                )
            }
        }
        waitForIdle()
        return node().fetchSemanticsNode().size.height to itemPlace("a").top
    }

    @Test
    fun aBarMakesRoomForTheAreaItIsGivenAndForTheNavigationBarByDefault() = tileScreenTest {
        listOf(::bar, ::shortBar).forEach { bar ->
            val (none, start) = room(bar(WindowInsetsSchema.CaptionBar))

            assertEquals(none + 20 to start, room(bar(WindowInsetsSchema.NavigationBar)), "${bar.name} navigation bar")
            assertEquals(none + 30 to start + 30, room(bar(WindowInsetsSchema.StatusBar)), "${bar.name} status bar")
            assertEquals(none + 20 to start, room(bar(null)), "${bar.name} default")
        }
    }

    @Test
    fun aRailMakesRoomForTheAreaItIsGivenAndForTheStatusBarByDefault() = tileScreenTest {
        listOf(::rail, ::wideRail).forEach { rail ->
            val (height, start) = room(rail(WindowInsetsSchema.CaptionBar))

            assertEquals(height to start, room(rail(WindowInsetsSchema.NavigationBar)), "${rail.name} navigation bar")
            assertEquals(height to start + 30, room(rail(WindowInsetsSchema.StatusBar)), "${rail.name} status bar")
            assertEquals(height to start + 30, room(rail(null)), "${rail.name} default")
        }
    }
}

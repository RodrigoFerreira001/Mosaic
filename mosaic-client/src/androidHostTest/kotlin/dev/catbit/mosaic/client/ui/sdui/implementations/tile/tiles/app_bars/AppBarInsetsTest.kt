package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars

import android.view.inspector.WindowInspector
import android.view.WindowInsets
import android.graphics.Insets
import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.BottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.FlexibleBottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

/** The system areas a bar makes room for, which only Android can be given in a test. */
@OptIn(ExperimentalTestApi::class)
class AppBarInsetsTest : PlatformUiTest() {

    private val base = fixedStyle(width = 400)

    private fun top(insets: WindowInsetsSchema?, style: TopAppBarTileSchema.TopAppBarStyle) = TopAppBarTileSchema(
        id = TILE, events = null, style = base, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        title = checkbox("title"), navigationIcon = checkbox("inside"), barStyle = style, containerInsets = insets
    )

    private fun bottom(insets: WindowInsetsSchema?) = BottomAppBarTileSchema(
        id = TILE, events = null, style = base, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        actions = persistentListOf(checkbox("inside")), containerInsets = insets
    )

    private fun flexible(insets: WindowInsetsSchema?) = FlexibleBottomAppBarTileSchema(
        id = TILE, events = null, style = base, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        content = persistentListOf(checkbox("inside")), containerInsets = insets
    )

    /** The height of the bar and where its content starts, on a phone with a status bar of 30 px and a navigation bar of 20 px. */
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
        return node().fetchSemanticsNode().size.height to place("inside").top
    }

    @Test
    fun aTopBarMakesRoomForTheAreaItIsGivenAndForTheStatusBarByDefault() = tileScreenTest {
        forEachCase(TopAppBarTileSchema.TopAppBarStyle.entries) { style ->
            val (none, start) = given { room(top(WindowInsetsSchema.CaptionBar, style)) }

            val (navigation, status, default) = whenever {
                listOf(WindowInsetsSchema.NavigationBar, WindowInsetsSchema.StatusBar, null).map { room(top(it, style)) }
            }

            then {
                assertEquals(none + 20 to start, navigation, "navigation bar")
                assertEquals(none + 30 to start + 30, status, "status bar")
                assertEquals(none + 30 to start + 30, default, "default")
            }
        }
    }

    @Test
    fun aBottomBarMakesRoomForTheAreaItIsGivenAndForTheNavigationBarByDefault() = tileScreenTest {
        forEachCase(listOf(::bottom, ::flexible)) { bar ->
            val (none, start) = given { room(bar(WindowInsetsSchema.CaptionBar)) }

            val (navigation, status, default) = whenever {
                listOf(WindowInsetsSchema.NavigationBar, WindowInsetsSchema.StatusBar, null).map { room(bar(it)) }
            }

            then {
                assertEquals(none + 20 to start, navigation, "navigation bar")
                assertEquals(none + 30 to start + 30, status, "status bar")
                assertEquals(none + 20 to start, default, "default")
            }
        }
    }
}

package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayDisplayCallbackHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_drawer_item.NavigationDrawerItemTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import org.koin.dsl.module
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ScreenDrawerStartsClosedTest {

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> =
        mapOf(NavigationDrawerItemTileSchema::class to NavigationDrawerItemTileRenderer)

    private val koin = module {
        single { SystemBroadcastChannel() }
        single { OverlayDisplayCallbackHolder() }
    }

    private val item = NavigationDrawerItemTileSchema(
        id = "i", label = "DrawerLabel", selected = false, style = StyleSchema.default(), events = null,
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE
    )

    private fun screen(drawer: Boolean) = ScreenTileSchema(
        id = "screen", tiles = persistentListOf(), events = null,
        navigationDrawerTiles = if (drawer) persistentListOf(item) else null,
        state = ScreenTileSchema.State.DISPLAYING, stackableOverlays = persistentMapOf()
    )

    private fun ComposeUiTest.show(schema: androidx.compose.runtime.State<ScreenTileSchema>) {
        val renderer = object : TileRenderer<ScreenTileSchema> {
            @androidx.compose.runtime.Composable
            override fun TileRenderingScope.Render(tileSchema: ScreenTileSchema) {
                with(ScreenTileRenderer) { Render(schema.value) }
            }
        }
        renderTile(renderer, schema.value, childRenderers = childRenderers, density = 2.625f, koinModule = koin)
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
    }

    @Test
    fun aDrawerPresentFromTheFirstCompositionStartsClosed() {
        runComposeUiTest {
            show(mutableStateOf(screen(drawer = true)))
            assertTrue(onNodeWithText("DrawerLabel").getBoundsInRoot().right <= 8.dp)
        }
    }

    @Test
    fun aDrawerThatAppearsAfterTheScreenWasShownStartsClosed() {
        runComposeUiTest {
            val schema = mutableStateOf(screen(drawer = false))
            show(schema)
            schema.value = screen(drawer = true)
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            val right = onNodeWithText("DrawerLabel").getBoundsInRoot().right
            assertTrue(right <= 8.dp, "drawer label right edge at $right")
        }
    }
}

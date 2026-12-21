package dev.catbit.mosaic.client.application

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationRouteRegistry
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NestedNavigationGraphTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import kotlinx.collections.immutable.persistentListOf
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import dev.catbit.mosaic.client.test.support.Recreation
import dev.catbit.mosaic.client.test.support.mosaicContent
import dev.catbit.mosaic.client.test.support.recreate
import dev.catbit.mosaic.client.test.support.awaitText

@OptIn(ExperimentalTestApi::class)
class StateRestorationTest : PlatformUiTest() {

    private fun text(label: String) = SimpleTextTileSchema(
        id = "t_$label", events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        text = label, color = null, typography = null, autoSize = null, fontSize = null, fontStyle = null, fontWeight = null,
        fontFamily = null, letterSpacing = null, textDecoration = null, textAlign = null, lineHeight = null, overflow = null,
        softWrap = null, maxLines = null, minLines = null
    )

    private fun nestedEntry(screenId: String) = NestedNavigationGraphTileSchema.Entry(
        screenId = screenId,
        initialTiles = persistentListOf(text("TAB_" + screenId.uppercase())),
        initialEvents = persistentListOf(),
        failureTiles = persistentListOf(),
        failureEvents = persistentListOf()
    )

    private val tabs = NestedNavigationGraphTileSchema(
        id = "tabs_graph",
        events = null,
        style = StyleSchema(size = SizeSchema(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fill())),
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        navigatorId = "tabs",
        entries = persistentListOf(nestedEntry("about"), nestedEntry("events")),
        startEntryId = "about"
    )

    private fun entry(screenId: String, tiles: List<TileSchema>, vararg links: DeepLinkSchema) = GraphModel.Entry(
        screenId = screenId,
        initialTiles = persistentListOf(*tiles.toTypedArray()),
        initialEvents = persistentListOf(),
        failureTiles = persistentListOf(),
        failureEvents = persistentListOf(),
        deepLinks = links.toList()
    )

    private val graph = GraphModel(
        entries = persistentListOf(
            entry("home", listOf(tabs)),
            entry(
                "detail", listOf(text("DETAIL")),
                DeepLinkSchema(
                    "detail/{id:int}",
                    listOf(RouteStep("home"), RouteStep("events", navigatorId = "tabs"), RouteStep("detail"))
                )
            ),
            entry("about", listOf(text("ABOUT_SCREEN")), DeepLinkSchema("about", listOf(RouteStep("about"))))
        ),
        startEntryId = "home"
    )

    private val holder = NavigatorsHolder(NavigationRouteRegistry())

    @AfterTest
    fun stopApplication() {
        stopKoin()
    }

    private fun ComposeUiTest.coldStartOnDetail(recreation: Recreation) {
        mosaicContent(recreation, graph, holder, MosaicNavigationConfig(initialDeepLink = "https://example.com/detail/7"))
        awaitText("DETAIL")
        waitUntil(timeoutMillis = 15_000) { holder.snapshot().root.size == 2 }
    }

    private fun assertRestoredRootAndPendingTab(processDeath: Boolean) = runComposeUiTest {
        val recreation = Recreation(processDeath)
        coldStartOnDetail(recreation)
        val before = holder.snapshot().root
        assertEquals(listOf("home", "detail"), before.map { it.screenId })
        assertEquals(7, before.last().arguments["id"])

        recreate(recreation)
        awaitText("DETAIL")
        waitUntil(timeoutMillis = 15_000) { holder.snapshot().root.size == 2 }

        assertEquals(before, holder.snapshot().root)

        runOnIdle { holder["root"]!!.goBack() }
        awaitText("TAB_EVENTS")
        assertEquals(listOf("events"), holder["tabs"]!!.snapshot().map { it.screenId })
    }

    @Test
    fun `after a configuration change the root stack and the pending tab are kept`() = assertRestoredRootAndPendingTab(processDeath = false)

    @Test
    fun `after process death the root stack and the pending tab are restored`() = assertRestoredRootAndPendingTab(processDeath = true)

    @Test
    fun `a nested stack navigated after launch is restored after process death`() = runComposeUiTest {
        val recreation = Recreation(processDeath = true)
        mosaicContent(recreation, graph, holder, MosaicNavigationConfig())
        awaitText("TAB_ABOUT")
        waitUntil(timeoutMillis = 15_000) { holder["tabs"] != null }
        runOnIdle { holder["tabs"]!!.navigate("events", mapOf("source" to "test")) }
        awaitText("TAB_EVENTS")
        val before = holder["tabs"]!!.snapshot()

        recreate(recreation)
        awaitText("TAB_EVENTS")
        waitUntil(timeoutMillis = 15_000) { holder["tabs"] != null }

        assertEquals(before, holder["tabs"]!!.snapshot())
        assertTrue(before.size == 2)
    }
}

package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.material_symbols.MaterialSymbolFontsConfig
import dev.catbit.material_symbols.MaterialSymbolsRenderingScope
import dev.catbit.mosaic.client.application.MosaicColorScheme
import dev.catbit.mosaic.client.di.MosaicModules
import dev.catbit.mosaic.client.logger.DefaultMosaicLogger
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.nested_navigation_graph.NestedNavigationGraphTileRenderer
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NestedNavigationGraphTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.modules.SerializersModule
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import org.koin.core.module.Module

@OptIn(ExperimentalTestApi::class)
class NestedNavigationGraphNavigationTest : PlatformUiTest() {

    private fun text(label: String) = SimpleTextTileSchema(
        id = "t_$label", events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        text = label, color = null, typography = null, autoSize = null, fontSize = null, fontStyle = null, fontWeight = null,
        fontFamily = null, letterSpacing = null, textDecoration = null, textAlign = null, lineHeight = null, overflow = null,
        softWrap = null, maxLines = null, minLines = null
    )

    private fun entry(screenId: String) = NestedNavigationGraphTileSchema.Entry(
        screenId = screenId,
        initialTiles = persistentListOf(text(screenId.uppercase())),
        initialEvents = persistentListOf(),
        failureTiles = persistentListOf(),
        failureEvents = persistentListOf()
    )

    private val graph = NestedNavigationGraphTileSchema(
        id = "graph",
        events = null,
        style = StyleSchema(size = SizeSchema(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fill())),
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        navigatorId = "tabs",
        entries = persistentListOf(entry("about"), entry("events")),
        startEntryId = "about"
    )

    private fun koin(): KoinApplication = koinApplication {
        modules(
            MosaicModules(
                applicationId = "test",
                baseUrl = "http://localhost",
                additionalModule = module { },
                logger = DefaultMosaicLogger(),
                colorScheme = MosaicColorScheme(lightColorScheme(), darkColorScheme()),
                tileDefinitions = emptyList(),
                eventDefinitions = emptyList(),
                eventTriggerDefinitions = emptyList(),
                drawableResources = emptyMap(),
                additionalSerializersModule = SerializersModule { },
            ).modules
        )
    }

    private fun androidx.compose.ui.test.ComposeUiTest.render(koin: KoinApplication) {
        setContent {
            KoinIsolatedContext(context = koin) {
                MaterialTheme {
                    MaterialSymbolsRenderingScope(MaterialSymbolFontsConfig()) {
                        val scope = TileRenderingScope(graph.id, graph.events) { }
                        with(NestedNavigationGraphTileRenderer) { scope.Render(graph) }
                    }
                }
            }
        }
    }

    private fun tabsEntries(vararg ids: String) = NavigationSnapshot(
        root = emptyList(),
        nested = mapOf("tabs" to ids.map { EntrySnapshot(it, emptyMap(), "i_$it") })
    )

    @Test
    fun `the graph starts at its start entry when nothing is pending`() = runComposeUiTest {
        render(koin())

        onNodeWithText("ABOUT").assertExists()
        onNodeWithText("EVENTS").assertDoesNotExist()
    }

    @Test
    fun `a step held before the navigator exists makes it start at that entry`() = runComposeUiTest {
        val koin = koin()
        koin.koin.get<NavigatorsHolder>().apply(tabsEntries("events"))

        render(koin)

        onNodeWithText("EVENTS").assertExists()
        onNodeWithText("ABOUT").assertDoesNotExist()
    }

    @Test
    fun `a step applied after the navigator exists resets it`() = runComposeUiTest {
        val koin = koin()
        render(koin)
        onNodeWithText("ABOUT").assertExists()

        runOnIdle { koin.koin.get<NavigatorsHolder>().apply(tabsEntries("events")) }
        waitForIdle()

        onNodeWithText("EVENTS").assertExists()
    }

    @Test
    fun `the navigator is registered while shown and the held step is consumed once`() = runComposeUiTest {
        val koin = koin()
        val holder = koin.koin.get<NavigatorsHolder>()
        holder.apply(tabsEntries("events"))

        render(koin)

        assertEquals(null, holder.consumePending("tabs"))
        assertEquals(listOf("events"), holder["tabs"]?.snapshot()?.map { it.screenId })
    }
}

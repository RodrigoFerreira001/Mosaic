package dev.catbit.mosaic.client.application

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationRouteRegistry
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.dsl.module
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import dev.catbit.mosaic.client.test.support.FakeMosaicRepository
import dev.catbit.mosaic.client.test.support.composeTestCase

@OptIn(ExperimentalTestApi::class)
class DeepLinkNavigationTest : PlatformUiTest() {

    private fun text(label: String) = SimpleTextTileSchema(
        id = "t_$label", events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        text = label, color = null, typography = null, autoSize = null, fontSize = null, fontStyle = null, fontWeight = null,
        fontFamily = null, letterSpacing = null, textDecoration = null, textAlign = null, lineHeight = null, overflow = null,
        softWrap = null, maxLines = null, minLines = null
    )

    private fun entry(screenId: String, vararg links: DeepLinkSchema) = GraphModel.Entry(
        screenId = screenId,
        initialTiles = persistentListOf(text(screenId.uppercase())),
        initialEvents = persistentListOf(),
        failureTiles = persistentListOf(),
        failureEvents = persistentListOf(),
        deepLinks = links.toList()
    )

    private val graph = GraphModel(
        entries = persistentListOf(
            entry("home"),
            entry("about", DeepLinkSchema("about", listOf(RouteStep("about")))),
            entry("tileDetails", DeepLinkSchema("tiles/{event}", listOf(RouteStep("home"), RouteStep("tileDetails"))))
        ),
        startEntryId = "home"
    )

    private val holder = NavigatorsHolder(NavigationRouteRegistry())

    @AfterTest
    fun stopApplication() {
        stopKoin()
    }

    private fun ComposeUiTest.render(config: MosaicNavigationConfig = MosaicNavigationConfig()) {
        setContent {
            MosaicApplication(
                applicationId = "test",
                baseUrl = "http://localhost",
                dependencyInjectionConfig = mosaicDependencyInjectionConfig(
                    additionalKoinModule = module {
                        single<dev.catbit.mosaic.client.data.repository.MosaicRepository> { FakeMosaicRepository(graph) }
                        single { holder }
                    }
                ),
                navigationConfig = config,
                appSplash = { }
            )
        }
    }

    private fun ComposeUiTest.awaitText(label: String) {
        waitUntil(timeoutMillis = 15_000) { onAllNodesWithTextCount(label) > 0 }
        waitUntil(timeoutMillis = 15_000) { holder.snapshot().root.isNotEmpty() }
    }

    private fun ComposeUiTest.onAllNodesWithTextCount(label: String) =
        onAllNodes(androidx.compose.ui.test.hasText(label)).fetchSemanticsNodes().size

    private fun rootIds() = holder.snapshot().root.map { it.screenId }

    @Test
    fun `cold start with a link opens its route with the synthetic stack`() = composeTestCase {
        given { render(MosaicNavigationConfig(initialDeepLink = "https://example.com/tiles/Button")) }

        whenever { awaitText("TILEDETAILS") }

        then {
            assertEquals(listOf("home", "tileDetails"), rootIds())
            assertEquals("Button", holder.snapshot().root.last().arguments["event"])
        }
    }

    @Test
    fun `cold start with an unknown link opens the start entry`() = composeTestCase {
        given { render(MosaicNavigationConfig(initialDeepLink = "nothing/here")) }

        whenever { awaitText("HOME") }

        then { assertEquals(listOf("home"), rootIds()) }
    }

    @Test
    fun `cold start without a link opens the start entry`() = composeTestCase {
        given { render() }

        whenever { awaitText("HOME") }

        then { assertEquals(listOf("home"), rootIds()) }
    }

    @Test
    fun `a link received while running replaces the stack`() = composeTestCase {
        val links = given { MutableSharedFlow<String>(extraBufferCapacity = 1) }

        given {
            render(MosaicNavigationConfig(deepLinks = links))
            awaitText("HOME")
        }

        val before = given { holder.snapshot().root.single().instanceId }

        whenever {
            runOnIdle { links.tryEmit("about") }
            awaitText("ABOUT")
        }

        then {
            assertEquals(listOf("about"), rootIds())
            assertEquals(false, holder.snapshot().root.any { it.instanceId == before })
        }
    }

    @Test
    fun `an unknown link received while running changes nothing`() = composeTestCase {
        val links = given { MutableSharedFlow<String>(extraBufferCapacity = 1) }

        given {
            render(MosaicNavigationConfig(deepLinks = links))
            awaitText("HOME")
        }

        val before = given { holder.snapshot().root }

        whenever {
            runOnIdle { links.tryEmit("nothing/here") }
            waitForIdle()
        }

        then {
            assertEquals(before, holder.snapshot().root)
            onNodeWithText("HOME").assertExists()
        }
    }

    @Test
    fun `a link flow value emitted before the graph loads is applied once it is displayed`() = composeTestCase {
        val links = given { MutableSharedFlow<String>(replay = 1) }

        given {
            links.tryEmit("about")
            render(MosaicNavigationConfig(deepLinks = links))
        }

        whenever { awaitText("ABOUT") }

        then { assertEquals(listOf("about"), rootIds()) }
    }
}

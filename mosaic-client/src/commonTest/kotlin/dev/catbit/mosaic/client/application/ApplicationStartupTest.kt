package dev.catbit.mosaic.client.application

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.logger.DefaultMosaicLogger
import androidx.compose.ui.test.SemanticsMatcher
import dev.catbit.mosaic.client.test.support.FakeMosaicRepository
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.ui.modifiers.APP_FAILURE_RETRY_TEST_TAG
import dev.catbit.mosaic.client.ui.modifiers.APP_FAILURE_TEST_TAG
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ApplicationStartupTest : PlatformUiTest() {

    private val graph = GraphModel(
        entries = persistentListOf(
            GraphModel.Entry(
                screenId = "home",
                initialTiles = persistentListOf(
                    SimpleTextTileSchema(
                        id = "t_home", events = null, style = StyleSchema.default(), searchableTerms = null,
                        visibility = TileSchema.Visibility.VISIBLE,
                        text = "HOME", color = null, typography = null, autoSize = null, fontSize = null, fontStyle = null,
                        fontWeight = null, fontFamily = null, letterSpacing = null, textDecoration = null, textAlign = null,
                        lineHeight = null, overflow = null, softWrap = null, maxLines = null, minLines = null
                    )
                ),
                initialEvents = persistentListOf(),
                failureTiles = persistentListOf(),
                failureEvents = persistentListOf()
            )
        ),
        startEntryId = "home"
    )

    private class FailingOnceRepository(
        graph: GraphModel,
        private val retryAnswer: CompletableDeferred<Unit>
    ) : MosaicRepository by FakeMosaicRepository(graph) {
        private val delegate = FakeMosaicRepository(graph)
        var graphRequests = 0

        override suspend fun getInitialGraph(): Result<GraphModel> {
            graphRequests++
            if (graphRequests == 1) return Result.failure(IllegalStateException("offline"))
            retryAnswer.await()
            return delegate.getInitialGraph()
        }
    }

    @AfterTest
    fun stopApplication() {
        stopKoin()
    }

    private fun ComposeUiTest.render(repository: MosaicRepository) = setContent {
        MosaicApplication(
            applicationId = "test",
            baseUrl = "http://localhost",
            dependencyInjectionConfig = mosaicDependencyInjectionConfig(
                additionalKoinModule = module { single<MosaicRepository> { repository } }
            ),
            appSplash = { Box(Modifier.testTag("splash")) }
        )
    }

    private fun ComposeUiTest.awaitNode(matcher: SemanticsMatcher) =
        waitUntil(timeoutMillis = 15_000) { onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun `the splash shows while the graph loads and then the start screen replaces it`() = composeTestCase {
        given { render(FakeMosaicRepository(graph)) }

        whenever {
            awaitNode(hasTestTag("splash"))
            awaitNode(hasText("HOME"))
        }

        then { onNodeWithTag("splash").assertDoesNotExist() }
    }

    @Test
    fun `a failed graph shows the failure screen`() = composeTestCase {
        val retryAnswer = given { CompletableDeferred<Unit>() }
        val repository = given { FailingOnceRepository(graph, retryAnswer) }

        whenever {
            render(repository)
            awaitNode(hasTestTag(APP_FAILURE_TEST_TAG))
        }

        then {
            onNodeWithText("Something went wrong").assertExists()
            onNodeWithText("We couldn't load the content. Please check your connection and try again.").assertExists()
            onNodeWithTag(APP_FAILURE_RETRY_TEST_TAG).assertIsEnabled()
            onNodeWithText("Try again").assertExists()
        }
    }

    @Test
    fun `trying again disables the button while the graph loads`() = composeTestCase {
        val retryAnswer = given { CompletableDeferred<Unit>() }
        val repository = given { FailingOnceRepository(graph, retryAnswer) }

        given {
            render(repository)
            awaitNode(hasTestTag(APP_FAILURE_TEST_TAG))
        }

        whenever {
            onNodeWithTag(APP_FAILURE_RETRY_TEST_TAG).performClick()
            waitUntil(timeoutMillis = 15_000) { repository.graphRequests == 2 }
            waitForIdle()
        }

        then {
            onNodeWithTag(APP_FAILURE_RETRY_TEST_TAG).assertIsNotEnabled()
            onNodeWithText("Try again").assertDoesNotExist()
        }
    }

    @Test
    fun `trying again loads the graph`() = composeTestCase {
        val retryAnswer = given { CompletableDeferred<Unit>() }
        val repository = given { FailingOnceRepository(graph, retryAnswer) }

        given {
            render(repository)
            awaitNode(hasTestTag(APP_FAILURE_TEST_TAG))
            onNodeWithTag(APP_FAILURE_RETRY_TEST_TAG).performClick()
            waitUntil(timeoutMillis = 15_000) { repository.graphRequests == 2 }
            waitForIdle()
        }

        whenever {
            retryAnswer.complete(Unit)
            awaitNode(hasText("HOME"))
        }

        then {
            onNodeWithTag(APP_FAILURE_TEST_TAG).assertDoesNotExist()
            assertEquals(2, repository.graphRequests)
        }
    }

    private class CountingRepository(graph: GraphModel) : MosaicRepository by FakeMosaicRepository(graph) {
        private val delegate = FakeMosaicRepository(graph)
        var graphRequests = 0

        override suspend fun getInitialGraph(): Result<GraphModel> {
            graphRequests++
            return delegate.getInitialGraph()
        }
    }

    @Test
    fun `a parent recomposition keeps the running app without loading the graph again`() = composeTestCase {
        val repository = given { CountingRepository(graph) }
        val config = given { mosaicDependencyInjectionConfig(additionalKoinModule = module { single<MosaicRepository> { repository } }) }
        val splash: @Composable BoxScope.() -> Unit = given { { Box(Modifier.testTag("splash")) } }

        var parentPasses by mutableStateOf(0)

        whenever {
            setContent {
                Text("parent=$parentPasses")
                MosaicApplication(applicationId = "test", baseUrl = "http://localhost", dependencyInjectionConfig = config, appSplash = splash)
            }
            awaitNode(hasText("HOME"))
        }

        then {
            parentPasses++

            onNodeWithText("parent=1").assertExists()
            onNodeWithText("HOME").assertExists()
            assertEquals(1, repository.graphRequests)
        }
    }

    @Test
    fun `the default dependency injection config adds nothing to the framework`() = testCase {
        val config = whenever { mosaicDependencyInjectionConfig() }

        then {
            assertEquals(DefaultMosaicLogger::class, config.logger::class)
            assertEquals(emptyList(), config.tileDefinitions)
            assertEquals(emptyList(), config.eventDefinitions)
            assertEquals(emptyList(), config.eventTriggerDefinition)
            assertEquals(emptyMap(), config.drawableResources)
        }
    }
}

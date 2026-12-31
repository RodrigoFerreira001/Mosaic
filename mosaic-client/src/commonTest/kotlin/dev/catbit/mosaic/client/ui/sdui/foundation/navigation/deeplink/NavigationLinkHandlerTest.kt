package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink

import androidx.navigation3.runtime.NavBackStack
import dev.catbit.mosaic.client.logger.Level
import dev.catbit.mosaic.client.test.support.RecordingLogger
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.GraphUIState
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationController
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser.NavigationFragmentCodec
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.InMemoryNavigationStateStore
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NavigationLinkHandlerTest {

    private val graph = GraphUIState(
        entries = listOf(
            GraphUIState.Entry("home"),
            GraphUIState.Entry("about"),
            GraphUIState.Entry(
                "details",
                deepLinks = listOf(DeepLinkSchema("items/{id}", listOf(RouteStep("home"), RouteStep("details"))))
            )
        ),
        startEntryId = "home"
    )

    private val logger = RecordingLogger()
    private val navigators = NavigatorsHolder()
    private val handler = NavigationLinkHandler(navigators, logger, InMemoryNavigationStateStore())
    private val root by lazy {
        NavigationController(NavBackStack<ScreenNavKey>().apply { add(ScreenNavKey("home")) })
            .also { navigators.registerNavigator(NavigatorsHolder.ROOT_NAVIGATOR_ID, it) }
    }

    private fun stack() = root.backStack.map { it.id }

    private fun warnings() = logger.messages.filter { it.first == Level.WARNING }.map { it.second }

    private val storedLocation = NavigationFragmentCodec(DeepLinkResolver(graph), emptyList()).encode(
        NavigationSnapshot(root = listOf(EntrySnapshot("home", emptyMap(), "a"), EntrySnapshot("about", emptyMap(), "b")))
    )

    @Test
    fun theInitialLinkGivesTheStartStack() = testCase {
        val start = whenever { handler.startWith(graph, "items/7") }

        then {
            assertEquals(listOf("home", "details"), start?.map { it.id })
            assertEquals(mapOf<String, Any>("id" to "7"), start?.last()?.navigationData?.data)
        }
    }

    @Test
    fun withoutALinkTheGraphStartEntryIsUsed() = testCase {
        val result = whenever { handler.startWith(graph, null) }

        then { assertNull(result) }
    }

    @Test
    fun aStoredLocationLinkIsDecodedInsteadOfResolved() = testCase {
        given { assertTrue(storedLocation.startsWith(NavigationFragmentCodec.RESERVED_PREFIX), storedLocation) }

        val start = whenever { handler.startWith(graph, storedLocation) }

        then {
            assertEquals(listOf("home", "about"), start?.map { it.id })
            assertTrue(warnings().isEmpty(), warnings().toString())
        }
    }

    @Test
    fun anUnreadableStoredLocationIsLoggedAndIgnored() = testCase {
        val results = whenever { listOf(handler.startWith(graph, "~/not-a-location"), warnings()) }

        then { assertEquals(listOf(null, listOf("Deep link ignored: the stored location in \"~/not-a-location\" cannot be read")), results) }
    }

    @Test
    fun aLinkReceivedBeforeTheGraphLoadsWinsOverTheInitialOne() = testCase {
        given { handler.receive("items/1") }

        val start = whenever { handler.startWith(graph, "items/2") }

        then { assertEquals("1", start?.last()?.navigationData?.data?.get("id")) }
    }

    @Test
    fun aReceivedLinkReplacesTheWholeStack() = testCase {
        given {
            handler.startWith(graph, null)
            root
        }

        whenever { handler.receive("items/3") }

        then { assertEquals(listOf("home", "details"), stack()) }
    }

    @Test
    fun anUnknownLinkIsLoggedAndChangesNothing() = testCase {
        given {
            handler.startWith(graph, null)
            root
        }

        whenever { handler.receive("nowhere/3") }

        then {
            assertEquals(listOf("home"), stack())
            assertEquals(1, warnings().size, warnings().toString())
            assertTrue(warnings().single().startsWith("Deep link ignored: "), warnings().toString())
        }
    }

    @Test
    fun aLinkThatArrivesBeforeTheRootNavigatorIsAppliedOnceItExists() = testCase {
        given {
            handler.startWith(graph, null)
            handler.receive("items/4")
            handler.flushHeldLink()
            assertEquals(listOf("home"), stack())
        }

        whenever { handler.flushHeldLink() }

        then { assertEquals(listOf("home", "details"), stack()) }
    }

    @Test
    fun aHeldLinkIsAppliedOnlyOnce() = testCase {
        given {
            handler.startWith(graph, null)
            handler.receive("items/4")
            handler.flushHeldLink()
            assertEquals(listOf("home"), stack())
            handler.flushHeldLink()
            assertEquals(listOf("home", "details"), stack())
        }

        whenever {
            root.goBack()
            handler.flushHeldLink()
        }

        then { assertEquals(listOf("home"), stack()) }
    }
}

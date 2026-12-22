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
    fun theInitialLinkGivesTheStartStack() {
        val start = handler.startWith(graph, "items/7")

        assertEquals(listOf("home", "details"), start?.map { it.id })
        assertEquals(mapOf<String, Any>("id" to "7"), start?.last()?.navigationData?.data)
    }

    @Test
    fun withoutALinkTheGraphStartEntryIsUsed() {
        assertNull(handler.startWith(graph, null))
    }

    @Test
    fun aStoredLocationLinkIsDecodedInsteadOfResolved() {
        assertTrue(storedLocation.startsWith(NavigationFragmentCodec.RESERVED_PREFIX), storedLocation)

        val start = handler.startWith(graph, storedLocation)

        assertEquals(listOf("home", "about"), start?.map { it.id })
        assertTrue(warnings().isEmpty(), warnings().toString())
    }

    @Test
    fun anUnreadableStoredLocationIsLoggedAndIgnored() {
        assertNull(handler.startWith(graph, "~/not-a-location"))
        assertEquals(listOf("Deep link ignored: the stored location in \"~/not-a-location\" cannot be read"), warnings())
    }

    @Test
    fun aLinkReceivedBeforeTheGraphLoadsWinsOverTheInitialOne() {
        handler.receive("items/1")

        val start = handler.startWith(graph, "items/2")

        assertEquals("1", start?.last()?.navigationData?.data?.get("id"))
    }

    @Test
    fun aReceivedLinkReplacesTheWholeStack() {
        handler.startWith(graph, null)
        root

        handler.receive("items/3")

        assertEquals(listOf("home", "details"), stack())
    }

    @Test
    fun anUnknownLinkIsLoggedAndChangesNothing() {
        handler.startWith(graph, null)
        root

        handler.receive("nowhere/3")

        assertEquals(listOf("home"), stack())
        assertEquals(1, warnings().size, warnings().toString())
        assertTrue(warnings().single().startsWith("Deep link ignored: "), warnings().toString())
    }

    @Test
    fun aLinkThatArrivesBeforeTheRootNavigatorIsAppliedOnceItExists() {
        handler.startWith(graph, null)
        handler.receive("items/4")
        handler.flushHeldLink()

        assertEquals(listOf("home"), stack())
        handler.flushHeldLink()
        assertEquals(listOf("home", "details"), stack())

        root.goBack()
        handler.flushHeldLink()
        assertEquals(listOf("home"), stack())
    }
}

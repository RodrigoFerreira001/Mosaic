package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import dev.catbit.mosaic.client.application.BrowserNavigationMode
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink.DeepLinkResolver
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope

class BrowserNavigationBinderTest {

    private val deepLinks = listOf(
        DeepLinkSchema("home", listOf(RouteStep("home"))),
        DeepLinkSchema("tiles/{event}", listOf(RouteStep("home"), RouteStep("tileDetails"))),
        DeepLinkSchema("pagination", listOf(RouteStep("home"), RouteStep("pagination"))),
        DeepLinkSchema("home/about", listOf(RouteStep("home"), RouteStep("about", navigatorId = "tabs"))),
        DeepLinkSchema("home/events", listOf(RouteStep("home"), RouteStep("events", navigatorId = "tabs"))),
    )

    private val codec = NavigationFragmentCodec(
        DeepLinkResolver(setOf("home", "tileDetails", "pagination"), deepLinks),
        deepLinks
    )

    private fun entry(screen: String, vararg args: Pair<String, Any>) =
        EntrySnapshot(screen, mapOf(*args), screen + args.joinToString { it.second.toString() })

    private fun home(tab: String = "about") =
        NavigationSnapshot(listOf(entry("home")), mapOf("tabs" to listOf(entry(tab))))

    private fun details(event: String) =
        NavigationSnapshot(listOf(entry("home"), entry("tileDetails", "event" to event)))

    private class FakeTree(start: NavigationSnapshot) : NavigationTreePort {
        val locations = MutableStateFlow(start)
        val applied = mutableListOf<NavigationSnapshot>()

        override fun apply(snapshot: NavigationSnapshot) {
            applied += snapshot
            locations.value = snapshot
        }

        override fun goBackInnermost(): Boolean {
            val current = locations.value
            val nestedTarget = current.nested.entries.lastOrNull { it.value.size > 1 }
            locations.value = when {
                nestedTarget != null -> current.copy(nested = current.nested + (nestedTarget.key to nestedTarget.value.dropLast(1)))
                current.root.size > 1 -> current.copy(root = current.root.dropLast(1))
                else -> return false
            }
            return true
        }

        fun navigate(next: NavigationSnapshot) {
            locations.value = next
        }
    }

    private fun scenario(
        mode: BrowserNavigationMode,
        start: NavigationSnapshot,
        api: FakeBrowserApi = FakeBrowserApi(),
        body: suspend TestCase<TestScope>.(FakeBrowserApi, FakeTree) -> Unit
    ) = runTest {
        val tree = FakeTree(start)
        val binder = BrowserNavigationBinder(api, mode, codec, tree, settleMillis = 20)
        val job: Job = launch { binder.run(tree.locations) }
        delay(100)
        try {
            testCase<TestScope>(this) { body(api, tree) }
        } finally {
            job.cancel()
        }
    }

    private suspend fun settle() = delay(120)

    @Test
    fun `chronological start writes the location over the first entry`() = coroutineTestCase {
        val (api, tree) = given { FakeBrowserApi() to FakeTree(home()) }

        whenever {
            backgroundScope.launch { BrowserNavigationBinder(api, BrowserNavigationMode.Chronological, codec, tree, settleMillis = 20).run(tree.locations) }
            settle()
        }

        then {
            assertEquals(1, api.length)
            assertEquals("home/about", api.fragment)
        }
    }

    @Test
    fun `chronological navigation adds an entry`() = scenario(BrowserNavigationMode.Chronological, home()) { api, tree ->
        whenever {
            tree.navigate(details("Button"))
            settle()
        }

        then {
            assertEquals(2, api.length)
            assertEquals("tiles/Button", api.fragment)
        }
    }

    @Test
    fun `chronological back returns to the previous entry`() = scenario(BrowserNavigationMode.Chronological, home()) { api, tree ->
        given {
            tree.navigate(details("Button"))
            settle()
        }

        whenever {
            api.back()
            settle()
        }

        then {
            assertEquals(home(), tree.applied.last().let { home(it.nested.getValue("tabs").last().screenId) })
            assertTrue(api.canGoForward)
        }
    }

    @Test
    fun `chronological forward returns to the entry that back left`() = scenario(BrowserNavigationMode.Chronological, home()) { api, tree ->
        given {
            tree.navigate(details("Button"))
            settle()
            api.back()
            settle()
        }

        whenever {
            api.forward()
            settle()
        }

        then {
            assertEquals("tileDetails", tree.applied.last().root.last().screenId)
            assertEquals("Button", tree.applied.last().root.last().arguments["event"])
            assertEquals(2, api.length)
        }
    }

    @Test
    fun `chronological nested tab change is a history entry`() = scenario(BrowserNavigationMode.Chronological, home("about")) { api, tree ->
        given {
            tree.navigate(home("events"))
            settle()
            assertEquals(2, api.length)
        }

        whenever {
            api.back()
            settle()
        }

        then { assertEquals("about", tree.applied.last().nested.getValue("tabs").last().screenId) }
    }

    @Test
    fun `chronological typed fragment becomes a normal entry and back returns`() = scenario(BrowserNavigationMode.Chronological, home()) { api, tree ->
        given {
            api.type("/tiles/Button")
            settle()
            assertEquals("Button", tree.applied.last().root.last().arguments["event"])
            assertEquals("tiles/Button", api.fragment)
            assertEquals(2, api.length)
            assertTrue(api.state!!.startsWith("c:"))
        }

        whenever {
            api.back()
            settle()
        }

        then { assertEquals("about", tree.applied.last().nested.getValue("tabs").last().screenId) }
    }

    @Test
    fun `chronological unknown fragment restores the address bar`() = scenario(BrowserNavigationMode.Chronological, home()) { api, tree ->
        whenever {
            api.type("nothing/here")
            settle()
        }

        then {
            assertEquals("home/about", api.fragment)
            assertTrue(tree.applied.isEmpty())
        }
    }

    @Test
    fun `hierarchical start keeps two entries and later navigation does not grow history`() = scenario(BrowserNavigationMode.Hierarchical, home()) { api, tree ->
        given {
            assertEquals(2, api.length)
            assertTrue(api.state!!.startsWith("top:"))
        }

        whenever {
            tree.navigate(details("Button"))
            settle()
            tree.navigate(details("Switch"))
            settle()
            tree.navigate(NavigationSnapshot(listOf(entry("home"), entry("pagination"))))
            settle()
        }

        then {
            assertEquals(2, api.length)
            assertEquals("pagination", api.fragment)
        }
    }

    @Test
    fun `hierarchical back pops the stack and keeps the page`() = scenario(BrowserNavigationMode.Hierarchical, details("Button")) { api, tree ->
        whenever {
            api.back()
            settle()
        }

        then {
            assertEquals(listOf("home"), tree.locations.value.root.map { it.screenId })
            assertFalse(api.leftThePage)
            assertTrue(api.state!!.startsWith("top:"))
            assertEquals(2, api.length)
            assertEquals("home", api.fragment)
        }
    }

    @Test
    fun `hierarchical back pops a nested tab before the root`() = scenario(
        BrowserNavigationMode.Hierarchical,
        NavigationSnapshot(listOf(entry("home")), mapOf("tabs" to listOf(entry("about"), entry("events"))))
    ) { api, tree ->
        whenever {
            api.back()
            settle()
        }

        then {
            assertEquals(listOf("about"), tree.locations.value.nested.getValue("tabs").map { it.screenId })
            assertFalse(api.leftThePage)
        }
    }

    @Test
    fun `hierarchical back with nothing to pop leaves the page`() = scenario(BrowserNavigationMode.Hierarchical, home()) { api, _ ->
        whenever {
            api.back()
            settle()
        }

        then { assertTrue(api.leftThePage) }
    }

    @Test
    fun `hierarchical forward has no effect`() = scenario(BrowserNavigationMode.Hierarchical, details("Button")) { api, tree ->
        given {
            api.back()
            settle()
        }

        val before = given { tree.locations.value }

        whenever {
            api.forward()
            settle()
        }

        then { assertEquals(before, tree.locations.value) }
    }

    @Test
    fun `hierarchical typed fragment applies the link and back pops it`() = scenario(BrowserNavigationMode.Hierarchical, home()) { api, tree ->
        given {
            api.type("tiles/Button")
            settle()
            assertEquals("Button", tree.locations.value.root.last().arguments["event"])
            assertTrue(api.state!!.startsWith("top:"))
        }

        whenever {
            api.back()
            settle()
        }

        then {
            assertEquals(listOf("home"), tree.locations.value.root.map { it.screenId })
            assertFalse(api.leftThePage)
        }
    }

    @Test
    fun `hierarchical back after an edited address walks out through the leftover entries`() = scenario(BrowserNavigationMode.Hierarchical, home()) { api, _ ->
        given {
            api.type("tiles/Button")
            settle()
            api.back()
            settle()
            assertFalse(api.leftThePage)
        }

        whenever {
            api.back()
            settle()
            api.back()
            settle()
        }

        then { assertTrue(api.leftThePage) }
    }

    @Test
    fun `hierarchical unknown fragment restores the address bar`() = scenario(BrowserNavigationMode.Hierarchical, home()) { api, tree ->
        whenever {
            api.type("nothing/here")
            settle()
        }

        then {
            assertEquals("home/about", api.fragment)
            assertTrue(api.state!!.startsWith("top:"))
            assertTrue(tree.applied.isEmpty())
        }
    }

    @Test
    fun `a hierarchical reload keeps the entry markers and adds nothing`() = scenario(
        BrowserNavigationMode.Hierarchical,
        details("Button"),
        FakeBrowserApi("tiles/Button", "base").also { it.entries.add(FakeBrowserApi.Entry("tiles/Button", "top:4")) }.also { it.forward() }
    ) { api, tree ->
        given {
            assertEquals(listOf(FakeBrowserApi.Entry("tiles/Button", "base"), FakeBrowserApi.Entry("tiles/Button", "top:4")), api.entries)
            assertEquals(1, api.index)
        }

        whenever {
            tree.navigate(details("Card"))
            settle()
        }

        then {
            assertEquals(FakeBrowserApi.Entry("tiles/Card", "top:4"), api.entries.last())
            assertEquals(2, api.length)
        }
    }

    @Test
    fun `a chronological reload keeps the entry and numbers the next one after it`() = scenario(
        BrowserNavigationMode.Chronological,
        home(),
        FakeBrowserApi("home/about", "c:3")
    ) { api, tree ->
        given { assertEquals(listOf(FakeBrowserApi.Entry("home/about", "c:3")), api.entries) }

        whenever {
            tree.navigate(details("Button"))
            settle()
        }

        then {
            assertEquals(FakeBrowserApi.Entry("tiles/Button", "c:4"), api.entries.last())
            assertEquals(2, api.length)
        }
    }

    @Test
    fun `a nested navigator that only registers replaces the entry instead of adding one`() = scenario(
        BrowserNavigationMode.Chronological,
        NavigationSnapshot(listOf(entry("home")))
    ) { api, tree ->
        given { assertEquals("home", api.fragment) }

        whenever {
            tree.navigate(home("about"))
            settle()
        }

        then {
            assertEquals(1, api.length)
            assertEquals("home/about", api.fragment)
        }
    }

    @Test
    fun `a nested navigator registering while another one moves adds an entry`() = scenario(
        BrowserNavigationMode.Chronological,
        home("about")
    ) { api, tree ->
        whenever {
            tree.navigate(NavigationSnapshot(listOf(entry("home")), mapOf("tabs" to listOf(entry("events")), "drawer" to listOf(entry("menu")))))
            settle()
        }

        then {
            assertEquals(2, api.length)
            assertEquals(1, api.index)
        }
    }
}

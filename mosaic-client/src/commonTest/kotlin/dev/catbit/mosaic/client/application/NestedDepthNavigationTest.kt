package dev.catbit.mosaic.client.application

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationRouteRegistry
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser.NavigationFragmentCodec
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink.DeepLinkResolver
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
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import dev.catbit.mosaic.client.test.support.Recreation
import dev.catbit.mosaic.client.test.support.mosaicContent
import dev.catbit.mosaic.client.test.support.recreate
import dev.catbit.mosaic.client.test.support.awaitText
import dev.catbit.mosaic.client.test.support.composeTestCase

@OptIn(ExperimentalTestApi::class)
class NestedDepthNavigationTest : PlatformUiTest() {

    private fun text(label: String) = SimpleTextTileSchema(
        id = "t_$label", events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        text = label, color = null, typography = null, autoSize = null, fontSize = null, fontStyle = null, fontWeight = null,
        fontFamily = null, letterSpacing = null, textDecoration = null, textAlign = null, lineHeight = null, overflow = null,
        softWrap = null, maxLines = null, minLines = null
    )

    private fun nestedEntry(screenId: String, vararg tiles: TileSchema) = NestedNavigationGraphTileSchema.Entry(
        screenId = screenId,
        initialTiles = persistentListOf(*tiles),
        initialEvents = persistentListOf(),
        failureTiles = persistentListOf(),
        failureEvents = persistentListOf()
    )

    private fun graphTile(navigatorId: String, start: String, vararg entries: NestedNavigationGraphTileSchema.Entry) =
        NestedNavigationGraphTileSchema(
            id = "graph_$navigatorId",
            events = null,
            style = StyleSchema(size = SizeSchema(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fill())),
            searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE,
            navigatorId = navigatorId,
            entries = persistentListOf(*entries),
            startEntryId = start
        )

    private val level3 = graphTile("l3", "e", nestedEntry("e", text("L3_E")), nestedEntry("f", text("L3_F")))
    private val level2 = graphTile("l2", "c", nestedEntry("c", text("L2_C")), nestedEntry("d", text("L2_D"), level3))
    private val level1 = graphTile("l1", "a", nestedEntry("a", text("L1_A")), nestedEntry("b", text("L1_B"), level2))

    private fun entry(screenId: String, tiles: List<TileSchema>, vararg links: DeepLinkSchema) = GraphModel.Entry(
        screenId = screenId,
        initialTiles = persistentListOf(*tiles.toTypedArray()),
        initialEvents = persistentListOf(),
        failureTiles = persistentListOf(),
        failureEvents = persistentListOf(),
        deepLinks = links.toList()
    )

    private val deepLink = DeepLinkSchema(
        "deep",
        listOf(
            RouteStep("home"),
            RouteStep("b", navigatorId = "l1"),
            RouteStep("d", navigatorId = "l2"),
            RouteStep("f", navigatorId = "l3")
        )
    )

    private val graph = GraphModel(
        entries = persistentListOf(
            entry("home", listOf(level1), deepLink),
            entry("detail", listOf(text("DETAIL")))
        ),
        startEntryId = "home"
    )

    private val holder = NavigatorsHolder(NavigationRouteRegistry())

    @AfterTest
    fun stopApplication() {
        stopKoin()
    }

    private val complexArguments = mapOf<String, Any>(
        "text" to "a b/ç?&=#",
        "count" to 3,
        "ratio" to 2.5,
        "flag" to true,
        "list" to listOf(1, "two", 3.5, true, listOf("deep")),
        "map" to mapOf("inner" to mapOf("k" to listOf(1, 2)), "s" to "v")
    )

    @Test
    fun `a deep link reaches the third nested graph`() = composeTestCase {
        given {
            mosaicContent(Recreation(false), graph, holder, MosaicNavigationConfig(initialDeepLink = "deep"))
            awaitText("L3_F")
            waitUntil(timeoutMillis = 15_000) { holder["l3"] != null }
        }

        val snapshot = whenever { holder.snapshot() }

        then {
            assertEquals(listOf("home"), snapshot.root.map { it.screenId })
            assertEquals(listOf("b"), snapshot.nested.getValue("l1").map { it.screenId })
            assertEquals(listOf("d"), snapshot.nested.getValue("l2").map { it.screenId })
            assertEquals(listOf("f"), snapshot.nested.getValue("l3").map { it.screenId })
        }
    }

    @Test
    fun `three nested stacks survive process death`() = composeTestCase {
        val recreation = given { Recreation(processDeath = true) }

        given {
            mosaicContent(recreation, graph, holder, MosaicNavigationConfig(initialDeepLink = "deep"))
            awaitText("L3_F")
            waitUntil(timeoutMillis = 15_000) { holder["l3"] != null }
            runOnIdle { holder["l3"]!!.navigate("e", mapOf("source" to "test")) }
            awaitText("L3_E")
        }

        val before = given { holder.snapshot() }

        whenever {
            recreate(recreation)
            awaitText("L3_E")
            waitUntil(timeoutMillis = 15_000) { holder["l3"] != null }
        }

        then {
            assertEquals(before.nested, holder.snapshot().nested)
            assertEquals(before.root, holder.snapshot().root)
        }
    }

    @Test
    fun `the address of a three level location round-trips through the fragment`() = composeTestCase {
        given {
            mosaicContent(Recreation(false), graph, holder, MosaicNavigationConfig(initialDeepLink = "deep"))
            awaitText("L3_F")
            waitUntil(timeoutMillis = 15_000) { holder["l3"] != null }
        }

        val codec = given { NavigationFragmentCodec(DeepLinkResolver(graph), graph.entries.flatMap { it.deepLinks }) }
        val onLink = given { holder.snapshot() }

        given {
            assertEquals("deep", codec.encode(onLink))
            runOnIdle { holder["l3"]!!.navigate("e") }
            awaitText("L3_E")
        }

        val elsewhere = whenever { holder.snapshot() }

        then {
            val fragment = codec.encode(elsewhere)
            assertTrue(fragment.startsWith("~/"))
            assertEquals(elsewhere, codec.decode(fragment))
        }
    }

    @Test
    fun `complex arguments reach the screen`() = composeTestCase {
        val recreation = given { Recreation(processDeath = true) }

        given {
            mosaicContent(recreation, graph, holder, MosaicNavigationConfig())
            awaitText("L1_A")
            waitUntil(timeoutMillis = 15_000) { holder["root"] != null }
            runOnIdle { holder["root"]!!.navigate("detail", complexArguments) }
            awaitText("DETAIL")
        }

        val arguments = whenever { holder.snapshot().root.last().arguments }

        then { assertEquals(complexArguments, arguments) }
    }

    @Test
    fun `complex arguments survive a fragment`() = composeTestCase {
        val recreation = given { Recreation(processDeath = true) }

        given {
            mosaicContent(recreation, graph, holder, MosaicNavigationConfig())
            awaitText("L1_A")
            waitUntil(timeoutMillis = 15_000) { holder["root"] != null }
            runOnIdle { holder["root"]!!.navigate("detail", complexArguments) }
            awaitText("DETAIL")
        }

        val arguments = given { holder.snapshot().root.last().arguments }

        val codec = given { NavigationFragmentCodec(DeepLinkResolver(graph), graph.entries.flatMap { it.deepLinks }) }

        val decoded = whenever { codec.decode(codec.encode(holder.snapshot()))!! }

        then { assertEquals(arguments, decoded.root.last().arguments) }
    }

    @Test
    fun `complex arguments survive a process death and a restart from the store`() = composeTestCase {
        val recreation = given { Recreation(processDeath = true) }

        given {
            mosaicContent(recreation, graph, holder, MosaicNavigationConfig())
            awaitText("L1_A")
            waitUntil(timeoutMillis = 15_000) { holder["root"] != null }
            runOnIdle { holder["root"]!!.navigate("detail", complexArguments) }
            awaitText("DETAIL")
        }

        whenever {
            recreate(recreation)
            awaitText("DETAIL")
            waitUntil(timeoutMillis = 15_000) { holder.snapshot().root.size == 2 }
        }

        then { assertEquals(complexArguments, holder.snapshot().root.last().arguments) }
    }
}

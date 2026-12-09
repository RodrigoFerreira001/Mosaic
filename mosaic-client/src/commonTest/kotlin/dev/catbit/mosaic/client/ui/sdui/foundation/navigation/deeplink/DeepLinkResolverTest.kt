package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink

import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DeepLinkResolverTest {

    private fun entry(screenId: String, vararg links: DeepLinkSchema) = GraphModel.Entry(
        screenId = screenId,
        initialTiles = persistentListOf(),
        initialEvents = persistentListOf(),
        failureTiles = persistentListOf(),
        failureEvents = persistentListOf(),
        deepLinks = links.toList()
    )

    private fun resolver(vararg entries: GraphModel.Entry) =
        DeepLinkResolver(GraphModel(entries = persistentListOf(*entries), startEntryId = entries.first().screenId))

    private fun DeepLinkResolver.resolved(link: String) = assertIs<DeepLinkResolution.Resolved>(resolve(link)).snapshot

    @Test
    fun `a single step opens the target alone with its captured arguments`() {
        val resolver = resolver(
            entry("home"),
            entry("tileDetails", DeepLinkSchema("tiles/{event}", listOf(RouteStep("tileDetails"))))
        )

        val snapshot = resolver.resolved("tiles/Button")

        assertEquals(listOf("tileDetails"), snapshot.root.map { it.screenId })
        assertEquals(mapOf<String, Any>("event" to "Button"), snapshot.root.single().arguments)
        assertTrue(snapshot.nested.isEmpty())
    }

    @Test
    fun `parents are placed before the target and only the target receives captures`() {
        val resolver = resolver(
            entry("home"),
            entry("tileDetails", DeepLinkSchema("tiles/{event}", listOf(RouteStep("home"), RouteStep("tileDetails"))))
        )

        val snapshot = resolver.resolved("tiles/Button")

        assertEquals(listOf("home", "tileDetails"), snapshot.root.map { it.screenId })
        assertTrue(snapshot.root.first().arguments.isEmpty())
        assertEquals("Button", snapshot.root.last().arguments["event"])
    }

    @Test
    fun `nested steps go to their navigator and the target is the nested one`() {
        val resolver = resolver(
            entry("home", DeepLinkSchema("home/{tab}", listOf(RouteStep("home"), RouteStep("events", navigatorId = "home"))))
        )

        val snapshot = resolver.resolved("home/events")

        assertEquals(listOf("home"), snapshot.root.map { it.screenId })
        assertTrue(snapshot.root.single().arguments.isEmpty())
        assertEquals(listOf("events"), snapshot.nested.getValue("home").map { it.screenId })
        assertEquals("events", snapshot.nested.getValue("home").single().arguments["tab"])
    }

    @Test
    fun `step arguments mix literals and captured values keeping their type`() {
        val resolver = resolver(
            entry(
                "item",
                DeepLinkSchema(
                    "items/{id:int}",
                    listOf(RouteStep("item", arguments = mapOf("source" to "link", "itemId" to "{id}", "missing" to "{nope}")))
                )
            )
        )

        val arguments = resolver.resolved("items/42").root.single().arguments

        assertEquals(mapOf<String, Any>("id" to 42, "source" to "link", "itemId" to 42), arguments)
    }

    @Test
    fun `an explicit argument wins over a captured one with the same name`() {
        val resolver = resolver(
            entry("a", DeepLinkSchema("a/{x}", listOf(RouteStep("a", arguments = mapOf("x" to "fixed")))))
        )

        assertEquals("fixed", resolver.resolved("a/1").root.single().arguments["x"])
    }

    @Test
    fun `the most specific pattern wins across entries`() {
        val resolver = resolver(
            entry("tileDetails", DeepLinkSchema("tiles/{event}", listOf(RouteStep("tileDetails")))),
            entry("newTile", DeepLinkSchema("tiles/new", listOf(RouteStep("newTile"))))
        )

        assertEquals("newTile", resolver.resolved("tiles/new").root.single().screenId)
        assertEquals("tileDetails", resolver.resolved("tiles/Button").root.single().screenId)
    }

    @Test
    fun `every resolution creates fresh instance ids`() {
        val resolver = resolver(entry("a", DeepLinkSchema("a", listOf(RouteStep("a")))))

        assertNotEquals(resolver.resolved("a").root.single().instanceId, resolver.resolved("a").root.single().instanceId)
    }

    @Test
    fun `an unknown link is unresolved`() {
        val resolver = resolver(entry("a", DeepLinkSchema("a", listOf(RouteStep("a")))))

        assertIs<DeepLinkResolution.Unresolved>(resolver.resolve("nothing/here"))
    }

    @Test
    fun `a route naming an unknown root screen is unresolved`() {
        val resolver = resolver(entry("a", DeepLinkSchema("a", listOf(RouteStep("ghost")))))

        assertIs<DeepLinkResolution.Unresolved>(resolver.resolve("a"))
    }

    @Test
    fun `an empty route and a route without a root step are unresolved`() {
        val resolver = resolver(
            entry("a", DeepLinkSchema("empty", emptyList()), DeepLinkSchema("nested", listOf(RouteStep("x", navigatorId = "n"))))
        )

        assertIs<DeepLinkResolution.Unresolved>(resolver.resolve("empty"))
        assertIs<DeepLinkResolution.Unresolved>(resolver.resolve("nested"))
    }
}

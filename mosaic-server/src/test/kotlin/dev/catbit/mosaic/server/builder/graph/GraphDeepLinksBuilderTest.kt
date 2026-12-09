package dev.catbit.mosaic.server.builder.graph

import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GraphDeepLinksBuilderTest {

    private fun links(block: DeepLinkBuilderScope.() -> Unit) = Graph(startEntryId = "a") {
        entry(screenId = "tileDetails", deepLinks = block)
    }.entries.single().deepLinks

    @Test
    fun `an entry without deep links declares none`() {
        val graph = Graph(startEntryId = "a") { entry(screenId = "a") }

        assertTrue(graph.entries.single().deepLinks.isEmpty())
    }

    @Test
    fun `a link without a route opens the entry alone on root`() {
        val declared = links { deepLink("tiles/{event}") }

        assertEquals(listOf(DeepLinkSchema("tiles/{event}", listOf(RouteStep("tileDetails")))), declared)
    }

    @Test
    fun `a route declares parents before the target`() {
        val declared = links {
            deepLink("tiles/{event}") {
                step("home")
                step("tileDetails")
            }
        }

        assertEquals(listOf("home", "tileDetails"), declared.single().route.map { it.screenId })
    }

    @Test
    fun `a step can target a nested navigator`() {
        val declared = links {
            deepLink("home/events") {
                step("home")
                step("events", navigatorId = "home")
            }
        }

        assertEquals(listOf("root", "home"), declared.single().route.map { it.navigatorId })
    }

    @Test
    fun `typed placeholders and step arguments are kept as declared`() {
        val declared = links {
            deepLink("items/{id:int}") { step("item", arguments = mapOf("source" to "link", "id" to "{id}")) }
        }

        assertEquals("items/{id:int}", declared.single().pattern)
        assertEquals(mapOf("source" to "link", "id" to "{id}"), declared.single().route.single().arguments)
    }

    @Test
    fun `several links keep their declaration order`() {
        val declared = links {
            deepLink("tiles/new")
            deepLink("tiles/{event}")
        }

        assertEquals(listOf("tiles/new", "tiles/{event}"), declared.map { it.pattern })
    }
}

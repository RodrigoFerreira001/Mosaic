package dev.catbit.mosaic.server.builder.graph

import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GraphDeepLinksBuilderTest {

    private fun links(block: DeepLinkBuilderScope.() -> Unit) = Graph(startEntryId = "a") {
        entry(screenId = "tileDetails", deepLinks = block)
    }.entries.single().deepLinks

    @Test
    fun `an entry without deep links declares none`() = testCase {
        val graph = given { Graph(startEntryId = "a") { entry(screenId = "a") } }

        val result = whenever { graph.entries.single().deepLinks.isEmpty() }

        then { assertTrue(result) }
    }

    @Test
    fun `a link without a route opens the entry alone on root`() = testCase {
        val declared = whenever { links { deepLink("tiles/{event}") } }

        then { assertEquals(listOf(DeepLinkSchema("tiles/{event}", listOf(RouteStep("tileDetails")))), declared) }
    }

    @Test
    fun `a route declares parents before the target`() = testCase {
        val declared = whenever {
            links {
                deepLink("tiles/{event}") {
                    step("home")
                    step("tileDetails")
                }
            }
        }

        then { assertEquals(listOf("home", "tileDetails"), declared.single().route.map { it.screenId }) }
    }

    @Test
    fun `a step can target a nested navigator`() = testCase {
        val declared = whenever {
            links {
                deepLink("home/events") {
                    step("home")
                    step("events", navigatorId = "home")
                }
            }
        }

        then { assertEquals(listOf("root", "home"), declared.single().route.map { it.navigatorId }) }
    }

    @Test
    fun `typed placeholders and step arguments are kept as declared`() = testCase {
        val declared = whenever {
            links {
                deepLink("items/{id:int}") { step("item", arguments = mapOf("source" to "link", "id" to "{id}")) }
            }
        }

        then {
            assertEquals("items/{id:int}", declared.single().pattern)
            assertEquals(mapOf("source" to "link", "id" to "{id}"), declared.single().route.single().arguments)
        }
    }

    @Test
    fun `several links keep their declaration order`() = testCase {
        val declared = whenever {
            links {
                deepLink("tiles/new")
                deepLink("tiles/{event}")
            }
        }

        then { assertEquals(listOf("tiles/new", "tiles/{event}"), declared.map { it.pattern }) }
    }
}

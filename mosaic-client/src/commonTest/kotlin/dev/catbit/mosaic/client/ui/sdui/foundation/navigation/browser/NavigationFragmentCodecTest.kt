package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink.DeepLinkResolver
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NavigationFragmentCodecTest {

    private val deepLinks = listOf(
        DeepLinkSchema("tiles/{event}", listOf(RouteStep("home"), RouteStep("tileDetails"))),
        DeepLinkSchema("items/{id:int}", listOf(RouteStep("home"), RouteStep("item"))),
        DeepLinkSchema("home/about", listOf(RouteStep("home"), RouteStep("about", navigatorId = "tabs"))),
        DeepLinkSchema("home/events", listOf(RouteStep("home"), RouteStep("events", navigatorId = "tabs"))),
    )
    private val codec = NavigationFragmentCodec(
        DeepLinkResolver(setOf("home", "tileDetails", "item", "plain"), deepLinks),
        deepLinks
    )

    private fun entry(screen: String, vararg args: Pair<String, Any>) =
        EntrySnapshot(screen, mapOf(*args), screen + args.joinToString { it.second.toString() })

    private fun tree(root: List<EntrySnapshot>, nested: Map<String, List<EntrySnapshot>> = emptyMap()) =
        NavigationSnapshot(root, nested)

    @Test
    fun `a deep-linkable location is written as its link`() = testCase {
        val location = whenever { tree(listOf(entry("home"), entry("tileDetails", "event" to "Button"))) }

        then { assertEquals("tiles/Button", codec.encode(location)) }
    }

    @Test
    fun `a typed placeholder is written with its value`() = testCase {
        val location = whenever { tree(listOf(entry("home"), entry("item", "id" to 42))) }

        then {
            assertEquals("items/42", codec.encode(location))
            assertEquals(42, codec.decode("items/42")!!.root.last().arguments["id"])
        }
    }

    @Test
    fun `a nested tab is part of the link`() = testCase {
        val location = whenever { tree(listOf(entry("home")), mapOf("tabs" to listOf(entry("events")))) }

        then { assertEquals("home/events", codec.encode(location)) }
    }

    @Test
    fun `a location without a link uses the reserved form and round-trips`() = testCase {
        val location = given {
            tree(
                listOf(entry("home"), entry("plain", "name" to "a b/ç?&=#", "n" to 3, "ok" to true, "tags" to listOf("x", "y"))),
                mapOf("tabs" to listOf(entry("about"), entry("events")))
            )
        }

        val fragment = whenever { codec.encode(location) }

        then {
            assertTrue(fragment.startsWith("~/"))
            assertTrue(fragment.removePrefix("~/").none { it in "?&=# /ç" })
            assertEquals(location, codec.decode(fragment))
        }
    }

    @Test
    fun `arguments that the pattern cannot hold fall back to the reserved form`() = testCase {
        val location = whenever { tree(listOf(entry("home"), entry("item", "id" to "not a number"))) }

        then { assertTrue(codec.encode(location).startsWith("~/")) }
    }

    @Test
    fun `a fragment with a leading slash and an unknown fragment`() = testCase {
        val results = whenever {
            listOf(
                codec.decode("/tiles/Button")!!.root.last().screenId,
                codec.decode("nothing/here"),
                codec.decode(""),
                codec.decode("~/%7Bnot-json")
            )
        }

        then { assertEquals(listOf("tileDetails", null, null, null), results) }
    }
}

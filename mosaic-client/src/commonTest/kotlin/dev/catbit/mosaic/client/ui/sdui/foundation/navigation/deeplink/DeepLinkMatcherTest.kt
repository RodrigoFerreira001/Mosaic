package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink

import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DeepLinkMatcherTest {

    private fun link(pattern: String) = DeepLinkSchema(pattern, listOf(RouteStep(pattern)))

    private fun matcher(vararg patterns: String) = DeepLinkMatcher(patterns.map(::link))

    private fun DeepLinkMatcher.matched(link: String) = match(link)?.deepLink?.pattern

    @Test
    fun `path placeholder captures a string`() = testCase {
        val match = whenever { matcher("tiles/{event}").match("tiles/Button") }

        then { assertEquals(mapOf<String, Any>("event" to "Button"), match?.arguments) }
    }

    @Test
    fun `an extra segment does not match`() = testCase {
        val result = whenever { matcher("tiles/{event}").match("tiles/Button/extra") }

        then { assertNull(result) }
    }

    @Test
    fun `a missing segment does not match`() = testCase {
        val result = whenever { matcher("tiles/{event}").match("tiles") }

        then { assertNull(result) }
    }

    @Test
    fun `query keys are order-insensitive and extras are ignored`() = testCase {
        val match = whenever { matcher("search?q={q}&page={page}").match("search?page=2&other=x&q=abc") }

        then { assertEquals(mapOf<String, Any>("q" to "abc", "page" to "2"), match?.arguments) }
    }

    @Test
    fun `a missing query key does not match`() = testCase {
        val result = whenever { matcher("search?q={q}&page={page}").match("search?q=abc") }

        then { assertNull(result) }
    }

    @Test
    fun `a query literal must be equal`() = testCase {
        val matcher = whenever { matcher("list?mode=grid") }

        then {
            assertEquals("list?mode=grid", matcher.matched("list?mode=grid"))
            assertNull(matcher.match("list?mode=table"))
        }
    }

    @Test
    fun `typed placeholders produce typed values`() = testCase {
        val match = whenever { matcher("x/{i:int}/{l:long}/{d:double}/{b:boolean}").match("x/42/9000000000/1.5/true") }

        then { assertEquals(mapOf<String, Any>("i" to 42, "l" to 9000000000L, "d" to 1.5, "b" to true), match?.arguments) }
    }

    @Test
    fun `a value that does not parse as the declared type does not match`() = testCase {
        val matcher = whenever { matcher("items/{id:int}") }

        then {
            assertNull(matcher.match("items/abc"))
            assertNull(matcher.match("items/1.5"))
            assertNull(matcher("flag/{b:boolean}").match("flag/yes"))
            assertNull(matcher("d/{d:double}").match("d/NaN"))
        }
    }

    @Test
    fun `a pattern with an unknown type is ignored`() = testCase {
        val matcher = whenever { matcher("a/{x:uuid}", "a/{x}") }

        then { assertEquals("a/{x}", matcher.matched("a/1")) }
    }

    @Test
    fun `a literal beats a placeholder`() = testCase {
        val matcher = whenever { matcher("tiles/{event}", "tiles/new") }

        then {
            assertEquals("tiles/new", matcher.matched("tiles/new"))
            assertEquals("tiles/{event}", matcher.matched("tiles/Button"))
        }
    }

    @Test
    fun `more captured arguments win when literals tie`() = testCase {
        val matcher = whenever { matcher("a/{x}", "a/{x}?q={q}") }

        then {
            assertEquals("a/{x}?q={q}", matcher.matched("a/1?q=2"))
            assertEquals("a/{x}", matcher.matched("a/1"))
        }
    }

    @Test
    fun `declaration order breaks a full tie`() = testCase {
        val results = whenever { listOf(matcher("a/{x}", "a/{y}").matched("a/1"), matcher("a/{y}", "a/{x}").matched("a/1")) }

        then { assertEquals(listOf("a/{x}", "a/{y}"), results) }
    }

    @Test
    fun `scheme host trailing slash and fragment are ignored`() = testCase {
        val matcher = whenever { matcher("tiles/{event}") }

        then {
            assertEquals("tiles/{event}", matcher.matched("https://example.com/tiles/Button"))
            assertEquals("tiles/{event}", matcher.matched("mosaic://app/tiles/Button/"))
            assertEquals("tiles/{event}", matcher.matched("/tiles/Button"))
            assertEquals("tiles/{event}", matcher.matched("tiles/Button#top"))
        }
    }

    @Test
    fun `an empty link matches the root pattern only`() = testCase {
        val matcher = whenever { matcher("", "tiles/{event}") }

        then {
            assertEquals("", matcher.matched("https://example.com"))
            assertEquals("", matcher.matched("/"))
        }
    }

    @Test
    fun `percent encoding is decoded in paths and queries`() = testCase {
        val match = whenever { matcher("find/{name}?q={q}").match("find/caf%C3%A9?q=a+b%26c") }

        then { assertEquals(mapOf<String, Any>("name" to "café", "q" to "a b&c"), match?.arguments) }
    }

    @Test
    fun `an empty capture does not match`() = testCase {
        val result = whenever { matcher("search?q={q}").match("search?q=") }

        then { assertNull(result) }
    }

    @Test
    fun `nothing matches an unknown link`() = testCase {
        val result = whenever { matcher("tiles/{event}").match("nothing/here") }

        then { assertNull(result) }
    }
}

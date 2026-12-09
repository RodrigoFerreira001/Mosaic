package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink

import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DeepLinkMatcherTest {

    private fun link(pattern: String) = DeepLinkSchema(pattern, listOf(RouteStep(pattern)))

    private fun matcher(vararg patterns: String) = DeepLinkMatcher(patterns.map(::link))

    private fun DeepLinkMatcher.matched(link: String) = match(link)?.deepLink?.pattern

    @Test
    fun `path placeholder captures a string`() {
        val match = matcher("tiles/{event}").match("tiles/Button")

        assertEquals(mapOf<String, Any>("event" to "Button"), match?.arguments)
    }

    @Test
    fun `an extra segment does not match`() {
        assertNull(matcher("tiles/{event}").match("tiles/Button/extra"))
    }

    @Test
    fun `a missing segment does not match`() {
        assertNull(matcher("tiles/{event}").match("tiles"))
    }

    @Test
    fun `query keys are order-insensitive and extras are ignored`() {
        val match = matcher("search?q={q}&page={page}").match("search?page=2&other=x&q=abc")

        assertEquals(mapOf<String, Any>("q" to "abc", "page" to "2"), match?.arguments)
    }

    @Test
    fun `a missing query key does not match`() {
        assertNull(matcher("search?q={q}&page={page}").match("search?q=abc"))
    }

    @Test
    fun `a query literal must be equal`() {
        val matcher = matcher("list?mode=grid")

        assertEquals("list?mode=grid", matcher.matched("list?mode=grid"))
        assertNull(matcher.match("list?mode=table"))
    }

    @Test
    fun `typed placeholders produce typed values`() {
        val match = matcher("x/{i:int}/{l:long}/{d:double}/{b:boolean}").match("x/42/9000000000/1.5/true")

        assertEquals(mapOf<String, Any>("i" to 42, "l" to 9000000000L, "d" to 1.5, "b" to true), match?.arguments)
    }

    @Test
    fun `a value that does not parse as the declared type does not match`() {
        val matcher = matcher("items/{id:int}")

        assertNull(matcher.match("items/abc"))
        assertNull(matcher.match("items/1.5"))
        assertNull(matcher("flag/{b:boolean}").match("flag/yes"))
        assertNull(matcher("d/{d:double}").match("d/NaN"))
    }

    @Test
    fun `a pattern with an unknown type is ignored`() {
        val matcher = matcher("a/{x:uuid}", "a/{x}")

        assertEquals("a/{x}", matcher.matched("a/1"))
    }

    @Test
    fun `a literal beats a placeholder`() {
        val matcher = matcher("tiles/{event}", "tiles/new")

        assertEquals("tiles/new", matcher.matched("tiles/new"))
        assertEquals("tiles/{event}", matcher.matched("tiles/Button"))
    }

    @Test
    fun `more captured arguments win when literals tie`() {
        val matcher = matcher("a/{x}", "a/{x}?q={q}")

        assertEquals("a/{x}?q={q}", matcher.matched("a/1?q=2"))
        assertEquals("a/{x}", matcher.matched("a/1"))
    }

    @Test
    fun `declaration order breaks a full tie`() {
        assertEquals("a/{x}", matcher("a/{x}", "a/{y}").matched("a/1"))
        assertEquals("a/{y}", matcher("a/{y}", "a/{x}").matched("a/1"))
    }

    @Test
    fun `scheme host trailing slash and fragment are ignored`() {
        val matcher = matcher("tiles/{event}")

        assertEquals("tiles/{event}", matcher.matched("https://example.com/tiles/Button"))
        assertEquals("tiles/{event}", matcher.matched("mosaic://app/tiles/Button/"))
        assertEquals("tiles/{event}", matcher.matched("/tiles/Button"))
        assertEquals("tiles/{event}", matcher.matched("tiles/Button#top"))
    }

    @Test
    fun `an empty link matches the root pattern only`() {
        val matcher = matcher("", "tiles/{event}")

        assertEquals("", matcher.matched("https://example.com"))
        assertEquals("", matcher.matched("/"))
    }

    @Test
    fun `percent encoding is decoded in paths and queries`() {
        val match = matcher("find/{name}?q={q}").match("find/caf%C3%A9?q=a+b%26c")

        assertEquals(mapOf<String, Any>("name" to "café", "q" to "a b&c"), match?.arguments)
    }

    @Test
    fun `an empty capture does not match`() {
        assertNull(matcher("search?q={q}").match("search?q="))
    }

    @Test
    fun `nothing matches an unknown link`() {
        assertNull(matcher("tiles/{event}").match("nothing/here"))
    }
}

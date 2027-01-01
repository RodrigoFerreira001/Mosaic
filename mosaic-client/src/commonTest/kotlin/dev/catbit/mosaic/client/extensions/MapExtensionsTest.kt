package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class MapExtensionsTest {

    private val data = mapOf("text" to "a", "number" to 1, "nothing" to null)

    private val names = listOf("text", "number", "nothing", "missing")

    /** What [read] told for each key, or `"-"` when it told nothing. */
    private fun told(read: (key: String, tell: (Any?) -> Unit) -> Unit): List<Any?> = names.map { key ->
        var value: Any? = "-"
        read(key) { value = it }
        value
    }

    @Test
    fun getIfPresentTellsOnlyAValue() = testCase {
        val told = whenever { told { key, tell -> data.getIfPresent(key) { tell(it) } } }

        then { assertEquals(listOf("a", 1, "-", "-"), told) }
    }

    @Test
    fun getOrNullIfPresentTellsAnExplicitNullToo() = testCase {
        val told = whenever { told { key, tell -> data.getOrNullIfPresent(key) { tell(it) } } }

        then { assertEquals(listOf("a", 1, null, "-"), told) }
    }

    @Test
    fun valueIfPresentTellsOnlyAValueOfTheType() = testCase {
        val told = whenever { told { key, tell -> data.valueIfPresent<String>(key) { tell(it) } } }

        then { assertEquals(listOf<Any?>("a", "-", "-", "-"), told) }
    }

    @Test
    fun valueOrNullIfPresentTellsNullForAnotherType() = testCase {
        val told = whenever { told { key, tell -> data.valueOrNullIfPresent<String>(key) { tell(it) } } }

        then { assertEquals(listOf("a", null, null, "-"), told) }
    }

    @Test
    fun extractAndPutIfPresentCopiesOnlyAValue() = testCase {
        val (plain, mapped) = whenever {
            buildMap { names.forEach { extractAndPutIfPresent(it, data) } } to buildMap { names.forEach { extractAndPutIfPresent(it, data) { value -> "<$value>" } } }
        }

        then {
            assertEquals(mapOf<String, Any?>("text" to "a", "number" to 1), plain)
            assertEquals(mapOf<String, Any?>("text" to "<a>", "number" to "<1>"), mapped)
        }
    }

    @Test
    fun extractAndPutIfPresentOrNullCopiesAnExplicitNullToo() = testCase {
        val (plain, mapped) = whenever {
            buildMap { names.forEach { extractAndPutIfPresentOrNull(it, data) } } to buildMap { names.forEach { extractAndPutIfPresentOrNull(it, data) { value -> "<$value>" } } }
        }

        then {
            assertEquals(data, plain)
            assertEquals(mapOf<String, Any?>("text" to "<a>", "number" to "<1>", "nothing" to "<null>"), mapped)
        }
    }
}

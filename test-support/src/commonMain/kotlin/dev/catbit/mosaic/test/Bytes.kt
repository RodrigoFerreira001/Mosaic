package dev.catbit.mosaic.test

import kotlin.test.fail

/**
 * Fails unless [actual] has the content of [expected], telling the sizes and the first byte that differs. For contents of
 * thousands of bytes, which `assertContentEquals` prints whole: in the browser a message that long loses the results of
 * the class.
 */
fun assertSameBytes(expected: ByteArray, actual: ByteArray?, message: String? = null) {
    if (actual != null && expected.contentEquals(actual)) return
    val difference = if (actual == null) "nothing" else {
        val index = expected.indices.firstOrNull { it >= actual.size || expected[it] != actual[it] } ?: expected.size
        "${actual.size} bytes that differ from byte $index on (${expected.getOrNull(index)}, ${actual.getOrNull(index)})"
    }
    fail("${message?.let { "$it: " }.orEmpty()}Expected ${expected.size} bytes, got $difference")
}

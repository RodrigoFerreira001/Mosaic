package dev.catbit.mosaic.test

import kotlin.test.Test
import kotlin.test.assertEquals

class BytesTest {

    @Test
    fun aDifferenceIsToldByItsPlaceAndTheSizes() = testCase {
        val compare = given { ::assertSameBytes }

        forEachCase(
            listOf(
                Triple(byteArrayOf(1, 2, 3), byteArrayOf(1, 2, 3), null),
                Triple(byteArrayOf(1, 2, 3), byteArrayOf(1, 9, 3), "Expected 3 bytes, got 3 bytes that differ from byte 1 on (2, 9)"),
                Triple(byteArrayOf(1, 2, 3), byteArrayOf(1, 2), "Expected 3 bytes, got 2 bytes that differ from byte 2 on (3, null)"),
                Triple(byteArrayOf(1), byteArrayOf(1, 2), "Expected 1 bytes, got 2 bytes that differ from byte 1 on (null, 2)"),
                Triple(byteArrayOf(1), null, "Expected 1 bytes, got nothing")
            )
        ) { (expected, actual, message) ->
            val failure = whenever { failureOf { compare(expected, actual, null) } }

            then { assertEquals(message, failure?.message) }
        }
    }

    @Test
    fun theMessageOfTheTestComesFirst() = testCase {
        val compare = given { ::assertSameBytes }

        val failure = whenever { failureOf { compare(byteArrayOf(1), null, "the photo") } }

        then { assertEquals("the photo: Expected 1 bytes, got nothing", failure?.message) }
    }
}

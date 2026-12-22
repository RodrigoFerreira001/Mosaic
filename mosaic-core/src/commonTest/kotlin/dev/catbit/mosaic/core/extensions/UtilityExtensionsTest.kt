package dev.catbit.mosaic.core.extensions

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.PersistentMap
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class UtilityExtensionsTest {

    @Test
    fun currentDateTimeIsNowInUtc() {
        val before = Clock.System.now().toLocalDateTime(TimeZone.UTC)
        val now = currentDateTime()
        val after = Clock.System.now().toLocalDateTime(TimeZone.UTC)

        assertTrue(now in before..after, "$before <= $now <= $after")
    }

    @Test
    fun withNotNullRunsTheBlockOnlyOnAValue() {
        var runs = 0

        assertNull(withNotNull(null as String?) { runs++; length })
        assertEquals(3, withNotNull("abc") { runs++; length })
        assertEquals(1, runs)
    }

    @Test
    fun immutableMapToKeepsOrderAndReturnsAPersistentList() {
        val mapped = listOf(3, 1, 2).immutableMapTo { it * 10 }

        assertIs<PersistentList<Int>>(mapped)
        assertEquals(listOf(30, 10, 20), mapped)
        assertEquals(emptyList(), emptyList<Int>().immutableMapTo { it })
    }

    @Test
    fun immutableMapValuesToKeepsKeysAndReturnsAPersistentMap() {
        val mapped = linkedMapOf("b" to 2, "a" to 1).immutableMapValuesTo { "v$it" }

        assertIs<PersistentMap<String, String>>(mapped)
        assertEquals(mapOf("b" to "v2", "a" to "v1"), mapped)
        assertEquals(listOf("b", "a"), mapped.keys.toList())
    }

    @Test
    fun runSafelyRunsTheBlockAndLeavesOnErrorAloneWhenNothingFails() {
        var ran = false
        var error: Throwable? = null

        runSafely(onError = { error = it }) { ran = true }

        assertTrue(ran)
        assertNull(error)
    }

    @Test
    fun runSafelyHandsAFailureToOnError() {
        val failure = IllegalStateException("boom")
        var error: Throwable? = null

        runSafely(onError = { error = it }) { throw failure }

        assertSame(failure, error)
    }

    @Test
    fun runSafelyLetsACancellationThroughWithoutCallingOnError() {
        val cancellation = CancellationException("cancelled")
        var error: Throwable? = null

        val thrown = assertFailsWith<CancellationException> {
            runSafely(onError = { error = it }) { throw cancellation }
        }

        assertSame(cancellation, thrown)
        assertNull(error)
    }

    @Test
    fun runSafelySwallowsAFailureByDefault() {
        runSafely { throw IllegalStateException("boom") }
    }

    @Test
    fun randomIdIsADistinctUuidEachCall() {
        val ids = List(50) { randomId() }

        assertEquals(50, ids.toSet().size)
        ids.forEach { assertTrue(Regex("^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$").matches(it), it) }
    }

    @Test
    fun toSafeLocalDateTimeParsesIsoByDefault() {
        assertEquals(LocalDateTime(2026, 12, 21, 10, 30, 15), "2026-12-21T10:30:15".toSafeLocalDateTime())
    }

    @Test
    fun toSafeLocalDateTimeReturnsNullForTextThatDoesNotParse() {
        assertNull("21/12/2026".toSafeLocalDateTime())
        assertNull("".toSafeLocalDateTime())
    }

    @Test
    fun toSafeLocalDateTimeAcceptsAnotherFormat() {
        val format = LocalDateTime.Format {
            day(); char('/'); monthNumber(); char('/'); year(); char(' '); hour(); char(':'); minute()
        }

        assertEquals(LocalDateTime(2026, 12, 21, 10, 30), "21/12/2026 10:30".toSafeLocalDateTime(format))
    }
}

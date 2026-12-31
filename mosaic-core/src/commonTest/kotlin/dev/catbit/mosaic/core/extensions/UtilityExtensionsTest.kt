package dev.catbit.mosaic.core.extensions

import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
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
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class UtilityExtensionsTest {

    @Test
    fun currentDateTimeIsNowInUtc() = testCase {
        val before = given { Clock.System.now().toLocalDateTime(TimeZone.UTC) }
        val now = given { currentDateTime() }

        val after = whenever { Clock.System.now().toLocalDateTime(TimeZone.UTC) }

        then { assertTrue(now in before..after, "$before <= $now <= $after") }
    }

    @Test
    fun withNotNullRunsTheBlockOnlyOnAValue() = testCase {
        var runs = 0

        val lengths = whenever { listOf(null, "abc").map { text -> withNotNull(text) { runs++; length } } }

        then {
            assertEquals(listOf(null, 3), lengths)
            assertEquals(1, runs)
        }
    }

    @Test
    fun immutableMapToKeepsOrderAndReturnsAPersistentList() = testCase {
        val mapped = whenever { listOf(3, 1, 2).immutableMapTo { it * 10 } }

        then {
            assertIs<PersistentList<Int>>(mapped)
            assertEquals(listOf(30, 10, 20), mapped)
            assertEquals(emptyList(), emptyList<Int>().immutableMapTo { it })
        }
    }

    @Test
    fun immutableMapValuesToKeepsKeysAndReturnsAPersistentMap() = testCase {
        val mapped = whenever { linkedMapOf("b" to 2, "a" to 1).immutableMapValuesTo { "v$it" } }

        then {
            assertIs<PersistentMap<String, String>>(mapped)
            assertEquals(mapOf("b" to "v2", "a" to "v1"), mapped)
            assertEquals(listOf("b", "a"), mapped.keys.toList())
        }
    }

    @Test
    fun runSafelyRunsTheBlockAndLeavesOnErrorAloneWhenNothingFails() = testCase {
        var ran = false

        var error: Throwable? = null

        whenever { runSafely(onError = { error = it }) { ran = true } }

        then {
            assertTrue(ran)
            assertNull(error)
        }
    }

    @Test
    fun runSafelyHandsAFailureToOnError() = testCase {
        val failure = given { IllegalStateException("boom") }

        var error: Throwable? = null

        whenever { runSafely(onError = { error = it }) { throw failure } }

        then { assertSame(failure, error) }
    }

    @Test
    fun runSafelyLetsACancellationThroughWithoutCallingOnError() = testCase {
        val cancellation = given { CancellationException("cancelled") }
        var error: Throwable? = null

        val thrown = whenever { failureOf { runSafely(onError = { error = it }) { throw cancellation } } }

        then {
            assertSame<Throwable?>(cancellation, thrown)
            assertNull(error)
        }
    }

    @Test
    fun runSafelySwallowsAFailureByDefault() = testCase {
        val thrown = whenever { failureOf { runSafely { throw IllegalStateException("boom") } } }

        then { assertNull(thrown) }
    }

    @Test
    fun randomIdIsADistinctUuidEachCall() = testCase {
        val uuid = given { Regex("^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$") }

        val ids = whenever { List(50) { randomId() } }

        then {
            assertEquals(50, ids.toSet().size)
            assertEquals(emptyList(), ids.filterNot { uuid.matches(it) })
        }
    }

    @Test
    fun toSafeLocalDateTimeParsesIsoByDefault() = testCase {
        val date = whenever { "2026-12-21T10:30:15".toSafeLocalDateTime() }

        then { assertEquals(LocalDateTime(2026, 12, 21, 10, 30, 15), date) }
    }

    @Test
    fun toSafeLocalDateTimeReturnsNullForTextThatDoesNotParse() = testCase {
        val dates = whenever { listOf("21/12/2026", "").map { it.toSafeLocalDateTime() } }

        then { assertEquals(listOf(null, null), dates) }
    }

    @Test
    fun toSafeLocalDateTimeAcceptsAnotherFormat() = testCase {
        val format = given {
            LocalDateTime.Format {
                day(); char('/'); monthNumber(); char('/'); year(); char(' '); hour(); char(':'); minute()
            }
        }

        val date = whenever { "21/12/2026 10:30".toSafeLocalDateTime(format) }

        then { assertEquals(LocalDateTime(2026, 12, 21, 10, 30), date) }
    }
}

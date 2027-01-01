package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class ResultExtensionsTest {

    private val failure = IllegalStateException("first")

    @Test
    fun mapExceptionReplacesOnlyTheExceptionOfAFailure() = testCase {
        val (failed, succeeded) = whenever {
            Result.failure<Int>(failure).mapException { IllegalArgumentException("second", it) } to Result.success(1).mapException { error("not called") }
        }

        then {
            assertEquals("second", failed.exceptionOrNull()?.message)
            assertSame(failure, failed.exceptionOrNull()?.cause)
            assertEquals(Result.success(1), succeeded)
        }
    }

    @Test
    fun emptyMapDropsTheValueAndKeepsTheException() = testCase {
        val (failed, succeeded) = whenever { Result.failure<Int>(failure).emptyMap() to Result.success(1).emptyMap() }

        then {
            assertSame(failure, failed.exceptionOrNull())
            assertEquals(Result.success(Unit), succeeded)
        }
    }
}

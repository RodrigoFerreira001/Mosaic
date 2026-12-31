package dev.catbit.mosaic.core.domain.base

import dev.catbit.mosaic.test.coroutineTestCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.coroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

class UseCaseTest {

    private class Doubler : UseCase<Int, Int>() {
        var dispatcher: CoroutineDispatcher? = null
        override suspend fun execute(params: Int): Result<Int> {
            dispatcher = coroutineContext[ContinuationInterceptor] as CoroutineDispatcher
            return Result.success(params * 2)
        }
    }

    private class Fails : UseCase<String, Unit>() {
        override suspend fun execute(params: Unit): Result<String> = Result.failure(IllegalStateException("down"))
    }

    @Test
    fun invokeReturnsWhatExecuteProduced() = coroutineTestCase {
        val result = whenever { Doubler()(4) }

        then { assertEquals(Result.success(8), result) }
    }

    @Test
    fun invokeRunsExecuteOnTheIoDispatcher() = coroutineTestCase {
        val useCase = given { Doubler() }

        whenever { useCase(1) }

        then { assertSame<CoroutineContext?>(Dispatchers.IO, useCase.dispatcher) }
    }

    @Test
    fun aUnitUseCaseIsCalledWithoutArgumentsAndKeepsItsFailure() = coroutineTestCase {
        val result = whenever { Fails()() }

        then { assertEquals("down", assertIs<IllegalStateException>(result.exceptionOrNull()).message) }
    }
}

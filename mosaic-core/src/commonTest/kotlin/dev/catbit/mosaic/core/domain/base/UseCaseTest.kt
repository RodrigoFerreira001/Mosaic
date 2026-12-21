package dev.catbit.mosaic.core.domain.base

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.coroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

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
    fun invokeReturnsWhatExecuteProduced() = runTest {
        assertEquals(Result.success(8), Doubler()(4))
    }

    @Test
    fun invokeRunsExecuteOnTheIoDispatcher() = runTest {
        val useCase = Doubler()

        useCase(1)

        assertSame<CoroutineContext?>(Dispatchers.IO, useCase.dispatcher)
    }

    @Test
    fun aUnitUseCaseIsCalledWithoutArgumentsAndKeepsItsFailure() = runTest {
        val result = Fails()()

        assertTrue(result.isFailure)
        assertEquals("down", result.exceptionOrNull()?.message)
    }
}

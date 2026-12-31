package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.events.event.CancelEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.RunCancellableEventsEventSchema
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CancelEventsEventTest {

    @AfterTest
    fun restoreTheMainDispatcher() = Dispatchers.resetMain()

    private fun test(block: suspend TestCase<TestScope>.(EventHarness) -> Unit) = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val harness = EventHarness()
        harness.scripts["slow"] = { delay(1_000) }
        testCase(this) { block(harness) }
    }

    private fun start(id: String) = RunCancellableEventsEventSchema(
        "run", EventTriggers.onClick(),
        persistentListOf(ScriptedEvent("slow", EventTriggers.inline()), ScriptedEvent("done", EventTriggers.inline())), id
    )

    private fun cancel(id: String) = CancelEventsEventSchema("cancel", EventTriggers.onClick(), outcomes().toPersistentList(), id)

    @Test
    fun aRunningJobIsCancelledAndOnSuccessFiresWithoutData() = test { harness ->
        whenever {
            harness.run(start("job"))
            harness.run(cancel("job"))
            advanceUntilIdle()
        }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("slow" to null, "onSuccess" to null), harness.received) }
    }

    @Test
    fun anIdThatNeverRanFiresOnFailureWithANoSuchElementExceptionAndIsLogged() = test { harness ->
        whenever { harness.run(cancel("never")) }

        then {
            val failure = assertIs<NoSuchElementException>(harness.dataOf("onFailure"))
            assertEquals("No running events registered under 'never'", failure.message)
            assertEquals(listOf("onFailure"), harness.ran)
            assertTrue(harness.screen.logger.errors.any { "never" in it }, "${harness.screen.logger.errors}")
        }
    }

    @Test
    fun aJobThatAlreadyFinishedOrWasCancelledIsNoLongerRegistered() = test { harness ->
        given {
            harness.run(start("finished"))
            advanceUntilIdle()
            harness.run(cancel("finished"))
        }

        whenever {
            harness.run(start("twice"))
            harness.run(cancel("twice"))
            harness.run(cancel("twice"))
        }

        then { assertEquals(listOf("cancel OnFailure", "cancel OnSuccess", "cancel OnFailure"), harness.fired.filter { it.startsWith("cancel") }) }
    }
}

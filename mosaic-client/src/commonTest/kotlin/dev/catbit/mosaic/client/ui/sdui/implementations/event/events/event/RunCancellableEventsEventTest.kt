package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.event

import androidx.lifecycle.ViewModelStore
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.CancelEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.RunCancellableEventsEventSchema
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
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

@OptIn(ExperimentalCoroutinesApi::class)
class RunCancellableEventsEventTest {

    @AfterTest
    fun restoreTheMainDispatcher() = Dispatchers.resetMain()

    private fun test(block: suspend TestCase<TestScope>.(EventHarness) -> Unit) = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val harness = EventHarness()
        harness.scripts["slow"] = { delay(1_000) }
        testCase(this) { block(harness) }
    }

    private fun job(id: String = "job", tied: Boolean = false, vararg events: EventSchema) =
        RunCancellableEventsEventSchema("run", EventTriggers.onClick(), events.toList().toPersistentList(), id, tied)

    private fun slowThenDone(done: String = "done") =
        arrayOf(ScriptedEvent("slow", EventTriggers.inline()), ScriptedEvent(done, EventTriggers.inline()))

    private fun cancel(id: String = "job") = CancelEventsEventSchema("cancel", EventTriggers.onClick(), null, id)

    @Test
    fun theEventsRunInOrderWithTheIncomingDataAndOnSuccessFiresAsSoonAsTheJobIsRegistered() = test { harness ->
        given {
            harness.run(job(events = slowThenDone()), data = 3)
            assertEquals<List<Pair<String, Any?>>>(listOf("slow" to 3), harness.received)
            assertEquals(listOf("run OnSuccess"), harness.fired)
        }

        whenever { advanceTimeBy(1_001) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("slow" to 3, "done" to 3), harness.received) }
    }

    @Test
    fun anEntryOnOnSuccessRunsAtRegistrationWithoutDataBeforeTheJobAndAgainInsideIt() = test { harness ->
        whenever {
            harness.run(job(events = arrayOf(ScriptedEvent("slow", EventTriggers.inline()), listener("onSuccess", EventTriggers.onSuccess()))), data = 3)
            advanceUntilIdle()
        }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null, "slow" to 3, "onSuccess" to 3), harness.received) }
    }

    @Test
    fun cancelEventsStopsTheJobMidFlight() = test { harness ->
        whenever {
            harness.run(job(events = slowThenDone()))
            advanceTimeBy(500)
            harness.run(cancel())
            advanceUntilIdle()
        }

        then {
            assertEquals(listOf("slow"), harness.ran)
            assertEquals(listOf("run OnSuccess", "cancel OnSuccess"), harness.fired)
        }
    }

    @Test
    fun startingAgainUnderARunningIdCancelsThePreviousJob() = test { harness ->
        whenever {
            harness.run(job(events = slowThenDone("first")))
            harness.run(job(events = slowThenDone("second")))
            advanceUntilIdle()
        }

        then { assertEquals(listOf("slow", "slow", "second"), harness.ran) }
    }

    @Test
    fun jobsUnderOtherIdsRunSideBySide() = test { harness ->
        whenever {
            harness.run(job("a", events = slowThenDone("first")))
            harness.run(job("b", events = slowThenDone("second")))
            harness.run(cancel("a"))
            advanceUntilIdle()
        }

        then { assertEquals(listOf("slow", "slow", "second"), harness.ran) }
    }

    @Test
    fun byDefaultTheJobOutlivesTheScreenThatStartedIt() = test { harness ->
        whenever {
            harness.run(job(events = slowThenDone()))
            ViewModelStore().apply { put("screen", harness.screen.holder) }.clear()
            advanceUntilIdle()
        }

        then { assertEquals(listOf("slow", "done"), harness.ran) }
    }

    @Test
    fun aJobTiedToTheScreenIsCancelledAndForgottenWhenTheScreenIsCleared() = test { harness ->
        whenever {
            harness.run(job(tied = true, events = slowThenDone()))
            ViewModelStore().apply { put("screen", harness.screen.holder) }.clear()
            advanceUntilIdle()
        }

        then { assertEquals(listOf("slow"), harness.ran) }
    }

    @Test
    fun withoutEventsOnFailureFires() = test { harness ->
        whenever { harness.run(RunCancellableEventsEventSchema("run", EventTriggers.onClick(), null, "job")) }

        then { assertEquals(listOf("run OnFailure"), harness.fired) }
    }

    @Test
    fun tieToScreenLifecycleDefaultsToFalse() = testCase {
        val event = whenever { RunCancellableEventsEventSchema("run", EventTriggers.onClick(), null, "job") }

        then { assertEquals(false, event.tieToScreenLifecycle) }
    }
}

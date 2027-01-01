package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.RunEventsEventSchema
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.listener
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

@OptIn(ExperimentalCoroutinesApi::class)
class RunEventsEventTest {

    @AfterTest
    fun restoreTheMainDispatcher() = Dispatchers.resetMain()

    private fun test(block: suspend TestCase<TestScope>.(EventHarness) -> Unit) = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        testCase(this) { block(EventHarness()) }
    }

    private fun runEvents(vararg events: EventSchema) =
        RunEventsEventSchema("run", EventTriggers.onClick(), events.toList().toPersistentList())

    @Test
    fun everyEventRunsInOrderWithTheIncomingData() = test { harness ->
        whenever { harness.run(runEvents(ScriptedEvent("a", EventTriggers.inline()), ScriptedEvent("b", EventTriggers.inline())), data = 7) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("a" to 7, "b" to 7), harness.received) }
    }

    @Test
    fun anEntryOnOnSuccessRunsInTheListAndAgainWhenOnSuccessFiresWithoutData() = test { harness ->
        whenever { harness.run(runEvents(ScriptedEvent("a", EventTriggers.inline()), listener("onSuccess", EventTriggers.onSuccess())), data = 7) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("a" to 7, "onSuccess" to 7, "onSuccess" to null), harness.received) }
    }

    @Test
    fun anEntryOnOnFailureRunsInTheListButNotAgainWhenEverythingRan() = test { harness ->
        whenever { harness.run(runEvents(listener("onFailure", EventTriggers.onFailure())), data = 7) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to 7), harness.received) }
    }

    @Test
    fun aThrowingEntryIsCaughtByTheEventManagerSoTheOthersRunAndOnSuccessStillFires() = test { harness ->
        given { harness.scripts["a"] = { error("boom") } }

        whenever {
            harness.run(
                runEvents(
                    ScriptedEvent("a", EventTriggers.inline()),
                    ScriptedEvent("b", EventTriggers.inline()),
                    listener("onSuccess", EventTriggers.onSuccess()),
                    listener("onFailure", EventTriggers.onFailure())
                )
            )
        }

        then { assertEquals(listOf("a", "b", "onSuccess", "onFailure", "onSuccess"), harness.ran) }
    }

    @Test
    fun anErrorOfTheObserverInOneEntryFiresOnFailureOnceAfterTheOthersRan() = test { harness ->
        given { harness.onStart = { if (it.id == "a" || it.id == "b") error("observer") } }

        whenever {
            harness.run(runEvents(ScriptedEvent("a", EventTriggers.inline()), ScriptedEvent("b", EventTriggers.inline()), ScriptedEvent("c", EventTriggers.inline())))
        }

        then {
            assertEquals(listOf("c"), harness.ran)
            assertEquals(listOf("run OnFailure"), harness.fired)
            assertEquals(2, harness.screen.logger.errors.count { "RunEventsEventRunner" in it && "observer" in it })
        }
    }

    @Test
    fun withNoEventsOnSuccessFires() = test { harness ->
        whenever {
            harness.run(RunEventsEventSchema("none", EventTriggers.onClick(), null))
            harness.run(RunEventsEventSchema("empty", EventTriggers.onClick(), persistentListOf()))
        }

        then { assertEquals(listOf("none OnSuccess", "empty OnSuccess"), harness.fired) }
    }
}

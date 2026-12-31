package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.UpdateEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.UpdateEventsEventSchema.Update
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.outcomes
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
class UpdateEventsEventTest {

    @AfterTest
    fun restoreTheMainDispatcher() = Dispatchers.resetMain()

    private fun test(block: suspend TestCase<TestScope>.(EventHarness) -> Unit) = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val harness = EventHarness(
            listOf(
                checkbox(
                    "host",
                    events = listOf(
                        TriggerEventEventSchema("relay", EventTriggers.onClick(), null, "a"),
                        TriggerEventEventSchema("other", EventTriggers.onClick(), null, "a"),
                        ScriptedEvent("a"),
                        ScriptedEvent("b")
                    )
                )
            )
        )
        testCase(this) { block(harness) }
    }

    private fun update(vararg updates: Update) =
        UpdateEventsEventSchema("update", EventTriggers.onClick(), outcomes().toPersistentList(), updates.toList().toPersistentList())

    private fun EventHarness.runRelay(id: String) {
        received.clear()
        run(TriggerEventEventSchema("go", EventTriggers.onClick(), null, id))
    }

    @Test
    fun onSuccessFiresWithoutData() = test { harness ->
        whenever { harness.run(update(Update("relay", mapOf("eventId" to "b"))), data = "ignored") }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received) }
    }

    @Test
    fun theDataIsMergedIntoTheRegisteredEvent() = test { harness ->
        given { harness.run(update(Update("relay", mapOf("eventId" to "b"))), data = "ignored") }

        whenever { harness.runRelay("relay") }

        then { assertEquals(listOf("b"), harness.ran) }
    }

    @Test
    fun theOtherEventsKeepTheirData() = test { harness ->
        given {
            harness.run(update(Update("relay", mapOf("eventId" to "b"))), data = "ignored")
            harness.runRelay("relay")
        }

        whenever { harness.runRelay("other") }

        then { assertEquals(listOf("a"), harness.ran) }
    }

    @Test
    fun everyUpdateIsApplied() = test { harness ->
        given { harness.run(update(Update("relay", mapOf("eventId" to "b")), Update("other", mapOf("eventId" to "b")))) }

        whenever {
            harness.runRelay("relay")
            harness.runRelay("other")
        }

        then {
            assertEquals(listOf("b"), harness.ran)
            assertEquals(listOf("update OnSuccess", "go OnSuccess", "go OnSuccess"), harness.fired.filter { it.endsWith("OnSuccess") && !it.startsWith("relay") && !it.startsWith("other") })
        }
    }

    @Test
    fun anUnknownIdFiresOnFailureOnceAfterTheOtherUpdatesWereApplied() = test { harness ->
        given {
            harness.run(update(Update("missing", mapOf("eventId" to "b")), Update("relay", mapOf("eventId" to "b"))))
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
        }

        whenever { harness.runRelay("relay") }

        then { assertEquals(listOf("b"), harness.ran) }
    }

    @Test
    fun aPatchOfTheWrongTypeFiresOnFailureAndLeavesTheEventAsItWas() = test { harness ->
        given {
            harness.run(update(Update("relay", mapOf("eventId" to listOf(1)))))
            assertEquals(listOf("onFailure"), harness.ran)
        }

        whenever { harness.runRelay("relay") }

        then { assertEquals(listOf("a"), harness.ran) }
    }
}

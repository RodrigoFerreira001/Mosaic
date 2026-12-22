package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.UpdateEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.UpdateEventsEventSchema.Update
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateEventsEventTest {

    @AfterTest
    fun restoreTheMainDispatcher() = Dispatchers.resetMain()

    private fun test(block: suspend TestScope.(EventHarness) -> Unit) = runTest {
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
        block(harness)
    }

    private fun update(vararg updates: Update) =
        UpdateEventsEventSchema("update", EventTriggers.onClick(), outcomes().toPersistentList(), updates.toList().toPersistentList())

    private fun EventHarness.runRelay(id: String) {
        received.clear()
        run(TriggerEventEventSchema("go", EventTriggers.onClick(), null, id))
    }

    @Test
    fun theDataIsMergedIntoTheRegisteredEventAndOnSuccessFiresWithoutData() = test { harness ->
        harness.run(update(Update("relay", mapOf("eventId" to "b"))), data = "ignored")

        assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        harness.runRelay("relay")
        assertEquals(listOf("b"), harness.ran)
        harness.runRelay("other")
        assertEquals(listOf("a"), harness.ran)
    }

    @Test
    fun everyUpdateIsApplied() = test { harness ->
        harness.run(update(Update("relay", mapOf("eventId" to "b")), Update("other", mapOf("eventId" to "b"))))

        harness.runRelay("relay")
        harness.runRelay("other")
        assertEquals(listOf("b"), harness.ran)
        assertEquals(listOf("update OnSuccess", "go OnSuccess", "go OnSuccess"), harness.fired.filter { it.endsWith("OnSuccess") && !it.startsWith("relay") && !it.startsWith("other") })
    }

    @Test
    fun anUnknownIdFiresOnFailureOnceAfterTheOtherUpdatesWereApplied() = test { harness ->
        harness.run(update(Update("missing", mapOf("eventId" to "b")), Update("relay", mapOf("eventId" to "b"))))

        assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
        harness.runRelay("relay")
        assertEquals(listOf("b"), harness.ran)
    }

    @Test
    fun aPatchOfTheWrongTypeFiresOnFailureAndLeavesTheEventAsItWas() = test { harness ->
        harness.run(update(Update("relay", mapOf("eventId" to listOf(1)))))

        assertEquals(listOf("onFailure"), harness.ran)
        harness.runRelay("relay")
        assertEquals(listOf("a"), harness.ran)
    }
}

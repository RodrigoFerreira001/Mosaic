package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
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
class TriggerEventEventTest {

    @AfterTest
    fun restoreTheMainDispatcher() = Dispatchers.resetMain()

    private fun test(block: suspend TestScope.(EventHarness) -> Unit) = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val harness = EventHarness(
            listOf(
                checkbox("top", events = listOf(ScriptedEvent("onTop"))),
                column("box", checkbox("inner", events = listOf(ScriptedEvent("nested"))))
            )
        )
        block(harness)
    }

    private fun trigger(eventId: String) =
        TriggerEventEventSchema("trigger", EventTriggers.onClick(), outcomes().toPersistentList(), eventId)

    @Test
    fun theEventRegisteredUnderTheIdRunsWithTheIncomingDataThenOnSuccessFiresWithoutData() = test { harness ->
        harness.run(trigger("onTop"), data = "payload")

        assertEquals<List<Pair<String, Any?>>>(listOf("onTop" to "payload", "onSuccess" to null), harness.received)
    }

    @Test
    fun anEventInsideANestedTileIsFound() = test { harness ->
        harness.run(trigger("nested"))

        assertEquals(listOf("nested", "onSuccess"), harness.ran)
    }

    @Test
    fun anUnknownIdFiresOnFailureWithoutDataAndIsLogged() = test { harness ->
        harness.run(trigger("missing"), data = "payload")

        assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
        assertTrue(harness.screen.logger.errors.any { "Event not found: missing" in it }, "${harness.screen.logger.errors}")
    }

    @Test
    fun aTargetThatThrowsIsLoggedByTheEventManagerAndOnSuccessStillFires() = test { harness ->
        harness.scripts["onTop"] = { error("boom") }

        harness.run(trigger("onTop"))

        assertEquals(listOf("onTop", "onSuccess"), harness.ran)
        assertTrue(harness.screen.logger.errors.any { "boom" in it }, "${harness.screen.logger.errors}")
    }
}

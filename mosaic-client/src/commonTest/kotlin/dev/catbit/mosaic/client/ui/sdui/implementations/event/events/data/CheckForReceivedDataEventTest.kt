package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.events.data.CheckForReceivedDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.SendDataEventSchema
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CheckForReceivedDataEventTest {

    private val check = CheckForReceivedDataEventSchema(
        "check", EventTriggers.onClick(),
        (outcomes() + listener("received", EventTriggers.onDataReceived())).toPersistentList(), "key"
    )

    private fun send(key: String) = SendDataEventSchema("send", EventTriggers.onClick(), null, key, mapOf("a" to 1))

    @Test
    fun aWaitingValueFiresOnDataReceivedThenOnSuccessBothWithTheValue() = eventTest { harness ->
        harness.run(send("key"), check)

        assertEquals<List<Pair<String, Any?>>>(listOf("received" to mapOf("a" to 1), "onSuccess" to mapOf("a" to 1)), harness.received)
        assertEquals(listOf("send OnSuccess", "check OnDataReceived", "check OnSuccess"), harness.fired)
    }

    @Test
    fun theValueIsReadOnlyOnce() = eventTest { harness ->
        harness.run(send("key"), check, check)

        assertEquals(listOf("received", "onSuccess", "onFailure"), harness.ran)
    }

    @Test
    fun withNoValueUnderTheKeyOnFailureFiresWithoutData() = eventTest { harness ->
        harness.run(send("other"), check)

        assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
    }
}

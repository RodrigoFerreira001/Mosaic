package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.system

import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.system.BroadcastToSystemEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.system.BroadcastToSystemEventSchema.BroadcastData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class BroadcastToSystemEventTest {

    private fun broadcast(data: BroadcastData, id: String = "channel") =
        BroadcastToSystemEventSchema("broadcast", EventTriggers.onClick(), outcomes().toPersistentList(), id, data)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun TestScope.listen(harness: EventHarness) = mutableListOf<SystemBroadcastData>().also { heard ->
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            harness.screen.koin.get<SystemBroadcastChannel>().channel.collect { heard += it }
        }
    }

    @Test
    fun inlinePublishesTheLiteralUnderTheIdAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(broadcast(BroadcastData.Inline(mapOf("k" to 1)), id = "cart"), data = "ignored") }

        then {
            assertEquals(listOf(SystemBroadcastData("cart", mapOf("k" to 1))), heard)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun incomingPublishesTheIncomingData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(broadcast(BroadcastData.Incoming), data = listOf(1, 2)) }

        then {
            assertEquals(listOf(SystemBroadcastData("channel", listOf(1, 2))), heard)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun incomingWithoutIncomingDataPublishesNothingAndOnFailureFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(broadcast(BroadcastData.Incoming)) }

        then {
            assertEquals(emptyList(), heard)
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
        }
    }

    @Test
    fun theChannelDoesNotReplayToALaterReceiver() = eventTest { harness ->
        given { harness.run(broadcast(BroadcastData.Inline("early"))) }

        val heard = given { listen(harness) }

        whenever { harness.run(broadcast(BroadcastData.Inline("late"))) }

        then {
            assertEquals(listOf(SystemBroadcastData("channel", "late")), heard)
            assertEquals(List(2) { "onSuccess" }, harness.ran)
        }
    }
}

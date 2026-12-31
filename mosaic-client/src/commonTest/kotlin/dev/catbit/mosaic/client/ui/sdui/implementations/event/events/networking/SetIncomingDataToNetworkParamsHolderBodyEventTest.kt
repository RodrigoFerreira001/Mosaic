package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.networking

import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder
import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder.NetworkParameters
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.events.networking.SetIncomingDataToNetworkParamsHolderBodyEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

class SetIncomingDataToNetworkParamsHolderBodyEventTest {

    private val stage = SetIncomingDataToNetworkParamsHolderBodyEventSchema("stage", EventTriggers.onClick(), outcomes().toPersistentList())

    private val EventHarness.staged get() = screen.koin.get<NetworkParametersHolder>().peek()

    private fun staged(value: Any?) = NetworkParameters(body = null, headers = null, url = null, queryParameters = null).copy(body = value)

    @Test
    fun theLastValueIsStagedAsItIs() = eventTest { harness ->
        whenever {
            harness.run(stage, data = "text")
            harness.run(stage, data = mapOf("id" to listOf(1, null)))
        }

        then {
            assertEquals(staged(mapOf("id" to listOf(1, null))), harness.staged)
            assertEquals<List<Pair<String, Any?>>>(List(2) { "onSuccess" to null }, harness.received)
        }
    }

    @Test
    fun noDataIsRefused() = eventTest { harness ->
        val refused = given { listOf(null) }

        whenever { refused.forEach { harness.run(stage, data = it) } }

        then {
            assertEquals<List<Pair<String, Any?>>>(refused.map { "onFailure" to null }, harness.received)
            assertEquals(staged(null), harness.staged)
            assertEquals(refused.size, harness.screen.logger.errors.size)
            harness.screen.logger.errors.forEach { assertTrue(it.startsWith("SetIncomingDataToNetworkParamsHolderBodyEventRunner"), it) }
        }
    }
}

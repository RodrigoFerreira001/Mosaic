package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.networking

import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder
import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder.NetworkParameters
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.events.networking.SetIncomingDataToNetworkParamsHolderHeadersEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

class SetIncomingDataToNetworkParamsHolderHeadersEventTest {

    private val stage = SetIncomingDataToNetworkParamsHolderHeadersEventSchema("stage", EventTriggers.onClick(), outcomes().toPersistentList())

    private val EventHarness.staged get() = screen.koin.get<NetworkParametersHolder>().peek()

    private fun staged(value: Map<String, String>?) = NetworkParameters(body = null, headers = null, url = null, queryParameters = null).copy(headers = value)

    @Test
    fun theLastMapReplacesTheEarlierOneWithoutItsNonStringValues() = eventTest { harness ->
        whenever {
            harness.run(stage, data = mapOf("X-A" to "1"))
            harness.run(stage, data = mapOf("X-B" to "2", "X-Int" to 3, "X-Null" to null))
        }

        then {
            assertEquals(staged(mapOf("X-B" to "2")), harness.staged)
            assertEquals<List<Pair<String, Any?>>>(List(2) { "onSuccess" to null }, harness.received)
        }
    }

    @Test
    fun aMapWithoutStringValuesOrAnythingElseIsRefused() = eventTest { harness ->
        val refused = given { listOf(null, "X-A: 1", emptyMap<String, Any>(), mapOf("X-A" to 1)) }

        whenever { refused.forEach { harness.run(stage, data = it) } }

        then {
            assertEquals<List<Pair<String, Any?>>>(refused.map { "onFailure" to null }, harness.received)
            assertEquals(staged(null), harness.staged)
            assertEquals(refused.size, harness.screen.logger.errors.size)
            harness.screen.logger.errors.forEach { assertTrue(it.startsWith("SetIncomingDataToNetworkParamsHolderHeadersEventRunner"), it) }
        }
    }
}

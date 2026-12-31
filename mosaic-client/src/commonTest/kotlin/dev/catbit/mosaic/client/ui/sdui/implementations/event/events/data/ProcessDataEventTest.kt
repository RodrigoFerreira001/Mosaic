package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data

import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.ui.sdui.foundation.data_processor.DataProcessor
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.core.data.schemas.event.events.data.ProcessDataEventSchema
import kotlinx.serialization.SerializationException
import org.koin.dsl.bind
import org.koin.dsl.module
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ProcessDataEventTest {

    private val processed = mutableListOf<Any>()
    private val failure = IllegalStateException("rejected")

    private val hostProcessors = module {
        single {
            object : DataProcessor {
                override val id = "HOST"
                override suspend fun EventRunningScope.process(data: Any): Result<Unit> {
                    processed += data
                    return if (data == "bad") Result.failure(failure) else Result.success(Unit)
                }
            }
        } bind DataProcessor::class
    }

    private val tiles = listOf(checkbox("box", events = listOf(ScriptedEvent("target"), ScriptedEvent("other"))))

    private fun process(with: String) = ProcessDataEventSchema("process", EventTriggers.onClick(), outcomes().toPersistentList(), with)

    private fun triggerJson(target: String) =
        mapOf("type" to "TriggerEvent", "id" to "t-$target", "trigger" to mapOf("type" to "Inline"), "eventId" to target)

    @Test
    fun theRegisteredProcessorGetsTheIncomingDataAndOnSuccessFiresWithoutData() = eventTest(additionalModule = hostProcessors) { harness ->
        whenever { harness.run(process("HOST"), data = mapOf("a" to 1)) }

        then {
            assertEquals(listOf<Any>(mapOf("a" to 1)), processed)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun aFailingProcessorFiresOnFailureWithItsThrowable() = eventTest(additionalModule = hostProcessors) { harness ->
        whenever { harness.run(process("HOST"), data = "bad") }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to failure), harness.received) }
    }

    @Test
    fun anUnknownProcessorFiresOnFailureWithoutData() = eventTest(additionalModule = hostProcessors) { harness ->
        whenever { harness.run(process("NOPE"), data = 1) }

        then {
            assertEquals(emptyList(), processed)
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
        }
    }

    @Test
    fun withoutIncomingDataOnFailureFiresWithoutDataAndNothingIsProcessed() = eventTest(additionalModule = hostProcessors) { harness ->
        whenever { harness.run(process("HOST")) }

        then {
            assertEquals(emptyList(), processed)
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
        }
    }

    @Test
    fun theEventRunnerProcessorRunsAnEventGivenAsAMap() = eventTest(tiles) { harness ->
        whenever { harness.run(process("EVENT_RUNNER"), data = triggerJson("target")) }

        then { assertEquals(listOf("target", "onSuccess"), harness.ran) }
    }

    @Test
    fun theEventRunnerProcessorRunsAListOfEventsInOrderSkippingItemsThatAreNotMaps() = eventTest(tiles) { harness ->
        whenever { harness.run(process("EVENT_RUNNER"), data = listOf(triggerJson("other"), "skipped", triggerJson("target"))) }

        then { assertEquals(listOf("other", "target", "onSuccess"), harness.ran) }
    }

    @Test
    fun theEventRunnerProcessorAcceptsAndIgnoresAValueThatIsNeitherAMapNorAList() = eventTest(tiles) { harness ->
        whenever { harness.run(process("EVENT_RUNNER"), data = "text") }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }

    @Test
    fun theEventRunnerProcessorFailsWithTheDecodingErrorOnAMapThatIsNotAnEvent() = eventTest(tiles) { harness ->
        whenever { harness.run(process("EVENT_RUNNER"), data = mapOf("type" to "NoSuchEvent")) }

        then { assertIs<SerializationException>(harness.dataOf("onFailure")) }
    }
}

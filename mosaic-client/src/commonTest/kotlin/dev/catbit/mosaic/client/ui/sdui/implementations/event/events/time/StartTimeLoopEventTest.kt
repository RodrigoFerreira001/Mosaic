package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.time

import dev.catbit.mosaic.core.data.schemas.event.events.time.StartTimeLoopEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.time.StartTimeLoopEventSchema.TimeData
import androidx.lifecycle.ViewModelStore
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.ui.sdui.foundation.events.MosaicEventClock
import dev.catbit.mosaic.core.data.schemas.event.events.event.CancelEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.RunCancellableEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlinx.coroutines.test.TestResult

@OptIn(ExperimentalCoroutinesApi::class)
class StartTimeLoopEventTest {

    private fun loop(data: TimeData) =
        StartTimeLoopEventSchema("loop", EventTriggers.onClick(), persistentListOf(listener("tick", EventTriggers.onTimeLoop())), data)

    private fun TestScope.timeline(harness: EventHarness): MutableList<String> {
        val timeline = mutableListOf<String>()
        harness.scripts["tick"] = { timeline += "${currentTime} $incomingData" }
        return timeline
    }

    private fun EventHarness.leave() = ViewModelStore().apply { put("screen", screen.holder) }.clear()

    @Test
    fun millisecondsFireOncePerPeriodAfterTheFirstWaitWithoutData() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(loop(TimeData.Milliseconds(250)))
            advanceTimeBy(1_001)
            harness.leave()
        }

        then { assertEquals(listOf("250 null", "500 null", "750 null", "1000 null"), timeline) }
    }

    @Test
    fun secondsFireOncePerPeriod() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(loop(TimeData.Seconds(2)))
            advanceTimeBy(6_001)
            harness.leave()
        }

        then { assertEquals(listOf("2000 null", "4000 null", "6000 null"), timeline) }
    }

    @Test
    fun aLoopStopsWithTheScreen() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(loop(TimeData.Seconds(1)))
            advanceTimeBy(1_500)
            harness.leave()
            advanceUntilIdle()
        }

        then { assertEquals(listOf("1000 null"), timeline) }
    }

    @Test
    fun insideARunCancellableEventsItRunsUntilCancelled() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(RunCancellableEventsEventSchema("job", EventTriggers.onClick(), persistentListOf(loop(TimeData.Seconds(1)).copy(trigger = EventTriggers.inline())), "loop"))
            harness.leave()
            advanceTimeBy(2_500)
            harness.run(CancelEventsEventSchema("cancel", EventTriggers.onClick(), null, "loop"))
            advanceUntilIdle()
        }

        then { assertEquals(listOf("1000 null", "2000 null"), timeline) }
    }

    @Test
    fun aHostClockReplacesTheWaits(): TestResult {
        val waits = mutableListOf<Duration>()
        val clock = module { single<MosaicEventClock> { MosaicEventClock { waits += it; if (waits.size == 3) kotlinx.coroutines.awaitCancellation() } } }

        return eventTest(additionalModule = clock) { harness ->
            val timeline = given { timeline(harness) }

            whenever {
                harness.run(loop(TimeData.Seconds(3)))
                harness.leave()
            }

            then {
                assertEquals(listOf("0 null", "0 null"), timeline)
                assertEquals(listOf("3s", "3s", "3s"), waits.map { it.toString() })
            }
        }
    }
}

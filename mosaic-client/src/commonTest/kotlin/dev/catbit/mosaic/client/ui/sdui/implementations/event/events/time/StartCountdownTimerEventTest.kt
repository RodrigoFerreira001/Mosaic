package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.time

import dev.catbit.mosaic.core.data.schemas.event.events.time.StartCountdownTimerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.time.StartCountdownTimerEventSchema.TimerData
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
class StartCountdownTimerEventTest {

    private fun countdown(data: TimerData) = StartCountdownTimerEventSchema(
        "countdown", EventTriggers.onClick(),
        persistentListOf(listener("tick", EventTriggers.onTimeTick()), listener("finish", EventTriggers.onTimeFinish())),
        data
    )

    private fun TestScope.timeline(harness: EventHarness): MutableList<String> {
        val timeline = mutableListOf<String>()
        harness.scripts["tick"] = { timeline += "${currentTime} tick $incomingData" }
        harness.scripts["finish"] = { timeline += "${currentTime} finish $incomingData" }
        return timeline
    }

    @Test
    fun millisecondsTickFromInitialDownToStepThenFinishOneStepLater() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(countdown(TimerData.Milliseconds(initial = 3_000, step = 1_000)))
            advanceUntilIdle()
        }

        then { assertEquals(listOf("0 tick 3000", "1000 tick 2000", "2000 tick 1000", "3000 finish null"), timeline) }
    }

    @Test
    fun secondsTickInSeconds() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(countdown(TimerData.Seconds(initial = 4, step = 2)))
            advanceUntilIdle()
        }

        then { assertEquals(listOf("0 tick 4", "2000 tick 2", "4000 finish null"), timeline) }
    }

    @Test
    fun anInitialThatIsNotAMultipleOfStepStopsAtTheLastValueNotBelowStep() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(countdown(TimerData.Milliseconds(initial = 2_500, step = 1_000)))
            advanceUntilIdle()
        }

        then { assertEquals(listOf("0 tick 2500", "1000 tick 1500", "2000 finish null"), timeline) }
    }

    @Test
    fun anInitialBelowStepFinishesAtOnceWithoutTicks() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(countdown(TimerData.Seconds(initial = 1, step = 2)))
            advanceUntilIdle()
        }

        then { assertEquals(listOf("0 finish null"), timeline) }
    }

    @Test
    fun theEventReturnsAtOnceSoTheChainGoesOnWhileItRuns() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        given { harness.scripts["next"] = { timeline += "${currentTime} next" } }

        whenever {
            harness.run(countdown(TimerData.Seconds(initial = 2, step = 1)), dev.catbit.mosaic.client.test.support.ScriptedEvent("next"))
            advanceTimeBy(1)
        }

        then {
            assertEquals(setOf("0 tick 2", "0 next"), timeline.toSet())
            ViewModelStore().apply { put("screen", harness.screen.holder) }.clear()
        }
    }

    @Test
    fun aCountdownStopsWithTheScreen() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(countdown(TimerData.Seconds(initial = 3, step = 1)))
            advanceTimeBy(1_500)
            ViewModelStore().apply { put("screen", harness.screen.holder) }.clear()
            advanceUntilIdle()
        }

        then { assertEquals(listOf("0 tick 3", "1000 tick 2"), timeline) }
    }

    @Test
    fun aCancelledCountdownFiresNoFinish() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(RunCancellableEventsEventSchema("job", EventTriggers.onClick(), persistentListOf(countdown(TimerData.Seconds(2, 1)).copy(trigger = EventTriggers.inline())), "timer"))
            advanceTimeBy(500)
            harness.run(CancelEventsEventSchema("cancel", EventTriggers.onClick(), null, "timer"))
            advanceUntilIdle()
        }

        then { assertEquals(listOf("0 tick 2"), timeline) }
    }

    @Test
    fun insideARunCancellableEventsItOutlivesTheScreenAndFinishes() = eventTest { harness ->
        val timeline = given { timeline(harness) }

        whenever {
            harness.run(RunCancellableEventsEventSchema("job", EventTriggers.onClick(), persistentListOf(countdown(TimerData.Seconds(2, 1)).copy(trigger = EventTriggers.inline())), "timer"))
            ViewModelStore().apply { put("screen", harness.screen.holder) }.clear()
            advanceUntilIdle()
        }

        then { assertEquals(listOf("0 tick 2", "1000 tick 1", "2000 finish null"), timeline) }
    }

    @Test
    fun aHostClockReplacesTheWaits(): TestResult {
        val waits = mutableListOf<Duration>()
        val clock = module { single<MosaicEventClock> { MosaicEventClock { waits += it } } }

        return eventTest(additionalModule = clock) { harness ->
            val timeline = given { timeline(harness) }

            whenever { harness.run(countdown(TimerData.Seconds(initial = 2, step = 1)), countdown(TimerData.Milliseconds(initial = 300, step = 300))) }

            then {
                assertEquals(listOf("0 tick 2", "0 tick 1", "0 finish null", "0 tick 300", "0 finish null"), timeline)
                assertEquals(listOf("1s", "1s", "300ms"), waits.map { it.toString() })
            }
        }
    }
}

package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.StartTimeLoop
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import dev.catbit.mosaic.server.builder.event.builders.time.milliseconds as loopEvery
import dev.catbit.mosaic.server.builder.event.builders.time.seconds as countdownSeconds

class TimeEventsTest {

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                Button(id = "loop", text = "Loop", events = {
                    StartTimeLoop(id = "heartbeat", trigger = EventTriggers.onClick(), timeData = loopEvery(1_000))
                })
                Button(id = "countdown", text = "Countdown", events = {
                    StartCountdownTimer(id = "minute", trigger = EventTriggers.onClick(), timerData = countdownSeconds(initial = 60, step = 1))
                })
            }
        }
    }

    private fun MosaicTestSession.count(step: String) = timeline.steps().count { it == step }

    @Test
    fun `a loop that never ends leaves the session idle and moves only with advanceTimeBy`() = mosaicTest(server()) {
        start()
        tile("loop").click()
        waitForIdle()
        val clickedAt = clock.now
        waitForIdle()
        assertEquals(0, count("trigger:heartbeat:OnTimeLoop"))
        assertEquals(clickedAt, clock.now)

        advanceTimeBy(3_500)
        assertEquals(3, count("trigger:heartbeat:OnTimeLoop"))
        assertEquals(clickedAt + 3_500, clock.now)
    }

    @Test
    fun `a minute-long countdown runs in far less real time`() = mosaicTest(server()) {
        start()
        tile("countdown").click()
        waitForIdle()
        val startedAt = System.currentTimeMillis()
        advanceTimeBy(60_000)
        val real = System.currentTimeMillis() - startedAt
        assertEquals(60, count("trigger:minute:OnTimeTick"))
        assertEquals(1, count("trigger:minute:OnTimeFinish"))
        assertTrue(real < 30_000, "took $real ms of real time")
    }
}

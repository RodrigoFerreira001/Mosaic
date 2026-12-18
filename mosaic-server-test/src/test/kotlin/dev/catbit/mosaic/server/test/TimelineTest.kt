package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingUpdateData
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class TimelineTest {

    private fun server(status: Int = 200) = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                Button(
                    id = "load",
                    text = "Load",
                    events = {
                        SendNetworkRequest(
                            id = "fetch",
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/profile",
                            method = httpGet(),
                            events = {
                                UpdateData(
                                    id = "store",
                                    trigger = EventTriggers.onSuccess(),
                                    updates = { update(plainDataBase(), incomingUpdateData()) }
                                )
                            }
                        )
                    }
                )
            }
        }
        route("GET", "/profile") { TestResponse.json("""{"name":"Ada"}""", status) }
    }

    @Test
    fun `an onSuccess chain is listed as tile, first event, trigger, second event`() = mosaicTest(server()) {
        start()
        tile("load").click()
        waitForIdle()
        timeline.assertInOrder("tile:load:OnClick", "start:fetch", "trigger:fetch:OnSuccess", "start:store")
        val fetch = timeline.entries.filterIsInstance<TimelineEntry.EventStarted>().single { it.eventId == "fetch" }
        val store = timeline.entries.filterIsInstance<TimelineEntry.EventStarted>().single { it.eventId == "store" }
        assertEquals(Origin.Tile("load"), fetch.origin)
        assertEquals(Origin.Event("fetch"), store.origin)
        assertEquals("SendNetworkRequest", fetch.eventType)
        assertEquals("Ada", savedPlainData("name"))
    }

    @Test
    fun `a failing request fires OnFailure and the onSuccess child never starts`() = mosaicTest(server(status = 500)) {
        start()
        tile("load").click()
        waitForIdle()
        timeline.assertInOrder("start:fetch", "trigger:fetch:OnFailure")
        assertTrue("start:store" !in timeline.steps(), timeline.describe())
    }

    @Test
    fun `assertInOrder fails with the whole timeline when the order differs`() = mosaicTest(server()) {
        start()
        tile("load").click()
        waitForIdle()
        val error = assertFailsWith<AssertionError> { timeline.assertInOrder("start:store", "start:fetch") }
        assertTrue("start:fetch" in error.message!! && "Timeline:" in error.message!!, error.message)
        assertIs<TimelineEntry>(timeline.entries.first())
    }
}

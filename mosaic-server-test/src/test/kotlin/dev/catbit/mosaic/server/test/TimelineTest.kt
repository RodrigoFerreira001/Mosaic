package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitUpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingUpdateData
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DismissDialog
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DisplayDialog
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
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
    fun `an onSuccess chain is listed as tile, first event, trigger, second event`() = mosaicTestCase(server()) {
        given {
            start()
            tile("load").click()
            waitForIdle()
            timeline.assertInOrder("tile:load:OnClick", "start:fetch", "trigger:fetch:OnSuccess", "start:store")
        }

        val fetch = given { timeline.entries.filterIsInstance<TimelineEntry.EventStarted>().single { it.eventId == "fetch" } }

        val store = whenever { timeline.entries.filterIsInstance<TimelineEntry.EventStarted>().single { it.eventId == "store" } }

        then {
            assertEquals(Origin.Tile("load"), fetch.origin)
            assertEquals(Origin.Event("fetch"), store.origin)
            assertEquals("SendNetworkRequest", fetch.eventType)
            assertEquals("Ada", savedPlainData("name"))
        }
    }

    @Test
    fun `a failing request fires OnFailure and the onSuccess child never starts`() = mosaicTestCase(server(status = 500)) {
        given { start() }

        whenever {
            tile("load").click()
            waitForIdle()
        }

        then {
            timeline.assertInOrder("start:fetch", "trigger:fetch:OnFailure")
            assertTrue("start:store" !in timeline.steps(), timeline.describe())
        }
    }

    @Test
    fun `assertInOrder fails with the whole timeline when the order differs`() = mosaicTestCase(server()) {
        given { start() }

        whenever {
            tile("load").click()
            waitForIdle()
        }

        then {
            val error = assertFailsWith<AssertionError> { timeline.assertInOrder("start:store", "start:fetch") }
            assertTrue("start:fetch" in error.message!! && "Timeline:" in error.message!!, error.message)
            assertIs<TimelineEntry>(timeline.entries.first())
        }
    }

    private fun dialogServer() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                Button(id = "open", text = "Open", events = {
                    DisplayDialog(id = "show", trigger = EventTriggers.onClick(), dialogId = "confirm", events = {
                        UpdateData(id = "closed_save", trigger = EventTriggers.onDismiss(), updates = { update(plainDataBase(), explicitUpdateData("closed", true)) })
                    }) {
                        Button(id = "close", text = "Close", events = {
                            DismissDialog(id = "hide", trigger = EventTriggers.onClick(), dialogId = "confirm")
                        })
                    }
                })
            }
        }
    }

    @Test
    fun `a dialog's OnDismiss is a trigger of the event that showed it and starts its children once the dialog is gone`() = mosaicTestCase(dialogServer()) {
        given { start() }

        whenever {
            tile("open").click()
            waitForIdle()
            tile("close").click()
            waitForIdle()
        }

        then {
            tile("close").assertDoesNotExist()
            timeline.assertInOrder("trigger:show:OnDisplay", "tile:close:OnClick", "start:hide", "trigger:show:OnDismiss", "start:closed_save")
            assertEquals(Origin.Event("show"), timeline.originOf("closed_save"))
            assertEquals(1, timeline.steps().count { it == "trigger:show:OnDismiss" })
            assertEquals(true, savedPlainData("closed"))
        }
    }

    private fun twoButtonsServer() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                Column(id = "root") {
                    Button(id = "first", text = "First", events = {
                        UpdateData(id = "first_save", trigger = EventTriggers.onClick(), updates = { update(plainDataBase(), explicitUpdateData("clicked", "first")) })
                    })
                    Button(id = "second", text = "Second", events = {
                        UpdateData(id = "second_save", trigger = EventTriggers.onClick(), updates = { update(plainDataBase(), explicitUpdateData("clicked", "second")) })
                    })
                    Button(id = "silent", text = "Silent")
                    Button(id = "relay", text = "Relay", events = {
                        TriggerEvent(id = "relay_first", trigger = EventTriggers.onClick(), eventId = "first_save")
                    })
                }
            }
        }
    }

    private fun Timeline.originOf(eventId: String) =
        entries.filterIsInstance<TimelineEntry.EventStarted>().last { it.eventId == eventId }.origin

    @Test
    fun `two tiles firing the same trigger are each credited with their own events`() = mosaicTestCase(twoButtonsServer()) {
        given { start() }

        whenever {
            tile("second").click()
            waitForIdle()
            tile("first").click()
            waitForIdle()
        }

        then {
            assertEquals(Origin.Tile("second"), timeline.originOf("second_save"))
            assertEquals(Origin.Tile("first"), timeline.originOf("first_save"))
        }
    }

    @Test
    fun `a tile trigger no event listens to is still recorded`() = mosaicTestCase(twoButtonsServer()) {
        given {
            start()
            tile("silent").click()
            waitForIdle()
        }

        val entry = whenever { timeline.entries.filterIsInstance<TimelineEntry.TileTriggered>().single { it.tileId == "silent" } }

        then {
            assertEquals("OnClick", entry.triggerName)
            timeline.assertInOrder("tile:silent:OnClick")
        }
    }

    @Test
    fun `the target a TriggerEvent runs has the screen as its origin`() = mosaicTestCase(twoButtonsServer()) {
        given { start() }

        whenever {
            tile("relay").click()
            waitForIdle()
        }

        then {
            assertEquals(Origin.Tile("relay"), timeline.originOf("relay_first"))
            assertEquals(Origin.Screen, timeline.originOf("first_save"))
        }
    }

    @Test
    fun `the screen's own events are credited to its root tile`() = mosaicTestCase(twoButtonsServer()) {
        whenever { start() }

        then {
            assertEquals(Origin.Tile("mosaic::root"), timeline.originOf("home::getScreen"))
            assertEquals(Origin.Event("home::getScreen"), timeline.originOf("home::changeScreenState"))
        }
    }
}

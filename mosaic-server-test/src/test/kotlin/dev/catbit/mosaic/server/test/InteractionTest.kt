package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitIncomingUpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitUpdateData
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPost
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.screen.Screen
import kotlin.test.Test
import kotlin.test.assertEquals

class InteractionTest {

    private fun server() = lambdaServer {
        graph { graphOf("home", "done") }
        screen("home") {
            screenOf("home") {
                Button(
                    id = "checkout",
                    text = "Checkout",
                    events = {
                        SendNetworkRequest(
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/orders",
                            method = httpPost(),
                            body = mapOf("items" to 2),
                            events = {
                                Navigate(trigger = EventTriggers.onSuccess(), destination = "done", navigatorId = "root")
                            }
                        )
                    }
                )
                Box(
                    id = "card",
                    events = {
                        UpdateData(
                            trigger = EventTriggers.onLongPress(),
                            updates = { update(plainDataBase(), explicitUpdateData("pressed", true)) }
                        )
                    }
                ) { SimpleText(id = "card_label", text = "Hold me") }
                TextField(
                    id = "name",
                    label = "Name",
                    events = {
                        UpdateData(
                            trigger = EventTriggers.onTextChanged(),
                            updates = { update(plainDataBase(), explicitIncomingUpdateData("name")) }
                        )
                    }
                )
            }
        }
        screen("done") { screenOf("done") { SimpleText(id = "thanks", text = "Thanks") } }
        route("POST", "/orders") { TestResponse.json("""{"orderId":"A1"}""") }
    }

    private fun longServer() = lambdaServer {
        graph { graphOf("long") }
        screen("long") {
            Screen(id = "long") {
                Column(id = "list", scrollable = true) {
                    repeat(80) { SimpleText(id = "row_$it", text = "Row $it") }
                }
            }
        }
    }

    @Test
    fun `a click runs its chain into a request and a navigation`() = mosaicTestCase(server()) {
        given { start() }

        whenever {
            tile("checkout").click()
            waitForIdle()
        }

        then {
            assertEquals("""{"items":2}""", requests.assertRequested("/orders").bodyText)
            assertEquals("done", currentScreen)
            tile("thanks").assertVisible()
        }
    }

    @Test
    fun `a long press runs the tile's OnLongPress events`() = mosaicTestCase(server()) {
        given { start() }

        whenever {
            tile("card").longPress()
            waitForIdle()
        }

        then { assertEquals(true, savedPlainData("pressed")) }
    }

    @Test
    fun `typing runs the text field's OnTextChanged events with the typed text`() = mosaicTestCase(server()) {
        given { start() }

        whenever {
            tile("name").type("Ada")
            waitForIdle()
        }

        then {
            assertEquals("Ada", savedPlainData("name"))
            tile("name").assertText("Ada")
        }
    }

    @Test
    fun `clearing the text runs the OnTextChanged events with an empty text`() = mosaicTestCase(server()) {
        given {
            start()
            tile("name").type("Ada")
            waitForIdle()
            assertEquals("Ada", savedPlainData("name"))
        }

        whenever {
            tile("name").clearText()
            waitForIdle()
        }

        then { assertEquals("", savedPlainData("name")) }
    }

    @Test
    fun `scrolling brings a tile below the fold into view`() = mosaicTestCase(longServer()) {
        given {
            start()
            tile("row_79").assertExists().assertHidden()
        }

        whenever { tile("row_79").scrollTo() }

        then {
            tile("row_79").assertVisible()
            tile("row_0").assertHidden()
        }
    }

    @Test
    fun `a swipe scrolls the content under it`() = mosaicTestCase(longServer()) {
        given {
            start()
            tile("row_0").assertVisible()
        }

        whenever { repeat(4) { tile("list").swipeUp() } }

        then { tile("row_0").assertHidden() }
    }
}

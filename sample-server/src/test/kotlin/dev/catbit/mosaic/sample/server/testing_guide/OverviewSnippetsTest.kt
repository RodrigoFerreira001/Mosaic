package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPost
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.test.TestResponse
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import kotlin.test.Test
import kotlin.test.assertEquals

// region overview/first-test
fun checkoutServer() = lambdaServer {
    graph { Graph(startEntryId = "cart") { entry("cart"); entry("done") } }
    screen("cart") {
        Screen(id = "cart") {
            Button(
                id = "checkout",
                text = "Checkout",
                events = {
                    SendNetworkRequest(
                        id = "place_order",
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
        }
    }
    screen("done") {
        Screen(id = "done") { SimpleText(id = "thanks", text = "Thank you!") }
    }
    route("POST", "/orders") { TestResponse.json("""{"orderId":42}""") }
}

class CheckoutTest {

    @Test
    fun `checkout places the order and shows the confirmation`() = mosaicTest(checkoutServer()) {
        start()
        assertEquals("cart", currentScreen)

        tile("checkout").click()
        waitForIdle()

        requests.assertRequested("/orders", times = 1)
        assertEquals(listOf("cart", "done"), backStack)
        tile("thanks").assertText("Thank you!")
        timeline.assertInOrder("tile:checkout:OnClick", "start:place_order", "trigger:place_order:OnSuccess")
    }
}
// endregion

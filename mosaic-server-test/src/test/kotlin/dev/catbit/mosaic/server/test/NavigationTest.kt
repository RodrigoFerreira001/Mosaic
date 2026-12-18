package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NavigationTest {

    private fun server() = lambdaServer {
        graph {
            graphOf("home", "list", "product") {
                entry("home")
                entry("list")
                entry("product", deepLinks = {
                    deepLink("https://shop.example.com/product/{id}") {
                        step("home")
                        step("list")
                        step("product")
                    }
                })
            }
        }
        screen("home") { screenOf("home") { goTo("to_list", "list") } }
        screen("list") { screenOf("list") { goTo("to_product", "product") } }
        screen("product") { screenOf("product") { SimpleText(id = "product_title", text = "Product") } }
    }

    private fun dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope.goTo(id: String, destination: String) = Button(
        id = id,
        text = destination,
        events = { Navigate(trigger = EventTriggers.onClick(), destination = destination, navigatorId = "root") }
    )

    @Test
    fun `the back stack lists the root screen and both pushed screens in order`() = mosaicTest(server()) {
        start()
        assertEquals("home", currentScreen)
        assertEquals(listOf("home"), backStack)
        tile("to_list").click()
        waitForIdle()
        tile("to_product").click()
        waitForIdle()
        assertEquals("product", currentScreen)
        assertEquals(listOf("home", "list", "product"), backStack)
    }

    @Test
    fun `back pops to the previous screen and stops at the root`() = mosaicTest(server()) {
        start()
        tile("to_list").click()
        waitForIdle()
        assertTrue(back())
        waitForIdle()
        assertEquals("home", currentScreen)
        assertEquals(listOf("home"), backStack)
        tile("to_list").assertVisible()
        assertFalse(back())
        assertEquals("home", currentScreen)
    }

    @Test
    fun `a declared deep link opens its route with the captured argument`() = mosaicTest(server()) {
        start()
        openDeepLink("https://shop.example.com/product/7")
        waitForIdle()
        assertEquals("product", currentScreen)
        assertEquals(listOf("home", "list", "product"), backStack)
        assertEquals("7", requests.toScreen("product").last().queryParameter("id"))
    }

    @Test
    fun `the app can start on a deep link`() = mosaicTest(server(), options = MosaicTestOptions(initialDeepLink = "https://shop.example.com/product/9")) {
        start()
        assertEquals("product", currentScreen)
        assertEquals(listOf("home", "list", "product"), backStack)
        assertEquals("9", requests.toScreen("product").last().queryParameter("id"))
    }
}

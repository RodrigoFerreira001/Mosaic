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
    fun `the back stack lists the root screen and both pushed screens in order`() = mosaicTestCase(server()) {
        given {
            start()
            assertEquals("home", currentScreen)
            assertEquals(listOf("home"), backStack)
        }

        whenever {
            tile("to_list").click()
            waitForIdle()
            tile("to_product").click()
            waitForIdle()
        }

        then {
            assertEquals("product", currentScreen)
            assertEquals(listOf("home", "list", "product"), backStack)
        }
    }

    @Test
    fun `back pops to the previous screen`() = mosaicTestCase(server()) {
        given {
            start()
            tile("to_list").click()
            waitForIdle()
            assertEquals("list", currentScreen)
        }

        val went = whenever { back().also { waitForIdle() } }

        then {
            assertTrue(went)
            assertEquals("home", currentScreen)
            assertEquals(listOf("home"), backStack)
            tile("to_list").assertVisible()
        }
    }

    @Test
    fun `back stops at the root`() = mosaicTestCase(server()) {
        given { start() }

        val went = whenever { back() }

        then {
            assertFalse(went)
            assertEquals("home", currentScreen)
        }
    }

    @Test
    fun `a declared deep link opens its route with the captured argument`() = mosaicTestCase(server()) {
        given { start() }

        whenever {
            openDeepLink("https://shop.example.com/product/7")
            waitForIdle()
        }

        then {
            assertEquals("product", currentScreen)
            assertEquals(listOf("home", "list", "product"), backStack)
            assertEquals("7", requests.toScreen("product").last().queryParameter("id"))
        }
    }

    @Test
    fun `the app can start on a deep link`() = mosaicTestCase(server(), options = MosaicTestOptions(initialDeepLink = "https://shop.example.com/product/9")) {
        whenever { start() }

        then {
            assertEquals("product", currentScreen)
            assertEquals(listOf("home", "list", "product"), backStack)
            assertEquals("9", requests.toScreen("product").last().queryParameter("id"))
        }
    }
}

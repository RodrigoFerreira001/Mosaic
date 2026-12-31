package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitUpdateData
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.screen.Screen
import kotlin.test.Test
import kotlin.test.assertEquals

class LifecycleTest {

    private fun server() = lambdaServer {
        graph { graphOf("home", "list", "product") }
        screen("home") {
            Screen(
                id = "home",
                events = {
                    listOf(
                        EventTriggers.onPause(), EventTriggers.onScreenStop(), EventTriggers.onScreenStart(), EventTriggers.onResume()
                    ).forEach { trigger ->
                        UpdateData(trigger = trigger, updates = { update(plainDataBase(), explicitUpdateData("lifecycle", true)) })
                    }
                }
            ) { goTo("to_list", "list") }
        }
        screen("list") { screenOf("list") { goTo("to_product", "product") } }
        screen("product") {
            screenOf("product") {
                SimpleText(id = "product_title", text = "Product")
                Button(
                    id = "favorite",
                    text = "Favorite",
                    events = {
                        UpdateData(trigger = EventTriggers.onClick(), updates = { update(plainDataBase(), explicitUpdateData("favorite", true)) })
                    }
                )
            }
        }
    }

    private fun dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope.goTo(id: String, destination: String) = Button(
        id = id,
        text = destination,
        events = { Navigate(trigger = EventTriggers.onClick(), destination = destination, navigatorId = "root") }
    )

    private fun MosaicTestSession.screenTriggers() =
        timeline.entries.filterIsInstance<TimelineEntry.TileTriggered>()
            .map { it.triggerName }
            .filter { it in setOf("OnPause", "OnScreenStop", "OnScreenStart", "OnResume") }

    @Test
    fun `going to the background fires the screen's pause and stop in order`() = mosaicTestCase(server()) {
        given { start() }

        val before = given { screenTriggers().size }

        whenever { sendToBackground() }

        then { assertEquals(listOf("OnPause", "OnScreenStop"), screenTriggers().drop(before).distinct()) }
    }

    @Test
    fun `coming back to the foreground fires the screen's start and resume in order`() = mosaicTestCase(server()) {
        given {
            start()
            sendToBackground()
        }

        val before = given { screenTriggers().size }

        whenever { bringToForeground() }

        then {
            assertEquals(listOf("OnScreenStart", "OnResume"), screenTriggers().drop(before).distinct())
            tile("to_list").assertVisible()
        }
    }

    private fun MosaicTestSession.reachTheProduct() {
        start()
        listOf("to_list", "to_product", "favorite").forEach {
            tile(it).click()
            waitForIdle()
        }
        assertEquals(listOf("home", "list", "product"), backStack)
    }

    @Test
    fun `after process death the same screen and back stack are current again`() = mosaicTestCase(server()) {
        given { reachTheProduct() }

        whenever { killAndRestore() }

        then {
            assertEquals("product", currentScreen)
            assertEquals(listOf("home", "list", "product"), backStack)
            tile("product_title").assertVisible()
            assertEquals(true, savedPlainData("favorite"))
        }
    }

    @Test
    fun `back after process death goes to the screen below`() = mosaicTestCase(server()) {
        given {
            reachTheProduct()
            killAndRestore()
        }

        val went = whenever { back().also { waitForIdle() } }

        then {
            assertEquals(true, went)
            assertEquals("list", currentScreen)
            tile("to_product").assertVisible()
        }
    }
}

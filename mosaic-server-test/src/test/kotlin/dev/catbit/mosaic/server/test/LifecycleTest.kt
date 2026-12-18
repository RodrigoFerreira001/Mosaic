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
    fun `background and foreground fire the screen's lifecycle triggers in order`() = mosaicTest(server()) {
        start()
        val before = screenTriggers().size
        sendToBackground()
        assertEquals(listOf("OnPause", "OnScreenStop"), screenTriggers().drop(before).distinct())
        val afterBackground = screenTriggers().size
        bringToForeground()
        assertEquals(listOf("OnScreenStart", "OnResume"), screenTriggers().drop(afterBackground).distinct())
        tile("to_list").assertVisible()
    }

    @Test
    fun `after process death the same screen and back stack are current again`() = mosaicTest(server()) {
        start()
        tile("to_list").click()
        waitForIdle()
        tile("to_product").click()
        waitForIdle()
        tile("favorite").click()
        waitForIdle()
        assertEquals(listOf("home", "list", "product"), backStack)

        killAndRestore()

        assertEquals("product", currentScreen)
        assertEquals(listOf("home", "list", "product"), backStack)
        tile("product_title").assertVisible()
        assertEquals(true, savedPlainData("favorite"))
        assertEquals(true, back())
        waitForIdle()
        assertEquals("list", currentScreen)
        tile("to_product").assertVisible()
    }
}

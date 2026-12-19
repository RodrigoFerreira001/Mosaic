package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.test.NetworkProfile
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PitfallsSnippetsTest {

    // region pitfalls/navigate
    private fun catalogServer() = lambdaServer {
        graph { Graph(startEntryId = "list") { entry("list"); entry("detail") } }
        screen("list") {
            Screen(id = "list") {
                Button(
                    id = "open",
                    text = "Open",
                    events = { Navigate(trigger = EventTriggers.onClick(), destination = "detail", navigatorId = "root") }
                )
            }
        }
        screen("detail") { Screen(id = "detail") { SimpleText(id = "detail_title", text = "Detail") } }
    }

    @Test
    fun `Navigate pushes the destination before its screen has loaded`() =
        mosaicTest(catalogServer(), network = NetworkProfile.threeG) {
            start()
            tile("open").click()
            advanceTimeBy(100)

            assertEquals(listOf("list", "detail"), backStack)
            assertTrue(requests.toScreen("detail").single().pending)
            tile("detail_title").assertDoesNotExist()

            waitForIdle()
            tile("detail_title").assertVisible()
        }
    // endregion
}

package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.data.batchAccessMode
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.data.segmentedDataBase
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitUpdateData
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.failureOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class SavedDataTest {

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                Button(
                    id = "save",
                    text = "Save",
                    events = {
                        UpdateData(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update(plainDataBase(), explicitUpdateData("theme", "dark"))
                                update(segmentedDataBase("cart"), explicitUpdateData("count", 3))
                            }
                        )
                    }
                )
            }
        }
    }

    @Test
    fun `values an event saved can be read back by key`() = mosaicTestCase(server()) {
        given {
            start()
            assertNull(savedPlainData("theme"))
        }

        whenever {
            tile("save").click()
            waitForIdle()
        }

        then {
            assertEquals("dark", savedPlainData("theme"))
            assertEquals(3, (savedSegmentedData("cart", "count") as Number).toInt())
            assertNull(savedSegmentedData("other", "count"))
        }
    }

    @Test
    fun `a seeded value is there before the app's first request`() = mosaicTestCase(server()) {
        whenever {
            seedPlainData("theme", "light")
            seedSegmentedData("cart", "count", 5)
            start()
        }

        then {
            assertEquals("light", savedPlainData("theme"))
            assertEquals(5, (savedSegmentedData("cart", "count") as Number).toInt())
        }
    }

    private fun greetingServer() = lambdaServer {
        graph { graphOf("splash", "greeting") }
        screen("splash") {
            Screen(
                id = "splash",
                events = {
                    GetData(
                        trigger = EventTriggers.onDisplay(),
                        readings = { reading(plainDataBase(), batchAccessMode(listOf("user"))) },
                        events = { Navigate(trigger = EventTriggers.onSuccess(), destination = "greeting", navigatorId = "root") }
                    )
                }
            ) { SimpleText(id = "loading", text = "Loading") }
        }
        screen("greeting") { request ->
            screenOf("greeting") { SimpleText(id = "hello", text = "Hello ${request.query["user"]?.firstOrNull()}") }
        }
    }

    @Test
    fun `a screen shows the value seeded before start`() = mosaicTestCase(greetingServer()) {
        whenever {
            seedPlainData("user", "Ada")
            start()
        }

        then {
            assertEquals("greeting", currentScreen)
            tile("hello").assertText("Hello Ada")
        }
    }

    @Test
    fun `seeding after start fails`() = mosaicTestCase(server()) {
        given { start() }

        val failure = whenever { failureOf { seedPlainData("theme", "light") } }

        then { assertIs<IllegalStateException>(failure) }
    }
}

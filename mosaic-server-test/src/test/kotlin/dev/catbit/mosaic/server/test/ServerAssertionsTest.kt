package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.SendNetworkRequestEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import dev.catbit.mosaic.server.builder.event.builders.event.RunEvents
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.event.builders.tiles.ReplaceTiles
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ServerAssertionsTest {

    private val screen = Screen(id = "home") {
        Column(id = "root") {
            Row(id = "actions") {
                Button(
                    id = "save",
                    text = "Save",
                    events = {
                        SendNetworkRequest(
                            id = "save_request",
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/save",
                            method = httpGet(),
                            events = {
                                Navigate(id = "go_done", trigger = EventTriggers.onSuccess(), destination = "done", navigatorId = "root")
                            }
                        )
                    }
                )
            }
            SimpleText(id = "title", text = "Home")
        }
    }

    private fun message(block: () -> Unit) = assertFailsWith<AssertionError> { block() }.message!!

    @Test
    fun `a tile nested in containers is found by id with its fields and path`() = testCase {
        val tree = whenever { screen.tree() }

        then {
            assertEquals("Save", tree.tile<ButtonTileSchema>("save").text)
            assertEquals("screen 'home' > Column 'root' > Row 'actions' > Button 'save'", tree.node("save").path)
            assertEquals("https://api.example.com/save", tree.event<SendNetworkRequestEventSchema>("save_request").url)
            assertEquals("OnSuccess", tree.node("go_done").trigger)
            assertEquals(listOf("root", "actions", "save", "title"), tree.tiles.map { it.id })
            assertEquals(listOf("save_request", "go_done"), tree.events.map { it.id })
        }
    }

    @Test
    fun `a missing id fails listing the ids the screen has`() = testCase {
        val text = whenever { message { screen.tree().tile<ButtonTileSchema>("checkout") } }

        then {
            assertEquals("No tile 'checkout' on screen 'home'. Tile ids on the screen: [root, actions, save, title]", text)
            assertTrue("save_request" in message { screen.tree().node("nowhere") })
        }
    }

    @Test
    fun `asking for the wrong type names the actual one`() = testCase {
        val result = whenever { message { screen.tree().tile<ButtonTileSchema>("title") } }

        then { assertEquals("Tile 'title' on screen 'home' is a SimpleTextTileSchema, not a ButtonTileSchema", result) }
    }

    @Test
    fun `a screen built from registered schemas round-trips through JSON`() = testCase {
        val failures = whenever {
            listOf(failureOf { screen.assertRoundTrip() }, failureOf { graphOf("home", "done").assertRoundTrip() }, failureOf { screen.assertValid() })
        }

        then { assertEquals(listOf(null, null, null), failures) }
    }

    @Serializable
    @SerialName("Unregistered")
    data class UnregisteredTileSchema(
        @SerialName("id") override val id: String,
        @SerialName("events") override val events: SerializableImmutableList<EventSchema>? = null,
        @SerialName("style") override val style: StyleSchema = StyleSchema.default(),
        @SerialName("visibility") override val visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>? = null
    ) : TileSchema

    @Test
    fun `a custom schema missing from the serializer fails naming it`() = testCase {
        val custom = given {
            ScreenResponse(id = "custom", tiles = persistentListOf(UnregisteredTileSchema(id = "x")), navigationDrawerTiles = null, events = null)
        }

        val text = whenever { message { custom.assertRoundTrip() } }

        then { assertTrue("UnregisteredTileSchema" in text && "screen 'custom'" in text, text) }
    }

    @Test
    fun `duplicate tile ids fail listing every location`() = testCase {
        val duplicated = given {
            Screen(id = "dup") {
                Column(id = "root") {
                    SimpleText(id = "title", text = "One")
                    Row(id = "row") { SimpleText(id = "title", text = "Two") }
                }
            }
        }

        val message = whenever { message { duplicated.assertNoDuplicateIds() } }

        then {
            assertEquals(
                "Screen 'dup' has duplicate ids:\n" +
                    "  tile 'title' at:\n" +
                    "    screen 'dup' > Column 'root' > SimpleText 'title'\n" +
                    "    screen 'dup' > Column 'root' > Row 'row' > SimpleText 'title'",
                message
            )
        }
    }

    @Test
    fun `a screen without duplicate ids passes`() = testCase {
        val failure = whenever { failureOf { screen.assertNoDuplicateIds() } }

        then { assertNull(failure) }
    }

    @Test
    fun `tiles an event carries are not duplicates of the screen's`() = testCase {
        val screen = given {
            Screen(id = "payload") {
                Column(id = "list") { SimpleText(id = "row", text = "Row") }
                Button(
                    id = "reset",
                    text = "Reset",
                    events = {
                        ReplaceTiles(trigger = EventTriggers.onClick(), groupingTileId = "list") { SimpleText(id = "row", text = "Row again") }
                    }
                )
            }
        }

        given { screen.assertNoDuplicateIds() }

        val rows = whenever { screen.tree().nodes.filter { it.id == "row" } }

        then {
            assertEquals(listOf(false, true), rows.map { it.inPayload })
            assertTrue("ReplaceTiles" in rows.last().path, rows.last().path)
        }
    }

    @Test
    fun `each nested graph entry is a screen of its own`() = testCase {
        val screen = given {
            Screen(id = "host") {
                NestedNavigationGraph(id = "inner", navigatorId = "inner", startEntryId = "a", entries = {
                    entry("a", initialTiles = { SimpleText(id = "loading", text = "Loading") })
                    entry("b", initialTiles = { SimpleText(id = "loading", text = "Loading") })
                })
            }
        }

        given { screen.assertValid() }

        val loading = whenever { screen.tree().nodes.filter { it.id == "loading" } }

        then {
            assertEquals(
                listOf(
                    "screen 'host' > NestedNavigationGraph 'inner' > entry 'a'.initialTiles",
                    "screen 'host' > NestedNavigationGraph 'inner' > entry 'b'.initialTiles"
                ),
                loading.map { it.scope }
            )
        }
    }

    @Test
    fun `an event waiting for a trigger its parent fires passes the chain check`() = testCase {
        val failure = whenever { failureOf { screen.assertValidEventChains() } }

        then { assertNull(failure) }
    }

    @Test
    fun `an event waiting for a trigger its parent never fires fails naming event, parent and trigger`() = testCase {
        val broken = given {
            Screen(id = "broken") {
                Button(
                    id = "save",
                    text = "Save",
                    events = { Navigate(id = "go", trigger = EventTriggers.onSuccess(), destination = "done", navigatorId = "root") }
                )
            }
        }

        val text = whenever { message { broken.assertValidEventChains() } }

        then {
            assertTrue(text.startsWith("Screen 'broken' has events that never run:\n  Navigate 'go' waits for OnSuccess, which Button 'save' never fires"), text)
            assertTrue("at screen 'broken' > Button 'save' > Navigate 'go'" in text, text)
        }
    }

    @Test
    fun `the screen's own events and a nested entry's events are checked against the screen tile's triggers`() = testCase {
        val valid = given {
            Screen(
                id = "lifecycle",
                events = {
                    Navigate(id = "on_display", trigger = EventTriggers.onDisplay(), destination = "a", navigatorId = "root")
                    Navigate(id = "on_resume", trigger = EventTriggers.onResume(), destination = "a", navigatorId = "root")
                    Navigate(id = "on_pause", trigger = EventTriggers.onPause(), destination = "a", navigatorId = "root")
                    Navigate(id = "on_start", trigger = EventTriggers.onScreenStart(), destination = "a", navigatorId = "root")
                    Navigate(id = "on_stop", trigger = EventTriggers.onScreenStop(), destination = "a", navigatorId = "root")
                }
            ) {
                NestedNavigationGraph(id = "inner", navigatorId = "inner", startEntryId = "a", entries = { entry("a") })
            }
        }

        given { valid.assertValidEventChains() }

        val broken = given {
            Screen(
                id = "lifecycle",
                events = { Navigate(id = "on_click", trigger = EventTriggers.onClick(), destination = "a", navigatorId = "root") }
            ) {
                NestedNavigationGraph(id = "inner", navigatorId = "inner", startEntryId = "a", entries = {
                    entry(
                        "a",
                        failureEvents = { Navigate(id = "retry", trigger = EventTriggers.onSuccess(), destination = "a", navigatorId = "inner") }
                    )
                })
            }
        }

        val text = whenever { message { broken.assertValidEventChains() } }

        then {
            assertEquals(
                "Screen 'lifecycle' has events that never run:\n" +
                    "  Navigate 'retry' waits for OnSuccess, which the screen never fires " +
                    "(it fires [OnDisplay, OnScreenStart, OnScreenStop, OnResume, OnPause, OnSystemBroadcast])\n" +
                    "    at screen 'lifecycle' > NestedNavigationGraph 'inner' > entry 'a' > Navigate 'retry'\n" +
                    "  Navigate 'on_click' waits for OnClick, which the screen never fires " +
                    "(it fires [OnDisplay, OnScreenStart, OnScreenStop, OnResume, OnPause, OnSystemBroadcast])\n" +
                    "    at screen 'lifecycle' > Navigate 'on_click'",
                text
            )
            broken.assertValidEventChains { it.id in setOf("on_click", "retry") }
        }
    }

    @Test
    fun `a chain allowed on purpose passes, and only that one`() = testCase {
        val screen = given {
            Screen(id = "demo") {
                Button(
                    id = "save",
                    text = "Save",
                    events = {
                        Navigate(id = "go", trigger = EventTriggers.onSuccess(), destination = "done", navigatorId = "root")
                        Navigate(id = "also", trigger = EventTriggers.onFailure(), destination = "done", navigatorId = "root")
                    }
                )
            }
        }

        given { screen.assertValidEventChains { it.id in setOf("go", "also") && it.parent?.id == "save" } }

        val text = whenever { message { screen.assertValidEventChains { it.id == "go" } } }

        then { assertTrue("Navigate 'also' waits for OnFailure" in text && "'go'" !in text, text) }
    }

    @Test
    fun `entries of RunEvents and events targeted by TriggerEvent are not checked`() = testCase {
        val screen = whenever {
            Screen(id = "runner") {
                Button(
                    id = "save",
                    text = "Save",
                    events = {
                        RunEvents(id = "all", trigger = EventTriggers.onClick()) {
                            Navigate(id = "inline_go", trigger = EventTriggers.inline(), destination = "done", navigatorId = "root")
                        }
                        TriggerEvent(id = "reuse", trigger = EventTriggers.onClick(), eventId = "shared")
                    }
                )
                SimpleText(
                    id = "label",
                    text = "Label",
                    events = { Navigate(id = "shared", trigger = EventTriggers.inline(), destination = "done", navigatorId = "root") }
                )
            }
        }

        then { screen.assertValidEventChains() }
    }
}

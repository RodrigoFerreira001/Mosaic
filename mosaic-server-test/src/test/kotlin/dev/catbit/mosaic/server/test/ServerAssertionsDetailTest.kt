package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.SendNetworkRequestEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import dev.catbit.mosaic.core.triggers.NodeKind
import dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema.State.Success.ScreenData
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.system.BroadcastToSystem
import dev.catbit.mosaic.server.builder.event.builders.system.inlineBroadcastData
import dev.catbit.mosaic.server.builder.event.builders.screen.ChangeScreenState
import dev.catbit.mosaic.server.builder.event.builders.screen.successState
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.tile.builders.progress.LinearProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ServerAssertionsDetailTest {

    private fun message(block: () -> Unit) = assertFailsWith<AssertionError> { block() }.message!!

    private fun node(json: JsonObject) = SchemaNode(
        type = "Navigate", kind = NodeKind.EVENT, id = "go", path = "screen 'home' > Navigate 'go'",
        field = "events[0]", parent = null, scope = "screen 'home'", inPayload = false, json = json
    )

    @Test
    fun `a node reads its trigger type only from a trigger object that names one, and prints as its path`() = testCase {
        val results = whenever {
            listOf(
                node(buildJsonObject { put("trigger", buildJsonObject { put("type", "OnClick") }) }).trigger,
                node(buildJsonObject { }).trigger,
                node(buildJsonObject { put("trigger", "OnClick") }).trigger,
                node(buildJsonObject { put("trigger", buildJsonObject { }) }).trigger,
                node(JsonObject(mapOf("trigger" to JsonObject(mapOf("type" to JsonNull))))).trigger,
                node(buildJsonObject { }).toString()
            )
        }

        then { assertEquals(listOf("OnClick", null, null, null, null, "screen 'home' > Navigate 'go'"), results) }
    }

    private val screen = Screen(id = "home") {
        Button(
            id = "save",
            text = "Save",
            events = { Navigate(id = "go", trigger = EventTriggers.onClick(), destination = "done", navigatorId = "root") }
        )
    }

    @Test
    fun `asking for an event of the wrong type or a missing one names what the screen has`() = testCase {
        val tree = whenever { screen.tree() }

        then {
            assertEquals(
                "Event 'go' on screen 'home' is a NavigateEventSchema, not a SendNetworkRequestEventSchema",
                message { tree.event<SendNetworkRequestEventSchema>("go") }
            )
            assertEquals("No event 'nothing' on screen 'home'. Event ids on the screen: [go]", message { tree.event<EventSchema>("nothing") })
        }
    }

    @Test
    fun `an event under a tile that fires nothing says so`() = testCase {
        val silent = given {
            Screen(id = "silent") {
                LinearProgressIndicator(
                    id = "progress",
                    events = { Navigate(id = "never", trigger = EventTriggers.onClick(), destination = "done", navigatorId = "root") }
                )
            }
        }

        val result = whenever { message { silent.assertValidEventChains() } }

        then {
            assertEquals("Screen 'silent' has events that never run:\n" +
                    "  Navigate 'never' waits for OnClick, which LinearProgressIndicator 'progress' never fires (it fires [nothing])\n" +
                    "    at screen 'silent' > LinearProgressIndicator 'progress' > Navigate 'never'", result)
        }
    }

    private fun stateData(tiles: TileSchemaBuilderScope.() -> Unit, events: EventSchemaBuilderScope.() -> Unit) = ScreenData(
        tiles = persistentListOf(*TileSchemaBuilderScope().apply(tiles).build().toTypedArray()),
        navigationDrawerTiles = null,
        events = persistentListOf(*EventSchemaBuilderScope().apply(events).build().toTypedArray())
    )

    private val withState = Screen(id = "stateful") {
        Column(id = "list") { SimpleText(id = "row", text = "Row") }
        Button(
            id = "reload",
            text = "Reload",
            events = {
                ChangeScreenState(
                    id = "show",
                    trigger = EventTriggers.onClick(),
                    state = successState(
                        stateData(
                            tiles = {
                                Column(id = "list") {
                                    Button(
                                        id = "row",
                                        text = "Row again",
                                        events = { Navigate(id = "inner", trigger = EventTriggers.onClick(), destination = "a", navigatorId = "root") }
                                    )
                                }
                            },
                            events = { Navigate(id = "state_event", trigger = EventTriggers.onSuccess(), destination = "a", navigatorId = "root") }
                        )
                    )
                )
            }
        )
    }

    @Test
    fun `everything a screen state carries is payload, nested or not, and its events are not chained to the event`() = testCase {
        val tree = whenever { withState.tree() }

        then {
            assertEquals(
                mapOf("list" to listOf(false, true), "row" to listOf(false, true), "inner" to listOf(true), "state_event" to listOf(false)),
                tree.nodes.filter { it.id in setOf("list", "row", "inner", "state_event") }.groupBy({ it.id }, { it.inPayload })
            )
            assertEquals("state.data.events[0]", tree.node("state_event").field)
            withState.assertNoDuplicateIds()
            withState.assertValidEventChains()
        }
    }

    @Test
    fun `a tile with a screenId field is a node of the screen, not an entry of its own`() = testCase {
        val drawer = given {
            Screen(id = "drawer") {
                NavigationDrawerItem(id = "inbox", label = "Inbox", selected = true, screenId = "mail", badge = { SimpleText(id = "badge_text", text = "3") })
            }
        }

        val tree = whenever { drawer.tree() }

        then {
            assertEquals("screen 'drawer'", tree.node("inbox").scope)
            assertEquals("screen 'drawer' > NavigationDrawerItem 'inbox' > SimpleText 'badge_text'", tree.node("badge_text").path)
            assertEquals("screen 'drawer'", tree.node("badge_text").scope)
            assertEquals("inbox", tree.node("badge_text").parent?.id)
        }
    }

    @Test
    fun `bar items with or without a screen are not nodes, and the bar stays in the screen's scope`() = testCase {
        val bar = given {
            Screen(id = "bar") {
                NavigationBar(id = "nav", selectedItemId = "home") {
                    item(id = "home", icon = icon("home"), screenId = "home_tab")
                    item(id = "more", icon = icon("more"))
                }
            }
        }

        val tree = whenever { bar.tree() }

        then {
            assertEquals("screen 'bar'", tree.node("nav").scope)
            assertEquals(listOf("nav"), tree.nodes.map { it.id })
            bar.assertValid()
        }
    }

    @Test
    fun `free data shaped like a schema, without an id or with a screenId that is not text, is neither a node nor an entry`() = testCase {
        val payload = given {
            Screen(id = "payload") {
                Button(
                    id = "share",
                    text = "Share",
                    events = {
                        BroadcastToSystem(
                            id = "publish",
                            trigger = EventTriggers.onClick(),
                            broadcastId = "shared",
                            data = inlineBroadcastData(
                                listOf(
                                    mapOf("type" to "SimpleText", "text" to "Not a tile"),
                                    mapOf("type" to "Other", "screenId" to null),
                                    mapOf("type" to "Other", "screenId" to mapOf("nested" to true))
                                )
                            )
                        )
                    }
                )
            }
        }

        val tree = whenever { payload.tree() }

        then {
            assertEquals(listOf("share", "publish"), tree.nodes.map { it.id })
            assertEquals(listOf("screen 'payload'"), tree.nodes.map { it.scope }.distinct())
            payload.assertValid()
        }
    }

    @Serializable
    @SerialName("Fragile")
    class FragileTileSchema(
        @SerialName("id") override val id: String,
        @SerialName("events") override val events: SerializableImmutableList<EventSchema>? = null,
        @SerialName("style") override val style: StyleSchema = StyleSchema.default(),
        @SerialName("visibility") override val visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>? = null
    ) : TileSchema {
        override fun toString() = "Fragile($id)"
    }

    @Test
    fun `an event under a tile the registry does not know is not chained to anything`() = testCase {
        val serializer = given { MosaicSerializer(tileSerializers = mapOf(FragileTileSchema::class to FragileTileSchema.serializer())) }

        val navigate = given {
            EventSchemaBuilderScope().apply {
                Navigate(id = "orphan", trigger = EventTriggers.onSuccess(), destination = "a", navigatorId = "root")
            }.build()
        }

        val custom = given {
            ScreenResponse(
                id = "custom",
                tiles = persistentListOf(FragileTileSchema(id = "f", events = persistentListOf(*navigate.toTypedArray()))),
                navigationDrawerTiles = null,
                events = null
            )
        }

        val orphan = whenever { custom.tree(serializer).node("orphan") }

        then {
            assertNull(orphan.parent)
            assertEquals("tiles[0].events[0]", orphan.field)
            custom.assertValidEventChains(serializer)
        }
    }

    private object WriteOnlySerializer : KSerializer<FragileTileSchema> {
        override val descriptor: SerialDescriptor = FragileTileSchema.serializer().descriptor
        override fun serialize(encoder: Encoder, value: FragileTileSchema) = FragileTileSchema.serializer().serialize(encoder, value)
        override fun deserialize(decoder: Decoder): FragileTileSchema = throw SerializationException("read is not supported")
    }

    private fun fragileScreen() =
        ScreenResponse(id = "fragile", tiles = persistentListOf(FragileTileSchema(id = "f")), navigationDrawerTiles = null, events = null)

    @Test
    fun `a schema that encodes but cannot be decoded fails naming the decoding error`() = testCase {
        val serializer = given { MosaicSerializer(tileSerializers = mapOf(FragileTileSchema::class to WriteOnlySerializer)) }

        val result = whenever { message { fragileScreen().assertRoundTrip(serializer) } }

        then { assertEquals("The screen 'fragile' was encoded but cannot be decoded: read is not supported", result) }
    }

    @Test
    fun `a schema that decodes to something not equal to what was sent fails showing both and the JSON`() = testCase {
        val serializer = given { MosaicSerializer(tileSerializers = mapOf(FragileTileSchema::class to FragileTileSchema.serializer())) }

        val text = whenever { message { fragileScreen().assertRoundTrip(serializer) } }

        then {
            assertTrue(text.startsWith("The screen 'fragile' changed on the way through JSON.\nSent:    "), text)
            assertTrue("Fragile(f)" in text && "\nJSON: {" in text, text)
        }
    }
}

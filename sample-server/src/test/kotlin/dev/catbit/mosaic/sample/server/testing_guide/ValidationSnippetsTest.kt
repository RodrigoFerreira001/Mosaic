package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.DUPLICATE_IDS_OUTPUT
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.EVENT_CHAINS_OUTPUT
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateEventSchema
import dev.catbit.mosaic.core.triggers.NodeKind
import dev.catbit.mosaic.sample.core.triggers.SampleTriggerRegistry
import dev.catbit.mosaic.sample.server.sampleMosaicSerializer
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPost
import dev.catbit.mosaic.server.builder.event.builders.tiles.ReplaceTiles
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.test.assertNoDuplicateIds
import dev.catbit.mosaic.server.test.assertRoundTrip
import dev.catbit.mosaic.server.test.assertValid
import dev.catbit.mosaic.server.test.assertValidEventChains
import dev.catbit.mosaic.server.test.tree
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ValidationSnippetsTest {

    // region validation/valid
    private fun cartScreen() = Screen(id = "cart") {
        Column(id = "cart_root") {
            SimpleText(id = "total", text = "Total: 42")
            Button(
                id = "checkout",
                text = "Checkout",
                events = {
                    SendNetworkRequest(
                        id = "place_order",
                        trigger = EventTriggers.onClick(),
                        url = "https://api.example.com/orders",
                        method = httpPost(),
                        events = {
                            Navigate(id = "to_done", trigger = EventTriggers.onSuccess(), destination = "done", navigatorId = "root")
                        }
                    )
                }
            )
        }
    }

    @Test
    fun `the graph and every screen are valid`() {
        Graph(startEntryId = "cart") { entry("cart"); entry("done") }.assertRoundTrip()
        cartScreen().assertValid()
    }
    // endregion

    // region validation/tree
    @Test
    fun `the tree finds and decodes any node`() {
        val tree = cartScreen().tree()
        assertEquals(listOf("cart_root", "total", "checkout"), tree.tiles.map { it.id })
        assertEquals(listOf("place_order", "to_done"), tree.events.map { it.id })

        val navigate = tree.node("to_done")
        assertEquals("Navigate", navigate.type)
        assertEquals(NodeKind.EVENT, navigate.kind)
        assertEquals("OnSuccess", navigate.trigger)
        assertEquals("place_order", navigate.parent?.id)
        assertEquals("events[0]", navigate.field)
        assertEquals("screen 'cart' > Column 'cart_root' > Button 'checkout' > SendNetworkRequest 'place_order' > Navigate 'to_done'", navigate.path)

        assertEquals("Checkout", tree.tile<ButtonTileSchema>("checkout").text)
        assertEquals("done", tree.event<NavigateEventSchema>("to_done").destination)
        assertEquals("SimpleText", tree.node("total").type)
    }
    // endregion

    // region validation/registry
    @Test
    fun `a backend with schemas of its own passes its serializer and registry`() {
        val serializer = sampleMosaicSerializer()
        val registry = BuiltInTriggerRegistry + SampleTriggerRegistry
        cartScreen().assertValid(serializer, registry)
    }
    // endregion

    @Test
    fun `duplicate ids and broken chains fail with the path of every problem`() {
        val duplicated = Screen(id = "profile") {
            Column(id = "profile_root") {
                SimpleText(id = "name", text = "Ada")
                SimpleText(id = "name", text = "Lovelace")
                Button(
                    id = "edit",
                    text = "Edit",
                    events = {
                        ReplaceTiles(trigger = EventTriggers.onClick(), groupingTileId = "profile_root") { SimpleText(id = "name", text = "Editing") }
                    }
                )
            }
        }
        assertEquals(DUPLICATE_IDS_OUTPUT, assertFailsWith<AssertionError> { duplicated.assertNoDuplicateIds() }.message)

        val neverRuns = Screen(id = "cart") {
            Column(id = "cart_root") {
                Button(
                    id = "checkout",
                    text = "Checkout",
                    events = {
                        Navigate(id = "to_done", trigger = EventTriggers.onClick(), destination = "done", navigatorId = "root", events = {
                            Navigate(id = "to_error", trigger = EventTriggers.onFailure(), destination = "error", navigatorId = "root")
                        })
                        SendNetworkRequest(id = "track", trigger = EventTriggers.onLongPress(), url = "https://api.example.com/track", method = httpPost())
                    }
                )
            }
        }
        assertEquals(EVENT_CHAINS_OUTPUT, assertFailsWith<AssertionError> { neverRuns.assertValidEventChains() }.message)
        neverRuns.assertValidEventChains { it.id == "track" }
    }
}

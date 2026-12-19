package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.screen.get_screen

import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationQueryParametersTest {

    private val arguments: Map<String, Any> = mapOf(
        "event" to "Button",
        "id" to 7,
        "price" to 1.5,
        "premium" to true,
        "tags" to listOf("a"),
        "options" to mapOf("k" to 1)
    )

    @Test
    fun `strings booleans and numbers are sent but lists and maps are not`() {
        val sent = arguments.toNavigationQueryParameters(send = true, keys = null)

        assertEquals(setOf("event", "id", "price", "premium"), sent.keys)
    }

    @Test
    fun `named keys narrow what is sent`() {
        val sent = arguments.toNavigationQueryParameters(send = true, keys = listOf("event", "tags", "missing"))

        assertEquals(mapOf<String, Any>("event" to "Button"), sent)
    }

    @Test
    fun `turned off sends nothing`() {
        assertEquals(emptyMap(), arguments.toNavigationQueryParameters(send = false, keys = listOf("event")))
    }

    @Test
    fun `no arguments send nothing`() {
        assertEquals(emptyMap(), emptyMap<String, Any>().toNavigationQueryParameters(send = true, keys = null))
    }
}

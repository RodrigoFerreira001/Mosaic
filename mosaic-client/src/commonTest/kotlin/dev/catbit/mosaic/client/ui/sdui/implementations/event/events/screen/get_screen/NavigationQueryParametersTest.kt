package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.screen.get_screen

import dev.catbit.mosaic.test.testCase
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
    fun `strings booleans and numbers are sent but lists and maps are not`() = testCase {
        val sent = whenever { arguments.toNavigationQueryParameters(send = true, keys = null) }

        then { assertEquals(setOf("event", "id", "price", "premium"), sent.keys) }
    }

    @Test
    fun `named keys narrow what is sent`() = testCase {
        val sent = whenever { arguments.toNavigationQueryParameters(send = true, keys = listOf("event", "tags", "missing")) }

        then { assertEquals(mapOf<String, Any>("event" to "Button"), sent) }
    }

    @Test
    fun `turned off sends nothing`() = testCase {
        val result = whenever { arguments.toNavigationQueryParameters(send = false, keys = listOf("event")) }

        then { assertEquals(emptyMap(), result) }
    }

    @Test
    fun `no arguments send nothing`() = testCase {
        val parameters = whenever { emptyMap<String, Any>().toNavigationQueryParameters(send = true, keys = null) }

        then { assertEquals(emptyMap(), parameters) }
    }
}

package dev.catbit.mosaic.client.ui.sdui.foundation.graph

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class ScreenNavKeyTest {

    @Test
    fun `two keys of the same screen and arguments are distinct entries`() {
        val data = ScreenNavKey.NavigationData(mapOf("id" to 1))

        val first = ScreenNavKey(id = "detail", navigationData = data)
        val second = ScreenNavKey(id = "detail", navigationData = data)

        assertNotEquals(first, second)
        assertNotEquals(first.instanceId, second.instanceId)
    }

    @Test
    fun `the instance id is always written, even though it has a default`() {
        val key = ScreenNavKey(id = "detail")

        val text = Json.encodeToString(ScreenNavKey.serializer(), key)

        assertEquals(key, Json.decodeFromString(ScreenNavKey.serializer(), text))
    }

    @Test
    fun `a key restored from a saved form keeps its identity`() {
        val key = ScreenNavKey(id = "detail", navigationData = ScreenNavKey.NavigationData(mapOf("a" to "b")))

        val restored = Json.decodeFromString(
            ScreenNavKey.serializer(),
            Json.encodeToString(ScreenNavKey.serializer(), key)
        )

        assertEquals(key.instanceId, restored.instanceId)
    }
}

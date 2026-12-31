package dev.catbit.mosaic.client.ui.sdui.foundation.graph

import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class ScreenNavKeyTest {

    @Test
    fun `two keys of the same screen and arguments are distinct entries`() = testCase {
        val data = given { ScreenNavKey.NavigationData(mapOf("id" to 1)) }
        val first = given { ScreenNavKey(id = "detail", navigationData = data) }

        val second = whenever { ScreenNavKey(id = "detail", navigationData = data) }

        then {
            assertNotEquals(first, second)
            assertNotEquals(first.instanceId, second.instanceId)
        }
    }

    @Test
    fun `the instance id is always written even though it has a default`() = testCase {
        val key = given { ScreenNavKey(id = "detail") }

        val text = whenever { Json.encodeToString(ScreenNavKey.serializer(), key) }

        then { assertEquals(key, Json.decodeFromString(ScreenNavKey.serializer(), text)) }
    }

    @Test
    fun `a key restored from a saved form keeps its identity`() = testCase {
        val key = given { ScreenNavKey(id = "detail", navigationData = ScreenNavKey.NavigationData(mapOf("a" to "b"))) }

        val restored = whenever {
            Json.decodeFromString(
                ScreenNavKey.serializer(),
                Json.encodeToString(ScreenNavKey.serializer(), key)
            )
        }

        then { assertEquals(key.instanceId, restored.instanceId) }
    }
}

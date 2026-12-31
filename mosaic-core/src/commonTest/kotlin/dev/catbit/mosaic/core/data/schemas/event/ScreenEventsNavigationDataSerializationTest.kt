package dev.catbit.mosaic.core.data.schemas.event

import dev.catbit.mosaic.core.data.schemas.event.events.screen.GetScreenEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.RefreshScreenEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScreenEventsNavigationDataSerializationTest {

    private val json = MosaicSerializer().json

    private val navigationFields = listOf("sendNavigationData", "navigationDataKeys")

    private fun withoutNavigationFields(wire: String) = JsonObject(
        Json.parseToJsonElement(wire).jsonObject.filterKeys { it !in navigationFields }
    ).toString()

    @Test
    fun `GetScreen sends navigation data by default`() = testCase {
        val event = whenever { GetScreenEventSchema("e", EventTriggers.onDisplay(), null, body = null, headers = null) }

        then {
            assertTrue(event.sendNavigationData)
            assertNull(event.navigationDataKeys)
        }
    }

    @Test
    fun `GetScreen keeps the new fields through the wire`() = testCase {
        val event = given {
            GetScreenEventSchema(
                "e", EventTriggers.onDisplay(), null, body = null, headers = null,
                sendNavigationData = false, navigationDataKeys = listOf("event")
            )
        }

        val decoded = whenever {
            json.decodeFromString(PolymorphicSerializer(EventSchema::class), json.encodeToString(PolymorphicSerializer(EventSchema::class), event))
        }

        then { assertEquals(event, decoded) }
    }

    @Test
    fun `GetScreen from an older payload decodes with the defaults`() = testCase {
        val event = given { GetScreenEventSchema("e", EventTriggers.onDisplay(), null, body = null, headers = null) }
        val wire = given { withoutNavigationFields(json.encodeToString(PolymorphicSerializer(EventSchema::class), event)) }

        val decoded = whenever { json.decodeFromString(PolymorphicSerializer(EventSchema::class), wire) as GetScreenEventSchema }

        then {
            assertTrue(decoded.sendNavigationData)
            assertNull(decoded.navigationDataKeys)
        }
    }

    @Test
    fun `RefreshScreen keeps the new fields through the wire`() = testCase {
        val event = given {
            RefreshScreenEventSchema(
                "e", EventTriggers.onClick(), null, body = null, headers = null,
                sendNavigationData = true, navigationDataKeys = listOf("a", "b")
            )
        }

        val decoded = whenever {
            json.decodeFromString(PolymorphicSerializer(EventSchema::class), json.encodeToString(PolymorphicSerializer(EventSchema::class), event))
        }

        then { assertEquals(event, decoded) }
    }

    @Test
    fun `RefreshScreen from an older payload decodes with the defaults`() = testCase {
        val event = given { RefreshScreenEventSchema("e", EventTriggers.onClick(), null, body = null, headers = null) }
        val wire = given { withoutNavigationFields(json.encodeToString(PolymorphicSerializer(EventSchema::class), event)) }

        val decoded = whenever { json.decodeFromString(PolymorphicSerializer(EventSchema::class), wire) as RefreshScreenEventSchema }

        then {
            assertTrue(decoded.sendNavigationData)
            assertNull(decoded.navigationDataKeys)
        }
    }
}

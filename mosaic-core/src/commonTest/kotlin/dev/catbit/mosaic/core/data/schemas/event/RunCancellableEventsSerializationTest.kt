package dev.catbit.mosaic.core.data.schemas.event

import dev.catbit.mosaic.core.data.schemas.event.events.event.RunCancellableEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RunCancellableEventsSerializationTest {

    private val json = MosaicSerializer().json
    private val serializer = PolymorphicSerializer(EventSchema::class)

    private fun event(tie: Boolean? = null) = if (tie == null) {
        RunCancellableEventsEventSchema("e", EventTriggers.onClick(), null, cancellableEventId = "job")
    } else {
        RunCancellableEventsEventSchema("e", EventTriggers.onClick(), null, cancellableEventId = "job", tieToScreenLifecycle = tie)
    }

    @Test
    fun `the job is independent of the screen by default`() = testCase {
        val result = whenever { event().tieToScreenLifecycle }

        then { assertFalse(result) }
    }

    @Test
    fun `tieToScreenLifecycle survives the wire`() = testCase {
        val tied = given { event(tie = true) }

        val decoded = whenever { json.decodeFromString(serializer, json.encodeToString(serializer, tied)) }

        then {
            assertEquals(tied, decoded)
            assertTrue((decoded as RunCancellableEventsEventSchema).tieToScreenLifecycle)
        }
    }

    @Test
    fun `a payload from before the field existed decodes as not tied`() = testCase {
        val wire = given { json.encodeToString(serializer, event(tie = true)) }
        val withoutField = given { JsonObject(Json.parseToJsonElement(wire).jsonObject.filterKeys { it != "tieToScreenLifecycle" }).toString() }

        val decoded = whenever { json.decodeFromString(serializer, withoutField) as RunCancellableEventsEventSchema }

        then {
            assertFalse(decoded.tieToScreenLifecycle)
            assertEquals("job", decoded.cancellableEventId)
        }
    }
}

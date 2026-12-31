package dev.catbit.mosaic.core.data.schemas.event.events.system

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DropCachesEventSchemaContractTest {

    @Test
    fun dropCachesEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DropCachesEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                dropScreensCache = true,
                dropInitialGraphCache = true,
                dropVersionCache = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "dropScreensCache", "dropInitialGraphCache", "dropVersionCache"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun dropCachesEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DropCaches","id":"id","trigger":{"type":"OnClick"},"dropScreensCache":true,"dropInitialGraphCache":true,"dropVersionCache":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                DropCachesEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    dropScreensCache = true,
                    dropInitialGraphCache = true,
                    dropVersionCache = true
                ),
                decoded
            )
        }
    }
}

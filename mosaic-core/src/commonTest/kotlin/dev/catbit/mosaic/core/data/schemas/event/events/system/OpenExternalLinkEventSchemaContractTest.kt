package dev.catbit.mosaic.core.data.schemas.event.events.system

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class OpenExternalLinkEventSchemaContractTest {

    @Test
    fun openExternalLinkEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            OpenExternalLinkEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                url = "url"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "url"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun openExternalLinkEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"OpenExternalLink","id":"id","trigger":{"type":"OnClick"},"url":"url"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                OpenExternalLinkEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    url = "url"
                ),
                decoded
            )
        }
    }
}

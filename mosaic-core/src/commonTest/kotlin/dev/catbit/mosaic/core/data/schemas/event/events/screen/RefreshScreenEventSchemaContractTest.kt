package dev.catbit.mosaic.core.data.schemas.event.events.screen

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class RefreshScreenEventSchemaContractTest {

    @Test
    fun refreshScreenEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RefreshScreenEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                method = HttpMethod.QUERY,
                body = "any-body",
                headers = persistentMapOf("key" to "value"),
                timeouts = TimeoutsSchema(
                    requestTimeoutMillis = 7L,
                    connectTimeoutMillis = 8L,
                    socketTimeoutMillis = 9L
                ),
                sendNavigationData = false,
                navigationDataKeys = persistentListOf("navigationDataKeys")
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "method", "body", "headers", "timeouts", "sendNavigationData", "navigationDataKeys"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun refreshScreenEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"RefreshScreen","id":"id","trigger":{"type":"OnClick"}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                RefreshScreenEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    method = HttpMethod.GET,
                    body = null,
                    headers = null,
                    timeouts = null,
                    sendNavigationData = true,
                    navigationDataKeys = null
                ),
                decoded
            )
        }
    }
}

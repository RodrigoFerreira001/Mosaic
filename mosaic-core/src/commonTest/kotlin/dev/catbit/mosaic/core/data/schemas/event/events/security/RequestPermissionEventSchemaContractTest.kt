package dev.catbit.mosaic.core.data.schemas.event.events.security

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RequestPermissionEventSchemaContractTest {

    @Test
    fun requestPermissionEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RequestPermissionEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                permissions = persistentListOf(RequestPermissionEventSchema.Permissions.CONTACTS)
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "permissions"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun requestPermissionEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"RequestPermission","id":"id","trigger":{"type":"OnClick"},"permissions":["CONTACTS"]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                RequestPermissionEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    permissions = persistentListOf(RequestPermissionEventSchema.Permissions.CONTACTS)
                ),
                decoded
            )
        }
    }

    @Test
    fun permissionsTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(PermissionsWire.serializer(), ::PermissionsWire, PermissionsWire::value, RequestPermissionEventSchema.Permissions.entries) }

        then {
            assertEquals(
                mapOf(
                    RequestPermissionEventSchema.Permissions.CAMERA to "CAMERA",
                    RequestPermissionEventSchema.Permissions.GALLERY to "GALLERY",
                    RequestPermissionEventSchema.Permissions.STORAGE to "STORAGE",
                    RequestPermissionEventSchema.Permissions.MICROPHONE to "MICROPHONE",
                    RequestPermissionEventSchema.Permissions.LOCATION to "LOCATION",
                    RequestPermissionEventSchema.Permissions.NOTIFICATION to "NOTIFICATION",
                    RequestPermissionEventSchema.Permissions.CONTACTS to "CONTACTS"
                ),
                wire.names
            )
            assertEquals(RequestPermissionEventSchema.Permissions.entries, wire.decoded)
        }
    }

    @Serializable
    private class PermissionsWire(val value: RequestPermissionEventSchema.Permissions)
}

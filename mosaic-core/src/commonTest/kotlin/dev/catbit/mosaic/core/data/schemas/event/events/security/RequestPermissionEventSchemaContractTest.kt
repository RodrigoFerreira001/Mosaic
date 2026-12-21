package dev.catbit.mosaic.core.data.schemas.event.events.security

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.Serializable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RequestPermissionEventSchemaContractTest {

    @Test
    fun requestPermissionEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        RequestPermissionEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            permissions = persistentListOf(RequestPermissionEventSchema.Permissions.CONTACTS)
        ),
        "type", "id", "trigger", "events", "permissions"
    )

    @Test
    fun requestPermissionEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        RequestPermissionEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            permissions = persistentListOf(RequestPermissionEventSchema.Permissions.CONTACTS)
        ),
        """{"type":"RequestPermission","id":"id","trigger":{"type":"OnClick"},"permissions":["CONTACTS"]}"""
    )

    @Test
    fun permissionsTravelsUnderItsWireNames() = Contract.assertEnumWire(
        PermissionsWire.serializer(),
        ::PermissionsWire,
        PermissionsWire::value,
        RequestPermissionEventSchema.Permissions.entries,
        RequestPermissionEventSchema.Permissions.CAMERA to "CAMERA",
        RequestPermissionEventSchema.Permissions.GALLERY to "GALLERY",
        RequestPermissionEventSchema.Permissions.STORAGE to "STORAGE",
        RequestPermissionEventSchema.Permissions.MICROPHONE to "MICROPHONE",
        RequestPermissionEventSchema.Permissions.LOCATION to "LOCATION",
        RequestPermissionEventSchema.Permissions.NOTIFICATION to "NOTIFICATION",
        RequestPermissionEventSchema.Permissions.CONTACTS to "CONTACTS"
    )

    @Serializable
    private class PermissionsWire(val value: RequestPermissionEventSchema.Permissions)
}

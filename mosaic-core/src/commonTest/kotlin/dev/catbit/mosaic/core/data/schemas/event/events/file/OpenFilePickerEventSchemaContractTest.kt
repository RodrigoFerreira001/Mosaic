package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class OpenFilePickerEventSchemaContractTest {

    @Test
    fun openFilePickerEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        OpenFilePickerEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            fileType = OpenFilePickerEventSchema.FileType.File(
                types = persistentListOf("types")
            ),
            pickMode = OpenFilePickerEventSchema.PickMode.Single,
            outputType = FileOutputType.Base64
        ),
        "type", "id", "trigger", "events", "fileType", "pickMode", "outputType"
    )

    @Test
    fun openFilePickerEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        OpenFilePickerEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            fileType = OpenFilePickerEventSchema.FileType.File(
                types = persistentListOf("types")
            ),
            pickMode = OpenFilePickerEventSchema.PickMode.Single,
            outputType = FileOutputType.PlatformFile
        ),
        """{"type":"OpenFilePicker","id":"id","trigger":{"type":"OnClick"},"fileType":{"type":"File","types":["types"]},"pickMode":{"type":"Single"}}"""
    )

    @Test
    fun fileTypeFileTravelsWithEveryField() = Contract.assertRoundTrip(
        OpenFilePickerEventSchema.FileType.serializer(),
        OpenFilePickerEventSchema.FileType.File(
            types = persistentListOf("types")
        ),
        "type", "types"
    )
}

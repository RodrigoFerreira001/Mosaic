package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DeleteFilesEventSchemaContractTest {

    @Test
    fun deleteFilesEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        DeleteFilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            target = DeleteFilesEventSchema.DeleteTarget.Multiple(
                fileNames = persistentListOf("fileNames")
            )
        ),
        "type", "id", "trigger", "events", "target"
    )

    @Test
    fun deleteFilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        DeleteFilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            target = DeleteFilesEventSchema.DeleteTarget.Multiple(
                fileNames = persistentListOf("fileNames")
            )
        ),
        """{"type":"DeleteFiles","id":"id","trigger":{"type":"OnClick"},"target":{"type":"Multiple","fileNames":["fileNames"]}}"""
    )

    @Test
    fun deleteTargetSingleTravelsWithEveryField() = Contract.assertRoundTrip(
        DeleteFilesEventSchema.DeleteTarget.serializer(),
        DeleteFilesEventSchema.DeleteTarget.Single(
            fileName = "fileName"
        ),
        "type", "fileName"
    )

    @Test
    fun deleteTargetMultipleTravelsWithEveryField() = Contract.assertRoundTrip(
        DeleteFilesEventSchema.DeleteTarget.serializer(),
        DeleteFilesEventSchema.DeleteTarget.Multiple(
            fileNames = persistentListOf("fileNames")
        ),
        "type", "fileNames"
    )
}

package dev.catbit.mosaic.core.data.schemas.event.events.image

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.serializer

class TakePictureEventSchemaContractTest {

    @Test
    fun takePictureEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        TakePictureEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            compression = CompressionScheme.ByQuality(
                qualityPercent = 0.25f
            ),
            resize = ImageResizeOptions(
                maxLongEdgePx = 10,
                downscaleOnly = false,
                maintainAspectRatio = false
            ),
            outputType = TakePictureEventSchema.OutputType.Base64
        ),
        "type", "id", "trigger", "events", "compression", "resize", "outputType"
    )

    @Test
    fun takePictureEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        TakePictureEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            compression = null,
            resize = null,
            outputType = TakePictureEventSchema.OutputType.Base64
        ),
        """{"type":"TakePicture","id":"id","trigger":{"type":"OnClick"},"outputType":"Base64"}"""
    )

    @Test
    fun outputTypeTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<TakePictureEventSchema.OutputType>(),
        TakePictureEventSchema.OutputType.entries,
        TakePictureEventSchema.OutputType.ArrayOfBytes to "ArrayOfBytes",
        TakePictureEventSchema.OutputType.Base64 to "Base64"
    )
}

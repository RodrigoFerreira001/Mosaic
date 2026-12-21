package dev.catbit.mosaic.core.data.schemas.event.events.image

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.serializer

class GetImageFromGalleryEventSchemaContractTest {

    @Test
    fun getImageFromGalleryEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        GetImageFromGalleryEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            compression = CompressionScheme.ByQuality(
                qualityPercent = 0.75f
            ),
            resize = ImageResizeOptions(
                maxLongEdgePx = 7,
                downscaleOnly = false,
                maintainAspectRatio = false
            ),
            outputType = GetImageFromGalleryEventSchema.OutputType.Base64
        ),
        "type", "id", "trigger", "events", "compression", "resize", "outputType"
    )

    @Test
    fun getImageFromGalleryEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        GetImageFromGalleryEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            compression = null,
            resize = null,
            outputType = GetImageFromGalleryEventSchema.OutputType.Base64
        ),
        """{"type":"GetImageFromGallery","id":"id","trigger":{"type":"OnClick"},"outputType":"Base64"}"""
    )

    @Test
    fun outputTypeTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<GetImageFromGalleryEventSchema.OutputType>(),
        GetImageFromGalleryEventSchema.OutputType.entries,
        GetImageFromGalleryEventSchema.OutputType.ArrayOfBytes to "ArrayOfBytes",
        GetImageFromGalleryEventSchema.OutputType.Base64 to "Base64"
    )
}

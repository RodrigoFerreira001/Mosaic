package dev.catbit.mosaic.core.data.schemas.event.events.image

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.serializer

class GetImageFromGalleryEventSchemaContractTest {

    @Test
    fun getImageFromGalleryEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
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
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "compression", "resize", "outputType"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun getImageFromGalleryEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"GetImageFromGallery","id":"id","trigger":{"type":"OnClick"},"outputType":"Base64"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                GetImageFromGalleryEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    compression = null,
                    resize = null,
                    outputType = GetImageFromGalleryEventSchema.OutputType.Base64
                ),
                decoded
            )
        }
    }

    @Test
    fun outputTypeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<GetImageFromGalleryEventSchema.OutputType>(), GetImageFromGalleryEventSchema.OutputType.entries) }

        then {
            assertEquals(
                mapOf(
                    GetImageFromGalleryEventSchema.OutputType.ArrayOfBytes to "ArrayOfBytes",
                    GetImageFromGalleryEventSchema.OutputType.Base64 to "Base64"
                ),
                wire.names
            )
            assertEquals(GetImageFromGalleryEventSchema.OutputType.entries, wire.decoded)
        }
    }
}

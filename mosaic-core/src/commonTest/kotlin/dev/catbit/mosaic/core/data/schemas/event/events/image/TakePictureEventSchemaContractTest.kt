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

class TakePictureEventSchemaContractTest {

    @Test
    fun takePictureEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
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
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "compression", "resize", "outputType"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun takePictureEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"TakePicture","id":"id","trigger":{"type":"OnClick"},"outputType":"Base64"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                TakePictureEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    compression = null,
                    resize = null,
                    outputType = TakePictureEventSchema.OutputType.Base64
                ),
                decoded
            )
        }
    }

    @Test
    fun outputTypeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<TakePictureEventSchema.OutputType>(), TakePictureEventSchema.OutputType.entries) }

        then {
            assertEquals(
                mapOf(
                    TakePictureEventSchema.OutputType.ArrayOfBytes to "ArrayOfBytes",
                    TakePictureEventSchema.OutputType.Base64 to "Base64"
                ),
                wire.names
            )
            assertEquals(TakePictureEventSchema.OutputType.entries, wire.decoded)
        }
    }
}

package dev.catbit.mosaic.core.data.schemas.event.events.theme

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.serializer

class SetColorModeEventSchemaContractTest {

    @Test
    fun setColorModeEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SetColorModeEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                colorMode = SetColorModeEventSchema.ColorMode.SystemDefault
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "colorMode"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun setColorModeEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"SetColorMode","id":"id","trigger":{"type":"OnClick"},"colorMode":"SystemDefault"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                SetColorModeEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    colorMode = SetColorModeEventSchema.ColorMode.SystemDefault
                ),
                decoded
            )
        }
    }

    @Test
    fun colorModeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<SetColorModeEventSchema.ColorMode>(), SetColorModeEventSchema.ColorMode.entries) }

        then {
            assertEquals(
                mapOf(
                    SetColorModeEventSchema.ColorMode.Light to "Light",
                    SetColorModeEventSchema.ColorMode.Dark to "Dark",
                    SetColorModeEventSchema.ColorMode.SystemDefault to "SystemDefault"
                ),
                wire.names
            )
            assertEquals(SetColorModeEventSchema.ColorMode.entries, wire.decoded)
        }
    }
}

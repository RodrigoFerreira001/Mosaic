package dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SnackbarAppearanceSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.serializer

class DisplaySnackbarEventSchemaContractTest {

    @Test
    fun displaySnackbarEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DisplaySnackbarEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                message = "message",
                duration = DisplaySnackbarEventSchema.SnackbarDuration.Indefinite,
                actionLabel = "actionLabel",
                appearance = SnackbarAppearanceSchema(
                    containerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    contentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    actionContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    dismissActionContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    shape = ShapeSchema.Circle
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "message", "duration", "actionLabel", "appearance"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun displaySnackbarEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DisplaySnackbar","id":"id","trigger":{"type":"OnClick"},"message":"message"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                DisplaySnackbarEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    message = "message",
                    duration = DisplaySnackbarEventSchema.SnackbarDuration.Short,
                    actionLabel = null,
                    appearance = null
                ),
                decoded
            )
        }
    }

    @Test
    fun snackbarDurationTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<DisplaySnackbarEventSchema.SnackbarDuration>(), DisplaySnackbarEventSchema.SnackbarDuration.entries) }

        then {
            assertEquals(
                mapOf(
                    DisplaySnackbarEventSchema.SnackbarDuration.Short to "Short",
                    DisplaySnackbarEventSchema.SnackbarDuration.Long to "Long",
                    DisplaySnackbarEventSchema.SnackbarDuration.Indefinite to "Indefinite"
                ),
                wire.names
            )
            assertEquals(DisplaySnackbarEventSchema.SnackbarDuration.entries, wire.decoded)
        }
    }
}

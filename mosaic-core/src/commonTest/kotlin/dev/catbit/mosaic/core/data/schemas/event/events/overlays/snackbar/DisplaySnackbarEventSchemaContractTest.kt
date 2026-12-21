package dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SnackbarAppearanceSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.serializer

class DisplaySnackbarEventSchemaContractTest {

    @Test
    fun displaySnackbarEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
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
        ),
        "type", "id", "trigger", "events", "message", "duration", "actionLabel", "appearance"
    )

    @Test
    fun displaySnackbarEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        DisplaySnackbarEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            message = "message",
            duration = DisplaySnackbarEventSchema.SnackbarDuration.Short,
            actionLabel = null,
            appearance = null
        ),
        """{"type":"DisplaySnackbar","id":"id","trigger":{"type":"OnClick"},"message":"message"}"""
    )

    @Test
    fun snackbarDurationTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<DisplaySnackbarEventSchema.SnackbarDuration>(),
        DisplaySnackbarEventSchema.SnackbarDuration.entries,
        DisplaySnackbarEventSchema.SnackbarDuration.Short to "Short",
        DisplaySnackbarEventSchema.SnackbarDuration.Long to "Long",
        DisplaySnackbarEventSchema.SnackbarDuration.Indefinite to "Indefinite"
    )
}

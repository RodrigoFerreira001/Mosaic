package dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.style.DialogAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DisplayDialogEventSchemaContractTest {

    @Test
    fun displayDialogEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        DisplayDialogEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            dialogId = "dialogId",
            tiles = persistentListOf(Contract.tile),
            isCancellable = true,
            usePlatformDefaultWidth = true,
            appearance = DialogAppearanceSchema(
                shape = ShapeSchema.Circle,
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
                    value = "value"
                ),
                tonalElevation = ElevationSchema.Dp(
                    value = 10
                )
            )
        ),
        "type", "id", "trigger", "events", "dialogId", "tiles", "isCancellable", "usePlatformDefaultWidth", "appearance"
    )

    @Test
    fun displayDialogEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        DisplayDialogEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            dialogId = "dialogId",
            tiles = persistentListOf(Contract.tile),
            isCancellable = true,
            usePlatformDefaultWidth = true,
            appearance = null
        ),
        """{"type":"DisplayDialog","id":"id","trigger":{"type":"OnClick"},"dialogId":"dialogId","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"isCancellable":true,"usePlatformDefaultWidth":true}"""
    )
}

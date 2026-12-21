package dev.catbit.mosaic.core.data.schemas.event.events.overlays.bottom_sheet

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DisplayBottomSheetEventSchemaContractTest {

    @Test
    fun displayBottomSheetEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        DisplayBottomSheetEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            bottomSheetId = "bottomSheetId",
            tiles = persistentListOf(Contract.tile),
            isCancellable = true,
            fill = true,
            allowsPartialExpansion = true,
            appearance = SheetAppearanceSchema(
                shape = ShapeSchema.Circle,
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
                    value = "value"
                ),
                tonalElevation = ElevationSchema.Dp(
                    value = 8
                ),
                scrimColor = ColorSchema.Hex(
                    value = "value"
                ),
                maxWidth = 9,
                dragHandle = true
            )
        ),
        "type", "id", "trigger", "events", "bottomSheetId", "tiles", "isCancellable", "fill", "allowsPartialExpansion", "appearance"
    )

    @Test
    fun displayBottomSheetEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        DisplayBottomSheetEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            bottomSheetId = "bottomSheetId",
            tiles = persistentListOf(Contract.tile),
            isCancellable = true,
            fill = true,
            allowsPartialExpansion = true,
            appearance = null
        ),
        """{"type":"DisplayBottomSheet","id":"id","trigger":{"type":"OnClick"},"bottomSheetId":"bottomSheetId","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"isCancellable":true,"fill":true,"allowsPartialExpansion":true}"""
    )
}

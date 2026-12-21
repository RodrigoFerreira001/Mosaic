package dev.catbit.mosaic.core.data.schemas.tile.placement

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ArrangementSchemaContractTest {

    @Test
    fun horizontalSpacedByTravelsWithEveryField() = Contract.assertRoundTrip(
        ArrangementSchema.Horizontal.serializer(),
        ArrangementSchema.Horizontal.SpacedBy(
            space = 5,
            alignment = AlignmentSchema.Horizontal.Center
        ),
        "type", "space", "alignment"
    )

    @Test
    fun verticalSpacedByTravelsWithEveryField() = Contract.assertRoundTrip(
        ArrangementSchema.Vertical.serializer(),
        ArrangementSchema.Vertical.SpacedBy(
            space = 6,
            alignment = AlignmentSchema.Vertical.Bottom
        ),
        "type", "space", "alignment"
    )
}

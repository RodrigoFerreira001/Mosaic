package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf

class BlurSchemaContractTest {

    @Test
    fun blurSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        BlurSchema.serializer(),
        BlurSchema(
            radius = BlurRadiusSchema.HorizontalGradient(
                stops = persistentListOf(BlurStopSchema(
                    fraction = 0.25f,
                    radius = 7
                ))
            ),
            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
        ),
        "radius", "edgeTreatment"
    )

    @Test
    fun blurSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BlurSchema.serializer(),
        BlurSchema(
            radius = BlurRadiusSchema.HorizontalGradient(
                stops = persistentListOf(BlurStopSchema(
                    fraction = 0.5f,
                    radius = 9
                ))
            ),
            edgeTreatment = null
        ),
        """{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.5,"radius":9}]}}"""
    )
}

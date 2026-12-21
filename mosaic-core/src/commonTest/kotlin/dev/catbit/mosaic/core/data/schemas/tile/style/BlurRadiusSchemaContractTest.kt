package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf

class BlurRadiusSchemaContractTest {

    @Test
    fun uniformTravelsWithEveryField() = Contract.assertRoundTrip(
        BlurRadiusSchema.serializer(),
        BlurRadiusSchema.Uniform(
            radius = 2,
            radiusY = 3
        ),
        "type", "radius", "radiusY"
    )

    @Test
    fun uniformFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BlurRadiusSchema.serializer(),
        BlurRadiusSchema.Uniform(
            radius = 4,
            radiusY = null
        ),
        """{"type":"uniform","radius":4}"""
    )

    @Test
    fun verticalGradientTravelsWithEveryField() = Contract.assertRoundTrip(
        BlurRadiusSchema.serializer(),
        BlurRadiusSchema.VerticalGradient(
            stops = persistentListOf(BlurStopSchema(
                fraction = 0.5f,
                radius = 6
            ))
        ),
        "type", "stops"
    )

    @Test
    fun horizontalGradientTravelsWithEveryField() = Contract.assertRoundTrip(
        BlurRadiusSchema.serializer(),
        BlurRadiusSchema.HorizontalGradient(
            stops = persistentListOf(BlurStopSchema(
                fraction = 0.75f,
                radius = 8
            ))
        ),
        "type", "stops"
    )

    @Test
    fun linearGradientTravelsWithEveryField() = Contract.assertRoundTrip(
        BlurRadiusSchema.serializer(),
        BlurRadiusSchema.LinearGradient(
            stops = persistentListOf(BlurStopSchema(
                fraction = 0.125f,
                radius = 10
            )),
            start = OffsetSchema(
                x = 2,
                y = 3
            ),
            end = OffsetSchema(
                x = 4,
                y = 5
            )
        ),
        "type", "stops", "start", "end"
    )

    @Test
    fun linearGradientFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BlurRadiusSchema.serializer(),
        BlurRadiusSchema.LinearGradient(
            stops = persistentListOf(BlurStopSchema(
                fraction = 0.875f,
                radius = 7
            )),
            start = OffsetSchema(
                x = 0,
                y = 0
            ),
            end = null
        ),
        """{"type":"linear_gradient","stops":[{"fraction":0.875,"radius":7}]}"""
    )

    @Test
    fun radialGradientTravelsWithEveryField() = Contract.assertRoundTrip(
        BlurRadiusSchema.serializer(),
        BlurRadiusSchema.RadialGradient(
            stops = persistentListOf(BlurStopSchema(
                fraction = 0.25f,
                radius = 9
            )),
            center = OffsetSchema(
                x = 10,
                y = 2
            ),
            fallOffRadius = 3
        ),
        "type", "stops", "center", "fallOffRadius"
    )

    @Test
    fun radialGradientFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BlurRadiusSchema.serializer(),
        BlurRadiusSchema.RadialGradient(
            stops = persistentListOf(BlurStopSchema(
                fraction = 0.875f,
                radius = 5
            )),
            center = null,
            fallOffRadius = null
        ),
        """{"type":"radial_gradient","stops":[{"fraction":0.875,"radius":5}]}"""
    )
}

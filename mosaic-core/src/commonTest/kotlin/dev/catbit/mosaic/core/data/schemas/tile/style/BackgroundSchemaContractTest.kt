package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf

class BackgroundSchemaContractTest {

    @Test
    fun solidColorTravelsWithEveryField() = Contract.assertRoundTrip(
        BackgroundSchema.serializer(),
        BackgroundSchema.SolidColor(
            color = ColorSchema.Hex(
                value = "value"
            ),
            alpha = 0.875f
        ),
        "type", "color", "alpha"
    )

    @Test
    fun solidColorFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BackgroundSchema.serializer(),
        BackgroundSchema.SolidColor(
            color = ColorSchema.Hex(
                value = "value"
            ),
            alpha = 1.0f
        ),
        """{"type":"solid_color","color":{"type":"hex","value":"value"}}"""
    )

    @Test
    fun linearGradientTravelsWithEveryField() = Contract.assertRoundTrip(
        BackgroundSchema.serializer(),
        BackgroundSchema.LinearGradient(
            colorStops = persistentListOf(ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.125f
            )),
            start = OffsetSchema(
                x = 2,
                y = 3
            ),
            end = OffsetSchema(
                x = 4,
                y = 5
            ),
            tileMode = TileModeSchema.DECAL,
            alpha = 0.75f
        ),
        "type", "colorStops", "start", "end", "tileMode", "alpha"
    )

    @Test
    fun linearGradientFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BackgroundSchema.serializer(),
        BackgroundSchema.LinearGradient(
            colorStops = persistentListOf(ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.875f
            )),
            start = OffsetSchema(
                x = 0,
                y = 0
            ),
            end = null,
            tileMode = TileModeSchema.CLAMP,
            alpha = 1.0f
        ),
        """{"type":"linear_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.875}]}"""
    )

    @Test
    fun horizontalGradientTravelsWithEveryField() = Contract.assertRoundTrip(
        BackgroundSchema.serializer(),
        BackgroundSchema.HorizontalGradient(
            colorStops = persistentListOf(ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.125f
            )),
            startX = 9,
            endX = 10,
            tileMode = TileModeSchema.DECAL,
            alpha = 0.5f
        ),
        "type", "colorStops", "startX", "endX", "tileMode", "alpha"
    )

    @Test
    fun horizontalGradientFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BackgroundSchema.serializer(),
        BackgroundSchema.HorizontalGradient(
            colorStops = persistentListOf(ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.625f
            )),
            startX = 0,
            endX = null,
            tileMode = TileModeSchema.CLAMP,
            alpha = 1.0f
        ),
        """{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.625}]}"""
    )

    @Test
    fun verticalGradientTravelsWithEveryField() = Contract.assertRoundTrip(
        BackgroundSchema.serializer(),
        BackgroundSchema.VerticalGradient(
            colorStops = persistentListOf(ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.75f
            )),
            startY = 5,
            endY = 6,
            tileMode = TileModeSchema.DECAL,
            alpha = 0.25f
        ),
        "type", "colorStops", "startY", "endY", "tileMode", "alpha"
    )

    @Test
    fun verticalGradientFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BackgroundSchema.serializer(),
        BackgroundSchema.VerticalGradient(
            colorStops = persistentListOf(ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.375f
            )),
            startY = 0,
            endY = null,
            tileMode = TileModeSchema.CLAMP,
            alpha = 1.0f
        ),
        """{"type":"vertical_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.375}]}"""
    )

    @Test
    fun radialGradientTravelsWithEveryField() = Contract.assertRoundTrip(
        BackgroundSchema.serializer(),
        BackgroundSchema.RadialGradient(
            colorStops = persistentListOf(ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.5f
            )),
            center = OffsetSchema(
                x = 10,
                y = 2
            ),
            radius = 3,
            tileMode = TileModeSchema.DECAL,
            alpha = 0.125f
        ),
        "type", "colorStops", "center", "radius", "tileMode", "alpha"
    )

    @Test
    fun radialGradientFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BackgroundSchema.serializer(),
        BackgroundSchema.RadialGradient(
            colorStops = persistentListOf(ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.25f
            )),
            center = null,
            radius = null,
            tileMode = TileModeSchema.CLAMP,
            alpha = 1.0f
        ),
        """{"type":"radial_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.25}]}"""
    )

    @Test
    fun sweepGradientTravelsWithEveryField() = Contract.assertRoundTrip(
        BackgroundSchema.serializer(),
        BackgroundSchema.SweepGradient(
            colorStops = persistentListOf(ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.375f
            )),
            center = OffsetSchema(
                x = 7,
                y = 8
            ),
            alpha = 0.75f
        ),
        "type", "colorStops", "center", "alpha"
    )

    @Test
    fun sweepGradientFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BackgroundSchema.serializer(),
        BackgroundSchema.SweepGradient(
            colorStops = persistentListOf(ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.875f
            )),
            center = null,
            alpha = 1.0f
        ),
        """{"type":"sweep_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.875}]}"""
    )
}

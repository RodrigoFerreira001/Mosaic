package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf

class ColorFilterSchemaContractTest {

    @Test
    fun tintTravelsWithEveryField() = Contract.assertRoundTrip(
        ColorFilterSchema.serializer(),
        ColorFilterSchema.Tint(
            color = ColorSchema.Hex(
                value = "value"
            ),
            blendMode = BlendModeSchema.LUMINOSITY
        ),
        "type", "color", "blendMode"
    )

    @Test
    fun tintFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ColorFilterSchema.serializer(),
        ColorFilterSchema.Tint(
            color = ColorSchema.Hex(
                value = "value"
            ),
            blendMode = null
        ),
        """{"type":"tint","color":{"type":"hex","value":"value"}}"""
    )

    @Test
    fun lightingTravelsWithEveryField() = Contract.assertRoundTrip(
        ColorFilterSchema.serializer(),
        ColorFilterSchema.Lighting(
            multiply = ColorSchema.Hex(
                value = "value"
            ),
            add = ColorSchema.Hex(
                value = "value"
            )
        ),
        "type", "multiply", "add"
    )
}

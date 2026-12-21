package dev.catbit.mosaic.core.data.schemas.color

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.Serializable

class ColorSchemaContractTest {

    @Test
    fun hexTravelsWithEveryField() = Contract.assertRoundTrip(
        ColorSchema.serializer(),
        ColorSchema.Hex(
            value = "value"
        ),
        "type", "value"
    )

    @Test
    fun rgbaTravelsWithEveryField() = Contract.assertRoundTrip(
        ColorSchema.serializer(),
        ColorSchema.Rgba(
            r = 0.375f,
            g = 0.5f,
            b = 0.625f,
            alpha = 0.75f
        ),
        "type", "r", "g", "b", "alpha"
    )

    @Test
    fun themeTravelsWithEveryField() = Contract.assertRoundTrip(
        ColorSchema.serializer(),
        ColorSchema.Theme(
            value = ColorSchema.Theme.Color.ON_TERTIARY_FIXED_VARIANT,
            alpha = 0.875f
        ),
        "type", "value", "alpha"
    )

    @Test
    fun themeFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ColorSchema.serializer(),
        ColorSchema.Theme(
            value = ColorSchema.Theme.Color.ON_TERTIARY_FIXED_VARIANT,
            alpha = null
        ),
        """{"type":"theme","value":"ON_TERTIARY_FIXED_VARIANT"}"""
    )

    @Test
    fun themeColorTravelsUnderItsWireNames() = Contract.assertEnumWire(
        ThemeColorWire.serializer(),
        ::ThemeColorWire,
        ThemeColorWire::value,
        ColorSchema.Theme.Color.entries,
        ColorSchema.Theme.Color.PRIMARY to "PRIMARY",
        ColorSchema.Theme.Color.ON_PRIMARY to "ON_PRIMARY",
        ColorSchema.Theme.Color.PRIMARY_CONTAINER to "PRIMARY_CONTAINER",
        ColorSchema.Theme.Color.ON_PRIMARY_CONTAINER to "ON_PRIMARY_CONTAINER",
        ColorSchema.Theme.Color.SECONDARY to "SECONDARY",
        ColorSchema.Theme.Color.ON_SECONDARY to "ON_SECONDARY",
        ColorSchema.Theme.Color.SECONDARY_CONTAINER to "SECONDARY_CONTAINER",
        ColorSchema.Theme.Color.ON_SECONDARY_CONTAINER to "ON_SECONDARY_CONTAINER",
        ColorSchema.Theme.Color.TERTIARY to "TERTIARY",
        ColorSchema.Theme.Color.ON_TERTIARY to "ON_TERTIARY",
        ColorSchema.Theme.Color.TERTIARY_CONTAINER to "TERTIARY_CONTAINER",
        ColorSchema.Theme.Color.ON_TERTIARY_CONTAINER to "ON_TERTIARY_CONTAINER",
        ColorSchema.Theme.Color.ERROR to "ERROR",
        ColorSchema.Theme.Color.ON_ERROR to "ON_ERROR",
        ColorSchema.Theme.Color.ERROR_CONTAINER to "ERROR_CONTAINER",
        ColorSchema.Theme.Color.ON_ERROR_CONTAINER to "ON_ERROR_CONTAINER",
        ColorSchema.Theme.Color.BACKGROUND to "BACKGROUND",
        ColorSchema.Theme.Color.ON_BACKGROUND to "ON_BACKGROUND",
        ColorSchema.Theme.Color.SURFACE to "SURFACE",
        ColorSchema.Theme.Color.ON_SURFACE to "ON_SURFACE",
        ColorSchema.Theme.Color.SURFACE_VARIANT to "SURFACE_VARIANT",
        ColorSchema.Theme.Color.ON_SURFACE_VARIANT to "ON_SURFACE_VARIANT",
        ColorSchema.Theme.Color.OUTLINE to "OUTLINE",
        ColorSchema.Theme.Color.OUTLINE_VARIANT to "OUTLINE_VARIANT",
        ColorSchema.Theme.Color.SCRIM to "SCRIM",
        ColorSchema.Theme.Color.INVERSE_SURFACE to "INVERSE_SURFACE",
        ColorSchema.Theme.Color.INVERSE_ON_SURFACE to "INVERSE_ON_SURFACE",
        ColorSchema.Theme.Color.INVERSE_PRIMARY to "INVERSE_PRIMARY",
        ColorSchema.Theme.Color.SURFACE_DIM to "SURFACE_DIM",
        ColorSchema.Theme.Color.SURFACE_BRIGHT to "SURFACE_BRIGHT",
        ColorSchema.Theme.Color.SURFACE_CONTAINER_LOWEST to "SURFACE_CONTAINER_LOWEST",
        ColorSchema.Theme.Color.SURFACE_CONTAINER_LOW to "SURFACE_CONTAINER_LOW",
        ColorSchema.Theme.Color.SURFACE_CONTAINER to "SURFACE_CONTAINER",
        ColorSchema.Theme.Color.SURFACE_CONTAINER_HIGH to "SURFACE_CONTAINER_HIGH",
        ColorSchema.Theme.Color.SURFACE_CONTAINER_HIGHEST to "SURFACE_CONTAINER_HIGHEST",
        ColorSchema.Theme.Color.SURFACE_TINT to "SURFACE_TINT",
        ColorSchema.Theme.Color.PRIMARY_FIXED to "PRIMARY_FIXED",
        ColorSchema.Theme.Color.PRIMARY_FIXED_DIM to "PRIMARY_FIXED_DIM",
        ColorSchema.Theme.Color.ON_PRIMARY_FIXED to "ON_PRIMARY_FIXED",
        ColorSchema.Theme.Color.ON_PRIMARY_FIXED_VARIANT to "ON_PRIMARY_FIXED_VARIANT",
        ColorSchema.Theme.Color.SECONDARY_FIXED to "SECONDARY_FIXED",
        ColorSchema.Theme.Color.SECONDARY_FIXED_DIM to "SECONDARY_FIXED_DIM",
        ColorSchema.Theme.Color.ON_SECONDARY_FIXED to "ON_SECONDARY_FIXED",
        ColorSchema.Theme.Color.ON_SECONDARY_FIXED_VARIANT to "ON_SECONDARY_FIXED_VARIANT",
        ColorSchema.Theme.Color.TERTIARY_FIXED to "TERTIARY_FIXED",
        ColorSchema.Theme.Color.TERTIARY_FIXED_DIM to "TERTIARY_FIXED_DIM",
        ColorSchema.Theme.Color.ON_TERTIARY_FIXED to "ON_TERTIARY_FIXED",
        ColorSchema.Theme.Color.ON_TERTIARY_FIXED_VARIANT to "ON_TERTIARY_FIXED_VARIANT"
    )

    @Serializable
    private class ThemeColorWire(val value: ColorSchema.Theme.Color)
}

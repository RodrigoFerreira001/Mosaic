package dev.catbit.mosaic.server.builder.color

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema.Theme.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ColorHelperTest {

    @Test
    fun newThemeRoleHelpersReturnTheMatchingRole() {
        val expected = mapOf(
            themeColorSurfaceTint() to Color.SURFACE_TINT,
            themeColorPrimaryFixed() to Color.PRIMARY_FIXED,
            themeColorPrimaryFixedDim() to Color.PRIMARY_FIXED_DIM,
            themeColorOnPrimaryFixed() to Color.ON_PRIMARY_FIXED,
            themeColorOnPrimaryFixedVariant() to Color.ON_PRIMARY_FIXED_VARIANT,
            themeColorSecondaryFixed() to Color.SECONDARY_FIXED,
            themeColorSecondaryFixedDim() to Color.SECONDARY_FIXED_DIM,
            themeColorOnSecondaryFixed() to Color.ON_SECONDARY_FIXED,
            themeColorOnSecondaryFixedVariant() to Color.ON_SECONDARY_FIXED_VARIANT,
            themeColorTertiaryFixed() to Color.TERTIARY_FIXED,
            themeColorTertiaryFixedDim() to Color.TERTIARY_FIXED_DIM,
            themeColorOnTertiaryFixed() to Color.ON_TERTIARY_FIXED,
            themeColorOnTertiaryFixedVariant() to Color.ON_TERTIARY_FIXED_VARIANT
        )

        expected.forEach { (actual, role) -> assertEquals(role, actual) }
        assertEquals(13, expected.size)
    }

    @Test
    fun everyNewRoleHasAHelper() {
        val withHelper = setOf(
            themeColorSurfaceTint(), themeColorPrimaryFixed(), themeColorPrimaryFixedDim(),
            themeColorOnPrimaryFixed(), themeColorOnPrimaryFixedVariant(), themeColorSecondaryFixed(),
            themeColorSecondaryFixedDim(), themeColorOnSecondaryFixed(), themeColorOnSecondaryFixedVariant(),
            themeColorTertiaryFixed(), themeColorTertiaryFixedDim(), themeColorOnTertiaryFixed(),
            themeColorOnTertiaryFixedVariant()
        )
        val newRoles = Color.entries.filter { it.name.contains("FIXED") || it == Color.SURFACE_TINT }.toSet()

        assertEquals(newRoles, withHelper)
    }

    @Test
    fun themeColorWithoutAlphaHasNullAlpha() {
        val color = color(themeColorPrimary())

        assertEquals(ColorSchema.Theme(Color.PRIMARY), color)
        assertNull(color.alpha)
    }

    @Test
    fun themeColorWithAlphaCarriesIt() {
        val color = color(themeColorOnSurface(), alpha = 0.38f)

        assertEquals(ColorSchema.Theme(Color.ON_SURFACE, alpha = 0.38f), color)
    }
}

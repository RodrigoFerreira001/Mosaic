package dev.catbit.mosaic.server.builder.color

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema.Theme.Color
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ColorHelperTest {

    @Test
    fun newThemeRoleHelpersReturnTheMatchingRole() = testCase {
        val roles = whenever {
            mapOf(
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
        }

        then { roles.forEach { (actual, role) -> assertEquals(role, actual) } }
    }


    @Test
    fun everyNewRoleHasAHelper() = testCase {
        val withHelper = given {
            setOf(
                themeColorSurfaceTint(), themeColorPrimaryFixed(), themeColorPrimaryFixedDim(),
                themeColorOnPrimaryFixed(), themeColorOnPrimaryFixedVariant(), themeColorSecondaryFixed(),
                themeColorSecondaryFixedDim(), themeColorOnSecondaryFixed(), themeColorOnSecondaryFixedVariant(),
                themeColorTertiaryFixed(), themeColorTertiaryFixedDim(), themeColorOnTertiaryFixed(),
                themeColorOnTertiaryFixedVariant()
            )
        }

        val newRoles = whenever { Color.entries.filter { it.name.contains("FIXED") || it == Color.SURFACE_TINT }.toSet() }

        then { assertEquals(newRoles, withHelper) }
    }

    @Test
    fun themeColorWithoutAlphaHasNullAlpha() = testCase {
        val color = whenever { color(themeColorPrimary()) }

        then {
            assertEquals(ColorSchema.Theme(Color.PRIMARY), color)
            assertNull(color.alpha)
        }
    }

    @Test
    fun themeColorWithAlphaCarriesIt() = testCase {
        val color = whenever { color(themeColorOnSurface(), alpha = 0.38f) }

        then { assertEquals(ColorSchema.Theme(Color.ON_SURFACE, alpha = 0.38f), color) }
    }
}

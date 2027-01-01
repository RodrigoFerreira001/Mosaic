package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.material3.lightColorScheme
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.waterfall
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.test.support.composing
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CornerPercentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationBarItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextSelectionColorsSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SchemaResolversTest : PlatformUiTest() {

    private fun inComposition(block: @Composable () -> Unit) = runComposeUiTest { setContent { block() } }

    private val red = ColorSchema.Hex("#FF0000")
    private val redColor = Color(0xFFFF0000)

    @Test
    fun themeRoleResolvesAgainstTheActiveColorScheme() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                val scheme = MaterialTheme.colorScheme

                listOf(
                    scheme.primaryFixedDim,
                    scheme.onTertiaryFixedVariant,
                    scheme.surfaceTint
                ) to listOf(
                    ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY_FIXED_DIM).toComposeColor(),
                    ColorSchema.Theme(ColorSchema.Theme.Color.ON_TERTIARY_FIXED_VARIANT).toComposeColor(),
                    ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_TINT).toComposeColor()
                )
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun everyThemeColorIsItsOwnRoleOfTheScheme() = composeTestCase {
        val scheme = given {
            lightColorScheme(
                primary = Color(0xFF050301),
                onPrimary = Color(0xFF0A0602),
                primaryContainer = Color(0xFF0F0903),
                onPrimaryContainer = Color(0xFF140C04),
                secondary = Color(0xFF190F05),
                onSecondary = Color(0xFF1E1206),
                secondaryContainer = Color(0xFF231507),
                onSecondaryContainer = Color(0xFF281808),
                tertiary = Color(0xFF2D1B09),
                onTertiary = Color(0xFF321E0A),
                tertiaryContainer = Color(0xFF37210B),
                onTertiaryContainer = Color(0xFF3C240C),
                error = Color(0xFF41270D),
                onError = Color(0xFF462A0E),
                errorContainer = Color(0xFF4B2D0F),
                onErrorContainer = Color(0xFF503010),
                background = Color(0xFF553311),
                onBackground = Color(0xFF5A3612),
                surface = Color(0xFF5F3913),
                onSurface = Color(0xFF643C14),
                surfaceVariant = Color(0xFF693F15),
                onSurfaceVariant = Color(0xFF6E4216),
                outline = Color(0xFF734517),
                outlineVariant = Color(0xFF784818),
                scrim = Color(0xFF7D4B19),
                inverseSurface = Color(0xFF824E1A),
                inverseOnSurface = Color(0xFF87511B),
                inversePrimary = Color(0xFF8C541C),
                surfaceDim = Color(0xFF91571D),
                surfaceBright = Color(0xFF965A1E),
                surfaceContainerLowest = Color(0xFF9B5D1F),
                surfaceContainerLow = Color(0xFFA06020),
                surfaceContainer = Color(0xFFA56321),
                surfaceContainerHigh = Color(0xFFAA6622),
                surfaceContainerHighest = Color(0xFFAF6923),
                surfaceTint = Color(0xFFB46C24),
                primaryFixed = Color(0xFFB96F25),
                primaryFixedDim = Color(0xFFBE7226),
                onPrimaryFixed = Color(0xFFC37527),
                onPrimaryFixedVariant = Color(0xFFC87828),
                secondaryFixed = Color(0xFFCD7B29),
                secondaryFixedDim = Color(0xFFD27E2A),
                onSecondaryFixed = Color(0xFFD7812B),
                onSecondaryFixedVariant = Color(0xFFDC842C),
                tertiaryFixed = Color(0xFFE1872D),
                tertiaryFixedDim = Color(0xFFE68A2E),
                onTertiaryFixed = Color(0xFFEB8D2F),
                onTertiaryFixedVariant = Color(0xFFF09030)
            )
        }

        val resolved = whenever {
            composing {
                val colors = mutableMapOf<ColorSchema.Theme.Color, Color>()
                MaterialTheme(scheme) { ColorSchema.Theme.Color.entries.forEach { colors[it] = ColorSchema.Theme(it).toComposeColor() } }
                colors
            }
        }

        then {
            assertEquals<Map<ColorSchema.Theme.Color, Color>>(
                mapOf(
                    ColorSchema.Theme.Color.PRIMARY to scheme.primary,
                    ColorSchema.Theme.Color.ON_PRIMARY to scheme.onPrimary,
                    ColorSchema.Theme.Color.PRIMARY_CONTAINER to scheme.primaryContainer,
                    ColorSchema.Theme.Color.ON_PRIMARY_CONTAINER to scheme.onPrimaryContainer,
                    ColorSchema.Theme.Color.SECONDARY to scheme.secondary,
                    ColorSchema.Theme.Color.ON_SECONDARY to scheme.onSecondary,
                    ColorSchema.Theme.Color.SECONDARY_CONTAINER to scheme.secondaryContainer,
                    ColorSchema.Theme.Color.ON_SECONDARY_CONTAINER to scheme.onSecondaryContainer,
                    ColorSchema.Theme.Color.TERTIARY to scheme.tertiary,
                    ColorSchema.Theme.Color.ON_TERTIARY to scheme.onTertiary,
                    ColorSchema.Theme.Color.TERTIARY_CONTAINER to scheme.tertiaryContainer,
                    ColorSchema.Theme.Color.ON_TERTIARY_CONTAINER to scheme.onTertiaryContainer,
                    ColorSchema.Theme.Color.ERROR to scheme.error,
                    ColorSchema.Theme.Color.ON_ERROR to scheme.onError,
                    ColorSchema.Theme.Color.ERROR_CONTAINER to scheme.errorContainer,
                    ColorSchema.Theme.Color.ON_ERROR_CONTAINER to scheme.onErrorContainer,
                    ColorSchema.Theme.Color.BACKGROUND to scheme.background,
                    ColorSchema.Theme.Color.ON_BACKGROUND to scheme.onBackground,
                    ColorSchema.Theme.Color.SURFACE to scheme.surface,
                    ColorSchema.Theme.Color.ON_SURFACE to scheme.onSurface,
                    ColorSchema.Theme.Color.SURFACE_VARIANT to scheme.surfaceVariant,
                    ColorSchema.Theme.Color.ON_SURFACE_VARIANT to scheme.onSurfaceVariant,
                    ColorSchema.Theme.Color.OUTLINE to scheme.outline,
                    ColorSchema.Theme.Color.OUTLINE_VARIANT to scheme.outlineVariant,
                    ColorSchema.Theme.Color.SCRIM to scheme.scrim,
                    ColorSchema.Theme.Color.INVERSE_SURFACE to scheme.inverseSurface,
                    ColorSchema.Theme.Color.INVERSE_ON_SURFACE to scheme.inverseOnSurface,
                    ColorSchema.Theme.Color.INVERSE_PRIMARY to scheme.inversePrimary,
                    ColorSchema.Theme.Color.SURFACE_DIM to scheme.surfaceDim,
                    ColorSchema.Theme.Color.SURFACE_BRIGHT to scheme.surfaceBright,
                    ColorSchema.Theme.Color.SURFACE_CONTAINER_LOWEST to scheme.surfaceContainerLowest,
                    ColorSchema.Theme.Color.SURFACE_CONTAINER_LOW to scheme.surfaceContainerLow,
                    ColorSchema.Theme.Color.SURFACE_CONTAINER to scheme.surfaceContainer,
                    ColorSchema.Theme.Color.SURFACE_CONTAINER_HIGH to scheme.surfaceContainerHigh,
                    ColorSchema.Theme.Color.SURFACE_CONTAINER_HIGHEST to scheme.surfaceContainerHighest,
                    ColorSchema.Theme.Color.SURFACE_TINT to scheme.surfaceTint,
                    ColorSchema.Theme.Color.PRIMARY_FIXED to scheme.primaryFixed,
                    ColorSchema.Theme.Color.PRIMARY_FIXED_DIM to scheme.primaryFixedDim,
                    ColorSchema.Theme.Color.ON_PRIMARY_FIXED to scheme.onPrimaryFixed,
                    ColorSchema.Theme.Color.ON_PRIMARY_FIXED_VARIANT to scheme.onPrimaryFixedVariant,
                    ColorSchema.Theme.Color.SECONDARY_FIXED to scheme.secondaryFixed,
                    ColorSchema.Theme.Color.SECONDARY_FIXED_DIM to scheme.secondaryFixedDim,
                    ColorSchema.Theme.Color.ON_SECONDARY_FIXED to scheme.onSecondaryFixed,
                    ColorSchema.Theme.Color.ON_SECONDARY_FIXED_VARIANT to scheme.onSecondaryFixedVariant,
                    ColorSchema.Theme.Color.TERTIARY_FIXED to scheme.tertiaryFixed,
                    ColorSchema.Theme.Color.TERTIARY_FIXED_DIM to scheme.tertiaryFixedDim,
                    ColorSchema.Theme.Color.ON_TERTIARY_FIXED to scheme.onTertiaryFixed,
                    ColorSchema.Theme.Color.ON_TERTIARY_FIXED_VARIANT to scheme.onTertiaryFixedVariant
                ),
                resolved
            )
        }
    }

    @Test
    fun everyEasingIsTheComposeOne() = testCase {
        val easings = whenever { EasingType.entries.associateWith { it.toComposeEasing() } }

        then {
            assertEquals(
                mapOf(
                    EasingType.LINEAR to LinearEasing,
                    EasingType.EASE_IN to EaseIn,
                    EasingType.EASE_OUT to EaseOut,
                    EasingType.EASE_IN_OUT to EaseInOut,
                    EasingType.FAST_OUT_SLOW_IN to FastOutSlowInEasing,
                    EasingType.FAST_OUT_LINEAR_IN to FastOutLinearInEasing,
                    EasingType.LINEAR_OUT_SLOW_IN to LinearOutSlowInEasing
                ),
                easings
            )
        }
    }

    @Test
    fun everyWindowInsetIsTheComposeOne() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                mapOf(
                    WindowInsetsSchema.CaptionBar to WindowInsets.captionBar,
                    WindowInsetsSchema.DisplayCutout to WindowInsets.displayCutout,
                    WindowInsetsSchema.Ime to WindowInsets.ime,
                    WindowInsetsSchema.NavigationBar to WindowInsets.navigationBars,
                    WindowInsetsSchema.StatusBar to WindowInsets.statusBars,
                    WindowInsetsSchema.SystemBars to WindowInsets.systemBars,
                    WindowInsetsSchema.Waterfall to WindowInsets.waterfall
                ).let { insets -> insets.mapValues { "${it.value}" } to insets.keys.associateWith { "${it.toComposeWindowInsets()}" } }
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun themeAlphaIsAppliedAndClamped() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                val onSurface = MaterialTheme.colorScheme.onSurface

                listOf(
                    onSurface.copy(alpha = 0.38f),
                    onSurface.copy(alpha = 1f),
                    onSurface.copy(alpha = 0f),
                    onSurface
                ) to listOf(
                    ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, 0.38f).toComposeColor(),
                    ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, 3f).toComposeColor(),
                    ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, -1f).toComposeColor(),
                    ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE).toComposeColor()
                )
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun absentColorResolvesToUnspecifiedAndInvalidHexToo() = composeTestCase {
        val invalid = given { listOf("not a color", "#12", "#FFF", "12345", "#1234567", "#123456789", "FF12345678", "-1234567", "+1234567", "#12345G") }

        val (absent, unreadable, valid) = whenever {
            composing {
                Triple(
                    (null as ColorSchema?).toComposeColorOrUnspecified(),
                    invalid.map { ColorSchema.Hex(it).toComposeColor() },
                    listOf(ColorSchema.Hex("#12ab34"), ColorSchema.Hex("8012AB34"), ColorSchema.Rgba(0f, 0f, 0f, 0f)).map { it.toComposeColor() }
                )
            }
        }

        then {
            assertEquals(Color.Unspecified, absent)
            invalid.zip(unreadable).forEach { (hex, color) -> assertEquals(Color.Unspecified, color, hex) }
            assertEquals(listOf(Color(0xFF12AB34), Color(0x8012AB34), Color(0f, 0f, 0f, 0f)), valid)
        }
    }

    @Test
    fun noColorsSchemaKeepsTheBase() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                val base = ButtonDefaults.buttonColors()

                listOf(
                    base,
                    base
                ) to listOf(
                    (null as ButtonColorsSchema?).resolve(base),
                    ButtonColorsSchema().resolve(base)
                )
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun overridingOneColorChangesOnlyThatColor() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                val base = ButtonDefaults.outlinedButtonColors()

                base.copy(containerColor = redColor) to ButtonColorsSchema(containerColor = red).resolve(base)
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun filterChipIconColorPaintsBothIcons() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                val base = FilterChipDefaults.filterChipColors()

                base.copy(leadingIconColor = redColor, trailingIconColor = redColor) to FilterChipColorsSchema(iconColor = red).resolve(base)
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun navigationItemIndicatorColorIsTheSelectedIndicatorColor() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                val base = NavigationBarItemDefaults.colors()

                base.copy(selectedIndicatorColor = redColor) to NavigationBarItemColorsSchema(indicatorColor = red).resolve(base)
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun textFieldSelectionColorsKeepTheUntouchedHalf() = composeTestCase {
        val schema = given { TextFieldColorsSchema(focusedIndicatorColor = red, selectionColors = TextSelectionColorsSchema(handleColor = red)) }

        val (base, resolved) = whenever { composing { TextFieldDefaults.colors().let { it to schema.resolve(it) } } }

        then {
            assertEquals(redColor, resolved.focusedIndicatorColor)
            assertEquals(redColor, resolved.textSelectionColors.handleColor)
            assertEquals(base.textSelectionColors.backgroundColor, resolved.textSelectionColors.backgroundColor)
            assertEquals(base.unfocusedIndicatorColor, resolved.unfocusedIndicatorColor)
        }
    }

    @Test
    fun existingShapesResolveAsBefore() = composeTestCase {
        val (expected, resolved) = whenever { composing { RoundedCornerShape(8.dp, 4.dp, 16.dp, 0.dp) to ShapeSchema.RoundedCornerRectangle(RadiusSchema(8, 4, 0, 16)).toShape() } }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun cutAndPercentShapesResolve() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                listOf(
                    CutCornerShape(8.dp, 4.dp, 16.dp, 0.dp),
                    RoundedCornerShape(percent = 50),
                    CutCornerShape(topStartPercent = 25, topEndPercent = 25, bottomEndPercent = 0, bottomStartPercent = 0)
                ) to listOf(
                    ShapeSchema.CutCornerRectangle(RadiusSchema(8, 4, 0, 16)).toShape(),
                    ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(50, 50, 50, 50)).toShape(),
                    ShapeSchema.CutCornerPercentRectangle(CornerPercentSchema(25, 25, 0, 0)).toShape()
                )
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun outOfRangeShapeValuesAreClamped() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                listOf(
                    RoundedCornerShape(0.dp),
                    CutCornerShape(0.dp),
                    RoundedCornerShape(percent = 100),
                    RoundedCornerShape(percent = 0)
                ) to listOf(
                    ShapeSchema.RoundedCornerRectangle(RadiusSchema(-5, -1, -9, -2)).toShape(),
                    ShapeSchema.CutCornerRectangle(RadiusSchema(-5, -1, -9, -2)).toShape(),
                    ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(150, 200, 101, 999)).toShape(),
                    ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(-10, -1, -50, -3)).toShape()
                )
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun themeShapeFollowsMaterialThemeShapes() = composeTestCase {
        val (shapes, resolved) = whenever {
            composing { MaterialTheme.shapes to ShapeSchema.Theme.Shape.entries.associateWith { ShapeSchema.Theme(it).toComposeShape() } }
        }

        then {
            assertEquals<Map<ShapeSchema.Theme.Shape, Any>>(
                mapOf(
                    ShapeSchema.Theme.Shape.EXTRA_SMALL to shapes.extraSmall,
                    ShapeSchema.Theme.Shape.SMALL to shapes.small,
                    ShapeSchema.Theme.Shape.MEDIUM to shapes.medium,
                    ShapeSchema.Theme.Shape.LARGE to shapes.large,
                    ShapeSchema.Theme.Shape.LARGE_INCREASED to shapes.largeIncreased,
                    ShapeSchema.Theme.Shape.EXTRA_LARGE to shapes.extraLarge,
                    ShapeSchema.Theme.Shape.EXTRA_LARGE_INCREASED to shapes.extraLargeIncreased,
                    ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE to shapes.extraExtraLarge
                ),
                resolved
            )
        }
    }

    @Test
    fun nonComposableToShapeResolvesThemeTokensToTheMaterialDefaults() = testCase {
        val (themed, other) = whenever {
            ShapeSchema.Theme.Shape.entries.associateWith { ShapeSchema.Theme(it).toShape() } to
                ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(50, 50, 50, 50)).toShape()
        }

        then {
            assertEquals<Map<ShapeSchema.Theme.Shape, Any>>(
                mapOf(
                    ShapeSchema.Theme.Shape.EXTRA_SMALL to ShapeDefaults.ExtraSmall,
                    ShapeSchema.Theme.Shape.SMALL to ShapeDefaults.Small,
                    ShapeSchema.Theme.Shape.MEDIUM to ShapeDefaults.Medium,
                    ShapeSchema.Theme.Shape.LARGE to ShapeDefaults.Large,
                    ShapeSchema.Theme.Shape.LARGE_INCREASED to ShapeDefaults.LargeIncreased,
                    ShapeSchema.Theme.Shape.EXTRA_LARGE to ShapeDefaults.ExtraLarge,
                    ShapeSchema.Theme.Shape.EXTRA_LARGE_INCREASED to ShapeDefaults.ExtraLargeIncreased,
                    ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE to ShapeDefaults.ExtraExtraLarge
                ),
                themed
            )
            assertEquals<Any>(RoundedCornerShape(percent = 50), other)
        }
    }

    @Test
    fun borderStrokeResolvesWidthAndColor() = composeTestCase {
        val stroke = whenever { composing { BorderStrokeSchema(red, 3).toBorderStroke() } }

        then {
            assertEquals(3.dp, stroke.width)
            assertEquals(redColor, (stroke.brush as androidx.compose.ui.graphics.SolidColor).value)
        }
    }

    @Test
    fun borderStrokeThemeColorFollowsTheTheme() = composeTestCase {
        val (outline, stroke) = whenever {
            composing { MaterialTheme.colorScheme.outline to BorderStrokeSchema(ColorSchema.Theme(ColorSchema.Theme.Color.OUTLINE), 1).toBorderStroke() }
        }

        then { assertEquals(outline, (stroke.brush as androidx.compose.ui.graphics.SolidColor).value) }
    }

    @Test
    fun negativeBorderStrokeThicknessResolvesAsZero() = composeTestCase {
        val stroke = whenever { composing { BorderStrokeSchema(red, -5).toBorderStroke() } }

        then { assertEquals(0.dp, stroke.width) }
    }
}

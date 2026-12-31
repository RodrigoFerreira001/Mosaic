package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.client.test.PlatformUiTest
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
        val shapes = whenever {
            listOf(
                ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM),
                ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE),
                ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(50, 50, 50, 50))
            ).map { it.toShape() }
        }

        then { assertEquals<List<Any>>(listOf(ShapeDefaults.Medium, ShapeDefaults.ExtraExtraLarge, RoundedCornerShape(percent = 50)), shapes) }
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

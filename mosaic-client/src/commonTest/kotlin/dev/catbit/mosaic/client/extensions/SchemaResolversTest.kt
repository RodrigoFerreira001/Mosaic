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
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SchemaResolversTest : PlatformUiTest() {

    private fun inComposition(block: @Composable () -> Unit) = runComposeUiTest { setContent { block() } }

    private val red = ColorSchema.Hex("#FF0000")
    private val redColor = Color(0xFFFF0000)

    @Test
    fun themeRoleResolvesAgainstTheActiveColorScheme() = inComposition {
        val scheme = MaterialTheme.colorScheme

        assertEquals(scheme.primaryFixedDim, ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY_FIXED_DIM).toComposeColor())
        assertEquals(scheme.onTertiaryFixedVariant, ColorSchema.Theme(ColorSchema.Theme.Color.ON_TERTIARY_FIXED_VARIANT).toComposeColor())
        assertEquals(scheme.surfaceTint, ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_TINT).toComposeColor())
    }

    @Test
    fun themeAlphaIsAppliedAndClamped() = inComposition {
        val onSurface = MaterialTheme.colorScheme.onSurface

        assertEquals(onSurface.copy(alpha = 0.38f), ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, 0.38f).toComposeColor())
        assertEquals(onSurface.copy(alpha = 1f), ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, 3f).toComposeColor())
        assertEquals(onSurface.copy(alpha = 0f), ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, -1f).toComposeColor())
        assertEquals(onSurface, ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE).toComposeColor())
    }

    @Test
    fun absentColorResolvesToUnspecifiedAndInvalidHexToo() = inComposition {
        assertEquals(Color.Unspecified, (null as ColorSchema?).toComposeColorOrUnspecified())
        assertEquals(Color.Unspecified, ColorSchema.Hex("not a color").toComposeColor())
        listOf("#12", "#FFF", "12345", "#1234567", "#123456789", "FF12345678", "-1234567", "+1234567", "#12345G").forEach {
            assertEquals(Color.Unspecified, ColorSchema.Hex(it).toComposeColor(), it)
        }
        assertEquals(Color(0xFF12AB34), ColorSchema.Hex("#12ab34").toComposeColor())
        assertEquals(Color(0x8012AB34), ColorSchema.Hex("8012AB34").toComposeColor())
        assertEquals(Color(0f, 0f, 0f, 0f), ColorSchema.Rgba(0f, 0f, 0f, 0f).toComposeColor())
    }

    @Test
    fun noColorsSchemaKeepsTheBase() = inComposition {
        val base = ButtonDefaults.buttonColors()

        assertEquals(base, (null as ButtonColorsSchema?).resolve(base))
        assertEquals(base, ButtonColorsSchema().resolve(base))
    }

    @Test
    fun overridingOneColorChangesOnlyThatColor() = inComposition {
        val base = ButtonDefaults.outlinedButtonColors()

        assertEquals(
            base.copy(containerColor = redColor),
            ButtonColorsSchema(containerColor = red).resolve(base)
        )
    }

    @Test
    fun filterChipIconColorPaintsBothIcons() = inComposition {
        val base = FilterChipDefaults.filterChipColors()

        assertEquals(
            base.copy(leadingIconColor = redColor, trailingIconColor = redColor),
            FilterChipColorsSchema(iconColor = red).resolve(base)
        )
    }

    @Test
    fun navigationItemIndicatorColorIsTheSelectedIndicatorColor() = inComposition {
        val base = NavigationBarItemDefaults.colors()

        assertEquals(
            base.copy(selectedIndicatorColor = redColor),
            NavigationBarItemColorsSchema(indicatorColor = red).resolve(base)
        )
    }

    @Test
    fun textFieldSelectionColorsKeepTheUntouchedHalf() = inComposition {
        val base = TextFieldDefaults.colors()

        val resolved = TextFieldColorsSchema(
            focusedIndicatorColor = red,
            selectionColors = TextSelectionColorsSchema(handleColor = red)
        ).resolve(base)

        assertEquals(redColor, resolved.focusedIndicatorColor)
        assertEquals(redColor, resolved.textSelectionColors.handleColor)
        assertEquals(base.textSelectionColors.backgroundColor, resolved.textSelectionColors.backgroundColor)
        assertEquals(base.unfocusedIndicatorColor, resolved.unfocusedIndicatorColor)
    }

    @Test
    fun existingShapesResolveAsBefore() = inComposition {
        assertEquals(RoundedCornerShape(8.dp, 4.dp, 16.dp, 0.dp), ShapeSchema.RoundedCornerRectangle(RadiusSchema(8, 4, 0, 16)).toShape())
    }

    @Test
    fun cutAndPercentShapesResolve() = inComposition {
        assertEquals(CutCornerShape(8.dp, 4.dp, 16.dp, 0.dp), ShapeSchema.CutCornerRectangle(RadiusSchema(8, 4, 0, 16)).toShape())
        assertEquals(
            RoundedCornerShape(percent = 50),
            ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(50, 50, 50, 50)).toShape()
        )
        assertEquals(
            CutCornerShape(topStartPercent = 25, topEndPercent = 25, bottomEndPercent = 0, bottomStartPercent = 0),
            ShapeSchema.CutCornerPercentRectangle(CornerPercentSchema(25, 25, 0, 0)).toShape()
        )
    }

    @Test
    fun outOfRangeShapeValuesAreClamped() = inComposition {
        assertEquals(RoundedCornerShape(0.dp), ShapeSchema.RoundedCornerRectangle(RadiusSchema(-5, -1, -9, -2)).toShape())
        assertEquals(CutCornerShape(0.dp), ShapeSchema.CutCornerRectangle(RadiusSchema(-5, -1, -9, -2)).toShape())
        assertEquals(RoundedCornerShape(percent = 100), ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(150, 200, 101, 999)).toShape())
        assertEquals(RoundedCornerShape(percent = 0), ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(-10, -1, -50, -3)).toShape())
    }

    @Test
    fun themeShapeFollowsMaterialThemeShapes() = inComposition {
        val shapes = MaterialTheme.shapes
        val expected = mapOf(
            ShapeSchema.Theme.Shape.EXTRA_SMALL to shapes.extraSmall,
            ShapeSchema.Theme.Shape.SMALL to shapes.small,
            ShapeSchema.Theme.Shape.MEDIUM to shapes.medium,
            ShapeSchema.Theme.Shape.LARGE to shapes.large,
            ShapeSchema.Theme.Shape.LARGE_INCREASED to shapes.largeIncreased,
            ShapeSchema.Theme.Shape.EXTRA_LARGE to shapes.extraLarge,
            ShapeSchema.Theme.Shape.EXTRA_LARGE_INCREASED to shapes.extraLargeIncreased,
            ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE to shapes.extraExtraLarge
        )

        expected.forEach { (token, shape) -> assertEquals(shape, ShapeSchema.Theme(token).toComposeShape(), token.name) }
        assertEquals(ShapeSchema.Theme.Shape.entries.toSet(), expected.keys)
    }

    @Test
    fun nonComposableToShapeResolvesThemeTokensToTheMaterialDefaults() {
        assertEquals(ShapeDefaults.Medium, ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM).toShape())
        assertEquals(ShapeDefaults.ExtraExtraLarge, ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE).toShape())
        assertEquals(RoundedCornerShape(percent = 50), ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(50, 50, 50, 50)).toShape())
    }

    @Test
    fun borderStrokeResolvesWidthAndColor() = inComposition {
        val stroke = BorderStrokeSchema(red, 3).toBorderStroke()

        assertEquals(3.dp, stroke.width)
        assertEquals(redColor, (stroke.brush as androidx.compose.ui.graphics.SolidColor).value)
    }

    @Test
    fun borderStrokeThemeColorFollowsTheTheme() = inComposition {
        val stroke = BorderStrokeSchema(ColorSchema.Theme(ColorSchema.Theme.Color.OUTLINE), 1).toBorderStroke()

        assertEquals(MaterialTheme.colorScheme.outline, (stroke.brush as androidx.compose.ui.graphics.SolidColor).value)
    }

    @Test
    fun negativeBorderStrokeThicknessResolvesAsZero() = inComposition {
        assertEquals(0.dp, BorderStrokeSchema(red, -5).toBorderStroke().width)
    }
}

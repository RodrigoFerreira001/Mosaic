package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.AspectRatioSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ClipSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CornerPercentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema.Behavior.Horizontal
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema.Behavior.Horizontal.Flex
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema.Behavior.Vertical
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.server.builder.color.color
import kotlin.test.Test
import kotlin.test.assertEquals

class StyleSchemaBuilderScopeTest {

    private fun style(block: StyleSchemaBuilderScope.() -> Unit) = StyleSchemaBuilderScope().apply(block).buildStyle()

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    @Test
    fun anUntouchedStyleWrapsBothSidesAndSetsNothingElse() {
        assertEquals(StyleSchema(size = SizeSchema(width = Horizontal.Wrap, height = Vertical.Wrap)), style { })
    }

    @Test
    fun everySetterReachesItsOwnField() {
        val radius = RadiusSchema(topStart = 1, topEnd = 2, bottomStart = 3, bottomEnd = 4)
        assertEquals(
            StyleSchema(
                size = SizeSchema(width = Horizontal.Fixed(100), height = Vertical.Fixed(50)),
                margin = MarginSchema(top = 1, end = 2, bottom = 3, start = 4),
                padding = PaddingSchema(top = 5, end = 6, bottom = 7, start = 8),
                background = BackgroundSchema.SolidColor(color = red, alpha = 0.5f),
                border = BorderSchema(color = blue, thickness = 2, radius = radius),
                clip = ClipSchema(shape = ShapeSchema.Circle),
                windowInsets = WindowInsetsSchema.Ime,
                align = AlignmentSchema.TwoDimensional.BottomEnd,
                matchParentSize = false,
                alpha = 0.3f,
                rotate = 45f,
                scale = ScaleSchema(x = 2f, y = 3f),
                translate = TranslateSchema(x = 9, y = 10),
                shadow = ShadowSchema(elevation = ElevationSchema.Dp(6), shape = ShapeSchema.Rectangle, clip = true, ambientColor = red, spotColor = blue),
                aspectRatio = AspectRatioSchema(ratio = 1.5f, matchHeightConstraintsFirst = true),
                zIndex = 2f,
                blur = BlurSchema(radius = BlurRadiusSchema.Uniform(radius = 7, radiusY = null), edgeTreatment = null)
            ),
            style {
                size(width = fixedHorizontally(100), height = fixedVertically(50))
                margin(top = 1, end = 2, bottom = 3, start = 4)
                padding(top = 5, end = 6, bottom = 7, start = 8)
                background(color = red, alpha = 0.5f)
                border(color = blue, thickness = 2, radius = radius)
                clip(circleShape())
                windowInsets(windowInsetsIme())
                align(AlignmentSchema.TwoDimensional.BottomEnd)
                matchParentSize(false)
                alpha(0.3f)
                rotate(45f)
                scale(x = 2f, y = 3f)
                translate(x = 9, y = 10)
                shadow(elevation = elevation(6), shape = rectangleShape(), clip = true, ambientColor = red, spotColor = blue)
                aspectRatio(ratio = 1.5f, matchHeightConstraintsFirst = true)
                zIndex(2f)
                blur(7)
            }
        )
    }

    @Test
    fun theSetterDefaultsFillTheWidthAndLeaveTheOptionalPartsOut() {
        val built = style {
            size()
            background(color = red)
            border(color = blue, thickness = 1)
            scale(x = 2f)
            translate()
            shadow(elevation = elevation(1))
            aspectRatio(ratio = 2f)
        }

        assertEquals(SizeSchema(width = Horizontal.Fill(null), height = Vertical.Wrap), built.size)
        assertEquals(BackgroundSchema.SolidColor(color = red, alpha = 1f), built.background)
        assertEquals(BorderSchema(color = blue, thickness = 1, radius = null), built.border)
        assertEquals(ScaleSchema(x = 2f, y = null), built.scale)
        assertEquals(TranslateSchema(x = 0, y = 0), built.translate)
        assertEquals(ShadowSchema(elevation = ElevationSchema.Dp(1), shape = null, clip = null, ambientColor = null, spotColor = null), built.shadow)
        assertEquals(AspectRatioSchema(ratio = 2f, matchHeightConstraintsFirst = null), built.aspectRatio)
    }

    @Test
    fun theMarginAndPaddingShorthandsSpreadTheirValues() {
        assertEquals(MarginSchema(top = 2, end = 1, bottom = 2, start = 1), style { margin(horizontal = 1, vertical = 2) }.margin)
        assertEquals(MarginSchema(top = 3, end = 1, bottom = 4, start = 1), style { margin(horizontal = 1, top = 3, bottom = 4) }.margin)
        assertEquals(PaddingSchema(top = 2, end = 1, bottom = 2, start = 1), style { padding(horizontal = 1, vertical = 2) }.padding)
        assertEquals(PaddingSchema(top = 3, end = 1, bottom = 4, start = 1), style { padding(horizontal = 1, top = 3, bottom = 4) }.padding)
        assertEquals(MarginSchema(top = 0, end = 0, bottom = 0, start = 5), style { margin(start = 5) }.margin)
        assertEquals(PaddingSchema(top = 0, end = 6, bottom = 0, start = 0), style { padding(end = 6) }.padding)
    }

    @Test
    fun eachMarginAndPaddingShorthandLeavesTheSidesItDoesNotNameAtZero() {
        listOf(
            style { margin(end = 2) }.margin to MarginSchema(top = 0, end = 2, bottom = 0, start = 0),
            style { margin(vertical = 2) }.margin to MarginSchema(top = 2, end = 0, bottom = 2, start = 0),
            style { margin(horizontal = 1) }.margin to MarginSchema(top = 0, end = 1, bottom = 0, start = 1),
            style { margin(horizontal = 1, bottom = 4) }.margin to MarginSchema(top = 0, end = 1, bottom = 4, start = 1),
            style { margin(horizontal = 1, top = 3) }.margin to MarginSchema(top = 3, end = 1, bottom = 0, start = 1),
            style { margin(top = 3, bottom = 4) }.margin to MarginSchema(top = 3, end = 0, bottom = 4, start = 0)
        ).forEach { (built, expected) -> assertEquals(expected, built) }
        listOf(
            style { padding(start = 5) }.padding to PaddingSchema(top = 0, end = 0, bottom = 0, start = 5),
            style { padding(vertical = 2) }.padding to PaddingSchema(top = 2, end = 0, bottom = 2, start = 0),
            style { padding(horizontal = 1) }.padding to PaddingSchema(top = 0, end = 1, bottom = 0, start = 1),
            style { padding(horizontal = 1, bottom = 4) }.padding to PaddingSchema(top = 0, end = 1, bottom = 4, start = 1),
            style { padding(horizontal = 1, top = 3) }.padding to PaddingSchema(top = 3, end = 1, bottom = 0, start = 1),
            style { padding(top = 3, bottom = 4) }.padding to PaddingSchema(top = 3, end = 0, bottom = 4, start = 0)
        ).forEach { (built, expected) -> assertEquals(expected, built) }
    }

    @Test
    fun aBlurRadiusSchemaWithoutEdgeTreatmentLeavesItOut() {
        assertEquals(BlurSchema(radius = BlurRadiusSchema.Uniform(radius = 3, radiusY = 4), edgeTreatment = null), style { blur(radius = uniformBlur(3, 4)) }.blur)
    }

    @Test
    fun aBackgroundSchemaIsKeptAsGiven() {
        val gradient = BackgroundSchema.SolidColor(color = blue, alpha = 0.2f)
        assertEquals(gradient, style { background(gradient) }.background)
    }

    @Test
    fun everySizeBehaviorHelperBuildsItsBehavior() {
        with(StyleSchemaBuilderScope()) {
            listOf(
                fillHorizontally() to Horizontal.Fill(null),
                fillHorizontally(max = 300) to Horizontal.Fill(300),
                wrapHorizontally() to Horizontal.Wrap,
                fixedHorizontally(10) to Horizontal.Fixed(10),
                weightHorizontally(0.5f) to Horizontal.Weight(0.5f),
                spanHorizontally(2) to Horizontal.Span(2),
                fillVertically() to Vertical.Fill(null),
                fillVertically(max = 400) to Vertical.Fill(400),
                wrapVertically() to Vertical.Wrap,
                fixedVertically(20) to Vertical.Fixed(20),
                weightVertically(0.25f) to Vertical.Weight(0.25f),
                spanVertically(3) to Vertical.Span(3),
                fillRowHeight() to Vertical.FillRow(1f),
                fillRowHeight(0.5f) to Vertical.FillRow(0.5f)
            ).forEach { (built, expected) -> assertEquals(expected, built) }
        }
    }

    @Test
    fun flexHorizontallyCarriesEveryPartAndLeavesThemOutByDefault() {
        with(StyleSchemaBuilderScope()) {
            assertEquals(
                Flex(grow = 1f, shrink = 0f, basis = Flex.FlexBasis.Fixed(40), alignSelf = Flex.FlexAlignSelf.Center, order = 2),
                flexHorizontally(grow = 1f, shrink = 0f, basis = flexBasisFixed(40), alignSelf = flexAlignSelfCenter(), order = 2)
            )
            assertEquals(Flex(grow = null, shrink = null, basis = null, alignSelf = null, order = null), flexHorizontally())
            listOf(
                flexBasisAuto() to Flex.FlexBasis.Auto,
                flexBasisFixed(8) to Flex.FlexBasis.Fixed(8),
                flexBasisFraction(0.3f) to Flex.FlexBasis.Fraction(0.3f),
                flexAlignSelfAuto() to Flex.FlexAlignSelf.Auto,
                flexAlignSelfStart() to Flex.FlexAlignSelf.Start,
                flexAlignSelfCenter() to Flex.FlexAlignSelf.Center,
                flexAlignSelfEnd() to Flex.FlexAlignSelf.End,
                flexAlignSelfStretch() to Flex.FlexAlignSelf.Stretch,
                flexAlignSelfBaseline() to Flex.FlexAlignSelf.Baseline
            ).forEach { (built, expected) -> assertEquals<Any>(expected, built) }
        }
    }

    @Test
    fun everyShapeHelperBuildsItsShape() {
        with(StyleSchemaBuilderScope()) {
            val corners = RadiusSchema(topStart = 1, topEnd = 2, bottomStart = 3, bottomEnd = 4)
            val same = RadiusSchema(topStart = 5, topEnd = 5, bottomStart = 5, bottomEnd = 5)
            val percents = CornerPercentSchema(topStart = 10, topEnd = 20, bottomStart = 30, bottomEnd = 40)
            val samePercent = CornerPercentSchema(topStart = 50, topEnd = 50, bottomStart = 50, bottomEnd = 50)
            listOf(
                radius(topStart = 1, topEnd = 2, bottomStart = 3, bottomEnd = 4) to corners,
                radius() to RadiusSchema(topStart = 0, topEnd = 0, bottomStart = 0, bottomEnd = 0),
                circleShape() to ShapeSchema.Circle,
                rectangleShape() to ShapeSchema.Rectangle,
                roundedCornerShape(corners) to ShapeSchema.RoundedCornerRectangle(corners),
                roundedCornerShape(topStart = 1, topEnd = 2, bottomStart = 3, bottomEnd = 4) to ShapeSchema.RoundedCornerRectangle(corners),
                roundedCornerShape(5) to ShapeSchema.RoundedCornerRectangle(same),
                cutCornerShape(corners) to ShapeSchema.CutCornerRectangle(corners),
                cutCornerShape(topStart = 1, topEnd = 2, bottomStart = 3, bottomEnd = 4) to ShapeSchema.CutCornerRectangle(corners),
                cutCornerShape(5) to ShapeSchema.CutCornerRectangle(same),
                cornerPercent(topStart = 10, topEnd = 20, bottomStart = 30, bottomEnd = 40) to percents,
                cornerPercent() to CornerPercentSchema(topStart = 0, topEnd = 0, bottomStart = 0, bottomEnd = 0),
                cornerPercent(50) to samePercent,
                roundedCornerPercentShape(percents) to ShapeSchema.RoundedCornerPercentRectangle(percents),
                roundedCornerPercentShape(topStart = 10, topEnd = 20, bottomStart = 30, bottomEnd = 40) to ShapeSchema.RoundedCornerPercentRectangle(percents),
                roundedCornerPercentShape(50) to ShapeSchema.RoundedCornerPercentRectangle(samePercent),
                cutCornerPercentShape(percents) to ShapeSchema.CutCornerPercentRectangle(percents),
                cutCornerPercentShape(topStart = 10, topEnd = 20, bottomStart = 30, bottomEnd = 40) to ShapeSchema.CutCornerPercentRectangle(percents),
                cutCornerPercentShape(50) to ShapeSchema.CutCornerPercentRectangle(samePercent),
                themeShape(themeShapeMedium()) to ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM)
            ).forEach { (built, expected) -> assertEquals<Any>(expected, built) }
        }
    }

    @Test
    fun everyThemeShapeAndWindowInsetsHelperReturnsItsValue() {
        with(StyleSchemaBuilderScope()) {
            assertEquals(
                ShapeSchema.Theme.Shape.entries.toList(),
                listOf(
                    themeShapeExtraSmall(), themeShapeSmall(), themeShapeMedium(), themeShapeLarge(), themeShapeLargeIncreased(),
                    themeShapeExtraLarge(), themeShapeExtraLargeIncreased(), themeShapeExtraExtraLarge()
                )
            )
            assertEquals(
                listOf(
                    WindowInsetsSchema.SystemBars, WindowInsetsSchema.CaptionBar, WindowInsetsSchema.StatusBar, WindowInsetsSchema.NavigationBar,
                    WindowInsetsSchema.Ime, WindowInsetsSchema.DisplayCutout, WindowInsetsSchema.Waterfall
                ),
                listOf(
                    windowInsetsSystemBars(), windowInsetsCaptionBar(), windowInsetsStatusBar(), windowInsetsNavigationBar(),
                    windowInsetsIme(), windowInsetsDisplayCutout(), windowInsetsWaterfall()
                )
            )
        }
    }
}

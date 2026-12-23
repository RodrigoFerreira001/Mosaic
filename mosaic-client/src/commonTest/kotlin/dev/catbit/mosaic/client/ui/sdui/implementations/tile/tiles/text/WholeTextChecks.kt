package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text

import androidx.compose.material3.Typography
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.text.AutoSizeSchema
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.text.TextOverflowSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The whole-text fields `SimpleText` and `RichText` share, all left out by default. */
data class WholeText(
    val color: ColorSchema? = null,
    val typography: TypographySchema? = null,
    val autoSize: AutoSizeSchema? = null,
    val fontSize: Float? = null,
    val fontStyle: FontStyleSchema? = null,
    val fontWeight: FontWeightSchema? = null,
    val fontFamily: FontFamilySchema? = null,
    val letterSpacing: Float? = null,
    val textDecoration: TextDecorationSchema? = null,
    val textAlign: TextAlignSchema? = null,
    val lineHeight: Float? = null,
    val overflow: TextOverflowSchema? = null,
    val softWrap: Boolean? = null,
    val maxLines: Int? = null,
    val minLines: Int? = null
)

/** What `SimpleText` and `RichText` both promise about their [WholeText] fields, checked for the tile [make] builds. */
@OptIn(ExperimentalTestApi::class)
class WholeTextChecks(private val make: (text: String, fields: WholeText, style: StyleSchema) -> TileSchema) {

    private suspend fun TileScreen.layout(fields: WholeText, text: String = "Text", style: StyleSchema = wrapStyle): TextLayoutResult {
        show(make(text, fields, style))
        return textLayout()
    }

    private suspend fun TileScreen.style(fields: WholeText) = layout(fields).layoutInput.style

    fun eachFieldSetsItsOwnProperty() = tileScreenTest {
        assertEquals(redColor, style(WholeText(color = ColorSchema.Hex("#FF0000"))).color)
        assertEquals(31.sp, style(WholeText(fontSize = 31f)).fontSize)
        assertEquals(3.sp, style(WholeText(letterSpacing = 3f)).letterSpacing)
        assertEquals(40.sp, style(WholeText(lineHeight = 40f)).lineHeight)
        assertEquals(
            listOf(FontStyle.Normal, FontStyle.Italic),
            listOf(FontStyleSchema.NORMAL, FontStyleSchema.ITALIC).map { style(WholeText(fontStyle = it)).fontStyle }
        )
        assertEquals(
            (100..900 step 100).toList(),
            FontWeightSchema.entries.map { style(WholeText(fontWeight = it)).fontWeight?.weight }
        )
        assertEquals(
            mapOf(
                FontFamilySchema.DEFAULT to FontFamily.Default,
                FontFamilySchema.SERIF to FontFamily.Serif,
                FontFamilySchema.SANS_SERIF to FontFamily.SansSerif,
                FontFamilySchema.MONOSPACE to FontFamily.Monospace,
                FontFamilySchema.CURSIVE to FontFamily.Cursive
            ),
            FontFamilySchema.entries.associateWith { style(WholeText(fontFamily = it)).fontFamily }
        )
        assertEquals(
            mapOf(
                TextDecorationSchema.NONE to TextDecoration.None,
                TextDecorationSchema.UNDERLINE to TextDecoration.Underline,
                TextDecorationSchema.LINE_THROUGH to TextDecoration.LineThrough
            ),
            TextDecorationSchema.entries.associateWith { style(WholeText(textDecoration = it)).textDecoration }
        )
        assertEquals(
            mapOf(
                TextAlignSchema.LEFT to TextAlign.Left,
                TextAlignSchema.RIGHT to TextAlign.Right,
                TextAlignSchema.CENTER to TextAlign.Center,
                TextAlignSchema.JUSTIFY to TextAlign.Justify,
                TextAlignSchema.START to TextAlign.Start,
                TextAlignSchema.END to TextAlign.End
            ),
            TextAlignSchema.entries.associateWith { style(WholeText(textAlign = it)).textAlign }
        )
    }

    fun typographyIsTheBaseTheOtherFieldsOverride() = tileScreenTest {
        val theme = Typography()
        val sizes = TypographySchema.entries.map { style(WholeText(typography = it)).let { style -> style.fontSize to style.lineHeight } }

        assertEquals(
            with(theme) {
                listOf(
                    displayLarge, displayMedium, displaySmall, headlineLarge, headlineMedium, headlineSmall, titleLarge, titleMedium,
                    titleSmall, bodyLarge, bodyMedium, bodySmall, labelLarge, labelMedium, labelSmall
                )
            }.map { it.fontSize to it.lineHeight },
            sizes
        )

        val overridden = style(WholeText(typography = TypographySchema.DISPLAY_SMALL, fontSize = 11f))
        assertEquals(11.sp, overridden.fontSize)
        assertEquals(theme.displaySmall.lineHeight, overridden.lineHeight)
    }

    fun withoutFieldsItKeepsTheStyleAroundIt() = tileScreenTest {
        val plain = layout(WholeText())

        assertEquals(style(WholeText(typography = TypographySchema.BODY_LARGE)), plain.layoutInput.style)
        assertEquals(TextOverflow.Clip, plain.layoutInput.overflow)
        assertEquals(true, plain.layoutInput.softWrap)
        assertEquals(Int.MAX_VALUE, plain.layoutInput.maxLines)
        assertEquals(1, plain.lineCount)
    }

    fun autoSizePicksTheLargestSizeThatFits() = tileScreenTest {
        val autoSize = AutoSizeSchema.StepBased(minFontSize = 8f, maxFontSize = 40f, stepSize = 1f)
        suspend fun drawn(text: String, fields: WholeText, width: Int, height: Int) =
            looks(make(text, fields.copy(color = ColorSchema.Hex("#FF0000")), fixedStyle(width, height)))
        suspend fun fitsLike(fontSize: Float, text: String, width: Int, height: Int) =
            drawn(text, WholeText(autoSize = autoSize), width, height).sameAs(drawn(text, WholeText(fontSize = fontSize), width, height))

        assertTrue(fitsLike(40f, "A", 300, 200), "there is room for the largest size")
        assertTrue(fitsLike(8f, "A long text that never fits here", 30, 10), "nothing fits, so the smallest size")
        assertFalse(fitsLike(40f, "Some text", 80, 50), "the largest size does not fit")
        assertFalse(fitsLike(8f, "Some text", 80, 50), "there is room for more than the smallest")
    }

    fun softWrapMaxLinesAndMinLinesDecideTheLines() = tileScreenTest {
        val long = "one two three four five six seven"
        suspend fun lines(fields: WholeText, text: String = long): Int {
            show(make(text, fields.copy(lineHeight = 20f), fixedStyle(width = 80)))
            return (node().fetchSemanticsNode().size.height / 20f).roundToInt()
        }

        assertTrue(lines(WholeText()) > 2)
        assertEquals(1, lines(WholeText(softWrap = false)))
        assertEquals(lines(WholeText()), lines(WholeText(softWrap = true)))
        assertEquals(2, lines(WholeText(maxLines = 2)))
        assertEquals(1, lines(WholeText(), "a"))
        assertEquals(3, lines(WholeText(minLines = 3), "a"))
    }

    fun overflowDecidesWhatHappensToTheTextThatDoesNotFit() = tileScreenTest {
        val long = "one two three four five six seven"
        suspend fun cut(overflow: TextOverflowSchema) = layout(WholeText(overflow = overflow, maxLines = 1), long, fixedStyle(width = 80))

        assertEquals(TextOverflow.Clip, cut(TextOverflowSchema.CLIP).layoutInput.overflow)
        assertEquals(false, cut(TextOverflowSchema.CLIP).isLineEllipsized(0))
        assertEquals(true, cut(TextOverflowSchema.ELLIPSIS).isLineEllipsized(0))
        assertEquals(TextOverflow.Visible, cut(TextOverflowSchema.VISIBLE).layoutInput.overflow)
    }
}

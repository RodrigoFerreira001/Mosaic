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
        case("the plain values") {
            val style = whenever { style(WholeText(color = ColorSchema.Hex("#FF0000"), fontSize = 31f, letterSpacing = 3f, lineHeight = 40f)) }

            then {
                assertEquals(redColor, style.color)
                assertEquals(31.sp, style.fontSize)
                assertEquals(3.sp, style.letterSpacing)
                assertEquals(40.sp, style.lineHeight)
            }
        }

        case("the font styles") {
            val styles = whenever { listOf(FontStyleSchema.NORMAL, FontStyleSchema.ITALIC).map { style(WholeText(fontStyle = it)).fontStyle } }

            then { assertEquals(listOf<FontStyle?>(FontStyle.Normal, FontStyle.Italic), styles) }
        }

        case("the weights") {
            val weights = whenever { FontWeightSchema.entries.map { style(WholeText(fontWeight = it)).fontWeight?.weight } }

            then { assertEquals<List<Int?>>((100..900 step 100).toList(), weights) }
        }

        case("the families") {
            val families = whenever { FontFamilySchema.entries.associateWith { style(WholeText(fontFamily = it)).fontFamily } }

            then {
                assertEquals<Map<FontFamilySchema, FontFamily?>>(
                    mapOf(
                        FontFamilySchema.DEFAULT to FontFamily.Default,
                        FontFamilySchema.SERIF to FontFamily.Serif,
                        FontFamilySchema.SANS_SERIF to FontFamily.SansSerif,
                        FontFamilySchema.MONOSPACE to FontFamily.Monospace,
                        FontFamilySchema.CURSIVE to FontFamily.Cursive
                    ),
                    families
                )
            }
        }

        case("the decorations") {
            val decorations = whenever { TextDecorationSchema.entries.associateWith { style(WholeText(textDecoration = it)).textDecoration } }

            then {
                assertEquals<Map<TextDecorationSchema, TextDecoration?>>(
                    mapOf(
                        TextDecorationSchema.NONE to TextDecoration.None,
                        TextDecorationSchema.UNDERLINE to TextDecoration.Underline,
                        TextDecorationSchema.LINE_THROUGH to TextDecoration.LineThrough
                    ),
                    decorations
                )
            }
        }

        case("the alignments") {
            val alignments = whenever { TextAlignSchema.entries.associateWith { style(WholeText(textAlign = it)).textAlign } }

            then {
                assertEquals(
                    mapOf(
                        TextAlignSchema.LEFT to TextAlign.Left,
                        TextAlignSchema.RIGHT to TextAlign.Right,
                        TextAlignSchema.CENTER to TextAlign.Center,
                        TextAlignSchema.JUSTIFY to TextAlign.Justify,
                        TextAlignSchema.START to TextAlign.Start,
                        TextAlignSchema.END to TextAlign.End
                    ),
                    alignments
                )
            }
        }
    }

    fun typographyIsTheBaseTheOtherFieldsOverride() = tileScreenTest {
        val theme = given { Typography() }

        case("each typography") {
            val sizes = whenever { TypographySchema.entries.map { style(WholeText(typography = it)).let { style -> style.fontSize to style.lineHeight } } }

            then {
                assertEquals(
                    with(theme) {
                        listOf(
                            displayLarge, displayMedium, displaySmall, headlineLarge, headlineMedium, headlineSmall, titleLarge, titleMedium,
                            titleSmall, bodyLarge, bodyMedium, bodySmall, labelLarge, labelMedium, labelSmall
                        )
                    }.map { it.fontSize to it.lineHeight },
                    sizes
                )
            }
        }

        case("a size on top of it") {
            val overridden = whenever { style(WholeText(typography = TypographySchema.DISPLAY_SMALL, fontSize = 11f)) }

            then { assertEquals(11.sp to theme.displaySmall.lineHeight, overridden.fontSize to overridden.lineHeight) }
        }
    }

    fun withoutFieldsItKeepsTheStyleAroundIt() = tileScreenTest {
        val plain = whenever { layout(WholeText()) }

        then {
            assertEquals(TextOverflow.Clip, plain.layoutInput.overflow)
            assertEquals(true, plain.layoutInput.softWrap)
            assertEquals(Int.MAX_VALUE, plain.layoutInput.maxLines)
            assertEquals(1, plain.lineCount)
            assertEquals(style(WholeText(typography = TypographySchema.BODY_LARGE)), plain.layoutInput.style)
        }
    }

    fun autoSizePicksTheLargestSizeThatFits() = tileScreenTest {
        class Fit(val name: String, val text: String, val width: Int, val height: Int, val asLargest: Boolean, val asSmallest: Boolean) {
            override fun toString() = name
        }

        val autoSize = given { AutoSizeSchema.StepBased(minFontSize = 8f, maxFontSize = 40f, stepSize = 1f) }

        val table = given {
            listOf(
                Fit("there is room for the largest size", "A", 300, 200, asLargest = true, asSmallest = false),
                Fit("nothing fits, so the smallest size", "A long text that never fits here", 30, 10, asLargest = false, asSmallest = true),
                Fit("a size in between", "Some text", 80, 50, asLargest = false, asSmallest = false)
            )
        }

        forEachCase(table) { fit ->
            val (auto, largest, smallest) = whenever {
                listOf(WholeText(autoSize = autoSize), WholeText(fontSize = 40f), WholeText(fontSize = 8f)).map {
                    looks(make(fit.text, it.copy(color = ColorSchema.Hex("#FF0000")), fixedStyle(fit.width, fit.height)))
                }
            }

            then { assertEquals(fit.asLargest to fit.asSmallest, auto.sameAs(largest) to auto.sameAs(smallest)) }
        }
    }

    fun softWrapMaxLinesAndMinLinesDecideTheLines() = tileScreenTest {
        val long = given { "one two three four five six seven" }

        suspend fun TileScreen.lines(fields: WholeText, text: String): Int {
            show(make(text, fields.copy(lineHeight = 20f), fixedStyle(width = 80)))
            return (node().fetchSemanticsNode().size.height / 20f).roundToInt()
        }

        val default = given { lines(WholeText(), long).also { assertTrue(it > 2) } }

        val table = given {
            mapOf(
                (WholeText(softWrap = false) to long) to 1,
                (WholeText(softWrap = true) to long) to default,
                (WholeText(maxLines = 2) to long) to 2,
                (WholeText() to "a") to 1,
                (WholeText(minLines = 3) to "a") to 3
            )
        }

        forEachCase(table) { (row, expected) ->
            val lines = whenever { lines(row.first, row.second) }

            then { assertEquals(expected, lines) }
        }
    }

    fun overflowDecidesWhatHappensToTheTextThatDoesNotFit() = tileScreenTest {
        val (clip, ellipsis, visible) = whenever {
            listOf(TextOverflowSchema.CLIP, TextOverflowSchema.ELLIPSIS, TextOverflowSchema.VISIBLE).map {
                layout(WholeText(overflow = it, maxLines = 1), "one two three four five six seven", fixedStyle(width = 80))
            }
        }

        then {
            assertEquals(TextOverflow.Clip, clip.layoutInput.overflow)
            assertEquals(false, clip.isLineEllipsized(0))
            assertEquals(true, ellipsis.isLineEllipsized(0))
            assertEquals(TextOverflow.Visible, visible.layoutInput.overflow)
        }
    }
}

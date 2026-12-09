package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text.rich_text

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.graphics.toPixelMap
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileRenderer
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.redColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.blueColor
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.BaselineShiftSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.ParagraphStyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.PlaceholderVerticalAlignSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.SpanStyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextIndentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextLinkStylesSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextSpan
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RichTextTileRendererTest {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val textNode = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)

    private fun richText(
        text: String,
        spans: List<TextSpan>? = null,
        events: List<EventSchema> = emptyList(),
        color: ColorSchema? = null
    ) = RichTextTileSchema(
        id = "rich",
        events = persistentListOf(*events.toTypedArray()),
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        text = text,
        spans = spans?.let { persistentListOf(*it.toTypedArray()) },
        color = color
    )

    private fun layoutOf(tile: RichTextTileSchema, received: MutableList<UIEvent> = mutableListOf()): TextLayoutResult {
        lateinit var layout: TextLayoutResult
        runComposeUiTest {
            renderTile(RichTextTileRenderer, tile, onEvent = { received += it })
            layout = layoutResult()
        }
        return layout
    }

    private fun ComposeUiTest.layoutResult(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        onNode(textNode).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.first()
    }

    private fun events(vararg triggers: EventTrigger): List<EventSchema> =
        triggers.mapIndexed { index, trigger -> TriggerEventEventSchema("e$index", trigger, null, "target") }

    @Test
    fun aTileWithoutSpansRendersItsTextAndNoAnnotations() {
        val annotated = layoutOf(richText("Plain text")).layoutInput.text

        assertEquals("Plain text", annotated.text)
        assertTrue(annotated.spanStyles.isEmpty())
        assertTrue(annotated.paragraphStyles.isEmpty())
    }

    @Test
    fun aStyleSpanCarriesItsPropertiesOverItsRange() {
        val style = SpanStyleSchema(
            color = red,
            background = blue,
            fontSize = 20f,
            fontWeight = FontWeightSchema.BOLD,
            fontStyle = FontStyleSchema.ITALIC,
            letterSpacing = 2f,
            textDecoration = TextDecorationSchema.UNDERLINE
        )

        val ranges = layoutOf(richText("Read the terms first", listOf(TextSpan.Style(9, 14, style)))).layoutInput.text.spanStyles

        val range = ranges.single()
        assertEquals(9 to 14, range.start to range.end)
        assertEquals(redColor, range.item.color)
        assertEquals(blueColor, range.item.background)
        assertEquals(20.sp, range.item.fontSize)
        assertEquals(FontWeight.Bold, range.item.fontWeight)
        assertEquals(FontStyle.Italic, range.item.fontStyle)
        assertEquals(2.sp, range.item.letterSpacing)
        assertEquals(TextDecoration.Underline, range.item.textDecoration)
    }

    @Test
    fun theBaselineShiftsAreCarried() {
        val spans = listOf(
            TextSpan.Style(0, 1, SpanStyleSchema(baselineShift = BaselineShiftSchema.Superscript)),
            TextSpan.Style(1, 2, SpanStyleSchema(baselineShift = BaselineShiftSchema.Subscript)),
            TextSpan.Style(2, 3, SpanStyleSchema(baselineShift = BaselineShiftSchema.Custom(0.4f)))
        )

        val shifts = layoutOf(richText("abc", spans)).layoutInput.text.spanStyles.map { it.item.baselineShift }

        assertEquals(listOf(BaselineShift.Superscript, BaselineShift.Subscript, BaselineShift(0.4f)), shifts)
    }

    @Test
    fun aTypographyTokenIsTheBaseAndAnOverrideReplacesOneProperty() {
        var token = TextStyle.Default
        runComposeUiTest { setContent { MaterialTheme { token = MaterialTheme.typography.displaySmall } } }
        val span = TextSpan.Style(0, 4, SpanStyleSchema(typography = TypographySchema.DISPLAY_SMALL, fontWeight = FontWeightSchema.BOLD))

        val style = layoutOf(richText("Text here", listOf(span))).layoutInput.text.spanStyles.single().item

        assertEquals(token.fontSize, style.fontSize)
        assertEquals(FontWeight.Bold, style.fontWeight)
    }

    @Test
    fun aParagraphSpanCarriesAlignmentLineHeightAndIndent() {
        val paragraph = ParagraphStyleSchema(TextAlignSchema.CENTER, 30f, TextIndentSchema(8f, 4f))

        val ranges = layoutOf(richText("First\nSecond", listOf(TextSpan.Paragraph(6, 12, paragraph)))).layoutInput.text.paragraphStyles

        val range = ranges.single { it.start == 6 }
        assertEquals(12, range.end)
        assertEquals(TextAlign.Center, range.item.textAlign)
        assertEquals(30.sp, range.item.lineHeight)
        assertEquals(8.sp, range.item.textIndent?.firstLine)
        assertEquals(4.sp, range.item.textIndent?.restLine)
    }

    @Test
    fun urlAndClickableLinksAreLinkAnnotationsOverTheirRanges() {
        val styles = TextLinkStylesSchema(pressedStyle = SpanStyleSchema(color = red))
        val spans = listOf(
            TextSpan.Url(0, 4, "https://example.com", styles),
            TextSpan.Clickable(5, 9, "terms")
        )

        val links = layoutOf(richText("docs here", spans)).layoutInput.text.getLinkAnnotations(0, 9)

        val url = links.single { it.item is LinkAnnotation.Url }
        val clickable = links.single { it.item is LinkAnnotation.Clickable }
        assertEquals(0 to 4, url.start to url.end)
        assertEquals("https://example.com", (url.item as LinkAnnotation.Url).url)
        assertEquals(redColor, (url.item as LinkAnnotation.Url).styles?.pressedStyle?.color)
        assertEquals(5 to 9, clickable.start to clickable.end)
        assertEquals("terms", (clickable.item as LinkAnnotation.Clickable).tag)
    }

    @Test
    fun activatingAClickableLinkFiresOnlyTheEventOfItsTag() {
        val received = mutableListOf<UIEvent>()
        val forTerms = events(EventTriggers.onTextLinkClick("terms"))
        val forOther = events(EventTriggers.onTextLinkClick("other"))
        val tile = richText("terms and other", listOf(TextSpan.Clickable(0, 5, "terms")), forTerms + forOther)

        runComposeUiTest {
            renderTile(RichTextTileRenderer, tile, onEvent = { received += it })
            val link = layoutResult().layoutInput.text.getLinkAnnotations(0, 5).single().item as LinkAnnotation.Clickable
            link.linkInteractionListener?.onClick(link)
        }

        val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }
        assertEquals(forTerms, fired)
    }

    @Test
    fun anInlineIconKeepsTheTextAndReservesASlotOfItsOwnSize() {
        val span = TextSpan.InlineIcon(5, 6, IconSchema(name = "star", size = 20), PlaceholderVerticalAlignSchema.CENTER)

        val layout = layoutOf(richText("Star ★ here", listOf(span)))

        assertEquals("Star \uFFFD here", layout.layoutInput.text.text)
        assertEquals(1, layout.placeholderRects.size)
        val rect = assertNotNull(layout.placeholderRects.single())
        assertEquals(20f, rect.width)
        assertEquals(20f, rect.height)
    }

    @Test
    fun theSlotOfAnInlineIconIsASquareOfTheIconSize() {
        val sizes = listOf(16, 24, 32)
        val spans = sizes.mapIndexed { index, size -> TextSpan.InlineIcon(index * 2, index * 2 + 1, IconSchema(name = "star", size = size)) }

        val rects = layoutOf(richText("* * *", spans)).placeholderRects.filterNotNull()

        assertEquals(sizes.map { it.toFloat() }, rects.map { it.width })
        assertEquals(sizes.map { it.toFloat() }, rects.map { it.height })
    }

    @Test
    fun anInlineIconWithoutASizeGetsTwentyFour() {
        val rects = layoutOf(richText("*", listOf(TextSpan.InlineIcon(0, 1, IconSchema(name = "star"))))).placeholderRects.filterNotNull()

        assertEquals(listOf(24f), rects.map { it.width })
        assertEquals(listOf(24f), rects.map { it.height })
    }

    private fun iconRedBounds(content: ComposeUiTest.() -> Unit): Pair<Int, Int> {
        var bounds = 0 to 0
        runComposeUiTest {
            content()
            val pixels = onRoot().captureToImage().toPixelMap()
            val red = (0 until pixels.height).flatMap { y -> (0 until pixels.width).map { x -> x to y } }
                .filter { (x, y) -> pixels[x, y].let { it.red > 0.8f && it.green < 0.35f && it.blue < 0.35f } }
            bounds = (red.maxOf { it.first } - red.minOf { it.first } + 1) to (red.maxOf { it.second } - red.minOf { it.second } + 1)
        }
        return bounds
    }

    @Test
    fun anInlineIconIsDrawnWholeAtItsOwnSizeAtEveryAlignmentAndDensity() {
        listOf(1f, 2f, 3f).forEach { density ->
            listOf(16, 24, 32).forEach { size ->
                val icon = IconSchema(name = "favorite", size = size, color = red)
                val standalone = IconTileSchema(
                    id = "icon", events = persistentListOf(), style = wrapStyle, searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE, icon = icon
                )
                val reference = iconRedBounds { renderTile(IconTileRenderer, standalone, density = density) }

                PlaceholderVerticalAlignSchema.entries.forEach { align ->
                    listOf(null, "tag").forEach { tag ->
                        val inline = iconRedBounds {
                            renderTile(RichTextTileRenderer, richText("Ab * cd", listOf(TextSpan.InlineIcon(3, 4, icon, align, tag))), density = density)
                        }

                        val label = "density $density, size $size, $align, tag $tag, $reference vs $inline"
                        assertTrue(kotlin.math.abs(reference.first - inline.first) <= 1, "width: $label")
                        assertTrue(kotlin.math.abs(reference.second - inline.second) <= 1, "height: $label")
                    }
                }
            }
        }
    }

    @Test
    fun tappingAnInlineIconWithATagFiresItsTag() {
        val received = mutableListOf<UIEvent>()
        val forInfo = events(EventTriggers.onTextLinkClick("info"))
        val tile = richText("Price Delivery details here", listOf(TextSpan.InlineIcon(6, 22, IconSchema(name = "info", size = 24), tag = "info")), forInfo)

        runComposeUiTest {
            renderTile(RichTextTileRenderer, tile, onEvent = { received += it }, density = 3f)
            val rect = assertNotNull(layoutResult().placeholderRects.single())
            onNode(textNode).performTouchInput { click(rect.center) }
        }

        val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }
        assertEquals(forInfo, fired)
    }

    @Test
    fun anInlineIconWithoutATagIsNotTappableAndKeepsItsDescription() {
        val received = mutableListOf<UIEvent>()
        val tile = richText("Price Delivery details here", listOf(TextSpan.InlineIcon(6, 22, IconSchema(name = "info", size = 24))), events(EventTriggers.onTextLinkClick("info")))

        runComposeUiTest {
            renderTile(RichTextTileRenderer, tile, onEvent = { received += it })
            val rect = assertNotNull(layoutResult().placeholderRects.single())
            onNode(textNode).performTouchInput { click(rect.center) }
            onAllNodes(hasContentDescription("Delivery details")).assertCountEquals(1)
        }

        assertTrue(received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }.isEmpty())
    }

    @Test
    fun aLinkAfterIconsWithLongAlternateTextStillCoversItsCharacters() {
        val text = "Rating then Delivery then terms end"
        val spans = listOf(
            TextSpan.InlineIcon(0, 6, IconSchema(name = "star", size = 16)),
            TextSpan.InlineIcon(12, 20, IconSchema(name = "info", size = 16)),
            TextSpan.Clickable(26, 31, "terms"),
            TextSpan.Style(26, 31, SpanStyleSchema(color = red)),
            TextSpan.Style(0, 20, SpanStyleSchema(fontWeight = FontWeightSchema.BOLD))
        )

        val annotated = layoutOf(richText(text, spans)).layoutInput.text

        assertEquals("\uFFFD then \uFFFD then terms end", annotated.text)
        val link = annotated.getLinkAnnotations(0, annotated.length).single()
        assertEquals("terms", annotated.text.substring(link.start, link.end))
        val colored = annotated.spanStyles.single { it.item.color == redColor }
        assertEquals("terms", annotated.text.substring(colored.start, colored.end))
        val covering = annotated.spanStyles.single { it.item.fontWeight == FontWeight.Bold }
        assertEquals("\uFFFD then \uFFFD", annotated.text.substring(covering.start, covering.end))
    }

    @Test
    fun tappingALinkAfterIconsWithLongAlternateTextFiresItsTag() {
        val received = mutableListOf<UIEvent>()
        val forTerms = events(EventTriggers.onTextLinkClick("terms"))
        val spans = listOf(
            TextSpan.InlineIcon(0, 6, IconSchema(name = "star", size = 16)),
            TextSpan.InlineIcon(12, 20, IconSchema(name = "info", size = 16)),
            TextSpan.Clickable(26, 31, "terms")
        )

        runComposeUiTest {
            renderTile(RichTextTileRenderer, richText("Rating then Delivery then terms end", spans, forTerms), onEvent = { received += it }, density = 3f)
            val layout = layoutResult()
            val center = layout.getBoundingBox(layout.layoutInput.text.text.indexOf("terms") + 2).center
            onNode(textNode).performTouchInput { click(center) }
        }

        assertEquals(forTerms, received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events })
    }

    @Test
    fun theSecondOfTwoOverlappingIconsAndOutOfBoundsSpansAreIgnored() {
        val icon = IconSchema(name = "star")
        val spans = listOf(
            TextSpan.InlineIcon(0, 3, icon),
            TextSpan.InlineIcon(2, 4, icon),
            TextSpan.Style(-1, 2, SpanStyleSchema(color = red)),
            TextSpan.Style(3, 3, SpanStyleSchema(color = red)),
            TextSpan.Style(0, 99, SpanStyleSchema(color = red))
        )

        val layout = layoutOf(richText("abcdef", spans))

        assertEquals("\uFFFDdef", layout.layoutInput.text.text)
        assertEquals(1, layout.placeholderRects.size)
        assertTrue(layout.layoutInput.text.spanStyles.isEmpty())
    }

    @Test
    fun theWholeTextColorIsTheBaseOfTheText() {
        val style = layoutOf(richText("hello", color = red)).layoutInput.style

        assertEquals(redColor, style.color)
    }

    @Test
    fun aTapFiresItsEventOnlyWhenOneIsDeclared() {
        val onClick = events(EventTriggers.onClick())
        val receivedWith = mutableListOf<UIEvent>()
        runComposeUiTest {
            renderTile(RichTextTileRenderer, richText("tap me", events = onClick), onEvent = { receivedWith += it })
            onNode(hasClickAction()).performClick()
        }
        runComposeUiTest {
            renderTile(RichTextTileRenderer, richText("tap me"))
            onAllNodes(hasClickAction()).assertCountEquals(0)
        }

        val fired = receivedWith.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }
        assertEquals(onClick, fired)
    }
}

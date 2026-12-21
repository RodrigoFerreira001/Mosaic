package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text.rich_text

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onRoot
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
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
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.client.test.support.blueColor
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
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.column.ColumnTileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import kotlin.reflect.KClass
import androidx.compose.material3.Typography

@OptIn(ExperimentalTestApi::class)
class RichTextTileRendererTest : PlatformUiTest() {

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

    private fun layoutOf(tile: RichTextTileSchema, verify: (TextLayoutResult) -> Unit) = runComposeUiTest {
        renderTile(RichTextTileRenderer, tile)
        verify(layoutResult())
    }

    private fun ComposeUiTest.layoutResult(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        onNode(textNode).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.first()
    }

    private fun events(vararg triggers: EventTrigger): List<EventSchema> =
        triggers.mapIndexed { index, trigger -> TriggerEventEventSchema("e$index", trigger, null, "target") }

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    @Test
    fun aTileWithoutSpansRendersItsTextAndNoAnnotations() = layoutOf(richText("Plain text")) { layout ->
        val annotated = layout.layoutInput.text

        assertEquals("Plain text", annotated.text)
        assertTrue(annotated.spanStyles.isEmpty())
        assertTrue(annotated.paragraphStyles.isEmpty())
    }

    private val everyStyleProperty = SpanStyleSchema(
        color = red,
        background = blue,
        fontSize = 20f,
        fontWeight = FontWeightSchema.BOLD,
        fontStyle = FontStyleSchema.ITALIC,
        letterSpacing = 2f,
        textDecoration = TextDecorationSchema.UNDERLINE
    )

    @Test
    fun aStyleSpanCarriesItsPropertiesOverItsRange() = layoutOf(
        richText("Read the terms first", listOf(TextSpan.Style(9, 14, everyStyleProperty)))
    ) { layout ->
        val range = layout.layoutInput.text.spanStyles.single()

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
    fun theBaselineShiftsAreCarried() = layoutOf(
        richText(
            "abc",
            listOf(
                TextSpan.Style(0, 1, SpanStyleSchema(baselineShift = BaselineShiftSchema.Superscript)),
                TextSpan.Style(1, 2, SpanStyleSchema(baselineShift = BaselineShiftSchema.Subscript)),
                TextSpan.Style(2, 3, SpanStyleSchema(baselineShift = BaselineShiftSchema.Custom(0.4f)))
            )
        )
    ) { layout ->
        val shifts = layout.layoutInput.text.spanStyles.map { it.item.baselineShift }

        assertEquals(listOf(BaselineShift.Superscript, BaselineShift.Subscript, BaselineShift(0.4f)), shifts)
    }

    @Test
    fun aTypographyTokenIsTheBaseAndAnOverrideReplacesOneProperty() = layoutOf(
        richText(
            "Text here",
            listOf(TextSpan.Style(0, 4, SpanStyleSchema(typography = TypographySchema.DISPLAY_SMALL, fontWeight = FontWeightSchema.BOLD)))
        )
    ) { layout ->
        val style = layout.layoutInput.text.spanStyles.single().item

        assertEquals(Typography().displaySmall.fontSize, style.fontSize)
        assertEquals(FontWeight.Bold, style.fontWeight)
    }

    @Test
    fun aParagraphSpanCarriesAlignmentLineHeightAndIndent() = layoutOf(
        richText(
            "First\nSecond",
            listOf(TextSpan.Paragraph(6, 12, ParagraphStyleSchema(TextAlignSchema.CENTER, 30f, TextIndentSchema(8f, 4f))))
        )
    ) { layout ->
        val range = layout.layoutInput.text.paragraphStyles.single { it.start == 6 }

        assertEquals(12, range.end)
        assertEquals(TextAlign.Center, range.item.textAlign)
        assertEquals(30.sp, range.item.lineHeight)
        assertEquals(8.sp, range.item.textIndent?.firstLine)
        assertEquals(4.sp, range.item.textIndent?.restLine)
    }

    @Test
    fun urlAndClickableLinksAreLinkAnnotationsOverTheirRanges() = layoutOf(
        richText(
            "docs here",
            listOf(
                TextSpan.Url(0, 4, "https://example.com", TextLinkStylesSchema(pressedStyle = SpanStyleSchema(color = red))),
                TextSpan.Clickable(5, 9, "terms")
            )
        )
    ) { layout ->
        val links = layout.layoutInput.text.getLinkAnnotations(0, 9)
        val url = links.single { it.item is LinkAnnotation.Url }
        val clickable = links.single { it.item is LinkAnnotation.Clickable }

        assertEquals(0 to 4, url.start to url.end)
        assertEquals("https://example.com", (url.item as LinkAnnotation.Url).url)
        assertEquals(redColor, (url.item as LinkAnnotation.Url).styles?.pressedStyle?.color)
        assertEquals(5 to 9, clickable.start to clickable.end)
        assertEquals("terms", (clickable.item as LinkAnnotation.Clickable).tag)
    }

    @Test
    fun activatingAClickableLinkFiresOnlyTheEventOfItsTag() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val forTerms = events(EventTriggers.onTextLinkClick("terms"))
        val forOther = events(EventTriggers.onTextLinkClick("other"))
        val tile = richText("terms and other", listOf(TextSpan.Clickable(0, 5, "terms")), forTerms + forOther)

        renderTile(RichTextTileRenderer, tile, onEvent = { received += it })
        val link = layoutResult().layoutInput.text.getLinkAnnotations(0, 5).single().item as LinkAnnotation.Clickable
        runOnIdle { link.linkInteractionListener?.onClick(link) }
        waitForIdle()

        assertEquals(forTerms, fired(received))
    }

    @Test
    fun anInlineIconKeepsTheTextAndReservesASlotOfItsOwnSize() = layoutOf(
        richText("Star ★ here", listOf(TextSpan.InlineIcon(5, 6, IconSchema(name = "star", size = 20), PlaceholderVerticalAlignSchema.CENTER)))
    ) { layout ->
        assertEquals("Star \uFFFD here", layout.layoutInput.text.text)
        assertEquals(1, layout.placeholderRects.size)
        val rect = assertNotNull(layout.placeholderRects.single())
        assertEquals(20f, rect.width)
        assertEquals(20f, rect.height)
    }

    private val slotSizes = listOf(16, 24, 32)

    @Test
    fun theSlotOfAnInlineIconIsASquareOfTheIconSize() = layoutOf(
        richText("* * *", slotSizes.mapIndexed { index, size -> TextSpan.InlineIcon(index * 2, index * 2 + 1, IconSchema(name = "star", size = size)) })
    ) { layout ->
        val rects = layout.placeholderRects.filterNotNull()

        assertEquals(slotSizes.map { it.toFloat() }, rects.map { it.width })
        assertEquals(slotSizes.map { it.toFloat() }, rects.map { it.height })
    }

    @Test
    fun anInlineIconWithoutASizeGetsTwentyFour() = layoutOf(
        richText("*", listOf(TextSpan.InlineIcon(0, 1, IconSchema(name = "star"))))
    ) { layout ->
        val rects = layout.placeholderRects.filterNotNull()

        assertEquals(listOf(24f), rects.map { it.width })
        assertEquals(listOf(24f), rects.map { it.height })
    }

    private fun ComposeUiTest.redBounds(): Pair<Int, Int> {
        val pixels = onRoot().captureToImage().toPixelMap()
        val red = (0 until pixels.height).flatMap { y -> (0 until pixels.width).map { x -> x to y } }
            .filter { (x, y) -> pixels[x, y].let { it.red > 0.8f && it.green < 0.35f && it.blue < 0.35f } }
        return (red.maxOf { it.first } - red.minOf { it.first } + 1) to (red.maxOf { it.second } - red.minOf { it.second } + 1)
    }

    private val iconHosts: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(
        IconTileSchema::class to IconTileRenderer,
        RichTextTileSchema::class to RichTextTileRenderer
    )

    private fun hosting(tile: TileSchema) = ColumnTileSchema(
        id = "host", tiles = persistentListOf(tile), events = null, style = wrapStyle, searchableTerms = null,
        filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
        arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start
    )

    private fun inlineIconIsDrawnWholeAt(density: Float) = runComposeUiTest {
        val show = renderTile(ColumnTileRenderer, hosting(richText("Ab cd")), childRenderers = iconHosts, density = density)

        slotSizes.forEach { size ->
            val icon = IconSchema(name = "favorite", size = size, color = red)
            show(
                hosting(
                    IconTileSchema(
                        id = "icon", events = persistentListOf(), style = wrapStyle, searchableTerms = null,
                        visibility = TileSchema.Visibility.VISIBLE, icon = icon
                    )
                )
            )
            val reference = redBounds()

            PlaceholderVerticalAlignSchema.entries.forEach { align ->
                listOf(null, "tag").forEach { tag ->
                    show(hosting(richText("Ab * cd", listOf(TextSpan.InlineIcon(3, 4, icon, align, tag)))))
                    val inline = redBounds()

                    val label = "density $density, size $size, $align, tag $tag, $reference vs $inline"
                    assertTrue(kotlin.math.abs(reference.first - inline.first) <= 1, "width: $label")
                    assertTrue(kotlin.math.abs(reference.second - inline.second) <= 1, "height: $label")
                }
            }
        }
    }

    @Test
    fun anInlineIconIsDrawnWholeAtItsOwnSizeAtEveryAlignmentAtDensityOne() = inlineIconIsDrawnWholeAt(1f)

    @Test
    fun anInlineIconIsDrawnWholeAtItsOwnSizeAtEveryAlignmentAtDensityTwo() = inlineIconIsDrawnWholeAt(2f)

    @Test
    fun anInlineIconIsDrawnWholeAtItsOwnSizeAtEveryAlignmentAtDensityThree() = inlineIconIsDrawnWholeAt(3f)

    @Test
    fun tappingAnInlineIconWithATagFiresItsTag() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val forInfo = events(EventTriggers.onTextLinkClick("info"))
        val tile = richText("Price Delivery details here", listOf(TextSpan.InlineIcon(6, 22, IconSchema(name = "info", size = 24), tag = "info")), forInfo)

        renderTile(RichTextTileRenderer, tile, onEvent = { received += it }, density = 3f)
        val rect = assertNotNull(layoutResult().placeholderRects.single())
        onNode(textNode).performTouchInput { click(rect.center) }
        waitForIdle()

        assertEquals(forInfo, fired(received))
    }

    @Test
    fun anInlineIconWithoutATagIsNotTappableAndKeepsItsDescription() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val tile = richText(
            "Price Delivery details here",
            listOf(TextSpan.InlineIcon(6, 22, IconSchema(name = "info", size = 24))),
            events(EventTriggers.onTextLinkClick("info"))
        )

        renderTile(RichTextTileRenderer, tile, onEvent = { received += it })
        val rect = assertNotNull(layoutResult().placeholderRects.single())
        onNode(textNode).performTouchInput { click(rect.center) }
        waitForIdle()
        onAllNodes(hasContentDescription("Delivery details")).assertCountEquals(1)

        assertTrue(fired(received).isEmpty())
    }

    @Test
    fun aLinkAfterIconsWithLongAlternateTextStillCoversItsCharacters() = layoutOf(
        richText(
            "Rating then Delivery then terms end",
            listOf(
                TextSpan.InlineIcon(0, 6, IconSchema(name = "star", size = 16)),
                TextSpan.InlineIcon(12, 20, IconSchema(name = "info", size = 16)),
                TextSpan.Clickable(26, 31, "terms"),
                TextSpan.Style(26, 31, SpanStyleSchema(color = red)),
                TextSpan.Style(0, 20, SpanStyleSchema(fontWeight = FontWeightSchema.BOLD))
            )
        )
    ) { layout ->
        val annotated = layout.layoutInput.text

        assertEquals("\uFFFD then \uFFFD then terms end", annotated.text)
        val link = annotated.getLinkAnnotations(0, annotated.length).single()
        assertEquals("terms", annotated.text.substring(link.start, link.end))
        val colored = annotated.spanStyles.single { it.item.color == redColor }
        assertEquals("terms", annotated.text.substring(colored.start, colored.end))
        val covering = annotated.spanStyles.single { it.item.fontWeight == FontWeight.Bold }
        assertEquals("\uFFFD then \uFFFD", annotated.text.substring(covering.start, covering.end))
    }

    @Test
    fun tappingALinkAfterIconsWithLongAlternateTextFiresItsTag() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val forTerms = events(EventTriggers.onTextLinkClick("terms"))
        val spans = listOf(
            TextSpan.InlineIcon(0, 6, IconSchema(name = "star", size = 16)),
            TextSpan.InlineIcon(12, 20, IconSchema(name = "info", size = 16)),
            TextSpan.Clickable(26, 31, "terms")
        )

        renderTile(RichTextTileRenderer, richText("Rating then Delivery then terms end", spans, forTerms), onEvent = { received += it }, density = 3f)
        val layout = layoutResult()
        val center = layout.getBoundingBox(layout.layoutInput.text.text.indexOf("terms") + 2).center
        onNode(textNode).performTouchInput { click(center) }
        waitForIdle()

        assertEquals(forTerms, fired(received))
    }

    @Test
    fun theSecondOfTwoOverlappingIconsAndOutOfBoundsSpansAreIgnored() = layoutOf(
        richText(
            "abcdef",
            listOf(
                TextSpan.InlineIcon(0, 3, IconSchema(name = "star")),
                TextSpan.InlineIcon(2, 4, IconSchema(name = "star")),
                TextSpan.Style(-1, 2, SpanStyleSchema(color = red)),
                TextSpan.Style(3, 3, SpanStyleSchema(color = red)),
                TextSpan.Style(0, 99, SpanStyleSchema(color = red))
            )
        )
    ) { layout ->
        assertEquals("\uFFFDdef", layout.layoutInput.text.text)
        assertEquals(1, layout.placeholderRects.size)
        assertTrue(layout.layoutInput.text.spanStyles.isEmpty())
    }

    @Test
    fun theWholeTextColorIsTheBaseOfTheText() = layoutOf(richText("hello", color = red)) { layout ->
        assertEquals(redColor, layout.layoutInput.style.color)
    }

    @Test
    fun aTapFiresItsEventOnlyWhenOneIsDeclared() = runComposeUiTest {
        val onClick = events(EventTriggers.onClick())
        val received = mutableListOf<UIEvent>()
        val show = renderTile(RichTextTileRenderer, richText("tap me", events = onClick), onEvent = { received += it })
        onNode(hasClickAction()).performClick()
        waitForIdle()

        assertEquals(onClick, fired(received))

        show(richText("tap me"))
        onAllNodes(hasClickAction()).assertCountEquals(0)
    }
}

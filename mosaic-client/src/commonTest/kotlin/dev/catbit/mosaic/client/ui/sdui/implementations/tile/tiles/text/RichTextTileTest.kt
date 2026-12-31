package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text.rich_text.RichTextTileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.column.ColumnTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileRenderer
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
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
import kotlinx.collections.immutable.toPersistentList
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RichTextTileTest : PlatformUiTest() {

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

    private suspend fun ComposeUiTest.layoutOf(tile: RichTextTileSchema): TextLayoutResult {
        renderTile(RichTextTileRenderer, tile)
        return layoutResult()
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
    fun aTileWithoutSpansRendersItsTextAndNoAnnotations() = composeTestCase {
        val layout = whenever { layoutOf(richText("Plain text")) }

        then {
            assertEquals("Plain text", layout.layoutInput.text.text)
            assertTrue(layout.layoutInput.text.spanStyles.isEmpty())
            assertTrue(layout.layoutInput.text.paragraphStyles.isEmpty())
        }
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
    fun aStyleSpanCarriesItsPropertiesOverItsRange() = composeTestCase {
        val layout = whenever {
            layoutOf(
                richText("Read the terms first", listOf(TextSpan.Style(9, 14, everyStyleProperty)))
            )
        }

        then {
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
    }

    @Test
    fun theBaselineShiftsAreCarried() = composeTestCase {
        val layout = whenever {
            layoutOf(
                richText(
                    "abc",
                    listOf(
                        TextSpan.Style(0, 1, SpanStyleSchema(baselineShift = BaselineShiftSchema.Superscript)),
                        TextSpan.Style(1, 2, SpanStyleSchema(baselineShift = BaselineShiftSchema.Subscript)),
                        TextSpan.Style(2, 3, SpanStyleSchema(baselineShift = BaselineShiftSchema.Custom(0.4f)))
                    )
                )
            )
        }

        then {
            val shifts = layout.layoutInput.text.spanStyles.map { it.item.baselineShift }
            assertEquals(listOf(BaselineShift.Superscript, BaselineShift.Subscript, BaselineShift(0.4f)), shifts)
        }
    }

    @Test
    fun aTypographyTokenIsTheBaseAndAnOverrideReplacesOneProperty() = composeTestCase {
        val layout = whenever {
            layoutOf(
                richText(
                    "Text here",
                    listOf(TextSpan.Style(0, 4, SpanStyleSchema(typography = TypographySchema.DISPLAY_SMALL, fontWeight = FontWeightSchema.BOLD)))
                )
            )
        }

        then {
            val style = layout.layoutInput.text.spanStyles.single().item
            assertEquals(Typography().displaySmall.fontSize, style.fontSize)
            assertEquals(FontWeight.Bold, style.fontWeight)
        }
    }

    @Test
    fun aParagraphSpanCarriesAlignmentLineHeightAndIndent() = composeTestCase {
        val layout = whenever {
            layoutOf(
                richText(
                    "First\nSecond",
                    listOf(TextSpan.Paragraph(6, 12, ParagraphStyleSchema(TextAlignSchema.CENTER, 30f, TextIndentSchema(8f, 4f))))
                )
            )
        }

        then {
            val range = layout.layoutInput.text.paragraphStyles.single { it.start == 6 }
            assertEquals(12, range.end)
            assertEquals(TextAlign.Center, range.item.textAlign)
            assertEquals(30.sp, range.item.lineHeight)
            assertEquals(8.sp, range.item.textIndent?.firstLine)
            assertEquals(4.sp, range.item.textIndent?.restLine)
        }
    }

    @Test
    fun urlAndClickableLinksAreLinkAnnotationsOverTheirRanges() = composeTestCase {
        val layout = whenever {
            layoutOf(
                richText(
                    "docs here",
                    listOf(
                        TextSpan.Url(0, 4, "https://example.com", TextLinkStylesSchema(pressedStyle = SpanStyleSchema(color = red))),
                        TextSpan.Clickable(5, 9, "terms")
                    )
                )
            )
        }

        then {
            val links = layout.layoutInput.text.getLinkAnnotations(0, 9)
            val url = links.single { it.item is LinkAnnotation.Url }
            val clickable = links.single { it.item is LinkAnnotation.Clickable }
            assertEquals(0 to 4, url.start to url.end)
            assertEquals("https://example.com", (url.item as LinkAnnotation.Url).url)
            assertEquals(redColor, (url.item as LinkAnnotation.Url).styles?.pressedStyle?.color)
            assertEquals(5 to 9, clickable.start to clickable.end)
            assertEquals("terms", (clickable.item as LinkAnnotation.Clickable).tag)
        }
    }

    @Test
    fun activatingAClickableLinkFiresOnlyTheEventOfItsTag() = composeTestCase {
        val received = given { mutableListOf<UIEvent>() }
        val forTerms = given { events(EventTriggers.onTextLinkClick("terms")) }
        val forOther = given { events(EventTriggers.onTextLinkClick("other")) }
        val tile = given { richText("terms and other", listOf(TextSpan.Clickable(0, 5, "terms")), forTerms + forOther) }

        given { renderTile(RichTextTileRenderer, tile, onEvent = { received += it }) }

        val link = given { layoutResult().layoutInput.text.getLinkAnnotations(0, 5).single().item as LinkAnnotation.Clickable }

        whenever {
            runOnIdle { link.linkInteractionListener?.onClick(link) }
            waitForIdle()
        }

        then { assertEquals(forTerms, fired(received)) }
    }

    @Test
    fun anInlineIconKeepsTheTextAndReservesASlotOfItsOwnSize() = composeTestCase {
        val layout = whenever {
            layoutOf(
                richText("Star ★ here", listOf(TextSpan.InlineIcon(5, 6, IconSchema(name = "star", size = 20), PlaceholderVerticalAlignSchema.CENTER)))
            )
        }

        then {
            assertEquals("Star \uFFFD here", layout.layoutInput.text.text)
            assertEquals(1, layout.placeholderRects.size)
            val rect = assertNotNull(layout.placeholderRects.single())
            assertEquals(20f, rect.width)
            assertEquals(20f, rect.height)
        }
    }

    private val slotSizes = listOf(16, 24, 32)

    @Test
    fun theSlotOfAnInlineIconIsASquareOfTheIconSize() = composeTestCase {
        val layout = whenever {
            layoutOf(
                richText("* * *", slotSizes.mapIndexed { index, size -> TextSpan.InlineIcon(index * 2, index * 2 + 1, IconSchema(name = "star", size = size)) })
            )
        }

        then {
            val rects = layout.placeholderRects.filterNotNull()
            assertEquals(slotSizes.map { it.toFloat() }, rects.map { it.width })
            assertEquals(slotSizes.map { it.toFloat() }, rects.map { it.height })
        }
    }

    @Test
    fun anInlineIconWithoutASizeGetsTwentyFour() = composeTestCase {
        val layout = whenever {
            layoutOf(
                richText("*", listOf(TextSpan.InlineIcon(0, 1, IconSchema(name = "star"))))
            )
        }

        then {
            val rects = layout.placeholderRects.filterNotNull()
            assertEquals(listOf(24f), rects.map { it.width })
            assertEquals(listOf(24f), rects.map { it.height })
        }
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

    private fun inlineIconIsDrawnWholeAt(density: Float) = composeTestCase {
        val show = given { renderTile(ColumnTileRenderer, hosting(richText("Ab cd")), childRenderers = iconHosts, density = density) }

        forEachCase(slotSizes) { size ->
            val icon = given { IconSchema(name = "favorite", size = size, color = red) }

            given {
                show(
                    hosting(
                        IconTileSchema(
                            id = "icon", events = persistentListOf(), style = wrapStyle, searchableTerms = null,
                            visibility = TileSchema.Visibility.VISIBLE, icon = icon
                        )
                    )
                )
            }

            val reference = given { redBounds() }

            forEachCase(PlaceholderVerticalAlignSchema.entries.flatMap { align -> listOf(align to null, align to "tag") }) { (align, tag) ->
                whenever { show(hosting(richText("Ab * cd", listOf(TextSpan.InlineIcon(3, 4, icon, align, tag))))) }

                then {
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
    fun tappingAnInlineIconWithATagFiresItsTag() = composeTestCase {
        val received = given { mutableListOf<UIEvent>() }
        val forInfo = given { events(EventTriggers.onTextLinkClick("info")) }

        val tile = given {
            richText("Price Delivery details here", listOf(TextSpan.InlineIcon(6, 22, IconSchema(name = "info", size = 24), tag = "info")), forInfo)
        }

        given { renderTile(RichTextTileRenderer, tile, onEvent = { received += it }, density = 3f) }

        val rect = given { assertNotNull(layoutResult().placeholderRects.single()) }

        whenever {
            onNode(textNode).performTouchInput { click(rect.center) }
            waitForIdle()
        }

        then { assertEquals(forInfo, fired(received)) }
    }

    @Test
    fun anInlineIconWithoutATagIsNotTappableAndKeepsItsDescription() = composeTestCase {
        val received = given { mutableListOf<UIEvent>() }

        val tile = given {
            richText(
                "Price Delivery details here",
                listOf(TextSpan.InlineIcon(6, 22, IconSchema(name = "info", size = 24))),
                events(EventTriggers.onTextLinkClick("info"))
            )
        }

        given { renderTile(RichTextTileRenderer, tile, onEvent = { received += it }) }

        val rect = given { assertNotNull(layoutResult().placeholderRects.single()) }

        whenever {
            onNode(textNode).performTouchInput { click(rect.center) }
            waitForIdle()
        }

        then {
            onAllNodes(hasContentDescription("Delivery details")).assertCountEquals(1)
            assertTrue(fired(received).isEmpty())
        }
    }

    @Test
    fun aLinkAfterIconsWithLongAlternateTextStillCoversItsCharacters() = composeTestCase {
        val layout = whenever {
            layoutOf(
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
            )
        }

        then {
            val annotated = layout.layoutInput.text
            assertEquals("\uFFFD then \uFFFD then terms end", annotated.text)
            val link = annotated.getLinkAnnotations(0, annotated.length).single()
            assertEquals("terms", annotated.text.substring(link.start, link.end))
            val colored = annotated.spanStyles.single { it.item.color == redColor }
            assertEquals("terms", annotated.text.substring(colored.start, colored.end))
            val covering = annotated.spanStyles.single { it.item.fontWeight == FontWeight.Bold }
            assertEquals("\uFFFD then \uFFFD", annotated.text.substring(covering.start, covering.end))
        }
    }

    @Test
    fun tappingALinkAfterIconsWithLongAlternateTextFiresItsTag() = composeTestCase {
        val received = given { mutableListOf<UIEvent>() }
        val forTerms = given { events(EventTriggers.onTextLinkClick("terms")) }

        val spans = given {
            listOf(
                TextSpan.InlineIcon(0, 6, IconSchema(name = "star", size = 16)),
                TextSpan.InlineIcon(12, 20, IconSchema(name = "info", size = 16)),
                TextSpan.Clickable(26, 31, "terms")
            )
        }

        given {
            renderTile(RichTextTileRenderer, richText("Rating then Delivery then terms end", spans, forTerms), onEvent = { received += it }, density = 3f)
        }

        val layout = given { layoutResult() }
        val center = given { layout.getBoundingBox(layout.layoutInput.text.text.indexOf("terms") + 2).center }

        whenever {
            onNode(textNode).performTouchInput { click(center) }
            waitForIdle()
        }

        then { assertEquals(forTerms, fired(received)) }
    }

    @Test
    fun theSecondOfTwoOverlappingIconsAndOutOfBoundsSpansAreIgnored() = composeTestCase {
        val layout = whenever {
            layoutOf(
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
            )
        }

        then {
            assertEquals("\uFFFDdef", layout.layoutInput.text.text)
            assertEquals(1, layout.placeholderRects.size)
            assertTrue(layout.layoutInput.text.spanStyles.isEmpty())
        }
    }

    @Test
    fun theWholeTextColorIsTheBaseOfTheText() = composeTestCase {
        val layout = whenever { layoutOf(richText("hello", color = red)) }

        then { assertEquals(redColor, layout.layoutInput.style.color) }
    }

    @Test
    fun aTapFiresItsEventOnlyWhenOneIsDeclared() = composeTestCase {
        val onClick = given { events(EventTriggers.onClick()) }
        val received = given { mutableListOf<UIEvent>() }
        val show = given { renderTile(RichTextTileRenderer, richText("tap me", events = onClick), onEvent = { received += it }) }

        given {
            onNode(hasClickAction()).performClick()
            waitForIdle()
            assertEquals(onClick, fired(received))
        }

        whenever { show(richText("tap me")) }

        then { onAllNodes(hasClickAction()).assertCountEquals(0) }
    }

    private fun shown(
        text: String,
        fields: WholeText = WholeText(),
        style: StyleSchema = wrapStyle,
        spans: List<TextSpan>? = null,
        events: List<EventSchema>? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = RichTextTileSchema(
        id = TILE,
        events = events?.toPersistentList(),
        style = style,
        searchableTerms = null,
        visibility = visibility,
        text = text,
        spans = spans?.toPersistentList(),
        color = fields.color,
        typography = fields.typography,
        autoSize = fields.autoSize,
        fontSize = fields.fontSize,
        fontStyle = fields.fontStyle,
        fontWeight = fields.fontWeight,
        fontFamily = fields.fontFamily,
        letterSpacing = fields.letterSpacing,
        textDecoration = fields.textDecoration,
        textAlign = fields.textAlign,
        lineHeight = fields.lineHeight,
        overflow = fields.overflow,
        softWrap = fields.softWrap,
        maxLines = fields.maxLines,
        minLines = fields.minLines
    )

    private val wholeText = WholeTextChecks { text, fields, style -> shown(text, fields, style) }

    @Test
    fun eachWholeTextFieldSetsItsOwnProperty() = wholeText.eachFieldSetsItsOwnProperty()

    @Test
    fun typographyIsTheBaseTheOtherFieldsOverride() = wholeText.typographyIsTheBaseTheOtherFieldsOverride()

    @Test
    fun withoutFieldsItKeepsTheStyleAroundIt() = wholeText.withoutFieldsItKeepsTheStyleAroundIt()

    @Test
    fun autoSizePicksTheLargestSizeThatFits() = wholeText.autoSizePicksTheLargestSizeThatFits()

    @Test
    fun softWrapMaxLinesAndMinLinesDecideTheLines() = wholeText.softWrapMaxLinesAndMinLinesDecideTheLines()

    @Test
    fun overflowDecidesWhatHappensToTheTextThatDoesNotFit() = wholeText.overflowDecidesWhatHappensToTheTextThatDoesNotFit()

    private fun TileScreen.tapText(part: String) {
        val layout = textLayout()
        val center = layout.getBoundingBox(layout.layoutInput.text.text.indexOf(part) + part.length / 2).center
        node().performTouchInput { click(center) }
        waitForIdle()
    }

    @Test
    fun tappingAUrlLinkOpensItInThePlatformAndFiresNothing() = tileScreenTest(density = 3f) {
        given {
            show(shown("read the docs now", spans = listOf(TextSpan.Url(9, 13, "https://example.com/docs")), events = listOf(listener("click", EventTriggers.onClick()))))
        }

        whenever { tapText("docs") }

        then {
            assertEquals(listOf("https://example.com/docs"), openedUrls)
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun aTapOnAClickableLinkRunsEveryEventOfItsTag() = tileScreenTest {
        given {
            show(
                shown(
                    "accept the terms or other",
                    spans = listOf(TextSpan.Clickable(11, 16, "terms"), TextSpan.Clickable(20, 25, "terms")),
                    events = listOf(
                        listener("first", EventTriggers.onTextLinkClick("terms")),
                        listener("second", EventTriggers.onTextLinkClick("terms")),
                        listener("none", EventTriggers.onTextLinkClick("privacy")),
                        listener("click", EventTriggers.onClick())
                    )
                )
            )
        }

        whenever { tapText("terms") }

        then { assertEquals(setOf<Pair<String, Any?>>("first" to null, "second" to null), harness.received.toSet()) }
    }

    @Test
    fun twoLinksWithOneTagRunTheSameEvents() = tileScreenTest {
        given {
            show(
                shown(
                    "accept the terms or other",
                    spans = listOf(TextSpan.Clickable(11, 16, "terms"), TextSpan.Clickable(20, 25, "terms")),
                    events = listOf(
                        listener("first", EventTriggers.onTextLinkClick("terms")),
                        listener("second", EventTriggers.onTextLinkClick("terms")),
                        listener("none", EventTriggers.onTextLinkClick("privacy")),
                        listener("click", EventTriggers.onClick())
                    )
                )
            )
            tapText("terms")
        }

        whenever { tapText("other") }

        then { assertEquals(4, harness.received.size, "two links with one tag run the same events") }
    }

    @Test
    fun aTapOutsideTheLinksRunsTheOnClickOfTheTile() = tileScreenTest {
        given {
            show(
                shown(
                    "accept the terms or other",
                    spans = listOf(TextSpan.Clickable(11, 16, "terms"), TextSpan.Clickable(20, 25, "terms")),
                    events = listOf(
                        listener("first", EventTriggers.onTextLinkClick("terms")),
                        listener("second", EventTriggers.onTextLinkClick("terms")),
                        listener("none", EventTriggers.onTextLinkClick("privacy")),
                        listener("click", EventTriggers.onClick())
                    )
                )
            )
            tapText("terms")
            tapText("other")
        }

        whenever { tapText("accept") }

        then { assertEquals("click", harness.ran.last()) }
    }

    @Test
    fun aLongPressFiresOnlyOnLongPress() = tileScreenTest {
        given {
            show(shown("hold me", events = listOf(listener("click", EventTriggers.onClick()), listener("long", EventTriggers.onLongPress()))))
        }

        whenever {
            node().performTouchInput { longClick() }
            waitForIdle()
        }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("long" to null), harness.received) }
    }

    @Test
    fun aLinkCarriesTheStyleOfEachOfItsStates() = tileScreenTest {
        val styles = given {
            TextLinkStylesSchema(
                style = SpanStyleSchema(fontSize = 10f),
                focusedStyle = SpanStyleSchema(fontSize = 11f),
                hoveredStyle = SpanStyleSchema(fontSize = 12f),
                pressedStyle = SpanStyleSchema(fontSize = 13f)
            )
        }

        val links = whenever {
            show(shown("one two", spans = listOf(TextSpan.Url(0, 3, "u", styles), TextSpan.Clickable(4, 7, "t", styles), TextSpan.Clickable(3, 4, "bare"))))
            textLayout().layoutInput.text.getLinkAnnotations(0, 7).associate { it.start to it.item.styles }
        }

        then {
            listOf(0, 4).forEach { start ->
                val link = assertNotNull(links[start])
                assertEquals(listOf(10.sp, 11.sp, 12.sp, 13.sp), listOf(link.style, link.focusedStyle, link.hoveredStyle, link.pressedStyle).map { it?.fontSize }, "$start")
            }
            assertEquals(themeColor { primary }, links[3]?.style?.color, "a link without styles gets the theme's")
        }
    }

    @Test
    fun theFamilyOfASpanAndTheOrderOfOverlappingSpansAreKept() = tileScreenTest {
        val styles = whenever {
            show(
                shown(
                    "abcdef",
                    spans = listOf(
                        TextSpan.Style(0, 6, SpanStyleSchema(fontFamily = FontFamilySchema.MONOSPACE, color = red)),
                        TextSpan.Style(2, 4, SpanStyleSchema(color = blue))
                    )
                )
            )
            textLayout().layoutInput.text.spanStyles
        }

        then {
            assertEquals(FontFamily.Monospace, styles.first().item.fontFamily)
            assertEquals(listOf(redColor, blueColor), styles.map { it.item.color })
        }
    }

    @Test
    fun aParagraphSpanStartsAndEndsItsOwnLineAndKeepsWhatItLeavesOut() = tileScreenTest {
        val layout = whenever {
            show(shown("one two three", WholeText(textAlign = TextAlignSchema.END), spans = listOf(TextSpan.Paragraph(4, 7, ParagraphStyleSchema()))))
            textLayout()
        }

        then {
            assertEquals(3, layout.lineCount)
            assertEquals(listOf(0, 1, 2), listOf(0, 4, 8).map { layout.getLineForOffset(it) })
            assertEquals(TextAlign.End, layout.layoutInput.style.textAlign)
            assertEquals(TextAlign.Unspecified, layout.layoutInput.text.paragraphStyles.single { it.start == 4 }.item.textAlign)
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { shown("Text", visibility = it, spans = listOf(TextSpan.Style(0, 2, SpanStyleSchema(color = red)))) }
    }
}

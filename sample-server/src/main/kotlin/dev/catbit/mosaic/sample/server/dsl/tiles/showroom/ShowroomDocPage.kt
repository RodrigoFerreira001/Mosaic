package dev.catbit.mosaic.sample.server.dsl.tiles.showroom

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.server.builder.color.*
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.*
import dev.catbit.mosaic.server.builder.style.*
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.divider.HorizontalDivider
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlexBox
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignItemsStart
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexWrap
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.*

const val DOC_PAGE_READING_WIDTH = 860

class DocTableColumn(val title: String, val basis: Int)

class DocTable(val columns: List<DocTableColumn>, val rows: List<List<String>>)

class DocVariant(
    val title: String,
    val text: String,
    val code: String,
    val demo: (TileSchemaBuilderScope.() -> Unit)? = null,
)

class DocPageLink(val pageId: String, val title: String)

class DocPageSection(
    val title: String,
    val table: DocTable? = null,
    val variants: List<DocVariant> = emptyList(),
    val paragraphs: List<String> = emptyList(),
    val demoCaption: String? = null,
    val demo: (TileSchemaBuilderScope.() -> Unit)? = null,
    val callouts: List<Pair<ShowroomCalloutKind, String>> = emptyList(),
    val examples: List<DocExample> = emptyList(),
)

class DocPage(
    val id: String,
    val hubTitle: String,
    val groupTitle: String,
    val groupIcon: String,
    val title: String,
    val summary: String,
    val sections: List<DocPageSection>,
    val related: List<ShowroomRelation> = emptyList(),
    val pageLinks: List<DocPageLink> = emptyList(),
    val action: DocAction? = null,
)

class DocHubGroup(
    val iconName: String,
    val title: String,
    val description: String,
    val pages: List<DocPage>,
)

fun docPageSlug(hub: String, title: String) =
    hub + "_" + title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

fun String.firstSentence(maxLength: Int = 150): String {
    val end = indexOf(". ").let { if (it < 0) length else it + 1 }
    val sentence = substring(0, end)
    return if (sentence.length <= maxLength) sentence else sentence.take(maxLength - 1).trimEnd() + "…"
}

fun TileSchemaBuilderScope.ShowroomDocHub(groups: List<DocHubGroup>) {
    groups.forEachIndexed { index, group ->
        Column(
            style = { size(width = fillHorizontally(), height = wrapVertically()) },
            arrangement = arrangeVerticallySpacedBy(20)
        ) {
            ShowroomHubTitle(text = group.title, description = group.description, iconName = group.iconName, tone = HubTone.cycle(index))
            ShowroomHubCards(basis = 300) {
                group.pages.forEach { page ->
                    ShowroomHubCard(
                        id = "doc_card_${page.id}",
                        iconName = group.iconName,
                        title = page.title,
                        text = page.summary,
                        tone = HubTone.cycle(index),
                        textMaxLines = 4,
                        searchableTerms = listOf(page.title, page.summary),
                        events = {
                            Navigate(
                                trigger = EventTriggers.onClick(),
                                navigatorId = "root",
                                destination = ShowroomNavigation.destination("docPage"),
                                data = mapOf("page" to page.id)
                            )
                        }
                    )
                }
            }
        }
    }
}

fun TileSchemaBuilderScope.ShowroomDocPageContent(page: DocPage) {
    Column(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        alignment = alignHorizontallyToCenter()
    ) {
        ShowroomDocPageBody(page)
    }
}

private fun TileSchemaBuilderScope.ShowroomDocPageBody(page: DocPage) {
    Column(
        style = { size(width = fillHorizontally(max = DOC_PAGE_READING_WIDTH), height = wrapVertically()) },
        arrangement = arrangeVerticallySpacedBy(20)
    ) {
        Row(
            style = {
                clip(circleShape())
                background(color(themeColorTertiaryContainer()))
                padding(horizontal = 14, vertical = 8)
            },
            arrangement = arrangeHorizontallySpacedBy(8),
            alignment = alignVerticallyToCenter()
        ) {
            Icon(icon = icon(name = page.groupIcon, size = 18, color = color(themeColorOnTertiaryContainer())))
            SimpleText(
                text = page.hubTitle + " · " + page.groupTitle,
                typography = typographyLabelLarge(),
                fontWeight = boldFontWeight(),
                color = color(themeColorOnTertiaryContainer())
            )
        }
        SimpleText(
            text = page.title,
            typography = typographyDisplaySmall(),
            fontWeight = boldFontWeight(),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        SimpleText(
            text = page.summary,
            typography = typographyTitleMedium(),
            color = color(themeColorOnSurfaceVariant()),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        page.sections.forEach { section -> DocPageSectionContent(section) }
        if (page.related.isNotEmpty()) {
            DocPageHeading("Related in the showroom")
            ShowroomRelatedCards(page.related)
        }
        if (page.pageLinks.isNotEmpty()) {
            DocPageHeading("Continue in this reference")
            FlowRow(
                style = { size(width = fillHorizontally(), height = wrapVertically()) },
                horizontalArrangement = arrangeHorizontallySpacedBy(8),
                verticalArrangement = arrangeVerticallySpacedBy(8)
            ) {
                page.pageLinks.forEach { link ->
                    Button(
                        text = link.title,
                        buttonType = filledTonalButton(),
                        events = {
                            Navigate(
                                trigger = EventTriggers.onClick(),
                                navigatorId = "root",
                                destination = ShowroomNavigation.destination("docPage"),
                                data = mapOf("page" to link.pageId)
                            )
                        }
                    )
                }
            }
        }
        page.action?.let { action ->
            Button(
                text = action.label,
                buttonType = filledTonalButton(),
                events = {
                    Navigate(
                        trigger = EventTriggers.onClick(),
                        destination = action.destination,
                        navigatorId = "root",
                        data = action.data
                    )
                }
            )
        }
    }
}

private fun TileSchemaBuilderScope.DocPageHeading(text: String) {
    SimpleText(
        text = text,
        typography = typographyHeadlineSmall(),
        fontWeight = boldFontWeight(),
        style = { size(width = fillHorizontally(), height = wrapVertically()); margin(top = 12) }
    )
}

private fun TileSchemaBuilderScope.DocPageSectionContent(section: DocPageSection) {
    Column(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        arrangement = arrangeVerticallySpacedBy(14)
    ) {
        DocPageHeading(section.title)
        section.paragraphs.forEach { paragraph ->
            SimpleText(
                text = paragraph,
                typography = typographyBodyLarge(),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
        }
        section.demo?.let { demo -> DocDemoCard(section.demoCaption, demo) }
        section.table?.let { DocTableContent(it) }
        section.variants.forEach { DocVariantContent(it) }
        section.callouts.forEach { (kind, text) -> ShowroomCallout(kind, text) }
        section.examples.forEach { example ->
            SimpleText(
                text = example.title,
                typography = typographyTitleMedium(),
                fontWeight = boldFontWeight(),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
            if (example.intro.isNotBlank()) {
                SimpleText(
                    text = example.intro,
                    typography = typographyBodyLarge(),
                    color = color(themeColorOnSurfaceVariant()),
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
            }
            ShowroomDocCode(code = example.code, language = example.language)
        }
    }
}

private fun TileSchemaBuilderScope.DocDemoCard(caption: String?, demo: TileSchemaBuilderScope.() -> Unit) {
    Column(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeLarge()))
            background(color(themeColorSurfaceContainer()))
            padding(horizontal = 16, vertical = 16)
        },
        arrangement = arrangeVerticallySpacedBy(10)
    ) {
        caption?.let {
            SimpleText(
                text = it,
                typography = typographyLabelMedium(),
                color = color(themeColorOnSurfaceVariant()),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
        }
        demo()
    }
}

private fun TileSchemaBuilderScope.DocVariantContent(variant: DocVariant) {
    Column(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        arrangement = arrangeVerticallySpacedBy(10)
    ) {
        SimpleText(
            text = variant.title,
            typography = typographyTitleMedium(),
            fontWeight = boldFontWeight(),
            style = { size(width = fillHorizontally(), height = wrapVertically()); margin(top = 8) }
        )
        SimpleText(
            text = variant.text,
            typography = typographyBodyLarge(),
            color = color(themeColorOnSurfaceVariant()),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        variant.demo?.let { DocDemoCard(null, it) }
        ShowroomDocCode(code = variant.code, showHeader = false)
    }
}

private fun TileSchemaBuilderScope.DocTableContent(table: DocTable) {
    Column(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeLarge()))
            background(color(themeColorSurfaceContainerLow()))
        }
    ) {
        table.rows.forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) HorizontalDivider()
            FlexBox(
                style = {
                    size(width = fillHorizontally(), height = wrapVertically())
                    padding(horizontal = 16, vertical = 14)
                },
                wrap = flexWrap(),
                alignItems = flexAlignItemsStart(),
                columnGap = 16,
                rowGap = 8
            ) {
                row.forEachIndexed { index, cell ->
                    Column(
                        style = {
                            size(
                                width = flexHorizontally(
                                    grow = 1f,
                                    basis = flexBasisFixed(table.columns[index].basis)
                                ),
                                height = wrapVertically()
                            )
                        },
                        arrangement = arrangeVerticallySpacedBy(2)
                    ) {
                        if (index > 0) {
                            SimpleText(
                                text = table.columns[index].title,
                                typography = typographyLabelSmall(),
                                color = color(themeColorOnSurfaceVariant()),
                                style = { size(width = fillHorizontally(), height = wrapVertically()) }
                            )
                        }
                        SimpleText(
                            text = cell,
                            typography = if (index == 0) typographyTitleSmall() else typographyBodyMedium(),
                            fontWeight = if (index == 0) boldFontWeight() else null,
                            color = color(if (index == 0) themeColorPrimary() else themeColorOnSurface()),
                            style = { size(width = fillHorizontally(), height = wrapVertically()) }
                        )
                    }
                }
            }
        }
    }
}

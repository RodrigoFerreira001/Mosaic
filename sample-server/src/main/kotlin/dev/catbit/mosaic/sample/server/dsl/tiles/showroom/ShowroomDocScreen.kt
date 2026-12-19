package dev.catbit.mosaic.sample.server.dsl.tiles.showroom

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerLow
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeExtraLarge
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

const val DOC_ENTRY_BASIS = 560

class DocAction(val label: String, val destination: String, val data: Map<String, String>? = null)

class DocExample(
    val title: String,
    val intro: String,
    val code: String,
    val language: CodeViewerTileSchema.Language = CodeViewerTileSchema.Language.KOTLIN,
)

class DocEntry(
    val title: String,
    val text: String,
    val more: List<String> = emptyList(),
    val examples: List<DocExample> = emptyList(),
    val related: List<ShowroomRelation> = emptyList(),
    val code: String? = null,
    val language: CodeViewerTileSchema.Language = CodeViewerTileSchema.Language.KOTLIN,
    val callouts: List<Pair<ShowroomCalloutKind, String>> = emptyList(),
    val action: DocAction? = null,
    val sections: List<DocPageSection> = emptyList(),
)

class DocGroup(
    val iconName: String,
    val title: String,
    val description: String,
    val entries: List<DocEntry>,
)

fun TileSchemaBuilderScope.ShowroomDocEntryCard(entry: DocEntry, basis: Int = DOC_ENTRY_BASIS) {
    Column(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeExtraLarge()))
            background(color(themeColorSurfaceContainerLow()))
            padding(horizontal = 24, vertical = 24)
        },
        arrangement = arrangeVerticallySpacedBy(14)
    ) {
        SimpleText(
            text = entry.title,
            typography = typographyTitleLarge(),
            fontWeight = boldFontWeight(),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        SimpleText(
            text = entry.text,
            typography = typographyBodyLarge(),
            color = color(themeColorOnSurfaceVariant()),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        entry.more.forEach { paragraph ->
            SimpleText(
                text = paragraph,
                typography = typographyBodyLarge(),
                color = color(themeColorOnSurfaceVariant()),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
        }
        entry.callouts.forEach { (kind, text) -> ShowroomCallout(kind, text) }
        entry.code?.let { ShowroomDocCode(code = it, language = entry.language) }
        entry.examples.forEach { example ->
            SimpleText(
                text = example.title,
                typography = typographyTitleMedium(),
                fontWeight = boldFontWeight(),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
            SimpleText(
                text = example.intro,
                typography = typographyBodyLarge(),
                color = color(themeColorOnSurfaceVariant()),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
            ShowroomDocCode(code = example.code, language = example.language)
        }
        if (entry.related.isNotEmpty()) {
            SimpleText(
                text = "See it in the showroom",
                typography = typographyTitleMedium(),
                fontWeight = boldFontWeight(),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
            ShowroomRelatedCards(entry.related)
        }
        entry.action?.let { action ->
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

fun TileSchemaBuilderScope.ShowroomDocGroupSection(group: DocGroup, tone: HubTone) {
    Column(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        arrangement = arrangeVerticallySpacedBy(20)
    ) {
        ShowroomHubTitle(text = group.title, description = group.description, iconName = group.iconName, tone = tone)
        group.entries.forEach { ShowroomDocEntryCard(it) }
    }
}

fun TileSchemaBuilderScope.ShowroomDocScreenContent(
    eyebrow: String,
    iconName: String,
    title: String,
    text: String,
    groups: List<DocGroup>,
) {
    ShowroomHubHero(eyebrow = eyebrow, iconName = iconName, title = title, text = text)
    groups.forEachIndexed { index, group ->
        ShowroomDocGroupSection(group, HubTone.cycle(index))
    }
}

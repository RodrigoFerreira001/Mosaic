package dev.catbit.mosaic.sample.server.endpoints.screen.screens.docs

import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.testingHubGroups
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocEntry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocGroup
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocHubGroup
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPage
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.docPageSlug
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.firstSentence
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms.mechanismGroups
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.colorsPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.componentAppearancePage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.dynamicThemePage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.glassRecipePage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.groupedListRecipePage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.heroRecipePage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.productCardRecipePage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.statusPillRecipePage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.transitionsPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.typographyPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.visibilityPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.anatomyPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.backgroundPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.blurPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.borderPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.clickPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.insetsPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.positionPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.ratioPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.shadowPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.shapePage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.sizePage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.spacingPage
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.transformPage

private const val STYLE_HUB = "Style"
private const val MECHANISMS_HUB = "Mechanisms"

private fun DocEntry.toPage(group: DocGroup) = DocPage(
    id = docPageSlug("mechanisms", title),
    hubTitle = MECHANISMS_HUB,
    groupTitle = group.title,
    groupIcon = group.iconName,
    title = title,
    summary = text.firstSentence(),
    sections = sections.ifEmpty { null } ?: listOfNotNull(
        DocPageSection(title = "What it is", paragraphs = listOf(text) + more),
        if (examples.isNotEmpty() || code != null) {
            DocPageSection(
                title = "In practice",
                examples = (code?.let { listOf(DocExample(title = "Shape", intro = "", code = it, language = language)) }.orEmpty()) + examples
            )
        } else null,
        if (callouts.isNotEmpty()) DocPageSection(title = "Good to know", callouts = callouts) else null,
    ),
    related = related,
    action = action,
)

val styleHubGroups: List<DocHubGroup> = listOf(
    DocHubGroup("format_shapes", "Anatomy", "What a style block is and the fixed order the client applies it in.", listOf(anatomyPage)),
    DocHubGroup(
        "space_dashboard", "Layout", "How big a tile is, how it shares space, how far it sits from its neighbors and where it lands in its parent.",
        listOf(sizePage, spacingPage, positionPage, ratioPage, insetsPage)
    ),
    DocHubGroup(
        "palette", "Appearance", "The fill, the shape, the line and the depth of a tile.",
        listOf(backgroundPage, shapePage, borderPage, shadowPage)
    ),
    DocHubGroup(
        "blur_on", "Effects", "Blur, opacity, transforms and the tap target.",
        listOf(blurPage, transformPage, clickPage)
    ),
    DocHubGroup("touch_app", "Behavior", "What a tile does over time and how screens change.", listOf(visibilityPage, transitionsPage)),
    DocHubGroup("brush", "Theme", "Color roles, type, component appearance and swapping the theme at runtime.", listOf(colorsPage, typographyPage, componentAppearancePage, dynamicThemePage)),
    DocHubGroup(
        "auto_awesome", "Recipes", "Small compositions that put several fields to work together, each with the ingredients, the edge cases and the code.",
        listOf(productCardRecipePage, heroRecipePage, groupedListRecipePage, statusPillRecipePage, glassRecipePage)
    ),
)

val mechanismHubGroups: List<DocHubGroup> = mechanismGroups.map { group ->
    DocHubGroup(group.iconName, group.title, group.description, group.entries.map { it.toPage(group) })
}

val docPagesById: Map<String, DocPage> =
    (styleHubGroups + mechanismHubGroups + testingHubGroups).flatMap { it.pages }.associateBy { it.id }

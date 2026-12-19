package dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing

import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocHubGroup
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPage
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageLink
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocTable
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocTableColumn
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocVariant
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.docPageSlug

const val TESTING_HUB = "testing"

enum class TestingGroup(val iconName: String, val title: String, val description: String) {
    StartHere("flag", "Start here", "What the module is, how to set it up, and the traps worth knowing before the first test."),
    DrivingTheApp("play_circle", "Driving the app", "Start a session against your server, find tiles by id, click and type, and read where the app went."),
    SimulatedDevice("devices", "The simulated device", "The screen, the network and the resources the client runs on, all in virtual time."),
    Observing("visibility", "Observing", "What the app sent, what ran, what it saved and how it looks."),
    WithoutTheApp("rule", "Without the app", "Checks that need no session: screens validated on the JVM, and one renderer drawn alone."),
    Extending("extension", "Extending", "Testing your own tiles, events and triggers."),
}

fun testingPage(
    group: TestingGroup,
    title: String,
    summary: String,
    sections: List<DocPageSection>,
    links: List<DocPageLink> = emptyList(),
) = DocPage(
    id = testingPageId(title),
    hubTitle = "Testing",
    groupTitle = group.title,
    groupIcon = group.iconName,
    title = title,
    summary = summary,
    sections = sections,
    pageLinks = links,
)

fun testingPageId(title: String) = docPageSlug(TESTING_HUB, title)

fun testingLink(title: String) = DocPageLink(pageId = testingPageId(title), title = title)

fun snippet(id: String): String = testingSnippets[id] ?: error("No testing snippet '$id'. Run sample-server/tools/generate_testing_snippets.py")

fun paragraphs(title: String, vararg text: String) = DocPageSection(title = title, paragraphs = text.toList())

fun reference(
    title: String,
    intro: String? = null,
    vararg rows: List<String>,
    headers: List<String> = listOf("Member", "Default", "What it does"),
) = DocPageSection(
    title = title,
    paragraphs = listOfNotNull(intro),
    table = DocTable(
        columns = listOf(DocTableColumn(headers[0], 230), DocTableColumn(headers[1], 150), DocTableColumn(headers[2], 320)),
        rows = rows.toList(),
    ),
)

fun described(title: String, intro: String? = null, headers: Pair<String, String>, vararg rows: Pair<String, String>) = DocPageSection(
    title = title,
    paragraphs = listOfNotNull(intro),
    table = DocTable(
        columns = listOf(DocTableColumn(headers.first, 260), DocTableColumn(headers.second, 440)),
        rows = rows.map { listOf(it.first, it.second) },
    ),
)

fun fields(title: String, intro: String? = null, vararg rows: List<String>) = DocPageSection(
    title = title,
    paragraphs = listOfNotNull(intro),
    table = DocTable(
        columns = listOf(DocTableColumn("Field", 200), DocTableColumn("Type", 170), DocTableColumn("Meaning", 330)),
        rows = rows.toList(),
    ),
)

fun member(title: String, text: String, snippetId: String) = DocVariant(title = title, text = text, code = snippet(snippetId))

fun members(title: String, intro: String? = null, vararg cards: DocVariant) =
    DocPageSection(title = title, paragraphs = listOfNotNull(intro), variants = cards.toList())

fun example(title: String, intro: String, snippetId: String) = DocExample(title = title, intro = intro, code = snippet(snippetId))

fun output(title: String, intro: String, text: String) =
    DocExample(title = title, intro = intro, code = text, language = CodeViewerTileSchema.Language.DEFAULT)

fun outputSection(title: String, paragraphs: List<String>, output: DocExample) =
    DocPageSection(title = title, paragraphs = paragraphs, examples = listOf(output))

fun goodToKnow(vararg callouts: Pair<ShowroomCalloutKind, String>) = DocPageSection(title = "Good to know", callouts = callouts.toList())

val testingPages: List<DocPage> by lazy {
    listOf(
        overviewPage,
        pitfallsPage,
        sessionPage,
        serversPage,
        tilesPage,
        testTagsPage,
        deviceProfilePage,
        networkProfilePage,
        deviceResourcesPage,
        requestsPage,
        timelinePage,
        savedDataPage,
        goldensPage,
        validationPage,
        rendererAlonePage,
        customComponentsPage,
    )
}

val testingHubGroups: List<DocHubGroup> by lazy {
    TestingGroup.entries.mapNotNull { group ->
        testingPages.filter { it.groupTitle == group.title }
            .takeIf { it.isNotEmpty() }
            ?.let { DocHubGroup(group.iconName, group.title, group.description, it) }
    }
}

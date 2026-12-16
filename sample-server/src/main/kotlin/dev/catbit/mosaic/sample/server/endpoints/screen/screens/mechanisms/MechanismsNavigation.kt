package dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms

import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocAction
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocEntry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.table

private val plainText = CodeViewerTileSchema.Language.DEFAULT

internal fun navigationMechanismEntries() = listOf(
    navigatorsEntry(),
    deepLinksEntry(),
    boundSelectionEntry(),
    browserEntry(),
    restorationEntry(),
    linkHandlerEntry(),
)

private fun navigatorsEntry() = DocEntry(
    title = "NavigatorsHolder and ScreenExtrasHolder",
    text = "Two Koin singles that let an event navigate any back stack by name, and let a screen open without waiting for its graph.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A back stack really exists only near the top of the Compose tree, but Navigate, NavigateUp and NavigateClearingStack run in event chains far from it. NavigatorsHolder is the lookup table that closes the gap: a NavigationController by navigatorId.",
                "MosaicApplication registers the root back stack under the id root. A container tile that hosts its own graph, as NestedNavigationGraph does, registers its back stack under the navigatorId the author chose.",
                "ScreenExtrasHolder caches the initial and failure tiles, the events and the transitions of every graph entry as soon as the graph is known, so the arrival of the graph and the opening of a screen are independent. Extras are kept per navigator, so two graphs can declare an entry with the same screen id without overwriting each other.",
            ),
        ),
        DocPageSection(
            title = "What each one holds",
            table = table(
                "Holder" to 3, "Key" to 3, "Holds" to 4,
                rows = listOf(
                    listOf("NavigatorsHolder", "navigatorId", "The NavigationController of that back stack. root is the app's own."),
                    listOf("ScreenExtrasHolder", "navigator, then screen id", "Initial and failure tiles, events and transitions of each graph entry."),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Navigate to a navigatorId nobody registered fails. The Navigate page of the events section shows the failure.",
                ShowroomCalloutKind.INFO to "A push creates a new entry with its own instance id, so two pushes of the same screen are two entries with their own state.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("Navigate", ShowroomKind.EVENT, "Pushes on a navigator chosen by navigatorId."),
        ShowroomRelation("NestedNavigationGraph", ShowroomKind.TILE, "Registers a navigator of its own."),
    ),
)

private fun deepLinksEntry() = DocEntry(
    title = "Deep links",
    text = "A graph entry declares the URLs that open it. The parent steps form the back stack that is built for the link, and the target comes last.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A deep link is a pattern plus a list of steps. The steps before the last build a synthetic back stack, and the last one is the screen shown, receiving every captured argument. A step can name a nested navigator, and its screens are held until that navigator exists.",
                "A link received while the app runs replaces the whole navigator tree. A link that matches nothing leaves the app where it is.",
            ),
        ),
        DocPageSection(
            title = "How a link is matched",
            table = table(
                "Rule" to 3, "What happens" to 7,
                rows = listOf(
                    listOf("Parts", "Path parts and query parts, each a literal or a {name} or {name:type} placeholder. A placeholder must be a whole segment or a whole query value, otherwise the text is a literal."),
                    listOf("Types", "string, int, long, double and boolean. A value that does not parse as the type does not match. A pattern with an unknown type is ignored."),
                    listOf("Which wins", "The pattern with the most literal parts, then the one with the most captured arguments, then the one declared first."),
                    listOf("Query keys", "Matched by name, in any order."),
                    listOf("No match", "Nothing changes."),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: the synthetic back stack",
            paragraphs = listOf(
                "This page is a deep link: docs/{page} with the steps home and the page. Open http://localhost:5080/#/docs/mechanisms_datamailer in a new tab and press Back inside the app: it lands on the home screen, the step that was built before the target.",
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "The sample server declares these links: home, home/events, tiles/{event}, events/{event}, pagination, lab, lab/a, lab/b/detail and docs/{page}.",
            ),
            examples = listOf(
                DocExample(
                    title = "Declaring and opening links",
                    intro = "The declaration is on the server, the opening depends on the platform.",
                    code = """
                        deepLink("tiles/{event}")
                        deepLink("lab/b/detail")

                        Android  adb shell am start -a android.intent.action.VIEW -d "mosaic://sample/tiles/Button" dev.catbit.mosaic.sample
                        iOS      xcrun simctl openurl booted "mosaic://sample/tiles/Button"
                        Desktop  ./gradlew :sample-client:desktopApp:run --args="tiles/Button"
                        App      MosaicApplication(navigationConfig = MosaicNavigationConfig(initialDeepLink = ..., deepLinks = flow))
                    """.trimIndent(),
                    language = plainText,
                ),
            ),
        ),
    ),
    related = listOf(
    ),
)

private fun boundSelectionEntry() = DocEntry(
    title = "Navigation-bound selection",
    text = "The items of a navigation tile can stand for a screen, so the highlight follows the real back stack instead of a value set by hand.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Items of NavigationBar, ShortNavigationBar, NavigationRail, WideNavigationRail, Tabs and NavigationDrawerItem may declare a screenId and a navigatorId. With items bound, the back stack of each item's navigator is read from the top down, and the first screen that belongs to an item decides which one is highlighted. That is why the highlight tracks deep links, the address bar, restoration and Back.",
                "Without any bound item the local selectedItemId is used, untouched.",
            ),
        ),
        DocPageSection(
            title = "The rules",
            table = table(
                "Situation" to 4, "Highlight" to 6,
                rows = listOf(
                    listOf("A detail pushed over a tab, that belongs to no item", "The tab below it stays highlighted."),
                    listOf("No screen of any stack belongs to an item", "selectedItemId applies."),
                    listOf("A lone item that stands for a screen", "Selected while that screen is on top of its navigator, and not selected while a screen of no item is on top, because it has no siblings to remember."),
                    listOf("An item with no screenId", "The local behavior, untouched."),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "The navigation lab is the live demo: tabs, a rail and a bar whose highlight follows the stack.",
            ),
        ),
    ),
    action = DocAction("Open the navigation lab", "navigationLab"),
    related = listOf(
        ShowroomRelation("NavigationBar", ShowroomKind.TILE, "Items take screenId and navigatorId."),
        ShowroomRelation("Tabs", ShowroomKind.TILE, "Same."),
    ),
)

private fun browserEntry() = DocEntry(
    title = "Browser navigation (web)",
    text = "On the web the URL fragment is the current location, and the two history modes decide how Back and Forward use it.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Every settled change of the navigator tree is written as the fragment of the address: a declared deep link with its values filled in, or a reserved ~/ form for a place no link describes. A change that comes from the browser, such as Back, Forward or an edited address, is applied to the tree without being written back, except to normalize the address or to restore it when it matched no location.",
                "Dialogs and sheets never change the URL.",
            ),
        ),
        DocPageSection(
            title = "The two modes",
            table = table(
                "" to 2, "Hierarchical (default)" to 4, "Chronological" to 4,
                rows = listOf(
                    listOf("History", "Exactly two entries of its own: base and the current top. The location is written over the top.", "Every location change is a new entry."),
                    listOf("Back", "Lands on base, which becomes go up: it pops the innermost navigator that can pop. When nothing can, the browser leaves the page.", "Applies the previous location from history."),
                    listOf("An edited address", "Normalized, and a leftover top entry is handled like Back, so Back never stops on it.", "Applied to the tree, like any change that comes from the browser."),
                ),
            ),
            examples = listOf(
                DocExample(
                    title = "Choosing the mode and the address forms",
                    intro = "The mode is set once, at startup.",
                    code = """
                        Hierarchical   MosaicNavigationConfig(browserMode = BrowserNavigationMode.Hierarchical)
                        Chronological  MosaicNavigationConfig(browserMode = BrowserNavigationMode.Chronological)
                        Address bar    #tiles/Button   #home/events   #~/<encoded location>
                        Try it         http://localhost:5080/?browserMode=chronological#tiles/Button
                    """.trimIndent(),
                    language = plainText,
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "The behaviour of both modes was read from the KDoc of BrowserNavigationBinder. Browser history cannot be shown inside a page, so there is no demo on this page.",
            ),
        ),
    ),
    related = listOf(
    ),
)

private fun restorationEntry() = DocEntry(
    title = "Restoration",
    text = "After the process is killed or the page reloads, the whole navigator tree comes back, with each entry's arguments.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Every restored screen loads again from its id and arguments and runs its initial events as if just opened, which is what refills what was not restored. NavigationStateStore keeps the encoded tree: in memory by default, which is enough on Android and Desktop because their own saved state covers recreation, and in sessionStorage on the web, per tab. Replace it with a Koin binding of your own in additionalKoinModule.",
            ),
        ),
        DocPageSection(
            title = "What comes back and what does not",
            table = table(
                "Restored" to 5, "Not restored" to 5,
                rows = listOf(
                    listOf("Screens and their arguments", "ScreenDataHolder, except the navigation arguments"),
                    listOf("Nested stacks", "DataMailer"),
                    listOf("Entry identities", "ApplicationDataHolder"),
                    listOf("Content, by the screen's initial events", "Typed text and scroll position"),
                ),
            ),
        ),
        DocPageSection(
            title = "Which tree wins at startup",
            table = table(
                "At startup" to 5, "Starts from" to 5,
                rows = listOf(
                    listOf("A link that resolves to the stored location", "The stored tree, because the link was only the way back in."),
                    listOf("Any other link that resolves", "The link's tree."),
                    listOf("No link, or a link that matches nothing", "The stored tree."),
                    listOf("Nothing stored", "The start entry of the graph."),
                    listOf("A stored tree that cannot be decoded", "Discarded and logged."),
                    listOf("Stored entries whose screen is no longer declared", "Dropped and logged. A tree left with no root entry is discarded."),
                ),
            ),
            paragraphs = listOf(
                "On the web the key is mosaic.navigation.<applicationId> in sessionStorage. Try it: open a page of this showroom, reload the tab, and the same page opens again.",
            ),
        ),
    ),
    related = listOf(
    ),
)

private fun linkHandlerEntry() = DocEntry(
    title = "NavigationLinkHandler",
    text = "Turns a deep link into the navigator tree it opens, at startup and while the app runs.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "At cold start it turns the initial link into the root stack the first NavDisplay is built from, and parks the nested steps until their navigators exist. While the app runs, receive replaces the whole tree with the route of the link. Third-party code pushes a link in with get<NavigationLinkHandler>().",
            ),
        ),
        DocPageSection(
            title = "What it does with a link",
            table = table(
                "Link" to 4, "Result" to 6,
                rows = listOf(
                    listOf("Usable, at cold start", "Becomes the root stack."),
                    listOf("Usable, while the app runs", "Replaces the whole tree."),
                    listOf("Arrives before the root navigator exists", "Held until it does."),
                    listOf("Not a usable deep link", "Logged and ignored. Nothing changes."),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "Matching supports literals, {name}, typed parameters ({name:int}, long, double, boolean) and query keys in any order. The rules are on the page of deep links.",
            ),
        ),
    ),
    related = listOf(
    ),
)

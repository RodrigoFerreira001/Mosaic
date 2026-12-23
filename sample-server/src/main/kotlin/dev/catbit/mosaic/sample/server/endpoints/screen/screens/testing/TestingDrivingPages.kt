package dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocTable
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocTableColumn
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind.INFO
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind.TIP
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind.WARNING

val sessionPage = testingPage(
    group = TestingGroup.DrivingTheApp,
    title = "The session",
    summary = "mosaicTest and the session it opens: starting the app, waiting, virtual time, navigation, deep links and the options the client is built with.",
    sections = listOf(
        paragraphs(
            "What a session is",
            "mosaicTest(server, device, network, resources, options) { ... } runs its block against a freshly started client and releases everything when the block ends, also when it throws. Inside the block, this is a MosaicTestSession: every verb on this page is a member of it.",
            "The app is not started until start() is called, so a test can seed saved data first. Interactions run the client's real handlers and wait until Compose is idle, but they never move the virtual clock: a request delayed by the network profile stays pending until advanceTimeBy or waitForIdle.",
        ),
        reference(
            "mosaicTest parameters",
            null,
            listOf("server", "required", "The backend the client talks to: ktorServer, lambdaServer or your own MosaicTestServer. The session closes it when it ends. See Servers."),
            listOf("device", "DeviceProfile.phone()", "Screen size, density, font scale, dark mode, locale and platform headers. See Device profile."),
            listOf("network", "NetworkProfile.wifi", "Latency, bandwidth, offline and failure rate, in virtual time. See Network profile."),
            listOf("resources", "DeviceResources()", "Disk quota, denied permissions, camera and connectivity. See Device resources."),
            listOf("options", "MosaicTestOptions()", "Custom definitions, Koin bindings, drawables, the initial deep link and the idle timeout. See the card below."),
            listOf("block", "required", "The test, with the session as receiver."),
        ),
        reference(
            "Starting and waiting",
            "The verbs that start the app and let it run. Each one returns only when Compose is idle.",
            listOf("start(waitForIdle)", "waitForIdle = true", "Mounts MosaicApplication, which asks for /version and then /initialGraph, and returns once the first screen is shown and, with waitForIdle, every event it started has settled. When the app gives up starting it returns on the client's failure screen, with currentScreen null, as soon as its Try again button is enabled, whatever the cause: no network, an error answer, a disk quota too small for the client's caches. Calling it twice throws \"The session has already started\"."),
            listOf("waitForIdle()", "—", "Waits until nothing changes: no request being answered, no event running and Compose idle. Pending network waits (latency, transfer, timeouts) are jumped one at a time, earliest first. A time event's wait is never jumped, so a StartTimeLoop that never ends does not keep it busy. Fails after options.idleTimeoutMillis of real time, listing the events still running and the requests."),
            listOf("waitUntil(description, timeoutMillis, condition)", "timeoutMillis = options.idleTimeoutMillis", "Calls waitForIdle and checks condition until it holds; fails after timeoutMillis of real time naming description and printing the timeline. For what waitForIdle cannot see coming, such as work a custom runner does in real time. It does not move virtual time."),
            listOf("advanceTimeBy(millis)", "—", "Lets the app reach the point where it only waits on time, then moves the virtual clock and Compose's frame clock forward by millis, from one pending wait to the next, network and time events alike, letting the app settle after each one, so a countdown's next tick is timed from the previous one. It is the only way StartCountdownTimer and StartTimeLoop move. Waits due later stay pending. Each wait passed costs about 0.2 s of real time: a 60-tick countdown took 13.5 s."),
            listOf("clock", "—", "The VirtualClock: clock.now is the virtual time in milliseconds since the session began, clock.pendingWaits how many waits are pending."),
        ),
        members(
            "Starting and waiting, in code",
            null,
            member("start", "Before start() there is no screen. start() returns with the first screen shown; the client's own requests come first: /version, /initialGraph, then the screen.", "session/start"),
            member("Virtual time", "On 3G a request takes 400 ms of latency plus its transfer time. advanceTimeBy(100) leaves the order pending; waitForIdle() jumps to the end of every wait and lets the navigation that follows run.", "session/virtual-time"),
            member("A countdown", "StartCountdownTimer from 300 ms in steps of 100 ms ticks at once on the click, then waits on the virtual clock. waitForIdle() leaves it there; advanceTimeBy(150) gives the second tick, and the next 150 ms the third tick and OnTimeFinish.", "session/countdown"),
        ),
        reference(
            "Navigation",
            null,
            listOf("currentScreen", "null before the first screen", "Id of the screen on top of the root navigator."),
            listOf("backStack", "—", "Screen ids of the root navigator, bottom first."),
            listOf("backStack(navigatorId)", "—", "Screen ids of a nested graph's navigator, bottom first; an empty list when no navigator has that id."),
            listOf("back()", "—", "Pops the innermost navigator that can pop, as the system back gesture does. Returns false when nothing could be popped (the root screen of the app)."),
            listOf("openDeepLink(link)", "—", "Delivers link the way a link received while the app runs is: it goes through the graph's deep links, and the arguments it captures reach the screen request as query parameters."),
            listOf("clickText(text, substring)", "substring = false", "Clicks the one clickable node that shows text, for client UI that is not a tile and so has no id, such as the failure screen's \"Try again\". Fails when no node, or more than one, shows it, listing the texts on screen."),
        ),
        members(
            "Navigation, in code",
            null,
            member("Nested navigators, back and deep links", "The home screen hosts a nested graph with navigator \"tabs\". back() pops that navigator first; the deep link pushes product on the root navigator with the id it captured; at the root, back() returns false.", "session/navigation"),
        ),
        reference(
            "Changing the device and the network while the app runs",
            null,
            listOf("device", "the device parameter", "Assign a new DeviceProfile and the app lays out for it, keeping its state. The locale and the screen headers of the next requests follow it. rotate() is device = device.rotated()."),
            listOf("network", "the network parameter", "Assign a new NetworkProfile; requests sent from then on use it. Assigning restarts the failure draws from the new profile's seed."),
            listOf("resources", "—", "Disk quota, permissions, camera and connectivity, changed in place. See Device resources."),
        ),
        fields(
            "MosaicTestOptions",
            "What the session's client is built with, beyond the device, network and resources. Its extension points are the ones mosaicDependencyInjectionConfig offers an app.",
            listOf("tileDefinitions", "List<TileDefinition>", "Custom tile definitions, merged with the built-in ones. Default: none."),
            listOf("eventDefinitions", "List<EventDefinition>", "Custom event definitions, merged with the built-in ones. Default: none."),
            listOf("eventTriggerDefinitions", "List<EventTriggerDefinition>", "Custom trigger definitions, merged with the built-in ones. Default: none."),
            listOf("additionalSerializersModule", "SerializersModule", "Extra serializers for custom field types. Default: empty."),
            listOf("additionalKoinModule", "Module?", "Extra Koin bindings a custom renderer or runner needs. It is loaded before the session's own bindings (HTTP client, file system, database, permissions, camera, observer), which always win. Default: null."),
            listOf("drawableResources", "Map<String, DrawableResource>", "Names an Image tile's resourceName resolves to, as in the app. Default: empty."),
            listOf("initialDeepLink", "String?", "Link the app opens on start, as MosaicNavigationConfig.initialDeepLink. Default: null."),
            listOf("idleTimeoutMillis", "Long", "Real milliseconds waitForIdle (and start) wait for the app to settle before failing, measured on the monotonic clock, so a jump of the wall clock (waking from sleep, a clock adjustment) does not expire them. Default: 15000."),
        ),
        outputSection(
            title = "When the app never settles",
            paragraphs = listOf(
                "A route that never answers keeps the request, and the event that sent it, running. waitForIdle fails after idleTimeoutMillis of real time with this message, from a run with idleTimeoutMillis = 5000:",
            ),
            output = output("Failure message", "", IDLE_TIMEOUT_OUTPUT),
        ),
        goodToKnow(
            INFO to "The client waits one second of real time before its first request, the splash delay in MosaicApplicationStateHolder. start() includes it.",
            INFO to "Seed saved data before start(): seedPlainData and seedSegmentedData after start() throw \"Seed data before start()\". See Saved data and lifecycle.",
            WARNING to "Assert after waitForIdle(). click() only performs the gesture: the events it starts, and their requests, finish during the next waitForIdle() or advanceTimeBy().",
            TIP to "Give every event you assert on an explicit id. Timeline steps and attribution use ids, and generated ids change on every build.",
        ),
    ),
    links = listOf(testingLink("Servers"), testingLink("Tiles and items"), testingLink("Network profile")),
)

val serversPage = testingPage(
    group = TestingGroup.DrivingTheApp,
    title = "Servers",
    summary = "The backend a session talks to: your Ktor module with ktorServer, DSL lambdas with lambdaServer, or any MosaicTestServer of your own.",
    sections = listOf(
        paragraphs(
            "How requests reach the server",
            "The client's HTTP engine is an in-memory transport. Every request the client makes, its own (/version, /initialGraph, /screens/{id}) and the ones events send (SendNetworkRequest, downloads, uploads), is handed to the server as a TestRequest with the raw body, after the network profile's latency and transfer time. Nothing listens on a port.",
            "One server answers every host: https://api.example.com/orders and https://cdn.example.com/orders both reach it with the path /orders, which is how one server answers screens and the API calls a screen makes. The request also carries the host, so two services that share a path can still be told apart: lambdaServer's route takes a host, and ktorServer receives it as the Host header, so Ktor's host(...) routing works.",
        ),
        reference(
            "ktorServer",
            "ktorServer(module) runs your Ktor application module in process with Ktor's TestApplication: real routing, real plugins and real JSON.",
            listOf("module", "required", "The Application module to run, typically the one your backend ships: ktorServer { module() } or ktorServer(Application::module)."),
            listOf("Start and stop", "—", "The application starts on the first request and stops when the session closes the server."),
            listOf("Matched", "—", "A request counts as matched when Ktor's routing resolved a route for it and the answer is not 404. A route like screens/{id} that answers 404 for an unknown id counts as unmatched."),
            listOf("Headers", "—", "Every request header is forwarded. Content-Type and Content-Length come from the body, and Host is the host of the URL the client called, mosaic.test for the client's own requests."),
            listOf("Redirects", "—", "The adapter does not follow redirects: the client receives the 3xx answer the module gave."),
        ),
        members(
            "ktorServer, in code",
            null,
            member("Your module", "A module with no /version route still starts the app: the client records the request as unmatched and goes on to the graph.", "servers/ktor"),
            member("The server alone", "A MosaicTestServer can also be called without a session. The showroom checks its own screens this way.", "servers/ktor-showroom"),
            member("Two services with the same path", "api.example.com/orders and cdn.example.com/orders both reach the server as /orders, each with its own host. A lambda route with host = \"cdn.example.com\" answers only the CDN, the route without a host the rest; a Ktor module tells them apart with host(...). The client's own requests have the host mosaic.test.", "servers/host"),
        ),
        reference(
            "lambdaServer",
            "lambdaServer(serializer) { ... } answers from lambdas, for screens built with the mosaic-server DSL and no Ktor application.",
            listOf("graph { request -> }", "none", "Answers GET /initialGraph. Without it, the graph request is unmatched and the app starts on its failure screen."),
            listOf("version { request -> }", "VersionResponse(version = 1)", "Answers GET /version. The client drops its screen and graph caches when the version grows."),
            listOf("screen(id) { request -> }", "—", "Answers GET and POST /screens/{id}. The lambda receives the TestRequest, so it can read the x-mosaic-* headers and the query a Navigate or a deep link sent."),
            listOf("route(method, path, host) { request -> }", "host = null", "Answers method and path with the TestResponse it returns, for the requests a screen's own events send. The path is matched exactly, without the query. With a host the route answers only requests to that host; without one it answers any host, and a route for the request's host wins. Routes are checked first, before the graph, version and screens."),
            listOf("serializer", "MosaicSerializer()", "Encodes the graph, version and screens. Pass the backend's serializer when it registers custom schemas."),
            listOf("Anything else", "—", "A request no handler matches gets a 404 with the text \"No handler for <METHOD> <path>\" and is recorded as unmatched."),
        ),
        members(
            "lambdaServer, in code",
            null,
            member("Routes, screens and an unmatched request", "The screen lambda reads the dark mode header; the prices route reads the query. The stock request has no route: it is answered 404, recorded as unmatched, and SendNetworkRequest fires OnStart then OnFailure.", "servers/lambda"),
        ),
        members(
            "Your own server",
            "Implement MosaicTestServer to back a session with anything that turns a TestRequest into a TestResponse: recorded JSON, a proxy to a backend under test, or a test double.",
            member("A recorded server", "The answers are encoded once with the same serializer the client decodes with.", "servers/custom"),
        ),
        reference(
            "MosaicTestServer",
            null,
            listOf("handle(request)", "required", "Answers one request. Called from the client's IO threads, possibly concurrently."),
            listOf("close()", "does nothing", "Releases what the server started. The session calls it when it ends; a closed server may be started again by the next handle."),
        ),
        fields(
            "TestRequest",
            "One request as the server sees it.",
            listOf("method", "String", "HTTP method, upper case: GET, POST…"),
            listOf("path", "String", "Path of the request, always starting with /. The host is not part of it."),
            listOf("host", "String?", "Host of the URL the client called: api.example.com, or mosaic.test for the client's own requests. null only for a TestRequest built by hand without one."),
            listOf("query", "Map<String, List<String>>", "Query parameters, each with every value it was sent with."),
            listOf("headers", "Map<String, List<String>>", "Request headers, names in lower case, including every x-mosaic-* header."),
            listOf("body", "ByteArray?", "Raw body, null when the request had none."),
            listOf("bodyText", "String?", "The body decoded as UTF-8."),
            listOf("header(name)", "String?", "First value of a header, case-insensitive; null when absent."),
            listOf("queryParameter(name)", "String?", "First value of a query parameter; null when absent."),
        ),
        fields(
            "TestResponse",
            "What a server answers.",
            listOf("status", "Int", "HTTP status code."),
            listOf("body", "ByteArray", "Raw body."),
            listOf("contentType", "String?", "Content-Type header. Default: application/json; null for none."),
            listOf("headers", "Map<String, String>", "Extra response headers. Default: none."),
            listOf("matched", "Boolean", "Whether the server had a handler. Default: true. false records the request as unmatched."),
            listOf("TestResponse.json(json, status)", "factory", "A JSON response; status defaults to 200."),
            listOf("TestResponse.unmatched(request)", "factory", "The 404 text/plain answer with matched = false that the built-in servers give."),
        ),
        goodToKnow(
            WARNING to "Time inside a Ktor module is real. A delay in a route takes real time; only the network profile and the client's timeouts are virtual. See Pitfalls and limitations.",
            INFO to "Every request carries the session's device in its x-mosaic-* headers, so a backend that answers per platform, size or locale can be tested on each. See Device profile.",
        ),
    ),
    links = listOf(testingLink("The session"), testingLink("Requests"), testingLink("Device profile")),
)

val tilesPage = testingPage(
    group = TestingGroup.DrivingTheApp,
    title = "Tiles and items",
    summary = "Finding a tile or an item by the id the server declared, asserting what it shows and acting on it like a user.",
    sections = listOf(
        paragraphs(
            "Finding tiles",
            "tile(id) returns a MosaicTile for the tile whose id the server declared; item(tileId, itemId) one for an item of a tile, such as a navigation bar entry or a tab. They are found by the test tag the client's renderers give them (see Test tags).",
            "Nothing is looked up until a verb runs, so the same handle can be kept across a navigation. Every verb looks the tile up again on the screen as it is at that moment.",
        ),
        outputSection(
            title = "When the tile is not there",
            paragraphs = listOf(
                "A verb on a tile that is not on screen fails naming the screen and listing the ids that are, including mosaic::root, the id the client gives every screen's root tile. A tile id that matches more than one node fails with \"matches N nodes; tile ids must be unique on a screen\". From a run:",
            ),
            output = output("Failure messages", "", TILE_NOT_ON_SCREEN_OUTPUT + "\n\n" + ITEM_NOT_ON_SCREEN_OUTPUT),
        ),
        reference(
            "Reading a tile",
            "Every assertion returns the same MosaicTile, so they chain.",
            listOf("exists", "—", "Whether the tile is on screen now, visible or not."),
            listOf("texts", "—", "Every text the tile shows, its own and its children's, text fields included, in layout order. Fails when the tile is not on screen."),
            listOf("assertExists()", "—", "Fails unless the tile is on screen."),
            listOf("assertDoesNotExist()", "—", "Fails if the tile is on screen. A tile with visibility gone() is not on screen."),
            listOf("assertVisible()", "—", "Fails unless the tile is on screen and displayed: not invisible(), not clipped away, not scrolled out."),
            listOf("assertHidden()", "—", "Fails if the tile is displayed. A tile that is not on screen at all counts as hidden."),
            listOf("assertText(expected, substring)", "substring = false", "Fails unless one of texts equals expected or, with substring, contains it. The message lists the texts found."),
            listOf("assertEnabled() / assertDisabled()", "—", "Reads the first clickable node inside the tile (the tile itself when it is one; text fields are clickable too) and checks its disabled state."),
        ),
        members(
            "Reading, in code",
            null,
            member("The screen under test", "A scrollable form with an invisible tile, a gone tile, a disabled button, a long-press target and a footer below the fold.", "tiles/server"),
            member("Assertions", "invisible() keeps the tile on screen but hidden; gone() removes it, so it both does not exist and counts as hidden.", "tiles/assertions"),
        ),
        described(
            "Acting on a tile",
            "Interactions run the real Compose input handlers and wait until Compose is idle. They do not move the virtual clock.",
            headers = "Member" to "What it does",
            "click()" to "Taps the center of the tile.",
            "longPress()" to "Long-presses the center of the tile.",
            "type(text)" to "Types into the tile's text field, the tile itself or the first field inside it, after what it already holds. Fails with \"has no text field to type into\" when there is none.",
            "clearText()" to "Clears that text field.",
            "scrollTo()" to "Scrolls the containers around the tile until it is in view.",
            "swipeUp() / swipeDown() / swipeLeft() / swipeRight()" to "Swipes across the tile. Swiping up scrolls its content down; swiping down scrolls it up, or pulls to refresh.",
            "capture() / assertMatchesGolden(name)" to "The tile as an image, and a golden comparison. See Screenshots and goldens.",
        ),
        members(
            "Acting, in code",
            null,
            member("Typing, long-pressing and scrolling", "type appends to what the field holds, and OnTextChanged sees the whole text. The footer exists before scrolling but is hidden; after scrollTo it is visible and the title scrolled out.", "tiles/gestures"),
            member("Items", "item(tileId, itemId) finds an item by the tag \"<tileId>/<itemId>\" its tile's renderer gives it. Clicking the Search entry fires the bar's OnNavigationBarItemClick for that item.", "tiles/items"),
        ),
        goodToKnow(
            WARNING to "click() taps the center of the tile like a finger. If another tile is drawn over it, that tile gets the tap. Children placed directly in a Screen overlap, so a screen with several tiles wraps them in a Column, as every sample here does.",
            TIP to "After an interaction, call waitForIdle() before asserting on what its events did: saved data, requests, navigation.",
            INFO to "Items of ButtonGroup and the link spans of RichText have no tag. Find them with clickText. See Test tags.",
        ),
    ),
    links = listOf(testingLink("Test tags"), testingLink("The session"), testingLink("Timeline")),
)

val testTagsPage = testingPage(
    group = TestingGroup.DrivingTheApp,
    title = "Test tags",
    summary = "Why every tile can be found by its id: the tags the client's renderers set, the items they tag, the two exceptions, and how a custom renderer joins in.",
    sections = listOf(
        paragraphs(
            "The rule",
            "Every renderer of the client gives the composable it draws a Compose test tag equal to the tile's id. That is how tile(id) finds what the server declared, without the test knowing how the tile is drawn. A tile without the tag cannot be found by tests even when it renders correctly, so the project treats a missing tag as an unfinished renderer.",
            "A tile that renders a list of items with ids of their own also tags each item with itemTestTag(tileId, itemId), which is \"<tileId>/<itemId>\". That tag is what item(tileId, itemId) looks for.",
        ),
        DocPageSection(
            title = "Tiles that tag their items",
            table = DocTable(
                columns = listOf(
                    DocTableColumn("Tile", 300),
                    DocTableColumn("Items, by the schema field", 400),
                ),
                rows = listOf(
                    listOf("Menu", "items"),
                    listOf("DropdownList", "options"),
                    listOf("Tabs", "tabItems"),
                    listOf("NavigationBar, ShortNavigationBar", "items"),
                    listOf("NavigationRail, WideNavigationRail", "items"),
                    listOf("SingleChoiceSegmentedButtonRow, MultiChoiceSegmentedButtonRow", "items"),
                    listOf("SplitButton", "items"),
                    listOf("FloatingActionButtonMenu", "items"),
                )
            ),
        ),
        described(
            "The exceptions",
            "Two kinds of item have no tag, because Compose gives no place to put one.",
            headers = "Item" to "Why it has no tag, and how to reach it",
            "ButtonGroup items" to "Material 3's clickableItem and toggleableItem take no modifier. item(\"sort\", \"oldest\").exists is false; click the item by its label with clickText.",
            "RichText links" to "A link is a range of the text, not a node of its own. Click it with clickText, or click the RichText tile.",
        ),
        members(
            "An untagged item, in code",
            null,
            member("clickText", "The sort ButtonGroup from Tiles and items: its items are not tagged, so the test clicks the label. clickText needs exactly one clickable node with that text.", "tags/untagged-items"),
        ),
        members(
            "Tagging a custom renderer",
            "A renderer of your own puts testTag(tileSchema.id) on its root modifier, right before styledWith, and itemTestTag(tileSchema.id, item.id) on each item. The Rating tile from Custom tiles, events and triggers does both.",
            member("The Rating renderer", "The root gets the tile's id, each star the item tag \"rating/star<n>\".", "custom/renderer"),
        ),
        goodToKnow(
            WARNING to "Ids must be unique on a screen: a tag that matches two nodes makes every verb on it fail. The title of a MEDIUM or LARGE TopAppBar, which Material draws twice, counts once: the copy hidden from accessibility is left out. Validation without a client checks it on the server (assertNoDuplicateIds).",
            INFO to "Tile ids generated by the DSL (randomId()) change on every build. Give an explicit id to every tile a test touches.",
        ),
    ),
    links = listOf(testingLink("Tiles and items"), testingLink("Custom tiles, events and triggers"), testingLink("Validation without a client")),
)

package dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind.INFO
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind.TIP
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind.WARNING

val pitfallsPage = testingPage(
    group = TestingGroup.StartHere,
    title = "Pitfalls and limitations",
    summary = "The traps a first test falls into, and what the module cannot do yet, each with the reason found in the code or in a run and the way around it.",
    sections = listOf(
        reference(
            "Pitfalls",
            "Behavior that is correct but surprising.",
            listOf("Asserting right after click()", "Assert after waitForIdle()", "click() only performs the gesture. The events it starts, and their requests, finish during the next waitForIdle() or advanceTimeBy()."),
            listOf("Navigate pushes at once", "Wait before reading the new screen", "backStack and currentScreen show the destination as soon as Navigate runs, while its screen request is still pending; its tiles appear only once the request completes. See the sample below."),
            listOf("Generated ids", "Give asserted tiles and events an id", "randomId() changes on every build, so steps, attribution and tile(id) need explicit ids. The graph entry's default GetScreen and ChangeScreenState have fixed ids: <screenId>::getScreen and <screenId>::changeScreenState."),
            listOf("Tiles placed directly in a Screen overlap", "Wrap them in a Column", "click() taps the center of a tile, and a tile drawn over it takes the tap. A run with two buttons directly in a Screen sent the second button's request when the first was clicked."),
            listOf("Offline start", "Restore the network, then clickText(\"Try again\")", "start() returns on the client's failure screen, with currentScreen null."),
            listOf("A disk quota too small to start", "Set a small quota after start()", "With 20 000 bytes from the start, the client could not write its caches, showed its failure screen after asking for /version and never asked for /initialGraph; start() returns there, with currentScreen null. 40 000 bytes was enough in the same run."),
            listOf("TriggerEvent and RunEvents", "Not chain-checked", "TriggerEvent runs its target inline whatever the target's trigger, and RunEvents and RunCancellableEvents run their whole list, which is why assertValidEventChains skips them."),
        headers = listOf("Pitfall", "What to do", "Why"),
    ),
        members(
            "Navigate, in code",
            null,
            member("The destination is on the stack before its content", "On 3G, 100 ms after the click the detail screen is on the back stack, its request pending and its title not on screen yet.", "pitfalls/navigate"),
        ),
        reference(
            "Limitations",
            "What the module cannot do as of this version, read in its code or seen in a run.",
            listOf("Time inside a Ktor module is real", "Keep routes fast", "ktorServer answers through Ktor's TestApplication: a delay in a route takes real time. The network profile and the client's timeouts are virtual."),
            listOf("Some headers come from the host unless set", "Set osVersion, timezone and extraInfo", "The session writes the platform, device, screen, locale and dark mode headers from the profile. x-mosaic-os-version, x-mosaic-timezone and x-mosaic-extra-info come from the profile's osVersion, timezone and extraInfo, and are what the JVM running the test reports when those are null."),
            listOf("Items without a tag", "clickText", "ButtonGroup items and RichText links have no item tag. See Test tags."),
            listOf("Capturing a device larger than every preset, assigned after start", "Start the session with it", "The test window is sized when the session starts, for the starting device and every preset. A larger device assigned later grows the window, so layout and interactions follow it, but Compose cuts captures to the starting size; capture() and the goldens fail saying so instead of returning a cut image."),
            listOf("The quota approximates the database", "Leave room above the limit", "The quota counts the database file as it grows, so the store can pass it: it used 98 696 bytes under a 40 000-byte quota in the same run."),
        headers = listOf("Limitation", "Way around", "Details"),
    ),
        goodToKnow(
            INFO to "The limitations seen in a run are reported to the framework's maintainers as issues of the module; this page changes when they are fixed.",
        ),
    ),
    links = listOf(testingLink("The session"), testingLink("Device resources"), testingLink("Timeline")),
)

val validationPage = testingPage(
    group = TestingGroup.WithoutTheApp,
    title = "Validation without a client",
    summary = "Checking the graph and every screen on the server, with no session: the JSON round trip, duplicate ids, events that can never run, and the schema tree.",
    sections = listOf(
        paragraphs(
            "Why",
            "These checks run on a ScreenResponse or a GraphResponse built with the DSL, in milliseconds, with no client. They catch what would fail only on a device: a schema missing from the serializer, two tiles with the same id, or an event waiting for a trigger its parent never fires.",
            "The trigger checks read the @Triggers of every schema through a TriggerRegistry. BuiltInTriggerRegistry covers the framework's schemas; a backend with its own passes BuiltInTriggerRegistry + its registry, the one mosaic-ksp generates for its schema module.",
        ),
        reference(
            "The checks",
            "Each is an extension function; serializer defaults to MosaicSerializer() and registry to BuiltInTriggerRegistry.",
            listOf("ScreenResponse.assertRoundTrip(serializer)", "—", "Encodes the screen to JSON and decodes it back, and fails unless the result is equal. A schema missing from the serializer fails naming it."),
            listOf("GraphResponse.assertRoundTrip(serializer)", "—", "The same for the graph."),
            listOf("assertNoDuplicateIds(serializer, registry)", "—", "Fails when two tiles, or two events, of one screen share an id, listing the path of every node that carries it."),
            listOf("assertValidEventChains(serializer, registry, allowed)", "allowed = { false }", "Fails when an event waits for a trigger its parent never fires, naming the event, the parent, the trigger and what the parent does fire. The screen's own events, and a nested entry's initialEvents and failureEvents, are checked against the triggers a screen fires: OnDisplay, OnScreenStart, OnScreenStop, OnResume, OnPause and OnSystemBroadcast."),
            listOf("assertValid(serializer, registry, allowedChains)", "—", "All three: round trip, duplicate ids and event chains."),
            listOf("tree(serializer, registry)", "—", "The screen as the client receives it, as a SchemaTree."),
        ),
        reference(
            "What counts as a duplicate",
            null,
            listOf("A tile and an event with the same id", "allowed", "Tiles and events are counted apart."),
            listOf("A graph entry nested in a navigation tile", "a screen of its own", "Its initial and failure content are checked as their own screens."),
            listOf("Content an event carries (AddTiles, ReplaceTiles…)", "not counted", "Two branches may add the same tile."),
        headers = listOf("Case", "Result", "Why"),
    ),
        described(
            "What the chain check skips",
            null,
            headers = "Skipped" to "Why",
            "Entries of RunEvents and RunCancellableEvents" to "The client runs that list without matching triggers.",
            "Events a TriggerEvent of the same screen targets" to "TriggerEvent runs its target whatever its trigger.",
            "Nodes the registry does not know" to "Pass a registry with your schemas to cover them.",
            "Chains accepted by allowed" to "allowed receives the event, with its parent set, and returns true for a chain wired on purpose, such as a demo showing that OnFailure never comes.",
        ),
        members(
            "In code",
            null,
            member("A valid graph and screen", "assertRoundTrip on the graph, assertValid on the screen.", "validation/valid"),
            member("The schema tree", "tiles and events list the nodes in document order; node(id) finds either kind; tile<T>(id) and event<T>(id) decode it to its schema.", "validation/tree"),
            member("Your own schemas", "The showroom passes its own serializer and registry.", "validation/registry"),
        ),
        fields(
            "SchemaNode",
            "One tile or event of the tree.",
            listOf("type", "String", "The wire name, the same as the DSL function: Button, SimpleText, SendNetworkRequest."),
            listOf("kind", "NodeKind", "TILE or EVENT, as the registry knows it."),
            listOf("id", "String", "The node's id."),
            listOf("path", "String", "Where it is, from the screen down: screen 'cart' > Column 'cart_root' > Button 'checkout'."),
            listOf("field", "String", "The JSON field that holds it under its parent: tiles[1], events[0]."),
            listOf("parent", "SchemaNode?", "The tile or event it is nested in; null at the top of a screen or of a nested entry."),
            listOf("scope", "String", "The screen it belongs to: the screen, or a graph entry nested in a navigation tile."),
            listOf("inPayload", "Boolean", "Whether it is content an event carries rather than part of the screen as first shown."),
            listOf("trigger", "String?", "For an event, the wire name of the trigger it waits for; null for a tile."),
        ),
        fields(
            "SchemaTree",
            null,
            listOf("screenId", "String", "The screen walked."),
            listOf("nodes / tiles / events", "List<SchemaNode>", "Every node, every tile, every event, in document order."),
            listOf("node(id)", "SchemaNode", "The node with that id; fails listing the ids on the screen."),
            listOf("tile<T>(id) / event<T>(id)", "T", "The node decoded as its schema; fails listing the ids, or naming the actual type."),
            listOf("registry", "TriggerRegistry", "The registry the tree was walked with."),
        ),
        outputSection(
            title = "Failure messages, from a run",
            paragraphs = listOf(
                "Two SimpleText tiles named name, plus a ReplaceTiles that carries a third (not counted). Then a Button with an event waiting for OnLongPress: the registry says Button fires only OnClick.",
            ),
            output = output("Messages", "", DUPLICATE_IDS_OUTPUT + "\n\n" + EVENT_CHAINS_OUTPUT),
        ),
        goodToKnow(
            TIP to "Run these checks over every screen your backend serves. The showroom's SampleScreensValidTest asks its own Ktor module for each screen and validates the answer.",
        ),
    ),
    links = listOf(testingLink("Custom tiles, events and triggers"), testingLink("Test tags"), testingLink("A renderer alone")),
)

val rendererAlonePage = testingPage(
    group = TestingGroup.WithoutTheApp,
    title = "A renderer alone",
    summary = "Drawing one tile with its renderer, without an app, a server or a session: the fastest test of what a renderer draws and which UI event it sends.",
    sections = listOf(
        paragraphs(
            "When to use it",
            "The support package (dev.catbit.mosaic.server.test.support) holds the harness the client's own renderer tests use. renderTile draws one tile inside a MaterialTheme and hands every UI event the renderer emits to a lambda. It runs in a plain runComposeUiTest, not inside mosaicTest: no graph, no requests, no events running.",
            "Use it for what a renderer alone decides: what it draws, its colors and sizes, and which trigger it fires with which data. Use a session for everything that needs the rest of the client: holders, runners, navigation, saved data.",
        ),
        reference(
            "renderTile(renderer, tile, …)",
            "An extension of ComposeUiTest. It draws inside MaterialTheme, the Material Symbols scope and a white box with 8 dp of padding.",
            listOf("renderer", "required", "The TileRenderer to draw with."),
            listOf("tile", "required", "The schema to draw."),
            listOf("onEvent", "{}", "Receives every UIEvent the renderer emits. A tile firing a trigger emits EventSchemaHolderUIEvent every time, with the trigger, originTileId, data and the tile's events that listen to it (an empty list when none does)."),
            listOf("childRenderers", "empty", "Renderers for the tile's children, by schema class."),
            listOf("drawables", "null", "Resources an Image resolves its resourceName to."),
            listOf("density", "null", "Overrides LocalDensity when set."),
            listOf("broadcastChannel", "a new one", "The screen's broadcast channel the tile listens to."),
            listOf("koinModule", "null", "Bindings the renderer gets through Koin. With it or drawables, the content runs in an isolated Koin context."),
            listOf("providers", "empty", "Extra composition locals."),
        ),
        described(
            "Helpers",
            null,
            headers = "Helper" to "What it does",
            "wrapStyle" to "A StyleSchema whose width and height wrap the content, so a capture holds only the tile.",
            "redColor, blueColor" to "Pure red and pure blue, for colors a test sets and then finds in a capture.",
            "clickablePixels()" to "Captures the only clickable node as pixels; fails when there is none or more than one.",
            "PixelMap.at(x, y)" to "The pixel at x, y, converted to sRGB.",
            "themeColor { primary }" to "A color of the default light MaterialTheme scheme, read in a composition of its own. It runs its own runComposeUiTest, so call it before yours.",
        ),
        members(
            "In code",
            null,
            member("The UI event a renderer sends", "The Rating renderer from Custom tiles, events and triggers, alone: clicking the second star sends OnRated's events with 2 as data and the tile as origin.", "renderer/alone"),
            member("Pixels", "The built-in Button renderer, with a schema taken from a DSL screen through tree(): its filled container is the theme's primary color.", "renderer/pixels"),
        ),
        described(
            "Restoration helpers",
            "For tests of the client's own restoration, the package also has a small app harness. A backend rarely needs it: killAndRestore() does the same inside a session.",
            headers = "Helper" to "What it does",
            "Recreation(processDeath)" to "State shared by mosaicContent and recreate. With processDeath, a recreate also drops the ViewModels and stops Koin, so only the saved state survives.",
            "mosaicContent(recreation, graph, holder, config)" to "Sets a MosaicApplication as the test's content, served by a FakeMosaicRepository over graph.",
            "recreate(recreation)" to "Saves the state, removes the content, stops Koin on a process death, and composes it again with the saved state.",
            "awaitText(label)" to "Waits, up to 15 real seconds, until some node shows label.",
            "FakeMosaicRepository(graph)" to "Returns graph as the initial graph and succeeds the version check; every other operation fails with UnsupportedOperationException naming the method.",
        ),
        goodToKnow(
            INFO to "A renderer is a @Composable, so a custom one lives in a module built with the Compose compiler, usually the client module, and the backend's tests depend on that module. The showroom's tests depend on the sample client the same way for its custom tiles.",
            TIP to "A renderer test like the one above ran in a few hundredths of a second here, against seconds for a session.",
        ),
    ),
    links = listOf(testingLink("Custom tiles, events and triggers"), testingLink("Screenshots and goldens"), testingLink("Test tags")),
)

val customComponentsPage = testingPage(
    group = TestingGroup.Extending,
    title = "Custom tiles, events and triggers",
    summary = "Testing a backend that adds its own tiles, events and triggers: the same definitions the app registers, given to the session, with the serializer on the server.",
    sections = listOf(
        paragraphs(
            "How it fits",
            "A Mosaic app extends the client with its own definitions through mosaicDependencyInjectionConfig. MosaicTestOptions takes the same lists, so the session's client renders and runs your components exactly as the app does. The backend encodes them with a MosaicSerializer that registers their schemas.",
            "The example on this page is a Rating tile that fires a custom OnRated trigger with the star clicked, and a SubmitRating event that sends the rating through a gateway the app provides with Koin. Its code is compiled and run by mosaic-server-test's own tests.",
        ),
        members(
            "Shared: schemas and trigger",
            "In the module both sides depend on. The trigger is an object with its own wire name; each schema declares in @Triggers what it fires.",
            member("OnRated, Rating and SubmitRating", "", "custom/schemas"),
        ),
        members(
            "Server: builders and serializer",
            "The DSL functions build the schemas; the serializer registers the tile, the event and the trigger, and the backend encodes its screens with it.",
            member("Builders and ratingSerializer", "", "custom/server"),
        ),
        members(
            "Client: renderer, holders, runner and definitions",
            "The renderer tags the tile and each star (see Test tags). The runner gets the gateway from Koin, so a test can replace it.",
            member("The gateway the app provides", "", "custom/gateway"),
            member("The renderer", "", "custom/renderer"),
            member("The tile's holder, holder builder and definition", "", "custom/tile-client"),
            member("The event's runner, holder, holder builder and definition, and the trigger definition", "", "custom/event-client"),
        ),
        described(
            "What the session needs",
            null,
            headers = "Part" to "What it is for",
            "lambdaServer(serializer = ratingSerializer)" to "Encodes the screens with your schemas. With ktorServer, your module's ContentNegotiation already uses your serializer.",
            "options.tileDefinitions" to "Your TileDefinitions.",
            "options.eventDefinitions" to "Your EventDefinitions.",
            "options.eventTriggerDefinitions" to "Your EventTriggerDefinitions.",
            "options.additionalSerializersModule" to "Serializers for custom field types, if any.",
            "options.additionalKoinModule" to "What your renderers and runners get from Koin: here a RatingGateway that records the submissions. It cannot replace the session's own bindings (HTTP client, file system, database, permissions, camera, the timeline's observer), which always win.",
        ),
        members(
            "In code",
            null,
            member("A session with the custom components", "Clicking the fourth star fires OnRated with 4; SubmitRating sends it through the test's gateway and navigates on success.", "custom/session"),
            member("Validation with your registry", "The registry here is written by hand; mosaic-ksp generates one from the @Triggers of a schema module. A SubmitRating waiting for OnClick fails, because Rating fires only OnRated.", "custom/validation"),
        ),
        goodToKnow(
            INFO to "mosaic-server-test passes Koin on to the tests, so additionalKoinModule can be built with module { … } without adding Koin to the backend's test dependencies.",
            INFO to "The renderer is a @Composable, so it belongs to a module built with the Compose compiler; the backend's tests depend on that module, as the showroom's tests depend on the sample client.",
        ),
    ),
    links = listOf(testingLink("Test tags"), testingLink("A renderer alone"), testingLink("Validation without a client")),
)

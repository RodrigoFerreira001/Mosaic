package dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind.INFO
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind.TIP
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind.WARNING

val requestsPage = testingPage(
    group = TestingGroup.Observing,
    title = "Requests",
    summary = "Every request the client sent, in order, with its headers, body, timing and outcome, and the assertions that read them.",
    sections = listOf(
        paragraphs(
            "The request log",
            "session.requests records every request the client sends, in the order it sends them, as soon as it reaches the simulated network: the client's own (/version, /initialGraph, screens) and the ones events send. Each RecordedRequest is updated as the request goes on: its status when the answer arrives, its failure if it fails, its finishedAt when its body has been transferred.",
        ),
        reference(
            "RequestLog",
            null,
            listOf("all", "—", "Every request so far, oldest first."),
            listOf("to(path)", "—", "The requests to path, matched exactly and without the query, oldest first."),
            listOf("toScreen(screenId)", "—", "The requests to /screens/<screenId>."),
            listOf("unmatched", "—", "The finished requests the server had no handler for, or that never reached it (failed on the network)."),
            listOf("assertRequested(path, times)", "times = null", "Fails unless path was requested, exactly times times when given; returns the last request to it. The message lists every request sent."),
            listOf("assertNotRequested(path)", "—", "Fails if path was requested."),
            listOf("describe()", "—", "One line per request: index, method, path with the query, and the outcome. Failure messages of the session use it."),
        ),
        fields(
            "RecordedRequest",
            null,
            listOf("index", "Int", "Position in the log, from 0."),
            listOf("method", "String", "HTTP method, upper case."),
            listOf("host", "String", "Host of the URL the client called: api.example.com, or mosaic.test for the client's own requests."),
            listOf("path", "String", "Path, starting with /. The host is not part of it."),
            listOf("query", "Map<String, List<String>>", "Query parameters."),
            listOf("headers", "Map<String, List<String>>", "Headers as the server received them, names in lower case."),
            listOf("body / bodyText", "ByteArray? / String?", "Raw body, and the same decoded as UTF-8; null when none."),
            listOf("sentAt", "Long", "Virtual time the client sent it."),
            listOf("status", "Int?", "HTTP status received; null while pending, or when the request failed before an answer."),
            listOf("matched", "Boolean", "Whether the server had a handler. false for an unmatched route and for a request that never reached the server."),
            listOf("failure", "String?", "Why the request failed on the network (offline, simulated failure, timeout, no connectivity); null otherwise."),
            listOf("finishedAt", "Long?", "Virtual time the request ended; null while pending."),
            listOf("pending", "Boolean", "Whether it has not ended yet."),
            listOf("header(name) / queryParameter(name)", "String?", "First value, the header name case-insensitive."),
            listOf("assertHeader(name, value)", "—", "Fails unless the header has that value; the message gives the value found or says it is absent."),
            listOf("assertMosaicHeaders(platformName, deviceName, appVersion, locale)", "each null", "Fails unless every standard x-mosaic-* header is present and the ones given match. A null argument skips that check."),
        ),
        members(
            "In code",
            null,
            member("The checkout's order, read back", "On 4G the order takes virtual time, so finishedAt is after sentAt. The navigation that follows asks for the done screen once.", "requests/log"),
        ),
        outputSection(
            title = "describe(), from that run",
            paragraphs = listOf(
                "Navigate sends the data it received, here the order's response, as the query of the next screen request: /screens/done?orderId=42.",
            ),
            output = output("requests.describe()", "", REQUESTS_DESCRIBE_OUTPUT),
        ),
        described(
            "How an outcome is shown",
            "The line describe() and toString() give a request.",
            headers = "Line" to "Meaning",
            "#3 POST /orders -> 200" to "Answered by a handler.",
            "#3 GET /stock -> 404 (unmatched)" to "Answered, but no handler matched it.",
            "#3 GET /sync -> pending" to "Not ended yet.",
            "#1 GET /initialGraph -> failed: <message>" to "Failed on the network before an answer; the message is the failure.",
        ),
        goodToKnow(
            TIP to "Assert on paths you own (/orders) rather than on positions in all: the client adds its own requests (/version, /initialGraph, screens) around yours.",
            INFO to "The headers a request carries come from the session's device profile. See Device profile for the list.",
        ),
    ),
    links = listOf(testingLink("Timeline"), testingLink("Servers"), testingLink("Network profile")),
)

val timelinePage = testingPage(
    group = TestingGroup.Observing,
    title = "Timeline",
    summary = "Every tile trigger, event start and finish, and event trigger of a session, in order, with the virtual time and what started each event.",
    sections = listOf(
        paragraphs(
            "What the timeline records",
            "session.timeline is fed by the client's own event machinery, through an observer the session installs. It records four kinds of entry, each with the screen that reported it and the virtual time it happened at. Trigger names drop the EventTrigger suffix (OnClick, OnSuccess), event types the EventSchema suffix (SendNetworkRequest).",
        ),
        reference(
            "Timeline",
            null,
            listOf("entries", "—", "Every entry so far, oldest first."),
            listOf("steps(includeFinished)", "includeFinished = false", "A compact form for assertions: \"tile:<tileId>:<Trigger>\", \"start:<eventId>\", \"trigger:<eventId>:<Trigger>\" and, with includeFinished, \"end:<eventId>\"."),
            listOf("assertInOrder(vararg steps)", "—", "Fails unless the steps appear in this order. Other steps may come between them; each one is searched after the previous one's position."),
            listOf("startedEventIds", "—", "Ids of the events that started, in order."),
            listOf("describe()", "—", "One line per entry, for failure messages."),
        ),
        fields(
            "TimelineEntry",
            "Every entry has screenId, the screen whose event machinery reported it, and at, the virtual time in milliseconds.",
            listOf("TileTriggered", "tileId, trigger, triggerName", "A tile's interaction fired a trigger, whether or not one of the tile's events listens to it."),
            listOf("EventStarted", "eventId, eventType, origin", "An event started; origin says what started it."),
            listOf("EventFinished", "eventId, eventType", "An event finished."),
            listOf("TriggerFired", "eventId, trigger, triggerName", "A running event fired a trigger, whether or not a child listens to it."),
        ),
        fields(
            "Origin",
            "What started an event, on EventStarted.origin.",
            listOf("Origin.Event(eventId)", "data class", "The event is a child of that event, started by one of its triggers."),
            listOf("Origin.Tile(tileId)", "data class", "The event is one of that tile's own events, started by the trigger the tile fired. The client reports the tile, so two tiles firing the same trigger are told apart."),
            listOf("Origin.Screen", "object", "Neither: an event run inline that is not a child of the event running it, such as the target a TriggerEvent looks up by id. The screen's own events come from its root tile, Origin.Tile(\"mosaic::root\")."),
        ),
        members(
            "In code",
            null,
            member("A like that saves and navigates", "The click starts save_like, credited to the like tile; its OnSuccess starts open_liked, credited to save_like.", "timeline/steps"),
            member("Two tiles with the same trigger", "Love, then Like: each OnClick event is credited to its own button, whatever the order. Share has no event, and its OnClick is recorded all the same. The screen's GetScreen is credited to the root tile, mosaic::root.", "timeline/origin"),
        ),
        outputSection(
            title = "steps(includeFinished = true), from that run",
            paragraphs = listOf(
                "Every screen's root tile, mosaic::root, fires OnDisplay when the screen is shown, which runs the graph entry's default initial events: GetScreen, then ChangeScreenState on its success. Their ids are fixed: <screenId>::getScreen and <screenId>::changeScreenState.",
                "The root also fires OnScreenStart, OnResume, OnPause and OnScreenStop, and every one is recorded whether or not an event listens. When ChangeScreenState swaps the loading screen for the content the server sent, the root of the first one fires OnPause and OnScreenStop and the root of the second OnDisplay, OnScreenStart and OnResume, so those five steps appear again in the middle of a screen's start.",
            ),
            output = output("timeline.steps(includeFinished = true)", "", TIMELINE_STEPS_OUTPUT),
        ),
        outputSection(
            title = "describe(), from the same run",
            paragraphs = listOf(
                "The times are virtual: on wifi each screen request takes about 20 ms.",
            ),
            output = output("timeline.describe()", "", TIMELINE_DESCRIBE_OUTPUT),
        ),
        outputSection(
            title = "When assertInOrder fails",
            paragraphs = listOf(
                "Asking for start:open_liked before start:save_like fails at the second step. Positions count the entries of steps(), from 0 and without the end: steps: start:open_liked is at 17, so the search for start:save_like starts at 18 and finds nothing. The message then lists the whole timeline.",
            ),
            output = output("Failure message", "", ASSERT_IN_ORDER_OUTPUT),
        ),
        goodToKnow(
            TIP to "Give the events you assert on an explicit id: steps and origins use ids, and generated ones change on every run.",
            INFO to "StartCountdownTimer and StartTimeLoop add their entries only as advanceTimeBy moves virtual time; waitForIdle never moves them. See The session.",
        ),
    ),
    links = listOf(testingLink("Requests"), testingLink("The session"), testingLink("Pitfalls and limitations")),
)

val savedDataPage = testingPage(
    group = TestingGroup.Observing,
    title = "Saved data and lifecycle",
    summary = "Seeding data before start, reading what the app saved, and sending the app to the background, killing its process and turning the device.",
    sections = listOf(
        paragraphs(
            "Data the app keeps",
            "The session's client uses the real repository and Room database, in the session's own directory. A test can put data there before the app starts, as an earlier run of the app would have, and read back what the app saved, through the same repository the app's events use.",
        ),
        described(
            "Seeding and reading",
            null,
            headers = "Member" to "What it does",
            "seedPlainData(key, value)" to "Saves value under key in the plain data before the app starts. It is written right before the client's first request is answered. After start() it throws \"Seed data before start()\".",
            "seedSegmentedData(segment, key, value)" to "The same, under key of segment in the segmented data.",
            "savedPlainData(key)" to "The value the app saved under key, null when none.",
            "savedSegmentedData(segment, key)" to "The value saved under key of segment, null when none.",
            "savedFile(fileName)" to "The content of fileName in the app's file storage, read the way the app's GetFile reads it; null when there is no such file.",
        ),
        described(
            "Lifecycle",
            null,
            headers = "Member" to "What it does",
            "sendToBackground()" to "The screens get OnPause, then OnScreenStop.",
            "bringToForeground()" to "The screens get OnScreenStart, then OnResume.",
            "killAndRestore()" to "Kills the process and restores it as the system does: the app goes to the background, its saved state is kept, everything in memory is lost (Koin graph, view models, in-memory holders), and the app is recreated from the saved state and brought to the foreground. Waits for idle afterwards. Before start() it throws \"Start the app before killing it\".",
            "rotate()" to "Turns the device 90 degrees: the app keeps its state and lays out for the new size.",
        ),
        described(
            "What survives",
            null,
            headers = "State" to "What it survives",
            "Saved data and files" to "Everything: background, process death and rotation. They live on disk, as on a device.",
            "The back stack and the current screen" to "Background, rotation and process death (restored from the saved state).",
            "Text typed in a field" to "Background and rotation (the composition is kept).",
            "Values in memory" to "Background and rotation, not process death.",
        ),
        members(
            "In code",
            null,
            member("Seeded and saved data across a process death", "The seeded theme is there on start; the click saves the dark theme and a counter in a segment; after killAndRestore the same screen is current and everything saved is still there.", "saved/data"),
            member("Background and foreground", "The screen saves its state on OnPause and OnResume. Going to the background, the screen root fires OnPause then OnScreenStop; coming back, OnScreenStart then OnResume. The timeline records all four, though only OnPause and OnResume have events.", "saved/lifecycle"),
        ),
        goodToKnow(
            INFO to "A seeded value is written right before the first request the client makes is answered, so it is in place before any screen reads it.",
            TIP to "Rotation and device changes keep the composition. To prove that state comes back from saved state, use killAndRestore().",
        ),
    ),
    links = listOf(testingLink("Device resources"), testingLink("Timeline"), testingLink("Device profile")),
)

val goldensPage = testingPage(
    group = TestingGroup.Observing,
    title = "Screenshots and goldens",
    summary = "Capturing the screen or one tile and comparing it with a stored golden image, with a tolerance, per operating system.",
    sections = listOf(
        paragraphs(
            "How it works",
            "capture() returns the whole screen as an ImageBitmap, at the device's size in pixels; tile(id).capture() returns one tile at its bounds. assertScreenMatchesGolden and tile(id).assertMatchesGolden compare a capture with a PNG stored next to the tests, and fail with the share of pixels that differ.",
            "Text and anti-aliasing render differently on each operating system, so goldens are kept per system: <directory>/<os>/<name>.png, with os one of macos, linux and windows. Record them on the system that compares them, usually CI.",
        ),
        reference(
            "Capturing and comparing",
            null,
            listOf("capture()", "—", "The whole screen, widthPx by heightPx of the device. Waits until Compose is idle first."),
            listOf("assertScreenMatchesGolden(name, tolerance, config)", "GoldenTolerance(), GoldenConfig()", "Captures the screen and compares it with the golden name."),
            listOf("tile(id).capture()", "—", "The tile at its bounds on screen."),
            listOf("tile(id).assertMatchesGolden(name, tolerance, config)", "GoldenTolerance(), GoldenConfig()", "Captures the tile and compares it."),
            listOf("ImageBitmap.assertMatchesGolden(name, tolerance, config)", "—", "The comparison itself, for any capture."),
        ),
        described(
            "What a comparison does",
            null,
            headers = "Case" to "Result",
            "Record mode" to "Writes (or overwrites) the golden and passes.",
            "No golden" to "Fails naming the file and how to record it.",
            "Different size" to "Writes <name>.actual.png and fails giving both sizes.",
            "Too many differing pixels" to "Writes <name>.actual.png and <name>.diff.png (differing pixels in red over a faded copy of the golden) next to the golden, and fails with the ratio.",
            "Match" to "Passes and deletes any .actual and .diff files left by an earlier run.",
        ),
        fields(
            "GoldenTolerance",
            "A pixel differs when any channel (red, green, blue, alpha, 0 to 255) differs by more than channelThreshold; the capture matches while the share of differing pixels is at most maxDifferingRatio.",
            listOf("channelThreshold", "Int = 8", "0 to 255."),
            listOf("maxDifferingRatio", "Double = 0.001", "0.0 to 1.0; the default allows 0.1% of the pixels."),
            listOf("GoldenTolerance.Exact", "—", "Every pixel identical: threshold 0, ratio 0.0."),
        ),
        fields(
            "GoldenConfig",
            null,
            listOf("directory", "File", "The goldens' root. Default: src/test/resources/mosaic-goldens of the module whose tests run."),
            listOf("record", "Boolean", "When true, assertions write the golden and pass. Default: on when the MOSAIC_RECORD environment variable or the mosaic.record system property of the test JVM is true."),
        ),
        members(
            "In code",
            null,
            member("Record, then compare", "The sample records into a temporary folder so it can run anywhere; a real test keeps the default GoldenConfig() and records with MOSAIC_RECORD=true.", "goldens/compare"),
        ),
        outputSection(
            title = "When the golden is missing, or differs",
            paragraphs = listOf(
                "From a run comparing the cart screen with no golden, then with a golden recorded before clicking checkout. The folder and the system are replaced by <goldens> and <os>; the ratio depends on the system's rendering.",
            ),
            output = output("Failure messages", "", MISSING_GOLDEN_OUTPUT + "\n\n" + GOLDEN_MISMATCH_OUTPUT),
        ),
        outputSection(
            title = "Files left in the goldens folder",
            paragraphs = emptyList(),
            output = output("After the mismatch", "", GOLDEN_FILES_OUTPUT),
        ),
        goodToKnow(
            WARNING to "Gradle does not pass its own -D options to the test JVM: ./gradlew test -Dmosaic.record=true records nothing unless the module's tasks.test forwards the property with systemProperty. MOSAIC_RECORD=true ./gradlew test always works.",
            TIP to "Prefer a golden of one tile (tile(id).assertMatchesGolden) to one of the whole screen: it breaks only when that tile changes.",
        ),
    ),
    links = listOf(testingLink("Device profile"), testingLink("Tiles and items"), testingLink("A renderer alone")),
)

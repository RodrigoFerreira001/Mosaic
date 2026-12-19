package dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing

import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocTable
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocTableColumn
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind

val GRADLE_SETUP_TOML = """
[libraries]
mosaic-server-test = { module = "dev.catbit:mosaic-server-test", version.ref = "mosaic" }
""".trim()

val GRADLE_SETUP_KTS = """
dependencies {
    testImplementation(libs.mosaic.server.test)
    // or: testImplementation("dev.catbit:mosaic-server-test:2.1.0")
}

tasks.test {
    systemProperty("java.awt.headless", "true")
}
""".trim()

val overviewPage = testingPage(
    group = TestingGroup.StartHere,
    title = "Overview and setup",
    summary = "What mosaic-server-test runs, what it simulates, how to add it to a backend and what a first test looks like.",
    sections = listOf(
        paragraphs(
            "What it is",
            "mosaic-server-test is a JVM library a backend adds as a test dependency. A test opens a session with mosaicTest, and the session mounts the real MosaicApplication offscreen, with Compose for desktop's ui-test, no window and no emulator. The client's HTTP engine is replaced by an in-memory transport that hands every request to your server as bytes, so the screen JSON is really encoded by your backend and really decoded by the client.",
            "Everything the client does is the production code: holders, event runners, navigation, renderers, the repository, the Room database, the file system and the serializer. Only the edges are simulated: the transport and the clock behind it, the device the app draws on, and the platform services (permissions, camera, disk quota, connectivity).",
            "A session is a plain function call inside a test. It starts a clean app in its own temporary directory, with its own application id, and when the block ends, also when it throws, it sends the app to the background, closes the database and the server, deletes the directory and restores the JVM's default locale."
        ),
        DocPageSection(
            title = "Real and simulated",
            table = DocTable(
                columns = listOf(DocTableColumn("Part", 200), DocTableColumn("In a session", 170), DocTableColumn("Notes", 330)),
                rows = listOf(
                    listOf("Holders, event runners, navigation, renderers", "real", "The same mosaic-client code an app ships."),
                    listOf("Serializer and JSON", "real", "Your server encodes, the client decodes; a schema missing from either side fails as it would in production."),
                    listOf("Room database and file system", "real", "Inside the session's temporary directory; files and saved data survive killAndRestore(), as on a device."),
                    listOf("HTTP engine", "simulated", "An in-memory transport to your server. No port is opened. See Servers."),
                    listOf("Time behind the network", "simulated", "A virtual clock: latency, bandwidth and timeouts never sleep. See Network profile."),
                    listOf("Device", "simulated", "Screen size, density, font scale, dark mode, locale and the platform headers. See Device profile."),
                    listOf("Permissions, camera, disk, connectivity", "simulated", "See Device resources."),
                )
            )
        ),
        DocPageSection(
            title = "Setup",
            paragraphs = listOf(
                "Add the library to the test configuration of the module that holds your backend, next to the mosaic version you already declare. The Compose for desktop runtime it needs comes with it, for macOS, Linux and Windows, so the same test runs on a laptop and on CI.",
                "Run the tests with AWT in headless mode. A CI machine has no display, and this flag is how the module's own tests and the sample server's tests run. Under it, the client reports the screen size and density as unknown, but a session never sends those readings: it writes the screen headers from its device profile.",
            ),
            examples = listOf(
                DocExample(title = "gradle/libs.versions.toml", intro = "", code = GRADLE_SETUP_TOML, language = CodeViewerTileSchema.Language.DEFAULT),
                DocExample(title = "build.gradle.kts", intro = "", code = GRADLE_SETUP_KTS),
            )
        ),
        DocPageSection(
            title = "A first test",
            paragraphs = listOf(
                "The server below answers the graph and two screens with the mosaic-server DSL, plus the POST the checkout button sends. The test starts the app, clicks the button by its id, waits until the app is idle, and then asserts the request, the navigation, the text on the new screen and the order the events ran in.",
                "Three habits carry through every test. Give every tile and event you assert on an explicit id, because generated ids change on every build. Call waitForIdle() after an interaction and before asserting, because click() only performs the gesture. And assert on what a user or your server can observe: requests, screens, texts and the timeline.",
            ),
            examples = listOf(example("A checkout flow", "", "overview/first-test"))
        ),
        DocPageSection(
            title = "Which page answers what",
            table = DocTable(
                columns = listOf(DocTableColumn("You want to", 300), DocTableColumn("Use", 200), DocTableColumn("Page", 200)),
                rows = listOf(
                    listOf("Run a whole flow: start, click, type, navigate", "mosaicTest { ... }", "The session"),
                    listOf("Test the backend you ship (a Ktor module)", "ktorServer { module() }", "Servers"),
                    listOf("Test screens built with the DSL, without Ktor", "lambdaServer { ... }", "Servers"),
                    listOf("Find a tile or an item and act on it", "tile(id), item(tileId, itemId)", "Tiles and items"),
                    listOf("A phone, a tablet, dark mode, a locale, rotation", "DeviceProfile", "Device profile"),
                    listOf("3G, offline, a flaky network, timeouts", "NetworkProfile", "Network profile"),
                    listOf("A full disk, a denied permission, no camera", "DeviceResources", "Device resources"),
                    listOf("Check what the app sent", "requests", "Requests"),
                    listOf("Check which events ran, in which order", "timeline", "Timeline"),
                    listOf("Data saved, background, process death", "savedPlainData, killAndRestore()", "Saved data and lifecycle"),
                    listOf("Pixel regressions", "assertScreenMatchesGolden", "Screenshots and goldens"),
                    listOf("Validate screens without a client", "assertValid()", "Validation without a client"),
                    listOf("Your own tiles, events and triggers", "MosaicTestOptions", "Custom tiles, events and triggers"),
                )
            )
        ),
        goodToKnow(
            ShowroomCalloutKind.INFO to "Sessions run one at a time in a JVM: the client keeps its dependency graph in Koin's global context, so mosaicTest takes a global lock. Test classes that run in parallel wait for each other instead of failing.",
            ShowroomCalloutKind.INFO to "The session sets the JVM's default locale to the device profile's locale while it runs, and restores the previous one when it ends.",
            ShowroomCalloutKind.TIP to "The sample server tests its own showroom with this library: sample-server/src/test holds flows, deep links, the validation of every screen, and every sample shown in this guide.",
        ),
    ),
    links = listOf(testingLink("The session"), testingLink("Servers"), testingLink("Pitfalls and limitations")),
)

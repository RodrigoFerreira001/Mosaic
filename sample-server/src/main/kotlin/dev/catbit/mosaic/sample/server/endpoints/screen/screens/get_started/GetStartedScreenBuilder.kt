package dev.catbit.mosaic.sample.server.endpoints.screen.screens.get_started

import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocAction
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocEntry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocGroup
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDocScreenContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubScaffold
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.testingPageId
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.server.builder.screen.Screen
import io.ktor.server.routing.RoutingCall

private val shell = CodeViewerTileSchema.Language.DEFAULT

private val prerequisitesGroup = DocGroup(
    iconName = "checklist",
    title = "Before you start",
    description = "What the sample needs on your machine.",
    entries = listOf(
        DocEntry(
            title = "JDK 21",
            text = "The sample server is built with a JDK 21 toolchain. The published libraries target JVM 11, so a " +
                "project that only consumes them does not need 21.",
        ),
        DocEntry(
            title = "An IDE with Kotlin Multiplatform",
            text = "IntelliJ IDEA or Android Studio with the Kotlin Multiplatform plugin enabled. The Gradle wrapper in " +
                "the repository is all you need to build and run from a terminal."
        ),
        DocEntry(
            title = "A target to run the client on",
            text = "Desktop needs nothing else. The web client needs a modern browser. Android needs an emulator or a " +
                "device; an emulator reaches the server on the host machine through a dedicated environment, shown below. " +
                "iOS needs a Mac with Xcode and a simulator."
        ),
    )
)

private val dependenciesGroup = DocGroup(
    iconName = "package_2",
    title = "Add Mosaic to your project",
    description = "The libraries are published on Maven Central under dev.catbit. Add mavenCentral() to your repositories, " +
        "and declare mosaic-core explicitly beside whichever module you consume.",
    entries = listOf(
        DocEntry(
            title = "Backend: mosaic-server",
            text = "A plain JVM library with no HTTP server of its own. The sample uses Ktor only to expose the DSL over the network.",
            code = """
                [versions]
                mosaic = "2.1.0"

                [libraries]
                mosaic-core = { module = "dev.catbit:mosaic-core", version.ref = "mosaic" }
                mosaic-server = { module = "dev.catbit:mosaic-server", version.ref = "mosaic" }
            """.trimIndent(),
            language = shell
        ),
        DocEntry(
            title = "Backend build file",
            text = "Add both libraries to the module that builds your screens.",
            code = """
                dependencies {
                    implementation(libs.mosaic.core)
                    implementation(libs.mosaic.server)
                }
            """.trimIndent()
        ),
        DocEntry(
            title = "Client: mosaic-client",
            text = "Compiles for Android, iOS (iosArm64 and iosSimulatorArm64), Desktop (jvm) and Web (wasmJs). Pick the " +
                "targets your Compose Multiplatform module already uses; nothing extra is configured per platform.",
            code = """
                [libraries]
                mosaic-core = { module = "dev.catbit:mosaic-core", version.ref = "mosaic" }
                mosaic-client = { module = "dev.catbit:mosaic-client", version.ref = "mosaic" }
            """.trimIndent(),
            language = shell
        ),
        DocEntry(
            title = "Client build file and entry point",
            text = "With the dependencies in commonMain, starting the client is a single composable. The splash is shown " +
                "while the navigation graph loads. Theme, dependency injection and navigation are optional parameters.",
            code = """
                kotlin {
                    sourceSets {
                        commonMain.dependencies {
                            implementation(libs.mosaic.core)
                            implementation(libs.mosaic.client)
                        }
                    }
                }

                MosaicApplication(
                    applicationId = "MyApp",
                    baseUrl = "https://api.example.com",
                    appSplash = { Text("Loading") }
                )
            """.trimIndent()
        ),
        DocEntry(
            title = "Your first screen",
            text = "A screen is a ScreenBuilder: it says which screen id it builds and returns a tile tree written with " +
                "the DSL. The client knows nothing about it ahead of time; it renders whatever arrives.",
            code = """
                object HelloScreenBuilder : ScreenBuilder {

                    override fun canBuild(screenId: String) = screenId == "hello"

                    override suspend fun RoutingCall.build() = Screen(id = "hello") {
                        Column(
                            style = { size(width = fillHorizontally(), height = fillVertically()) },
                            alignment = alignHorizontallyToCenter()
                        ) {
                            SimpleText(text = "Hello from the server")
                        }
                    }
                }
            """.trimIndent(),
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Declare the screen as an entry in your navigation graph so the client can open it."
            )
        ),
        DocEntry(
            title = "Web as a PWA (optional)",
            text = "A web build is a plain web app by default. Apply the dev.catbit.mosaic.pwa plugin, with mavenCentral() in " +
                "the pluginManagement repositories, and turn it on to make the distribution installable and its shell " +
                "available offline. The plugin writes the manifest, the icons, a service worker with precache and the " +
                "COOP/COEP headers the OPFS SQLite driver needs, and edits the index.html. Paths are relative, so it works " +
                "under a sub-path too. This showroom is published with it.",
            code = """
                plugins {
                    id("dev.catbit.mosaic.pwa") version "2.1.0"
                }

                mosaicPwa {
                    enabled = providers.gradleProperty("mosaic.pwa").map(String::toBoolean).orElse(false)
                    name = "My App"
                    icon = file("pwa/icon.png")
                }

                ./gradlew :webApp:wasmJsBrowserDistribution -Pmosaic.pwa=true
            """.trimIndent(),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "The icon is a square PNG of at least 512x512; the 192, 512 and maskable icons are generated from it. Without -Pmosaic.pwa=true the plugin does nothing.",
                ShowroomCalloutKind.TIP to "The installed app paints the status and navigation bars with themeColor, so set it to the background of your app. edgeToEdge = true, experimental, adds viewport-fit=cover so the page can extend under the bars; the page then has to keep its content clear of them."
            )
        ),
        DocEntry(
            title = "Trigger registry (optional)",
            text = "Every tile and event declares the triggers it fires. mosaic-core publishes them as " +
                "BuiltInTriggerRegistry, readable on every target. A host with its own schemas applies the mosaic-ksp " +
                "processor to generate a registry of its own and combines the two with +. The sample serves the combined " +
                "registry at GET /triggers.",
            code = """
                plugins { alias(libs.plugins.ksp) }

                ksp {
                    arg("mosaic.triggers.package", "com.example.triggers")
                    arg("mosaic.triggers.name", "AppTriggerRegistry")
                }

                dependencies {
                    add("kspCommonMainMetadata", "dev.catbit:mosaic-ksp:2.1.0")
                }

                kotlin.sourceSets.commonMain {
                    kotlin.srcDir(layout.buildDirectory.dir("generated/ksp/metadata/commonMain/kotlin"))
                }

                tasks.configureEach {
                    val readsGenerated = name.startsWith("ksp") || name.startsWith("compile") && name.contains("Kotlin")
                    if (name != "kspCommonMainKotlinMetadata" && readsGenerated) dependsOn("kspCommonMainKotlinMetadata")
                }

                val registry = BuiltInTriggerRegistry + AppTriggerRegistry
            """.trimIndent()
        ),
        DocEntry(
            title = "Testing your backend (optional)",
            text = "mosaic-server-test runs the real Mosaic client offscreen in a JVM unit test, against your Ktor module or " +
                "routes written as lambdas. The test clicks and types on tiles by id and asserts the requests, the navigation, " +
                "the events that ran, what was saved and how the screen looks, on simulated devices and networks (3G, offline, " +
                "flaky) in virtual time. It also validates a screen without a client: JSON round trip, duplicate ids and " +
                "events waiting for a trigger their parent never fires.",
            code = """
                dependencies {
                    testImplementation("dev.catbit:mosaic-server-test:2.1.0")
                }

                tasks.test {
                    systemProperty("java.awt.headless", "true")
                }

                @Test
                fun `checkout shows the confirmation`() = mosaicTest(ktorServer { module() }) {
                    start()
                    tile("checkout").click()
                    waitForIdle()
                    requests.assertRequested("/orders", times = 1)
                    tile("thanks").assertText("Thank you!")
                }
            """.trimIndent(),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "Tiles are found by the test tag every renderer puts on them: the tile's id. Give the tiles and events your tests use an explicit id.",
                ShowroomCalloutKind.TIP to "Record screenshot goldens with MOSAIC_RECORD=true ./gradlew test, on the operating system that compares them (usually CI)."
            ),
            action = DocAction("Read the testing guide", "docPage", mapOf("page" to testingPageId("Overview and setup")))
        ),
    )
)

private val runGroup = DocGroup(
    iconName = "play_arrow",
    title = "Run this showroom",
    description = "The sample server and a client, from a clone of the repository.",
    entries = listOf(
        DocEntry(
            title = "1. Start the sample server",
            text = "A Ktor backend that serves every screen of this showroom. It listens on port 5090, or on the PORT " +
                "environment variable when it is set.",
            code = "./gradlew :sample-server:run",
            language = shell
        ),
        DocEntry(
            title = "2. Start a client",
            text = "Desktop is the quickest. The web client serves a development build at localhost:5080 and opens " +
                "it in the browser; set MOSAIC_OPEN_BROWSER=false to only serve it. Both default to the local environment, which points at localhost:5090.",
            code = """
                ./gradlew :sample-client:desktopApp:run
                ./gradlew :sample-client:webApp:wasmJsBrowserDevelopmentRun
            """.trimIndent(),
            language = shell
        ),
        DocEntry(
            title = "Choose where the client points",
            text = "The base URL comes from the mosaic.environment Gradle property: local (localhost:5090), emulator " +
                "(10.0.2.2:5090, the host machine as seen by an Android emulator) or remote (the hosted sample server). " +
                "A physical Android device needs your machine's LAN address, added as a new named entry in the build plugin. " +
                "The iOS app lives in sample-client/iosApp: open iosApp.xcodeproj in Xcode and run it on a simulator, which reaches localhost:5090 with the default local environment.",
            code = """
                ./gradlew :sample-client:androidApp:installDebug -Pmosaic.environment=emulator
            """.trimIndent(),
            language = shell,
            callouts = listOf(
                ShowroomCalloutKind.INFO to "Open a screen directly with a deep link: on Desktop pass the link as the first argument, for example --args=\"tiles/Button\"; on iOS the mosaic:// scheme opens it."
            )
        ),
    )
)

private val versioningGroup = DocGroup(
    iconName = "update",
    title = "Versioning",
    description = "Serving two releases of the same app from one backend, and making the app drop what it cached for the old one.",
    entries = listOf(
        DocEntry(
            title = "Two values, two jobs",
            text = "Versioning uses two values that travel in opposite directions. appVersion goes from the app to the " +
                "server and says who is asking. version goes from the server to the app and says whether what the app " +
                "cached is still good. With both, one backend serves different screens to different releases, and an " +
                "app that has just been updated discards what it cached for the previous release.",
            more = listOf(
                "appVersion is a String the app chooses and passes to MosaicApplication. It is sent on every request as the x-mosaic-app-version header, next to the other x-mosaic-* headers. When it is null or blank, no header is sent.",
                "version is a Long the server returns from GET /version, as {\"version\": 7}. The client compares it with the last one it stored.",
            ),
        ),
        DocEntry(
            title = "1. Send the app version",
            text = "Pass it to MosaicApplication. The framework never derives it: the app decides what its version string " +
                "is, for example from its build configuration.",
            code = """
                MosaicApplication(
                    applicationId = "MyApp",
                    baseUrl = "https://api.example.com",
                    appVersion = "2.0.0",
                    appSplash = { Text("Loading") }
                )
            """.trimIndent(),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "Every request carries the header, including the initial graph and /version, before any screen exists. The values of the other nine x-mosaic-* headers come from the device."
            )
        ),
        DocEntry(
            title = "2. Choose the screen by version",
            text = "A ScreenBuilder reads the header from the request and returns the tree that release understands. The " +
                "same screen id can mean a different tree per release. The comparison is yours to write: the header is " +
                "only a string.",
            examples = listOf(
                DocExample(
                    title = "Comparing versions",
                    intro = "A small helper. A null header, which is what an app that predates appVersion sends, is never at least any version, so it falls on the legacy branch.",
                    code = """
                        fun String?.isAtLeast(minimum: String): Boolean {
                            val current = this?.split(".")?.map { it.toIntOrNull() ?: 0 } ?: return false
                            val required = minimum.split(".").map { it.toInt() }
                            for (index in 0 until maxOf(current.size, required.size)) {
                                val actual = current.getOrElse(index) { 0 }
                                val needed = required.getOrElse(index) { 0 }
                                if (actual != needed) return actual > needed
                            }
                            return true
                        }
                    """.trimIndent(),
                ),
                DocExample(
                    title = "One screen id, two trees",
                    intro = "The 2.x apps get the new checkout, everyone else keeps the old one.",
                    code = """
                        object CheckoutScreenBuilder : ScreenBuilder {

                            override fun canBuild(screenId: String) = screenId == "checkout"

                            override suspend fun RoutingCall.build() =
                                if (request.headers["x-mosaic-app-version"].isAtLeast("2.0.0")) checkoutV2() else checkoutV1()
                        }

                        private fun checkoutV1() = Screen(id = "checkout") {
                            SimpleText(text = "Checkout, the layout 1.x knows")
                        }

                        private fun checkoutV2() = Screen(id = "checkout") {
                            SimpleText(text = "Checkout, the new layout")
                        }
                    """.trimIndent(),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Send a new tile or event only to the releases that ship it: a client renders only the tiles and events it was built with.",
                ShowroomCalloutKind.TIP to "If a CDN or proxy caches responses in front of the server, make it vary on x-mosaic-app-version, or a 1.x app can be handed the answer cached for 2.x."
            )
        ),
        DocEntry(
            title = "3. Answer /version by release",
            text = "The number the server returns is what tells the client to drop its cache. Because /version also " +
                "receives the header, the answer can depend on the release.",
            code = """
                fun Route.version() {
                    get("/version") {
                        val isNewRelease = call.request.headers["x-mosaic-app-version"].isAtLeast("2.0.0")
                        call.respond(VersionResponse(version = if (isNewRelease) 1000L else 3L))
                    }
                }
            """.trimIndent(),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "The comparison on the client is strictly greater. The number a newer release receives must be greater than any number an older release ever received, or an updated user keeps the old screens. A counter that only goes up, or separate ranges per release as above, both work."
            )
        ),
        DocEntry(
            title = "What the client does with it",
            text = "On every cold start, after the splash and before it fetches the initial graph, the client calls " +
                "GET /version. If the number is greater than the stored one, or none is stored, it drops the cached " +
                "screens and the cached initial graph and stores the new number. Equal or lower, nothing changes. If the " +
                "call fails, the check is skipped and the app starts with what it has cached.",
            more = listOf(
                "Only the screens cache and the initial graph cache are dropped. Data the app saved with the data events is untouched.",
                "The check runs once per app start. A new number takes effect the next time the app is opened, not while it is running.",
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "The same check, and the DropCaches event that clears the cache on demand, are described in the Mechanisms page, under the cache."
            )
        ),
        DocEntry(
            title = "Releasing 2.0 without breaking 1.x",
            text = "The whole flow, with the numbers of the examples above.",
            more = listOf(
                "1. Ship app 2.0.0 with appVersion = \"2.0.0\".",
                "2. On the server, branch the screens that changed on isAtLeast(\"2.0.0\"); the 1.x apps keep getting the old trees.",
                "3. Make /version answer 1000 to 2.0.0 and above, and a number below 1000 to everything else.",
                "4. A user who updates from 1.x has 3 stored. At the first start of 2.0.0 the server answers 1000, so the client drops its cached screens and graph and loads the 2.0 ones. A fresh install has nothing stored and loads them too.",
                "5. Users still on 1.x keep getting 3, so their cache stays valid. To change 1.x content, raise its number to 4, 5 and so on, as long as it stays below 1000.",
            ),
        ),
    )
)

private val structureGroup = DocGroup(
    iconName = "account_tree",
    title = "Project structure",
    description = "Eight modules. The first six are published, the last two are the reference implementation.",
    entries = listOf(
        DocEntry("mosaic-core", "Shared schemas and the polymorphic MosaicSerializer. The contract between server and client."),
        DocEntry("mosaic-server", "The type-safe Kotlin DSL a backend developer writes screens, tiles and events with."),
        DocEntry("mosaic-ksp", "A KSP processor that turns the triggers annotations of a module into a trigger registry."),
        DocEntry("mosaic-client", "Deserializes the schemas, renders them with Compose Multiplatform and runs the events."),
        DocEntry("mosaic-server-test", "Optional test library: runs the real client offscreen against your backend, with simulated devices and networks."),
        DocEntry("mosaic-gradle-plugin", "Optional Gradle plugin that turns the Wasm build of a web app into an installable PWA."),
        DocEntry("sample-server", "The Ktor backend you are browsing right now, and the interactive showroom of the framework."),
        DocEntry("sample-client", "The reference client for Android, iOS, Desktop and Web, plus sample-core with the custom schemas it adds."),
    )
)

private val groups = listOf(prerequisitesGroup, dependenciesGroup, runGroup, versioningGroup, structureGroup)

object GetStartedScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "get_started"

    override suspend fun RoutingCall.build() = Screen(id = "get_started") {
        ShowroomHubScaffold(id = "get_started_root") {
            ShowroomDocScreenContent(
                eyebrow = "Documentation",
                iconName = "rocket_launch",
                title = "Get started",
                text = "Add the libraries, write a screen in Kotlin on the server, and render it with one composable " +
                    "on the client. Or clone the repository and run this showroom in two commands.",
                groups = groups,
            )
        }
    }
}

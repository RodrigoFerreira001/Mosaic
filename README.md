<p align="center">
  <img src="docs/assets/mosaic_logo.svg" alt="Mosaic" width="140" />
</p>

<p align="center"><b>Server-Driven UI for real Kotlin Multiplatform teams</b></p>
<p align="center">Ship UI changes by editing Kotlin on the backend — no app store review, no client rebuild. One codebase, live on Android, iOS, Desktop and Web.</p>

<p align="center">
  <a href="https://search.maven.org/search?q=g:dev.catbit+a:mosaic-core"><img src="https://img.shields.io/maven-central/v/dev.catbit/mosaic-core?label=Maven%20Central&color=2A6DB2" alt="Maven Central"></a>
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Kotlin Multiplatform" src="https://img.shields.io/badge/Kotlin%20Multiplatform-Android%20|%20iOS%20|%20Desktop%20|%20Web-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Compose Multiplatform" src="https://img.shields.io/badge/Compose%20Multiplatform-UI%20layer-4285F4?logo=jetpackcompose&logoColor=white">
  <a href="https://rodrigoferreira001.github.io/Mosaic/"><img src="https://img.shields.io/badge/docs-API%20reference-2A6DB2?logo=kotlin&logoColor=white" alt="API Docs"></a>
  <img alt="License" src="https://img.shields.io/badge/license-Apache%202.0-informational">
  <img alt="Status" src="https://img.shields.io/badge/status-in%20development-yellow">
</p>

<p align="center">
  <a href="https://rodrigoferreira001.github.io/Mosaic/showroom/">
    <img alt="Live Showcase" src="https://img.shields.io/badge/%E2%96%B6_Live_Showcase-Every_Tile_%26_Event%2C_running-2B6CA4?style=for-the-badge">
  </a>
  <br />
  <sub>The real framework, running live — click through every tile and event yourself</sub>
</p>

<p align="center">
  <img src="docs/assets/showcase/home.png" alt="The Mosaic showroom running on Web, Desktop, Android and iOS from the same server" width="100%" />
</p>

---

Mosaic is a **Server-Driven UI framework**: the backend describes a screen — its components, layout, styling, data bindings and interaction logic — as a serialized tree, and the client (Android, iOS, Desktop, Web) deserializes and renders it live with Compose Multiplatform. There is no per-platform UI code to write for a new screen, and no client build to ship when a screen changes.

It's also, deliberately, a **real KMP project on both sides of the wire**: the DSL your backend team writes (`mosaic-server`) and the schemas it produces (`mosaic-core`) are the same Kotlin types the client (`mosaic-client`) deserializes and renders — no OpenAPI codegen, no hand-written parallel models, no drift between what the server means and what the client understands. If you already have Kotlin on the backend, Mosaic gives you a genuinely shared contract instead of a JSON convention everyone promises to keep in sync.

This is a personal project, built and maintained by one person, and it's under active development. Some subsystems (persisted data, offline caching, a few event/tile combinations) are still being reworked; everything documented below is implemented and runnable, not aspirational. The current focus and open items are tracked in [`ROADMAP.md`](ROADMAP.md).

## Why this exists

A native client and a JSON-over-HTTP backend agree on a fixed UI contract at build time. Changing that contract — adding a field to a form, reordering a screen, changing what a button does on success versus failure — means shipping new client code, through app store review, on every platform you support. If you support Android, iOS, desktop and web from one team, you're maintaining the same screen logic four times.

Server-Driven UI moves that contract from build time to request time. The client stops hardcoding screens and becomes a generic interpreter for a fixed vocabulary of components (**Tiles**) and behaviors (**Events**). The backend team owns screen composition, conditional logic, network orchestration and navigation — in type-safe Kotlin — and ships changes without touching the client binary.

Mosaic is a full implementation of that idea: a shared type-safe contract (`mosaic-core`), a backend DSL that builds that contract (`mosaic-server`), and a rendering/execution engine that consumes it (`mosaic-client`).

## Setup

All three modules (and the optional `mosaic-ksp` processor, see [Trigger registry](#trigger-registry-optional), and the optional `mosaic-server-test` test library, see [Testing your backend](#testing-your-backend-optional)) are published to Maven Central under `dev.catbit`, together with the optional `mosaic-gradle-plugin` for [web apps that should be installable](#web-as-a-pwa-optional). `mosaic-core` holds the shared Schemas that both the server DSL and the client renderer are built on, and it's declared as an `implementation` (not `api`) dependency on both sides — add it explicitly alongside whichever module you're pulling in.

### Server setup

**`gradle/libs.versions.toml`**
```toml
[versions]
mosaic = "2.1.0"

[libraries]
mosaic-core = { module = "dev.catbit:mosaic-core", version.ref = "mosaic" }
mosaic-server = { module = "dev.catbit:mosaic-server", version.ref = "mosaic" }
```

**`build.gradle.kts`**
```kotlin
dependencies {
    implementation(libs.mosaic.core)
    implementation(libs.mosaic.server)
}
```

Or with direct coordinates:

```kotlin
dependencies {
    implementation("dev.catbit:mosaic-core:2.1.0")
    implementation("dev.catbit:mosaic-server:2.1.0")
}
```

That's the whole backend footprint — `mosaic-server` is a plain JVM library, no Ktor server required by the DSL itself (`sample-server` just happens to use Ktor to expose it over HTTP).

### Client setup

**`gradle/libs.versions.toml`**
```toml
[versions]
mosaic = "2.1.0"

[libraries]
mosaic-core = { module = "dev.catbit:mosaic-core", version.ref = "mosaic" }
mosaic-client = { module = "dev.catbit:mosaic-client", version.ref = "mosaic" }
```

**`build.gradle.kts`** (inside a Compose Multiplatform module's `commonMain` source set)
```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.mosaic.core)
            implementation(libs.mosaic.client)
        }
    }
}
```

Or with direct coordinates:

```kotlin
commonMain.dependencies {
    implementation("dev.catbit:mosaic-core:2.1.0")
    implementation("dev.catbit:mosaic-client:2.1.0")
}
```

`mosaic-client` targets Android, iOS (`iosArm64`/`iosSimulatorArm64`), Desktop (`jvm`) and Web (`wasmJs`) — pick whichever of those your Compose Multiplatform module already targets, nothing extra to configure per-platform. `mavenCentral()` needs to be in your `dependencyResolutionManagement`/`repositories` block, same as any other Central-hosted dependency.

`mosaic-client` exposes the libraries that appear in its public API as `api` dependencies, so they come with it: Koin core (`additionalKoinModule`), Material 3 (the color schemes, typography and shapes `MosaicApplication` takes), Compose resources (`drawableResources`) and FileKit core (`PlatformFile`). Koin's Compose and ViewModel artifacts are not among them: add them yourself if your own code uses them.

## Web as a PWA (optional)

A Mosaic web app (the `wasmJs` target) is a plain web app by default. The `dev.catbit.mosaic.pwa` Gradle plugin turns its distribution into a [Progressive Web App](https://developer.mozilla.org/en-US/docs/Web/Progressive_web_apps) when you ask for it, so the app can be installed and its shell opens offline. Screens and data are still cached by Mosaic itself.

```kotlin
plugins {
    id("dev.catbit.mosaic.pwa") version "2.1.0"
}

mosaicPwa {
    enabled = providers.gradleProperty("mosaic.pwa").map(String::toBoolean).orElse(false)
    name = "My App"
    icon = file("pwa/icon.png")   // square PNG, at least 512x512
}
```

```bash
./gradlew :webApp:wasmJsBrowserDistribution                     # plain web app
./gradlew :webApp:wasmJsBrowserDistribution -Pmosaic.pwa=true   # PWA
```

With the PWA on, the plugin adds to the distribution a `manifest.webmanifest`, the 192/512/maskable icons generated from your PNG, a `sw.js` service worker that precaches the app shell and applies the `Cross-Origin-Opener-Policy`/`Cross-Origin-Embedder-Policy` headers the OPFS SQLite driver needs (it replaces the `coi-serviceworker.js` registration), and the matching tags in `index.html`. Paths are relative, so the app works at the root of a host or under a sub-path such as GitHub Pages. A new build installs in the background and takes over the next time the app is opened. Optional settings: `shortName`, `description`, `themeColor`, `backgroundColor`, `display`, `crossOriginIsolation`, `edgeToEdge` (experimental, adds `viewport-fit=cover` so the page can extend under the system bars) and `distributionDirectory`. Set `themeColor` to the background of your app to avoid a colored band behind the status and navigation bars. The [showcase](https://rodrigoferreira001.github.io/Mosaic/showroom/) is published this way.

`mavenCentral()` must be in the `pluginManagement` repositories of your `settings.gradle.kts`.

## Trigger registry (optional)

Every tile and event declares the triggers it fires with `@Triggers`, in the order they are documented (`@Triggers([])` when it fires none). A trigger that carries the id of an item of the schema's own list, such as `OnMenuItemClick`, also names that list: `@Triggers([OnMenuItemClickEventTrigger::class], itemTriggers = [ItemTrigger(OnMenuItemClickEventTrigger::class, "items")])`.

The `mosaic-ksp` processor reads those annotations at build time and generates a `TriggerRegistry`: the node's wire name (its `@SerialName`, the same string as the JSON `type`) to its kind and its fired triggers. `mosaic-core` publishes the registry of the built-in schemas as `BuiltInTriggerRegistry`, readable on every target, so a backend or a tool (a validator that checks that a child event waits for a trigger its parent fires, for instance) never has to copy that list by hand:

```kotlin
BuiltInTriggerRegistry["Menu"]
// NodeTriggers(kind = TILE, fired = [FiredTrigger("OnMenuItemClick", itemList = "items")])
```

A host with its own schemas applies the processor to its module and combines the registries:

```kotlin
// build.gradle.kts of a multiplatform module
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
```

```kotlin
val registry = BuiltInTriggerRegistry + AppTriggerRegistry
```

The build fails, naming the class, for a schema with `@Triggers` but no `@SerialName`, one that is neither a tile nor an event, a trigger without `@SerialName`, a trigger named through a `typealias` instead of its own class, an item trigger that is not in the trigger list, or two schemas with the same wire name. `sample-core` applies the processor and `GET /triggers` on `sample-server` serves the combined registry.

## Testing your backend (optional)

`mosaic-server-test` runs the **real** Mosaic client offscreen, in a plain JVM unit test, against your backend in memory: your Ktor module (`ktorServer { module() }`) or routes written as lambdas (`lambdaServer { ... }`). The test clicks and types on tiles by their id, and asserts the requests the client made, the navigation, the events that ran, what was saved and how the screen looks. Devices (`DeviceProfile.phone()`, `tablet()`, dark mode, locale, rotation), networks (`NetworkProfile.threeG`, `offline`, `flaky`) and resources (disk quota, permissions, camera) are simulated, and time is virtual: a 3G request never sleeps.

```toml
[libraries]
mosaic-server-test = { module = "dev.catbit:mosaic-server-test", version.ref = "mosaic" }
```

```kotlin
dependencies {
    testImplementation(libs.mosaic.server.test)
    // or: testImplementation("dev.catbit:mosaic-server-test:2.1.0")
}

tasks.test {
    systemProperty("java.awt.headless", "true")
}
```

```kotlin
@Test
fun `checkout places the order and shows the confirmation`() = mosaicTest(checkoutServer()) {
    start()
    assertEquals("cart", currentScreen)

    tile("checkout").click()
    waitForIdle()

    requests.assertRequested("/orders", times = 1)
    assertEquals("""{"items":2}""", requests.to("/orders").single().bodyText)
    assertEquals(listOf("cart", "done"), backStack)
    tile("thanks").assertText("Thank you!")
    timeline.assertInOrder("tile:checkout:OnClick", "start:place_order", "trigger:place_order:OnSuccess")
}
```

It also validates a screen with no client at all: `Screen(id = "home") { ... }.assertValid()` checks the JSON round trip, duplicate ids and events waiting for a trigger their parent never fires. Screenshots compare against goldens recorded with `MOSAIC_RECORD=true ./gradlew test`. The full API, recipes (offline, 3G, tablets, full disk, process death, goldens) and known limitations are in [`skill/mosaic-server-test/SKILL.md`](skill/mosaic-server-test/SKILL.md) and, as a guide with every snippet compiled and run, in the showroom's [Testing](https://rodrigoferreira001.github.io/Mosaic/showroom/#home/testing) tab; `sample-server`'s tests use it for a home → detail → demo → back flow on Wi-Fi, 3G and offline.

## A screen, in the DSL

```kotlin
// mosaic-server
Screen(id = "login") {
    Column {
        TextField(id = "email", label = "Email")
        TextField(id = "password", label = "Password", visualTransformation = keyboardVisualTransformationPassword())

        Button(
            id = "submit",
            text = "Sign in",
            events = {
                SendNetworkRequest(
                    trigger = EventTriggers.onClick(),
                    url = "/api/login",
                    method = httpPost(),
                    events = {
                        UpdateData(
                            trigger = EventTriggers.onSuccess(),
                            updates = {
                                update(
                                    dataSource = applicationSegmentedData("auth"),
                                    updateData = explicitIncomingUpdateData(dataId = "session")
                                )
                            },
                            events = {
                                Navigate(trigger = EventTriggers.onSuccess(), destination = "home", navigatorId = "root")
                            }
                        )
                        DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Login failed")
                    }
                )
            }
        )
    }
}
```

Nothing in that tree references platform code. The client that renders it doesn't know "login" exists ahead of time — it knows how to render a `Column`, a `TextField`, a `Button`, and how to run `SendNetworkRequest` → `UpdateData` → `Navigate`/`DisplaySnackbar` as a chained event graph, because those are part of the fixed vocabulary shipped in `mosaic-core`/`mosaic-client`. Event chaining is driven entirely by trigger matching (`onSuccess()`, `onFailure()`, ...) on each node's `events` field — there's no callback wiring to write on the client side, and no code generation step in between.

Bootstrapping a client is a single composable:

```kotlin
// mosaic-client (Compose entry point)
MosaicApplication(
    applicationId = "MyApp",
    baseUrl = "https://api.example.com",
    appSplash = { Text("Loading…") }
)
```

## What can I display with Mosaic?

Everything you'd expect from a Material 3 app: text, buttons, chips, inputs, images, cards, grids, tabs, navigation bars, dialogs, snackbars, progress indicators, and more — 89 components in total, all driven entirely by the server. Browse the full catalog live in the [showcase](https://rodrigoferreira001.github.io/Mosaic/showroom/#home/tiles).

<p align="center">
  <img src="docs/assets/showcase/components.png" alt="The Button page of the showroom on Web, Desktop, Android and iOS" width="100%" />
</p>

## What can I do with Mosaic?

API calls, reading and writing data, navigation, permissions, camera/gallery access, file uploads and downloads, timers, theming — chained together declaratively from the backend, no client-side glue code. 74 events in total, also browsable live in the [showcase](https://rodrigoferreira001.github.io/Mosaic/showroom/#home/events).

<p align="center">
  <img src="docs/assets/showcase/mechanisms.png" alt="The Mechanisms reference of the showroom on Web, Desktop, Android and iOS" width="100%" />
</p>

## Running the samples

```bash
# Ktor backend, serves sample screens on :5090 — this is what powers the showcase
./gradlew sample-server:run

# Desktop client
./gradlew :sample-client:desktopApp:run

# Android client (emulator)
./gradlew :sample-client:androidApp:installDebug -Pmosaic.environment=emulator

# iOS client: open sample-client/iosApp/iosApp.xcodeproj in Xcode and run on a simulator

# Web client as a PWA (a plain web app without the property)
./gradlew :sample-client:webApp:wasmJsBrowserDistribution -Pmosaic.pwa=true

# Server (:5090) and web client (:5080) together, in the background
make dev-up
make dev-down

# Everything
./gradlew build
```

## Running the tests

The same tests run on Android, iOS, Desktop and Web, and every pull request runs them all (`.github/workflows/tests.yml`).

```bash
make test         # every suite, one platform at a time
make test-jvm     # Desktop, Android (Robolectric) and the coverage gates
make test-ios     # iOS simulator, needs Xcode
make test-wasm    # headless Chrome, in parts
make coverage     # HTML and XML coverage reports
```

## License

[Apache License 2.0](LICENSE).

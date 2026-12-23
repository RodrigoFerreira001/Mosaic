---
name: mosaic-server-test
description: |
  Use when writing or debugging tests for a Mosaic backend with the mosaic-server-test module:
  running the real Mosaic client offscreen against a Ktor module or lambda routes, clicking and
  typing on tiles by id, asserting requests, navigation, the event timeline, saved data, files,
  screenshots (goldens), simulated devices, networks (offline, 3G, flaky) and resources (disk
  quota, permissions, camera), or validating screens without a client (JSON round trip, duplicate
  ids, event chains), including custom tiles, events and triggers and a single renderer alone.
  Trigger whenever the task mentions mosaicTest, ktorServer, lambdaServer,
  NetworkProfile, DeviceProfile, DeviceResources, goldens, or testing Mosaic screens end to end.
---

# Mosaic Server Test — Testing a Mosaic backend end to end

`mosaic-server-test` is a JVM module the backend adds as a test dependency. A test session mounts
the **real** `MosaicApplication` offscreen (Compose for desktop ui-test, no window, no emulator),
points its HTTP client at the backend in memory and lets the test drive it: holders, event runners,
navigation and renderers are the production ones. JSON is really encoded by the server and decoded
by the client. Time is **virtual**: latency, bandwidth and timeouts never sleep.

Everything below was read from `mosaic-server-test/src/main` and every snippet is compiled and run by
`mosaic-server-test/src/test/.../snippets/SkillSnippetsTest.kt` and `CustomComponentsSnippetsTest.kt`. When the two disagree, the source
wins: re-read it. For the DSL that builds the screens see the `mosaic-server` skill; for the client
runtime the tests exercise see `mosaic` and `mosaic-client`.

A human-readable guide with the same content, every snippet compiled and run, lives in the showroom's
**Testing** tab (`sample-server/.../screens/testing/`, snippets in
`sample-server/src/test/.../testing_guide/`).

---

## 1. Setup

```kotlin
// build.gradle.kts of the backend
dependencies {
    testImplementation("dev.catbit:mosaic-server-test:2.1.0")
}

tasks.test {
    systemProperty("java.awt.headless", "true")
}
```

- **The headless flag is required on CI** (no display) and recommended everywhere: it keeps a
  Compose window from ever appearing. The `x-mosaic-*` platform headers a session sends come from
  its `DeviceProfile` (see §5, Devices), so they do not depend on the host or on the flag.
- The module brings Compose for desktop's Skiko runtime for macOS, Linux and Windows, so the same
  test runs on any developer machine and on CI.
- Sessions are **serialized** across the JVM (one global lock): tests that call `mosaicTest` never
  run two clients at once, even with parallel test execution.

## 2. When to use what

| Need | Use |
|---|---|
| A whole flow: start, click, type, navigate, see the result | `mosaicTest(server) { ... }` |
| The backend you ship (a Ktor `Application` module) | `ktorServer { myModule() }` |
| A quick fake backend, or a backend that is not Ktor | `lambdaServer { graph {..}; screen("id") {..}; route(..) }` |
| Slow, offline or flaky networks | `network = NetworkProfile.threeG` (or change `network` mid-test) |
| Phones, tablets, dark mode, locale, rotation | `device = DeviceProfile.tablet().copy(...)`, `rotate()` |
| Full disk, denied permissions, no camera, no connectivity | `resources = DeviceResources(...)` or `resources.*` mid-test |
| Pixel regressions | `assertScreenMatchesGolden("name")`, `tile(id).assertMatchesGolden("name")` |
| Checking screens without running a client | `screen.assertValid()`, `graph.assertRoundTrip()` |
| Your own tiles, events and triggers | `MosaicTestOptions(tileDefinitions, eventDefinitions, eventTriggerDefinitions)` and your serializer (§5, Custom components) |
| One renderer alone, without an app or a server | `runComposeUiTest { renderTile(renderer, tile) }` from `support` (§5) |

## 3. Quick start

```kotlin
private fun checkoutServer() = lambdaServer {
    graph { Graph(startEntryId = "cart") { entry("cart"); entry("done") } }
    screen("cart") {
        Screen(id = "cart") {
            Column(id = "cart_root") {
                Button(
                    id = "checkout",
                    text = "Checkout",
                    events = {
                        SendNetworkRequest(
                            id = "place_order",
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/orders",
                            method = httpPost(),
                            body = mapOf("items" to 2),
                            events = {
                                Navigate(trigger = EventTriggers.onSuccess(), destination = "done", navigatorId = "root")
                            }
                        )
                    }
                )
            }
        }
    }
    screen("done") {
        Screen(id = "done") { SimpleText(id = "thanks", text = "Thank you!") }
    }
    route("POST", "/orders") { TestResponse.json("""{"orderId":42}""") }
}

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

Every request the client makes goes to the session's server, whatever host the URL names.
`/orders` above is the path of `https://api.example.com/orders`; the server also receives the host
(`TestRequest.host`), so two services that share a path are told apart:
`route("GET", "/orders", host = "cdn.example.com") { ... }` answers only that host (a route without
`host` answers the rest), and `ktorServer` receives it as the `Host` header, so Ktor's
`host("cdn.example.com") { ... }` routing works.

## 4. The API

### `mosaicTest(server, device, network, resources, options) { ... }`

| Parameter | Default | What it is |
|---|---|---|
| `server` | required | `ktorServer { ... }` or `lambdaServer { ... }`. Closed when the session ends. |
| `device` | `DeviceProfile.phone()` | Screen, density, font scale, dark mode, locale, platform headers, insets. |
| `network` | `NetworkProfile.wifi` | Latency, bandwidth, offline, failure rate with a seed. |
| `resources` | `DeviceResources()` | Disk quota, denied permissions, camera, connectivity. |
| `options` | `MosaicTestOptions()` | Custom tile/event/trigger definitions, serializers, an extra Koin module, drawable resources, an initial deep link, the idle timeout (15 s of real time, on the monotonic clock: a jump of the wall clock, such as waking from sleep, does not expire it). |

A backend with custom schemas passes the client side of them, exactly as its app does. This is the
helper the sample backend's own tests use (`sample-server/src/test/.../SampleSession.kt`):

```kotlin
internal fun sampleTest(
    network: NetworkProfile = NetworkProfile.wifi,
    device: DeviceProfile = DeviceProfile.phone(),
    initialDeepLink: String? = null,
    block: MosaicTestSession.() -> Unit
) = mosaicTest(
    server = ktorServer(Application::module),
    device = device,
    network = network,
    options = MosaicTestOptions(
        tileDefinitions = listOf(AdaptiveNavigationTileDefinition, CodeViewerTileDefinition),
        eventTriggerDefinitions = listOf(OnAdaptiveNavigationItemClickEventTriggerDefinition),
        initialDeepLink = initialDeepLink,
        idleTimeoutMillis = 60_000
    ),
    block = block
)
```

`additionalKoinModule` adds the bindings a custom renderer or runner needs (a fake payment gateway
an `EventRunner` gets with `get<...>()`). The session's own bindings (HTTP client, file system,
database, permissions, camera, the runtime observer) always win over it.

### Session (`MosaicTestSession`)

| Member | What it does |
|---|---|
| `start(waitForIdle = true)` | Mounts the app. Returns once the first screen has loaded and settled, or on the client's failure screen as soon as its retry button is enabled, whatever made the app give up starting (offline, server error, a disk quota too small for the client's caches). |
| `waitForIdle()` | Waits until nothing runs, no request is pending and nothing changed for a short while, jumping virtual time to each pending network wait (latency, transfer, timeout); never to a time event's wait, so a `StartTimeLoop` that never ends does not keep it busy. Fails after `idleTimeoutMillis` of real time listing the events still running and the requests. |
| `waitUntil(description, timeoutMillis) { condition }` | Polls until `condition` holds, waiting for idle between polls. For what `waitForIdle` cannot see coming, such as work a custom runner does in real time. It does not move virtual time. |
| `advanceTimeBy(millis)` | Moves virtual time and Compose's frame clock by `millis`, from one pending wait to the next (network and time events), letting the app settle after each, so a countdown's next tick is timed from the previous one. The only way the time events (`StartCountdownTimer`, `StartTimeLoop`) move. Waits due later stay pending. Each wait passed costs about 0.2 s of real time: a 60-tick countdown took 13.5 s. |
| `clock` | The virtual clock: `clock.now` in virtual milliseconds. |
| `tile(id)` / `item(tileId, itemId)` | A handle on a tile or on an item of a tile (menu entry, tab, navigation item...). Looked up when a verb runs. |
| `clickText(text, substring = false)` | Clicks client UI that is not a tile, such as the failure screen's "Try again". |
| `currentScreen`, `backStack`, `backStack(navigatorId)` | Navigation state: the top screen id of the root navigator, the root stack, a nested navigator's stack. |
| `back()` | System back on the innermost navigator; returns whether something was popped. |
| `openDeepLink(link)` | Opens a deep link as the platform would (`"home/tiles"`, `"tiles/Button"`). |
| `requests` | Every request: `all`, `to(path)`, `toScreen(id)`, `unmatched`, `assertRequested(path, times)`, `assertNotRequested(path)`, `describe()`. Each `RecordedRequest` has `method`, `host`, `path`, `query`, `headers`, `bodyText`, `status`, `failure`, `sentAt`, `finishedAt`, `header(name)`, `queryParameter(name)`, `assertHeader`, `assertMosaicHeaders`. |
| `timeline` | Tile triggers, event starts and finishes and event triggers, in order: `entries`, `steps()`, `assertInOrder(...)`, `describe()`. |
| `network`, `device` | Writable mid-test: the next request uses the new network; a new device re-lays out the app. |
| `resources` | `diskQuota(bytes)`, `diskUsedBytes`, `grant`/`deny`/`revoke(permission)`, `camera(available, image)`, `connectivity(connected)`. |
| `seedPlainData`, `seedSegmentedData` | Data on the device before `start()` (fails after it). |
| `savedPlainData(key)`, `savedSegmentedData(segment, key)`, `savedFile(name)` | What the app saved. |
| `sendToBackground()`, `bringToForeground()`, `killAndRestore()`, `rotate()` | Lifecycle, process death with state restoration, rotation. |
| `capture()`, `assertScreenMatchesGolden(name, tolerance, config)` | Screenshot of the whole device, golden comparison. |

### Tiles (`MosaicTile`)

`exists`, `texts`, `assertExists()`, `assertDoesNotExist()`, `assertVisible()`, `assertHidden()`,
`assertText(expected, substring = false)`, `assertEnabled()`, `assertDisabled()`, `click()`,
`longPress()`, `type(text)`, `clearText()`, `scrollTo()`, `swipeUp/Down/Left/Right()`, `capture()`,
`assertMatchesGolden(name, tolerance, config)`. Failures name the screen and list the ids on it:
`Tile 'x' is not on screen 'home'. Ids on screen: [...]`.

A tile is found by the `testTag` every renderer puts on it (its id), and an item by
`itemTestTag(tileId, itemId)` (`"<tileId>/<itemId>"`): this is Rule 12 of `AGENTS.md`, so custom
renderers must follow it too to be reachable.

### Profiles in detail

**`DeviceProfile`** — every field reaches the running client:

| Field | Default | Effect |
|---|---|---|
| `widthDp`, `heightDp` | required | Window size; drives `widthClass`/`heightClass` (`androidx.window` bounds, the ones `AdaptiveVisibility` uses) and `orientation` (landscape when wider than tall; a square is portrait). |
| `density` | required | Pixels per dp: screenshots are `widthPx` x `heightPx` (`dp * density`, rounded). |
| `fontScale` | `1f` | `LocalDensity.fontScale`: text scales. |
| `darkMode` | `false` | What `isSystemInDarkTheme()` returns; a `SYSTEM_DEFAULT` color mode resolves to the dark scheme. Sent as `x-mosaic-dark-mode`. |
| `locale` | `"en-US"` | JVM default locale for the session (date formatting in Compose components) and `x-mosaic-locale`. |
| `platformName`, `deviceName`, `appVersion` | per preset; `appVersion = null` | `x-mosaic-platform-name`, `x-mosaic-device`, `x-mosaic-app-version`. |
| `osVersion`, `timezone`, `extraInfo` | `null` | `x-mosaic-os-version`, `x-mosaic-timezone` (`"<offset>|<id>"`, as the client writes it) and `x-mosaic-extra-info` (`"(key, value), (key, value)"`, as the client writes it). `timezone` (an id like `"America/Sao_Paulo"`, rejected when unknown) also becomes the JVM default time zone for the session. `null` keeps what the JVM running the test reports. |
| `insets` | `Insets.None` | Safe-area insets in dp, given to the app as window insets: `top` is the status bar, `bottom`/`start`/`end` the navigation bar, all four the system bars; the IME, cutout and waterfall insets stay zero. Turned by `rotated()`; no header carries them. |

`rotated()` swaps width and height and turns the insets; `session.rotate()` uses it. Presets:
`phone()` (412x915, density 2, `"Android"`), `tablet()` (1280x800, density 2, `"Android"`),
`desktop()` (1440x900, density 1, `"Jvm"`). Change one field with `copy(...)`.

**`NetworkProfile`** — `latencyMillis` (before the server sees the request), `bandwidthBytesPerSecond`
(`null` = instant; both bodies, the response in chunks so download progress moves), `offline`
(`ConnectException`, the server never sees it), `failureRate` 0.0–1.0 (`IOException`, connection
reset) drawn from `seed`. `transferMillis(bytes)` gives the virtual time a body takes. A total above
the request's timeout (its `TimeoutsSchema`, or the client's 20 s default; `Long.MAX_VALUE`, Ktor's
infinite timeout, never expires, as on the real client) fails with
`HttpRequestTimeoutException` when the timeout passes: before the server sees the request if latency
and the request body alone exceed it, otherwise after the server answered, while the response body
is still arriving.

**`DeviceResources`** — the session starts with it; `session.resources` changes it while the app runs:

| Field | Default | Mid-test | Effect |
|---|---|---|---|
| `diskQuotaBytes` | `null` (no limit) | `diskQuota(bytes)`, `diskUsedBytes` | Files and the database share it; see §5, Resources. |
| `deniedPermissions` | empty | `deny`, `grant`, `revoke` | `RequestPermission` with any of them fires `OnPermissionsDenied`, then `OnFailure`. |
| `cameraAvailable`, `cameraImage` | `true`, `null` | `camera(available, image)` | `TakePicture` fails without a camera; with one it returns `cameraImage` at once. |
| `connectivity` | `true` | `connectivity(connected)` | `false`: every request fails as a refused connection, `CheckIfHasInternetConnection` included, whatever the `NetworkProfile`. |

**`VirtualClock`** (`session.clock`) — `now` (virtual ms since the session started), `pendingWaits`
(waits not yet due, network and time events), `delay(millis)` (suspends in virtual time, as a network
wait). The session binds it as the client's `MosaicEventClock`, the clock `StartCountdownTimer` and
`StartTimeLoop` wait on.

### Timeline entries

`timeline.entries` are typed, for assertions the step strings cannot express:

| Entry | Fields |
|---|---|
| `TimelineEntry.TileTriggered` | `screenId`, `at`, `tileId`, `trigger`, `triggerName` |
| `TimelineEntry.EventStarted` | `screenId`, `at`, `eventId`, `eventType` (schema name without `EventSchema`), `origin` |
| `TimelineEntry.EventFinished` | `screenId`, `at`, `eventId`, `eventType` |
| `TimelineEntry.TriggerFired` | `screenId`, `at`, `eventId`, `trigger`, `triggerName` |

`at` is virtual time. `origin` says who started the event: `Origin.Event(parentId)` for a child of a
running event, `Origin.Tile(tileId)` for one of a tile's own events, started by the trigger that tile fired (the
client reports the tile, so two tiles firing `OnClick` are told apart; the screen's lifecycle
triggers, `OnDisplay` included, come from its root tile `mosaic::root`), and `Origin.Screen` for an
event run inline that is not a child of the event running it, such as the target of a
`TriggerEvent`. Every trigger a tile fires is recorded, whether or not an event listens, so the
root's `OnScreenStart`, `OnResume`, `OnPause` and `OnScreenStop` are always there. `timeline.startedEventIds` lists the ids of started events.

An overlay's triggers belong to the `Display*` event that opened it: a dialog closed by a button, by
a tap outside or by a new state of the screen shows up as `trigger:<displayId>:OnDismiss`, once,
after the dialog left the screen, and its children start from `Origin.Event(<displayId>)`.
`tile("<a tile of the dialog>").assertDoesNotExist()` holds by then.

### Your own server adapter

`ktorServer` and `lambdaServer` implement `MosaicTestServer`: `suspend fun handle(request:
TestRequest): TestResponse` plus `close()`. A backend that is neither (Spring, a recorded fixture)
implements it directly. `TestRequest` has `method`, `host` (the URL's host, `mosaic.test` for the
client's own requests), `path` (relative to the client's base URL, starting with `/`), `query`, `headers` (lower-case names), `body`, `bodyText`, `header(name)`,
`queryParameter(name)`. Answer with `TestResponse(status, body, contentType, headers)` or
`TestResponse.json(text)`; return `TestResponse.unmatched(request)` (404, `matched = false`) for what
you do not handle, and the session lists it in `requests.unmatched`. `handle` runs on the client's
IO threads, possibly concurrently.

### Timeline steps

`timeline.steps()` turns entries into strings that `assertInOrder` matches as a subsequence:

| Step | Entry |
|---|---|
| `tile:<tileId>:<Trigger>` | a tile interaction fired `<Trigger>`, whether or not one of its events listens to it |
| `start:<eventId>` | the event started |
| `trigger:<eventId>:<Trigger>` | the running event fired `<Trigger>`, whether or not a child listens |
| `end:<eventId>` | the event finished (only with `steps(includeFinished = true)`) |

Trigger names drop the `EventTrigger` suffix (`OnClick`, `OnSuccess`). Give the events you assert
on an explicit `id`; generated ids are random. The default `GetScreen` and `ChangeScreenState` of a
graph entry have fixed ids: `"<screenId>::getScreen"` and `"<screenId>::changeScreenState"`.

## 5. Recipes

### Your real Ktor backend

```kotlin
private val graph = Graph(startEntryId = "home") { entry("home") }
private val home = Screen(id = "home") { SimpleText(id = "title", text = "Welcome") }

private fun Application.myBackend() {
    install(ContentNegotiation) { json(MosaicSerializer().json) }
    routing {
        get("/initialGraph") { call.respond(graph) }
        get("/screens/home") { call.respond(home) }
    }
}

@Test
fun `the real backend module serves the home screen`() = mosaicTest(ktorServer { myBackend() }) {
    start()
    tile("title").assertText("Welcome")
    requests.toScreen("home").single().assertMosaicHeaders(platformName = "Android")
}
```

`ktorServer` runs the module in `ktor-server-test-host`; a path the module has no route for is
recorded as `unmatched`. Pass the module the backend's own `Application.module()` to test what ships.

### Offline, then back online

```kotlin
@Test
fun `offline shows nothing, and the same app works once the network is back`() =
    mosaicTest(checkoutServer(), network = NetworkProfile.offline) {
        start()
        assertNull(currentScreen)
        assertTrue(requests.all.all { it.failure != null })

        network = NetworkProfile.wifi
        clickText("Try again")
        waitForIdle()
        assertEquals("cart", currentScreen)
    }
```

### Slow networks in virtual time

```kotlin
@Test
fun `on 3G the order takes simulated time, not real time`() =
    mosaicTest(checkoutServer(), network = NetworkProfile.threeG) {
        start()
        val before = clock.now
        tile("checkout").click()
        waitForIdle()
        val order = requests.to("/orders").single()
        assertTrue(order.finishedAt!! - order.sentAt >= 400)
        assertTrue(clock.now > before)
    }
```

Presets: `instant` (no delay), `wifi` (20 ms, 50 Mbit/s), `fourG` (60 ms, 10 Mbit/s), `threeG`
(400 ms, 750 kbit/s), `flaky` (150 ms, 4 Mbit/s, one request in three fails), `offline`. A request
waits the latency, then the body streams at the bandwidth; the request's own `TimeoutsSchema` fires
in virtual time. `failureRate` draws from `seed`, so the same seed fails the same requests.

### Devices

```kotlin
@Test
fun `a dark tablet in Portuguese, turned to portrait`() = mosaicTest(
    checkoutServer(),
    device = DeviceProfile.tablet().copy(darkMode = true, locale = "pt-BR")
) {
    start()
    val first = requests.all.first()
    first.assertHeader("x-mosaic-locale", "pt-BR")
    first.assertHeader("x-mosaic-dark-mode", "true")
    rotate()
    assertEquals(DeviceProfile.Orientation.PORTRAIT, device.orientation)
}
```

Presets: `phone()` 412x915 dp (compact width), `tablet()` 1280x800 dp (large width, landscape),
`desktop()` 1440x900 dp (large width). `widthClass`/`heightClass` follow Material's breakpoints, so `AdaptiveVisibility` and
adaptive layouts react as on a device of that size.

### Resources

```kotlin
private fun downloadServer() = lambdaServer {
    graph { Graph(startEntryId = "home") { entry("home") } }
    screen("home") {
        Screen(id = "home") {
            Button(
                id = "download",
                text = "Download",
                events = {
                    DownloadFileToDisk(
                        id = "fetch_video",
                        trigger = EventTriggers.onClick(),
                        url = "https://cdn.example.com/video.bin",
                        method = httpGet(),
                        targetFileName = "video.bin"
                    )
                }
            )
        }
    }
    route("GET", "/video.bin") { TestResponse(status = 200, body = ByteArray(50_000)) }
}

@Test
fun `a full disk fires OnInsufficientDiskSpace`() = mosaicTest(downloadServer()) {
    start()
    resources.diskQuota(resources.diskUsedBytes + 10_000)
    tile("download").click()
    waitForIdle()
    assertTrue("trigger:fetch_video:OnInsufficientDiskSpace" in timeline.steps())
    assertNull(savedFile("video.bin"))
}
```

What each resource drives, as read in the client: over the disk quota `SaveFile` fires `OnFailure`
and `DownloadFileToDisk` fires `OnInsufficientDiskSpace` leaving no partial file; a denied
permission makes `RequestPermission` fire `OnPermissionsDenied` then `OnFailure`; with no camera
`TakePicture` fires `OnFailure`; `connectivity(false)` makes every request fail as a refused
connection. The client does not react to memory pressure, so there is no memory setting.

### Saved data and process death

```kotlin
private fun settingsServer() = lambdaServer {
    graph { Graph(startEntryId = "settings") { entry("settings") } }
    screen("settings") {
        Screen(id = "settings") {
            Button(
                id = "dark",
                text = "Dark theme",
                events = {
                    UpdateData(
                        trigger = EventTriggers.onClick(),
                        updates = { update(plainDataBase(), explicitUpdateData("theme", "dark")) }
                    )
                }
            )
        }
    }
}

@Test
fun `the chosen theme survives the process being killed`() = mosaicTest(settingsServer()) {
    seedPlainData("theme", "light")
    start()
    tile("dark").click()
    waitForIdle()
    killAndRestore()
    assertEquals("dark", savedPlainData("theme"))
    assertEquals("settings", currentScreen)
}
```

`killAndRestore()` sends the app to the background first (`OnPause`, `OnScreenStop`), keeps its
saved state, drops everything in memory (Koin graph, view models, in-memory holders) and recreates
it; files and the local database survive.

### Screenshots and goldens

```kotlin
@Test
fun `the confirmation screen looks the same`() {
    val goldens = GoldenConfig(directory = Files.createTempDirectory("goldens").toFile(), record = true)
    mosaicTest(checkoutServer()) {
        start()
        tile("checkout").click()
        waitForIdle()
        assertScreenMatchesGolden("confirmation", config = goldens)
        tile("thanks").assertMatchesGolden("thanks", tolerance = GoldenTolerance.Exact, config = goldens)
    }
}
```

(The snippet records into a temporary folder so it can run anywhere; a real test keeps the default
`GoldenConfig()`.)

Workflow:

1. Goldens live in `src/test/resources/mosaic-goldens/<os>/<name>.png`, `<os>` being `macos`,
   `linux` or `windows`: text and anti-aliasing differ per system, so **record on the system that
   compares**, usually CI.
2. Record: `MOSAIC_RECORD=true ./gradlew test`. The assertion writes the golden and passes. Gradle
   does **not** forward its own `-Dmosaic.record=true` to the test JVM; to use the property, forward
   it in `tasks.test { systemProperty("mosaic.record", System.getProperty("mosaic.record") ?: "false") }`.
3. Compare (the default): a missing golden fails naming the file; a mismatch writes
   `<name>.actual.png` and `<name>.diff.png` (differences in red) next to the golden and fails with
   the ratio of differing pixels.
4. `GoldenTolerance(channelThreshold = 8, maxDifferingRatio = 0.001)` is the default;
   `GoldenTolerance.Exact` demands identical pixels.

### Checking screens without a client

```kotlin
@Test
fun `every screen and the graph are valid`() {
    Graph(startEntryId = "home") { entry("home") }.assertRoundTrip()
    Screen(id = "home") {
        Button(
            id = "save",
            text = "Save",
            events = { Navigate(trigger = EventTriggers.onClick(), destination = "done", navigatorId = "root") }
        )
    }.assertValid()
}
```

- `assertRoundTrip(serializer)` — encodes and decodes with `MosaicSerializer` and fails on any
  difference. Pass the backend's serializer when it registers custom schemas.
- `assertNoDuplicateIds(serializer, registry)` — two tiles, or two events, with the same id on one
  screen. Each graph entry nested in a navigation tile is a screen of its own (its initial and
  failure content too), and content an event carries (`AddTiles`, `ReplaceTiles`…) is not counted.
- `assertValidEventChains(serializer, registry, allowed)` — an event waiting for a trigger its parent
  never fires, according to the `@Triggers` registry. The screen's own events and a nested entry's
  `initialEvents`/`failureEvents` are checked against the triggers a screen fires:
  `OnDisplay`, `OnScreenStart`, `OnScreenStop`, `OnResume`, `OnPause` and `OnSystemBroadcast`. Not
  checked: entries of `RunEvents`/`RunCancellableEvents`, events a `TriggerEvent` targets, and nodes
  the registry does not know. `allowed` accepts a chain
  wired on purpose (a demo showing that `OnFailure` never comes).
- `assertValid(serializer, registry, allowedChains)` — all three.
- `tree(serializer, registry)` — the schema tree (`node(id)`, `tile<T>(id)`, `event<T>(id)`,
  `tiles`, `events`), each `SchemaNode` with `type`, `kind`, `id`, `path`, `parent`, `trigger`.

A backend with custom schemas passes its registry: `BuiltInTriggerRegistry + MyTriggerRegistry`
(the one `mosaic-ksp` generates for its schema module).

### Custom components (your own tiles, events and triggers)

The session's client is built with the same `mosaicDependencyInjectionConfig` an app uses, so a
custom component is tested on the client that renders it: pass its definitions in
`MosaicTestOptions`, and the server side of it through your serializer. Nothing else is special:
tiles are found by their tag, the timeline records their triggers, and their runners get their
dependencies from `additionalKoinModule`.

The component used below: a `Rating` tile (stars that fire `OnRated` with the star as data) and a
`SubmitRating` event (calls a `RatingGateway` from Koin, then fires `OnSuccess`).

```kotlin
// mosaic-core side: the schemas and the trigger
@Immutable
@Serializable
@SerialName("OnRated")
object OnRatedEventTrigger : EventTrigger

@Immutable
@Triggers([OnRatedEventTrigger::class])
@Serializable
@SerialName("Rating")
data class RatingTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("max") val max: Int
) : TileSchema

@Immutable
@Triggers([OnSuccessEventTrigger::class, OnFailureEventTrigger::class])
@Serializable
@SerialName("SubmitRating")
data class SubmitRatingEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("productId") val productId: String
) : EventSchema
```

```kotlin
// mosaic-server side: the DSL and the serializer that knows the custom schemas
internal class RatingTileSchemaBuilder(
    private val id: String,
    private val max: Int,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility
) : TileSchemaBuilder<RatingTileSchema>() {
    override fun build() = RatingTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        max = max
    )
}

fun TileSchemaBuilderScope.Rating(
    id: String = randomId(),
    max: Int = 5,
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    searchableTerms: List<String>? = null,
    visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
) {
    addBuilder(RatingTileSchemaBuilder(id, max, events, style, searchableTerms, visibility))
}

internal class SubmitRatingEventBuilder(
    private val id: String,
    private val trigger: EventTrigger,
    private val productId: String,
    private val events: EventSchemaBuilderScope.() -> Unit
) : EventSchemaBuilder<SubmitRatingEventSchema>() {
    override fun build() = SubmitRatingEventSchema(
        id = id,
        trigger = trigger,
        events = EventSchemaBuilderScope().apply(events).build(),
        productId = productId
    )
}

fun EventSchemaBuilderScope.SubmitRating(
    id: String = randomId(),
    trigger: EventTrigger,
    productId: String,
    events: EventSchemaBuilderScope.() -> Unit = {}
) {
    addBuilder(SubmitRatingEventBuilder(id, trigger, productId, events))
}

val ratingSerializer = MosaicSerializer(
    tileSerializers = mapOf(RatingTileSchema::class to RatingTileSchema.serializer()),
    eventSerializers = mapOf(SubmitRatingEventSchema::class to SubmitRatingEventSchema.serializer()),
    eventTriggerSerializers = mapOf(OnRatedEventTrigger::class to OnRatedEventTrigger.serializer())
)
```

```kotlin
// mosaic-client side: renderer (tagged, Rule 12), holders, runner and definitions
fun interface RatingGateway {
    suspend fun submit(productId: String, stars: Int)
}

object RatingTileRenderer : TileRenderer<RatingTileSchema> {
    @Composable
    override fun TileRenderingScope.Render(tileSchema: RatingTileSchema) {
        with(tileSchema) {
            Row(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
            ) {
                (1..max).forEach { star ->
                    TextButton(
                        onClick = { triggerEvent(OnRatedEventTrigger, data = star) },
                        modifier = Modifier.testTag(itemTestTag(tileSchema.id, "star$star"))
                    ) { Text("$star") }
                }
            }
        }
    }
}

class RatingTileHolder(
    override val id: String,
    override var tile: RatingTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<RatingTileSchema>() {
    override fun getTileSchema() = tile.copy(events = events.immutableMapTo { it.get() })
}

object RatingTileHolderBuilder : TileHolderBuilder<RatingTileSchema, RatingTileHolder> {
    override fun BuilderScope.build(tileModel: RatingTileSchema) = with(tileModel) {
        RatingTileHolder(id = id, tile = tileModel, events = events.buildEventHolders())
    }
}

object RatingTileDefinition : TileDefinition<RatingTileSchema> {
    override val tileSchemaClass = RatingTileSchema::class
    override val tileRenderer = RatingTileRenderer
    override val tileHolderBuilder = RatingTileHolderBuilder
}

object SubmitRatingEventRunner : EventRunner<SubmitRatingEventSchema> {
    override suspend fun EventRunningScope.runEvent(event: SubmitRatingEventSchema) {
        runSafely(onError = { onTrigger(EventTriggers.onFailure(), data = it) }) {
            get<RatingGateway>().submit(event.productId, incomingData as Int)
            onTrigger(EventTriggers.onSuccess())
        }
    }
}

class SubmitRatingEventHolder(
    override val id: String,
    override var event: SubmitRatingEventSchema,
    override val trigger: EventTrigger,
    override val events: List<EventHolder<*>>?,
    override val tiles: List<TileHolder<*>>? = null
) : EventHolder<SubmitRatingEventSchema>() {
    override fun getEventSchema() = event.copy(events = events?.immutableMapTo { it.get() })
}

object SubmitRatingEventHolderBuilder : EventHolderBuilder<SubmitRatingEventSchema, SubmitRatingEventHolder> {
    override fun BuilderScope.build(eventSchema: SubmitRatingEventSchema) = with(eventSchema) {
        SubmitRatingEventHolder(id = id, event = eventSchema, trigger = trigger, events = events.buildEventHolders())
    }
}

object SubmitRatingEventDefinition : EventDefinition<SubmitRatingEventSchema> {
    override val eventSchemaClass = SubmitRatingEventSchema::class
    override val eventRunner = SubmitRatingEventRunner
    override val eventHolderBuilder = SubmitRatingEventHolderBuilder
}

object OnRatedEventTriggerDefinition : EventTriggerDefinition<OnRatedEventTrigger> {
    override val eventTriggerClass = OnRatedEventTrigger::class
}
```

A session with them. The client needs the definitions; the server, the serializer (a `ktorServer`
module already installs yours):

```kotlin
private fun productScreen() = Screen(id = "product") {
    Rating(
        id = "rating",
        events = {
            SubmitRating(
                id = "submit",
                trigger = OnRatedEventTrigger,
                productId = "p1",
                events = {
                    Navigate(id = "to_thanks", trigger = EventTriggers.onSuccess(), destination = "thanks", navigatorId = "root")
                }
            )
        }
    )
}

@Test
fun `a custom tile, event and trigger run on the session's client`() {
    val submitted = mutableListOf<Pair<String, Int>>()
    mosaicTest(
        server = lambdaServer(serializer = ratingSerializer) {
            graph { Graph(startEntryId = "product") { entry("product"); entry("thanks") } }
            screen("product") { productScreen() }
            screen("thanks") { Screen(id = "thanks") { } }
        },
        options = MosaicTestOptions(
            tileDefinitions = listOf(RatingTileDefinition),
            eventDefinitions = listOf(SubmitRatingEventDefinition),
            eventTriggerDefinitions = listOf(OnRatedEventTriggerDefinition),
            additionalKoinModule = module {
                single<RatingGateway> { RatingGateway { productId, stars -> submitted += productId to stars } }
            }
        )
    ) {
        start()
        tile("rating").assertVisible()

        item("rating", "star4").click()
        waitForIdle()

        assertEquals(listOf("p1" to 4), submitted)
        assertEquals("thanks", currentScreen)
        timeline.assertInOrder("tile:rating:OnRated", "start:submit", "trigger:submit:OnSuccess", "start:to_thanks")
    }
}
```

- **Tag the custom renderer**: `.testTag(tileSchema.id)` on the root and `itemTestTag(tileId,
  itemId)` on each item with an id. Without them the tile renders but `tile(id)`/`item(...)` fail
  with "not on screen"; `clickText` is the only way in.
- **The trigger reaches the timeline** when the renderer fires it through `triggerEvent(...)` and
  the runner through `onTrigger(...)`; the step drops the `EventTrigger` suffix (`OnRated`).
- **The test needs the client classes on its classpath**: add the module that holds your
  definitions as `testImplementation` (the sample adds `projects.sampleClient.shared`).
- **`additionalKoinModule` cannot replace the session's bindings** (HTTP client, file system,
  database, permissions, camera, observer); it adds your own.

Validating custom screens without a client needs your serializer and your registry. In a real
project the registry is the one `mosaic-ksp` generates for the schema module
(`BuiltInTriggerRegistry + AppTriggerRegistry`); the test builds the same thing by hand:

```kotlin
private val ratingRegistry = TriggerRegistry(
    mapOf(
        "Rating" to NodeTriggers(NodeKind.TILE, listOf(FiredTrigger("OnRated"))),
        "SubmitRating" to NodeTriggers(NodeKind.EVENT, listOf(FiredTrigger("OnSuccess"), FiredTrigger("OnFailure")))
    )
)

@Test
fun `custom schemas are validated with their serializer and registry`() {
    val registry = BuiltInTriggerRegistry + ratingRegistry
    productScreen().assertValid(ratingSerializer, registry)
    assertEquals(5, productScreen().tree(ratingSerializer, registry).tile<RatingTileSchema>("rating").max)

    val waitsForAClick = Screen(id = "product") {
        Rating(id = "rating", events = { SubmitRating(id = "submit", trigger = EventTriggers.onClick(), productId = "p1") })
    }
    val failure = assertFails { waitsForAClick.assertValidEventChains(ratingSerializer, registry) }
    assertTrue("OnClick" in failure.message.orEmpty(), failure.message)
}
```

Without your registry the custom nodes are unknown and their chains are silently skipped; without
your serializer `assertRoundTrip`/`tree` fail with "cannot be encoded ... Register the schema in the
MosaicSerializer the server uses".

### A renderer alone (`support` package)

`dev.catbit.mosaic.server.test.support` holds a harness for testing a renderer on its own. It
renders one tile with its renderer, without an app, a server or a session: the fastest way to test
what a custom renderer draws and which UI event it emits. It runs in a plain `runComposeUiTest`,
not inside `mosaicTest`:

```kotlin
@OptIn(ExperimentalTestApi::class)
@Test
fun `the renderer alone fires OnRated with the star as data`() = runComposeUiTest {
    val fired = mutableListOf<UIEvent>()
    val submit = SubmitRatingEventSchema(id = "submit", trigger = OnRatedEventTrigger, events = null, productId = "p1")
    renderTile(
        renderer = RatingTileRenderer,
        tile = RatingTileSchema(
            id = "rating",
            events = persistentListOf(submit),
            style = wrapStyle,
            searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE,
            max = 3
        ),
        onEvent = { fired += it }
    )

    onNodeWithTag(itemTestTag("rating", "star2")).performClick()

    val event = fired.single() as UIEvent.EventSchemaHolderUIEvent
    assertEquals(2, event.data)
    assertEquals("rating", event.originTileId)
    assertEquals(listOf<EventSchema>(submit), event.events)
}
```

`renderTile(renderer, tile, onEvent, childRenderers, drawables, density, broadcastChannel,
koinModule, providers)` draws inside `MaterialTheme` on a white box with 8 dp of padding;
`onEvent` receives the `UIEvent`s. `triggerEvent` emits an `EventSchemaHolderUIEvent` on every
call, carrying `events` (the tile's events that listen to the trigger, an empty list when none
does), `data`, `originTileId` and `trigger`; to assert that nothing would run, check `events`, not
the number of UI events. Also there: `wrapStyle`, `clickablePixels()`, `PixelMap.at(x, y)`,
`themeColor { primary }`, and for restoration tests `Recreation`, `mosaicContent`, `recreate` and
`awaitText`, with a `FakeMosaicRepository` serving a fixed graph.

## 6. Pitfalls

- **Assert after `waitForIdle()`.** `click()` only performs the gesture; the events it starts, and
  their requests, complete during the next `waitForIdle()` (or `advanceTimeBy`).
- **`Navigate` pushes the destination at once.** `backStack`/`currentScreen` already show it while
  its screen request is still pending; its content appears only after the request completes.
- **Give asserted events an `id`.** `timeline` steps and `requests` use ids; generated ones change
  every run.
- **`TriggerEvent` runs its target inline whatever the target's trigger**, and `RunEvents`/
  `RunCancellableEvents` run their whole list: that is why the chain check skips them.
- **A tight disk quota from the start.** The client's caches count against `diskQuota`. With
  20 000 bytes from the start, the client shows its failure screen right after `/version` and never
  asks for `/initialGraph`; `start()` returns there, with `currentScreen` null. 40 000 bytes was
  enough. To test a full disk on a running app, set the quota with `resources.diskQuota(bytes)` after
  `start()`.
- **Offline start**: `start()` returns on the failure screen (no `currentScreen`); press its retry
  with `clickText("Try again")` after restoring the network.

## 7. Limitations (read in the code, as of this version)

- **Ktor server timeouts are real.** `ktorServer` answers through `ktor-server-test-host`; anything
  the module itself waits for (a `delay` in a route) takes real time. The client's
  `TimeoutsSchema` and the simulated network are virtual.
- **Platform headers come from the profile, not from the client.** The session rewrites
  `x-mosaic-platform-name`, `-device`, `-screen-size`, `-screen-density`, `-locale` and `-dark-mode`
  from the `DeviceProfile` on every request, so a test never sees the host's readings (headless,
  the JVM client reports the screen as `unknown`, and its device name and dark mode are the host
  machine's). `x-mosaic-os-version`, `-extra-info` and `-timezone` come from the profile when it
  sets `osVersion`, `extraInfo` and `timezone`, and are the host's otherwise.
- **Items without a tag.** `ButtonGroup` items (Material 3's `clickableItem`/`toggleableItem` take no
  `modifier`) and `RichText` link spans (text ranges, not nodes) have no `itemTestTag`: find them by
  text (`clickText`) or click the tile.
- **The title of a `MEDIUM` or `LARGE` `TopAppBar` counts once.** Material draws it twice, one for
  each state of the bar, and hides one from accessibility; `tile(id)` leaves the hidden copy out.
  An id really used by two tiles still fails.
- **Capturing a device larger than every preset, assigned after start.** The test window is a
  square sized when the session starts, for the starting device and every preset (rotated or not),
  so switching among `phone()`, `tablet()` and `desktop()` works fully. A larger custom device
  assigned later grows the window, so layout and interactions follow it, but Compose cuts captures
  to the starting size: `capture()`, `tile(id).capture()` and the goldens fail saying so. Start the
  session with that device to capture it.
- **One session at a time.** Sessions are serialized across the JVM; parallel test classes queue.

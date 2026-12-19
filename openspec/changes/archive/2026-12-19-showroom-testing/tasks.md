# Tasks

## 1. Tab, hub and snippet sync

- [x] 1.1 Add `HomeEntries.Testing` (`testing`, "Testing", icon `science`, after Mechanisms) and a `TestingScreenBuilder` mirroring `MechanismsScreenBuilder` (hero + `ShowroomDocHub(testingHubGroups)`), registered with the other screen builders; verify `:sample-server:test` passes, including `SampleGraphDeepLinksTest`'s tab loop opening `home/testing`.
- [x] 1.2 Add `testingHubGroups` (the six groups of design §2, initially with the "Overview and setup" page only) to `DocPages.kt` with hub `"testing"` and merge it into `docPagesById`; verify a new sample test opens `docs/testing_overview_and_setup` from the hub and that back returns to the Testing hub.
- [x] 1.3 Create `sample-server/src/test/kotlin/.../testing_guide/` with the region convention and `TestingGuideSnippetsSyncTest` (every Kotlin example on a Testing page equals a `// region <page>/<name>` of the snippet tests after `KotlinSnippetFormatter`, every region is used, the Gradle block equals the README and skill one); verify it fails when a page block is edited alone and passes once both match.
- [x] 1.4 Extend `SampleScreensValidTest` to the Testing hub and every Testing doc page; verify it runs over them (check the test XML).

## 2. Start here

- [x] 2.1 Write "Overview and setup": what the module is, what a session runs, when to use each tool, the dependency and headless setup, a first test, how sessions are serialized; every snippet compiled by a test; verify with `:sample-server:test` (snippets + sync).
- [x] 2.2 Write "Pitfalls and limitations": each pitfall and limitation of the skill (§6, §7) with the reason read in the code and the way around it, each backed by a test where it can be shown (real-time timers with `waitUntil`, offline start on the failure screen, cache against the disk quota, attribution by trigger); verify with `:sample-server:test`.

## 3. Driving the app

- [x] 3.1 Write "The session": `mosaicTest` and its parameters, `start(waitForIdle)`, `waitForIdle` (idle rule, `idleTimeoutMillis`, its failure message from a run), `waitUntil`, `advanceTimeBy`, `clock`, `currentScreen`, `backStack`, `backStack(navigatorId)`, `back()`, `openDeepLink`, `clickText`, writable `network`/`device`, the `MosaicTestOptions` card; edge cases per member; verify with `:sample-server:test`.
- [x] 3.2 Write "Servers": `ktorServer` (routing of every request by path, real Ktor time), `lambdaServer` (`graph`, `version`, `screen`, `route`, `serializer`, unmatched requests), a custom `MosaicTestServer` with the `TestRequest` and `TestResponse` cards; verify with `:sample-server:test`.
- [x] 3.3 Write "Tiles and items": `tile(id)`, `item(tileId, itemId)`, every `MosaicTile` property, verb and assertion, lazy lookup, the "not on screen" failure message from a run, scrolling, typing into fields; verify with `:sample-server:test`.
- [x] 3.4 Write "Test tags": Rule 12, `testTag(tileSchema.id)` before `styledWith`, `itemTestTag(tileId, itemId)` and which tiles tag items, the `ButtonGroup` and `RichText` exceptions, tagging a custom renderer, finding untagged UI with `clickText`; verify with `:sample-server:test`.

## 4. The simulated device

- [x] 4.1 Write "Device profile": every field with default and effect, `widthClass`/`heightClass`/`orientation`/`widthPx`/`heightPx`, `rotated()`, presets, the `Insets` card and why they are not applied, headers sent; verify with `:sample-server:test`.
- [x] 4.2 Write "Network profile": every field, presets with their numbers, chunked transfer, timeouts in virtual time, offline and failure-rate errors, `seed`, changing `network` mid-test; verify with `:sample-server:test`.
- [x] 4.3 Write "Device resources": every field and mid-test call, disk quota on files and database (including the screen cache pitfall), permissions, camera, connectivity, the trigger each one makes the client fire; verify with `:sample-server:test`.

## 5. Observing

- [x] 5.1 Write "Requests": `RequestLog` members, the `RecordedRequest` card (timing, failure, status), `assertRequested`/`assertNotRequested`, `assertHeader`, `assertMosaicHeaders`, `unmatched`, `describe()` output from a run; verify with `:sample-server:test`.
- [x] 5.2 Write "Timeline": `entries`, `steps(includeFinished)`, `assertInOrder` (subsequence rule, its failure message from a run), `startedEventIds`, `describe()`, the `TimelineEntry` and `Origin` cards, attribution by trigger, explicit event ids; verify with `:sample-server:test`.
- [x] 5.3 Write "Saved data and lifecycle": `seedPlainData`/`seedSegmentedData` (and after `start()`), `savedPlainData`, `savedSegmentedData`, `savedFile`, `sendToBackground`, `bringToForeground`, `killAndRestore`, `rotate`, what survives each; verify with `:sample-server:test`.
- [x] 5.4 Write "Screenshots and goldens": `capture()`, `assertScreenMatchesGolden`, `tile(id).assertMatchesGolden`, the `GoldenTolerance` and `GoldenConfig` cards, directories per OS, `.actual`/`.diff` files, recording with `MOSAIC_RECORD=true` and the `-D` caveat, the missing-golden message from a run; verify with `:sample-server:test`.

## 6. Without the app and extending

- [x] 6.1 Write "Validation without a client": `assertRoundTrip` (screen and graph), `assertNoDuplicateIds` (scopes, payloads), `assertValidEventChains` (what is and is not checked, `allowed`), `assertValid`, `tree` with the `SchemaTree` and `SchemaNode` cards, each failure message from a run; verify with `:sample-server:test`.
- [x] 6.2 Write "A renderer alone": the `support` package, `renderTile` and its parameters, `wrapStyle`, pixel helpers, `themeColor`, the restoration helpers, when to prefer it over a session; verify with `:sample-server:test`.
- [x] 6.3 Write "Custom tiles, events and triggers": definitions in `MosaicTestOptions`, the serializer on the server, Koin bindings and what cannot be replaced, tags on the renderer, validation with a custom registry; the full Rating example compiled in `sample-server` tests; verify with `:sample-server:test`.

## 7. Entry points, docs and verification

- [x] 7.1 Link the topic from the Get Started "Testing your backend" entry and the About card of `mosaic-server-test`; update `skill/mosaic-server-test/SKILL.md` (pointer to the showroom topic, plus any correction found while writing the pages), `AGENTS.md`, `ROADMAD.md` (`showroom-testing` done), `.agents/context/handoff.md`, and `README.md` if it lists showroom sections; verify with a `grep` for each place and `:sample-server:compileKotlin`.
- [x] 7.2 Check the Testing hub and every page in the web client with Playwright at 1440x900 and 390x844 (open from the hub, open by `docs/` link, read to the end, back to the hub); fix what is wrong and report only what was seen.
- [x] 7.3 Run `:sample-server:test` and `:mosaic-server-test:test` one at a time and report the counts from the test XMLs and the time the sample suite takes.

## Workflow follow-up

- Archive `showroom-testing`, then merge `feat/mosaic-server-test` into `main` (fast-forward), as the maintainer decided.

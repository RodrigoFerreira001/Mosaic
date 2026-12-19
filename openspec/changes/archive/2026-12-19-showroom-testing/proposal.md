# Proposal

## Why

`mosaic-server-test` shipped with a skill and one Get Started entry, but the showroom, the place a developer goes to learn Mosaic, has no guide to testing a Mosaic backend. Everything a backend developer needs (sessions, servers, profiles, the timeline, goldens, validators, custom components, the test tags of Rule 12) is spread across a skill file and KDoc. The maintainer asked for a Testing entry in the showroom navigation rail, at the level of Tiles, Events and Mechanisms, written with the same rigor as the tile and event detail pages. The work goes on the `feat/mosaic-server-test` branch, which merges into `main` once this guide is done.

## What Changes

- A new **Testing** entry in the showroom navigation rail (`home/testing`), next to Tiles, Events, Extend and Mechanisms, opening a hub of grouped guide pages.
- One guide page per subject, covering everything the `mosaic-server-test` skill covers: overview and setup; the session (`mosaicTest`, `start`, `waitForIdle`, `waitUntil`, `advanceTimeBy`, navigation, lifecycle); servers (`ktorServer`, `lambdaServer`, a custom `MosaicTestServer`); finding and driving tiles and items (`tile`, `item`, `clickText`, every `MosaicTile` verb and assertion); the device profile; the network profile; device resources; requests; the timeline; saved data and process death; screenshots and goldens; validating screens without a client; custom tiles, events and triggers; a renderer alone (`support` package); test tags (Rule 12, `testTag`, `itemTestTag`, the `ButtonGroup` and `RichText` exceptions); pitfalls and limitations.
- Every page is a guide, not a runner: the pages **do not run tests**. For every member, parameter, preset and variant they state what it does, the values it accepts, its default, its behavior in edge cases (empty, missing, repeated, failing, timing out) and give the code that uses it, as the `UpdateTiles`, `EvaluateData` and `Navigate` pages do.
- Every code sample on the pages is compiled and run by a test in `sample-server/src/test`, and a test fails when a page's snippet drifts from the compiled one. Every statement about results (a failure message, a timeline step, a header value) is taken from the code or from a run of that test.
- Entry points to the new topic: the Get Started "Testing your backend" entry and the About card for `mosaic-server-test` link to it.

## Capabilities

### New Capabilities
- `showroom-testing-guide`: the Testing topic of the showroom: its navigation entry, its hub, the set of guide pages and what each must document, how its code samples stay compiled and in sync, and how the pages are verified.

### Modified Capabilities
(none)

## Impact

- **Affected modules:** `sample-server` only (showroom screens, doc pages, graph entries, tests) and its tests. `sample-client` is not changed: the rail item comes from the server's `HomeEntries`.
- **Docs:** `skill/mosaic-server-test/SKILL.md` and `AGENTS.md` point to the showroom topic; `ROADMAD.md` marks `showroom-testing`; `.agents/context/handoff.md` records it. `README.md` gets a link if it lists showroom sections.
- **No framework change:** `mosaic-core`, `mosaic-server`, `mosaic-client` and `mosaic-server-test` are not modified. No Tile or Event is created, changed or removed, so no Rule 8 sync target (KDoc, catalogs, parity matrix) is impacted. If writing a page reveals a framework bug or a wrong KDoc, it is reported to the maintainer, not fixed silently inside this change.
- **Out of scope:** running tests from the showroom or in the browser; documenting the client's own test suites (`mosaic-client` jvmTest); a showroom page per `mosaic-client` renderer test; the `kover-coverage` change; any version bump.

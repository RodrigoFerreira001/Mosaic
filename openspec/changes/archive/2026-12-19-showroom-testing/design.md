# Design

## Context

- The showroom already has two hubs of long-form pages built on the same machinery: Style and Mechanisms. A hub screen (`ShowroomHubScaffold` + `ShowroomHubHero` + `ShowroomDocHub`) lists `DocHubGroup`s of `DocPage`s; each `DocPage` is a list of `DocPageSection`s (paragraphs, a `DocTable`, `DocVariant`s, `DocExample`s with code, callouts), registered in `docPagesById` and served by `DocPageScreenBuilder` under the existing deep link `docs/{page}`, with slugs from `docPageSlug(hub, title)`.
- Rail entries come from the server's `HomeEntries` enum: the `AdaptiveNavigation` tile, the home graph's nested entries and the `home/<tab>` deep links all iterate it. A new tab needs an enum value and a screen builder, and nothing in `sample-client`.
- Code shown with `CodeViewerTileSchema.Language.KOTLIN` is reformatted by `KotlinSnippetFormatter` on the server before it is sent.
- `sample-server` tests already depend on `mosaic-server-test` and `sample-client:shared` (`SampleSession.kt`), and `SampleScreensValidTest` validates every graph screen.
- The content source is `skill/mosaic-server-test/SKILL.md` and the module's KDoc, both written from the code. See proposal.md for the why.

## Goals / Non-Goals

**Goals:**
- A Testing hub and its pages built entirely from the existing doc page machinery, so they look and behave like Style and Mechanisms.
- Code samples that cannot drift from compiled code, checked by the normal `:sample-server:test`.
- The rigor of the `UpdateTiles`, `EvaluateData` and `Navigate` pages: a card per member, parameter, preset and type, with edge cases.

**Non-Goals:**
- Interactive demos on Testing pages. The topic documents a JVM test library; nothing on the pages runs it.
- New showroom components. If a page needs a layout the existing sections cannot express, that is raised with the maintainer first.
- Changes to the framework modules or to `mosaic-server-test`.

## Decisions

### 1. A rail tab plus doc pages, not detail screens
Add `HomeEntries.Testing` (`id = "testing"`, label "Testing", icon `science`, after Mechanisms) and a `TestingScreenBuilder` mirroring `MechanismsScreenBuilder`. Pages are `DocPage`s in a new `testingHubGroups` list registered into `docPagesById` with hub `"testing"` (slugs `testing_<title>`), so they reuse `DocPageScreenBuilder`, the `docs/{page}` deep link and back navigation.
- *Alternative:* screens per subject with their own builders, like tile details. Rejected: more routes and graph entries for no gain; the doc page sections already carry paragraphs, tables, variants, code and callouts.

### 2. Pages and groups
Sixteen pages in six groups:

| Group | Pages |
|---|---|
| Start here | Overview and setup; Pitfalls and limitations |
| Driving the app | The session; Servers; Tiles and items; Test tags |
| The simulated device | Device profile; Network profile; Device resources |
| Observing | Requests; Timeline; Saved data and lifecycle; Screenshots and goldens |
| Without the app | Validation without a client; A renderer alone |
| Extending | Custom tiles, events and triggers |

Each page follows one shape: what it is and when to use it; a table of every member (name, type, default, what it does); then a section per member or group of members with the accepted values, the edge cases and the code; types it uses get their own table (the "card" of Rule 11); a "Good to know" section with the limitations that apply; links to the related pages.

### 3. Snippets live in tests, pages hold a copy, a test compares them
Every snippet is written in `sample-server/src/test/kotlin/.../testing_guide/` inside `// region <page>/<name>` markers, compiled and run as a test. The page holds the same text as a `DocExample`. A `TestingGuideSnippetsSyncTest` reads the region texts from the test sources and the Kotlin examples of every Testing page from `docPagesById`, normalizes them the way `KotlinSnippetFormatter` does (it runs the formatter on both), and fails when a page block matches no region or a region is used by no page, naming both.
- *Alternative:* generate the pages' code from the test sources at build time. Rejected: the main source set would read test sources, and the build would need a new generation step.
- *Alternative:* keep the code only on the pages. Rejected: Rule 11 forbids code that was never run.
- The `// region` markers are read by the sync test, so they are functional rather than explanatory comments (Rule 9); the same convention is already used by `SkillSnippetsTest` in `mosaic-server-test`.
- The Gradle setup block is not Kotlin code that a test can run; the sync test instead requires it to equal the block in `README.md` and in the skill, which the publish check of `mosaic-server-test` verified against Maven local.

### 4. Results shown on pages come from runs
When a page shows output (a failure message, `timeline.steps()`, `requests.describe()`, a header), the snippet's test asserts that output, and the page shows the text from the run. Messages that include run-specific data (random ids, virtual times) are shown with those parts explained, not invented.

### 5. Verification
- `:sample-server:test` runs the snippet tests and the sync test; `SampleScreensValidTest` extends to the Testing hub screen and every Testing doc page.
- `SampleGraphDeepLinksTest` already iterates `HomeEntries`, so `home/testing` is covered once the enum has the entry; a test opens one Testing page by `docs/` link and checks back returns to the hub.
- Each page is opened in the web client with Playwright at 1440x900 and 390x844 (hub, page, back), and only what was seen is reported.

## Risks / Trade-offs

- [Sixteen dense pages are a lot of text to keep correct] → every statement is written from the code or a run, and the snippet tests keep the code honest; findings that contradict the skill fix the skill too.
- [Snippet tests make `:sample-server:test` slower; sessions run one at a time] → small lambda servers, one session per test, no sample `Application` unless a page is about `ktorServer`; measure the suite time and report it.
- [Formatter normalization could hide a real difference] → the sync test compares formatted text exactly, and runs the formatter on both sides only because the server does so before display.
- [Mobile width: wide tables] → tables keep few columns; long member lists are split into sections; checked at 390x844.
- [A page reveals a framework bug or a wrong KDoc] → reported to the maintainer and recorded in the handoff, never worked around in the page.

## Migration Plan

None: an additive showroom tab. Implemented on `feat/mosaic-server-test`, which then merges into `main`.

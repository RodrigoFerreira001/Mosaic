# showroom-testing-guide Specification

## Purpose
The showroom's Testing topic: a complete, verified guide to testing a Mosaic backend with `mosaic-server-test`, reachable from the navigation rail and written with the rigor of the tile and event detail pages.

## Requirements

### Requirement: Testing entry in the navigation
The showroom SHALL show a Testing entry in its navigation (rail, bar or drawer, whichever the window size uses), next to Tiles, Events, Extend and Mechanisms. Selecting it SHALL open the Testing hub on the home navigator, and the link `home/testing` SHALL open the same hub.

#### Scenario: Selecting the entry
- **WHEN** a user selects Testing in the navigation
- **THEN** the Testing hub is shown and the Testing entry is the selected one

#### Scenario: Deep link
- **WHEN** the app opens `home/testing`
- **THEN** home is shown with the Testing hub on the home navigator

### Requirement: Hub of grouped guide pages
The Testing hub SHALL introduce the topic and list every guide page in groups, each page with its title and a one-sentence summary. Selecting a page SHALL open it, and each page SHALL be reachable by its own link under `docs/`. Going back from a page SHALL return to the hub.

#### Scenario: Opening a page from the hub
- **WHEN** a user selects a page in the hub
- **THEN** the page opens, and back returns to the Testing hub

#### Scenario: Page link
- **WHEN** the app opens the link of a Testing page
- **THEN** that page is shown

### Requirement: Complete coverage of the test module
The guide SHALL have one page per subject of `mosaic-server-test`: overview and setup, session, servers, tiles and items, test tags, device profile, network profile, device resources, requests, timeline, saved data and lifecycle, screenshots and goldens, validation without a client, a renderer alone, custom components, pitfalls and limitations. Every public member a test can use SHALL be documented on at least one page.

#### Scenario: Nothing public is left out
- **WHEN** the public API of `mosaic-server-test` is compared with the guide
- **THEN** every public function, property, parameter, preset and type a test can use is documented on a page

### Requirement: Detail rigor on every page
For every member, parameter, preset and variant it documents, a page SHALL state what it does, the values it accepts, its default and its behavior in the edge cases that apply, and SHALL show code that uses it.

#### Scenario: A parameter with a default
- **WHEN** a page documents `waitForIdle` and `idleTimeoutMillis`
- **THEN** it states the default, what happens when the app never settles, and what the failure message lists

#### Scenario: An edge case
- **WHEN** a page documents `seedPlainData`
- **THEN** it states that calling it after `start()` fails

### Requirement: Types get their own card
A type that a documented member takes or returns (for example `DeviceProfile`, `TimelineEntry`, `Origin`, `RecordedRequest`, `GoldenTolerance`) SHALL be documented with its own table of fields, not only named.

#### Scenario: A returned type
- **WHEN** a page documents `timeline.entries`
- **THEN** each `TimelineEntry` subtype and `Origin` has its fields listed

### Requirement: Statements come from the code or a run
Every statement on a Testing page SHALL be taken from the code of `mosaic-server-test` and the client, or from a run of the page's test. A statement that was neither read nor observed SHALL NOT appear.

#### Scenario: A behavior claim
- **WHEN** a page says what `connectivity(false)` makes a request do
- **THEN** that behavior is read in the transport code or asserted by the page's test

### Requirement: Pages document, they do not run
Testing pages SHALL NOT run tests, start a test session or call `mosaic-server-test` from the showroom. Results a reader would see when running a sample (a failure message, timeline steps, a request's headers) SHALL be shown as text taken from a real run of the corresponding test.

#### Scenario: Showing a failure message
- **WHEN** a page explains what a failing `assertText` reports
- **THEN** it shows the message that test produced, not a paraphrase

### Requirement: Compiled and synchronized code samples
Every code sample on a Testing page SHALL be compiled and run by a test of the sample server. A test SHALL fail when the code shown on a page differs from the compiled sample it comes from.

#### Scenario: A sample drifts
- **WHEN** a page's code is edited without changing the compiled sample, or the other way around
- **THEN** the sample server's tests fail naming the page and the sample

### Requirement: Limitations and exceptions are stated
The guide SHALL state the module's known limitations where they apply and on the pitfalls page: real Ktor server time, the platform headers that come from the profile only when it sets them, one session at a time, and the untagged items of `ButtonGroup` and the links of `RichText`.

#### Scenario: The Ktor time limitation
- **WHEN** a reader looks up whether a `delay` inside a Ktor route is simulated
- **THEN** the page says it takes real time, while the network profile, the client's timeouts and the time events run on virtual time moved by `advanceTimeBy`

### Requirement: Pages verified in the client
Every Testing page SHALL be checked in the web client at 1440x900 and 390x844 before the change is done: the page opens from the hub and from its link, its text and code are readable without overlap, and back returns to the hub.

#### Scenario: Mobile width
- **WHEN** a Testing page is opened at 390x844
- **THEN** its sections, tables and code are readable and the page scrolls to the end

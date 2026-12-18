# server-test-session Specification

## Purpose
Lets a backend developer run the real Mosaic client against their own server inside a unit test, drive it like a user and inspect what happened, without a window, an emulator or any Compose code.

## Requirements

### Requirement: Real client against the developer's server
A test session SHALL run the unmodified Mosaic client logic (holders, event runners, navigation, repository, serialization, renderers) offscreen, connected in process to the developer's server, with the screen and graph payloads passing through real JSON encode and decode.

#### Scenario: Server defined by a Ktor module
- **WHEN** a session is started with the developer's Ktor application module
- **THEN** the client loads the initial graph and the first screen from that module's routes and renders them

#### Scenario: Server defined by lambdas
- **WHEN** a session is started with an initial graph and screens declared as lambdas per screen id
- **THEN** the client requests and renders those screens with no Ktor dependency in the test

#### Scenario: Payload goes through JSON
- **WHEN** the server returns a screen
- **THEN** the client receives the JSON text and decodes it, so a schema that does not round-trip fails the test

### Requirement: Recorded requests
A session SHALL record every request the client sends to the server with method, url, query, headers and body, in order, and expose them for assertions.

#### Scenario: Navigation request is recorded
- **WHEN** a click navigates to a screen that needs a request
- **THEN** the recording holds that request with the query parameters and the standard `x-mosaic-*` headers

#### Scenario: Unmatched request fails visibly
- **WHEN** the client requests a screen id the server does not define
- **THEN** the client receives an error response and the recording marks the request as unmatched

### Requirement: Finding and asserting on tiles by id
A session SHALL let a test find a rendered tile by its id and assert that it exists, is visible or hidden, shows a given text and is enabled or disabled, with failure messages that name the id and the expected and actual state.

#### Scenario: Visible tile
- **WHEN** a test asserts a tile with id `save` is visible and it is rendered
- **THEN** the assertion passes

#### Scenario: Missing tile
- **WHEN** a test asserts a tile id that is not on the current screen
- **THEN** the assertion fails naming the id and listing the ids that are present

### Requirement: Driving the app like a user
A session SHALL support click, long press, typing, scrolling, back navigation, opening a deep link, waiting for idle and advancing virtual time, running the client's real handlers for each.

#### Scenario: Click runs the chain
- **WHEN** a test clicks a tile whose `OnClick` event chains to a network request and a navigation
- **THEN** the request is made, the navigation happens and the new screen is current once the session is idle

#### Scenario: Back pops the stack
- **WHEN** a test calls back after navigating forward
- **THEN** the previous screen becomes current

#### Scenario: Deep link
- **WHEN** a test opens a link the graph declares
- **THEN** the declared route is on the back stack and its last screen is current

### Requirement: Inspecting state
A session SHALL expose the current screen id, the back stack, and a timeline of every event run and every trigger fired, in order, with the tile or event id that originated each.

#### Scenario: Timeline order
- **WHEN** an event chain runs `onSuccess` into a second event
- **THEN** the timeline lists the first event, the `onSuccess` trigger and the second event, in that order

#### Scenario: Back stack
- **WHEN** a test reads the back stack after two navigations
- **THEN** it lists the root screen and both pushed screens in order

### Requirement: Saved data access
A session SHALL let a test read the plain and segmented data the app saved and seed values before the app starts.

#### Scenario: Read saved value
- **WHEN** an event saves a value under a key
- **THEN** the test reads the same key and gets that value

#### Scenario: Seeded value is used
- **WHEN** a test seeds a key before start and a screen reads it
- **THEN** the screen shows the seeded value

### Requirement: Lifecycle and process death
A session SHALL simulate moving the app to the background and back, and killing and restoring the process, restoring the navigation state the same way the real client does.

#### Scenario: Restore after process death
- **WHEN** a test navigates two screens deep and kills and restores the process
- **THEN** the same screen and back stack are current again

### Requirement: Isolation between tests
Each session SHALL start from a clean app, with no shared state, data, files or caches left from another session, and SHALL release everything it started when the test ends, including on failure.

#### Scenario: Two sessions in one class
- **WHEN** one test saves data and the next test starts a session
- **THEN** the second session has no saved data

#### Scenario: Failure still cleans up
- **WHEN** an assertion fails inside a session
- **THEN** the session is still closed and the next test runs normally

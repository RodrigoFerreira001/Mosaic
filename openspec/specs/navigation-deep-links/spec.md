# navigation-deep-links Specification

## Purpose
Lets a URL open a specific screen, at any depth of the navigator tree (root and nested graphs), with a sensible back stack. The backend declares which URLs exist, so deep links change without a client release.

## Requirements

### Requirement: Deep links are declared by the server on graph entries
A `Graph` entry SHALL be able to declare zero or more deep links. Each deep link has a URL pattern made of path segments and optional query keys, and resolves to a route: an ordered list of steps, each naming a navigator, a screen and the arguments it receives. An entry without deep links is unreachable by URL and otherwise unchanged. A graph payload without deep links SHALL decode and behave as before.

#### Scenario: Entry with a deep link
- **WHEN** the server declares the pattern `tiles/{event}` on the `tileDetails` entry
- **THEN** the client graph exposes that pattern with a route whose only step opens `tileDetails` on the `root` navigator

#### Scenario: Older payload
- **WHEN** the client receives a graph with no deep link fields
- **THEN** it decodes the graph and every navigation event behaves as before

### Requirement: Patterns match paths and queries with typed placeholders
A pattern SHALL match a link when every literal segment is equal and every placeholder captures a non-empty segment. Query keys in the pattern are matched regardless of order, and query keys not in the pattern are ignored. Captured values SHALL reach the destination as navigation arguments under the placeholder name. A link that matches no pattern is not a deep link.

#### Scenario: Path placeholder
- **WHEN** the link `tiles/Button` is resolved against `tiles/{event}`
- **THEN** the destination receives the argument `event` with the value `Button`

#### Scenario: Query keys are order-insensitive
- **WHEN** the link `search?page=2&q=abc` is resolved against `search?q={q}&page={page}`
- **THEN** the destination receives `q` and `page`

#### Scenario: Extra segment
- **WHEN** the link `tiles/Button/extra` is resolved against `tiles/{event}`
- **THEN** the pattern does not match

### Requirement: The most specific pattern wins
When more than one pattern matches a link, the app SHALL use the one with the most literal segments, then the most captured arguments. A tie SHALL be resolved by declaration order, so a given payload always resolves a link the same way.

#### Scenario: Literal beats placeholder
- **WHEN** `tiles/new` is resolved and both `tiles/new` and `tiles/{event}` are declared
- **THEN** `tiles/new` is used

### Requirement: A deep link builds a synthetic back stack
A route SHALL be able to declare parent steps that are placed before the target, in order, so that navigating up from a deep-linked screen leads to the screens a user would normally have come from. A route that declares none opens the target as the only entry of its navigator.

#### Scenario: Parents declared
- **WHEN** `tiles/Button` resolves to a route with the parent `home` and the target `tileDetails`
- **THEN** the root navigator holds `home` then `tileDetails`, and navigating up shows `home`

#### Scenario: No parents declared
- **WHEN** a route declares no parents
- **THEN** navigating up from the target leaves the navigator empty-handed exactly as navigating up from the first entry does today

### Requirement: Routes can target nested navigators
A route step SHALL be able to name a nested navigator. The root part of the route is applied immediately; each nested step is held until the navigator it names becomes available, then becomes that navigator's initial stack. A nested step whose navigator never becomes available is discarded when its hosting screen leaves the stack, without error.

#### Scenario: Tab deep link
- **WHEN** `home/events` resolves to a route with the root step `home` and a step for the nested navigator `home` showing `events`
- **THEN** the app opens `home` and the nested navigator shows `events`, not its start entry

#### Scenario: Navigator never appears
- **WHEN** the hosting screen is replaced before the nested navigator exists
- **THEN** the pending step is dropped and no navigation event fails

### Requirement: Invalid or unknown links fall back safely
A link that matches no pattern, or whose route names an unknown screen or navigator in the root graph, SHALL leave the app on its normal start destination (cold start) or on its current location (running app), and SHALL be logged. It SHALL NOT crash and SHALL NOT show an empty screen.

#### Scenario: Cold start with unknown link
- **WHEN** the app starts with the link `nothing/here`
- **THEN** it opens the graph start entry

#### Scenario: Running app with unknown link
- **WHEN** the app is running and receives the link `nothing/here`
- **THEN** the current location is unchanged

### Requirement: A link arriving at a running app replaces the stack
A matching link received while the app is running SHALL rebuild the navigator tree from the route (synthetic back stack included) instead of pushing on top of the current stack, so the result of a link does not depend on where the user was.

#### Scenario: Link while deep in the app
- **WHEN** the user is three screens deep and a link to `home/about` arrives
- **THEN** the stack becomes the synthetic stack of that link and the previous screens are gone

### Requirement: Platform entry points
The app SHALL accept deep links from: the initial browser location on web; the data of the launching `Intent` and of later intents on Android; an initial link given at startup and later links pushed by the host on every platform. A link is a URL or a path; scheme and host are ignored by matching.

#### Scenario: Android cold start
- **WHEN** Android launches the app from an intent whose data is `https://example.com/tiles/Button`
- **THEN** the route of `tiles/Button` is applied

#### Scenario: Android new intent
- **WHEN** the running Android app receives a new intent with link data
- **THEN** the route of that link is applied

#### Scenario: Web address bar
- **WHEN** the page is opened at `/#tiles/Button`
- **THEN** the route of `tiles/Button` is applied on start

### Requirement: Navigation arguments from a link are strings unless declared
Values captured from a URL SHALL reach the destination as strings. A pattern placeholder SHALL be able to declare a type (`int`, `long`, `double`, `boolean`) so the destination receives a typed value; a value that does not parse as the declared type makes the pattern not match.

#### Scenario: Typed placeholder
- **WHEN** `items/42` is resolved against `items/{id:int}`
- **THEN** the destination receives `id` as the integer 42

#### Scenario: Value does not parse
- **WHEN** `items/abc` is resolved against `items/{id:int}`
- **THEN** the pattern does not match

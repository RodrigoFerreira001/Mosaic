# screen-navigation-arguments Specification

## Purpose
Defines what a navigation entry carries and how a screen loads itself from it, so that a screen opened by an event, by a link or by restoration behaves the same. It also draws the line around the global one-shot holders, which cannot be restored.

## Requirements

### Requirement: An entry is its screen id plus its arguments
A screen's content SHALL be determined by its screen id and the arguments it was opened with, and nothing staged elsewhere before navigating. The same id and arguments SHALL produce the same request for content whether the entry was created by `Navigate`, by a deep link, or by restoration.

#### Scenario: Same entry, three origins
- **WHEN** `tileDetails` with `event = Button` is opened by `Navigate`, by the link `tiles/Button` and by restoration
- **THEN** the content request is identical in the three cases

### Requirement: GetScreen sends the entry's arguments as query parameters
`GetScreen` and `RefreshScreen` SHALL send the arguments of the screen they run in as query parameters of the screen request by default. An event SHALL be able to turn this off or restrict it to named keys. Values are sent in their string form; nested lists and maps are not sent.

#### Scenario: Default
- **WHEN** a screen opened with `event = Button` runs `GetScreen`
- **THEN** the request carries `event=Button`

#### Scenario: Restricted
- **WHEN** the event names only `event` and the screen has the arguments `event` and `other`
- **THEN** only `event` is sent

#### Scenario: Turned off
- **WHEN** the event turns the behavior off
- **THEN** no argument is sent

### Requirement: Staged network parameters still apply on top
Parameters staged by the existing network-parameter events SHALL still be applied to the next request, and on a key present in both they SHALL replace the navigation argument. Staging remains a valid tool for non-navigation requests and is not part of the restorable state.

#### Scenario: Staged value wins
- **WHEN** `event = Button` is an argument and `event = Switch` is staged
- **THEN** the request carries `event=Switch`

### Requirement: Navigation arguments are never null
`Navigate`, `NavigateClearingStack` and deep links SHALL NOT pass null argument values; a null is dropped before the entry is created, as today.

#### Scenario: Null dropped
- **WHEN** a map with a null value is passed to `Navigate`
- **THEN** the destination does not receive that key

### Requirement: Global one-shot holders are not restorable
Data placed in the cross-screen mailbox, the application data holder or a screen's own data SHALL NOT be part of an entry and SHALL NOT be restored. A screen that reads such data SHALL see it absent after restoration or when opened by a deep link, and the documentation SHALL say so next to each mechanism.

#### Scenario: Mailbox after a link
- **WHEN** a screen reads the mailbox after being opened by a deep link
- **THEN** the read finds nothing and the screen's absent-data path runs

### Requirement: An entry has a stable identity
Each back stack entry SHALL have an identity that is unique within its navigator and stable across restoration, so that per-entry state (view model, saved UI state) follows the entry and not the screen id.

#### Scenario: Same screen pushed twice
- **WHEN** `detail` with equal arguments is pushed twice
- **THEN** each entry has its own state and popping one leaves the other intact

### Requirement: Navigation semantics are preserved
`Navigate`, `NavigateUp` and `NavigateClearingStack` SHALL keep their documented behavior for single-top, pop-up-to and failure triggers on every platform, including for nested navigators registered by `NestedNavigationGraph` and by custom container tiles.

#### Scenario: Single top
- **WHEN** `Navigate` targets the destination that is already on top with single-top on
- **THEN** nothing changes and the success trigger fires

#### Scenario: Unknown navigator
- **WHEN** `Navigate` names a navigator that is not registered
- **THEN** the failure trigger fires

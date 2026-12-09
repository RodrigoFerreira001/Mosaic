# navigation-state-restoration Specification

## Purpose
Keeps the user where they were when the platform recreates or kills the app: the full set of back stacks, root and nested, comes back with the arguments each entry was opened with. It also states precisely what does not come back.

## Requirements

### Requirement: The whole navigator tree is restored
After configuration change, process death (Android) or page reload (web), the app SHALL restore the root back stack and the back stack of every nested navigator, in order, with each entry's screen id and arguments. Restoration SHALL happen before the first frame of the restored screens is shown.

#### Scenario: Configuration change
- **WHEN** the device is rotated on `tileDetails` reached from `home`
- **THEN** `tileDetails` is shown with the same arguments and up shows `home`

#### Scenario: Process death
- **WHEN** Android kills the process while the user is on the `events` tab of `home` and the user returns to the app
- **THEN** `home` is shown with the `events` tab selected

#### Scenario: Reload
- **WHEN** the web page is reloaded on a screen three levels deep
- **THEN** the same three-entry stack is restored

### Requirement: Restored screens reload their content
A restored entry SHALL load its content again from its screen id and arguments, as if just opened. Content a screen held only in memory (typed text, scroll position, screen data written by events) is not restored.

#### Scenario: Content is fetched again
- **WHEN** a screen is restored after process death
- **THEN** its initial events run and its content is requested with the entry's arguments

#### Scenario: Screen data is not restored
- **WHEN** an event had written a value into the screen's own data before the kill
- **THEN** the restored screen starts with no such value

### Requirement: Argument values survive restoration
Arguments of strings, booleans, integers, decimals, lists and maps SHALL be restored with the same values. An integer that fits 32 bits SHALL be restored as an integer.

#### Scenario: Mixed arguments
- **WHEN** an entry holds `{"id": 7, "tags": ["a","b"], "premium": true}` and is restored
- **THEN** it receives the same keys and values

### Requirement: Identical entries are distinct
Two entries of the same screen with equal arguments in one stack SHALL remain two entries after restoration, each with its own state, in the same order.

#### Scenario: Same screen twice
- **WHEN** the stack is `detail(1)`, `list`, `detail(1)` and the app is restored
- **THEN** the stack has the same three entries

### Requirement: Restoration yields to an explicit link
When the app starts with a deep link and also has a stored location, it SHALL use the stored location if the link resolves to that same location (a reload) and SHALL use the link otherwise (a different link).

#### Scenario: Reload of a deep link
- **WHEN** the page opened at `/#tiles/Button` is reloaded after navigating deeper
- **THEN** the deeper stored location is restored

#### Scenario: Different link in the same tab
- **WHEN** the stored location is `home/about` and the page is opened at `/#tiles/Button`
- **THEN** the location of `tiles/Button` is applied

### Requirement: Unrestorable state fails soft
When the stored state cannot be read, refers to a screen the graph no longer has, or was written by an incompatible version, the app SHALL discard it, log the reason and start at the graph start entry. A single unknown entry SHALL NOT discard the others of a valid stack unless it leaves the stack empty.

#### Scenario: Corrupt state
- **WHEN** the stored state is not valid
- **THEN** the app starts at the start entry

#### Scenario: Screen removed by a new graph
- **WHEN** a stored entry names a screen the new graph does not declare
- **THEN** that entry is dropped and the remaining entries are restored

### Requirement: Navigation state is per tab and per app
On web, stored state SHALL belong to one browser tab and one application id, SHALL end with the tab, and SHALL NOT be shared with another tab of the same site.

#### Scenario: Two tabs
- **WHEN** the same app is open in two tabs at different locations and one reloads
- **THEN** it returns to its own location

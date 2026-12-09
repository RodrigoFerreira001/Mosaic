# browser-history-navigation Specification

## Purpose
Makes the web build behave like a web app: the address bar shows where the user is, back/forward buttons move through navigation, links can be shared and typed, and a reload returns to the same place. The app chooses between two history models.

## Requirements

### Requirement: The browser mode is configured by the app
The app SHALL choose the browser navigation mode in its navigation configuration: chronological or hierarchical. The default SHALL be hierarchical. The setting has no effect outside the web target. The mode is fixed for the lifetime of the page.

#### Scenario: Default mode
- **WHEN** the app does not configure a mode
- **THEN** the web build runs in hierarchical mode

#### Scenario: Non-web targets
- **WHEN** the same configuration runs on Android or Desktop
- **THEN** navigation behaves as without it

### Requirement: The address bar reflects the current location
In both modes the URL fragment SHALL describe the current location of the whole navigator tree: the active screen of the root navigator and the active screen of every nested navigator on the way to it, with their arguments. Two different locations SHALL NOT share a URL, and the URL of a deep-linkable location SHALL be the deep link pattern with its values filled in.

#### Scenario: Plain screen
- **WHEN** the user opens `tileDetails` for `Button`
- **THEN** the address bar shows the fragment of the deep link `tiles/Button`

#### Scenario: Nested tab
- **WHEN** the user selects the `events` tab of the `home` navigator
- **THEN** the address bar shows the fragment of the deep link `home/events`

#### Scenario: Location without a deep link
- **WHEN** the current screen has no deep link
- **THEN** the fragment still encodes its screen id and arguments so a reload returns to it

### Requirement: Chronological mode records every navigation
In chronological mode every change of location, in any navigator, SHALL add a browser history entry. The browser back and forward buttons SHALL move between those entries and the app SHALL show the location of the entry reached, including the state of nested navigators at that time.

#### Scenario: Back button
- **WHEN** the user navigates from `home` to `tileDetails` and presses the browser back button
- **THEN** the app shows `home` and the forward button is enabled

#### Scenario: Forward button
- **WHEN** the user presses the browser forward button after going back
- **THEN** the app shows `tileDetails` again with the same arguments

#### Scenario: Nested change is a history entry
- **WHEN** the user switches from the `about` tab to the `events` tab and presses back
- **THEN** the `about` tab is shown

### Requirement: Hierarchical mode maps back to up
In hierarchical mode the browser back button SHALL pop the in-app stack of the innermost active navigator that can pop, exactly as the system back gesture does elsewhere, and the browser SHALL leave the app only when nothing can pop. The URL SHALL be replaced, not appended, as the location changes. The browser forward button SHALL have no effect on the app.

#### Scenario: Back pops
- **WHEN** the root stack is `home`, `tileDetails` and the user presses the browser back button
- **THEN** the app shows `home` and the page is not left

#### Scenario: Back at the start
- **WHEN** the root stack holds one entry and no nested navigator can pop, and the user presses back
- **THEN** the browser leaves to the previous site

#### Scenario: No growing history
- **WHEN** the user navigates through five screens in hierarchical mode
- **THEN** the browser history length does not grow by five

### Requirement: Address bar edits are deep links in both modes
Changing the fragment of the running page by typing in the address bar, following a link or editing it by hand SHALL be handled as a deep link received by a running app: a matching link rebuilds the navigator tree, an unmatched one leaves the location unchanged and restores the address bar to the current location.

#### Scenario: Typed fragment, chronological
- **WHEN** the user types `/#tiles/Button` over `/#home/about` and confirms
- **THEN** the app shows `tileDetails` for `Button` with the synthetic back stack of that link, and back returns to the previous location

#### Scenario: Typed fragment, hierarchical
- **WHEN** the user types a matching fragment in hierarchical mode
- **THEN** the app shows that location and the browser back button pops the in-app stack

#### Scenario: Unknown fragment
- **WHEN** the user types a fragment that matches nothing
- **THEN** the current location stays and the address bar shows it again

### Requirement: The initial URL is a deep link
When the page loads with a non-empty fragment that is not the stored location of a reload, the app SHALL apply it as a cold-start deep link. This SHALL hold in both modes: the browser binding SHALL NOT overwrite the initial URL before the app has read it.

#### Scenario: Shared link
- **WHEN** a link `/#tiles/Button` is opened in a new tab
- **THEN** the app starts at `tileDetails` for `Button` with its synthetic back stack

#### Scenario: Hierarchical cold start
- **WHEN** the same link is opened with hierarchical mode
- **THEN** the same location is shown and the initial URL was not replaced by the start destination

### Requirement: Reload returns to the same location
Reloading the page SHALL return to the location (root and nested stacks, with arguments) the user was at, in both modes, as defined by the state restoration capability, and SHALL NOT add history entries.

#### Scenario: Reload in a deep screen
- **WHEN** the user reloads on `tileDetails` for `Button` reached from `home`
- **THEN** the page shows `tileDetails` for `Button` and navigating up shows `home`

### Requirement: Dialogs and overlays are not navigation
Overlays (dialogs, sheets, drawers, snackbars) SHALL NOT create browser history entries or change the URL in either mode.

#### Scenario: Dialog opened
- **WHEN** a dialog is displayed and then dismissed
- **THEN** the URL and the history length are unchanged

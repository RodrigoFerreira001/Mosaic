# top-app-bar-scroll-behavior Specification

## Purpose
Defines how a `TopAppBar` collapses, hides or stays pinned while the content of its screen scrolls, the way a Compose `Scaffold` wires a `TopAppBarScrollBehavior` to its content, without any scrollable tile having to know about the bar.

## Requirements

### Requirement: The scroll behavior is chosen on the bar
`TopAppBar` SHALL accept an optional `scrollBehavior` of pinned, enter always or exit until collapsed, and a bar without it SHALL not react to scrolling, as before.

#### Scenario: No scroll behavior
- **WHEN** a bar sets no `scrollBehavior`
- **THEN** it keeps its size and position while content scrolls

### Requirement: The screen drives the bar from its content scroll
The screen SHALL apply the bar's scroll connection to its content area, so a vertical scroll of any scrollable tile in the screen moves the bar, and a horizontal scroll SHALL not.

#### Scenario: A large bar collapses
- **WHEN** a large bar sets exit until collapsed and a `LazyColumn` of the same screen scrolls up
- **THEN** the bar collapses to its collapsed height

#### Scenario: A pinned bar
- **WHEN** a bar sets pinned and content scrolls
- **THEN** the bar stays in place and its scrolled container color applies

#### Scenario: Horizontal scrolling
- **WHEN** a `LazyRow` of the screen scrolls
- **THEN** the bar does not move

### Requirement: The last bar wins
When a screen has more than one `TopAppBar` with a scroll behavior, the last one composed SHALL drive the scroll connection.

#### Scenario: Two bars
- **WHEN** a screen holds two bars that set a scroll behavior
- **THEN** only the last one reacts to scrolling

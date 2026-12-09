# expressive-navigation-tiles Specification

## Purpose
Defines the `ShortNavigationBar`, `WideNavigationRail`, `FlexibleBottomAppBar` and `FloatingActionButtonMenu` tiles, the expressive Material 3 navigation and action components.

## Requirements

### Requirement: ShortNavigationBar shows items with a selection
`ShortNavigationBar` SHALL draw its `items` (id, `icon`, `label`, `selectedIcon`, `badgeText`, `enabled`, `iconPosition`) with the one whose id is `selectedItemId` selected, in the `arrangement`, `containerColor`, `contentColor`, `containerInsets` and `colors` set. A tap SHALL select the item in the client and fire `OnNavigationBarItemClick` with its id.

#### Scenario: Choosing an item
- **WHEN** the user taps an unselected item
- **THEN** it becomes selected and the trigger fires with its id

### Requirement: WideNavigationRail expands and collapses
`WideNavigationRail` SHALL draw its `items` in a rail that is `expanded` or collapsed, with `header`, `shape`, `colors`, `arrangement` and `contentPadding`, fire `OnNavigationRailItemClick` with the item id on a tap and select it in the client.

#### Scenario: An expanded rail
- **WHEN** `expanded` is `true`
- **THEN** items show their icons with labels beside them

### Requirement: FlexibleBottomAppBar holds actions
`FlexibleBottomAppBar` SHALL draw its `actions` tiles in a row with `containerColor`, `contentColor`, `contentPadding`, `arrangement`, `expandedHeight` and `containerInsets`, left out keeping the Compose default.

#### Scenario: Actions
- **WHEN** the bar has three action tiles
- **THEN** they are laid out in a row in the bar

### Requirement: FloatingActionButtonMenu expands into items
`FloatingActionButtonMenu` SHALL draw a toggle floating action button and, when `expanded`, its `items` (id, `text`, `icon`) above it aligned by `horizontalAlignment`. A tap on the button SHALL flip `expanded` in the client and fire `OnCheck` or `OnUncheck` and `OnCheckChanged`; a tap on an item SHALL fire `OnFabMenuItemClick` with its id and collapse the menu.

#### Scenario: Expanding
- **WHEN** the user taps the button
- **THEN** the items appear and `OnCheck` fires

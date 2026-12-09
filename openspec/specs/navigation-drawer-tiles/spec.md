# navigation-drawer-tiles Specification

## Purpose
Defines the `ModalNavigationDrawer`, `DismissibleNavigationDrawer`, `PermanentNavigationDrawer` and `NavigationDrawerItem` tiles, the Material 3 navigation drawers, so a backend can lay out a screen with a drawer and its destinations.

## Requirements

### Requirement: A drawer shows drawer content beside or over the screen content
Each drawer tile SHALL draw its `drawerContent` tiles in a drawer sheet and its `content` tiles as the screen content. The modal drawer SHALL slide over the content with a scrim (`scrimColor`), the dismissible one SHALL push the content aside and the permanent one SHALL always show its sheet. `drawerShape`, `drawerContainerColor`, `drawerContentColor` and `drawerTonalElevation` SHALL style the sheet, each left out keeping the Compose default.

#### Scenario: A permanent drawer
- **WHEN** a `PermanentNavigationDrawer` has `drawerContent` and `content`
- **THEN** both are drawn side by side and the sheet is always visible

### Requirement: Modal and dismissible drawers open and close
`opened` SHALL tell whether the modal or dismissible drawer is open (closed when left out) and `gesturesEnabled` whether swipe gestures open and close it (enabled when left out). A drawer opened or closed by the user or by a server update of `opened` SHALL fire `OnDrawerOpen` or `OnDrawerClose` and keep its state in the client.

#### Scenario: Opening from the server
- **WHEN** the server updates `opened` to `true`
- **THEN** the drawer opens and `OnDrawerOpen` fires

### Requirement: NavigationDrawerItem is a selectable destination
`NavigationDrawerItem` SHALL draw `label`, an optional `icon` and an optional `badge` tile, selected when `selected` is `true`, with `shape` and `colors`; a tap SHALL fire `OnClick`. The selection is set by the server.

#### Scenario: A selected item
- **WHEN** an item sets `selected` to `true`
- **THEN** it is drawn with the selected container, icon and text colors

### Requirement: Drawer triggers are registered
`OnDrawerOpen` and `OnDrawerClose` SHALL be triggers declared by the modal and dismissible drawers.

#### Scenario: Matching a trigger
- **WHEN** an event is declared with `OnDrawerClose` on a modal drawer
- **THEN** it runs when the drawer closes

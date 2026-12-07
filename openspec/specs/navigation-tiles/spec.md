# navigation-tiles Specification

## Purpose
Defines the parameters `NavigationBar`, `NavigationRail` and `Tabs` accept beyond their items, the badge and selected icon of a bar item, and the rail footer, each with the Compose default when absent.

## Requirements

### Requirement: Absent parameters keep the Compose defaults
Every parameter this capability adds SHALL be optional, and a tile that omits all of them SHALL render as it did before.

#### Scenario: Nothing set
- **WHEN** a `NavigationBar`, `NavigationRail` or `Tabs` sets none of the new parameters
- **THEN** it renders as before

### Requirement: Bars and rails accept container colors, item colors and label control
`NavigationBar` and `NavigationRail` SHALL accept `containerColor`, `contentColor`, `containerInsets`, `colors` and `alwaysShowLabel` for the whole tile, and `NavigationBar` SHALL also accept `tonalElevation`. `colors` SHALL apply to every item and a color left out keeps the Compose default.

#### Scenario: Selected indicator color
- **WHEN** a bar sets only the indicator color of `colors`
- **THEN** the selected item's indicator takes that color and every other item color keeps the default

#### Scenario: Labels always shown
- **WHEN** a bar sets `alwaysShowLabel` to `true`
- **THEN** every item shows its label, selected or not

### Requirement: Items accept enabled, a badge and a selected icon
A `NavigationBar` or `NavigationRail` item SHALL accept `enabled`, `badgeText` and `selectedIcon`. A disabled item SHALL not fire its click trigger. `badgeText` SHALL follow the rule of `TabItem.badgeText`: `null` shows no badge, an empty string a dot and any other value its text. `selectedIcon`, when set, SHALL replace the item's icon while the item is selected, and when absent the item keeps drawing its icon filled when selected.

#### Scenario: A badge on an item
- **WHEN** an item sets `badgeText` to `"3"`
- **THEN** the icon is drawn with a badge showing 3

#### Scenario: A dot badge
- **WHEN** an item sets `badgeText` to the empty string
- **THEN** the icon is drawn with the small dot badge

#### Scenario: A different selected icon
- **WHEN** an item sets `selectedIcon` and is selected
- **THEN** the selected icon is drawn instead of the regular one

#### Scenario: A disabled item
- **WHEN** an item sets `enabled` to `false` and is tapped
- **THEN** its `OnNavigationBarItemClick` or `OnNavigationRailItemClick` trigger does not fire and the selection does not change

### Requirement: The rail footer is the footer
`NavigationRail` SHALL render the tile given as `footer` at the bottom and the tile given as `header` at the top, and each SHALL be a child of the rail that can be found by its id.

#### Scenario: Different header and footer
- **WHEN** a rail sets a header tile and a different footer tile
- **THEN** the footer slot shows the footer tile and not the header tile

#### Scenario: A footer without a header
- **WHEN** a rail sets a footer and no header
- **THEN** the footer is rendered

### Requirement: Tabs accept colors and sizing
`Tabs` SHALL accept `containerColor`, `contentColor`, `selectedContentColor` and `unselectedContentColor`, `edgePadding` and `minTabWidth` in dp (the last two on scrollable rows), and each tab SHALL accept `enabled`. A color or size left out keeps the Compose default.

#### Scenario: Selected content color
- **WHEN** a row sets `selectedContentColor`
- **THEN** the selected tab's content takes that color

#### Scenario: A disabled tab
- **WHEN** a tab sets `enabled` to `false` and is tapped
- **THEN** its `OnTabItemClick` trigger does not fire and the selection does not change

### Requirement: Tabs accept an indicator and a divider
`Tabs` SHALL accept `indicator`, with a color, a width and a height in dp and a shape, where a property the row's emphasis does not take is ignored, and `divider`, with whether it is shown, a color and a thickness.

#### Scenario: A custom indicator
- **WHEN** a primary row sets an indicator color and height
- **THEN** the indicator under the selected tab is drawn with them

#### Scenario: A hidden divider
- **WHEN** a row sets its divider as not shown
- **THEN** no divider is drawn under the row

### Requirement: Tabs choose the icon position
`Tabs` SHALL accept `iconPosition`, `TOP` (the icon above the text) or `START` (the icon before the text, the `LeadingIconTab`), applied to every tab that has both an icon and a label.

#### Scenario: Icon beside the text
- **WHEN** a row sets `iconPosition` to `START` and a tab has both an icon and a label
- **THEN** the icon is drawn before the label on the same line

### Requirement: Older payloads decode as before
A payload written before this change SHALL decode and render the same as before, apart from the rail footer.

#### Scenario: An old rail
- **WHEN** a rail payload written before this change is decoded
- **THEN** it decodes, with every new field absent

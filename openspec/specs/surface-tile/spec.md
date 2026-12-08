# surface-tile Specification

## Purpose
Defines the `Surface` tile, the Material 3 container that gives its content a shape, a color, a content color, an elevation and a border, and that can be clickable, selectable or toggleable, so a backend can build a panel whose content follows the panel's color.

## Requirements

### Requirement: Surface draws its children on a surface
`Surface` SHALL draw its `tiles` stacked, like a `Box`, on a surface with `shape`, `color`, `tonalElevation`, `shadowElevation` and `border`. A parameter left out SHALL keep the Compose default: a rectangle, the theme `surface` color, no elevation and no border.

#### Scenario: A plain surface
- **WHEN** a `Surface` sets no parameter
- **THEN** its children are drawn on a rectangle in the theme `surface` color

#### Scenario: A rounded colored surface
- **WHEN** a `Surface` sets a rounded `shape` and a `color`
- **THEN** its background takes that shape and color

### Requirement: Surface sets the content color of its children
`contentColor` SHALL be the color children that use the ambient content color (text and icons without a color of their own) draw with. Left out, it SHALL follow `color`, picking the color that contrasts with it, as Compose does.

#### Scenario: Text on a colored surface
- **WHEN** a `Surface` sets `color` to the theme `primary` role and holds a text with no color
- **THEN** the text is drawn in the color that contrasts with `primary`

### Requirement: Surface applies a tonal overlay and a shadow
`tonalElevation` SHALL tint the surface color by the elevation's amount and `shadowElevation` SHALL draw a shadow, both built with `elevation(...)`.

#### Scenario: A raised surface
- **WHEN** a `Surface` sets `shadowElevation` to `8`
- **THEN** a shadow is drawn under it along its shape

### Requirement: Surface has four modes
A `Surface` SHALL be plain when it declares no `OnClick` event and sets neither `selected` nor `checked`; clickable when it declares an `OnClick` event; selectable when `selected` is set; and toggleable when `checked` is set. When both `selected` and `checked` are set, `checked` SHALL win.

#### Scenario: Both states set
- **WHEN** a `Surface` sets `selected` and `checked`
- **THEN** it behaves as a toggleable surface

### Requirement: Surface fires the triggers of its mode
A clickable or selectable surface SHALL fire `OnClick`; a toggleable one SHALL flip `checked` itself and fire `OnCheck`, `OnUncheck` and `OnCheckChanged` like a `Checkbox`; a plain one SHALL fire nothing.

#### Scenario: Clicking a clickable surface
- **WHEN** a `Surface` has an `OnClick` event and is tapped
- **THEN** the event fires once

#### Scenario: Toggling a toggleable surface
- **WHEN** a `Surface` with `checked` `false` is tapped
- **THEN** it becomes checked and fires `OnCheck` and `OnCheckChanged` with `true`

### Requirement: Surface can be disabled
`enabled` set to `false` SHALL stop a clickable, selectable or toggleable surface from reacting and from firing its triggers; it SHALL have no effect on a plain one.

#### Scenario: A disabled clickable surface
- **WHEN** a clickable `Surface` sets `enabled` to `false` and is tapped
- **THEN** no event fires

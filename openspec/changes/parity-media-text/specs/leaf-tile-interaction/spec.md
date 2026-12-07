# Spec Delta

## Purpose

Defines when the leaf tiles `SimpleText`, `Icon`, `Image`, `AsyncImage`, `Badge` and `RichText` react to taps and long presses, so a screen can make any of them tappable by declaring an event, and the accessibility description of the `Icon` tile.

## ADDED Requirements

### Requirement: Leaf tiles fire OnClick and OnLongPress
`SimpleText`, `Icon`, `Image`, `AsyncImage`, `Badge` and `RichText` SHALL each declare the `OnClick` and `OnLongPress` triggers among the triggers they can fire, and SHALL fire `OnClick` when tapped and `OnLongPress` when long pressed.

#### Scenario: Tapping a text
- **WHEN** a `SimpleText` declares an event for `OnClick` and is tapped
- **THEN** that event runs

#### Scenario: Long pressing an image
- **WHEN** an `Image` declares an event for `OnLongPress` and is long pressed
- **THEN** that event runs

#### Scenario: The trigger registry lists them
- **WHEN** the built-in trigger registry is read for each of the six tiles
- **THEN** it lists `OnClick` and `OnLongPress` among the triggers the tile can fire

### Requirement: A leaf is interactive only when something listens
A leaf tile SHALL react to a tap only when it declares an event for `OnClick`, and to a long press only when it declares an event for `OnLongPress`, and a leaf declaring neither SHALL render and behave exactly as it did before, with no click target and no pointer feedback.

#### Scenario: No events
- **WHEN** a leaf tile declares no `OnClick` and no `OnLongPress` event
- **THEN** it has no click action and a tap on it does nothing

#### Scenario: Only a long press event
- **WHEN** a leaf declares an event for `OnLongPress` and none for `OnClick`
- **THEN** a long press runs the event, and a plain tap runs nothing

#### Scenario: Other triggers unchanged
- **WHEN** an `AsyncImage` declares events for its load triggers
- **THEN** they still fire on load start, success and failure as before

### Requirement: Icon accessibility description
The `Icon` tile SHALL accept an optional content description, and SHALL pass it to the icon it draws; without one the icon has no description, as before.

#### Scenario: Description set
- **WHEN** an `Icon` tile sets a content description
- **THEN** the drawn icon exposes that text to accessibility services

#### Scenario: No description
- **WHEN** an `Icon` tile sets none
- **THEN** the icon exposes no description

### Requirement: Older payloads decode as before
A payload written before this change for any of the five existing leaf tiles SHALL decode and render the same as before.

#### Scenario: Pre-existing leaf payloads
- **WHEN** a payload that omits the new fields describes a `SimpleText`, `Icon`, `Image`, `AsyncImage` or `Badge`
- **THEN** it decodes without error and renders identically

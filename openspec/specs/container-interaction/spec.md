# container-interaction Specification

## Purpose
Defines which container tiles fire a long press and when a `Card` is clickable, so a backend can react to a long press on a list, a row of chips or a card by declaring an event, and a card that listens to nothing is not drawn as a button.

## Requirements

### Requirement: Containers fire OnLongPress
`FlowRow`, `FlexBox`, `LazyColumn`, `LazyRow`, `Card`, `Carousel` and `Pager` SHALL each declare the `OnLongPress` trigger among the triggers they can fire and SHALL fire it when long pressed, only when an event for it is declared, and a container declaring none SHALL behave as before.

#### Scenario: A long press on a list
- **WHEN** a `LazyColumn` declares an event for `OnLongPress` and is long pressed on a spot no child handles
- **THEN** that event runs

#### Scenario: No event
- **WHEN** one of these containers declares no event for `OnLongPress`
- **THEN** a long press does nothing and its other triggers still fire as before

#### Scenario: The trigger registry lists it
- **WHEN** the built-in trigger registry is read for each of the seven tiles
- **THEN** it lists `OnLongPress` among the triggers the tile can fire

### Requirement: A card is clickable only when something listens
A `Card` SHALL be clickable only when it declares an event for `OnClick` or for `OnLongPress`, using the clickable Compose card for a click and a long press on the card's own surface, and SHALL otherwise be the non-clickable Compose card, with no click action, no ripple and no button role.

#### Scenario: A card with no events
- **WHEN** a `Card` declares no `OnClick` and no `OnLongPress` event
- **THEN** it has no click action and a tap on it does nothing

#### Scenario: A card with a click
- **WHEN** a `Card` declares an `OnClick` event and is tapped
- **THEN** the event runs

#### Scenario: A card with only a long press
- **WHEN** a `Card` declares an `OnLongPress` event and no `OnClick` event
- **THEN** a long press runs the event and a plain tap runs nothing

### Requirement: A disabled card does not react
A `Card` set to not enabled SHALL not react to a tap or a long press even when it declares the events.

#### Scenario: Disabled
- **WHEN** a disabled `Card` declares an `OnClick` event and is tapped
- **THEN** the event does not run

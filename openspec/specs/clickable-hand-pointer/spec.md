# clickable-hand-pointer Specification

## Purpose
Defines the hand cursor of the tiles that handle a click, so a pointer device (desktop and web) shows that a tile is clickable the way native controls do.

## Requirements

### Requirement: A tile with a click event shows the hand cursor
A tile whose style owns a click, that is a tile with an event for `OnClick` or for a long click, SHALL show the hand pointer icon while a pointer hovers over it. Platforms with no pointer SHALL be unaffected.

#### Scenario: A clickable box
- **WHEN** a `Box` has an event for `OnClick` and the pointer hovers over it
- **THEN** the cursor is a hand

#### Scenario: A tile with no click event
- **WHEN** a `Box` has no event for a click and the pointer hovers over it
- **THEN** the cursor is not changed by the tile

### Requirement: The hand cursor does not change the click
Adding the hand cursor SHALL NOT change which clicks and long clicks a tile receives or the events it fires.

#### Scenario: Click still fires
- **WHEN** a tile with an `OnClick` event is tapped
- **THEN** its event fires exactly once

# test-server-assertions Specification

## Purpose
Lets a backend developer check built screens, events and trigger chains in plain unit tests with no client and no UI, for the mistakes that only show at runtime otherwise.

## Requirements

### Requirement: Schema tree assertions
The module SHALL let a test walk a built screen and assert on its tiles and events by type, id and position, with failure messages that print the path to the node.

#### Scenario: Find by id
- **WHEN** a test looks up a tile id inside nested containers
- **THEN** it gets that tile and can assert its fields

#### Scenario: Missing node
- **WHEN** the id does not exist
- **THEN** the failure lists the ids that do

### Requirement: JSON round trip
The module SHALL assert that a built screen or graph encodes to JSON and decodes back to an equal value using the framework serializer.

#### Scenario: Round trip passes
- **WHEN** a screen built only from registered schemas is checked
- **THEN** the assertion passes

#### Scenario: Unregistered schema
- **WHEN** a screen holds a custom schema missing from the serializer
- **THEN** the assertion fails naming the schema

### Requirement: Duplicate ids
The module SHALL detect tiles or events that share an id on the same screen and fail naming each duplicate and where it occurs.

#### Scenario: Duplicate tile ids
- **WHEN** two tiles on one screen have the id `title`
- **THEN** the check fails listing both locations

### Requirement: Event chain validation
The module SHALL check every event in a screen against the built-in trigger registry and fail when an event's trigger is not one its parent can fire.

#### Scenario: Valid chain
- **WHEN** an event listens to `OnSuccess` on a parent that fires it
- **THEN** the check passes

#### Scenario: Trigger never fired
- **WHEN** an event listens to a trigger its parent never fires
- **THEN** the check fails naming the event, the parent and the trigger

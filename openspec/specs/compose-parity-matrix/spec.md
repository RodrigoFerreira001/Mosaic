# compose-parity-matrix Specification

## Purpose
Keeps one maintained record of how every Mosaic tile maps onto the Compose and Material 3 composables it renders, so that missing parameters are found by inspection rather than by bug reports, and so every parity change works from the same list.

## Requirements

### Requirement: Every tile has a matrix entry
The parity matrix SHALL contain one entry for each tile registered in the built-in tile serializers, naming the composable or composables its renderer calls and the Material 3 version the signatures were read from.

#### Scenario: Registered tile
- **WHEN** a tile is registered in the built-in tile serializers
- **THEN** the matrix has an entry for it that lists each composable its renderer calls

#### Scenario: Tile without a Compose counterpart
- **WHEN** a tile has no Compose or Material 3 composable behind it (for example `LazyTiles` or `SystemBroadcastListener`)
- **THEN** its entry states that it is a Mosaic-only tile and lists the foundation composables it uses, if any

#### Scenario: Tile added or removed
- **WHEN** a tile is added to or removed from the framework
- **THEN** the same change adds or removes its matrix entry

### Requirement: Every parameter has exactly one status
For each composable listed, the matrix SHALL list every public parameter and give it exactly one status: `mapped`, `missing` or `not-serializable`.

#### Scenario: Mapped parameter
- **WHEN** a parameter is reachable from the schema
- **THEN** its status is `mapped` and the entry names the schema field that carries it

#### Scenario: Missing parameter
- **WHEN** a parameter can be serialized but the schema does not carry it yet
- **THEN** its status is `missing` and the entry names the parity change that will add it

#### Scenario: Not serializable parameter
- **WHEN** a parameter cannot be expressed in JSON
- **THEN** its status is `not-serializable` and the entry names the category from the non-serializable catalog

### Requirement: Non-serializable parameters are cataloged
The matrix SHALL include a catalog of the categories of parameters that cannot cross the wire, each with a recorded decision: the Mosaic substitute, or an explicit statement that it is not mapped and why.

#### Scenario: Interaction source
- **WHEN** a composable takes an `interactionSource`
- **THEN** the catalog states that it is not mapped and records the reason

#### Scenario: Lambda or slot parameter
- **WHEN** a composable takes a lambda or composable slot
- **THEN** the catalog states how Mosaic substitutes it, for example a trigger fired through events or a child tile list

#### Scenario: Hoisted state
- **WHEN** a composable takes state it expects the caller to own
- **THEN** the catalog states how Mosaic holds that state, or that it is not mapped

### Requirement: Overloads and experimental APIs are recorded
The matrix SHALL record composable overloads that expose different parameters, and SHALL mark parameters or composables that belong to an experimental or Expressive API.

#### Scenario: Expressive overload
- **WHEN** a composable has an overload taking Expressive types, such as a `shapes` parameter
- **THEN** the matrix lists that overload separately and marks it experimental

#### Scenario: Version change
- **WHEN** the Material 3 version in the version catalog changes
- **THEN** the matrix records the new version and is rechecked against the new signatures in the same change

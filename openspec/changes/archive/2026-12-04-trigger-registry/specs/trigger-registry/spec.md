# trigger-registry Specification

## Purpose
Mosaic publishes, generated from its own schemas, which triggers each tile and event fires and which list an item trigger reads, so that backends and tools read one source instead of copying it.

## ADDED Requirements

### Requirement: Triggers are declared in a readable annotation
A tile or event schema SHALL declare the triggers it fires with `@Triggers`, in the order they are documented, and a trigger that carries an item id SHALL be declared with `@ItemTrigger(trigger, itemList)` naming the serial name of the list of the same schema that holds the items. A schema that fires nothing SHALL declare `@Triggers([])`.

#### Scenario: Item trigger
- **WHEN** the `Menu` schema is read
- **THEN** it declares `OnMenuItemClick` with the item list `items`

#### Scenario: Fires nothing
- **WHEN** the `Badge` schema is read
- **THEN** it declares an empty trigger list

### Requirement: Generated registry
A KSP processor SHALL generate, from the annotations of a module, a registry that maps each node's wire name to its kind (tile or event) and its fired triggers (the triggers' wire names in declaration order, each with its item list when it has one), usable on every Kotlin target of `mosaic-core`. `mosaic-core` SHALL publish the registry of the built-in schemas as `BuiltInTriggerRegistry`, and registries SHALL combine with `+`.

#### Scenario: Lookup
- **WHEN** the registry is asked for the wire name `Button`
- **THEN** it returns the kind tile and the triggers of the `Button` schema in annotation order

#### Scenario: Unknown node
- **WHEN** the registry is asked for a wire name no module declared
- **THEN** it returns nothing

#### Scenario: Host registry
- **WHEN** a host module applies the processor to its own schemas and adds its registry to the built-in one
- **THEN** lookups find both sets of nodes

### Requirement: Build-time checks
The processor SHALL fail the build, naming the class, when an annotated class has no `@SerialName` or is neither a tile nor an event schema, when a declared trigger has no `@SerialName`, or when an item trigger is not among the node's triggers.

#### Scenario: Item trigger outside the list
- **WHEN** a schema declares an item trigger its `@Triggers` list does not contain
- **THEN** the build fails and names the class

### Requirement: The registry matches the serializers
A test of `mosaic-core` SHALL fail when a schema registered in the default tile or event serializers has no registry row, when a row has no registered schema, when a trigger named in a row is not a registered trigger, or when an item list is not a field of its tile's serializer.

#### Scenario: Forgotten annotation
- **WHEN** a new tile is registered and has no `@Triggers`
- **THEN** the test fails and names the tile

#### Scenario: Wrong list name
- **WHEN** an item trigger names a list the tile does not have
- **THEN** the test fails and names the tile and the list

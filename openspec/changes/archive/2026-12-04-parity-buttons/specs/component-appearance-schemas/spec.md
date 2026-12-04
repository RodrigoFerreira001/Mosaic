# Spec Delta

## MODIFIED Requirements

### Requirement: Border and padding reuse existing schemas
A component border SHALL be a border stroke schema made of a color and a thickness and nothing else, mirroring the Compose `BorderStroke`, with the border following the component's own shape; every component parameter that Compose types as a border stroke SHALL use this one schema. Component content padding SHALL use the existing padding schema and SHALL NOT introduce a parallel type.

#### Scenario: Outlined border override
- **WHEN** a tile sets a component border with a color and thickness
- **THEN** it renders that border in place of the component's default border

#### Scenario: Border follows the component shape
- **WHEN** a tile sets a component border and a shape
- **THEN** the border is drawn along that shape and the border schema carries no shape or radius of its own

#### Scenario: One border type for every component
- **WHEN** different components, such as a button, a chip or a card, take a border
- **THEN** each takes the same border stroke schema

#### Scenario: Content padding override
- **WHEN** a tile sets content padding
- **THEN** the component's own content padding (not the tile's outer padding) is replaced

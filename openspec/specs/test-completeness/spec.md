# test-completeness Specification

## Purpose
Defines the check that keeps every component and platform implementation of Mosaic under its own test, and the rules a test must meet to count.

## Requirements

### Requirement: Every component and platform implementation has its own test
A check SHALL fail when a registered tile or event has no test of its own, when a registered trigger is used by no test, or when a platform source file with an `actual` has no test on its platform.

#### Scenario: Tile without a test
- **WHEN** a tile is registered and its test does not exist
- **THEN** the check fails and names the tile

#### Scenario: Actual without a test
- **WHEN** a platform source file declares an `actual` and its platform has no test for it
- **THEN** the check fails and names the file and platform

### Requirement: Component tests cover every documented detail
The test of a tile or event SHALL check every parameter, its default, the edge cases its documentation names, every trigger it fires with its data, and, for tiles, its test tags.

#### Scenario: Parameter
- **WHEN** a schema declares a parameter
- **THEN** its test checks the parameter's effect and its default

### Requirement: Tests meet the quality rule
A test SHALL assert observable behavior of real code, SHALL use real collaborators or fakes instead of assertions on mocks, SHALL use virtual time, SHALL NOT need code added to production only for tests, and SHALL be seen failing against wrong code.

#### Scenario: Test that cannot fail
- **WHEN** a test still passes with the code under test made wrong
- **THEN** it is not accepted

### Requirement: Defects are reported
A behavior that contradicts the schema, KDoc, catalog or a specification SHALL be reported to the maintainer with the failing test, and the test SHALL NOT be weakened to pass.

#### Scenario: Test exposes a bug
- **WHEN** a new test fails because the framework does not do what its documentation says
- **THEN** it is reported with the test

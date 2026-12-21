# Spec Delta

## Purpose

Defines how Mosaic measures test coverage, what is excluded and why, and the thresholds that fail the build, so coverage cannot silently fall.

## ADDED Requirements

### Requirement: Coverage is measured per module and aggregated
The build SHALL measure line and branch coverage of `mosaic-core`, `mosaic-server`, `mosaic-ksp`, `mosaic-client`, `mosaic-server-test` and the Gradle plugin from their JVM and Android host tests, and SHALL produce an HTML and an XML report per module and one aggregated report.

#### Scenario: Reports exist
- **WHEN** the coverage task runs
- **THEN** an HTML and an XML report exist for each module and for the aggregate

#### Scenario: Common code counted from both measurable targets
- **WHEN** coverage is measured for a multiplatform module
- **THEN** common code is counted from the JVM tests and the Android host tests together

### Requirement: Threshold fails the build
The build SHALL fail when line or branch coverage of the measured code of any module is below 100%.

#### Scenario: Uncovered line or branch
- **WHEN** a measured line, or one outcome of a measured condition, is never reached by a test
- **THEN** verification fails and names the module and the shortfall

#### Scenario: Full coverage
- **WHEN** every measured line and branch is covered
- **THEN** verification passes

### Requirement: Exclusions are justified and in one place
Every exclusion SHALL be declared in one place with a written reason, and only generated code, preview functions and compiler-generated branches that no source can reach SHALL be excluded.

#### Scenario: Logic is never excluded
- **WHEN** a class holds event, tile, navigation, data, serialization or DSL logic
- **THEN** it is measured

#### Scenario: Exclusion without a reason
- **WHEN** an exclusion has no reason
- **THEN** the review rejects it

# coverage-gate Specification

## Purpose
Defines how Mosaic measures test coverage, what is excluded and why, and the thresholds that fail the build, so coverage cannot silently fall.

## Requirements

### Requirement: Coverage is measured per module and aggregated
The build SHALL measure line and branch coverage of `mosaic-core`, `mosaic-server`, `mosaic-ksp`, `mosaic-client`, `mosaic-server-test` and the Gradle plugin from their JVM and Android host tests, and SHALL produce an HTML and an XML report per module and one aggregated report.

#### Scenario: Reports exist
- **WHEN** the coverage task runs
- **THEN** an HTML and an XML report exist for each module and for the aggregate

#### Scenario: Common code counted from both measurable targets
- **WHEN** coverage is measured for a multiplatform module
- **THEN** common code is counted from the JVM tests and the Android host tests together

### Requirement: Threshold fails the build
The build SHALL fail when a line of the measured code of any module is not covered, or when branch coverage is below the module's branch minimum. Where the tool reports as missed lines that run or that no source can reach, the gate SHALL be the exact number of those lines, each kind of them explained in the build file, and it SHALL only go down. The branch minimum SHALL be 100% for `mosaic-server` and the Gradle plugin. For `mosaic-core`, `mosaic-client`, `mosaic-ksp` and `mosaic-server-test` it SHALL be the value their behavior tests reach (with Mosaic's own JSON configuration, for the schemas), and it SHALL only go up.

#### Scenario: Uncovered line
- **WHEN** a measured line is never reached by a test
- **THEN** verification fails and names the module and the shortfall

#### Scenario: Branch below the minimum
- **WHEN** a change lowers a module's branch coverage below its minimum
- **THEN** verification fails

#### Scenario: Full coverage
- **WHEN** every measured line is covered and branch coverage meets each module's minimum
- **THEN** verification passes

#### Scenario: Branches only another JSON configuration reaches
- **WHEN** a branch of serialization code generated for a schema is only taken with a JSON configuration Mosaic never uses
- **THEN** no test is written only to take it, and the module's branch minimum is set below 100% instead

### Requirement: Exclusions are justified and in one place
Every exclusion SHALL be declared in one place with a written reason, and only generated code, preview functions and compiler-generated branches that no source can reach SHALL be excluded.

#### Scenario: Logic is never excluded
- **WHEN** a class holds event, tile, navigation, data, serialization or DSL logic
- **THEN** it is measured

#### Scenario: Exclusion without a reason
- **WHEN** an exclusion has no reason
- **THEN** the review rejects it

# Spec Delta

## Purpose

Defines how Mosaic measures test coverage, what is excluded and why, and the threshold the build and the pull request check enforce, so coverage cannot silently fall.

## ADDED Requirements

### Requirement: Coverage is measured per module and aggregated
The build SHALL measure line and branch coverage for `mosaic-core`, `mosaic-server`, `mosaic-ksp`, `mosaic-client` and `mosaic-server-test`, and SHALL produce a per-module report and one aggregated report.

#### Scenario: Reports exist
- **WHEN** the coverage task runs
- **THEN** an HTML and an XML report exist for each module and for the aggregate

#### Scenario: Client counts its JVM target
- **WHEN** coverage is measured for `mosaic-client`
- **THEN** the common code and the Composables exercised by the Desktop tests are counted

### Requirement: Threshold fails the build
The build SHALL fail verification when line coverage of the measured code of any module is below 100%.

#### Scenario: Uncovered line
- **WHEN** a measured line has no test reaching it
- **THEN** the verification task fails and names the module and the shortfall

#### Scenario: Full coverage
- **WHEN** every measured line is covered
- **THEN** verification passes

### Requirement: Exclusions are justified and centralized
Every exclusion from measurement SHALL be declared in one place with a written reason, and only these categories SHALL be excluded: platform code the JVM run cannot reach, generated code, and preview functions.

#### Scenario: Exclusion has a reason
- **WHEN** an exclusion is added without a reason
- **THEN** the review of the list rejects it

#### Scenario: Business logic is never excluded
- **WHEN** a class holds event, tile, navigation or data logic in common code
- **THEN** it is measured

### Requirement: Branch coverage is reported
Branch coverage SHALL be reported for every module, and a branch that cannot be reached SHALL be listed with its reason instead of lowering the line threshold.

#### Scenario: Unreachable branch
- **WHEN** a branch is provably unreachable
- **THEN** it appears in the exclusion list with the reason

### Requirement: Pull requests run the checks
A pull request SHALL run each measured module's tests and the coverage verification, and SHALL fail when either fails.

#### Scenario: Failing test blocks
- **WHEN** a test fails on a pull request
- **THEN** the check fails

#### Scenario: Coverage drop blocks
- **WHEN** a change leaves a measured line uncovered
- **THEN** the check fails

### Requirement: Local command
The repository SHALL provide one command that builds the reports locally, documented in the README.

#### Scenario: Make target
- **WHEN** a developer runs the documented command
- **THEN** the reports are generated and their location is printed

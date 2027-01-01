# platform-test-matrix Specification

## Purpose
Defines which suites run on which platform, so Mosaic's common behavior is proven on Android, iOS, Desktop and Web, and each platform implementation is tested on its own platform.

## Requirements

### Requirement: Common tests run on the four platforms
The common tests of each multiplatform module SHALL run on the JVM, on Android through host tests, on the iOS simulator and in a headless browser for WasmJs, with the same assertions, and a failure on any of them SHALL fail the run.

#### Scenario: Same suite, four platforms
- **WHEN** the full test task runs
- **THEN** every common test runs once per platform

#### Scenario: Common UI test
- **WHEN** a renderer test in common code runs on any of the four platforms
- **THEN** it finds the tile by its test tag and checks the same behavior

### Requirement: Every platform implementation is tested on its platform
Every `actual` and every platform binding SHALL have a test in its platform's test source set that checks its observable result against the platform's real API.

#### Scenario: File storage on WasmJs
- **WHEN** the WasmJs file handler writes, reads, lists and deletes a file
- **THEN** a WasmJs test in the browser checks each result and the failure on a missing file

#### Scenario: System UI boundary
- **WHEN** a platform implementation hands control to system UI (camera, permission prompt)
- **THEN** the test drives up to that boundary and checks the handling of every possible answer

### Requirement: Suites run on pull requests and locally
All suites SHALL run on every pull request to the main branch, the iOS one on a macOS runner, and SHALL have documented local commands.

#### Scenario: Pull request
- **WHEN** a pull request targets the main branch
- **THEN** the JVM, Android host, iOS simulator and WasmJs suites run and any failure fails the check

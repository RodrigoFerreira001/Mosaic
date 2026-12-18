# test-screenshots Specification

## Purpose
Lets a test capture what the client rendered and compare it with a stored reference, to catch visual regressions of server-built screens.

## Requirements

### Requirement: Capture
A session SHALL capture the current screen, or one tile by id, as an image at the device profile's size and density.

#### Scenario: Whole screen
- **WHEN** a test captures the screen on a phone profile
- **THEN** the image has the phone's pixel dimensions

#### Scenario: One tile
- **WHEN** a test captures a tile by id
- **THEN** the image has that tile's bounds

### Requirement: Golden comparison
A test SHALL be able to assert that a capture matches a named golden image within a tolerance, and a mismatch SHALL write the actual and a difference image next to the golden and fail with the mismatch ratio.

#### Scenario: Match
- **WHEN** the capture equals the golden
- **THEN** the assertion passes

#### Scenario: Within tolerance
- **WHEN** the capture differs in fewer pixels than the tolerance allows
- **THEN** the assertion passes

#### Scenario: Mismatch
- **WHEN** the capture differs beyond the tolerance
- **THEN** the assertion fails, naming the golden and the ratio, and the actual and difference images are written

### Requirement: Record mode
With record mode on, an assertion SHALL write or overwrite the golden instead of comparing, and a missing golden with record mode off SHALL fail with a message that says how to record it.

#### Scenario: Record
- **WHEN** record mode is on and a golden is missing
- **THEN** the golden is created and the assertion passes

#### Scenario: Missing golden
- **WHEN** record mode is off and a golden is missing
- **THEN** the assertion fails and the message names the property that turns record mode on

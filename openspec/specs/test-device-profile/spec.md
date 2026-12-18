# test-device-profile Specification

## Purpose
Lets a test choose and change the simulated device so layouts, adaptive tiles and the headers sent to the server can be verified for phones, tablets and desktops.

## Requirements

### Requirement: Device characteristics
A device profile SHALL define screen size in dp, density, orientation, window size class, font scale, dark mode, locale, platform name, app version and insets, and the session SHALL apply every one of them to the running client.

#### Scenario: Window size class selects the adaptive branch
- **WHEN** a screen with an adaptive visibility tile runs on `phone()` and then on `tablet()`
- **THEN** the branch shown matches each device's window size class

#### Scenario: Dark mode
- **WHEN** a session runs with dark mode on
- **THEN** theme colors resolve to the dark scheme

#### Scenario: Font scale
- **WHEN** a session runs with a font scale of 2
- **THEN** text is laid out at twice its normal size

### Requirement: Presets
The module SHALL provide `phone()`, `tablet()` and `desktop()` presets, each overridable field by field.

#### Scenario: Override one field
- **WHEN** a test takes `phone()` and overrides only dark mode
- **THEN** the other fields keep the preset values

### Requirement: Rotation during a test
A session SHALL let a test rotate the device while the app runs, swapping the screen dimensions and updating the window size class, with state kept.

#### Scenario: Rotate keeps state
- **WHEN** a test types in a field and rotates the device
- **THEN** the field still holds the text and the layout reflects the new orientation

### Requirement: Headers reflect the device
The `x-mosaic-*` headers the server receives SHALL carry the profile's platform name and app version.

#### Scenario: Platform and version
- **WHEN** a session runs with platform `iOS` and app version `3.1.0`
- **THEN** the recorded requests carry those values in the matching headers

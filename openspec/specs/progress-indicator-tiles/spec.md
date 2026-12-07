# progress-indicator-tiles Specification

## Purpose
Defines the appearance parameters of `CircularProgressIndicator` and `LinearProgressIndicator`, each with the Compose default when absent, so a backend can color and shape a progress indicator the way a Compose developer would.

## Requirements

### Requirement: Absent parameters keep the Compose defaults
Every parameter this capability adds SHALL be optional, and an indicator that omits all of them SHALL render as it did before, determinate or indeterminate.

#### Scenario: Nothing set
- **WHEN** a progress indicator sets none of the new parameters
- **THEN** it renders as before

### Requirement: Indicators accept color and track color
Both indicators SHALL accept `color`, the color of the moving part, and `trackColor`, the color of the track behind it. A color left out SHALL keep the Compose default.

#### Scenario: A colored determinate indicator
- **WHEN** an indicator with a `progress` sets `color` and `trackColor`
- **THEN** the filled part takes `color` and the rest of the track takes `trackColor`

#### Scenario: A colored indeterminate indicator
- **WHEN** an indicator with no `progress` sets `color`
- **THEN** the moving part takes that color

### Requirement: Indicators accept a stroke cap and the circular one a stroke width
Both indicators SHALL accept `strokeCap` of `BUTT`, `ROUND` or `SQUARE`, and `CircularProgressIndicator` SHALL accept `strokeWidth` in dp. A value left out SHALL keep the Compose default of that indicator and of its determinate or indeterminate form.

#### Scenario: A thick circular indicator
- **WHEN** a circular indicator sets `strokeWidth` to 8
- **THEN** its ring is drawn 8dp thick

#### Scenario: A square cap
- **WHEN** a linear indicator sets `strokeCap` to `SQUARE`
- **THEN** the ends of its bar are square

### Requirement: Older payloads decode as before
A payload written before this change SHALL decode and render the same as before.

#### Scenario: An old indicator
- **WHEN** an indicator payload written before this change is decoded
- **THEN** it decodes, with every new field absent

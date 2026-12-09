# wavy-progress-tiles Specification

## Purpose
Defines the `CircularWavyProgressIndicator` and `LinearWavyProgressIndicator` tiles, the expressive wavy progress indicators.

## Requirements

### Requirement: Wavy indicators draw a wavy progress
Each wavy indicator SHALL draw the wavy indicator at `progress` (0 to 1) or indeterminate when it is left out, with `color`, `trackColor`, `strokeWidth`, `trackStrokeWidth`, `gapSize`, `amplitude`, `wavelength` and `waveSpeed`, and the linear one also `stopSize`; each left out keeps the Compose default.

#### Scenario: Determinate
- **WHEN** `progress` is `0.5`
- **THEN** half of the wave is drawn in the indicator color over the track

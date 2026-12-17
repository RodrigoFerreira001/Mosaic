# animation-size Specification

## Purpose
Lets a server-driven tile animate its real measured size, so appearing, disappearing or swapped content grows or shrinks the layout smoothly instead of jumping to the final size.

## ADDED Requirements

### Requirement: Opt-in size animation
`AnimatedVisibility` and `AnimatedContent` SHALL accept an optional `animateSize` animation spec. When it is absent, behavior SHALL be unchanged from before this capability.

#### Scenario: Absent field keeps current behavior
- **WHEN** a tile is sent without `animateSize`
- **THEN** its size changes instantly, exactly as before

#### Scenario: Old client receives the field
- **WHEN** a client that does not know `animateSize` receives a tile that has it
- **THEN** it decodes the tile and ignores the field

### Requirement: AnimatedVisibility animates its measured size
With `animateSize` set, an `AnimatedVisibility` SHALL grow its measured size from zero on show and shrink it to zero on hide, along the given spec, running in parallel with its enter and exit transitions.

#### Scenario: Show pushes the neighbors progressively
- **WHEN** a hidden tile with `animateSize` is shown
- **THEN** the tiles below it and the parent container move progressively over the spec's duration, not on the first frame

#### Scenario: Hide pulls the neighbors progressively
- **WHEN** a visible tile with `animateSize` is hidden
- **THEN** the space it occupied closes progressively, and its children leave composition only after the exit finishes

#### Scenario: Interrupted mid-transition
- **WHEN** the visibility flips again before the size has settled
- **THEN** the size reverses from its current value without a jump

### Requirement: AnimatedContent animates between key sizes
With `animateSize` set, an `AnimatedContent` SHALL animate its measured size from the size of the outgoing key to the size of the incoming key.

#### Scenario: Keys of different height
- **WHEN** `currentKey` changes to a key whose content is taller
- **THEN** the tile grows progressively while the content transition runs, and the tiles below follow

#### Scenario: Same size
- **WHEN** the two keys measure the same
- **THEN** no size animation is visible

#### Scenario: Unknown key
- **WHEN** `currentKey` has no content
- **THEN** the tile animates to the empty size and logs the existing warning

### Requirement: Animation triggers are unaffected
Size animation SHALL NOT change when `OnAnimationStart`, `OnAnimationEnd` and `OnAnimationCancel` fire.

#### Scenario: Triggers with animateSize
- **WHEN** a show runs to completion with `animateSize` set
- **THEN** `OnAnimationStart` fires once at the beginning and `OnAnimationEnd` once when the transition settles

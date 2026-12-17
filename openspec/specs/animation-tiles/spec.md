# animation-tiles Specification

## Purpose
Defines the AnimatedVisibility, AnimatedTransform and AnimatedContent tiles: what a backend can declare about an animation, how each tile behaves over time, and which triggers it fires, so a server can animate a screen without a client release.

## Requirements

### Requirement: AnimatedVisibility shows and hides its children with transitions
The AnimatedVisibility tile SHALL take a `visible` flag, a list of enter transitions, a list of exit transitions and child tiles. While `visible` is true the children SHALL be composed, and while it is false they SHALL NOT be composed. Changing the flag SHALL run the enter transitions (false to true) or the exit transitions (true to false), combined the same way navigation combines them. An empty list SHALL mean no animation for that direction.

#### Scenario: First composition visible
- **WHEN** the tile is first composed with `visible = true`
- **THEN** its children are shown immediately and the enter transitions do not run, as in Compose

#### Scenario: Flag turns false
- **WHEN** the screen updates `visible` from true to false
- **THEN** the exit transitions run and the children are removed from composition when they finish

#### Scenario: No transitions declared
- **WHEN** both lists are empty
- **THEN** the children appear and disappear immediately with the flag

### Requirement: Enter and exit transitions gain scale and expand variants
The enter transition schema SHALL accept a scale-in and an expand-in variant, and the exit transition schema SHALL accept a scale-out and a shrink-out variant, in addition to the existing variants. Existing variants and their defaults SHALL NOT change, so a screen that only uses them behaves exactly as before.

#### Scenario: Navigation unchanged
- **WHEN** a navigation entry declares only the existing fade and slide variants
- **THEN** it animates exactly as it did before this change

### Requirement: AnimatedTransform animates transform properties between two states
The AnimatedTransform tile SHALL animate alpha, rotation around X, Y and Z, scale on X and Y and translation on X and Y of its children from a `from` set of values to a `to` set. Every property in a set SHALL be optional.

#### Scenario: From and to
- **WHEN** `from` has alpha 0 and `to` has alpha 1
- **THEN** the children's alpha moves from 0 to 1 over the animation and the other properties stay neutral

#### Scenario: Keyframe in the middle
- **WHEN** a keyframe at fraction 0.5 sets scaleX to 1.5 while `from` and `to` set it to 1
- **THEN** scaleX reaches 1.5 halfway through the progress and returns to 1 at the end

#### Scenario: Absent property
- **WHEN** a property is absent from both sets, or from only one of them
- **THEN** it keeps its neutral value (alpha 1, rotation 0, scale 1, translation 0), and for a property absent from one side that side uses the neutral value

#### Scenario: Children keep their own layout
- **WHEN** the animation runs
- **THEN** only the drawing of the children is transformed and their measured size and position in the parent do not change

### Requirement: AnimatedTransform accepts intermediate keyframes
The AnimatedTransform tile SHALL accept intermediate keyframes, each with a fraction strictly between 0 and 1 and a set of values, and SHALL interpolate each property through the keyframes in fraction order.

#### Scenario: Keyframes out of order
- **WHEN** the keyframes are declared with fractions 0.7 and then 0.3
- **THEN** they are applied in fraction order, 0.3 first

### Requirement: AnimatedTransform timing, iterations and direction
The AnimatedTransform tile SHALL take an animation spec (tween or spring) that shapes one iteration, an iteration count that is either a positive integer or infinite, a direction (normal, reverse or alternate) and a start delay. With the alternate direction every second iteration SHALL run backwards. An iteration count of zero or less SHALL be treated as one iteration.

#### Scenario: Infinite spin
- **WHEN** `iterations` is infinite and rotationZ goes from 0 to 360 with a linear tween
- **THEN** the children rotate continuously until a stop or pause event or until the tile leaves the screen

#### Scenario: Alternate pulse
- **WHEN** the direction is alternate with 2 iterations and scale goes from 1 to 1.2
- **THEN** the first iteration grows to 1.2 and the second shrinks back to 1

#### Scenario: Invalid count
- **WHEN** `iterations` is 0
- **THEN** the animation runs one iteration

### Requirement: AnimatedTransform start behavior
The AnimatedTransform tile SHALL stay idle at its `from` values until it is played, unless `autoPlay` is true, in which case it SHALL start when it first enters composition. `autoPlay` SHALL default to false.

#### Scenario: Not auto-played
- **WHEN** the tile is displayed with the default `autoPlay`
- **THEN** it shows the `from` values and nothing moves until a play event arrives

#### Scenario: Auto-played
- **WHEN** `autoPlay` is true
- **THEN** the animation starts on first composition and `OnAnimationStart` fires

### Requirement: Animated tiles fire animation triggers
The AnimatedTransform tile SHALL fire `OnAnimationStart` when a run starts, `OnAnimationRepeat` at the start of every iteration after the first, `OnAnimationEnd` when a finite animation completes its last iteration, and `OnAnimationCancel` when a running animation is stopped by a stop event or when the tile leaves composition while running. A pause SHALL fire none of these.

#### Scenario: Finite run
- **WHEN** a transform with 3 iterations is played and left to finish
- **THEN** `OnAnimationStart` fires once, `OnAnimationRepeat` fires twice and `OnAnimationEnd` fires once

#### Scenario: Stop while running
- **WHEN** a running transform receives a stop event
- **THEN** `OnAnimationCancel` fires and `OnAnimationEnd` does not

#### Scenario: Tile removed while running
- **WHEN** a screen update removes a tile whose animation is running
- **THEN** the animation is cancelled and `OnAnimationCancel` fires once

### Requirement: State-driven tiles fire animation triggers around their transitions
The AnimatedVisibility and AnimatedContent tiles SHALL fire `OnAnimationStart` and `OnAnimationEnd` around each of their transitions and `OnAnimationCancel` when a transition is interrupted by another change.

#### Scenario: Interrupted transition
- **WHEN** `currentKey` changes again while the previous transition is still running
- **THEN** `OnAnimationCancel` fires for the interrupted transition and `OnAnimationStart` fires for the new one

### Requirement: AnimatedContent swaps content by key
The AnimatedContent tile SHALL hold a list of entries, each with a key and child tiles, and a `currentKey`. It SHALL render the children of the entry whose key equals `currentKey`. When `currentKey` matches no entry the tile SHALL render nothing and SHALL log a warning.

#### Scenario: Key changes
- **WHEN** the screen updates `currentKey` from "a" to "b"
- **THEN** the content of "a" leaves and the content of "b" enters with the declared transition

#### Scenario: Crossfade
- **WHEN** the transition declares a fade in and a fade out
- **THEN** the content crossfades between the two entries

#### Scenario: Unknown key
- **WHEN** `currentKey` is "zzz" and no entry has that key
- **THEN** nothing is rendered and a warning is logged

#### Scenario: Duplicate keys
- **WHEN** two entries share the key "a" and `currentKey` is "a"
- **THEN** the first entry is rendered

#### Scenario: Same key updated
- **WHEN** an update sets `currentKey` to the value it already has
- **THEN** no transition runs

### Requirement: AnimatedContent transition
When `currentKey` changes to another existing key the AnimatedContent tile SHALL animate from the old entry to the new one with the declared content transition, whose enter and exit lists follow the navigation transition schema.

#### Scenario: No transition declared
- **WHEN** the transition has empty enter and exit lists
- **THEN** the new content replaces the old one immediately

### Requirement: Animated tiles behave as ordinary tiles
Every animated tile SHALL carry the base tile fields (id, events, style, search terms, visibility) and SHALL fire `OnDisplay` like any container tile. Children SHALL be recomposed only when their own state changes, not on every animation frame.

#### Scenario: Hidden by visibility
- **WHEN** the tile's visibility is not visible
- **THEN** it follows the same visibility rules as other container tiles

# animation-control-events Specification

## Purpose
Defines the events that control a running animation by tile id and the animation triggers they and the animated tiles produce, so a server flow can play, pause, resume, stop and seek an animation at the moment it chooses.

## Requirements

### Requirement: Control events address an animated tile by id
PlayAnimation, PauseAnimation, ResumeAnimation, StopAnimation and SeekAnimation SHALL each take the id of the target tile and SHALL deliver the command to the screen's tiles without waiting for the animation. Each SHALL fire `OnSuccess` once the command has been delivered. A command whose tile id matches no animated tile on the screen SHALL have no visible effect and SHALL still fire `OnSuccess`, as the scroll event does.

#### Scenario: Unknown tile id
- **WHEN** PlayAnimation targets an id that no tile on the screen has
- **THEN** nothing animates and `OnSuccess` fires

#### Scenario: Tile of another type
- **WHEN** a control event targets a tile that is not animated
- **THEN** nothing happens and `OnSuccess` fires

### Requirement: PlayAnimation starts or restarts a run
PlayAnimation SHALL take `fromStart` (default true), `reverse` (default false) and `speed` (default 1). With `fromStart` true the animation SHALL restart from its beginning, and with it false a paused or stopped-at-the-end animation SHALL continue from its current progress. `reverse` SHALL run the animation from the `to` values toward the `from` values. `speed` SHALL scale the duration and delay of a tween spec and SHALL have no effect on a spring spec.

#### Scenario: Play from the start
- **WHEN** a finished transform receives PlayAnimation with the defaults
- **THEN** it returns to its `from` values and runs again, firing `OnAnimationStart`

#### Scenario: Invalid speed
- **WHEN** `speed` is 0 or negative
- **THEN** it is treated as 1

#### Scenario: Double speed
- **WHEN** a 1000 ms tween receives PlayAnimation with speed 2
- **THEN** one iteration takes 500 ms

#### Scenario: Play while running with fromStart false
- **WHEN** a running animation receives PlayAnimation with `fromStart = false`
- **THEN** it keeps running without restarting and no new `OnAnimationStart` fires

#### Scenario: Visibility tile
- **WHEN** PlayAnimation targets an AnimatedVisibility tile
- **THEN** it shows the children, or hides them when `reverse` is true

### Requirement: Playing an animation that is already running
Playing an animation that is already running SHALL restart it when `fromStart` is true and SHALL do nothing when it is false.

#### Scenario: Play while running with fromStart true
- **WHEN** a running animation receives PlayAnimation with the defaults
- **THEN** it restarts from its beginning and `OnAnimationStart` fires again

### Requirement: PauseAnimation and ResumeAnimation
PauseAnimation SHALL freeze a running animation at its current progress without firing any animation trigger. ResumeAnimation SHALL continue a paused animation from that progress with the remaining time of the current iteration and SHALL NOT fire `OnAnimationStart`. Pausing an idle, finished or already paused animation, and resuming one that is not paused, SHALL have no effect.

#### Scenario: Pause and resume
- **WHEN** an animation is paused halfway and later resumed
- **THEN** it continues from the halfway values instead of restarting

#### Scenario: Pause when idle
- **WHEN** PauseAnimation targets a tile that has not been played
- **THEN** it stays idle at its `from` values

### Requirement: StopAnimation ends a run
StopAnimation SHALL take `reset` (default true). A running or paused animation SHALL end, fire `OnAnimationCancel`, and either return to its `from` values when `reset` is true or stay at its current progress when it is false. Stopping an animation that is idle or already finished SHALL have no effect and SHALL NOT fire `OnAnimationCancel`.

#### Scenario: Stop with reset
- **WHEN** a running spin receives StopAnimation with the defaults
- **THEN** the children return to rotation 0 and `OnAnimationCancel` fires

#### Scenario: Stop without reset
- **WHEN** a running animation receives StopAnimation with `reset = false`
- **THEN** the children stay at the values reached when it stopped

### Requirement: SeekAnimation sets the progress
SeekAnimation SHALL take a `fraction` and SHALL set the progress of the target animation to it, clamped to the range 0 to 1, leaving the animation paused at that progress. A running animation SHALL be paused by the seek, and no animation trigger SHALL fire. A fraction that is not a number SHALL be treated as 0.

#### Scenario: Seek in range
- **WHEN** SeekAnimation sets the fraction to 0.25
- **THEN** the tile shows the values at a quarter of the animation and stays there

#### Scenario: Seek out of range
- **WHEN** the fraction is 3
- **THEN** it is treated as 1

### Requirement: Animation triggers are registered
`OnAnimationStart`, `OnAnimationEnd`, `OnAnimationRepeat` and `OnAnimationCancel` SHALL be serializable event triggers available to any event attached to an animated tile, and SHALL appear in the trigger registry with the animated tiles that fire them. `OnAnimationRepeat` SHALL carry the number of the iteration that is starting as incoming data.

#### Scenario: Event chained on a trigger
- **WHEN** an event with trigger `OnAnimationEnd` is attached to a finite AnimatedTransform
- **THEN** it runs once when the last iteration completes

#### Scenario: Registry check
- **WHEN** the trigger registry is built from the schemas
- **THEN** every animated tile and control event lists exactly the triggers it fires

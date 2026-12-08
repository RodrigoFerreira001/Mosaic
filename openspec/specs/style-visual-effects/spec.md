# style-visual-effects Specification

## Purpose
Defines the `alpha`, `rotate`, `scale`, `translate` and `shadow` fields of a tile's style, each mirroring the Compose modifier of the same name, so a backend can fade, tilt, resize, move and lift a tile without wrapper tiles.

## Requirements

### Requirement: Absent fields keep the current look
Every field this capability adds SHALL be optional, and a style that omits all of them SHALL render as before.

#### Scenario: Nothing set
- **WHEN** a tile's style sets none of the new fields
- **THEN** it renders exactly as before

### Requirement: Style accepts alpha for the whole tile
`style.alpha` SHALL be the opacity of the tile and everything it draws, its children included, as `Modifier.alpha` does, from `0` (invisible) to `1` (opaque); a value outside that range SHALL be limited to it. It SHALL be separate from the `alpha` of a background, which only fades the background fill, and both SHALL apply when both are set.

#### Scenario: A faded tile
- **WHEN** a tile with a solid background and a text child sets `style.alpha` to `0.5`
- **THEN** the background and the text are both drawn at half opacity

#### Scenario: Alpha and background alpha together
- **WHEN** a tile sets `style.alpha` to `0.5` and a background with `alpha` `0.5`
- **THEN** the background is drawn at a quarter of its opacity

### Requirement: Style accepts rotate
`style.rotate` SHALL rotate the tile and its content clockwise by that many degrees around the center of the tile, as `Modifier.rotate` does, without changing the space the tile takes in its parent.

#### Scenario: A rotated tile
- **WHEN** a tile sets `style.rotate` to `90`
- **THEN** it is drawn turned a quarter turn around its center and its neighbors do not move

### Requirement: Style accepts scale
`style.scale` SHALL scale the tile and its content around its center, `x` horizontally and `y` vertically, as `Modifier.scale(scaleX, scaleY)` does; a `y` left out SHALL equal `x`. It SHALL NOT change the space the tile takes in its parent.

#### Scenario: A uniform scale
- **WHEN** a tile sets `style.scale` with only `x` set to `2`
- **THEN** it is drawn twice as wide and twice as tall around its center

### Requirement: Style accepts translate
`style.translate` SHALL move the drawn tile by `x` and `y` dp, positive to the end and downward, without changing the space it takes in its parent or the position of its neighbors; an axis left out SHALL be `0`. A click on the moved tile SHALL land where it is drawn.

#### Scenario: A moved tile
- **WHEN** a tile sets `style.translate` to `x` `20` and `y` `10`
- **THEN** it is drawn 20dp to the end and 10dp lower than its place, and tapping it there fires its click event

### Requirement: Style accepts a shadow
`style.shadow` SHALL draw a shadow under the tile with the given `elevation` (dp or level), along `shape` when set and otherwise along the clip shape when the style has a clip and a rectangle when not. `clip` SHALL decide whether the content is cut to the shadow's shape, and when left out it SHALL follow `Modifier.shadow`, which cuts when the elevation is above zero. `ambientColor` and `spotColor` SHALL color the two light sources and, left out, keep the platform defaults.

#### Scenario: A lifted card
- **WHEN** a tile with a background sets `style.shadow` with an elevation of `8` dp
- **THEN** a shadow is drawn around its edge and the background stays inside the shadow's shape

#### Scenario: A shadow with a shape
- **WHEN** a tile sets `style.shadow` with a circle `shape`
- **THEN** the shadow follows the circle

### Requirement: The effects apply in a fixed order
The transforms (`alpha`, `rotate`, `scale`, `translate`) SHALL apply to the tile after its margin, size and position are resolved and before its shadow, clip, background, click, border and padding, so they transform the drawn tile as a whole and never its margin.

#### Scenario: Margin stays put
- **WHEN** a tile with a margin sets `style.translate`
- **THEN** only the drawn tile moves, and the margin around its place is unchanged

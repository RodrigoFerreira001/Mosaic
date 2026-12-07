# rich-text-tile Specification

## Purpose
Defines the `RichText` tile: text with mixed styling, paragraph formatting, inline icons and links, described as a string and a list of spans over it, so a backend can write a sentence with a bold word, a superscript, a link and an icon without composing several tiles.

## Requirements

### Requirement: Text and spans
The `RichText` tile SHALL render its text and apply each span to the characters from the span's start (inclusive) to its end (exclusive), and a tile with no spans SHALL render like a `SimpleText` with the same text and whole-text fields.

#### Scenario: Plain text
- **WHEN** a `RichText` has text and no spans
- **THEN** it renders that text with the whole-text style

#### Scenario: Styled range
- **WHEN** a span of the style kind covers characters 6 to 11 with the bold weight
- **THEN** only those characters are bold

### Requirement: Whole-text fields
`RichText` SHALL accept the same whole-text fields, with the same names, types and meaning, as `SimpleText`: color, typography, auto size, font size, style, weight and family, letter spacing, text decoration, text align, line height, overflow, soft wrap, maximum and minimum lines. They SHALL apply to the whole text and a span SHALL override them over its range.

#### Scenario: Span overrides the whole text
- **WHEN** the tile sets a blue color and a span sets red over some characters
- **THEN** those characters are red and the rest are blue

### Requirement: Style spans
A style span SHALL accept, each optional: a typography token, a color, a background color, a font size, a font style, a font weight, a font family, a letter spacing, a text decoration, and a baseline shift that is superscript, subscript or a custom multiplier. A typography token SHALL be the base of the span and each other property SHALL replace one property of it.

#### Scenario: Superscript
- **WHEN** a style span sets the superscript baseline shift over one character
- **THEN** that character is drawn smaller and raised

#### Scenario: Underline
- **WHEN** a style span sets the underline text decoration
- **THEN** its range is underlined

#### Scenario: Typography with an override
- **WHEN** a style span sets a typography token and a font weight
- **THEN** its range uses the token with that weight

### Requirement: Paragraph spans
A paragraph span SHALL accept, each optional: a text alignment, a line height and a text indent (first line and the remaining lines), and SHALL apply them to the paragraphs its range touches.

#### Scenario: Centered paragraph
- **WHEN** a paragraph span sets the center alignment over the second line of a two-line text
- **THEN** the second line is centered and the first is not

### Requirement: Links
A link span SHALL be either a URL link or a clickable link, each optionally styled for its normal, focused, hovered and pressed states with the same properties as a style span. A URL link SHALL open its URL in the platform when activated. A clickable link SHALL carry a tag and fire the `OnTextLinkClick` trigger with that tag when activated.

#### Scenario: URL link
- **WHEN** a URL link is activated
- **THEN** the platform opens its URL

#### Scenario: Clickable link
- **WHEN** a clickable link with the tag `terms` is activated and the tile declares an event for `OnTextLinkClick` with that tag
- **THEN** that event runs

#### Scenario: Another tag
- **WHEN** a clickable link is activated and the tile declares an event only for a different tag
- **THEN** that event does not run

#### Scenario: Link style
- **WHEN** a link sets a pressed style with another color
- **THEN** the link is drawn with that color while pressed

### Requirement: Inline icons
An icon span SHALL replace the characters of its range with an icon drawn inline, whole and at the size its own icon schema gives it, in a square slot of exactly that size, aligned by an optional vertical alignment, and the characters it covers SHALL be the icon's alternate text, which assistive technology reads as the description of the icon. An icon span MAY carry a tag, which makes the icon tappable.

#### Scenario: Icon in a sentence
- **WHEN** an icon span covers one character of the text
- **THEN** an icon is drawn in that position and the surrounding characters keep their positions relative to it

#### Scenario: Sizes 16, 24 and 32
- **WHEN** an icon span holds an icon of size 16, 24 or 32
- **THEN** the icon is drawn complete at that size, in a slot of that size, and no part of it is cut at any vertical alignment

#### Scenario: A tappable icon
- **WHEN** an icon span carries a tag and the icon is tapped
- **THEN** `OnTextLinkClick` fires with that tag, and an icon span without a tag does nothing when tapped

#### Scenario: Hand cursor
- **WHEN** a pointer hovers a tagged icon span
- **THEN** the cursor is the hand, and over an icon span without a tag it stays the default

#### Scenario: Long alternate text does not move other spans
- **WHEN** an icon span covers sixteen characters and a link or a style span comes after it
- **THEN** the link and the style cover the same characters of the text as before, and tapping the link fires its tag

#### Scenario: Default size
- **WHEN** the icon of an icon span has no size
- **THEN** it is drawn at twenty-four

### Requirement: Invalid ranges
A span whose start is negative, whose end is not greater than its start, or whose end exceeds the text length SHALL be rejected when the tile is built on the server, and SHALL be ignored when a client decodes it, and two icon spans SHALL NOT overlap.

#### Scenario: Out-of-bounds span on the server
- **WHEN** a span ends after the text length
- **THEN** building the tile fails with an error naming the span

#### Scenario: Out-of-bounds span on the client
- **WHEN** a client decodes a payload with such a span
- **THEN** the tile renders without that span

### Requirement: RichText trigger and interaction
`RichText` SHALL declare `OnClick`, `OnLongPress` and `OnTextLinkClick` among its triggers, and `OnTextLinkClick` SHALL carry the tag of the clicked link so events can be wired per link.

#### Scenario: Registry
- **WHEN** the built-in trigger registry is read for `RichText`
- **THEN** it lists the three triggers and names `OnTextLinkClick` as an item trigger of the span list

### Requirement: Builder on the server
The server DSL SHALL offer `RichText` with the raw `text` and `spans` and a builder form that appends text pieces and computes each span's range from what was appended, so a screen author does not count characters.

#### Scenario: Builder computes ranges
- **WHEN** a screen appends "Read the ", then a bold "terms", then " first"
- **THEN** the tile text is "Read the terms first" and the bold span covers characters 9 to 14

### Requirement: Registration
`RichText` and `OnTextLinkClick` SHALL be registered for serialization and the client SHALL register the tile's definition, so a payload that uses them decodes and renders.

#### Scenario: Round trip
- **WHEN** a `RichText` with one span of every kind is encoded and decoded
- **THEN** the result equals the original

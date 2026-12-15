package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders.oceanTheme
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurface
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHigh
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerLow
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerLowest
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.theme.ResetTheme
import dev.catbit.mosaic.server.builder.event.builders.theme.SetColorMode
import dev.catbit.mosaic.server.builder.event.builders.theme.SetTheme
import dev.catbit.mosaic.server.builder.event.builders.theme.colorModeDark
import dev.catbit.mosaic.server.builder.event.builders.theme.colorModeLight
import dev.catbit.mosaic.server.builder.event.builders.theme.colorModeSystemDefault
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.buttonColors
import dev.catbit.mosaic.server.builder.style.buttonElevation
import dev.catbit.mosaic.server.builder.style.cardColors
import dev.catbit.mosaic.server.builder.style.cardElevation
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.elevationLevel2
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.style.switchColors
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.text.centerTextAlign
import dev.catbit.mosaic.server.builder.text.endTextAlign
import dev.catbit.mosaic.server.builder.text.startTextAlign
import dev.catbit.mosaic.server.builder.text.ellipsisTextOverflow
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Card
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlexBox
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexWrap
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Switch
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.visible
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyBodySmall
import dev.catbit.mosaic.server.builder.typography.typographyDisplayLarge
import dev.catbit.mosaic.server.builder.typography.typographyDisplayMedium
import dev.catbit.mosaic.server.builder.typography.typographyDisplaySmall
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineLarge
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineMedium
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineSmall
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyLabelMedium
import dev.catbit.mosaic.server.builder.typography.typographyLabelSmall
import dev.catbit.mosaic.server.builder.typography.typographyTitleLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleSmall

const val STYLE_BEHAVIOR_GROUP = "Behavior"
const val STYLE_BEHAVIOR_ICON = "touch_app"
const val STYLE_THEME_GROUP = "Theme"
const val STYLE_THEME_ICON = "brush"

private const val VISIBILITY_DEMO_TARGET = "style_visibility_target"

private fun dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope.VisibilityButton(label: String, value: String) {
    Button(
        text = label,
        buttonType = outlinedButton(),
        style = { size(width = weightHorizontally(1f), height = wrapVertically()) },
        events = {
            UpdateTiles(
                trigger = EventTriggers.onClick(),
                updates = { update(tileId = VISIBILITY_DEMO_TARGET, updateData = inlineTileUpdateData("visibility" to value)) }
            )
        }
    )
}

val visibilityPage = stylePage(
    id = "style_visibility",
    group = STYLE_BEHAVIOR_GROUP,
    icon = STYLE_BEHAVIOR_ICON,
    title = "Visibility",
    summary = "Shows a tile, hides it but keeps its space, or removes it from the layout, and changes that at runtime by tile id.",
    sections = listOf(
        section(
            "What it is",
            "visibility is a parameter of every tile, next to style and events. It is not a field of the style block. It has three values and the difference is what happens to the space: visible() draws the tile, invisible() hides it but the space stays, as visibility: hidden does in CSS, and gone() takes it out of the layout so the neighbors close the gap.",
            "The value can change while the screen is on. An UpdateTiles event updates a tile by its id, so a banner is dismissed or a section is revealed without replacing the screen. The tile needs an id for that, and the event has to use the exact id."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 170, "Space it takes" to 200, "Use it for" to 330,
                rows = listOf(
                    listOf("visibility = visible()", "Its own space.", "The default. A tile you never pass visibility to is visible."),
                    listOf("visibility = invisible()", "Its own space stays, drawn empty.", "When moving the neighbors would be worse than a gap: a spinner that would shift a button, a validation message that would push the form down."),
                    listOf("visibility = gone()", "None: the client does not render the tile and the neighbors close the gap.", "Dismissed banners, collapsed sections, options that do not apply to this user."),
                    listOf("UpdateTiles(updates = { update(tileId, inlineTileUpdateData(\"visibility\" to \"GONE\")) })", "Changes the value at runtime. The names are VISIBLE, INVISIBLE and GONE.", "Revealing or dismissing a tile from a button, a timer or a server response."),
                )
            )
        ),
        DocPageSection(
            title = "Visibility on real tiles",
            variants = listOf(
                variant(
                    "The three states side by side",
                    "The tile between the two labels changes with each button. Invisible leaves a hole the size of the tile, and gone closes it: watch the label on the right move. The buttons set an explicit state, so pressing one twice changes nothing.",
                    """
                    Box(id = "target", visibility = gone()) { }

                    Button(
                        text = "Gone",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update(
                                        tileId = "target",
                                        updateData = inlineTileUpdateData("visibility" to "GONE")
                                    )
                                }
                            )
                        }
                    )
                    """
                ) {
                    DemoStack {
                        Row(
                            style = { size(width = fillHorizontally(), height = fixedVertically(64)); clip(roundedCornerShape(all = 16)); background(color(themeColorSurfaceContainerHighest())); padding(horizontal = 12) },
                            arrangement = arrangeHorizontallySpacedBy(8),
                            alignment = alignVerticallyToCenter()
                        ) {
                            DemoBlock("before")
                            Box(
                                id = VISIBILITY_DEMO_TARGET,
                                alignment = alignToCenter(),
                                style = { size(width = fixedHorizontally(72), height = fixedVertically(40)); clip(roundedCornerShape(all = 12)); background(color(themeColorTertiary())) }
                            ) {
                                SimpleText(text = "target", typography = typographyLabelMedium(), color = color(themeColorSurface()))
                            }
                            DemoBlock("after", container = themeColorSecondaryContainer(), content = themeColorOnSecondaryContainer())
                        }
                        Row(
                            style = { size(width = fillHorizontally(), height = wrapVertically()) },
                            arrangement = arrangeHorizontallySpacedBy(8)
                        ) {
                            VisibilityButton("Visible", "VISIBLE")
                            VisibilityButton("Invisible", "INVISIBLE")
                            VisibilityButton("Gone", "GONE")
                        }
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Prefer explicit states to a toggle: a toggle needs to know the current value, and two quick taps can leave the screen and the server disagreeing.",
                ShowroomCalloutKind.WARNING to "A tile with gone() is not rendered at all, so a rule that waits for something inside it will not see it. Reveal the tile first, then act on it.",
                ShowroomCalloutKind.INFO to "To make a tile fade rather than vanish, use alpha in the style; visibility is for layout."
            )
        ),
    ),
    related = listOf(ShowroomRelation("UpdateTiles", ShowroomKind.EVENT, "Changes a tile's visibility at runtime, by id."))
)

val transitionsPage = stylePage(
    id = "style_transitions",
    group = STYLE_BEHAVIOR_GROUP,
    icon = STYLE_BEHAVIOR_ICON,
    title = "Screen transitions",
    summary = "How a screen enters and leaves: the transition helpers, the timing they take, and where they are set.",
    sections = listOf(
        section(
            "What it is",
            "A transition is a pair: what the new screen does to enter and what the old one does to leave. Every helper returns a ContentTransitionSchema and takes an optional animationSpec. They are set on a Graph, a NestedNavigationGraph or a single entry: transition for going forward, popTransition for going back and predictivePopTransition for the back gesture. An entry can override what the graph sets.",
            "Transitions are not part of a tile's style block. They live in the navigation graph and they are about screens, not about tiles. The Navigation Lab runs them live."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "Helper" to 240, "What the new screen does" to 220, "What the old screen does" to 230,
                rows = listOf(
                    listOf("slideInFromLeftTransition()\nslideInFromRightTransition()\nslideInFromBottomTransition()\nslideInFromTopTransition()", "Slides in from that side.", "Nothing: it is replaced at once."),
                    listOf("slideOutToLeftTransition()\nslideOutToRightTransition()\nslideOutToTopTransition()\nslideOutToBottomTransition()", "Nothing: it appears at once, under the old one.", "Slides out toward that side."),
                    listOf("slideHorizontalTransition()", "Slides in from the right.", "Slides out to the left. The standard push."),
                    listOf("slideHorizontalReverseTransition()", "Slides in from the left.", "Slides out to the right. The natural pop that mirrors slideHorizontalTransition."),
                    listOf("slideVerticalTransition()", "Slides in from the bottom.", "Slides out to the top."),
                    listOf("slideOverTransition()", "Slides in from the right and settles on top.", "Stays still underneath until the new one covers it. The classic drill-down."),
                    listOf("fadeTransition()", "Fades in, in place.", "Fades out, in place. Right for peers, such as tabs."),
                    listOf("fadeAndSlideHorizontalTransition()", "Fades and slides in from the right.", "Fades and slides out to the left."),
                )
            )
        ),
        DocPageSection(
            title = "Timing",
            paragraphs = listOf("Every helper takes animationSpec: AnimationSpecSchema. The default is a Tween, and a Spring is the alternative for a more physical feel."),
            table = table(
                "Spec" to 150, "Parameters and defaults" to 330, "Character" to 220,
                rows = listOf(
                    listOf("AnimationSpecSchema.Tween(...)", "durationMillis = 300\ndelayMillis = 0\neasing = FAST_OUT_SLOW_IN", "A fixed duration with a curve. Predictable: use it for most transitions."),
                    listOf("AnimationSpecSchema.Spring(...)", "dampingRatio = 1f\nstiffness = 1500f", "No fixed duration: it settles by physics. A lower damping ratio overshoots and bounces."),
                )
            )
        ),
        DocPageSection(
            title = "Transitions in a graph",
            variants = listOf(
                variant(
                    "Six pairs, live",
                    "Each card is its own NestedNavigationGraph with two screens, A and B, and a transition pair set on the graph. Tap Next to push and Back to pop, and watch what each screen does. The pop is paired on purpose: the title of each card names the push first and the pop second.",
                    """
                    NestedNavigationGraph(
                        navigatorId = "demo",
                        startEntryId = "a",
                        defaultTransition = slideOverTransition(),
                        defaultPopTransition = slideOutToRightTransition(),
                        entries = {
                            entry(screenId = "a", initialEvents = {}, initialTiles = { ScreenA() })
                            entry(screenId = "b", initialEvents = {}, initialTiles = { ScreenB() })
                        }
                    )

                    Button(
                        text = "Next",
                        events = {
                            Navigate(trigger = EventTriggers.onClick(), navigatorId = "demo", destination = "b")
                        }
                    )
                    Button(
                        text = "Back",
                        events = {
                            NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "demo")
                        }
                    )
                    """
                ) { TransitionLab() },
                variant(
                    "A push and its mirrored pop",
                    "The graph slides new screens over the old one and goes back with a cross-fade on a spring. One entry overrides both with a vertical slide, which suits a screen that behaves like a sheet.",
                    """
                    Graph(
                        startEntryId = "home",
                        defaultTransition = slideOverTransition(),
                        defaultPopTransition = fadeTransition(animationSpec = AnimationSpecSchema.Spring()),
                        entries = {
                            entry(
                                id = "filters",
                                transition = slideVerticalTransition(),
                                popTransition = slideVerticalTransition()
                            )
                        }
                    )
                    """
                ),
                variant(
                    "A slower, softer fade",
                    "The same helper with a custom tween: 500 ms and a 100 ms delay, for a screen that should arrive after the previous one has gone.",
                    """
                    fadeTransition(
                        animationSpec = AnimationSpecSchema.Tween(durationMillis = 500, delayMillis = 100)
                    )
                    """
                ),
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Make the pop the mirror of the push: slide in from the right, slide back out to the right. Going back should feel like undoing.",
                ShowroomCalloutKind.INFO to "How the transition of a navigation is chosen when the graph, the entry and the navigation all have one is described in Mechanisms, under navigation."
            )
        ),
    ),
    related = listOf(ShowroomRelation("Navigate", ShowroomKind.EVENT, "Goes to a screen with the transition the graph or the entry sets."))
)

val colorsPage = stylePage(
    id = "style_colors",
    group = STYLE_THEME_GROUP,
    icon = STYLE_THEME_ICON,
    title = "Colors and theme roles",
    summary = "Every color is a schema: a theme role that follows light, dark and the app's palette, or a fixed hex or RGBA value.",
    sections = listOf(
        section(
            "What it is",
            "Anywhere a color is needed, the DSL takes a ColorSchema built by color(...). There are three kinds. A theme role, color(themeColorPrimary()), is resolved against the app's Material 3 color scheme when the tile is drawn, so it follows light and dark mode, a SetTheme at runtime and the host app's own palette. A hex color, color(hex = \"#FF5722\"), and an RGBA color are fixed: the same in every theme.",
            "Prefer roles. A screen made only of roles looks native in every app that embeds it, and changes with the theme for free. A fixed color is for what must not change: a brand mark, a photo overlay, a chart series that has to stay recognizable.",
            "Material 3 names a role for its job, and roles come in pairs: a container and the on color that is legible over it. Use the pair: onPrimaryContainer over primaryContainer is contrast-checked by the theme, and primary over primaryContainer is not."
        ),
        DocPageSection(
            title = "Ways to build a color",
            table = table(
                "DSL" to 270, "Parameters" to 200, "Result" to 230,
                rows = listOf(
                    listOf("color(themeColorPrimary())", "role: one of the themeColor tokens", "The role of the active scheme, light or dark."),
                    listOf("color(themeColorOnSurface(), alpha = 0.38f)", "alpha: Float, 0 to 1. Outside it is clamped", "The role faded. 0.38 is the look of disabled content; 0.12 of a hover or a divider."),
                    listOf("color(hex = \"#FF5722\")", "\"#RRGGBB\" or \"#AARRGGBB\"", "A fixed color, the same in every theme."),
                    listOf("color(r, g, b, alpha)", "each Float, 0 to 1; alpha defaults to 1", "A fixed color from components."),
                )
            )
        ),
        DocPageSection(
            title = "The roles",
            paragraphs = listOf("The roles of the Material 3 scheme, grouped by what they are for. Each is a function: themeColorPrimary(), themeColorOnPrimary() and so on."),
            table = table(
                "Group" to 190, "Roles" to 300, "Use them for" to 210,
                rows = listOf(
                    listOf("Primary", "primary, onPrimary, primaryContainer, onPrimaryContainer", "The main action and the brand: filled buttons, selected states, key icons."),
                    listOf("Secondary", "secondary, onSecondary, secondaryContainer, onSecondaryContainer", "Less prominent actions and tonal fills: filters, chips, tonal buttons."),
                    listOf("Tertiary", "tertiary, onTertiary, tertiaryContainer, onTertiaryContainer", "A contrasting accent that balances primary and secondary."),
                    listOf("Error", "error, onError, errorContainer, onErrorContainer", "Failures and destructive actions. Do not use it for anything else."),
                    listOf("Surfaces", "background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant", "Screens, cards, sheets and the text on them. onSurfaceVariant is the quieter text."),
                    listOf("Surface ladder", "surfaceContainerLowest, Low, (none), High, Highest, surfaceDim, surfaceBright", "Layered containers: the higher the container, the more it stands out from the surface."),
                    listOf("Outline", "outline, outlineVariant", "outline for borders that must be seen, such as a field; outlineVariant for dividers."),
                    listOf("Inverse", "inverseSurface, inverseOnSurface, inversePrimary", "Elements that contrast with the rest, such as snackbars."),
                    listOf("Utility", "scrim, surfaceTint", "scrim dims what is behind a modal; surfaceTint tints elevated surfaces."),
                    listOf("Fixed", "primaryFixed, primaryFixedDim, onPrimaryFixed, onPrimaryFixedVariant and the same for secondary and tertiary", "Surfaces that keep one value in light and dark."),
                )
            )
        ),
        DocPageSection(
            title = "Colors on real tiles",
            variants = listOf(
                variant(
                    "Container and on-container pairs",
                    "Each pair is a container with the color that is legible over it. The text is always the 'on' role of the container behind it.",
                    """
                    background(color(themeColorPrimaryContainer()))
                    SimpleText(text = "primaryContainer", color = color(themeColorOnPrimaryContainer()))
                    """
                ) {
                    DemoLine {
                        DemoBlock("primary", container = themeColorPrimaryContainer(), content = themeColorOnPrimaryContainer(), style = { size(width = weightHorizontally(1f), height = fixedVertically(64)) })
                        DemoBlock("secondary", container = themeColorSecondaryContainer(), content = themeColorOnSecondaryContainer(), style = { size(width = weightHorizontally(1f), height = fixedVertically(64)) })
                        DemoBlock("tertiary", container = themeColorTertiaryContainer(), content = themeColorOnTertiaryContainer(), style = { size(width = weightHorizontally(1f), height = fixedVertically(64)) })
                    }
                },
                variant(
                    "The surface ladder",
                    "Five containers from the lowest to the highest. Put a card one step above the surface it sits on, and a nested element one step above the card.",
                    """
                    background(color(themeColorSurfaceContainerLowest()))
                    background(color(themeColorSurfaceContainerLow()))
                    background(color(themeColorSurfaceContainer()))
                    background(color(themeColorSurfaceContainerHigh()))
                    background(color(themeColorSurfaceContainerHighest()))
                    """
                ) {
                    DemoLine {
                        listOf(
                            "lowest" to themeColorSurfaceContainerLowest(), "low" to themeColorSurfaceContainerLow(), "container" to themeColorSurfaceContainer(),
                            "high" to themeColorSurfaceContainerHigh(), "highest" to themeColorSurfaceContainerHighest(),
                        ).forEach { (label, role) ->
                            DemoBlock(label, container = role, content = themeColorOnSurface(), style = { size(width = weightHorizontally(1f), height = fixedVertically(64)) })
                        }
                    }
                },
                variant(
                    "Alpha on a role",
                    "The same role at four opacities: the whole scale of states, from the pressed tint to a disabled label, comes from one role.",
                    """
                    color(themeColorPrimary(), alpha = 0.08f)
                    color(themeColorPrimary(), alpha = 0.12f)
                    color(themeColorPrimary(), alpha = 0.38f)
                    color(themeColorPrimary())
                    """
                ) {
                    DemoLine {
                        listOf(0.08f, 0.12f, 0.38f, 1f).forEach { a ->
                            DemoBlock("$a", container = themeColorSurface(), content = themeColorOnSurface(), style = { size(width = weightHorizontally(1f), height = fixedVertically(64)); background(color(themeColorPrimary(), alpha = a)) })
                        }
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Fixed colors do not adapt: a hex that reads well on a light surface can disappear on a dark one. If you must use one, pick it for both modes or keep it on a surface you control.",
                ShowroomCalloutKind.TIP to "Choose a role by what the element is, not by how it looks. If you want a fill that stands out from the surface, the ladder has a step for it; reaching for a hex means the role system is missing something worth asking for.",
                ShowroomCalloutKind.INFO to "SetTheme replaces the scheme the roles resolve against, so every tile that uses roles changes together. See Changing the theme at runtime."
            )
        ),
    )
)

val typographyPage = stylePage(
    id = "style_typography",
    group = STYLE_THEME_GROUP,
    icon = STYLE_THEME_ICON,
    title = "Typography and text style",
    summary = "Fifteen type roles chosen by purpose, plus the overrides a text tile accepts when a role is not enough.",
    sections = listOf(
        section(
            "What it is",
            "typography is a parameter of the text tiles that picks a role of the app's Material 3 type scale: size, weight, line height and tracking as one set. The roles are resolved against the theme when the tile is drawn, so text follows the host app's fonts and changes with it.",
            "The scale has fifteen roles in five families. Display is for short, important text such as numbers on a hero. Headline is for screen and section titles. Title is for card and list titles. Body is for reading. Label is for buttons, tabs and captions. Each family has a large, medium and small size.",
            "After the role, a text tile accepts overrides: fontSize, fontWeight, fontStyle, fontFamily, letterSpacing, lineHeight, textDecoration, textAlign, color, and the line controls maxLines, minLines, overflow and softWrap. An override wins over the role for that field only."
        ),
        DocPageSection(
            title = "The type scale",
            table = table(
                "Family" to 130, "Roles" to 330, "Use them for" to 240,
                rows = listOf(
                    listOf("Display", "typographyDisplayLarge(), DisplayMedium(), DisplaySmall()", "Hero numbers and short, expressive text. Never a paragraph."),
                    listOf("Headline", "typographyHeadlineLarge(), HeadlineMedium(), HeadlineSmall()", "Screen titles and section headers."),
                    listOf("Title", "typographyTitleLarge(), TitleMedium(), TitleSmall()", "Card, dialog and list-item titles."),
                    listOf("Body", "typographyBodyLarge(), BodyMedium(), BodySmall()", "Reading text. BodyLarge is the default for paragraphs."),
                    listOf("Label", "typographyLabelLarge(), LabelMedium(), LabelSmall()", "Buttons, tabs, chips and captions."),
                )
            )
        ),
        DocPageSection(
            title = "Text overrides",
            table = table(
                "Parameter" to 170, "Values" to 270, "What it does" to 260,
                rows = listOf(
                    listOf("typography", "one of the fifteen roles", "The base style the other parameters override."),
                    listOf("color", "color(...)", "The text color. Default is the ambient content color."),
                    listOf("fontSize, lineHeight, letterSpacing", "sp", "Replaces that metric of the role. Prefer another role to shrinking a size."),
                    listOf("fontWeight, fontStyle, fontFamily", "helpers such as boldFontWeight()", "Weight, italic and family."),
                    listOf("textAlign", "startTextAlign(), Center(), End() and the others", "Horizontal alignment inside the tile's width. It only matters when the tile is wider than the text."),
                    listOf("maxLines, minLines", "Int", "Cap the number of lines, or reserve at least that many."),
                    listOf("overflow", "ellipsisTextOverflow(), clipTextOverflow(), visibleTextOverflow()", "What happens to text that does not fit the lines."),
                    listOf("softWrap", "Boolean = true", "False keeps the text on one line, however long."),
                    listOf("textDecoration", "underlineTextDecoration(), lineThroughTextDecoration(), noneTextDecoration()", "Decoration lines."),
                    listOf("autoSize", "stepBasedAutoSize(...)", "Scales the font to fit the available space."),
                )
            )
        ),
        DocPageSection(
            title = "Text on real tiles",
            variants = listOf(
                variant(
                    "The fifteen roles",
                    "Every role with its name, in the order of the scale. Notice that medium and small roles are close: the families carry the hierarchy more than the sizes do.",
                    """
                    SimpleText(text = "Display large", typography = typographyDisplayLarge())
                    SimpleText(text = "Headline medium", typography = typographyHeadlineMedium())
                    SimpleText(text = "Title small", typography = typographyTitleSmall())
                    SimpleText(text = "Body large", typography = typographyBodyLarge())
                    SimpleText(text = "Label medium", typography = typographyLabelMedium())
                    """
                ) {
                    DemoStack {
                        listOf(
                            "Display large" to typographyDisplayLarge(), "Display medium" to typographyDisplayMedium(), "Display small" to typographyDisplaySmall(),
                            "Headline large" to typographyHeadlineLarge(), "Headline medium" to typographyHeadlineMedium(), "Headline small" to typographyHeadlineSmall(),
                            "Title large" to typographyTitleLarge(), "Title medium" to typographyTitleMedium(), "Title small" to typographyTitleSmall(),
                            "Body large" to typographyBodyLarge(), "Body medium" to typographyBodyMedium(), "Body small" to typographyBodySmall(),
                            "Label large" to typographyLabelLarge(), "Label medium" to typographyLabelMedium(), "Label small" to typographyLabelSmall(),
                        ).forEach { (label, role) ->
                            SimpleText(text = label, typography = role, style = { size(width = fillHorizontally(), height = wrapVertically()) })
                        }
                    }
                },
                variant(
                    "Overrides: weight, color and alignment",
                    "The same role with one field changed at a time. The text is as wide as its tile, so textAlign has room to act.",
                    """
                    SimpleText(text = "Bold", typography = typographyTitleMedium(), fontWeight = boldFontWeight())
                    SimpleText(text = "Tinted", typography = typographyTitleMedium(), color = color(themeColorPrimary()))
                    SimpleText(text = "Centered", textAlign = centerTextAlign(), style = { size(width = fillHorizontally()) })
                    SimpleText(text = "End aligned", textAlign = endTextAlign(), style = { size(width = fillHorizontally()) })
                    """
                ) {
                    DemoStack {
                        SimpleText(text = "Bold", typography = typographyTitleMedium(), fontWeight = boldFontWeight())
                        SimpleText(text = "Tinted", typography = typographyTitleMedium(), color = color(themeColorPrimary()))
                        SimpleText(text = "Centered", typography = typographyTitleMedium(), textAlign = centerTextAlign(), style = { size(width = fillHorizontally(), height = wrapVertically()) })
                        SimpleText(text = "End aligned", typography = typographyTitleMedium(), textAlign = endTextAlign(), style = { size(width = fillHorizontally(), height = wrapVertically()) })
                        SimpleText(text = "Start aligned", typography = typographyTitleMedium(), textAlign = startTextAlign(), style = { size(width = fillHorizontally(), height = wrapVertically()) })
                    }
                },
                variant(
                    "Long text: maxLines and ellipsis",
                    "The same long sentence three times: unbounded, cut to two lines, and cut to one with an ellipsis. A title in a list should always have a max, so a long value cannot break the row.",
                    """
                    SimpleText(text = longText)
                    SimpleText(text = longText, maxLines = 2, overflow = ellipsisTextOverflow())
                    SimpleText(text = longText, maxLines = 1, overflow = ellipsisTextOverflow())
                    """
                ) {
                    DemoStack {
                        val longText = "A very long product name that goes on and on, with a second clause and a third one, to show how the lines behave"
                        SimpleText(text = longText, typography = typographyBodyLarge(), style = { size(width = fillHorizontally(), height = wrapVertically()) })
                        SimpleText(text = longText, typography = typographyBodyLarge(), maxLines = 2, overflow = ellipsisTextOverflow(), style = { size(width = fillHorizontally(), height = wrapVertically()) })
                        SimpleText(text = longText, typography = typographyBodyLarge(), maxLines = 1, overflow = ellipsisTextOverflow(), style = { size(width = fillHorizontally(), height = wrapVertically()) })
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Choose a role by purpose, not by size. If a heading looks too big, the fix is another role, not a smaller fontSize: the role carries the line height and tracking that go with its size.",
                ShowroomCalloutKind.WARNING to "Do not hard-code a font size for body text. Users who raise the system font size expect text to follow, and a fixed size ignores it.",
                ShowroomCalloutKind.INFO to "RichText mixes styles inside one paragraph. SimpleText is one style per tile."
            )
        ),
    ),
    related = listOf(
        ShowroomRelation("SimpleText", ShowroomKind.TILE, "The tile these parameters belong to."),
        ShowroomRelation("RichText", ShowroomKind.TILE, "Several styles in one paragraph.")
    )
)

val componentAppearancePage = stylePage(
    id = "style_component_appearance",
    group = STYLE_THEME_GROUP,
    icon = STYLE_THEME_ICON,
    title = "Component colors and elevation",
    summary = "The colors and elevation parameters of Material tiles, built by helpers that mirror the Compose types one to one.",
    sections = listOf(
        section(
            "What it is",
            "Material tiles take a colors and an elevation parameter. The schemas behind them mirror Compose's types: ButtonColors for the five buttons, CardColors for cards, SwitchColors for switches, and so on. Every color is a color(...), so roles, hex and roles with alpha all work, and every elevation is an elevation(...), in dp or as a Material level.",
            "Every parameter of every helper is optional. A parameter left out keeps the Compose default of that component and variant, so you override only what you mean to. That is also why a helper with no arguments is valid and does nothing.",
            "These are different from the style block. style = { } is the box around the tile. The colors of a component are what the component draws inside its own shape, with its states: enabled, disabled, pressed, focused. A component's own border is a borderStroke, drawn along its shape; the style border wraps the box."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "Helper" to 210, "Parameters" to 300, "Used by" to 190,
                rows = listOf(
                    listOf("buttonColors(...)", "containerColor, contentColor, disabledContainerColor, disabledContentColor", "All five Button types."),
                    listOf("iconButtonColors(...)", "the same four", "IconButton and its variants."),
                    listOf("cardColors(...)", "containerColor, contentColor, disabledContainerColor, disabledContentColor", "Card."),
                    listOf("chipColors(...), filterChipColors(...), inputChipColors(...)", "container, label and icon colors with their disabled counterparts", "Assist, suggestion, filter and input chips."),
                    listOf("switchColors(...)", "checked and unchecked thumb, track, border and icon colors, each with a disabled one", "Switch."),
                    listOf("checkboxColors(...), radioButtonColors(...)", "box, border and mark colors by state", "Checkbox, RadioButton."),
                    listOf("textFieldColors(...)", "text, container, cursor, indicator, icons, label, placeholder, supporting text, prefix and suffix, each by state: focused, unfocused, disabled, error", "The text fields."),
                    listOf("topAppBarColors(...), navigationBarItemColors(...), listItemColors(...), sliderColors(...) and others", "per component", "The matching component. Each tile's page shows its own."),
                    listOf("buttonElevation(...)", "defaultElevation, pressedElevation, focusedElevation, hoveredElevation, disabledElevation", "Buttons."),
                    listOf("cardElevation(...)", "the same, plus draggedElevation", "Card."),
                    listOf("borderStroke(color, thickness)", "color: ColorSchema, thickness: Int in dp", "The border parameter of components. It has no radius: its corners are the component's shape."),
                    listOf("paddingValues(...)", "top, end, bottom, start | horizontal, vertical | all", "A component's own content padding. Not the padding of the style block."),
                )
            )
        ),
        DocPageSection(
            title = "Component colors on real tiles",
            variants = listOf(
                variant(
                    "Button colors, enabled and disabled",
                    "The first button overrides the container and the content. The second keeps the defaults. The third shows why to decide the disabled colors on purpose: it is disabled and drawn with the colors given for that state.",
                    """
                    Button(
                        text = "Tertiary",
                        colors = buttonColors(
                            containerColor = color(themeColorTertiaryContainer()),
                            contentColor = color(themeColorOnTertiaryContainer())
                        )
                    )
                    Button(text = "Default")
                    Button(
                        text = "Disabled",
                        enabled = false,
                        colors = buttonColors(
                            disabledContainerColor = color(themeColorError(), alpha = 0.12f),
                            disabledContentColor = color(themeColorError(), alpha = 0.38f)
                        )
                    )
                    """
                ) {
                    DemoLine {
                        Button(text = "Tertiary", colors = buttonColors(containerColor = color(themeColorTertiaryContainer()), contentColor = color(themeColorOnTertiaryContainer())))
                        Button(text = "Default")
                        Button(text = "Disabled", enabled = false, colors = buttonColors(disabledContainerColor = color(themeColorError(), alpha = 0.12f), disabledContentColor = color(themeColorError(), alpha = 0.38f)))
                    }
                },
                variant(
                    "Card colors, elevation and border",
                    "A card with its own container color and a level 2 elevation, and an outlined one with a borderStroke. The border follows the card's shape, which is why it has no radius.",
                    """
                    Card(
                        colors = cardColors(containerColor = color(themeColorSecondaryContainer())),
                        elevation = cardElevation(defaultElevation = elevation(elevationLevel2()))
                    ) { }
                    Card(
                        colors = cardColors(containerColor = color(themeColorSurface())),
                        border = borderStroke(color = color(themeColorPrimary()), thickness = 2)
                    ) { }
                    """
                ) {
                    DemoLine {
                        Card(
                            style = { size(width = weightHorizontally(1f), height = fixedVertically(72)); margin(horizontal = 4, vertical = 8) },
                            colors = cardColors(containerColor = color(themeColorSecondaryContainer())),
                            elevation = cardElevation(defaultElevation = elevation(elevationLevel2()))
                        ) {
                            DemoBlock("elevated", container = themeColorSecondaryContainer(), content = themeColorOnSecondaryContainer(), style = { size(width = fillHorizontally(), height = fillVertically()) })
                        }
                        Card(
                            style = { size(width = weightHorizontally(1f), height = fixedVertically(72)); margin(horizontal = 4, vertical = 8) },
                            colors = cardColors(containerColor = color(themeColorSurface())),
                            border = borderStroke(color = color(themeColorPrimary()), thickness = 2)
                        ) {
                            DemoBlock("outlined", container = themeColorSurface(), content = themeColorOnSurface(), style = { size(width = fillHorizontally(), height = fillVertically()) })
                        }
                    }
                },
                variant(
                    "Switch colors by state",
                    "Checked and unchecked have their own thumb and track. Here the checked switch is tertiary and the unchecked one keeps its defaults. Tap them: the state changes, the colors follow.",
                    """
                    Switch(
                        checked = true,
                        colors = switchColors(
                            checkedTrackColor = color(themeColorTertiary()),
                            checkedThumbColor = color(themeColorOnPrimary())
                        )
                    )
                    Switch(checked = false)
                    """
                ) {
                    DemoLine {
                        Switch(checked = true, colors = switchColors(checkedTrackColor = color(themeColorTertiary()), checkedThumbColor = color(themeColorOnPrimary())))
                        Switch(checked = false)
                        DemoNote("The first uses switchColors; the second the defaults.")
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.INFO to "A tile accepts these helpers once it exposes the parameter. Each tile's page in the Tiles catalog lists the ones it takes and shows them working.",
                ShowroomCalloutKind.TIP to "Every role has a disabled counterpart, such as disabledContentColor. When you restyle the enabled state, decide the disabled one too, or the disabled control keeps the default look next to your colors.",
                ShowroomCalloutKind.WARNING to "Overriding colors with fixed values breaks the pairs the theme guarantees. Use roles and their on colors, and the contrast stays right in dark mode."
            )
        ),
    ),
    related = listOf(
        ShowroomRelation("Button", ShowroomKind.TILE, "Takes colors, elevation and shape."),
        ShowroomRelation("Card", ShowroomKind.TILE, "Takes colors, elevation and border."),
        ShowroomRelation("Switch", ShowroomKind.TILE, "Takes colors by state.")
    )
)

val dynamicThemePage = stylePage(
    id = "style_dynamic_theme",
    group = STYLE_THEME_GROUP,
    icon = STYLE_THEME_ICON,
    title = "Changing the theme at runtime",
    summary = "SetTheme swaps the color scheme of the whole app, SetColorMode picks light or dark, and ResetTheme goes back.",
    sections = listOf(
        section(
            "What it is",
            "Three events change how every tile that uses theme roles looks, at once and on every screen, not only the current one. SetTheme installs a complete pair of Material schemes, one light and one dark. SetColorMode decides which of the installed ones is active, or follows the system. ResetTheme drops what SetTheme installed and returns to the scheme the app was built with.",
            "Use them for a skin per brand or tenant that the backend decides, a seasonal palette, or letting a person choose between light and dark inside the app. Because tiles use roles, nothing else in the screen needs to know."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "Event" to 200, "Parameters" to 290, "What it does" to 210,
                rows = listOf(
                    listOf("SetTheme(colorsScheme)", "colorsScheme = colorsScheme(lightColorScheme, darkColorScheme)", "Installs both schemes. The app keeps following the system's light and dark setting."),
                    listOf("colorScheme(...)", "every role as a hex string: primary through surfaceContainerHighest and the fixed families", "One full scheme. Every parameter is required, so a partial scheme does not compile."),
                    listOf("SetColorMode(colorMode)", "colorModeLight(), colorModeDark(), colorModeSystemDefault()", "Chooses the active scheme without changing the roles."),
                    listOf("ResetTheme()", "none", "Removes the installed schemes. The color mode is separate and is not changed."),
                )
            )
        ),
        DocPageSection(
            title = "Theme events on real tiles",
            variants = listOf(
                variant(
                    "Apply a skin, then reset",
                    "The first button installs an ocean-tone scheme, and every role on this page changes with it: this screen included. The second returns to the app's own scheme. Tap them in both orders and twice in a row: neither is a toggle, so nothing breaks.",
                    """
                    SetTheme(
                        trigger = EventTriggers.onClick(),
                        colorsScheme = colorsScheme(
                            lightColorScheme = oceanLight,
                            darkColorScheme = oceanDark
                        )
                    )
                    ResetTheme(trigger = EventTriggers.onClick())
                    """
                ) {
                    DemoLine {
                        Button(text = "Apply ocean", events = { SetTheme(trigger = EventTriggers.onClick(), colorsScheme = oceanTheme) })
                        Button(text = "Reset", buttonType = outlinedButton(), events = { ResetTheme(trigger = EventTriggers.onClick()) })
                    }
                },
                variant(
                    "Light, dark or system",
                    "SetColorMode changes only which scheme is active. Combine it with a skin: the ocean scheme has both halves, so the dark one is ocean too. The last button follows the device again.",
                    """
                    SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeLight())
                    SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeDark())
                    SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeSystemDefault())
                    """
                ) {
                    DemoLine {
                        Button(text = "Light", buttonType = filledTonalButton(), style = { size(width = weightHorizontally(1f), height = wrapVertically()) }, events = { SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeLight()) })
                        Button(text = "Dark", buttonType = filledTonalButton(), style = { size(width = weightHorizontally(1f), height = wrapVertically()) }, events = { SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeDark()) })
                        Button(text = "System", buttonType = filledTonalButton(), style = { size(width = weightHorizontally(1f), height = wrapVertically()) }, events = { SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeSystemDefault()) })
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "colorScheme asks for every role, with no defaults. Start from a complete scheme, such as the one in the SetTheme page, and change the colors you mean to.",
                ShowroomCalloutKind.INFO to "The change is global and lasts until a ResetTheme or the app restarts. Reset it when a screen that applied a skin is left, if the skin should not follow the person around.",
                ShowroomCalloutKind.TIP to "Leave these demos in the state you like: the Reset button above, and the System button, put the showroom back."
            )
        ),
    ),
    related = listOf(
        ShowroomRelation("SetTheme", ShowroomKind.EVENT, "The full scheme and a live example."),
        ShowroomRelation("SetColorMode", ShowroomKind.EVENT, "Light, dark or system."),
        ShowroomRelation("ResetTheme", ShowroomKind.EVENT, "Drops the installed scheme.")
    )
)

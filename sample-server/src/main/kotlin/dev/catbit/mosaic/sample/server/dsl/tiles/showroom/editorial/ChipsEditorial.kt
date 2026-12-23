package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.chips.AssistChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.FilterChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.InputChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.SuggestionChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.elevatedAssistChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.elevatedFilterChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.elevatedSuggestionChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge

internal fun chipsEditorial() = mapOf(
    "AssistChip" to assistChipEditorial(),
    "FilterChip" to filterChipEditorial(),
    "InputChip" to inputChipEditorial(),
    "SuggestionChip" to suggestionChipEditorial(),
)

private const val ASSIST_TRY_DEFAULT = "Tap a chip"

private fun assistChipEditorial() = ShowroomEditorial(
    summary = "A small, contextual shortcut that suggests one action the user is likely to want right now.",
    overview = "An assist chip is a compact button that appears next to the thing it relates to: Navigate beside an address, Add to " +
        "calendar beside a date, Call beside a phone number. It is stateless and fires one trigger, OnClick, so it is the lightest way to " +
        "turn something on the screen into an action without adding a full button. `variant` picks a flat outlined chip or an elevated one " +
        "that lifts off busy backgrounds, and `shape`, `colors`, `elevation`, `border`, `horizontalArrangement` and `contentPadding` " +
        "override the matching Compose parameters.\n\n" +
        "Both icons are decoration: a tap on the leading icon, the trailing icon or the label is the same click. What the chip needs from " +
        "the server is a way to be taken away. Because the action is a suggestion, the screen should be able to dismiss it, and to bring " +
        "it back, without leaving a stale chip behind.",
    use = listOf(
        "A single, contextual action next to content, such as Navigate, Call or Add to calendar.",
        "Suggested next steps that should be quicker to reach than a full button.",
        "A row of related shortcuts that wraps in a FlowRow.",
        "An action that should disable itself for a moment while it runs, using `enabled`.",
    ),
    avoid = listOf(
        "The chip must remember a selected state: FilterChip or InputChip.",
        "The suggestion is generated from user input and fills a field: SuggestionChip names that intent.",
        "It is the main action of the screen: a Button or a FloatingActionButton carries more weight.",
        "A trailing icon should act on its own, for example to dismiss the chip: it fires the same click as the rest of the chip.",
    ),
    mainDemo = {
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            AssistChip(
                text = "Navigate",
                leadingIcon = icon("directions"),
                events = { setText(EventTriggers.onClick(), "assist_try_status", "Default chip: opening the map") }
            )
            AssistChip(
                text = "Add to calendar",
                leadingIcon = icon("event"),
                variant = elevatedAssistChip(),
                events = { setText(EventTriggers.onClick(), "assist_try_status", "Elevated chip: event added") }
            )
            AssistChip(
                text = "Disabled",
                leadingIcon = icon("block"),
                enabled = false,
                events = { setText(EventTriggers.onClick(), "assist_try_status", "This never runs") }
            )
        }
        SimpleText(id = "assist_try_status", text = ASSIST_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = { setText(EventTriggers.onClick(), "assist_try_status", ASSIST_TRY_DEFAULT) }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Address card with contextual actions you can dismiss",
            scenario = "A booking confirmation shows the venue address with three assist chips. Each chip writes what it would do, so the " +
                "screen shows the result of the action. A Dismiss suggestions button hides the whole chip row and writes a note, and the " +
                "note carries a Show again link-button that brings the row back, so dismissing is never a dead end and the row and the " +
                "note are never visible together.",
            code = """
                SimpleText(text = "Rua Augusta 100, Lisbon")
                FlowRow(id = "venue_chips", horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    AssistChip(
                        text = "Navigate",
                        leadingIcon = icon("directions"),
                        events = { UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("venue_status", inlineTileUpdateData("text" to "Opening maps")) }) }
                    )
                    AssistChip(text = "Call", leadingIcon = icon("call"))
                    AssistChip(text = "Add to calendar", leadingIcon = icon("event"))
                }
                SimpleText(id = "venue_status", text = "")
                Button(
                    text = "Dismiss suggestions",
                    buttonType = textButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("venue_chips", inlineTileUpdateData("visibility" to "GONE"))
                                update("venue_show", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                    }
                )
                Button(id = "venue_show", text = "Show suggestions again", visibility = gone(), events = { /* shows venue_chips, hides this button */ })
            """,
            demo = {
                SimpleText(text = "Rua Augusta 100, Lisbon", typography = typographyBodyLarge())
                FlowRow(
                    id = "assist_venue_chips",
                    horizontalArrangement = arrangeHorizontallySpacedBy(8),
                    verticalArrangement = arrangeVerticallySpacedBy(8)
                ) {
                    AssistChip(
                        text = "Navigate",
                        leadingIcon = icon("directions"),
                        events = { setText(EventTriggers.onClick(), "assist_venue_status", "Opening maps") }
                    )
                    AssistChip(
                        text = "Call",
                        leadingIcon = icon("call"),
                        events = { setText(EventTriggers.onClick(), "assist_venue_status", "Calling the venue") }
                    )
                    AssistChip(
                        text = "Add to calendar",
                        leadingIcon = icon("event"),
                        events = { setText(EventTriggers.onClick(), "assist_venue_status", "Event added to your calendar") }
                    )
                }
                SimpleText(id = "assist_venue_status", text = "", typography = typographyBodyLarge())
                Button(
                    id = "assist_venue_hide",
                    text = "Dismiss suggestions",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            hidden("assist_venue_chips"),
                            hidden("assist_venue_hide"),
                            FieldUpdate("assist_venue_status", "text", "Suggestions dismissed"),
                            shown("assist_venue_show")
                        )
                    }
                )
                Button(
                    id = "assist_venue_show",
                    text = "Show suggestions again",
                    buttonType = textButton(),
                    visibility = gone(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            shown("assist_venue_chips"),
                            shown("assist_venue_hide"),
                            FieldUpdate("assist_venue_status", "text", ""),
                            hidden("assist_venue_show")
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Share location chip that cannot be tapped twice",
            scenario = "Sharing a live location should start once. Pressing the chip disables it and writes Sharing for 3 seconds, and a " +
                "countdown stands in for the real share. When it ends the chip is enabled again and the line says it finished. While it " +
                "runs, taps do nothing, so the action is idempotent, and the chip returns to the exact state it started in.",
            code = """
                AssistChip(
                    id = "share_chip",
                    text = "Share location",
                    leadingIcon = icon("my_location"),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("share_chip", inlineTileUpdateData("enabled" to false))
                                update("share_status", inlineTileUpdateData("text" to "Sharing for 3 seconds"))
                            },
                            events = {
                                StartCountdownTimer(
                                    trigger = EventTriggers.onSuccess(),
                                    timerData = seconds(initial = 3, step = 1),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onTimeFinish(),
                                            updates = {
                                                update("share_chip", inlineTileUpdateData("enabled" to true))
                                                update("share_status", inlineTileUpdateData("text" to "Location shared"))
                                            }
                                        )
                                    }
                                )
                            }
                        )
                    }
                )
                SimpleText(id = "share_status", text = "Not sharing")
            """,
            demo = {
                AssistChip(
                    id = "assist_share_chip",
                    text = "Share location",
                    leadingIcon = icon("my_location"),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("assist_share_chip", "enabled", false),
                            FieldUpdate("assist_share_status", "text", "Sharing for 3 seconds"),
                            events = {
                                afterSeconds(EventTriggers.onSuccess(), 3) {
                                    patch(
                                        EventTriggers.onTimeFinish(),
                                        FieldUpdate("assist_share_chip", "enabled", true),
                                        FieldUpdate("assist_share_status", "text", "Location shared")
                                    )
                                }
                            }
                        )
                    }
                )
                SimpleText(id = "assist_share_status", text = "Not sharing", typography = typographyBodyLarge())
            }
        ),
    ),
    related = listOf(
        tileRelation("SuggestionChip", "A suggestion generated for the user"),
        tileRelation("FilterChip", "A chip that keeps a selected state"),
        tileRelation("Button", "A full action with emphasis levels"),
        tileRelation("FlowRow", "Wrap a row of chips onto several lines"),
        eventRelation("UpdateTiles", "Disable, hide and show chips by id"),
        eventRelation("StartCountdownTimer", "Re-enable a chip after a delay"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The chip is stateless and fires only OnClick. Both icons are purely decorative: tapping either one is the same click as tapping " +
                "the label."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "`enabled` is a real parameter, so a chip can be turned off while its action runs and turned on afterwards. Prefer that to " +
                "hiding it when the user should still see that the action exists."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`border` and `contentPadding` belong to the chip itself and are drawn along its `shape`. `style { border(...) }` and " +
                "`style { padding(...) }` act outside it, so use the chip parameters when the look is part of the chip."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "Without a `border` the default variant keeps its outline and the elevated one has none. Colors you set replace only the " +
                "matching color of the chosen variant."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Every event that hides a chip should be paired with one that shows it again, as the dismissed address card does."
        ),
    ),
)

private const val FILTER_TRY_DEFAULT = "No filter changed yet"

private fun filterChipEditorial() = ShowroomEditorial(
    summary = "A chip that toggles on and off, to narrow a list or a result set. The client flips it at once and the server hears about it.",
    overview = "A filter chip keeps a boolean, `selected`, and a tap flips it in the client before anything is sent, so the interface never " +
        "waits for a response. Then two triggers fire: OnCheck when it becomes selected or OnUncheck when it becomes unselected, and " +
        "OnCheckChanged after either, which makes the chip suitable both for reacting to each direction and for a single handler that " +
        "re-reads the whole filter set. A selected chip draws its own container color, and a check mark only when an event sets it as `leadingIcon`; `variant` and the colors, " +
        "shape, border and elevation parameters change that look.\n\n" +
        "Filters rarely live alone. The pattern that matters is the set: a row of chips, an indicator that says what is applied, and a " +
        "Clear filters button that puts every chip and the indicator back in one event. Because a server update of `selected` replaces " +
        "the client state, the same mechanism lets an event enforce a rule, such as turning one chip off when another is turned on.",
    use = listOf(
        "Narrowing a list or a result set with several independent criteria.",
        "Short, scannable labels such as categories, features or statuses.",
        "A set the user can clear with one button, by patching `selected`.",
        "A group where an event must keep a rule, such as only one sort order at a time.",
    ),
    avoid = listOf(
        "Exactly one option must always be chosen: SingleChoiceSegmentedButtonRow keeps that rule for you.",
        "The chip represents something the user typed or picked, such as a tag: InputChip.",
        "The chip only triggers an action: AssistChip has no selected state.",
        "There are dozens of filters: a dropdown or a search keeps the screen readable.",
    ),
    mainDemo = {
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            FilterChip(
                id = "filter_try_default",
                text = "Default",
                leadingIcon = icon("tune"),
                events = {
                    setText(EventTriggers.onCheck(), "filter_try_status", "Default chip: selected")
                    setText(EventTriggers.onUncheck(), "filter_try_status", "Default chip: cleared")
                }
            )
            FilterChip(
                id = "filter_try_elevated",
                text = "Elevated",
                variant = elevatedFilterChip(),
                events = {
                    setText(EventTriggers.onCheck(), "filter_try_status", "Elevated chip: selected")
                    setText(EventTriggers.onUncheck(), "filter_try_status", "Elevated chip: cleared")
                }
            )
            FilterChip(
                id = "filter_try_preset",
                text = "Starts selected",
                selected = true,
                events = {
                    setText(EventTriggers.onCheck(), "filter_try_status", "Preset chip: selected")
                    setText(EventTriggers.onUncheck(), "filter_try_status", "Preset chip: cleared")
                }
            )
        }
        SimpleText(id = "filter_try_status", text = FILTER_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("filter_try_default", "selected", false),
                    FieldUpdate("filter_try_elevated", "selected", false),
                    FieldUpdate("filter_try_preset", "selected", true),
                    FieldUpdate("filter_try_status", "text", FILTER_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Product filters with an applied line and a clear button",
            scenario = "A shop screen offers Free shipping, On sale and In stock. Each chip updates its own line, so the lines always say " +
                "exactly what is applied. Clear filters patches every chip back to unselected and rewrites every line in one event, so " +
                "the chips and the lines cannot disagree, however many chips were on and whatever order they were pressed in.",
            code = """
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    FilterChip(
                        id = "f_ship",
                        text = "Free shipping",
                        events = {
                            UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("f_ship_line", inlineTileUpdateData("text" to "Free shipping: on")) })
                            UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("f_ship_line", inlineTileUpdateData("text" to "Free shipping: off")) })
                        }
                    )
                    // On sale and In stock follow the same shape with their own ids
                }
                SimpleText(id = "f_ship_line", text = "Free shipping: off")
                Button(
                    text = "Clear filters",
                    buttonType = textButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("f_ship", inlineTileUpdateData("selected" to false))
                                update("f_ship_line", inlineTileUpdateData("text" to "Free shipping: off"))
                            }
                        )
                    }
                )
            """,
            demo = {
                val filters = listOf("f_ship" to "Free shipping", "f_sale" to "On sale", "f_stock" to "In stock")
                FlowRow(
                    horizontalArrangement = arrangeHorizontallySpacedBy(8),
                    verticalArrangement = arrangeVerticallySpacedBy(8)
                ) {
                    filters.forEach { (id, label) ->
                        FilterChip(
                            id = "filter_$id",
                            text = label,
                            events = {
                                setText(EventTriggers.onCheck(), "filter_${id}_line", "$label: on")
                                setText(EventTriggers.onUncheck(), "filter_${id}_line", "$label: off")
                            }
                        )
                    }
                }
                filters.forEach { (id, label) ->
                    SimpleText(id = "filter_${id}_line", text = "$label: off", typography = typographyBodyLarge())
                }
                Button(
                    text = "Clear filters",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            *filters.flatMap { (id, label) ->
                                listOf(
                                    FieldUpdate("filter_$id", "selected", false),
                                    FieldUpdate("filter_${id}_line", "text", "$label: off")
                                )
                            }.toTypedArray()
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Sort order that behaves like a single choice",
            scenario = "Three chips choose the sort order, and only one may apply. Selecting a chip clears the other two and writes the " +
                "order; clearing the selected chip falls back to the default order, so no combination leaves two orders active or " +
                "a stale line. This is the pattern for any rule that the chips themselves do not know: the server enforces it with " +
                "UpdateTiles from OnCheck and OnUncheck.",
            code = """
                FilterChip(
                    id = "sort_price",
                    text = "Price",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update("sort_rating", inlineTileUpdateData("selected" to false))
                                update("sort_new", inlineTileUpdateData("selected" to false))
                                update("sort_line", inlineTileUpdateData("text" to "Sorted by price"))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = { update("sort_line", inlineTileUpdateData("text" to "Default order")) }
                        )
                    }
                )
                // Rating and Newest repeat the pair, clearing the other two
                SimpleText(id = "sort_line", text = "Default order")
            """,
            demo = {
                val orders = listOf("price" to "Price", "rating" to "Rating", "new" to "Newest")
                FlowRow(
                    horizontalArrangement = arrangeHorizontallySpacedBy(8),
                    verticalArrangement = arrangeVerticallySpacedBy(8)
                ) {
                    orders.forEach { (id, label) ->
                        FilterChip(
                            id = "sort_$id",
                            text = label,
                            events = {
                                patch(
                                    EventTriggers.onCheck(),
                                    *orders.filter { it.first != id }
                                        .map { FieldUpdate("sort_${it.first}", "selected", false) }
                                        .toTypedArray(),
                                    FieldUpdate("sort_line", "text", "Sorted by ${label.lowercase()}")
                                )
                                setText(EventTriggers.onUncheck(), "sort_line", "Default order")
                            }
                        )
                    }
                }
                SimpleText(id = "sort_line", text = "Default order", typography = typographyBodyLarge())
            }
        ),
    ),
    related = listOf(
        tileRelation("InputChip", "A chip for something the user entered"),
        tileRelation("MultiChoiceSegmentedButtonRow", "A few filters joined in one control"),
        tileRelation("SingleChoiceSegmentedButtonRow", "Exactly one option"),
        tileRelation("Checkbox", "A filter inside a form"),
        eventRelation("UpdateTiles", "Set `selected` back from an event"),
        eventRelation("GetData", "Read the current `selected` value of a chip"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A tap flips `selected` locally first and then fires OnCheck or OnUncheck, followed by OnCheckChanged. The holder exposes the " +
                "current value by the tile's id, so GetData and EvaluateData can read it through the Tile data source."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "To clear a set of chips, patch `selected` to false on each one and rewrite whatever shows the applied filters in the same " +
                "UpdateTiles, so the chips and the summary change together."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Chips do not know about each other. A single-choice rule, a maximum count or an exclusion is the server's job, written as " +
                "events on OnCheck and OnUncheck, and it must also say what happens when the last chip is cleared."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`colors` replaces only the colors you set, in `filterChipColors(...)`, and the elevated variant draws no border unless you pass one."
        ),
    ),
)

private const val INPUT_TRY_DEFAULT = "Tap a chip to remove it"

private fun inputChipEditorial() = ShowroomEditorial(
    summary = "A chip for something the user chose or typed, such as a tag, a contact or a filter value, that can be marked or removed.",
    overview = "An input chip represents a piece of input. It looks like a filter chip and works the same way: it keeps `selected`, a tap " +
        "flips it in the client first, and OnCheck, OnUncheck and OnCheckChanged fire. What differs is the meaning, since each chip is " +
        "an item the user owns, and the extras that follow: an `avatar`, a tile drawn where the leading icon would be, and a trailing icon " +
        "for the usual remove cross. There is no `variant`; it always draws the flat chip.\n\n" +
        "The one trap is that trailing icon. It does not fire a separate dismiss trigger: a tap anywhere on the chip toggles it. So a " +
        "chip that is removed by tapping it is an event on the chip's own OnCheck that hides it, and putting it back is an event that " +
        "shows it again and clears `selected`, so that the next tap is a selection again.",
    use = listOf(
        "Tags, recipients, skills or any list of values the user has added.",
        "A chip that should disappear when tapped, which is how most tag lists work.",
        "An avatar or an icon is part of the item, such as a contact with a photo.",
        "A set that a Restore or Clear all button must be able to rebuild.",
    ),
    avoid = listOf(
        "The chip filters a list and never goes away: FilterChip.",
        "The chip only starts an action: AssistChip.",
        "The user types free text: TextField, and add the result as a chip afterwards.",
        "The trailing icon must act on its own: it cannot, so the tap on the chip is the only gesture.",
    ),
    mainDemo = {
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            listOf("kotlin" to "Kotlin", "compose" to "Compose", "ktor" to "Ktor").forEach { (id, label) ->
                InputChip(
                    id = "input_try_$id",
                    text = label,
                    trailingIcon = icon("close"),
                    events = {
                        patch(
                            EventTriggers.onCheck(),
                            hidden("input_try_$id"),
                            FieldUpdate("input_try_status", "text", "Removed $label")
                        )
                    }
                )
            }
        }
        SimpleText(id = "input_try_status", text = INPUT_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Restore tags",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    shown("input_try_kotlin"),
                    shown("input_try_compose"),
                    shown("input_try_ktor"),
                    FieldUpdate("input_try_kotlin", "selected", false),
                    FieldUpdate("input_try_compose", "selected", false),
                    FieldUpdate("input_try_ktor", "selected", false),
                    FieldUpdate("input_try_status", "text", INPUT_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Skills on a profile, removable and restorable",
            scenario = "A profile lists four skills as input chips. Tapping a skill removes it and says so, and the Restore button brings " +
                "back every removed chip with `selected` cleared, so the next tap on it is a removal again. Without clearing `selected` a " +
                "restored chip would start checked, and the first tap would fire OnUncheck instead and do nothing. Pressing Restore " +
                "when nothing was removed changes nothing, so it is safe to press at any time.",
            code = """
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    InputChip(
                        id = "skill_kotlin",
                        text = "Kotlin",
                        trailingIcon = icon("close"),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onCheck(),
                                updates = {
                                    update("skill_kotlin", inlineTileUpdateData("visibility" to "GONE"))
                                    update("skill_status", inlineTileUpdateData("text" to "Removed Kotlin"))
                                }
                            )
                        }
                    )
                    // the other skills follow the same shape with their own ids
                }
                SimpleText(id = "skill_status", text = "Tap a skill to remove it")
                Button(
                    text = "Restore skills",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("skill_kotlin", inlineTileUpdateData("visibility" to "VISIBLE", "selected" to false))
                                update("skill_status", inlineTileUpdateData("text" to "Tap a skill to remove it"))
                            }
                        )
                    }
                )
            """,
            demo = {
                val skills = listOf("kotlin" to "Kotlin", "swift" to "Swift", "sql" to "SQL", "figma" to "Figma")
                FlowRow(
                    horizontalArrangement = arrangeHorizontallySpacedBy(8),
                    verticalArrangement = arrangeVerticallySpacedBy(8)
                ) {
                    skills.forEach { (id, label) ->
                        InputChip(
                            id = "skill_$id",
                            text = label,
                            leadingIcon = icon("star"),
                            trailingIcon = icon("close"),
                            events = {
                                patch(
                                    EventTriggers.onCheck(),
                                    hidden("skill_$id"),
                                    FieldUpdate("skill_status", "text", "Removed $label")
                                )
                            }
                        )
                    }
                }
                SimpleText(id = "skill_status", text = "Tap a skill to remove it", typography = typographyBodyLarge())
                Button(
                    text = "Restore skills",
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            *skills.flatMap { (id, _) ->
                                listOf(shown("skill_$id"), FieldUpdate("skill_$id", "selected", false))
                            }.toTypedArray(),
                            FieldUpdate("skill_status", "text", "Tap a skill to remove it")
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Recipients with a marked state",
            scenario = "Chips can also mean marked, not removed. Here selecting a recipient writes who is marked and unselecting writes who is " +
                "not, and Unmark all patches the three chips and the line back together. The chips themselves show which recipients " +
                "are marked, because the selected look is the state, so the line is only a log of the last change.",
            code = """
                InputChip(
                    id = "rcpt_ana",
                    text = "Ana",
                    leadingIcon = icon("person"),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("rcpt_line", inlineTileUpdateData("text" to "Ana marked")) })
                        UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("rcpt_line", inlineTileUpdateData("text" to "Ana unmarked")) })
                    }
                )
                // Bruno and Carla repeat the pair
                SimpleText(id = "rcpt_line", text = "Nobody marked")
                Button(
                    text = "Unmark all",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("rcpt_ana", inlineTileUpdateData("selected" to false))
                                update("rcpt_line", inlineTileUpdateData("text" to "Nobody marked"))
                            }
                        )
                    }
                )
            """,
            demo = {
                val people = listOf("ana" to "Ana", "bruno" to "Bruno", "carla" to "Carla")
                FlowRow(
                    horizontalArrangement = arrangeHorizontallySpacedBy(8),
                    verticalArrangement = arrangeVerticallySpacedBy(8)
                ) {
                    people.forEach { (id, name) ->
                        InputChip(
                            id = "rcpt_$id",
                            text = name,
                            leadingIcon = icon("person"),
                            events = {
                                setText(EventTriggers.onCheck(), "rcpt_line", "$name marked")
                                setText(EventTriggers.onUncheck(), "rcpt_line", "$name unmarked")
                            }
                        )
                    }
                }
                SimpleText(id = "rcpt_line", text = "Nobody marked", typography = typographyBodyLarge())
                Button(
                    text = "Unmark all",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            *people.map { (id, _) -> FieldUpdate("rcpt_$id", "selected", false) }.toTypedArray(),
                            FieldUpdate("rcpt_line", "text", "Nobody marked")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("FilterChip", "The same toggle, for narrowing a list"),
        tileRelation("AssistChip", "A stateless shortcut"),
        tileRelation("TextField", "Where the value is typed before it becomes a chip"),
        tileRelation("Image", "A typical avatar for the chip"),
        eventRelation("UpdateTiles", "Hide, show and clear chips by id"),
        eventRelation("AddTiles", "Append a new chip when the user adds a value"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "`trailingIcon` fires no dismiss trigger of its own. A tap anywhere on the chip toggles it, so a remove cross is only a hint, and " +
                "removal is an event on OnCheck that you write."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A chip hidden by its own OnCheck keeps `selected = true`. Patch it to false together with the visibility when you restore it, " +
                "or its next tap fires OnUncheck instead."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`avatar` is a full tile drawn at the start of the chip in place of the leading icon, with its own events and style, and it " +
                "can be updated by id like any tile."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "There is no `variant`: the tile always draws the flat input chip. `colors` takes `inputChipColors(...)` and elevation takes " +
                "the same `selectableChipElevation(...)` as the filter chip."
        ),
    ),
)

private const val SUGGEST_TRY_DEFAULT = "Tap a suggestion"

private fun suggestionChipEditorial() = ShowroomEditorial(
    summary = "A suggestion that the server generated, such as a search phrase or a quick reply, that fills a field or runs when tapped.",
    overview = "A suggestion chip is stateless like an assist chip, and its meaning is different: it proposes content, usually text, that " +
        "the user can accept with one tap. Typical places are under a search field, above a keyboard or in a chat: Pizza near me, " +
        "Thanks, I will check. It fires OnClick, takes an optional decorative `icon`, and comes in a default and an elevated variant.\n\n" +
        "The behavior that matters is what the tap does to the rest of the screen. A suggestion usually writes into a TextField through " +
        "its `value`, and a field that can be filled has to be clearable and has to handle being empty, so the example below pairs the " +
        "chips with a Clear button and a line that falls back to a placeholder when there is nothing in the field.",
    use = listOf(
        "Suggested searches, queries or replies generated by the server.",
        "A shortcut that fills a text field with a phrase.",
        "A short list of options that change from one response to the next.",
        "Content the user can accept, edit or ignore, without any state kept on the chip.",
    ),
    avoid = listOf(
        "The chip must stay selected: FilterChip.",
        "The chip is an action tied to the content on screen: AssistChip.",
        "The values belong to the user and can be removed: InputChip.",
        "There are many suggestions: show the first few and offer a search for the rest.",
    ),
    mainDemo = {
        TextField(id = "suggest_try_field", label = "Search", style = { size(width = fillHorizontally(), height = wrapVertically()) })
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            listOf("Pizza near me", "Open now", "Vegan options").forEach { phrase ->
                SuggestionChip(
                    text = phrase,
                    icon = icon("search"),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("suggest_try_field", "value", phrase),
                            FieldUpdate("suggest_try_status", "text", "Searching for: $phrase")
                        )
                    }
                )
            }
        }
        SimpleText(id = "suggest_try_status", text = SUGGEST_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Clear",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("suggest_try_field", "value", ""),
                    FieldUpdate("suggest_try_status", "text", SUGGEST_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Search box whose suggestions fill the field and survive an empty query",
            scenario = "A search screen shows three suggested phrases. Tapping one writes it into the field and into the Searching line. " +
                "Typing in the field mirrors the text into the same line, and a blank field, or one with only spaces, returns the line " +
                "to its placeholder instead of leaving it empty, so the screen never shows Searching for nothing. Clear empties the field " +
                "and restores the placeholder. The field and the chips write to the same line, and the line is always consistent with " +
                "the last thing the user did.",
            code = """
                TextField(
                    id = "search_field",
                    label = "Search",
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onTextChanged(),
                            expression = incomingData().isNotBlank(),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onSuccess(),
                                    updates = { update("search_line", mappedIncomingTileUpdateData("text" to "Searching for: <||>")) }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onFailure(),
                                    updates = { update("search_line", inlineTileUpdateData("text" to "Type or tap a suggestion")) }
                                )
                            }
                        )
                    }
                )
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    SuggestionChip(
                        text = "Pizza near me",
                        icon = icon("search"),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("search_field", inlineTileUpdateData("value" to "Pizza near me"))
                                    update("search_line", inlineTileUpdateData("text" to "Searching for: Pizza near me"))
                                }
                            )
                        }
                    )
                    // the other suggestions repeat the chip with their own phrase
                }
                SimpleText(id = "search_line", text = "Type or tap a suggestion")
            """,
            demo = {
                TextField(
                    id = "suggest_field",
                    label = "Search",
                    style = { size(width = fillHorizontally(), height = wrapVertically()) },
                    events = {
                        mirrorText(EventTriggers.onTextChanged(), "suggest_line", "Searching for: <||>", "Type or tap a suggestion")
                    }
                )
                FlowRow(
                    horizontalArrangement = arrangeHorizontallySpacedBy(8),
                    verticalArrangement = arrangeVerticallySpacedBy(8)
                ) {
                    listOf("Pizza near me", "Open now", "Vegan options").forEach { phrase ->
                        SuggestionChip(
                            text = phrase,
                            icon = icon("search"),
                            events = {
                                patch(
                                    EventTriggers.onClick(),
                                    FieldUpdate("suggest_field", "value", phrase),
                                    FieldUpdate("suggest_line", "text", "Searching for: $phrase")
                                )
                            }
                        )
                    }
                }
                SimpleText(id = "suggest_line", text = "Type or tap a suggestion", typography = typographyBodyLarge())
                Button(
                    text = "Clear",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("suggest_field", "value", ""),
                            FieldUpdate("suggest_line", "text", "Type or tap a suggestion")
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Quick replies that are used once and can come back",
            scenario = "Three reply suggestions sit under a message. Choosing one writes the reply into the sent line and hides the whole " +
                "row, because a message is answered once. A Reply again button brings the row back and clears the sent line. The row and " +
                "the line change together in both directions, so the thread never shows a sent reply next to the suggestions for it.",
            code = """
                FlowRow(id = "replies", horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    SuggestionChip(
                        text = "On my way",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("reply_sent", inlineTileUpdateData("text" to "You: On my way"))
                                    update("replies", inlineTileUpdateData("visibility" to "GONE"))
                                    update("reply_again", inlineTileUpdateData("visibility" to "VISIBLE"))
                                }
                            )
                        }
                    )
                    // Running late and Call me repeat the chip with their own text
                }
                SimpleText(id = "reply_sent", text = "")
                Button(id = "reply_again", text = "Reply again", visibility = gone(), events = { /* shows replies, clears reply_sent */ })
            """,
            demo = {
                FlowRow(
                    id = "suggest_replies",
                    horizontalArrangement = arrangeHorizontallySpacedBy(8),
                    verticalArrangement = arrangeVerticallySpacedBy(8)
                ) {
                    listOf("On my way", "Running late", "Call me").forEach { reply ->
                        SuggestionChip(
                            text = reply,
                            variant = elevatedSuggestionChip(),
                            events = {
                                patch(
                                    EventTriggers.onClick(),
                                    FieldUpdate("suggest_sent", "text", "You: $reply"),
                                    hidden("suggest_replies"),
                                    shown("suggest_again")
                                )
                            }
                        )
                    }
                }
                SimpleText(id = "suggest_sent", text = "", typography = typographyBodyLarge())
                Button(
                    id = "suggest_again",
                    text = "Reply again",
                    buttonType = textButton(),
                    visibility = gone(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            shown("suggest_replies"),
                            FieldUpdate("suggest_sent", "text", ""),
                            hidden("suggest_again")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("AssistChip", "A shortcut to an action"),
        tileRelation("TextField", "The field a suggestion usually fills"),
        tileRelation("SearchBar", "A search field with its own suggestions"),
        tileRelation("FilterChip", "A chip that keeps a selected state"),
        eventRelation("UpdateTiles", "Write a suggestion into a field by its `value`"),
        eventRelation("EvaluateData", "Handle a blank field before using its text"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The chip is stateless and fires only OnClick. `icon` is decorative and sits at the start of the chip."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "To fill a field, patch its `value` with UpdateTiles, and write any dependent line in the same event, as the search example " +
                "does, so the screen never relies on a patched value also firing OnTextChanged."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Always handle the empty case when a line mirrors a field. Branch with EvaluateData and `isNotBlank()`, and write the placeholder " +
                "on the failure branch, so deleting the text never leaves an empty line."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`variant` is default or elevated, and `colors` takes `chipColors(...)`, the same schema as the assist chip."
        ),
    ),
)

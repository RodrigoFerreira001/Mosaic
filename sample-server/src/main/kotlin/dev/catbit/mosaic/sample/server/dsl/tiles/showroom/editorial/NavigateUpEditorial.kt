package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun navigateUpEditorial() = ShowroomEditorial(
    summary = "Goes back one step: pops the top entry of a navigator's back stack, and the screen under it comes back as it was.",
    overview = "NavigateUp is the opposite of Navigate. It names a navigator and removes that navigator's top entry, so the screen the user came from is on top again with its state intact, " +
        "which is what the system back button does for the graph.\n\n" +
        "It carries no data and never pops the last entry of a stack: a back stack with a single entry has nowhere to go back to, so the event fires onFailure and changes nothing. " +
        "The navigator is chosen by id and not by where the button sits, so a button inside one graph can step another graph back.",
    use = listOf(
        "A custom back or close button in a top bar or at the end of a form.",
        "A Cancel button on a step of a flow, which returns to the step before.",
        "A detail screen that closes itself once an action has finished, such as a save.",
        "A nested graph that needs its own Back, separate from the app's back stack.",
    ),
    avoid = listOf(
        "You must leave several screens at once: use Navigate with popUpTo, or NavigateClearingStack.",
        "You want to close a dialog or a sheet: use its Dismiss event, because overlays are not on the back stack.",
        "The result of the screen must travel back: NavigateUp carries no data, so write the result to a data holder first.",
        "The stack may hold a single entry and you need to leave anyway: NavigateUp refuses, so route the user with NavigateClearingStack.",
    ),
    mainDemo = {
        navigateUpLastEntryDemo()
    },
    replacesVariations = true,
    propertyGuide = navigateUpGuide(),
    useCases = listOf(cancelStepUseCase(), saveThenCloseUseCase(), guardedBackUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "The last entry of a stack is never popped. With a single entry onFailure fires and nothing changes, so a Back button on the first screen of a graph needs an onFailure branch or should be disabled there."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires when an entry was popped, with no data. onFailure fires when no navigator is registered under navigatorId or when its stack has a single entry. In both cases the error is logged."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "incomingData is not read. Whatever arrives from the event before is ignored, and nothing is forwarded to the events under onSuccess or onFailure."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "The state of the screen that comes back is kept, so a half-filled form on the previous step is still filled. A screen that is pushed again after a NavigateUp is a new entry and starts empty."
        ),
    ),
    related = listOf(
        eventRelation("Navigate", "Go forward, and drop screens with popUpTo"),
        eventRelation("NavigateClearingStack", "Replace the whole stack"),
        eventRelation("DismissDialog", "Close an overlay instead of a screen"),
        eventRelation("StartCountdownTimer", "Close after a delay"),
        tileRelation("NestedNavigationGraph", "A navigator inside a region of the screen"),
    ),
)

private fun navigateUpGuide() = listOf(
    navigatorIdUpGuide(),
    whatItPopsGuide(),
    triggersUpGuide(),
)

private val upOutcomes = listOf(
    ShowroomProperty("Two or more entries", "onSuccess", "", "The top entry is popped and the one under it is shown."),
    ShowroomProperty("A single entry", "onFailure", "", "Nothing is popped. The error is logged."),
    ShowroomProperty("No navigator under the id", "onFailure", "", "Nothing happens. The error is logged."),
)

private fun navigatorIdUpGuide() = ShowroomPropertyGuide(
    name = "navigatorId",
    signature = "String · required · the id of a graph",
    description = "Which back stack to pop. Every Graph and NestedNavigationGraph registers under its own id, and the app's main graph is root by convention. " +
        "The event goes to that graph wherever the button that fired it sits, and it never touches the others.",
    points = listOf(
        "There is no default. An id that no graph has registered fires onFailure, with no data.",
        "Each graph has its own stack, so going back in one leaves the other where it was.",
    ),
    demo = {
        flowBox("nup1", listOf("a", "b", "c"), height = 72)
        flowBox("nup2", listOf("x", "y", "z"), height = 72)
        SimpleText(id = "nup_result", text = "Nothing sent yet", typography = typographyBodyMedium(), style = navFull)
        navButtons {
            navButton("Graph 1 forward") {
                Navigate(trigger = EventTriggers.onClick(), navigatorId = "nup1_nav", destination = "nup1_b")
            }
            navButton("Graph 2 forward") {
                Navigate(trigger = EventTriggers.onClick(), navigatorId = "nup2_nav", destination = "nup2_y")
            }
            navButton("Graph 1 up", tonal = false) {
                NavigateUp(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "nup1_nav",
                    events = {
                        setText(EventTriggers.onSuccess(), "nup_result", "onSuccess: graph 1 went back")
                        setText(EventTriggers.onFailure(), "nup_result", "onFailure: graph 1 has a single entry")
                    }
                )
            }
            navButton("Graph 2 up", tonal = false) {
                NavigateUp(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "nup2_nav",
                    events = {
                        setText(EventTriggers.onSuccess(), "nup_result", "onSuccess: graph 2 went back")
                        setText(EventTriggers.onFailure(), "nup_result", "onFailure: graph 2 has a single entry")
                    }
                )
            }
            navButton("A graph nobody registered", tonal = false) {
                NavigateUp(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ghost",
                    events = { setText(EventTriggers.onFailure(), "nup_result", "onFailure: no graph is registered as ghost") }
                )
            }
        }
    },
    code = """
        NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "graph1")
        NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "graph2")
        NavigateUp(
            trigger = EventTriggers.onClick(),
            navigatorId = "ghost",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onFailure(),
                    updates = { update("result", inlineTileUpdateData("text" to "No graph is registered as ghost")) }
                )
            }
        )
    """.trimIndent()
)

private fun whatItPopsGuide() = ShowroomPropertyGuide(
    name = "What it pops",
    signature = "The top entry only · one entry per event",
    description = "Each NavigateUp removes exactly one entry, the one on top, and shows the one below it. Calling it twice in a row goes back two steps. " +
        "The entry that comes back is the same one that was there, with its state, and the screen that was popped is gone: pushing it again creates a new entry.",
    points = listOf(
        "To go back several steps at once, push with Navigate and popUpTo, which drops everything above a screen in one move.",
        "The first screen of a graph can only be removed by replacing the stack, with NavigateClearingStack.",
    ),
    demo = {
        flowBox("nwp", listOf("a", "b", "c", "d"), height = 72)
        navButtons {
            navButton("b") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nwp_nav", destination = "nwp_b") }
            navButton("c") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nwp_nav", destination = "nwp_c") }
            navButton("d") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nwp_nav", destination = "nwp_d") }
            navButton("Up once", tonal = false) { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "nwp_nav") }
            navButton("Up twice", tonal = false) {
                NavigateUp(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "nwp_nav",
                    events = { NavigateUp(trigger = EventTriggers.onSuccess(), navigatorId = "nwp_nav") }
                )
            }
        }
    },
    code = """
        NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "flow")

        NavigateUp(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            events = { NavigateUp(trigger = EventTriggers.onSuccess(), navigatorId = "flow") }
        )
    """.trimIndent()
)

private fun triggersUpGuide() = ShowroomPropertyGuide(
    name = "onSuccess and onFailure",
    signature = "Two outgoing triggers · no data on either",
    description = "onSuccess means an entry was popped, and onFailure means nothing was. Neither carries data, so a child cannot tell the two failure causes apart: both a single entry and an unknown navigator fire the same onFailure.",
    reference = upOutcomes,
    referenceHeaders = Triple("Situation", "Fires", "Effect"),
    points = listOf(
        "Chain a second NavigateUp under onSuccess to go back two steps, as in the previous demo.",
        "Use onFailure to explain why nothing happened, or to take another route.",
    ),
    demo = {
        navigateUpLastEntryDemo(prefix = "nuo")
    },
    code = """
        NavigateUp(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            events = {
                DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Nothing to go back to")
            }
        )
    """.trimIndent()
)

private fun TileSchemaBuilderScope.upGraph(prefix: String, screens: List<Triple<String, String, TileSchemaBuilderScope.() -> Unit>>, height: Int = 190) {
    Column(style = { size(width = fillHorizontally(), height = fixedVertically(height)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(20)) }) {
        NestedNavigationGraph(
            id = "${prefix}_graph",
            navigatorId = "${prefix}_nav",
            startEntryId = "${prefix}_${screens.first().first}",
            style = { size(width = fillHorizontally(), height = fillVertically()) },
            entries = {
                screens.forEach { (name, title, actions) ->
                    entry(
                        screenId = "${prefix}_$name",
                        initialEvents = {},
                        initialTiles = { stepScreen(title, "Screen $name", actions) }
                    )
                }
            }
        )
    }
}

private fun cancelStepUseCase() = ShowroomUseCase(
    title = "Cancel a step: back to the step before",
    scenario = "A two-step form. Step 2 has a Cancel button that goes back to step 1, where the text typed before is still there. " +
        "Step 1 has no Cancel, because it is the first screen of the graph and NavigateUp would refuse there.",
    code = """
        Button(
            text = "Cancel",
            buttonType = textButton(),
            events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "form") }
        )
    """,
    demo = {
        upGraph(
            prefix = "ncs",
            height = 230,
            screens = listOf(
                Triple("one", "Step 1: your name") {
                    TextField(id = "ncs_name", label = "Name", style = navFull)
                    Button(text = "Next", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ncs_nav", destination = "ncs_two") })
                },
                Triple("two", "Step 2: confirm") {
                    Button(text = "Cancel", buttonType = textButton(), events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "ncs_nav") })
                },
            )
        )
    }
)

private fun saveThenCloseUseCase() = ShowroomUseCase(
    title = "Save, then close the screen",
    scenario = "Save turns into a spinner while a two-second timer stands in for the request. When the timer ends, NavigateUp closes the editor and the list is back on top. " +
        "The close is chained under the end of the work, so the screen never closes before the save is done.",
    code = """
        Button(
            id = "save",
            text = "Save",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("save", inlineTileUpdateData("loading" to true)) },
                    events = {
                        StartCountdownTimer(
                            trigger = EventTriggers.onSuccess(),
                            timerData = seconds(initial = 2, step = 1),
                            events = { NavigateUp(trigger = EventTriggers.onTimeFinish(), navigatorId = "app") }
                        )
                    }
                )
            }
        )
    """,
    demo = {
        upGraph(
            prefix = "nsc",
            screens = listOf(
                Triple("list", "Notes") {
                    Button(text = "Edit the note", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nsc_nav", destination = "nsc_edit") })
                },
                Triple("edit", "Editing the note") {
                    Button(
                        id = "nsc_save",
                        text = "Save",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = { update("nsc_save", inlineTileUpdateData("loading" to true)) },
                                events = {
                                    StartCountdownTimer(
                                        trigger = EventTriggers.onSuccess(),
                                        timerData = seconds(initial = 2, step = 1),
                                        events = { NavigateUp(trigger = EventTriggers.onTimeFinish(), navigatorId = "nsc_nav") }
                                    )
                                }
                            )
                        }
                    )
                },
            )
        )
    }
)

private fun guardedBackUseCase() = ShowroomUseCase(
    title = "A Back button that explains itself on the first screen",
    scenario = "One Back button is on every screen of the graph. On the second screen it goes back. On the first screen NavigateUp refuses, and the onFailure branch says why instead of leaving the tap without an answer.",
    code = """
        NavigateUp(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onFailure(),
                    updates = { update("hint", inlineTileUpdateData("text" to "This is the first screen")) }
                )
            }
        )
    """,
    demo = {
        SimpleText(id = "ngb_hint", text = "Tap Back on each screen", typography = typographyBodyMedium(), style = navFull)
        upGraph(
            prefix = "ngb",
            height = 150,
            screens = listOf(
                Triple("one", "First screen") {
                    Button(text = "Open the second", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngb_nav", destination = "ngb_two") })
                    guardedBack()
                },
                Triple("two", "Second screen") { guardedBack() },
            )
        )
    }
)

private fun TileSchemaBuilderScope.guardedBack() {
    Button(
        text = "Back",
        buttonType = textButton(),
        events = {
            NavigateUp(
                trigger = EventTriggers.onClick(),
                navigatorId = "ngb_nav",
                events = {
                    setText(EventTriggers.onSuccess(), "ngb_hint", "onSuccess: went back")
                    setText(EventTriggers.onFailure(), "ngb_hint", "onFailure: this is the first screen")
                }
            )
        }
    )
}

package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.overlays.navigation_drawer.DismissNavigationDrawer
import dev.catbit.mosaic.server.builder.event.builders.overlays.navigation_drawer.DisplayNavigationDrawer
import dev.catbit.mosaic.server.builder.event.builders.screen.ChangeScreenState
import dev.catbit.mosaic.server.builder.event.builders.screen.GetScreen
import dev.catbit.mosaic.server.builder.event.builders.screen.failureState
import dev.catbit.mosaic.server.builder.event.builders.screen.initialState
import dev.catbit.mosaic.server.builder.event.builders.screen.successState
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun screenEventsEditorial() = mapOf(
    "ChangeScreenState" to changeScreenStateEditorial(),
) + screenFetchEventsEditorial()

private fun EventSchemaBuilderScope.toState(
    prefix: String,
    label: String,
    state: dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema.State,
) {
    ChangeScreenState(
        trigger = EventTriggers.onClick(),
        state = state,
        events = {
            setText(EventTriggers.onSuccess(), "${prefix}_result", "$label · onSuccess")
            setText(EventTriggers.onFailure(), "${prefix}_result", "$label · onFailure")
        }
    )
}

private fun declaredData(prefix: String, withExtras: Boolean = false) = screenData(
    tiles = {
        screenPanel(prefix, "Success state", "Showing the tiles declared in the event") {
            editButtons {
                editButton("Back to initial") { ChangeScreenState(trigger = EventTriggers.onClick(), state = initialState()) }
                editButton("Failure", tonal = false) { ChangeScreenState(trigger = EventTriggers.onClick(), state = failureState()) }
                if (withExtras) {
                    editButton("Open the drawer", tonal = false) { DisplayNavigationDrawer(trigger = EventTriggers.onClick()) }
                }
            }
        }
    },
    navigationDrawerTiles = if (withExtras) {
        {
            SimpleText(text = "A drawer declared in the same data", typography = typographyBodyMedium(), style = { padding(16) })
            editButton("Close the drawer") { DismissNavigationDrawer(trigger = EventTriggers.onClick()) }
        }
    } else null,
    events = if (withExtras) {
        { setText(EventTriggers.onDisplay(), "${prefix}_result", "The events of the data ran on display") }
    } else null
)

private fun TileSchemaBuilderScope.stateFrame(prefix: String) {
    screenFrame(prefix) {
        screenEntry(
            prefix = prefix,
            initialTiles = {
                screenPanel(prefix, "Initial state") {
                    editButtons {
                        editButton("Failure") { toState(prefix, "Failure", failureState()) }
                        editButton("Success, declared tiles", tonal = false) { toState(prefix, "Success", successState(declaredData(prefix))) }
                        editButton("Success, no data", tonal = false) { toState(prefix, "Success without data", successState()) }
                        editButton("Initial again", tonal = false) {
                            setText(EventTriggers.onClick(), "${prefix}_result", "Text set just before applying Initial again")
                            ChangeScreenState(trigger = EventTriggers.onClick(), state = initialState())
                        }
                    }
                }
            },
            failureTiles = {
                screenPanel(prefix, "Failure state", "The screen is showing its failureTiles") {
                    editButtons {
                        editButton("Back to initial") { toState(prefix, "Initial", initialState()) }
                        editButton("Success, declared tiles", tonal = false) { toState(prefix, "Success", successState(declaredData(prefix))) }
                    }
                }
            }
        )
    }
}

private fun TileSchemaBuilderScope.extrasFrame(prefix: String) {
    screenFrame(prefix) {
        screenEntry(
            prefix = prefix,
            initialTiles = {
                screenPanel(prefix, "Initial state") {
                    editButtons {
                        editButton("Success with drawer and events") { toState(prefix, "Success", successState(declaredData(prefix, withExtras = true))) }
                    }
                }
            }
        )
    }
}

private fun TileSchemaBuilderScope.incomingFrame(prefix: String) {
    screenFrame(prefix) {
        screenEntry(
            prefix = prefix,
            initialTiles = {
                screenPanel(prefix, "Initial state") {
                    editButtons {
                        editButton("GetScreen, then Success") {
                            GetScreen(
                                trigger = EventTriggers.onClick(),
                                events = {
                                    setText(EventTriggers.onStart(), "${prefix}_result", "GetScreen started")
                                    ChangeScreenState(
                                        trigger = EventTriggers.onSuccess(),
                                        state = successState(),
                                        events = { setText(EventTriggers.onFailure(), "${prefix}_result", "ChangeScreenState · onFailure") }
                                    )
                                    setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "GetScreen · onFailure · <||>")
                                }
                            )
                        }
                        editButton("Success, nothing coming in", tonal = false) { toState(prefix, "Success without data", successState()) }
                    }
                }
            }
        )
    }
}

private fun changeScreenStateEditorial() = ShowroomEditorial(
    summary = "Moves the screen the event lives in to its initial, failure or success state.",
    overview = "A screen is always in one of three states, and each shows different tiles: Initial shows the `initialTiles` of its entry and runs its `initialEvents`, Failure shows `failureTiles` and `failureEvents`, and Success shows the content it was given. ChangeScreenState sets the state directly, without any request.\n\n" +
        "It acts on the screen that holds the event, not on a screen you name. A button inside the page, then, changes the page itself, so every demo below lives in a small screen of its own, embedded in a NestedNavigationGraph, with the buttons inside it.\n\n" +
        "onSuccess fires when the state was applied, onFailure when it could not be, and neither carries data. Every state change rebuilds the tiles of the screen from scratch, which also happens when the state is the one the screen is already in.",
    use = listOf(
        "Showing a loading or error state you control, instead of the one the screen shows by itself.",
        "Installing the ScreenModel that a GetScreen brought back, when you decide the moment.",
        "Offering a retry that sends the screen back to Initial.",
    ),
    avoid = listOf(
        "Refetching a screen and installing it in one go: RefreshScreen does both.",
        "Success with no data and no ScreenModel coming in: it fails.",
        "Expecting to change a screen other than the one the event is in.",
    ),
    mainDemo = { stateFrame("cs_m") },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "state: Initial and Failure",
            signature = "initialState() · failureState()",
            description = "Initial shows the entry's `initialTiles` and runs its `initialEvents`; Failure shows `failureTiles` and `failureEvents`. Neither takes any argument. Applying the state the screen is already in still rebuilds its tiles: use \"Initial again\" to see the result line go back to its first text.",
            demo = { stateFrame("cs_i") },
            code = """
                ChangeScreenState(trigger = EventTriggers.onClick(), state = failureState())

                ChangeScreenState(trigger = EventTriggers.onClick(), state = initialState())
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "state: Success with declared data",
            signature = "successState(data = ScreenData(tiles, navigationDrawerTiles, events))",
            description = "The screen shows the tiles of `data`. `navigationDrawerTiles` becomes the screen's drawer, and `events` are the screen's own events: its onDisplay events run each time the screen displays a state. The DSL has no helper for ScreenData, so it is built with the tile and event scopes.",
            demo = { extrasFrame("cs_d") },
            code = """
                ChangeScreenState(
                    trigger = EventTriggers.onClick(),
                    state = successState(
                        data = ScreenData(
                            tiles = TileSchemaBuilderScope().apply {
                                SimpleText(text = "Hello")
                            }.build(),
                            navigationDrawerTiles = TileSchemaBuilderScope().apply {
                                SimpleText(text = "Drawer")
                            }.build(),
                            events = EventSchemaBuilderScope().apply {
                                DisplaySnackbar(trigger = EventTriggers.onDisplay(), message = "Shown")
                            }.build()
                        )
                    )
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "state: Success from incomingData",
            signature = "successState() · data = null",
            description = "Without declared data, the content is the event's incomingData, which has to be a ScreenModel: the one a GetScreen passes on its onSuccess. With anything else coming in, the state is not applied and onFailure fires.",
            demo = { incomingFrame("cs_g") },
            code = """
                GetScreen(
                    trigger = EventTriggers.onClick(),
                    events = {
                        ChangeScreenState(
                            trigger = EventTriggers.onSuccess(),
                            state = successState()
                        )
                    }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "A retry that goes back to loading",
            scenario = "The failure screen has a Try again button. It sends the screen back to Initial, whose events fetch the content again.",
            code = """
                entry(
                    screenId = "orders",
                    initialEvents = {
                        GetScreen(
                            trigger = EventTriggers.onDisplay(),
                            events = {
                                ChangeScreenState(trigger = EventTriggers.onSuccess(), state = successState())
                                ChangeScreenState(trigger = EventTriggers.onFailure(), state = failureState())
                            }
                        )
                    },
                    failureTiles = {
                        Button(
                            text = "Try again",
                            events = { ChangeScreenState(trigger = EventTriggers.onClick(), state = initialState()) }
                        )
                    }
                )
            """.trimIndent(),
            demo = { stateFrame("cs_u1") }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The event acts on the screen that holds it. Put it in a tile of another screen and it changes that screen, not this one."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Each state change rebuilds the screen's tiles, so what was typed or set on them is lost, even when the state does not change."),
    ),
    related = listOf(
        eventRelation("GetScreen", "Fetches the screen without applying it"),
        eventRelation("RefreshScreen", "Fetches and applies in one go"),
        tileRelation("NestedNavigationGraph", "Hosts the demo screens above"),
    ),
)

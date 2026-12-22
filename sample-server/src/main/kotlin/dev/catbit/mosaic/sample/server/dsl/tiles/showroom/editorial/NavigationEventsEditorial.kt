package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.event.builders.navigation.poppingUpTo
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

internal fun navigationEventsEditorial() = mapOf(
    "Navigate" to navigateEditorial(),
    "NavigateUp" to navigateUpEditorial(),
    "NavigateClearingStack" to navigateClearingStackEditorial(),
)

private val fullWidth: StyleSchemaBuilderScope.() -> Unit = {
    size(width = fillHorizontally(), height = wrapVertically())
}

private fun navigateEditorial() = ShowroomEditorial(
    summary = "Pushes a screen onto a navigator's back stack, with the data it needs, and can drop earlier screens on the way.",
    overview = "Navigate moves forward. It names a destination, which is the id of a screen the graph knows, and the navigator whose stack receives it. " +
        "The old screen stays under the new one, so the back button, or a NavigateUp event, returns to it with its state intact.\n\n" +
        "Data travels with the navigation. What the destination receives is the incomingData of the event that came before, merged with the data you list, and the listed data wins on a key clash. " +
        "The destination's GetScreen sends those values as query parameters, so the server can build the next screen from them. popUpTo removes entries before the push, which is how a flow ends without leaving its steps behind on the stack.",
    use = listOf(
        "A tap on a list item opens its detail screen and carries the item id.",
        "A multi-step flow moves forward step by step inside a nested graph.",
        "A flow must end cleanly: popUpTo drops the steps so back does not walk through them again.",
        "A result, such as a finished payment, sends the user to a confirmation screen.",
    ),
    avoid = listOf(
        "You want to go back: use NavigateUp, which pops one entry.",
        "The whole stack must be replaced, such as after sign-out: use NavigateClearingStack.",
        "The destination is the screen already on top and only its content must change. Navigate to it does nothing by default, so refresh it with RefreshScreen, or set launchSingleTop = false to push a new entry of it.",
        "You only want to show a message or a choice: use a dialog, a sheet or a snackbar, which do not touch the stack.",
    ),
    mainDemo = {
        FlowRow(style = fullWidth, horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(
                text = "Open the Button page",
                buttonType = filledTonalButton(),
                events = {
                    Navigate(
                        trigger = EventTriggers.onClick(),
                        navigatorId = "root",
                        destination = "tileDetails",
                        data = mapOf("event" to "Button")
                    )
                }
            )
            Button(
                text = "Use a navigator that does not exist",
                buttonType = textButton(),
                events = {
                    Navigate(
                        trigger = EventTriggers.onClick(),
                        navigatorId = "ghost",
                        destination = "tileDetails",
                        events = { DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "onFailure: no navigator is registered as ghost") }
                    )
                }
            )
        }
    },
    replacesVariations = true,
    propertyGuide = navigateGuide(),
    useCases = listOf(drillDownUseCase(), wizardPopUpToUseCase(), payAndReceiptUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "navigatorId has no default anywhere in the framework. The app's own graph is registered as root by convention, and a nested graph registers under the navigatorId you give it. A wrong id fires onFailure."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Navigating to the destination that is already on top does nothing, so a screen cannot push a copy of itself. To open a second copy, use a destination with another id."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "Navigation arguments are never null. A null value in the incomingData or in data is dropped, and only an incomingData shaped as a map contributes."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Pass an id, not the whole object. The destination's GetScreen receives the id as a query parameter and the server loads what it needs, so the screen is correct even after a deep link or a restart."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires when the navigation was performed and carries no data. onFailure fires when no navigator is registered under navigatorId, or the graph of that navigator does not declare destination. In both cases nothing is pushed."
        ),
    ),
    related = listOf(
        eventRelation("NavigateUp", "Go back one entry"),
        eventRelation("NavigateClearingStack", "Start a new stack"),
        eventRelation("GetScreen", "Fetches the destination with the arguments"),
        eventRelation("DisplayDialog", "Ask before leaving a screen"),
        eventRelation("StartCountdownTimer", "Navigate after a delay"),
        tileRelation("NestedNavigationGraph", "A navigator inside a region of the screen"),
        tileRelation("NavigationBar", "Top-level destinations"),
    ),
)

private val demoTiles = listOf("Button", "Card", "Switch")

private fun drillDownUseCase() = ShowroomUseCase(
    title = "List to detail: send the id, let the destination load the rest",
    scenario = "Each row opens the real showroom page of that tile, passing its name as the navigation argument. The detail screen reads it from the query of its own request. " +
        "Use the back button of the page you land on: it returns here, to this exact page, because Navigate pushed instead of replacing.",
    code = """
        Row(
            events = {
                Navigate(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "root",
                    destination = "tileDetails",
                    data = mapOf("event" to "Button")
                )
            }
        ) {
            SimpleText(text = "Button")
            Icon(icon = icon("chevron_right"))
        }
    """,
    demo = {
        Column(style = fullWidth, arrangement = arrangeVerticallySpacedBy(8)) {
            demoTiles.forEach { name ->
                FlowRow(
                    style = {
                        size(width = fillHorizontally(), height = wrapVertically())
                        clip(roundedCornerShape(16))
                        background(color(themeColorSurfaceContainerHighest()))
                        padding(horizontal = 16, vertical = 12)
                    },
                    events = {
                        Navigate(
                            trigger = EventTriggers.onClick(),
                            navigatorId = "root",
                            destination = "tileDetails",
                            data = mapOf("event" to name)
                        )
                    }
                ) {
                    SimpleText(text = "Open the $name page", typography = typographyBodyMedium())
                }
            }
        }
    }
)

private fun EventSchemaBuilderScope.reportEntries(lineId: String, labels: Map<String, String>) {
    labels.forEach { (screenId, label) -> setText(EventTriggers.onNavigationEntrySet(screenId), lineId, label) }
}

internal fun TileSchemaBuilderScope.stepScreen(title: String, body: String, actions: TileSchemaBuilderScope.() -> Unit) {
    Column(style = { size(width = fillHorizontally(), height = fillVertically()); padding(16) }, arrangement = arrangeVerticallySpacedBy(8)) {
        SimpleText(text = title, typography = typographyTitleMedium())
        SimpleText(text = body, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
        FlowRow(style = fullWidth, horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), tiles = actions)
    }
}

private fun wizardPopUpToUseCase() = ShowroomUseCase(
    title = "A flow that ends cleanly with popUpTo",
    scenario = "A three-step flow inside a nested graph. Next walks A to B to C. From C, Review pushes a summary and pops everything above A, so the stack becomes A and the summary, and Back from the summary returns to A, not to C. " +
        "Start over pushes A and pops A itself first, so the stack is just A again, from any step. The line above the box follows the entry that is on screen.",
    code = """
        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "b"
        )

        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "summary",
            popUpTo = poppingUpTo(destination = "a", inclusive = false)
        )

        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "a",
            popUpTo = poppingUpTo(destination = "a", inclusive = true)
        )
    """,
    demo = {
        SimpleText(id = "nv_b_line", text = "On screen: step A", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
        Column(style = { size(width = fillHorizontally(), height = fixedVertically(200)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(20)) }) {
            NestedNavigationGraph(
                id = "nv_b_graph",
                navigatorId = "nv_b_flow",
                startEntryId = "nv_b_a",
                style = { size(width = fillHorizontally(), height = fillVertically()) },
                events = {
                    reportEntries(
                        "nv_b_line",
                        mapOf("nv_b_a" to "On screen: step A", "nv_b_b" to "On screen: step B", "nv_b_c" to "On screen: step C", "nv_b_summary" to "On screen: summary (stack is A, summary)")
                    )
                },
                entries = {
                    entry(
                        screenId = "nv_b_a",
                        initialEvents = {},
                        initialTiles = {
                            stepScreen("Step A", "Start of the flow.") {
                                Button(text = "Next", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nv_b_flow", destination = "nv_b_b") })
                            }
                        }
                    )
                    entry(
                        screenId = "nv_b_b",
                        initialEvents = {},
                        initialTiles = {
                            stepScreen("Step B", "Middle of the flow.") {
                                Button(text = "Back", buttonType = textButton(), events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "nv_b_flow") })
                                Button(text = "Next", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nv_b_flow", destination = "nv_b_c") })
                            }
                        }
                    )
                    entry(
                        screenId = "nv_b_c",
                        initialEvents = {},
                        initialTiles = {
                            stepScreen("Step C", "Last step.") {
                                Button(text = "Back", buttonType = textButton(), events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "nv_b_flow") })
                                Button(
                                    text = "Review",
                                    events = {
                                        Navigate(
                                            trigger = EventTriggers.onClick(),
                                            navigatorId = "nv_b_flow",
                                            destination = "nv_b_summary",
                                            popUpTo = poppingUpTo(destination = "nv_b_a", inclusive = false)
                                        )
                                    }
                                )
                            }
                        }
                    )
                    entry(
                        screenId = "nv_b_summary",
                        initialEvents = {},
                        initialTiles = {
                            stepScreen("Summary", "The steps above A were removed from the stack.") {
                                Button(text = "Back", buttonType = textButton(), events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "nv_b_flow") })
                                Button(
                                    text = "Start over",
                                    events = {
                                        Navigate(
                                            trigger = EventTriggers.onClick(),
                                            navigatorId = "nv_b_flow",
                                            destination = "nv_b_a",
                                            popUpTo = poppingUpTo(destination = "nv_b_a", inclusive = true)
                                        )
                                    }
                                )
                            }
                        }
                    )
                }
            )
        }
    }
)

private fun payAndReceiptUseCase() = ShowroomUseCase(
    title = "Pay, wait, then show the receipt",
    scenario = "Pay turns into a spinner and ignores further taps while a two-second timer stands in for the payment. When it ends, the chain navigates to the receipt. " +
        "From the receipt, New payment pushes the pay screen again and pops the old one inclusively, so there is never a stack of old receipts and Back does not return to a payment that is already done.",
    code = """
        Button(
            id = "pay",
            text = "Pay",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("pay", inlineTileUpdateData("loading" to true)) },
                    events = {
                        StartCountdownTimer(
                            trigger = EventTriggers.onSuccess(),
                            timerData = seconds(initial = 2, step = 1),
                            events = {
                                Navigate(
                                    trigger = EventTriggers.onTimeFinish(),
                                    navigatorId = "checkout",
                                    destination = "receipt"
                                )
                            }
                        )
                    }
                )
            }
        )

        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "checkout",
            destination = "pay",
            popUpTo = poppingUpTo(destination = "pay", inclusive = true)
        )
    """,
    demo = {
        Column(style = { size(width = fillHorizontally(), height = fixedVertically(190)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(20)) }) {
            NestedNavigationGraph(
                id = "nv_c_graph",
                navigatorId = "nv_c_checkout",
                startEntryId = "nv_c_pay",
                style = { size(width = fillHorizontally(), height = fillVertically()) },
                entries = {
                    entry(
                        screenId = "nv_c_pay",
                        initialEvents = {},
                        initialTiles = {
                            stepScreen("Total: 48.90", "Two items, shipped tomorrow.") {
                                Button(
                                    id = "nv_c_pay_button",
                                    text = "Pay",
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onClick(),
                                            updates = { update("nv_c_pay_button", inlineTileUpdateData("loading" to true)) },
                                            events = {
                                                StartCountdownTimer(
                                                    trigger = EventTriggers.onSuccess(),
                                                    timerData = seconds(initial = 2, step = 1),
                                                    events = {
                                                        Navigate(trigger = EventTriggers.onTimeFinish(), navigatorId = "nv_c_checkout", destination = "nv_c_receipt")
                                                    }
                                                )
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    )
                    entry(
                        screenId = "nv_c_receipt",
                        initialEvents = {},
                        initialTiles = {
                            stepScreen("Payment received", "Receipt #4821. A copy was sent to your email.") {
                                Button(
                                    text = "New payment",
                                    events = {
                                        Navigate(
                                            trigger = EventTriggers.onClick(),
                                            navigatorId = "nv_c_checkout",
                                            destination = "nv_c_pay",
                                            popUpTo = poppingUpTo(destination = "nv_c_pay", inclusive = true)
                                        )
                                    }
                                )
                            }
                        }
                    )
                }
            )
        }
    }
)

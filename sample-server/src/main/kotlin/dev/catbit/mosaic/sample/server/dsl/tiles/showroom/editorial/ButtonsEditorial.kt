package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorOnError
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.buttonColors
import dev.catbit.mosaic.server.builder.style.buttonElevation
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.elevationLevel3
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.roundedCornerPercentShape
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.elevatedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.iconAtEnd
import dev.catbit.mosaic.server.builder.tile.builders.buttons.iconAtStart
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial

internal fun buttonEditorial() = ShowroomEditorial(
    summary = "The primary way a user commits to an action. Five Material 3 variants, an optional icon, " +
        "a real loading state and full control over shape, colors, elevation, border and padding.",
    use = listOf(
        "A screen has one clear primary action, such as Sign in, Pay or Save.",
        "A form submits to the server and the user must not be able to submit twice.",
        "You need an emphasis hierarchy: filled for the main action, tonal or outlined for alternatives, text for dismissive ones.",
    ),
    avoid = listOf(
        "The action is a compact icon with no label: use IconButton.",
        "The action is the single most important one on the whole screen and should float: use FloatingActionButton.",
        "The control picks one of several options: use a chip, a segmented button or a switch.",
    ),
    mainDemo = {
                FlowRow(
                    style = { size(width = fillHorizontally(), height = wrapVertically()) },
                    horizontalArrangement = arrangeHorizontallySpacedBy(8)
                ) {
                    Button(
                        text = "Filled",
                        buttonType = filledButton(),
                        events = { buttonClickSnackbar("Filled", "filledButton()") }
                    )
                    Button(
                        text = "Elevated",
                        buttonType = elevatedButton(),
                        events = { buttonClickSnackbar("Elevated", "elevatedButton()") }
                    )
                    Button(
                        text = "Tonal",
                        buttonType = filledTonalButton(),
                        events = { buttonClickSnackbar("Tonal", "filledTonalButton()") }
                    )
                    Button(
                        text = "Outlined",
                        buttonType = outlinedButton(),
                        events = { buttonClickSnackbar("Outlined", "outlinedButton()") }
                    )
                    Button(
                        text = "Text",
                        buttonType = textButton(),
                        events = { buttonClickSnackbar("Text", "textButton()") }
                    )
                }
            },
    useCases = listOf(checkoutUseCase(), destructiveDialogUseCase(), pricingUseCase()),
    related = listOf(
        tileRelation("IconButton", "Icon-only action"),
        tileRelation("FloatingActionButton", "Floating primary action"),
        tileRelation("ToggleButton", "Two-state button"),
        tileRelation("SplitButton", "Action plus a menu of alternatives"),
        tileRelation("ButtonGroup", "Related buttons laid out together"),
        eventRelation("DisplaySnackbar", "Feedback after an action"),
        eventRelation("UpdateTiles", "Drive the loading state"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Use contentPadding to change the space inside the container and style { padding } to change the space around it."
        ),
    ),
)

private fun checkoutUseCase() = ShowroomUseCase(
    title = "Checkout: place an order without double submits",
    scenario = "The user reviews an order and taps Place order. The button turns into a spinner while the request " +
        "runs, ignores further taps, and a snackbar confirms the result. Here a 2 second timer stands in for the network request.",
    code = """
        Button(
            id = "place_order",
            text = "Place order",
            icon = icon("shopping_cart"),
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update(tileId = "place_order", updateData = inlineTileUpdateData("loading" to true))
                    },
                    events = {
                        StartCountdownTimer(
                            trigger = EventTriggers.onSuccess(),
                            timerData = seconds(initial = 2, step = 1),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onTimeFinish(),
                                    updates = {
                                        update(tileId = "place_order", updateData = inlineTileUpdateData("loading" to false))
                                    },
                                    events = {
                                        DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Order #4821 placed")
                                    }
                                )
                            }
                        )
                    }
                )
            }
        )
    """,
    demo = {
        Column(
            style = { size(width = fillHorizontally(), height = wrapVertically()) },
            arrangement = arrangeVerticallySpacedBy(8)
        ) {
            SimpleText(text = "2 items · Total \$48.90", typography = typographyTitleMedium())
            SimpleText(
                text = "Ships tomorrow to your saved address.",
                typography = typographyBodyMedium(),
                color = color(themeColorOnSurfaceVariant())
            )
        }
        Button(
            id = "place_order_demo",
            text = "Place order",
            icon = icon("shopping_cart"),
            style = { size(width = fillHorizontally(), height = wrapVertically()) },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update(tileId = "place_order_demo", updateData = inlineTileUpdateData("loading" to true))
                    },
                    events = {
                        StartCountdownTimer(
                            trigger = EventTriggers.onSuccess(),
                            timerData = seconds(initial = 2, step = 1),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onTimeFinish(),
                                    updates = {
                                        update(tileId = "place_order_demo", updateData = inlineTileUpdateData("loading" to false))
                                    },
                                    events = {
                                        DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Order #4821 placed")
                                    }
                                )
                            }
                        )
                    }
                )
            }
        )
    }
)

private fun destructiveDialogUseCase() = ShowroomUseCase(
    title = "Destructive confirmation: a clear emphasis hierarchy",
    scenario = "A confirmation asks before deleting a project. Cancel is a quiet text button, the destructive action is " +
        "a filled button recolored with the error roles, so the dangerous choice is unmistakable and never the default-looking one.",
    code = """
        Row(arrangement = arrangeHorizontallySpacedBy(8), alignment = alignVerticallyToCenter()) {
            Button(text = "Cancel", buttonType = textButton())
            Button(
                text = "Delete project",
                icon = icon("delete"),
                colors = buttonColors(
                    containerColor = color(themeColorError()),
                    contentColor = color(themeColorOnError())
                ),
                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Project deleted") }
            )
        }
    """,
    demo = {
        SimpleText(text = "Delete \"Mosaic Showroom\"?", typography = typographyTitleMedium())
        SimpleText(
            text = "All screens and drafts of this project are removed permanently.",
            typography = typographyBodyMedium(),
            color = color(themeColorOnSurfaceVariant())
        )
        Row(
            style = { size(width = fillHorizontally(), height = wrapVertically()) },
            arrangement = arrangeHorizontallySpacedBy(8),
            alignment = alignVerticallyToCenter()
        ) {
            Button(
                text = "Cancel",
                buttonType = textButton(),
                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Nothing was deleted") }
            )
            Button(
                text = "Delete project",
                icon = icon("delete"),
                colors = buttonColors(
                    containerColor = color(themeColorError()),
                    contentColor = color(themeColorOnError())
                ),
                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Project deleted") }
            )
        }
    }
)

private fun pricingUseCase() = ShowroomUseCase(
    title = "Pricing plans: one variant per level of commitment",
    scenario = "Three plans, three levels of emphasis. The recommended plan gets the filled button, the entry plan an " +
        "outlined one, and the enterprise plan a tonal one that invites a conversation rather than a purchase.",
    code = """
        Button(text = "Start free", buttonType = outlinedButton())
        Button(text = "Choose Pro", buttonType = filledButton(), icon = icon("bolt"))
        Button(text = "Contact sales", buttonType = filledTonalButton())
    """,
    demo = {
        FlowRow(
            style = { size(width = fillHorizontally(), height = wrapVertically()) },
            horizontalArrangement = arrangeHorizontallySpacedBy(12),
            verticalArrangement = arrangeVerticallySpacedBy(12)
        ) {
            pricingPlan(name = "Free", price = "\$0", button = {
                Button(
                    text = "Start free",
                    buttonType = outlinedButton(),
                    events = { buttonClickSnackbar("Start free", "outlinedButton()") }
                )
            })
            pricingPlan(name = "Pro", price = "\$12 / month", button = {
                Button(
                    text = "Choose Pro",
                    icon = icon("bolt"),
                    events = { buttonClickSnackbar("Choose Pro", "filledButton()") }
                )
            })
            pricingPlan(name = "Enterprise", price = "Custom", button = {
                Button(
                    text = "Contact sales",
                    buttonType = filledTonalButton(),
                    events = { buttonClickSnackbar("Contact sales", "filledTonalButton()") }
                )
            })
        }
    }
)

private fun TileSchemaBuilderScope.pricingPlan(
    name: String,
    price: String,
    button: TileSchemaBuilderScope.() -> Unit,
) {
    Column(
        style = {
            size(width = fillHorizontally(max = 220), height = wrapVertically())
            padding(horizontal = 4, vertical = 4)
        },
        arrangement = arrangeVerticallySpacedBy(8),
    ) {
        SimpleText(text = name, typography = typographyTitleMedium())
        SimpleText(
            text = price,
            typography = typographyBodyMedium(),
            color = color(themeColorOnSurfaceVariant())
        )
        button()
    }
}

private fun dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope.buttonClickSnackbar(
    label: String,
    code: String,
) {
    DisplaySnackbar(
        trigger = EventTriggers.onClick(),
        message = "$label → buttonType = $code"
    )
}

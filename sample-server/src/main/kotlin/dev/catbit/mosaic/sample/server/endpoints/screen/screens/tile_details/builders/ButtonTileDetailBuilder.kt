package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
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
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow

object ButtonTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Button"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 button in five visual styles (buttonType), with support for an " +
                    "icon, a loading state, and the Compose appearance parameters: shape, colors, elevation, " +
                    "border and contentPadding. Use it for a screen's primary action, form submission, " +
                    "or any labeled clickable action. loading = true swaps the text/icon for a spinner " +
                    "and disables the button for real, so a slow action cannot be submitted twice. Every " +
                    "appearance parameter left out keeps the Compose default of the selected buttonType."
            )

            ShowroomSectionTitle("Interactive demo")
            ShowroomDemoCard(title = "The 5 buttonType values, side by side — click any of them") {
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
                Button(
                    id = "button_loading_demo",
                    text = "Click to load",
                    icon = icon("hourglass_top"),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            events = {
                                StartCountdownTimer(
                                    trigger = EventTriggers.onSuccess(),
                                    timerData = seconds(initial = 2, step = 1),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onTimeFinish(),
                                            updates = {
                                                update(
                                                    tileId = "button_loading_demo",
                                                    updateData = inlineTileUpdateData("loading" to false)
                                                )
                                            }
                                        )
                                    }
                                )
                            },
                            updates = {
                                update(
                                    tileId = "button_loading_demo",
                                    updateData = inlineTileUpdateData("loading" to true)
                                )
                            }
                        )
                    }
                )
            }

            ShowroomSectionTitle("shape — any ShapeSchema")
            ShowroomDemoCard(title = "null keeps the variant default (fully rounded); every shape schema is accepted") {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    Button(text = "default (null)")
                    Button(text = "themeShape(medium)", shape = themeShape(themeShapeMedium()))
                    Button(text = "rectangleShape()", shape = rectangleShape())
                    Button(text = "cutCornerShape(12)", shape = cutCornerShape(all = 12))
                    Button(text = "percent 25", shape = roundedCornerPercentShape(all = 25))
                    Button(text = "circleShape()", shape = circleShape())
                }
            }

            ShowroomSectionTitle("colors — buttonColors(...)")
            ShowroomDemoCard(title = "Each color set replaces that one color of the variant's defaults; the rest keep them") {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    Button(
                        text = "Filled",
                        colors = buttonColors(
                            containerColor = color(themeColorTertiary()),
                            contentColor = color(themeColorOnTertiary())
                        )
                    )
                    Button(
                        text = "Outlined",
                        buttonType = outlinedButton(),
                        colors = buttonColors(contentColor = color(themeColorTertiary()))
                    )
                    Button(
                        text = "Text",
                        buttonType = textButton(),
                        colors = buttonColors(contentColor = color(themeColorError()))
                    )
                    Button(
                        text = "Disabled",
                        enabled = false,
                        colors = buttonColors(
                            disabledContainerColor = color(themeColorError()),
                            disabledContentColor = color(themeColorOnTertiary())
                        )
                    )
                }
            }

            ShowroomSectionTitle("elevation — buttonElevation(...)")
            ShowroomDemoCard(title = "Press and hover to see the states; outlined and text have none by default") {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    Button(
                        text = "Elevated, pressed 12",
                        buttonType = elevatedButton(),
                        elevation = buttonElevation(pressedElevation = elevation(12))
                    )
                    Button(
                        text = "Filled, level 3",
                        elevation = buttonElevation(defaultElevation = elevation(elevationLevel3()))
                    )
                    Button(
                        text = "Outlined, 4dp",
                        buttonType = outlinedButton(),
                        elevation = buttonElevation(defaultElevation = elevation(4))
                    )
                }
            }

            ShowroomSectionTitle("border — borderStroke(color, thickness)")
            ShowroomDemoCard(title = "The button's own border, drawn along its shape; it replaces the outlined default") {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    Button(
                        text = "Filled + border",
                        border = borderStroke(color(themeColorOutline()), 2)
                    )
                    Button(
                        text = "Cut + border",
                        shape = cutCornerShape(all = 12),
                        buttonType = filledTonalButton(),
                        border = borderStroke(color(themeColorTertiary()), 3)
                    )
                    Button(
                        text = "Outlined thick",
                        buttonType = outlinedButton(),
                        border = borderStroke(color(themeColorTertiary()), 4)
                    )
                }
            }

            ShowroomSectionTitle("contentPadding — paddingValues(...)")
            ShowroomDemoCard(title = "The space inside the container, not style { padding }, which sits outside it") {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    Button(text = "Default")
                    Button(text = "Tight", contentPadding = paddingValues(horizontal = 6, vertical = 2))
                    Button(text = "Wide", contentPadding = paddingValues(horizontal = 48, vertical = 16))
                }
            }

            ShowroomSectionTitle("iconPosition — iconAtStart() vs iconAtEnd()")
            ShowroomDemoCard(title = "Same icon, opposite side of the text") {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    Button(text = "Download", icon = icon("download"), iconPosition = iconAtStart())
                    Button(text = "Download", icon = icon("download"), iconPosition = iconAtEnd())
                }
            }

            ShowroomSectionTitle("enabled = false")
            ShowroomDemoCard(title = "Blocks interaction for real, regardless of buttonType") {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    Button(text = "Disabled filled", buttonType = filledButton(), enabled = false)
                    Button(text = "Disabled outlined", buttonType = outlinedButton(), enabled = false)
                }
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                Button(
                    id = "loginButton",
                    text = "Log in",
                    buttonType = filledButton(),
                    shape = themeShape(themeShapeMedium()),
                    colors = buttonColors(containerColor = color(themeColorTertiary())),
                    border = borderStroke(color(themeColorOutline()), 2),
                    contentPadding = paddingValues(horizontal = 32, vertical = 12),
                    style = {
                        size(width = fillHorizontally(max = 400), height = fixedVertically(56))
                    },
                    events = {
                        TriggerEvent(eventId = "loginEvent", trigger = EventTriggers.onClick())
                    }
                )
                """
            )

            ShowroomRelated(
                names = listOf("IconButton", "FloatingActionButton", "AssistChip"),
                destination = "tileDetails"
            )
        }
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

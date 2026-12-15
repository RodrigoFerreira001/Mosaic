package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.style.snackbarAppearance
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.snackbarLongDuration
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.snackbarShortDuration
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object DisplaySnackbarEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "DisplaySnackbar"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Displays a Material 3 snackbar with a message, an optional action, and a " +
                    "configurable duration — brief feedback for confirmations, errors, and undo prompts. Use it " +
                    "for short feedback messages: success confirmation, error warning, \"undo\" prompt. With " +
                    "actionLabel set, the snackbar gets an action button that fires onSnackbarAction() when " +
                    "tapped; without an action, it only fires onSnackbarDismissed() when it disappears (by " +
                    "timeout, swipe, or programmatic dismissal).",
            code = """
                DisplaySnackbar(
                    trigger = EventTriggers.onFailure(),
                    message = "Something went wrong",
                    duration = snackbarLongDuration(),
                    actionLabel = "Retry",
                    events = {
                        SendNetworkRequest(trigger = EventTriggers.onSnackbarAction(), url = "/api/retry", method = httpPost())
                    }
                )
                """,
            related = listOf(
            eventRelation("DismissSnackbar"),
            eventRelation("DisplayDialog"),
            eventRelation("DisplayModalBottomSheet"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Fire snackbars with and without an action") {
                    SimpleText(
                        id = "display_snackbar_feedback",
                        text = "(no action recorded yet)"
                    )
                    Row(
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        arrangement = arrangeHorizontallySpacedBy(8)
                    ) {
                        Button(
                            text = "Simple snackbar",
                            buttonType = outlinedButton(),
                            events = {
                                DisplaySnackbar(
                                    trigger = EventTriggers.onClick(),
                                    message = "Action completed successfully",
                                    duration = snackbarShortDuration()
                                )
                            }
                        )
                        Button(
                            text = "Snackbar with \"Undo\" action",
                            buttonType = outlinedButton(),
                            events = {
                                DisplaySnackbar(
                                    trigger = EventTriggers.onClick(),
                                    message = "Item removed",
                                    duration = snackbarLongDuration(),
                                    actionLabel = "Undo",
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onSnackbarAction(),
                                            updates = {
                                                update(
                                                    "display_snackbar_feedback",
                                                    inlineTileUpdateData("text" to "onSnackbarAction() fired — \"Undo\" was tapped ✓")
                                                )
                                            }
                                        )
                                    }
                                )
                            }
                        )
                    }
                    ShowroomNote(
                        "Tap \"Undo\" inside the snackbar itself (not the button that opened it) to see the text " +
                            "above change — only onSnackbarAction() updates the tile; letting the snackbar disappear " +
                            "on its own fires onSnackbarDismissed(), which this example doesn't handle."
                    )
                }

                ShowroomSubheading("appearance")
                ShowroomDemoCard(title = "A snackbar with its own container, message, action colors and a cut-corner shape; the action still fires OnSnackbarAction") {
                    Button(
                        text = "Show styled snackbar",
                        buttonType = outlinedButton(),
                        events = {
                            DisplaySnackbar(
                                trigger = EventTriggers.onClick(),
                                message = "A styled snackbar",
                                actionLabel = "Undo",
                                appearance = snackbarAppearance(
                                    containerColor = color(themeColorTertiaryContainer()),
                                    contentColor = color(themeColorOnTertiaryContainer()),
                                    actionContentColor = color(themeColorTertiary()),
                                    shape = cutCornerShape(all = 12)
                                ),
                                events = {
                                    DisplaySnackbar(trigger = EventTriggers.onSnackbarAction(), message = "Action pressed")
                                }
                            )
                        }
                    )
                }

            
            }
        )
    }
}

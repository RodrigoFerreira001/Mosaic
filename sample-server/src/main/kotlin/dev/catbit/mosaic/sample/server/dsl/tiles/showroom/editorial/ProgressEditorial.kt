package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.divider.HorizontalDivider
import dev.catbit.mosaic.server.builder.tile.builders.divider.VerticalDivider
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.progress.CircularProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.CircularWavyProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.ContainedLoadingIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.LinearProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.LinearWavyProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.LoadingIndicator
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.tile.visible
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge

internal fun progressEditorial() = mapOf(
    "CircularProgressIndicator" to indicatorEditorial(
        name = "CircularProgressIndicator",
        summary = "A ring that spins while something loads, or fills to show how far it has got.",
        overview = "CircularProgressIndicator is the Material 3 ring. With `progress` null it spins with no end in sight, and with a fraction from 0 to 1 " +
            "it draws an arc that grows from empty to complete. `color`, `trackColor`, `strokeWidth` and `strokeCap` restyle it, and the tile is not " +
            "clickable and fires no trigger.\n\nThe ring is a display, so the whole design is about who moves it. The server pushes `progress` with " +
            "UpdateTiles as the work advances, and anything that starts work should also say when it ends, by hiding the ring or setting it to 1. " +
            "Its default `style` is a fixed 48 by 48 dp square, because a circle has no content to wrap.",
        use = listOf("Work of unknown length, using the indeterminate spinner.", "Work whose progress you know, such as an upload or a sync.", "A compact indicator inside a button, card or list row.", "A step that must show it is still alive."),
        avoid = listOf("A bar that shows several stages across a wide area: LinearProgressIndicator.", "An expressive, morphing loader: LoadingIndicator.", "The user can act on the progress: pair it with a Cancel button.", "A value the user edits: Slider."),
        related = listOf(tileRelation("LinearProgressIndicator", "The same idea as a bar"), tileRelation("CircularWavyProgressIndicator", "The expressive wavy ring"), tileRelation("LoadingIndicator", "A morphing loader"), tileRelation("Button", "Starts and cancels the work"), eventRelation("UpdateTiles", "Push `progress` as work advances"), eventRelation("StartCountdownTimer", "Drive steps over time")),
        notes = listOf("`progress` null is indeterminate and a number from 0 to 1 is determinate. The default `style` is a fixed 48 by 48 dp.", "`strokeCap` is one of `strokeCapButt()`, `strokeCapRound()` and `strokeCapSquare()`, and its default differs between the determinate and indeterminate forms."),
        draw = { id, progress, vis -> CircularProgressIndicator(id = id, progress = progress, visibility = vis) },
        drawCode = "CircularProgressIndicator(id = \"upload_ring\", progress = 0f)",
    ),
    "LinearProgressIndicator" to indicatorEditorial(
        name = "LinearProgressIndicator",
        summary = "A bar that sweeps while something loads, or fills to show how far it has got.",
        overview = "LinearProgressIndicator is the Material 3 bar, with the same `progress` rule as the ring: null is indeterminate, a fraction from 0 to " +
            "1 is determinate. `color`, `trackColor` and `strokeCap` restyle it. Unlike the ring its default `style` stretches horizontally, so it " +
            "fits the top of a card, a dialog or a list item without any sizing.\n\nA bar is the right choice when the user benefits from seeing " +
            "how much is left. Pair it with a text that says the same thing in words, update both in the same UpdateTiles so they cannot " +
            "disagree, and give the user a Reset or a Cancel so a stuck state is never final.",
        use = listOf("A multi-step flow such as an upload, an import or a form wizard.", "A thin loading line at the top of a card or a screen.", "Progress that should be readable at a glance in a list.", "A bar next to a text that states the percentage."),
        avoid = listOf("A tiny space: CircularProgressIndicator fits better.", "A value the user edits: Slider.", "Progress that cannot be measured and should feel lively: LoadingIndicator.", "An expressive look: LinearWavyProgressIndicator."),
        related = listOf(tileRelation("CircularProgressIndicator", "The same idea as a ring"), tileRelation("LinearWavyProgressIndicator", "The expressive wavy bar"), tileRelation("Slider", "A bar the user edits"), tileRelation("Card", "A common home for a bar"), eventRelation("UpdateTiles", "Push `progress` as work advances"), eventRelation("StartCountdownTimer", "Drive steps over time")),
        notes = listOf("`style` fills the width by default, unlike the ring.", "`progress` null is indeterminate. `trackColor` defaults differ between the determinate and indeterminate forms."),
        draw = { id, progress, vis -> LinearProgressIndicator(id = id, progress = progress, style = wideStyle, visibility = vis) },
        drawCode = "LinearProgressIndicator(id = \"upload_bar\", progress = 0f)",
    ),
    "LoadingIndicator" to indicatorEditorial(
        name = "LoadingIndicator",
        summary = "An expressive loader: a shape that morphs while it works, or fills to a fraction.",
        overview = "LoadingIndicator is the Material 3 Expressive loader. With `progress` null it keeps morphing between shapes, and with a fraction " +
            "from 0 to 1 it shows that amount. Only `color` is configurable, because the morphing polygons are not serializable and keep their " +
            "Compose defaults. It is meant for waits of a few seconds, such as a pull to refresh, where a plain spinner feels flat.\n\n" +
            "Treat it like any loader: show it when work starts, hide or complete it when work ends, and never leave it on screen without a way " +
            "out. Hiding it by `visibility` is enough, and the same patch can bring back the content that waited behind it.",
        use = listOf("A short wait where a plain spinner feels flat.", "A loader that matches the Expressive theme.", "A refresh or a first load of a screen.", "A determinate fraction on a compact area."),
        avoid = listOf("A long wait with known steps: LinearProgressIndicator with a label.", "The look must be the classic spinner: CircularProgressIndicator.", "The shape or the polygons must be customized: not serializable.", "A loader on a container: ContainedLoadingIndicator."),
        related = listOf(tileRelation("ContainedLoadingIndicator", "The same loader on a container"), tileRelation("CircularProgressIndicator", "The classic ring"), tileRelation("PullToRefresh", "Where this loader is often seen"), tileRelation("Shimmer", "A skeleton for content"), eventRelation("UpdateTiles", "Show, hide and set `progress`"), eventRelation("StartCountdownTimer", "Stand in for the work")),
        notes = listOf("Experimental in Material 3 Expressive. Only `color` and `progress` are exposed.", "The morphing polygons are not serializable and keep the Compose defaults of the form in use."),
        draw = { id, progress, vis -> LoadingIndicator(id = id, progress = progress, visibility = vis) },
        drawCode = "LoadingIndicator(id = \"loader\", progress = 0f)",
    ),
    "ContainedLoadingIndicator" to indicatorEditorial(
        name = "ContainedLoadingIndicator",
        summary = "The expressive loader drawn on a container, so it stands out on any background.",
        overview = "ContainedLoadingIndicator is LoadingIndicator placed on a container with its own color and shape: `containerColor`, `indicatorColor` " +
            "and `containerShape`. With `progress` null it is indeterminate, and with a fraction it is determinate. The container makes the loader " +
            "readable over images and busy surfaces where a bare indicator would disappear.\n\nUse it where the loader floats over content and must " +
            "be seen, and treat it like the plain loader for everything else: show it when work starts, remove it when work ends.",
        use = listOf("A loader that floats over an image or a busy surface.", "A loader that needs a tonal container to match a card.", "A refresh indicator with a distinct shape.", "A determinate fraction in a small badge."),
        avoid = listOf("The background is plain: LoadingIndicator is enough.", "A bar with a percentage: LinearProgressIndicator.", "A long wait: add a label and a way out.", "The polygons must change: not serializable."),
        related = listOf(tileRelation("LoadingIndicator", "The same loader without a container"), tileRelation("CircularProgressIndicator", "The classic ring"), tileRelation("Image", "A busy surface it floats over"), tileRelation("Box", "Stack it over content"), eventRelation("UpdateTiles", "Show, hide and set `progress`"), eventRelation("StartCountdownTimer", "Stand in for the work")),
        notes = listOf("Experimental in Material 3 Expressive. `containerColor`, `indicatorColor` and `containerShape` each keep the Compose default when null.", "The morphing polygons are not serializable and keep the Compose defaults of the form in use."),
        draw = { id, progress, vis -> ContainedLoadingIndicator(id = id, progress = progress, visibility = vis) },
        drawCode = "ContainedLoadingIndicator(id = \"loader\", progress = 0f)",
    ),
    "CircularWavyProgressIndicator" to indicatorEditorial(
        name = "CircularWavyProgressIndicator",
        summary = "A wavy ring from Material 3 Expressive, indeterminate or filling to a fraction.",
        overview = "CircularWavyProgressIndicator draws the ring as a wave. `progress` null keeps it moving and a fraction fills it. The wave can be tuned: " +
            "`amplitude` from 0 to 1, `wavelength` and `waveSpeed` in dp, `gapSize`, and the thickness of the wave and of the track. Left null, each " +
            "keeps the Compose default, which fades the wave near the ends of a determinate indicator.\n\nIt is the expressive choice for a loader " +
            "that is on screen long enough to be looked at, with the same rules as the plain ring: the server moves `progress`, and the screen " +
            "always says when the work ended.",
        use = listOf("A loader with a playful, expressive look.", "A progress ring that deserves attention.", "A determinate ring with a tuned wave.", "A hero state on a screen that waits."),
        avoid = listOf("A dense list where every row needs a loader: CircularProgressIndicator is calmer.", "A very small size: the wave needs room.", "A bar: LinearWavyProgressIndicator.", "The look must be exactly classic."),
        related = listOf(tileRelation("LinearWavyProgressIndicator", "The wavy bar"), tileRelation("CircularProgressIndicator", "The classic ring"), tileRelation("LoadingIndicator", "A morphing loader"), tileRelation("Box", "Center it on a surface"), eventRelation("UpdateTiles", "Push `progress` as work advances"), eventRelation("StartCountdownTimer", "Drive steps over time")),
        notes = listOf("Experimental in Material 3 Expressive. `amplitude` is constant over the progress, and `waveSpeed` defaults to `wavelength`, one wavelength per second.", "Widths, `gapSize`, `wavelength` and `waveSpeed` are in dp."),
        draw = { id, progress, vis -> CircularWavyProgressIndicator(id = id, progress = progress, style = { size(width = fixedHorizontally(72), height = fixedVertically(72)) }, visibility = vis) },
        drawCode = "CircularWavyProgressIndicator(id = \"wave_ring\", progress = 0f)",
    ),
    "LinearWavyProgressIndicator" to indicatorEditorial(
        name = "LinearWavyProgressIndicator",
        summary = "A wavy bar from Material 3 Expressive, indeterminate or filling to a fraction.",
        overview = "LinearWavyProgressIndicator draws the bar as a wave. `progress` null keeps it moving and a fraction fills it, with a dot at the end of " +
            "the determinate track whose size is `stopSize`. The wave is tuned with `amplitude`, `wavelength`, `waveSpeed`, `gapSize` and the " +
            "thickness of the wave and of the track, each in dp except `amplitude`, which runs from 0 to 1.\n\nIt is the expressive bar for uploads " +
            "and installs. Keep a text with the same fraction next to it, update both in one patch, and keep a way to reset or cancel, so a " +
            "stopped bar never ends as the final state.",
        use = listOf("An expressive bar for an upload or an install.", "A long wait that deserves a lively look.", "A bar with a tuned wave and gap.", "A hero loader at the top of a screen."),
        avoid = listOf("A dense list: LinearProgressIndicator is calmer.", "A very thin area: the wave needs height.", "A ring: CircularWavyProgressIndicator.", "The user edits the value: Slider."),
        related = listOf(tileRelation("CircularWavyProgressIndicator", "The wavy ring"), tileRelation("LinearProgressIndicator", "The classic bar"), tileRelation("Slider", "A bar the user edits"), tileRelation("Card", "A common home for a bar"), eventRelation("UpdateTiles", "Push `progress` as work advances"), eventRelation("StartCountdownTimer", "Drive steps over time")),
        notes = listOf("Experimental in Material 3 Expressive. `stopSize` applies only to the determinate form.", "`amplitude` is constant over the progress, and `waveSpeed` defaults to `wavelength`."),
        draw = { id, progress, vis -> LinearWavyProgressIndicator(id = id, progress = progress, style = wideStyle, visibility = vis) },
        drawCode = "LinearWavyProgressIndicator(id = \"wave_bar\", progress = 0f)",
    ),
    "HorizontalDivider" to dividerEditorial(vertical = false),
    "VerticalDivider" to dividerEditorial(vertical = true),
)

private val wideStyle: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit =
    { size(width = fillHorizontally(), height = wrapVertically()) }

private fun indicatorEditorial(
    name: String,
    summary: String,
    overview: String,
    use: List<String>,
    avoid: List<String>,
    related: List<dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation>,
    notes: List<String>,
    draw: TileSchemaBuilderScope.(id: String, progress: Float?, visibility: TileSchema.Visibility) -> Unit,
    drawCode: String,
): ShowroomEditorial {
    val spinCode = drawCode.replace("progress = 0f", "visibility = gone()").replace(Regex("id = \"\\w+\""), "id = \"spinner\"")
    val key = name.lowercase()
    val tryId = "${key}_try"
    val upId = "${key}_up"
    val upLabel = "${key}_up_label"
    val upStart = "${key}_up_start"
    val upReset = "${key}_up_reset"
    val spinId = "${key}_spin"
    val spinLabel = "${key}_spin_label"
    val spinStart = "${key}_spin_start"
    return ShowroomEditorial(
        summary = summary,
        overview = overview,
        use = use,
        avoid = avoid,
        mainDemo = {
            draw(tryId, 0.3f, visible())
            FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                Button(text = "Less", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(tryId, "progress", 0.1f)) })
                Button(text = "Half", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(tryId, "progress", 0.5f)) })
                Button(text = "Full", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(tryId, "progress", 1f)) })
                Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(tryId, "progress", 0.3f)) })
            }
        },
        useCases = listOf(
            ShowroomUseCase(
                title = "Upload that reports its steps and cannot be restarted halfway",
                scenario = "Start disables itself and Reset, sets the indicator to 25 percent and writes the label. Two countdowns stand in for the network: " +
                    "the indicator moves to 60 percent, then to 100 percent and the label says Done. Only at the end do Start and Reset " +
                    "come back, so a second tap cannot race the first run. Reset then puts the indicator and the label back at the start.",
                code = """
                    Button(
                        id = "upload_start",
                        text = "Start upload",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("upload_start", inlineTileUpdateData("enabled" to false))
                                    update("upload_reset", inlineTileUpdateData("enabled" to false))
                                    update("upload_ring", inlineTileUpdateData("progress" to 0.25f))
                                    update("upload_label", inlineTileUpdateData("text" to "Uploading, 25%"))
                                },
                                events = {
                                    StartCountdownTimer(
                                        trigger = EventTriggers.onSuccess(),
                                        timerData = seconds(initial = 2, step = 1),
                                        events = {
                                            UpdateTiles(
                                                trigger = EventTriggers.onTimeFinish(),
                                                updates = {
                                                    update("upload_ring", inlineTileUpdateData("progress" to 0.6f))
                                                    update("upload_label", inlineTileUpdateData("text" to "Uploading, 60%"))
                                                }
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    )
                    $drawCode
                """,
                demo = {
                    draw(upId, 0f, visible())
                    SimpleText(id = upLabel, text = "Ready to upload", typography = typographyBodyLarge())
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Button(
                            id = upStart,
                            text = "Start upload",
                            events = {
                                patch(
                                    EventTriggers.onClick(),
                                    FieldUpdate(upStart, "enabled", false),
                                    FieldUpdate(upReset, "enabled", false),
                                    FieldUpdate(upId, "progress", 0.25f),
                                    FieldUpdate(upLabel, "text", "Uploading, 25%"),
                                    events = {
                                        afterSeconds(EventTriggers.onSuccess(), 2) {
                                            patch(
                                                EventTriggers.onTimeFinish(),
                                                FieldUpdate(upId, "progress", 0.6f),
                                                FieldUpdate(upLabel, "text", "Uploading, 60%"),
                                                events = {
                                                    afterSeconds(EventTriggers.onSuccess(), 2) {
                                                        patch(
                                                            EventTriggers.onTimeFinish(),
                                                            FieldUpdate(upId, "progress", 1f),
                                                            FieldUpdate(upLabel, "text", "Done"),
                                                            FieldUpdate(upStart, "enabled", true),
                                                            FieldUpdate(upReset, "enabled", true)
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }
                                )
                            }
                        )
                        Button(
                            id = upReset,
                            text = "Reset",
                            buttonType = textButton(),
                            events = {
                                patch(
                                    EventTriggers.onClick(),
                                    FieldUpdate(upId, "progress", 0f),
                                    FieldUpdate(upLabel, "text", "Ready to upload")
                                )
                            }
                        )
                    }
                }
            ),
            ShowroomUseCase(
                title = "Spinner that appears with the work and disappears with it",
                scenario = "Refresh hides itself, shows the indicator and writes Loading. A countdown stands in for the request: when it ends the " +
                    "indicator is hidden again, the result line appears and Refresh is enabled. Because the spinner is shown and hidden by " +
                    "`visibility` in the same patches as the button and the text, there is no path that leaves it spinning or leaves the button " +
                    "disabled.",
                code = """
                    $spinCode
                    Button(
                        id = "refresh",
                        text = "Refresh",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("refresh", inlineTileUpdateData("enabled" to false))
                                    update("spinner", inlineTileUpdateData("visibility" to "VISIBLE"))
                                    update("refresh_label", inlineTileUpdateData("text" to "Loading"))
                                },
                                events = {
                                    StartCountdownTimer(
                                        trigger = EventTriggers.onSuccess(),
                                        timerData = seconds(initial = 2, step = 1),
                                        events = {
                                            UpdateTiles(
                                                trigger = EventTriggers.onTimeFinish(),
                                                updates = {
                                                    update("spinner", inlineTileUpdateData("visibility" to "GONE"))
                                                    update("refresh", inlineTileUpdateData("enabled" to true))
                                                    update("refresh_label", inlineTileUpdateData("text" to "Updated just now"))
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
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Button(
                            id = spinStart,
                            text = "Refresh",
                            events = {
                                patch(
                                    EventTriggers.onClick(),
                                    FieldUpdate(spinStart, "enabled", false),
                                    shown(spinId),
                                    FieldUpdate(spinLabel, "text", "Loading"),
                                    events = {
                                        afterSeconds(EventTriggers.onSuccess(), 2) {
                                            patch(
                                                EventTriggers.onTimeFinish(),
                                                hidden(spinId),
                                                FieldUpdate(spinStart, "enabled", true),
                                                FieldUpdate(spinLabel, "text", "Updated just now")
                                            )
                                        }
                                    }
                                )
                            }
                        )
                        draw(spinId, null, gone())
                    }
                    SimpleText(id = spinLabel, text = "Not refreshed yet", typography = typographyBodyLarge())
                }
            ),
        ),
        related = related,
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The tile is not clickable and fires no trigger. Everything that moves it comes from UpdateTiles patching `progress`, `visibility` or a color."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Whatever starts the work must also finish it. Hide the indicator or set it to 1 on the success path, and put the way back, a Reset or an enabled button, on every path out."),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, notes[0]),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, notes[1]),
        ),
    )
}

private fun dividerEditorial(vertical: Boolean): ShowroomEditorial {
    val name = if (vertical) "VerticalDivider" else "HorizontalDivider"
    val key = name.lowercase()
    val tryId = "${key}_try"
    val draw: TileSchemaBuilderScope.(String, Int) -> Unit = { id, thickness ->
        if (vertical) VerticalDivider(id = id, thickness = thickness) else HorizontalDivider(id = id, thickness = thickness)
    }
    val rowStyle: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit =
        { size(width = fillHorizontally(), height = fixedVertically(48)) }
    return ShowroomEditorial(
        summary = if (vertical) "A thin vertical line that separates neighbors in a row." else "A thin horizontal line that separates sections of a column.",
        overview = if (vertical) {
            "VerticalDivider draws a Material 3 line as tall as the space its parent gives it and `thickness` dp wide. The parent must have a " +
                "bounded height, such as a Row with a fixed height, or the line has no length. `thickness` null is 1 dp, 0 draws nothing, and `color` " +
                "defaults to the Material 3 divider color.\n\nIt separates items that sit side by side, such as the actions of a toolbar or the " +
                "columns of a summary. The line is only a tile, so showing or hiding the item beside it means hiding the divider too, in the same " +
                "patch, or a stray line is left behind."
        } else {
            "HorizontalDivider draws a Material 3 line as wide as the space its parent gives it and `thickness` dp tall. `thickness` null is 1 dp, " +
                "0 draws nothing, and `color` defaults to the Material 3 divider color. A `style` margin insets it from the sides, which is how " +
                "list dividers that start after an icon are made.\n\nIt separates the sections of a column. The line is only a tile, so when a " +
                "section is shown or hidden the divider that belongs to it should be shown or hidden in the same patch, or a stray line is left behind."
        },
        use = if (vertical) {
            listOf("Actions that sit side by side, such as a toolbar.", "Columns of a summary, such as a price and a rating.", "A subtle break inside a Row of fixed height.", "A divider that changes thickness or color with state.")
        } else {
            listOf("Sections of a settings list or a form.", "Rows of a list, inset with a margin.", "A break between a header and its content.", "A divider that changes thickness or color with state.")
        },
        avoid = if (vertical) {
            listOf("The Row has no bounded height: the line has no length.", "Plain spacing is enough: use padding.", "The break is between rows: HorizontalDivider.", "Many dividers in a dense row: they become noise.")
        } else {
            listOf("Spacing alone separates the items: use padding.", "The break is between items in a row: VerticalDivider.", "Every row of a short list: group related rows instead.", "A divider as decoration with no section on either side.")
        },
        mainDemo = {
            if (vertical) {
                Row(arrangement = arrangeHorizontallySpacedBy(16), style = rowStyle) {
                    SimpleText(text = "Left", typography = typographyBodyLarge())
                    draw(tryId, 1)
                    SimpleText(text = "Right", typography = typographyBodyLarge())
                }
            } else {
                Column {
                    SimpleText(text = "Above", typography = typographyBodyLarge())
                    draw(tryId, 1)
                    SimpleText(text = "Below", typography = typographyBodyLarge())
                }
            }
            FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                Button(text = "1 dp", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(tryId, "thickness", 1)) })
                Button(text = "4 dp", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(tryId, "thickness", 4)) })
                Button(text = "8 dp", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(tryId, "thickness", 8)) })
                Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(tryId, "thickness", 1)) })
            }
        },
        useCases = listOf(
            ShowroomUseCase(
                title = if (vertical) "Toolbar whose separator leaves with its action" else "Details section whose divider leaves with it",
                scenario = if (vertical) {
                    "A toolbar has Share, a divider and Save. Hide Save removes the button and its divider together, and Show Save brings both back, so " +
                        "there is never a separator with nothing beside it. Reset restores the full toolbar."
                } else {
                    "A card has a summary, a divider and a Details block. Hide details removes the block and its divider in one patch, and Show details " +
                        "restores both. The summary never ends with a line under it that points at nothing, and Reset restores the open state."
                },
                code = if (vertical) {
                    """
                    Row(style = { size(width = fillHorizontally(), height = fixedVertically(48)) }) {
                        Button(text = "Share", buttonType = textButton())
                        VerticalDivider(id = "tool_divider")
                        Button(id = "tool_save", text = "Save", buttonType = textButton())
                    }
                    Button(
                        text = "Hide Save",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("tool_save", inlineTileUpdateData("visibility" to "GONE"))
                                    update("tool_divider", inlineTileUpdateData("visibility" to "GONE"))
                                }
                            )
                        }
                    )
                    """
                } else {
                    """
                    Column {
                        SimpleText(text = "Order summary")
                        HorizontalDivider(id = "details_divider")
                        SimpleText(id = "details_block", text = "Two items, free shipping")
                    }
                    Button(
                        text = "Hide details",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("details_block", inlineTileUpdateData("visibility" to "GONE"))
                                    update("details_divider", inlineTileUpdateData("visibility" to "GONE"))
                                }
                            )
                        }
                    )
                    """
                },
                demo = {
                    val a = "${key}_a"
                    val b = "${key}_b"
                    val d = "${key}_d"
                    if (vertical) {
                        Row(arrangement = arrangeHorizontallySpacedBy(8), style = rowStyle) {
                            Button(text = "Share", buttonType = textButton(), events = { toast(EventTriggers.onClick(), "Shared") })
                            VerticalDivider(id = d)
                            Button(id = b, text = "Save", buttonType = textButton(), events = { toast(EventTriggers.onClick(), "Saved") })
                        }
                    } else {
                        Column {
                            SimpleText(text = "Order summary", typography = typographyBodyLarge())
                            HorizontalDivider(id = d)
                            SimpleText(id = b, text = "Two items, free shipping", typography = typographyBodyLarge())
                        }
                    }
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Button(
                            id = a,
                            text = if (vertical) "Hide Save" else "Hide details",
                            buttonType = outlinedButton(),
                            events = { patch(EventTriggers.onClick(), hidden(b), hidden(d)) }
                        )
                        Button(
                            text = if (vertical) "Show Save" else "Show details",
                            buttonType = textButton(),
                            events = { patch(EventTriggers.onClick(), shown(b), shown(d)) }
                        )
                    }
                }
            ),
            ShowroomUseCase(
                title = "Divider that marks a state",
                scenario = "A form shows a line between its fields. When the form has an error the line becomes thicker, and when it is fixed " +
                    "or Reset is pressed it goes back to 1 dp. The thickness is part of the state, so both paths write it.",
                code = """
                    HorizontalDivider(id = "form_divider", thickness = 1)
                    Button(
                        text = "Mark error",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = { update("form_divider", inlineTileUpdateData("thickness" to 4)) }
                            )
                        }
                    )
                """,
                demo = {
                    val d = "${key}_state"
                    if (vertical) {
                        Row(arrangement = arrangeHorizontallySpacedBy(16), style = rowStyle) {
                            SimpleText(text = "Valid", typography = typographyBodyLarge())
                            draw(d, 1)
                            SimpleText(text = "Pending", typography = typographyBodyLarge())
                        }
                    } else {
                        Column {
                            SimpleText(text = "Email", typography = typographyBodyLarge())
                            draw(d, 1)
                            SimpleText(text = "Password", typography = typographyBodyLarge())
                        }
                    }
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Button(text = "Mark error", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(d, "thickness", 4)) })
                        Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(d, "thickness", 1)) })
                    }
                }
            ),
        ),
        related = listOf(
            tileRelation(if (vertical) "HorizontalDivider" else "VerticalDivider", if (vertical) "The same line across a column" else "The same line between neighbors"),
            tileRelation("Row", "Needs a bounded height for a vertical line"),
            tileRelation("Column", "Where horizontal lines separate sections"),
            tileRelation("ListItem", "Rows that often need dividers"),
            eventRelation("UpdateTiles", "Change `thickness` or `visibility`"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The tile is not clickable and fires no trigger. `thickness` null is 1 dp, and 0 draws no line."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A divider is a tile of its own. Hide it in the same patch as the content it belongs to, or a lonely line stays on screen."),
            ShowroomCalloutContent(
                ShowroomCalloutKind.TIP,
                if (vertical) "It needs a parent of bounded height, such as a Row with a fixed height, to have a length." else "A `style` margin insets the line from the sides, which is how a list divider starts after the icon."
            ),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "There is no Spacer tile: an empty Box with a size or a weight does the same job."),
        ),
    )
}

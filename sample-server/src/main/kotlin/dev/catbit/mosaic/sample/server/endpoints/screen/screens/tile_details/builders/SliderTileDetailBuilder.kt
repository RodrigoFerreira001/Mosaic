package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.style.floatRange
import dev.catbit.mosaic.server.builder.style.sliderColors
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Slider

object SliderTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Slider"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 slider that lets the user pick a single number. The thumb follows the " +
                    "finger on the client with no round trip, OnValueChanged fires on every change with the new " +
                    "value, and OnValueChangeFinished fires once when the user lets go.",
            code = """
                Slider(
                    id = "volume",
                    value = 40f,
                    valueRange = floatRange(0f, 100f),
                    steps = 9,
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onValueChangeFinished(), message = "Saved")
                    },
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
                """,
            related = listOf(
            tileRelation("RangeSlider"),
            tileRelation("Switch"),
            tileRelation("LinearProgressIndicator"),
            ),
            variations = {
                ShowroomSubheading("value")
                ShowroomDemoCard(title = "A continuous slider over 0 to 1, started at 0.4") {
                    Slider(value = 0.4f, style = { size(width = fillHorizontally(), height = wrapVertically()) })
                }

                ShowroomSubheading("valueRange")
                ShowroomDemoCard(title = "floatRange(0f, 100f) with the thumb at 25") {
                    Slider(value = 25f, valueRange = floatRange(0f, 100f), style = { size(width = fillHorizontally(), height = wrapVertically()) })
                }

                ShowroomSubheading("steps")
                ShowroomDemoCard(title = "steps = 9 gives ten stops the thumb snaps to") {
                    Slider(value = 0.5f, steps = 9, style = { size(width = fillHorizontally(), height = wrapVertically()) })
                }

                ShowroomSubheading("colors")
                ShowroomNote("Each color set replaces the matching color of SliderDefaults.colors(); every color left out keeps the Material 3 default.")
                ShowroomDemoCard(title = "thumbColor and activeTrackColor") {
                    Slider(
                        value = 0.6f,
                        colors = sliderColors(
                            thumbColor = color(themeColorTertiary()),
                            activeTrackColor = color(themeColorTertiary())
                        ),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    )
                }

                ShowroomSubheading("enabled")
                ShowroomDemoCard(title = "enabled = false ignores touch and fires nothing") {
                    Slider(
                        value = 0.5f,
                        enabled = false,
                        colors = sliderColors(disabledThumbColor = color(themeColorError())),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    )
                }

                ShowroomSubheading("Triggers")
                ShowroomDemoCard(title = "OnValueChangeFinished shows a snackbar when you let go") {
                    Slider(
                        value = 0.3f,
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onValueChangeFinished(), message = "Value committed")
                        },
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    )
                }
                ShowroomNote(
                    "OnValueChanged fires on every drag step, so use OnValueChangeFinished for anything costly. Both " +
                        "carry the value as incoming data, and the current value can be read by id with GetData."
                )

            
            }
        )
    }
}

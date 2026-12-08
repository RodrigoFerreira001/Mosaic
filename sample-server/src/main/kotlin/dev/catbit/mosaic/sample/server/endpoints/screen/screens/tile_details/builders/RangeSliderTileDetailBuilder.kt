package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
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
import dev.catbit.mosaic.server.builder.tile.builders.inputs.RangeSlider

object RangeSliderTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "RangeSlider"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 range slider with two thumbs that lets the user pick a start and an " +
                    "end. It moves on the client with no round trip, and fires OnValueChanged and " +
                    "OnValueChangeFinished with the range as a list of two numbers, start first."
            )

            ShowroomSectionTitle("value")
            ShowroomDemoCard(title = "floatRange(0.2f, 0.8f) over the default 0 to 1") {
                RangeSlider(value = floatRange(0.2f, 0.8f), style = { size(width = fillHorizontally(), height = wrapVertically()) })
            }

            ShowroomSectionTitle("valueRange")
            ShowroomDemoCard(title = "A price range from 20 to 80 over 0 to 100") {
                RangeSlider(value = floatRange(20f, 80f), valueRange = floatRange(0f, 100f), style = { size(width = fillHorizontally(), height = wrapVertically()) })
            }

            ShowroomSectionTitle("steps")
            ShowroomDemoCard(title = "steps = 9 over 0 to 100 snaps both thumbs to ten stops") {
                RangeSlider(
                    value = floatRange(20f, 70f),
                    valueRange = floatRange(0f, 100f),
                    steps = 9,
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
            }

            ShowroomSectionTitle("colors")
            ShowroomDemoCard(title = "thumbColor and activeTrackColor") {
                RangeSlider(
                    value = floatRange(0.3f, 0.6f),
                    colors = sliderColors(
                        thumbColor = color(themeColorTertiary()),
                        activeTrackColor = color(themeColorTertiary())
                    ),
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
            }

            ShowroomSectionTitle("enabled")
            ShowroomDemoCard(title = "enabled = false ignores touch and fires nothing") {
                RangeSlider(
                    value = floatRange(0.3f, 0.6f),
                    enabled = false,
                    colors = sliderColors(disabledThumbColor = color(themeColorError())),
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
            }

            ShowroomSectionTitle("Triggers")
            ShowroomDemoCard(title = "OnValueChangeFinished shows a snackbar when you let go of a thumb") {
                RangeSlider(
                    value = floatRange(0.25f, 0.75f),
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onValueChangeFinished(), message = "Range committed")
                    },
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
            }
            ShowroomNote(
                "The incoming data of both triggers, and the value GetData reads by id, is the list [start, end]. " +
                    "A start above the end is swapped, and a valueRange whose start is not below its end falls back to 0 to 1."
            )

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                RangeSlider(
                    id = "price",
                    value = floatRange(20f, 80f),
                    valueRange = floatRange(0f, 100f),
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onValueChangeFinished(), message = "Saved")
                    },
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
                """
            )

            ShowroomRelated(
                names = listOf("Slider", "Switch", "LinearProgressIndicator"),
                destination = "tileDetails"
            )
        }
    }
}

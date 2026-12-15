package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceVariant
import dev.catbit.mosaic.server.builder.style.blendModeMultiply
import dev.catbit.mosaic.server.builder.style.colorMatrixFilter
import dev.catbit.mosaic.server.builder.style.colorPainter
import dev.catbit.mosaic.server.builder.style.filterQualityHigh
import dev.catbit.mosaic.server.builder.style.filterQualityNone
import dev.catbit.mosaic.server.builder.style.lightingColorFilter
import dev.catbit.mosaic.server.builder.style.resourcePainter
import dev.catbit.mosaic.server.builder.style.tintColorFilter
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHigh
import dev.catbit.mosaic.server.builder.placement.alignToBottomEnd
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignToTopStart
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.image.Image
import dev.catbit.mosaic.server.builder.tile.builders.image.imageCropContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageFillBoundsContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageFillHeightContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageFillWidthContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageFitContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageInsideContentScale
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyLabelMedium

object ImageTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Image"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A static image from a drawable already bundled in the app, resolved by " +
                    "resourceName via DrawableResourcesHolder. Use it for images that already ship inside the " +
                    "app (splash, logo, illustrations) — unlike AsyncImage, it makes no network request. This " +
                    "sample-client registers \"mosaic_logo\" for real (mapOf(\"mosaic_logo\" to " +
                    "Res.drawable.ic_mosaic_logo) in App.kt), so every demo below renders the actual framework " +
                    "logo, exactly as it would in production.",
            code = """
                Image(
                    id = "logo",
                    resourceName = "mosaic_logo",
                    contentScale = imageFitContentScale(),
                    contentDescription = "App logo"
                )
                """,
            related = listOf(
            tileRelation("AsyncImage"),
            tileRelation("Icon"),
            ),
            variations = {
                ShowroomSubheading("contentScale — all 6 values")
                ShowroomDemoCard(title = "Same wide, short box (220×110) — the crop/fit differences are only visible off-square") {
                    FlowRow(
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        horizontalArrangement = arrangeHorizontallySpacedBy(16),
                        verticalArrangement = arrangeVerticallySpacedBy(16)
                    ) {
                        listOf(
                            "CROP" to imageCropContentScale(),
                            "FIT" to imageFitContentScale(),
                            "FILL_HEIGHT" to imageFillHeightContentScale(),
                            "FILL_WIDTH" to imageFillWidthContentScale(),
                            "INSIDE" to imageInsideContentScale(),
                            "FILL_BOUNDS" to imageFillBoundsContentScale()
                        ).forEach { (label, scale) ->
                            Column(arrangement = arrangeVerticallySpacedBy(6)) {
                                SimpleText(text = label, typography = typographyLabelMedium())
                                Box(
                                    style = {
                                        size(width = fixedHorizontally(220), height = fixedVertically(110))
                                        clip(roundedCornerShape(all = 12))
                                        background(color(themeColorSurfaceContainerHigh()))
                                    }
                                ) {
                                    Image(
                                        resourceName = "mosaic_logo",
                                        contentScale = scale,
                                        contentDescription = "Mosaic logo, $label",
                                        style = { size(width = fillHorizontally(), height = fillVertically()) }
                                    )
                                }
                            }
                        }
                    }
                }

                ShowroomSubheading("alpha — opacity from 0f to 1f")
                ShowroomDemoCard(title = "1.0, 0.6, 0.25") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16)) {
                        listOf(1.0f, 0.6f, 0.25f).forEach { alphaValue ->
                            Column(arrangement = arrangeVerticallySpacedBy(6)) {
                                SimpleText(text = "alpha = $alphaValue", typography = typographyLabelMedium())
                                Box(
                                    style = {
                                        size(width = fixedHorizontally(120), height = fixedVertically(80))
                                        clip(roundedCornerShape(all = 12))
                                        background(color(themeColorSurfaceContainerHigh()))
                                    }
                                ) {
                                    Image(
                                        resourceName = "mosaic_logo",
                                        contentScale = imageFitContentScale(),
                                        alpha = alphaValue,
                                        style = { size(width = fillHorizontally(), height = fillVertically()) }
                                    )
                                }
                            }
                        }
                    }
                }

                ShowroomSubheading("alignment — position within bounds, using imageInsideContentScale so it doesn't fill the box")
                ShowroomDemoCard(title = "topStart, center, bottomEnd") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16)) {
                        listOf(
                            "alignToTopStart()" to alignToTopStart(),
                            "alignToCenter()" to alignToCenter(),
                            "alignToBottomEnd()" to alignToBottomEnd()
                        ).forEach { (label, alignmentValue) ->
                            Column(arrangement = arrangeVerticallySpacedBy(6)) {
                                SimpleText(text = label, typography = typographyLabelMedium())
                                Box(
                                    style = {
                                        size(width = fixedHorizontally(140), height = fixedVertically(100))
                                        clip(roundedCornerShape(all = 12))
                                        background(color(themeColorSurfaceContainerHigh()))
                                    }
                                ) {
                                    Image(
                                        resourceName = "mosaic_logo",
                                        contentScale = imageInsideContentScale(),
                                        alignment = alignmentValue,
                                        style = {
                                            size(width = fillHorizontally(), height = fillVertically())
                                            padding(horizontal = 8, vertical = 8)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                ShowroomSubheading("Tappable — OnClick and OnLongPress")
                ShowroomNote("A tile is tappable only when it declares an event for the trigger; one with neither has no click target. Tap it, then press and hold it, and watch the status.")
                ShowroomDemoCard(title = "One tile, an event per trigger, a status that follows") {
                    Column(arrangement = arrangeVerticallySpacedBy(12)) {
                        Image(
                            id = "image_tap",
                            resourceName = "mosaic_logo",
                            contentDescription = "Mosaic logo",
                            style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = {
                                        update(tileId = "image_tap_status", updateData = inlineTileUpdateData("text" to "Tapped"))
                                    }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onLongPress(),
                                    updates = {
                                        update(tileId = "image_tap_status", updateData = inlineTileUpdateData("text" to "Long pressed"))
                                    }
                                )
                            }
                        )
                        SimpleText(id = "image_tap_status", text = "Nothing yet")
                    }
                }

                ShowroomSubheading("colorFilter — tint, color matrix and lighting")
                ShowroomNote("A filter applied to the pixels the image draws. A tint with no blend mode is SRC_IN: the opaque pixels take the color. A color matrix has exactly 20 values. Left out, the image is drawn unchanged.")
                ShowroomDemoCard(title = "The same image through every kind of filter") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "no filter", typography = typographyLabelMedium())
                            Image(resourceName = "mosaic_logo", style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) })
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "tintColorFilter(primary)", typography = typographyLabelMedium())
                            Image(
                                resourceName = "mosaic_logo",
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                colorFilter = tintColorFilter(color(themeColorPrimary()))
                            )
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "tint + blendModeMultiply()", typography = typographyLabelMedium())
                            Image(
                                resourceName = "mosaic_logo",
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                colorFilter = tintColorFilter(color(themeColorTertiary()), blendModeMultiply())
                            )
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "colorMatrixFilter(grayscale)", typography = typographyLabelMedium())
                            Image(
                                resourceName = "mosaic_logo",
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                colorFilter = colorMatrixFilter(listOf(
                                    0.33f, 0.33f, 0.33f, 0f, 0f,
                                    0.33f, 0.33f, 0.33f, 0f, 0f,
                                    0.33f, 0.33f, 0.33f, 0f, 0f,
                                    0f, 0f, 0f, 1f, 0f
                                ))
                            )
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "lightingColorFilter(black, error)", typography = typographyLabelMedium())
                            Image(
                                resourceName = "mosaic_logo",
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                colorFilter = lightingColorFilter(multiply = color("#000000"), add = color(themeColorError()))
                            )
                        }
                    }
                }

                ShowroomSubheading("Registering a drawable (client-side, once)")
                ShowroomCode(
                    """
                    // sample-client/.../App.kt
                    MosaicApplication(
                        dependencyInjectionConfig = mosaicDependencyInjectionConfig(
                            drawableResources = mapOf(
                                "mosaic_logo" to Res.drawable.ic_mosaic_logo
                            )
                        ),
                        ...
                    )
                    """
                )

            
            }
        )
    }
}

package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.AsyncImageTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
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
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.image.AsyncImage
import dev.catbit.mosaic.server.builder.tile.builders.image.urlImageModel
import dev.catbit.mosaic.server.builder.tile.builders.image.cropContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.fillBoundsContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.fillHeightContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.fillWidthContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.fitContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.insideContentScale
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyLabelMedium

object AsyncImageTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "AsyncImage"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "An image loaded via Coil 3 from a URL, raw bytes, or base64 — for avatars, " +
                    "product photos, banners. model accepts three forms: Model.Url(url) for remote images, " +
                    "Model.ArrayOfBytes(bytes) and Model.Base64(string) for images already available on the " +
                    "server. It fires OnAsyncImageLoadStart/Success/Failure on every load-state change " +
                    "(including reloads if model changes), so you can react with a Shimmer while it loads. " +
                    "With no placeholder or error painter set, nothing is drawn while loading or on failure — set them, or render a Shimmer yourself.",
            code = """
                AsyncImage(
                    id = "avatar",
                    model = AsyncImageTileSchema.Model.Url(user.avatarUrl),
                    contentScale = cropContentScale(),
                    contentDescription = "${'$'}{user.name} avatar",
                    style = {
                        size(width = fixedHorizontally(48), height = fixedVertically(48))
                        clip(roundedCornerShape(all = 24))
                    }
                )
                """,
            related = listOf(
            tileRelation("Image"),
            tileRelation("Icon"),
            tileRelation("Shimmer"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo — real load-state triggers")
                ShowroomDemoCard(title = "Reload the page to see the status flip from \"Loading...\" to \"Loaded\" for real") {
                    AsyncImage(
                        id = "async_image_demo",
                        model = AsyncImageTileSchema.Model.Url(
                            "https://picsum.photos/id/237/400/400"
                        ),
                        contentDescription = "AsyncImage demo image",
                        contentScale = cropContentScale(),
                        style = {
                            size(width = fillHorizontally(max = 480), height = fixedVertically(200))
                            clip(roundedCornerShape(all = 16))
                        },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onAsyncImageLoadStart(),
                                updates = { update(tileId = "async_image_demo_status", updateData = inlineTileUpdateData("text" to "Status: loading...")) }
                            )
                            UpdateTiles(
                                trigger = EventTriggers.onAsyncImageLoadSuccess(),
                                updates = { update(tileId = "async_image_demo_status", updateData = inlineTileUpdateData("text" to "Status: loaded successfully")) }
                            )
                            UpdateTiles(
                                trigger = EventTriggers.onAsyncImageLoadFailure(),
                                updates = { update(tileId = "async_image_demo_status", updateData = inlineTileUpdateData("text" to "Status: failed to load")) }
                            )
                        }
                    )
                    SimpleText(id = "async_image_demo_status", text = "Status: loading...", color = color(themeColorOnSurfaceVariant()))
                }

                ShowroomSubheading("OnAsyncImageLoadFailure — a real, honest failure")
                ShowroomDemoCard(title = "Points at a real, reachable SVG — Coil has no SVG decoder registered in this client, so it fails to decode") {
                    AsyncImage(
                        id = "async_image_failure_demo",
                        model = AsyncImageTileSchema.Model.Url("https://icon.icepanel.io/Technology/svg/Kotlin.svg"),
                        contentDescription = "Broken image demo",
                        contentScale = cropContentScale(),
                        style = { size(width = fixedHorizontally(160), height = fixedVertically(100)); clip(roundedCornerShape(all = 12)) },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onAsyncImageLoadFailure(),
                                updates = { update(tileId = "async_image_failure_status", updateData = inlineTileUpdateData("text" to "Failed — this one sets no error painter, so it stays empty")) }
                            )
                        }
                    )
                    SimpleText(id = "async_image_failure_status", text = "Waiting for the request to fail...", color = color(themeColorOnSurfaceVariant()))
                }

                ShowroomSubheading("contentScale — all 6 values")
                ShowroomDemoCard(title = "Same 220×110 box, same square source image — the crop/fit differences show because the aspect ratios differ") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(16)) {
                        listOf(
                            "cropContentScale()" to cropContentScale(),
                            "fitContentScale()" to fitContentScale(),
                            "fillHeightContentScale()" to fillHeightContentScale(),
                            "fillWidthContentScale()" to fillWidthContentScale(),
                            "insideContentScale()" to insideContentScale(),
                            "fillBoundsContentScale()" to fillBoundsContentScale()
                        ).forEach { (label, scale) ->
                            Column(arrangement = arrangeVerticallySpacedBy(6)) {
                                SimpleText(text = label, typography = typographyLabelMedium())
                                AsyncImage(
                                    model = AsyncImageTileSchema.Model.Url(
                                        "https://picsum.photos/id/10/400/400"
                                    ),
                                    contentScale = scale,
                                    style = {
                                        size(width = fixedHorizontally(220), height = fixedVertically(110))
                                        clip(roundedCornerShape(all = 12))
                                    }
                                )
                            }
                        }
                    }
                }

                ShowroomSubheading("Tappable — OnClick and OnLongPress")
                ShowroomNote("A tile is tappable only when it declares an event for the trigger; one with neither has no click target. Tap it, then press and hold it, and watch the status.")
                ShowroomDemoCard(title = "One tile, an event per trigger, a status that follows") {
                    Column(arrangement = arrangeVerticallySpacedBy(12)) {
                        AsyncImage(
                            id = "async_image_tap",
                            model = urlImageModel("https://picsum.photos/id/237/200/200"),
                            contentDescription = "A dog",
                            style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = {
                                        update(tileId = "async_image_tap_status", updateData = inlineTileUpdateData("text" to "Tapped"))
                                    }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onLongPress(),
                                    updates = {
                                        update(tileId = "async_image_tap_status", updateData = inlineTileUpdateData("text" to "Long pressed"))
                                    }
                                )
                            }
                        )
                        SimpleText(id = "async_image_tap_status", text = "Nothing yet")
                    }
                }

                ShowroomSubheading("colorFilter — tint, color matrix and lighting")
                ShowroomNote("A filter applied to the pixels the image draws. A tint with no blend mode is SRC_IN: the opaque pixels take the color. A color matrix has exactly 20 values. Left out, the image is drawn unchanged.")
                ShowroomDemoCard(title = "The same image through every kind of filter") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "no filter", typography = typographyLabelMedium())
                            AsyncImage(model = urlImageModel("https://picsum.photos/id/237/200/200"), style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) })
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "tintColorFilter(primary)", typography = typographyLabelMedium())
                            AsyncImage(
                                model = urlImageModel("https://picsum.photos/id/237/200/200"),
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                colorFilter = tintColorFilter(color(themeColorPrimary()))
                            )
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "tint + blendModeMultiply()", typography = typographyLabelMedium())
                            AsyncImage(
                                model = urlImageModel("https://picsum.photos/id/237/200/200"),
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                colorFilter = tintColorFilter(color(themeColorTertiary()), blendModeMultiply())
                            )
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "colorMatrixFilter(grayscale)", typography = typographyLabelMedium())
                            AsyncImage(
                                model = urlImageModel("https://picsum.photos/id/237/200/200"),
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
                            AsyncImage(
                                model = urlImageModel("https://picsum.photos/id/237/200/200"),
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                colorFilter = lightingColorFilter(multiply = color("#000000"), add = color(themeColorError()))
                            )
                        }
                    }
                }

                ShowroomSubheading("placeholder, error and fallback")
                ShowroomNote("Each is a drawable of the client (resourcePainter) or a solid color (colorPainter). The placeholder shows while loading, the error when loading fails (the failure trigger still fires), and the fallback when the model is empty; a fallback left out uses the error painter. A base64 string that is not valid is a load that fails, so it shows the error too.")
                ShowroomDemoCard(title = "A color placeholder, an error image, and an empty model with a fallback") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "placeholder (colorPainter)", typography = typographyLabelMedium())
                            AsyncImage(
                                model = urlImageModel("https://picsum.photos/id/10/400/400?delay=3000"),
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                placeholder = colorPainter(color(themeColorSurfaceVariant()))
                            )
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "error (resourcePainter)", typography = typographyLabelMedium())
                            AsyncImage(
                                model = urlImageModel("https://invalid.invalid/none.png"),
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                error = resourcePainter("mosaic_logo")
                            )
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "fallback for an empty model", typography = typographyLabelMedium())
                            AsyncImage(
                                model = urlImageModel(""),
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                error = colorPainter(color(themeColorError())),
                                fallback = resourcePainter("mosaic_logo")
                            )
                        }
                    }
                }

                ShowroomSubheading("filterQuality")
                ShowroomNote("The resampling quality when the image is drawn at another size. Left out, it is low, the Coil default.")
                ShowroomDemoCard(title = "A small image scaled up, with the lowest and the highest quality") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "filterQualityNone()", typography = typographyLabelMedium())
                            AsyncImage(
                                model = urlImageModel("https://picsum.photos/id/237/24/24"),
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                filterQuality = filterQualityNone()
                            )
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            SimpleText(text = "filterQualityHigh()", typography = typographyLabelMedium())
                            AsyncImage(
                                model = urlImageModel("https://picsum.photos/id/237/24/24"),
                                style = { size(width = fixedHorizontally(96), height = fixedVertically(96)) },
                                filterQuality = filterQualityHigh()
                            )
                        }
                    }
                }

            
            }
        )
    }
}

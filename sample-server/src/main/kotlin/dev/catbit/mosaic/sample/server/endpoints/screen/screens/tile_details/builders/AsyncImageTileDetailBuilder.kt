package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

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
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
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
        ShowroomScaffold {
            ShowroomHero(
                description = "An image loaded via Coil 3 from a URL, raw bytes, or base64 — for avatars, " +
                    "product photos, banners. model accepts three forms: Model.Url(url) for remote images, " +
                    "Model.ArrayOfBytes(bytes) and Model.Base64(string) for images already available on the " +
                    "server. It fires OnAsyncImageLoadStart/Success/Failure on every load-state change " +
                    "(including reloads if model changes), so you can react with a Shimmer while it loads. " +
                    "There's no built-in placeholder or error image — you render those yourself."
            )

            ShowroomSectionTitle("Interactive demo — real load-state triggers")
            ShowroomDemoCard(title = "Reload the page to see the status flip from \"Loading...\" to \"Loaded\" for real") {
                AsyncImage(
                    id = "async_image_demo",
                    model = AsyncImageTileSchema.Model.Url(
                        "https://kotlinlang.org/docs/images/mascot-in-action.png"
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

            ShowroomSectionTitle("OnAsyncImageLoadFailure — a real, honest failure")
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
                            updates = { update(tileId = "async_image_failure_status", updateData = inlineTileUpdateData("text" to "Failed — no built-in error image, this is empty on purpose")) }
                        )
                    }
                )
                SimpleText(id = "async_image_failure_status", text = "Waiting for the request to fail...", color = color(themeColorOnSurfaceVariant()))
            }

            ShowroomSectionTitle("contentScale — all 6 values")
            ShowroomDemoCard(title = "Same 220×110 box, same wide banner source image — the crop/fit differences are obvious off-square") {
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
                                    "https://blog.jetbrains.com/wp-content/uploads/2023/04/DSGN-16174-Blog-post-banner-and-promo-materials-for-post-about-Kotlin-mascot_3.png"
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

            ShowroomSectionTitle("Tappable — OnClick and OnLongPress")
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

            ShowroomSectionTitle("colorFilter — tint, color matrix and lighting")
            ShowroomNote("A filter applied to the pixels the image draws. A tint with no blend mode is SRC_IN: the opaque pixels take the color. A color matrix has exactly 20 values. Left out, the image is drawn unchanged.")
            ShowroomDemoCard(title = "The same image through every kind of filter") {
                Row(arrangement = arrangeHorizontallySpacedBy(16)) {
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

            ShowroomSectionTitle("placeholder, error and fallback")
            ShowroomNote("Each is a drawable of the client (resourcePainter) or a solid color (colorPainter). The placeholder shows while loading, the error when loading fails (the failure trigger still fires), and the fallback when the model is empty; a fallback left out uses the error painter.")
            ShowroomDemoCard(title = "A color placeholder, an error image, and an empty model with a fallback") {
                Row(arrangement = arrangeHorizontallySpacedBy(16)) {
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

            ShowroomSectionTitle("filterQuality")
            ShowroomNote("The resampling quality when the image is drawn at another size. Left out, it is low, the Coil default.")
            ShowroomDemoCard(title = "A small image scaled up, with the lowest and the highest quality") {
                Row(arrangement = arrangeHorizontallySpacedBy(16)) {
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

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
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
                """
            )

            ShowroomSectionTitle("Placeholder with Shimmer while loading")
            ShowroomCode(
                """
                Box {
                    Shimmer { CircularProgressIndicator() } // see OnAsyncImageLoadStart/Success event
                    AsyncImage(
                        model = AsyncImageTileSchema.Model.Url(url),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onAsyncImageLoadSuccess(),
                                updates = { update("shimmer", inlineTileUpdateData("visibility" to "GONE")) }
                            )
                        }
                    )
                }
                """,
                id = "async_image_shimmer_snippet"
            )

            ShowroomRelated(
                names = listOf("Image", "Icon", "Shimmer"),
                destination = "tileDetails"
            )
        }
    }
}

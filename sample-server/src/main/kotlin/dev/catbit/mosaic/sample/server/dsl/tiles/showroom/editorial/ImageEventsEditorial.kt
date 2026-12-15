package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme
import dev.catbit.mosaic.core.data.schemas.event.events.image.ImageResizeOptions
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.BuildConfig
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.TransformData
import dev.catbit.mosaic.server.builder.event.builders.file.DeleteFiles
import dev.catbit.mosaic.server.builder.event.builders.file.GetFile
import dev.catbit.mosaic.server.builder.event.builders.file.SaveFile
import dev.catbit.mosaic.server.builder.event.builders.file.multipleFiles
import dev.catbit.mosaic.server.builder.event.builders.file.platformFile
import dev.catbit.mosaic.server.builder.event.builders.image.GetImageFromGallery
import dev.catbit.mosaic.server.builder.event.builders.image.TakePicture
import dev.catbit.mosaic.server.builder.event.builders.image.byQuality
import dev.catbit.mosaic.server.builder.event.builders.image.byTargetSize
import dev.catbit.mosaic.server.builder.event.builders.image.galleryArrayOfBytes
import dev.catbit.mosaic.server.builder.event.builders.image.galleryBase64
import dev.catbit.mosaic.server.builder.event.builders.image.imageResizeOptions
import dev.catbit.mosaic.server.builder.event.builders.image.pictureArrayOfBytes
import dev.catbit.mosaic.server.builder.event.builders.image.pictureBase64
import dev.catbit.mosaic.server.builder.event.builders.networking.UploadFile
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.incomingTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.image.AsyncImage
import dev.catbit.mosaic.server.builder.tile.builders.image.base64ImageModel
import dev.catbit.mosaic.server.builder.tile.builders.image.fitContentScale

internal fun imageEventsEditorial() = mapOf(
    "TakePicture" to imageEditorial(ImageSource.Camera),
    "GetImageFromGallery" to imageEditorial(ImageSource.Gallery),
)

private enum class ImageSource(val event: String) {
    Camera("TakePicture"),
    Gallery("GetImageFromGallery"),
}

private fun EventSchemaBuilderScope.capture(
    source: ImageSource,
    compression: CompressionScheme? = null,
    resize: ImageResizeOptions? = null,
    asBase64: Boolean = false,
    events: EventSchemaBuilderScope.() -> Unit,
) {
    when (source) {
        ImageSource.Camera -> TakePicture(
            trigger = EventTriggers.onClick(),
            compression = compression,
            resize = resize,
            outputType = if (asBase64) pictureBase64() else pictureArrayOfBytes(),
            events = events
        )
        ImageSource.Gallery -> GetImageFromGallery(
            trigger = EventTriggers.onClick(),
            compression = compression,
            resize = resize,
            outputType = if (asBase64) galleryBase64() else galleryArrayOfBytes(),
            events = events
        )
    }
}

private fun imageFile(prefix: String) = "fs_demo/img_$prefix.bin"

private fun EventSchemaBuilderScope.cancelledAndFailed(prefix: String, label: String) {
    setText(EventTriggers.onCancelled(), "${prefix}_result", "$label · onCancelled, no picture")
    setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "$label · onFailure · <||>")
}

private fun EventSchemaBuilderScope.measured(
    source: ImageSource,
    prefix: String,
    label: String,
    compression: CompressionScheme? = null,
    resize: ImageResizeOptions? = null,
) {
    val file = imageFile(prefix)
    capture(source, compression, resize) {
        SaveFile(
            trigger = EventTriggers.onSuccess(),
            fileName = file,
            overrideIfExists = true,
            events = {
                GetFile(
                    trigger = EventTriggers.onSuccess(),
                    fileName = file,
                    outputType = platformFile(),
                    events = {
                        UploadFile(
                            trigger = EventTriggers.onSuccess(),
                            url = BuildConfig.BASE_URL + "/upload-sink",
                            events = {
                                setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", "$label · <|receivedBytes|> bytes")
                                setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "$label · UploadFile onFailure · <||>")
                            }
                        )
                        setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "$label · GetFile onFailure · <||>")
                    }
                )
                setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "$label · SaveFile onFailure · <||>")
            }
        )
        cancelledAndFailed(prefix, label)
    }
}

private fun EventSchemaBuilderScope.shown(
    source: ImageSource,
    prefix: String,
    label: String,
    compression: CompressionScheme? = null,
    resize: ImageResizeOptions? = null,
) {
    capture(source, compression, resize, asBase64 = true) {
        TransformData(
            trigger = EventTriggers.onSuccess(),
            template = mapOf("model" to mapOf("type" to "Base64", "base64" to "<||>")),
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update("${prefix}_img", incomingTileUpdateData()) }
                )
                setText(EventTriggers.onSuccess(), "${prefix}_result", "$label · onSuccess, the picture is shown below")
            }
        )
        cancelledAndFailed(prefix, label)
    }
}

private fun TileSchemaBuilderScope.slot(prefix: String) {
    AsyncImage(
        id = "${prefix}_img",
        model = base64ImageModel(""),
        contentDescription = "The picture that came back",
        contentScale = fitContentScale(),
        style = { size(width = fixedHorizontally(240), height = fixedVertically(150)) }
    )
}

private fun TileSchemaBuilderScope.resetPicture(prefix: String) {
    editButton("Reset", tonal = false) {
        setText(EventTriggers.onClick(), "${prefix}_result", "Nothing sent yet")
        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = { update("${prefix}_img", inlineTileUpdateData("model" to mapOf("type" to "Base64", "base64" to ""))) }
        )
        DeleteFiles(trigger = EventTriggers.onClick(), target = multipleFiles(listOf(imageFile(prefix))))
    }
}

private fun imageEditorial(source: ImageSource): ShowroomEditorial {
    val camera = source == ImageSource.Camera
    val name = source.event
    val fromWhere = if (camera) "the camera" else "the device's images"
    return ShowroomEditorial(
        summary = if (camera) "Opens the camera, takes a picture and hands it to the next events." else "Opens the picker restricted to images and hands the chosen image to the next events.",
        overview = (if (camera)
            "TakePicture opens the camera and emits the captured picture. The picture is a PNG. "
        else
            "GetImageFromGallery opens the platform picker restricted to images and emits the chosen image, in its own format. ") +
            "When compression is set, the image is re-encoded, with resize applied in the same pass. When compression is null the original bytes are emitted untouched and resize has no effect. outputType decides the shape: a ByteArray or a Base64 String.\n\n" +
            "Three outcomes exist. onSuccess carries the image. onCancelled fires with no data when " + (if (camera) "the camera returns nothing, for example the user backs out." else "the user closes the picker without choosing.") +
            " onFailure carries the Throwable when " + (if (camera) "capturing" else "reading") + " or compressing throws.",
        use = listOf(
            if (camera) "Capturing an avatar, a document or an attachment." else "Letting the user choose an existing photo as an avatar or attachment.",
            "Shrinking the picture before it is stored or sent, with compression and resize.",
            "Showing the picture right away: the Base64 output goes straight into an AsyncImage.",
        ),
        avoid = listOf(
            if (camera) "Choosing an existing photo: GetImageFromGallery does that." else "Taking a new photo: TakePicture opens the camera.",
            "Choosing a video or any other file: OpenFilePicker takes a fileType.",
            "Very large pictures held as ByteArray or Base64: the whole image sits in memory.",
        ),
        mainDemo = {
            editResult("img_m")
            slot("img_m")
            editButtons {
                editButton(if (camera) "Take a picture" else "Choose an image") { shown(source, "img_m", "Picture") }
                resetPicture("img_m")
            }
        },
        replacesVariations = true,
        propertyGuide = imageGuides(source),
        useCases = imageUseCases(source),
        callouts = imageCallouts(source),
        related = listOf(
            eventRelation(if (camera) "GetImageFromGallery" else "TakePicture", if (camera) "Choose an existing image" else "Take a new photo"),
            eventRelation("OpenFilePicker", "Choose any file"),
            eventRelation("SaveFile", "Keep the picture in the app's storage"),
            eventRelation("UploadFile", "Send the picture to a server"),
        ),
    )
}

private fun imageCallouts(source: ImageSource): List<ShowroomCalloutContent> =
    if (source == ImageSource.Camera) listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "On the web the camera is the browser's: a full-screen preview with Capturar and Cancelar buttons. When the browser has no camera or the permission is refused, onFailure fires with the browser's error as incoming data; only the Cancelar button fires onCancelled."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The incoming data of TakePicture itself is not used."),
    ) else listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "On the web the picker is the browser's file chooser, filtered by image/*. The incoming data of GetImageFromGallery itself is not used."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Without compression the file is not checked: whatever is chosen is emitted as bytes. With compression, a file that is not an image ends in onFailure (the demos print: kotlin.RuntimeException: The source image could not be decoded)."),
    )

private fun imageGuides(source: ImageSource): List<ShowroomPropertyGuide> {
    val ask = if (source == ImageSource.Camera) "Take" else "Choose"
    return listOf(
        ShowroomPropertyGuide(
            name = "compression",
            signature = "CompressionScheme? · default null",
            description = "null emits the original bytes. byQuality(percent) re-encodes at that quality, from 0 to 100. byTargetSize(kb) re-encodes and iterates the quality to approach that size. Each demo sends the result to the sample server, which reports how many bytes arrived. byTargetSize is an approximation: on a noisy 640 by 480 test image of about 895 KB, byTargetSize(20) came back at about 43 KB, byQuality(90) at about 176 KB and byQuality(10) at about 25 KB.",
            demo = {
                editResult("img_c")
                editButtons {
                    editButton("$ask: original") { measured(source, "img_c", "Original") }
                    editButton("byQuality(90)", tonal = false) { measured(source, "img_c", "byQuality(90)", byQuality(90f)) }
                    editButton("byQuality(10)", tonal = false) { measured(source, "img_c", "byQuality(10)", byQuality(10f)) }
                    editButton("byTargetSize(20)", tonal = false) { measured(source, "img_c", "byTargetSize(20 KB)", byTargetSize(20)) }
                    resetPicture("img_c")
                }
            },
            code = """
                ${source.event}(
                    trigger = EventTriggers.onClick(),
                    compression = byQuality(70f)
                )

                ${source.event}(
                    trigger = EventTriggers.onClick(),
                    compression = byTargetSize(200)
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "resize",
            signature = "ImageResizeOptions? · default null",
            description = "Applied in the same pass as compression, with imageResizeOptions(maxLongEdgePx = 2560, downscaleOnly = true, maintainAspectRatio = true). maxLongEdgePx caps the longest edge, and null leaves it unconstrained. downscaleOnly stops a smaller image from being enlarged. maintainAspectRatio keeps the proportions. Without compression, resize has no effect. Seen with that 640 by 480 image: a limit of 100 shrank the result to about 1.8 KB, while null, the default and 4000 all gave the same 126 KB, and downscaleOnly = false with 4000 did not enlarge it. Resize alone left the original 895 KB untouched.",
            demo = {
                editResult("img_r")
                editButtons {
                    editButton("Default resize") { measured(source, "img_r", "Default resize", byQuality(80f)) }
                    editButton("maxLongEdgePx = 100", tonal = false) { measured(source, "img_r", "maxLongEdgePx = 100", byQuality(80f), imageResizeOptions(maxLongEdgePx = 100)) }
                    editButton("maxLongEdgePx = null", tonal = false) { measured(source, "img_r", "maxLongEdgePx = null", byQuality(80f), imageResizeOptions(maxLongEdgePx = null)) }
                    editButton("4000, downscaleOnly", tonal = false) { measured(source, "img_r", "maxLongEdgePx = 4000, downscaleOnly = true", byQuality(80f), imageResizeOptions(maxLongEdgePx = 4000, downscaleOnly = true)) }
                    editButton("4000, upscale allowed", tonal = false) { measured(source, "img_r", "maxLongEdgePx = 4000, downscaleOnly = false", byQuality(80f), imageResizeOptions(maxLongEdgePx = 4000, downscaleOnly = false)) }
                    editButton("Resize without compression", tonal = false) { measured(source, "img_r", "Resize without compression", null, imageResizeOptions(maxLongEdgePx = 100)) }
                    resetPicture("img_r")
                }
            },
            code = """
                ${source.event}(
                    trigger = EventTriggers.onClick(),
                    compression = byQuality(80f),
                    resize = imageResizeOptions(maxLongEdgePx = 1024, downscaleOnly = true, maintainAspectRatio = true)
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "outputType",
            signature = "OutputType · default ${if (source == ImageSource.Camera) "pictureArrayOfBytes()" else "galleryArrayOfBytes()"}",
            description = "The shape of what onSuccess carries. ${if (source == ImageSource.Camera) "pictureArrayOfBytes()" else "galleryArrayOfBytes()"} is a ByteArray, which SaveFile takes. ${if (source == ImageSource.Camera) "pictureBase64()" else "galleryBase64()"} is a Base64 String, which an AsyncImage with a Base64 model draws directly. A text placeholder cannot show the bytes: the ByteArray button prints only kotlin.ByteArray@ and a hash.",
            demo = {
                editResult("img_o")
                slot("img_o")
                editButtons {
                    editButton("Base64, shown") { shown(source, "img_o", "Base64") }
                    editButton("ByteArray", tonal = false) {
                        capture(source) {
                            setTextFromIncoming(EventTriggers.onSuccess(), "img_o_result", "ArrayOfBytes · <||>")
                            cancelledAndFailed("img_o", "ArrayOfBytes")
                        }
                    }
                    editButton("Base64 text (24 px)", tonal = false) {
                        capture(source, byQuality(5f), imageResizeOptions(maxLongEdgePx = 24), asBase64 = true) {
                            setTextFromIncoming(EventTriggers.onSuccess(), "img_o_result", "Base64 text · <||>")
                            cancelledAndFailed("img_o", "Base64 text")
                        }
                    }
                    resetPicture("img_o")
                }
            },
            code = """
                ${source.event}(
                    trigger = EventTriggers.onClick(),
                    outputType = ${if (source == ImageSource.Camera) "pictureBase64()" else "galleryBase64()"},
                    events = {
                        TransformData(
                            trigger = EventTriggers.onSuccess(),
                            template = mapOf("model" to mapOf("type" to "Base64", "base64" to "<||>")),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("photo", incomingTileUpdateData()) })
                            }
                        )
                    }
                )
            """.trimIndent()
        ),
    )
}

private fun imageUseCases(source: ImageSource): List<ShowroomUseCase> {
    val ask = if (source == ImageSource.Camera) "Take" else "Choose"
    return listOf(
        ShowroomUseCase(
            title = "A profile picture, shrunk and shown",
            scenario = "The user gets a picture, it is reduced to 256 pixels at a modest quality, and it replaces the avatar on the screen.",
            code = """
                ${source.event}(
                    trigger = EventTriggers.onClick(),
                    compression = byQuality(70f),
                    resize = imageResizeOptions(maxLongEdgePx = 256),
                    outputType = ${if (source == ImageSource.Camera) "pictureBase64()" else "galleryBase64()"},
                    events = {
                        TransformData(
                            trigger = EventTriggers.onSuccess(),
                            template = mapOf("model" to mapOf("type" to "Base64", "base64" to "<||>")),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("avatar", incomingTileUpdateData()) })
                            }
                        )
                    }
                )
            """.trimIndent(),
            demo = {
                editResult("img_u1")
                slot("img_u1")
                editButtons {
                    editButton("$ask the avatar") { shown(source, "img_u1", "Avatar", byQuality(70f), imageResizeOptions(maxLongEdgePx = 256)) }
                    resetPicture("img_u1")
                }
            }
        ),
        ShowroomUseCase(
            title = "Attach a picture under a size cap",
            scenario = "A form attachment must stay near 50 KB. The picture is compressed to that size, stored in the app and sent to the server as a file.",
            code = """
                ${source.event}(
                    trigger = EventTriggers.onClick(),
                    compression = byTargetSize(50),
                    events = {
                        SaveFile(
                            trigger = EventTriggers.onSuccess(),
                            fileName = "attachment.webp",
                            overrideIfExists = true,
                            events = {
                                GetFile(
                                    trigger = EventTriggers.onSuccess(),
                                    fileName = "attachment.webp",
                                    outputType = platformFile(),
                                    events = { UploadFile(trigger = EventTriggers.onSuccess(), url = "https://api.example.com/attachments") }
                                )
                            }
                        )
                    }
                )
            """.trimIndent(),
            demo = {
                editResult("img_u2")
                editButtons {
                    editButton("$ask and attach") { measured(source, "img_u2", "Attached", byTargetSize(50)) }
                    resetPicture("img_u2")
                }
            }
        ),
    )
}

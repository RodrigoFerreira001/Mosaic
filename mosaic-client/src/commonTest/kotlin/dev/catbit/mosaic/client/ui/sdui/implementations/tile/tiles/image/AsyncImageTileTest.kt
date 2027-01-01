package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import dev.catbit.mosaic.client.generated.resources.Res
import dev.catbit.mosaic.client.generated.resources.ic_mosaic_logo
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.ImageServer
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.colorPng
import dev.catbit.mosaic.client.test.support.firesOnlyTheGesturesItDeclares
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.AsyncImageTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.AsyncImageTileSchema.ContentScale
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.AsyncImageTileSchema.Model
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.io.encoding.Base64
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val URL = "https://images.test/a.png"

@OptIn(ExperimentalTestApi::class)
class AsyncImageTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val greenColor = Color(0xFF00FF00)

    /** 40 x 20 pixels: the left quarter red, the rest blue. */
    private val png = colorPng(40, 20) { x, _ -> if (x < 10) redColor else blueColor }

    private val loadEvents = listOf(
        listener("start", EventTriggers.onAsyncImageLoadStart()),
        listener("success", EventTriggers.onAsyncImageLoadSuccess()),
        listener("failure", EventTriggers.onAsyncImageLoadFailure())
    )

    private fun asyncImage(
        model: Model = Model.ArrayOfBytes(png),
        width: Int = 60,
        height: Int = 60,
        contentScale: ContentScale = ContentScale.FIT,
        alignment: AlignmentSchema.TwoDimensional = AlignmentSchema.TwoDimensional.Center,
        alpha: Float = 1f,
        clipToBounds: Boolean = true,
        colorFilter: ColorFilterSchema? = null,
        filterQuality: FilterQualitySchema? = null,
        placeholder: PainterSchema? = null,
        error: PainterSchema? = null,
        fallback: PainterSchema? = null,
        contentDescription: String? = null,
        events: List<EventSchema> = emptyList(),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = AsyncImageTileSchema(
        id = TILE,
        events = (loadEvents + events).toPersistentList(),
        style = fixedStyle(width, height),
        searchableTerms = null,
        visibility = visibility,
        model = model,
        contentDescription = contentDescription,
        contentScale = contentScale,
        alpha = alpha,
        clipToBounds = clipToBounds,
        alignment = alignment,
        colorFilter = colorFilter,
        filterQuality = filterQuality,
        placeholder = placeholder,
        error = error,
        fallback = fallback
    )

    private fun imageTest(block: suspend TestCase<TileScreen>.(ImageServer) -> Unit) = tileScreenTest {
        given { drawables = mapOf("logo" to Res.drawable.ic_mosaic_logo) }
        ImageServer().use { server ->
            server.images["/a.png"] = png
            block(server)
        }
    }

    private suspend fun TileScreen.await(outcome: String, times: Int = 1) =
        awaitUntil { harness.ran.count { it == outcome } >= times }

    private suspend fun TileScreen.loaded(tile: AsyncImageTileSchema): PixelMap {
        show(tile)
        await("success")
        return pixels()
    }

    private suspend fun TileScreen.failed(tile: AsyncImageTileSchema): PixelMap {
        show(tile)
        await("failure")
        return pixels()
    }

    private fun PixelMap.imageBounds(): List<Int>? {
        val parts = listOfNotNull(boundsOf(redColor), boundsOf(blueColor))
        return if (parts.isEmpty()) null else listOf(parts.minOf { it[0] }, parts.minOf { it[1] }, parts.maxOf { it[2] }, parts.maxOf { it[3] })
    }

    private fun assertNear(expected: List<Int>, actual: List<Int>?, message: String) = assertTrue(
        actual != null && expected.zip(actual).all { (a, b) -> abs(a - b) <= 1 },
        "$message: expected about $expected, got $actual"
    )

    private fun PixelMap.center() = this[width / 2, height / 2]

    @Test
    fun eachModelLoadsItsImage() = imageTest { server ->
        val models = given { listOf(Model.Url(URL), Model.ArrayOfBytes(png), Model.Base64(Base64.encode(png))) }

        forEachCase(models) { model ->
            val drawn = whenever { loaded(asyncImage(model, width = 40, height = 20)) }

            then {
                assertEquals(listOf(0, 0, 9, 19), drawn.boundsOf(redColor), "$model")
                assertEquals(listOf(10, 0, 39, 19), drawn.boundsOf(blueColor), "$model")
            }
        }

        then { assertEquals(listOf(URL), server.requested) }
    }

    @Test
    fun aLoadFiresItsStartAndThenItsOutcomeEachWithoutData() = imageTest {
        given {
            loaded(asyncImage(Model.Url(URL)))
            assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "success" to null), harness.received)
        }

        whenever { failed(asyncImage(Model.Url("https://images.test/missing.png"))) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "failure" to null), harness.received) }
    }

    @Test
    fun aNewModelLoadsAgainAndFiresAgain() = imageTest { server ->
        given {
            server.images["/b.png"] = colorPng(10, 10) { _, _ -> greenColor }
            loaded(asyncImage(Model.Url(URL)))
        }

        whenever {
            update("model" to mapOf("type" to "Url", "url" to "https://images.test/b.png"))
            await("success", times = 2)
        }

        then {
            assertEquals(listOf("start", "success", "start", "success"), harness.ran)
            assertEquals(greenColor, pixels().center())
            assertEquals(listOf(URL, "https://images.test/b.png"), server.requested)
        }
    }

    @Test
    fun bytesThatAreNotAnImageFail() = imageTest {
        whenever { failed(asyncImage(Model.ArrayOfBytes(byteArrayOf(1, 2, 3)))) }

        then { assertFalse("success" in harness.ran) }
    }

    @Test
    fun aBase64ThatCannotBeDecodedFailsLikeAnyOtherImage() = imageTest {
        val drawn = whenever { failed(asyncImage(Model.Base64("not base64!"), error = PainterSchema.Color(red))) }

        then { assertEquals(redColor, drawn.center()) }
    }

    @Test
    fun eachContentScaleCoversItsOwnPartOfTheTile() = imageTest {
        suspend fun TileScreen.covers(scale: ContentScale, width: Int, height: Int) = loaded(asyncImage(width = width, height = height, contentScale = scale)).imageBounds()

        val all = given { listOf(0, 0, 59, 59) }

        val allWide = given { listOf(0, 0, 99, 19) }

        val expected = given {
            mapOf(
                ContentScale.FIT to (listOf(0, 15, 59, 44) to listOf(30, 0, 69, 19)),
                ContentScale.CROP to (all to allWide),
                ContentScale.FILL_BOUNDS to (all to allWide),
                ContentScale.FILL_WIDTH to (listOf(0, 15, 59, 44) to allWide),
                ContentScale.FILL_HEIGHT to (all to listOf(30, 0, 69, 19)),
                ContentScale.INSIDE to (listOf(10, 20, 49, 39) to listOf(30, 0, 69, 19))
            )
        }

        forEachCase(expected) { (scale, bounds) ->
            val (inSquare, inWide) = whenever { covers(scale, 60, 60) to covers(scale, 100, 20) }

            then {
                assertNear(bounds.first, inSquare, "$scale in a square tile")
                assertNear(bounds.second, inWide, "$scale in a wide tile")
            }
        }

        then { assertEquals(ContentScale.entries.toSet(), expected.keys) }
    }

    @Test
    fun cropCutsWhatDoesNotFitAndFillBoundsDistortsIt() = imageTest {
        val (crop, fillBounds) = whenever { listOf(ContentScale.CROP, ContentScale.FILL_BOUNDS).map { loaded(asyncImage(contentScale = it)) } }

        then {
            assertNull(crop.boundsOf(redColor), "CROP cuts the red quarter out")
            assertNotNull(fillBounds.boundsOf(redColor))
        }
    }

    @Test
    fun eachAlignmentPlacesTheImageInTheSpaceItLeaves() = imageTest {
        val placed = given {
            mapOf(
                AlignmentSchema.TwoDimensional.TopStart to (0 to 0),
                AlignmentSchema.TwoDimensional.TopCenter to (10 to 0),
                AlignmentSchema.TwoDimensional.TopEnd to (20 to 0),
                AlignmentSchema.TwoDimensional.CenterStart to (0 to 20),
                AlignmentSchema.TwoDimensional.Center to (10 to 20),
                AlignmentSchema.TwoDimensional.CenterEnd to (20 to 20),
                AlignmentSchema.TwoDimensional.BottomStart to (0 to 40),
                AlignmentSchema.TwoDimensional.BottomCenter to (10 to 40),
                AlignmentSchema.TwoDimensional.BottomEnd to (20 to 40)
            )
        }

        forEachCase(placed) { (alignment, corner) ->
            val (left, top) = given { corner }

            val bounds = whenever { loaded(asyncImage(contentScale = ContentScale.INSIDE, alignment = alignment)).imageBounds() }

            then { assertEquals(listOf(left, top, left + 39, top + 19), bounds, "$alignment") }
        }
    }

    @Test
    fun clipToBoundsDecidesWhetherACroppedImageLeavesTheTile() = imageTest {
        suspend fun TileScreen.around(clip: Boolean): List<Int>? {
            val tile = asyncImage(width = 20, height = 20, contentScale = ContentScale.CROP, clipToBounds = clip)
            show(
                BoxTileSchema(
                    id = "around", events = null, tiles = persistentListOf(tile), style = fixedStyle(100, 100),
                    searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.Center
                )
            )
            await("success")
            return pixels("around").imageBounds()
        }

        val results = whenever { listOf(around(clip = true), around(clip = false)) }

        then { assertEquals(listOf(listOf(40, 40, 59, 59), listOf(30, 40, 69, 59)), results) }
    }

    @Test
    fun alphaFadesTheImage() = imageTest {
        val background = whenever { loaded(asyncImage())[0, 0] }

        then {
            assertEquals(blueColor, loaded(asyncImage(alpha = 1f)).center())
            assertEquals(background, loaded(asyncImage(alpha = 0f)).center())
            assertEquals(background.green / 2, loaded(asyncImage(alpha = 0.5f)).center().green, 0.02f)
        }
    }

    @Test
    fun aColorFilterRecolorsTheImage() = imageTest {
        val drawn = whenever { loaded(asyncImage(colorFilter = ColorFilterSchema.Tint(red))) }

        then {
            assertEquals(listOf(0, 15, 59, 44), drawn.boundsOf(redColor))
            assertNull(drawn.boundsOf(blueColor))
        }
    }

    @Test
    fun theFilterQualityDecidesHowAnEnlargedImageIsSmoothed() = imageTest {
        val edge = given { colorPng(2, 1) { x, _ -> if (x == 0) redColor else blueColor } }

        val enlarged = whenever {
            (FilterQualitySchema.entries + null).associateWith {
                loaded(asyncImage(Model.ArrayOfBytes(edge), 60, 30, ContentScale.FILL_BOUNDS, filterQuality = it))
            }
        }

        then {
            fun PixelMap.blended() = (0 until width).count { x -> at(x, 15) != redColor && at(x, 15) != blueColor }
            assertEquals(setOf<FilterQualitySchema?>(FilterQualitySchema.NONE), enlarged.filterValues { it.blended() == 0 }.keys, "the others blend the edge")
            assertTrue(enlarged.getValue(null).sameAs(enlarged.getValue(FilterQualitySchema.LOW)), "low is the default")
        }
    }

    @Test
    fun thePlaceholderShowsWhileTheImageLoads() = imageTest { server ->
        given {
            server.hold()
            show(asyncImage(Model.Url(URL), placeholder = PainterSchema.Color(red), error = PainterSchema.Color(blue)))
            await("start")
            assertEquals(redColor, pixels().center())
            show(asyncImage(Model.Url(URL), error = PainterSchema.Color(red), fallback = PainterSchema.Color(red)))
        }

        whenever { await("start") }

        then {
            assertNull(pixels().boundsOf(redColor), "without a placeholder nothing is drawn")
            assertEquals(listOf("start"), harness.ran)
        }
    }

    @Test
    fun alphaAndTheColorFilterReachThePlaceholderToo() = imageTest { server ->
        suspend fun TileScreen.waiting(alpha: Float = 1f, filter: ColorFilterSchema? = null): Color {
            show(asyncImage(Model.Url(URL), alpha = alpha, colorFilter = filter, placeholder = PainterSchema.Color(red)))
            await("start")
            return pixels().center()
        }

        val background = given { loaded(asyncImage())[0, 0] }

        given { server.hold() }

        val (plain, faded, tinted) = whenever { listOf(waiting(), waiting(alpha = 0.5f), waiting(filter = ColorFilterSchema.Tint(blue))) }

        then {
            assertEquals(redColor, plain)
            assertEquals(background.green / 2, faded.green, 0.02f)
            assertEquals(blueColor, tinted)
        }
    }

    @Test
    fun theErrorShowsWhenTheLoadFails() = imageTest {
        val missing = given { Model.Url("https://images.test/missing.png") }

        val (error, without) = whenever {
            failed(asyncImage(missing, placeholder = PainterSchema.Color(blue), error = PainterSchema.Color(red), fallback = PainterSchema.Color(blue))) to
                failed(asyncImage(missing, fallback = PainterSchema.Color(red)))
        }

        then {
            assertEquals(redColor, error.center())
            assertNull(without.boundsOf(redColor), "without an error painter nothing is drawn")
        }
    }

    @Test
    fun anEmptyModelAsksForNothingAndShowsTheFallbackOrTheError() = imageTest { server ->
        forEachCase(listOf(Model.Url(" "), Model.ArrayOfBytes(ByteArray(0)), Model.Base64(""))) { empty ->
            val (fallback, error) = whenever {
                listOf(PainterSchema.Color(red), null).map { failed(asyncImage(empty, error = PainterSchema.Color(blue), fallback = it)).center() }
            }

            then {
                assertEquals(redColor, fallback)
                assertEquals(blueColor, error)
                assertEquals(emptyList(), server.requested)
            }
        }
    }

    @Test
    fun aNewErrorPainterIsDrawnWithoutAnotherLoad() = imageTest { server ->
        val newPainter = given { mapOf("type" to "color", "color" to mapOf("type" to "hex", "value" to "#FF0000")) }
        val old = given { PainterSchema.Color(blue) }

        given { failed(asyncImage(Model.Url("https://images.test/missing.png"), error = old)) }

        whenever { update("error" to newPainter) }

        then {
            assertEquals(redColor, pixels().center(), "error")
            assertEquals(listOf("start", "failure"), harness.ran)
        }
    }

    @Test
    fun aNewFallbackPainterIsDrawn() = imageTest { server ->
        val newPainter = given { mapOf("type" to "color", "color" to mapOf("type" to "hex", "value" to "#FF0000")) }
        val old = given { PainterSchema.Color(blue) }

        given { failed(asyncImage(Model.Url(""), fallback = old)) }

        whenever { update("fallback" to newPainter) }

        then { assertEquals(redColor, pixels().center(), "fallback") }
    }

    @Test
    fun aNewPlaceholderIsDrawnWithoutAnotherLoad() = imageTest { server ->
        val newPainter = given { mapOf("type" to "color", "color" to mapOf("type" to "hex", "value" to "#FF0000")) }
        val old = given { PainterSchema.Color(blue) }

        given {
            server.hold()
            show(asyncImage(Model.Url(URL), placeholder = old))
            await("start")
        }

        whenever { update("placeholder" to newPainter) }

        then {
            assertEquals(redColor, pixels().center(), "placeholder")
            assertEquals(listOf("start"), harness.ran)
        }
    }

    @Test
    fun aPainterCanBeADrawableOfTheClientAndAnUnknownOneDrawsNothing() = imageTest {
        val missing = given { Model.Url("https://images.test/missing.png") }
        val nothing = given { failed(asyncImage(missing)) }

        val (known, unknown) = whenever { listOf("logo", "unknown").map { failed(asyncImage(missing, error = PainterSchema.Resource(it))) } }

        then {
            assertFalse(known.sameAs(nothing))
            assertTrue(unknown.sameAs(nothing))
        }
    }

    @Test
    fun itIsReadByItsDescription() = imageTest {
        given {
            loaded(asyncImage(contentDescription = "Avatar"))
            node().assertContentDescriptionEquals("Avatar")
        }

        whenever { loaded(asyncImage()) }

        then { assertFalse(SemanticsProperties.ContentDescription in node().fetchSemanticsNode().config) }
    }

    @Test
    fun aTapAndALongPressFireTheirOwnTriggerOnlyWhenDeclared() = imageTest { server ->
        given { server.hold() }

        firesOnlyTheGesturesItDeclares(ignored = "start") { asyncImage(Model.Url(URL), events = it) }
    }

    @Test
    fun itFollowsTheBaseContract() = imageTest { server ->
        given { server.hold() }

        followsTheBaseContract { asyncImage(Model.Url(URL), placeholder = PainterSchema.Color(red), visibility = it) }
    }
}

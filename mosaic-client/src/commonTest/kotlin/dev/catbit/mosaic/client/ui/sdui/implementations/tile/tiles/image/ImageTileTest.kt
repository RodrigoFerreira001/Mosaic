package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import dev.catbit.mosaic.client.generated.resources.Res
import dev.catbit.mosaic.client.generated.resources.ic_mosaic_logo
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.ImageTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.ImageTileSchema.ContentScale
import kotlinx.collections.immutable.toPersistentList
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Pixels per dp small enough for the 447 x 563 dp logo to fit in a test window. */
private const val SMALL = 0.1f

@OptIn(ExperimentalTestApi::class)
class ImageTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val white = ColorSchema.Hex("#FFFFFF")
    private val black = ColorSchema.Hex("#000000")
    private val logoBlue = Color(0xFF2B6CA4)

    /** Paints every pixel the image covers, transparent ones included, so a capture shows where it is. */
    private val covered = ColorFilterSchema.Tint(red, BlendModeSchema.SRC)

    private fun image(
        width: Int = 1000,
        height: Int = 1000,
        contentScale: ContentScale = ContentScale.FIT,
        alignment: AlignmentSchema.TwoDimensional = AlignmentSchema.TwoDimensional.Center,
        alpha: Float = 1f,
        colorFilter: ColorFilterSchema? = null,
        contentDescription: String? = null,
        events: List<EventSchema> = emptyList(),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        style: StyleSchema = fixedStyle(width, height)
    ) = ImageTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = style,
        searchableTerms = null,
        visibility = visibility,
        resourceName = "logo",
        contentDescription = contentDescription,
        contentScale = contentScale,
        alpha = alpha,
        alignment = alignment,
        colorFilter = colorFilter
    )

    private fun imageTest(density: Float = SMALL, block: suspend TileScreen.() -> Unit) = tileScreenTest(density) {
        drawables = mapOf("logo" to Res.drawable.ic_mosaic_logo)
        block()
    }

    private fun PixelMap.count(matches: (Color) -> Boolean) =
        (0 until height).sumOf { y -> (0 until width).count { x -> matches(at(x, y)) } }

    private fun PixelMap.has(color: Color) = count { it == color } > 0

    private fun assertNear(expected: List<Int>, actual: List<Int>?, message: String) = assertTrue(
        actual != null && expected.zip(actual).all { (a, b) -> abs(a - b) <= 1 },
        "$message: expected about $expected, got $actual"
    )

    @Test
    fun withoutASizeItTakesTheSizeOfTheDrawable() = imageTest {
        show(image(style = wrapStyle))
        val size = node().fetchSemanticsNode().size

        assertNear(listOf(45, 56), listOf(size.width, size.height), "the logo is 447 x 563 dp")
    }

    @Test
    fun eachContentScaleCoversItsOwnPartOfTheTile() = imageTest {
        suspend fun covers(scale: ContentScale, width: Int, height: Int) =
            looks(image(width, height, scale, colorFilter = covered)).boundsOf(redColor)

        val tall = listOf(0, 0, 39, 99)
        val tallFitted = listOf(0, 25, 39, 74)
        val wide = listOf(0, 0, 99, 39)
        val wideFitted = listOf(34, 0, 65, 39)
        val expected = mapOf(
            ContentScale.FIT to (tallFitted to wideFitted),
            ContentScale.CROP to (tall to wide),
            ContentScale.FILL_BOUNDS to (tall to wide),
            ContentScale.FILL_WIDTH to (tallFitted to wide),
            ContentScale.FILL_HEIGHT to (tall to wideFitted),
            ContentScale.INSIDE to (tallFitted to wideFitted)
        )

        ContentScale.entries.forEach { scale ->
            val (inTall, inWide) = expected.getValue(scale)
            assertNear(inTall, covers(scale, 400, 1000), "$scale in a tall tile")
            assertNear(inWide, covers(scale, 1000, 400), "$scale in a wide tile")
        }
        assertNear(listOf(12, 0, 86, 93), covers(ContentScale.FIT, 1000, 940), "FIT enlarges")
        assertNear(listOf(27, 19, 71, 74), covers(ContentScale.INSIDE, 1000, 940), "INSIDE does not enlarge")
        assertFalse(
            looks(image(1000, 400, ContentScale.CROP)).sameAs(looks(image(1000, 400, ContentScale.FILL_BOUNDS))),
            "CROP keeps the proportions and FILL_BOUNDS does not"
        )
    }

    @Test
    fun eachAlignmentPlacesTheImageInTheSpaceItLeaves() = imageTest {
        val placed = mapOf(
            AlignmentSchema.TwoDimensional.TopStart to (0 to 0),
            AlignmentSchema.TwoDimensional.TopCenter to (18 to 0),
            AlignmentSchema.TwoDimensional.TopEnd to (35 to 0),
            AlignmentSchema.TwoDimensional.CenterStart to (0 to 12),
            AlignmentSchema.TwoDimensional.Center to (18 to 12),
            AlignmentSchema.TwoDimensional.CenterEnd to (35 to 12),
            AlignmentSchema.TwoDimensional.BottomStart to (0 to 24),
            AlignmentSchema.TwoDimensional.BottomCenter to (18 to 24),
            AlignmentSchema.TwoDimensional.BottomEnd to (35 to 24)
        )

        placed.forEach { (alignment, corner) ->
            val (left, top) = corner
            val bounds = looks(image(800, 800, ContentScale.INSIDE, alignment, colorFilter = covered)).boundsOf(redColor)
            assertNear(listOf(left, top, left + 44, top + 55), bounds, "$alignment")
        }
    }

    /** A pixel of the logo that is opaque and in its own color in [plain]. */
    private fun opaquePixelOf(plain: PixelMap): Pair<Int, Int> =
        (0 until plain.height).firstNotNullOf { y -> (0 until plain.width).firstOrNull { x -> plain.at(x, y) == logoBlue }?.let { it to y } }

    @Test
    fun alphaFadesTheImage() = imageTest(density = 0.2f) {
        val plain = looks(image())
        val (x, y) = opaquePixelOf(plain)
        val background = plain[0, 0]

        assertEquals(background, looks(image(alpha = 0f))[x, y])
        assertEquals((background.red + logoBlue.red) / 2, looks(image(alpha = 0.5f))[x, y].red, 0.02f)
    }

    @Test
    fun aTintPaintsOnlyTheOpaquePixelsAndItsBlendModeChangesHow() = imageTest(density = 0.2f) {
        val plain = looks(image())
        val (x, y) = opaquePixelOf(plain)
        val tinted = looks(image(colorFilter = ColorFilterSchema.Tint(red)))
        val multiplied = looks(image(colorFilter = ColorFilterSchema.Tint(blue, BlendModeSchema.MULTIPLY)))

        assertEquals(redColor, tinted.at(x, y))
        assertEquals(plain[0, 0], tinted[0, 0])
        assertFalse(tinted.has(logoBlue))
        assertEquals(Color(0f, 0f, logoBlue.blue), multiplied.at(x, y))
        assertEquals(logoBlue, looks(image(colorFilter = ColorFilterSchema.Tint(white, BlendModeSchema.MULTIPLY))).at(x, y))
    }

    @Test
    fun aColorMatrixAndALightingFilterRecolorTheImage() = imageTest(density = 0.2f) {
        val swapRedAndBlue = listOf(
            0f, 0f, 1f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            1f, 0f, 0f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        val swapped = looks(image(colorFilter = ColorFilterSchema.ColorMatrix(swapRedAndBlue)))
        val lit = looks(image(colorFilter = ColorFilterSchema.Lighting(multiply = black, add = red)))

        assertTrue(swapped.has(Color(0xFFA46C2B)))
        assertFalse(swapped.has(logoBlue))
        assertTrue(lit.has(redColor))
        assertFalse(lit.has(logoBlue))
    }

    @Test
    fun aNameTheClientDoesNotHaveRendersNothing() = imageTest {
        show(image())
        node().assertExists()

        update("resourceName" to "missing")
        node().assertDoesNotExist()

        update("resourceName" to "logo")
        node().assertExists()
    }

    @Test
    fun itIsReadByItsDescription() = imageTest {
        show(image(contentDescription = "Company logo"))
        node().assertContentDescriptionEquals("Company logo")

        show(image())
        assertFalse(SemanticsProperties.ContentDescription in node().fetchSemanticsNode().config)
    }

    @Test
    fun aTapAndALongPressFireTheirOwnTriggerOnlyWhenDeclared() = imageTest {
        firesOnlyTheGesturesItDeclares { image(events = it) }
    }

    @Test
    fun itFollowsTheBaseContract() = imageTest {
        followsTheBaseContract { image(colorFilter = covered, visibility = it) }
    }
}

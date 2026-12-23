package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.IntSize
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.Interaction
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.aTapFiresOnClickOnce
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.cornerOf
import dev.catbit.mosaic.client.test.support.eachInteractionHasItsOwnElevation
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonTileSchema.Size
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class FloatingActionButtonTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun fab(
        size: Size = Size.STANDARD,
        icon: IconSchema = IconSchema(name = "add", size = 24),
        shape: ShapeSchema? = null,
        containerColor: ColorSchema? = null,
        contentColor: ColorSchema? = null,
        elevation: FloatingActionButtonElevationSchema? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = emptyList()
    ) = FloatingActionButtonTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        icon = icon,
        size = size,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation
    )

    @Test
    fun eachSizeIsASquareOfItsOwn() = tileScreenTest {
        val expected = mapOf(
            Size.SMALL to 40, Size.DEFAULT to 40, Size.STANDARD to 56, Size.MEDIUM to 56, Size.EXPRESSIVE_MEDIUM to 80, Size.LARGE to 96
        )

        Size.entries.forEach { size ->
            show(fab(size))
            val side = expected.getValue(size)
            assertEquals(IntSize(side, side), node().fetchSemanticsNode().size, "$size")
        }
    }

    @Test
    fun everySizeTakesAShapeAndHasItsOwnCornersWithoutOne() = tileScreenTest {
        Size.entries.forEach { assertEquals(0, looks(fab(it, shape = ShapeSchema.Rectangle, containerColor = red)).cornerOf(redColor), "$it") }

        val corners = listOf(Size.SMALL, Size.STANDARD, Size.EXPRESSIVE_MEDIUM, Size.LARGE).map { looks(fab(it, containerColor = red)).cornerOf(redColor) }
        assertEquals(corners.distinct().sorted(), corners, "a bigger button has rounder corners")
        assertTrue(corners.first() > 0)
        assertTrue(looks(fab(Size.DEFAULT)).sameAs(looks(fab(Size.SMALL))))
        assertTrue(looks(fab(Size.MEDIUM)).sameAs(looks(fab(Size.STANDARD))))
    }

    @Test
    fun theContentColorContrastsWithTheContainerUnlessItIsSet() = tileScreenTest {
        val primary = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)

        Size.entries.forEach { size ->
            val default = looks(fab(size))
            assertEquals(themeColor { primaryContainer }, default.container(), "$size")
            assertNotNull(default.boundsOf(themeColor { onPrimaryContainer }), "$size")

            val contrasting = looks(fab(size, containerColor = primary))
            assertEquals(themeColor { this.primary }, contrasting.container(), "$size")
            assertNotNull(contrasting.boundsOf(themeColor { onPrimary }), "$size")

            val chosen = looks(fab(size, containerColor = primary, contentColor = blue))
            assertNotNull(chosen.boundsOf(blueColor), "$size")
            assertNull(chosen.boundsOf(themeColor { onPrimary }), "$size")
        }
    }

    @Test
    fun theIconIsCenteredInItsOwnColorAndSize() = tileScreenTest {
        Size.entries.forEach { size ->
            val drawn = looks(fab(size, icon = IconSchema("add", red, 32)))
            val icon = assertNotNull(drawn.boundsOf(redColor), "$size")
            assertEquals(icon[0].toFloat(), (drawn.width - 1 - icon[2]).toFloat(), 1f, "$size")
            assertEquals(icon[1].toFloat(), (drawn.height - 1 - icon[3]).toFloat(), 1f, "$size")
        }
        val small = assertNotNull(looks(fab(icon = IconSchema("add", red, 24))).boundsOf(redColor))
        val large = assertNotNull(looks(fab(icon = IconSchema("add", red, 48))).boundsOf(redColor))
        assertTrue(large[2] - large[0] > (small[2] - small[0]) * 3 / 2, "$small, $large")
    }

    @Test
    fun eachStateHasItsOwnElevationInEverySize() = tileScreenTest {
        Size.entries.forEach { size ->
            eachInteractionHasItsOwnElevation {
                fab(size, elevation = FloatingActionButtonElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }
        }
    }

    @Test
    fun anElevationLeftOutKeepsTheDefault() = tileScreenTest {
        Interaction.entries.forEach { interaction ->
            val default = shadowOf(fab(), interaction)
            assertTrue(default > 0, "$interaction")
            assertEquals(default, shadowOf(fab(elevation = FloatingActionButtonElevationSchema()), interaction), "$interaction")
        }
        assertTrue(shadowOf(fab(), Interaction.HOVERED) > shadowOf(fab()), "it rises under the mouse")
    }

    @Test
    fun aTapFiresOnClick() = tileScreenTest {
        Size.entries.forEach { size -> aTapFiresOnClickOnce { fab(size, events = it) } }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { fab(visibility = it) } }
}

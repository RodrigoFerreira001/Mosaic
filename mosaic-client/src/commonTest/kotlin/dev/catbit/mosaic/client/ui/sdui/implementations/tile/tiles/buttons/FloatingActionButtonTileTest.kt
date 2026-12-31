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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        val sides = given {
            mapOf(
                Size.SMALL to 40, Size.DEFAULT to 40, Size.STANDARD to 56, Size.MEDIUM to 56, Size.EXPRESSIVE_MEDIUM to 80, Size.LARGE to 96
            )
        }

        forEachCase(sides) { (size, side) ->
            whenever { show(fab(size)) }

            then { assertEquals(IntSize(side, side), node().fetchSemanticsNode().size) }
        }

        then { assertEquals(Size.entries.toSet(), sides.keys) }
    }

    @Test
    fun everySizeTakesAShapeAndHasItsOwnCornersWithoutOne() = tileScreenTest {
        given {
            Size.entries.forEach { assertEquals(0, looks(fab(it, shape = ShapeSchema.Rectangle, containerColor = red)).cornerOf(redColor), "$it") }
        }

        val (small, standard) = given { looks(fab(Size.SMALL)) to looks(fab(Size.STANDARD)) }
        val (default, medium) = given { looks(fab(Size.DEFAULT)) to looks(fab(Size.MEDIUM)) }

        val corners = whenever {
            listOf(Size.SMALL, Size.STANDARD, Size.EXPRESSIVE_MEDIUM, Size.LARGE).map { looks(fab(it, containerColor = red)).cornerOf(redColor) }
        }

        then {
            assertEquals(corners.distinct().sorted(), corners, "a bigger button has rounder corners")
            assertTrue(corners.first() > 0)
            assertTrue(default.sameAs(small))
            assertTrue(medium.sameAs(standard))
        }
    }

    @Test
    fun theContentColorContrastsWithTheContainerUnlessItIsSet() = tileScreenTest {
        val primary = given { ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY) }

        forEachCase(Size.entries) { size ->
            val (default, contrasting, chosen) = whenever {
                listOf(looks(fab(size)), looks(fab(size, containerColor = primary)), looks(fab(size, containerColor = primary, contentColor = blue)))
            }

            then {
                assertEquals(themeColor { primaryContainer }, default.container())
                assertNotNull(default.boundsOf(themeColor { onPrimaryContainer }))
                assertEquals(themeColor { this.primary }, contrasting.container())
                assertNotNull(contrasting.boundsOf(themeColor { onPrimary }))
                assertNotNull(chosen.boundsOf(blueColor))
                assertNull(chosen.boundsOf(themeColor { onPrimary }))
            }
        }
    }

    @Test
    fun theIconIsCenteredInItsOwnColorAndSize() = tileScreenTest {
        forEachCase(Size.entries) { size ->
            val drawn = whenever { looks(fab(size, icon = IconSchema("add", red, 32))) }

            then {
                val icon = assertNotNull(drawn.boundsOf(redColor), "$size")
                assertEquals(icon[0].toFloat(), (drawn.width - 1 - icon[2]).toFloat(), 1f, "$size")
                assertEquals(icon[1].toFloat(), (drawn.height - 1 - icon[3]).toFloat(), 1f, "$size")
            }
        }

        case("a bigger icon is drawn bigger") {
            val (small, large) = whenever { listOf(24, 48).map { assertNotNull(looks(fab(icon = IconSchema("add", red, it))).boundsOf(redColor)) } }

            then { assertTrue(large[2] - large[0] > (small[2] - small[0]) * 3 / 2, "$small, $large") }
        }
    }

    @Test
    fun eachStateHasItsOwnElevationInEverySize() = tileScreenTest {
        forEachCase(Size.entries) { size ->
            eachInteractionHasItsOwnElevation {
                fab(size, elevation = FloatingActionButtonElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }
        }
    }

    @Test
    fun anElevationLeftOutKeepsTheDefault() = tileScreenTest {
        forEachCase(Interaction.entries) { interaction ->
            val default = whenever { shadowOf(fab(), interaction) }

            then {
                assertTrue(default > 0, "$interaction")
                assertEquals(default, shadowOf(fab(elevation = FloatingActionButtonElevationSchema()), interaction), "$interaction")
            }
        }

        then { assertTrue(shadowOf(fab(), Interaction.HOVERED) > shadowOf(fab()), "it rises under the mouse") }
    }

    @Test
    fun aTapFiresOnClick() = tileScreenTest {
        forEachCase(Size.entries) { size ->
            aTapFiresOnClickOnce { fab(size, events = it) }
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { fab(visibility = it) }
    }
}

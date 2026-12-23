package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.Interaction
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.aTapFiresOnClickOnce
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.cornerOf
import dev.catbit.mosaic.client.test.support.eachInteractionHasItsOwnElevation
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.labelStart
import dev.catbit.mosaic.client.test.support.redColor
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
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ExtendedFloatingActionButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ExtendedFloatingActionButtonTileSchema.Size
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val LABEL = "Compose a message"

@OptIn(ExperimentalTestApi::class)
class ExtendedFloatingActionButtonTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val edit = IconSchema(name = "edit")

    private fun fab(
        size: Size = Size.DEFAULT,
        icon: IconSchema? = edit,
        expanded: Boolean? = null,
        shape: ShapeSchema? = null,
        containerColor: ColorSchema? = null,
        contentColor: ColorSchema? = null,
        elevation: FloatingActionButtonElevationSchema? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = emptyList()
    ) = ExtendedFloatingActionButtonTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        text = LABEL,
        icon = icon,
        expanded = expanded,
        size = size,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation
    )

    @Test
    fun eachSizeHasItsOwnHeight() = tileScreenTest {
        val expected = mapOf(Size.DEFAULT to 56, Size.SMALL to 56, Size.MEDIUM to 80, Size.LARGE to 96)

        Size.entries.forEach { size ->
            show(fab(size))
            assertEquals(expected.getValue(size), node().fetchSemanticsNode().size.height, "$size")
        }
    }

    @Test
    fun theIconComesBeforeTheLabelAtTheSizeAndDistanceOfTheButton() = tileScreenTest {
        val iconAndSpace = mapOf(Size.DEFAULT to 24 + 12, Size.SMALL to 24 + 8, Size.MEDIUM to 28 + 12, Size.LARGE to 36 + 16)

        Size.entries.forEach { size ->
            show(fab(size, icon = null))
            val alone = labelStart(LABEL)
            show(fab(size))
            assertEquals(iconAndSpace.getValue(size).toFloat(), labelStart(LABEL) - alone, 1f, "$size")
            val drawn = looks(fab(size, icon = edit.copy(color = red, size = 20)))
            assertEquals(20f + iconAndSpace.getValue(size) - mapOf(Size.MEDIUM to 28, Size.LARGE to 36).getOrElse(size) { 24 }, labelStart(LABEL) - alone, 1f, "$size: an icon keeps its own size")
            assertTrue(assertNotNull(drawn.boundsOf(redColor))[2] < labelStart(LABEL), "$size")
        }
    }

    @Test
    fun itCollapsesToTheIconAndOnlyWhenItHasOne() = tileScreenTest {
        Size.entries.forEach { size ->
            show(fab(size))
            val open = node().fetchSemanticsNode().size.width
            onNodeWithText(LABEL, useUnmergedTree = true).assertExists()

            val collapsed = looks(fab(size, icon = edit.copy(color = red), expanded = false))
            onAllNodesWithText(LABEL, useUnmergedTree = true).assertCountEquals(0)
            assertNotNull(collapsed.boundsOf(redColor), "$size")
            assertTrue(collapsed.width < open / 2, "$size: ${collapsed.width} of $open")

            show(fab(size, icon = null, expanded = false))
            onNodeWithText(LABEL, useUnmergedTree = true).assertExists()
        }
    }

    @Test
    fun updateTilesCollapsesAndExpandsIt() = tileScreenTest {
        show(fab(expanded = true))

        update("expanded" to false)
        onAllNodesWithText(LABEL, useUnmergedTree = true).assertCountEquals(0)

        update("expanded" to true)
        onNodeWithText(LABEL, useUnmergedTree = true).assertExists()
    }

    @Test
    fun everySizeTakesAShapeAndHasRoundedCornersWithoutOne() = tileScreenTest {
        Size.entries.forEach { size ->
            assertEquals(0, looks(fab(size, shape = ShapeSchema.Rectangle, containerColor = red)).cornerOf(redColor), "$size")
            assertTrue(looks(fab(size, containerColor = red)).cornerOf(redColor) > 0, "$size")
        }
    }

    @Test
    fun theContentColorContrastsWithTheContainerUnlessItIsSet() = tileScreenTest {
        val primary = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)

        Size.entries.forEach { size ->
            assertEquals(themeColor { primaryContainer }, looks(fab(size)).container(), "$size")
            assertEquals(themeColor { onPrimaryContainer }, label(LABEL).layoutInput.style.color, "$size")

            assertEquals(themeColor { this.primary }, looks(fab(size, containerColor = primary)).container(), "$size")
            assertEquals(themeColor { onPrimary }, label(LABEL).layoutInput.style.color, "$size")

            show(fab(size, containerColor = primary, contentColor = blue))
            assertEquals(blueColor, label(LABEL).layoutInput.style.color, "$size")
        }
    }

    @Test
    fun eachStateHasItsOwnElevationInEverySize() = tileScreenTest {
        Size.entries.forEach { size ->
            eachInteractionHasItsOwnElevation {
                fab(size, expanded = false, elevation = FloatingActionButtonElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }
            assertTrue(shadowOf(fab(size, expanded = false)) > 0, "$size: it is raised by default")
        }
    }

    @Test
    fun aTapFiresOnClick() = tileScreenTest {
        Size.entries.forEach { size -> aTapFiresOnClickOnce { fab(size, events = it) } }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { fab(visibility = it) } }
}

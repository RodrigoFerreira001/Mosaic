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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        val expected = given { mapOf(Size.DEFAULT to 56, Size.SMALL to 56, Size.MEDIUM to 80, Size.LARGE to 96) }

        forEachCase(Size.entries) { size ->
            whenever { show(fab(size)) }

            then { assertEquals(expected.getValue(size), node().fetchSemanticsNode().size.height, "$size") }
        }
    }

    @Test
    fun theIconComesBeforeTheLabelAtTheSizeAndDistanceOfTheButton() = tileScreenTest {
        val iconAndSpace = given { mapOf(Size.DEFAULT to 24 + 12, Size.SMALL to 24 + 8, Size.MEDIUM to 28 + 12, Size.LARGE to 36 + 16) }

        forEachCase(Size.entries) { size ->
            given { show(fab(size, icon = null)) }

            val alone = given { labelStart(LABEL) }

            given {
                show(fab(size))
                assertEquals(iconAndSpace.getValue(size).toFloat(), labelStart(LABEL) - alone, 1f, "$size")
            }

            val drawn = whenever { looks(fab(size, icon = edit.copy(color = red, size = 20))) }

            then {
                assertEquals(20f + iconAndSpace.getValue(size) - mapOf(Size.MEDIUM to 28, Size.LARGE to 36).getOrElse(size) { 24 }, labelStart(LABEL) - alone, 1f, "$size: an icon keeps its own size")
                assertTrue(assertNotNull(drawn.boundsOf(redColor))[2] < labelStart(LABEL), "$size")
            }
        }
    }

    @Test
    fun itCollapsesToTheIconAndOnlyWhenItHasOne() = tileScreenTest {
        forEachCase(Size.entries) { size ->
            val open = given {
                show(fab(size))
                onNodeWithText(LABEL, useUnmergedTree = true).assertExists()
                node().fetchSemanticsNode().size.width
            }

            case("with an icon") {
                val collapsed = whenever { looks(fab(size, icon = edit.copy(color = red), expanded = false)) }

                then {
                    onAllNodesWithText(LABEL, useUnmergedTree = true).assertCountEquals(0)
                    assertNotNull(collapsed.boundsOf(redColor))
                    assertTrue(collapsed.width < open / 2, "${collapsed.width} of $open")
                }
            }

            case("without an icon") {
                whenever { show(fab(size, icon = null, expanded = false)) }

                then { onNodeWithText(LABEL, useUnmergedTree = true).assertExists() }
            }
        }
    }

    @Test
    fun updateTilesCollapsesAndExpandsIt() = tileScreenTest {
        given {
            show(fab(expanded = true))
            update("expanded" to false)
            onAllNodesWithText(LABEL, useUnmergedTree = true).assertCountEquals(0)
        }

        whenever { update("expanded" to true) }

        then { onNodeWithText(LABEL, useUnmergedTree = true).assertExists() }
    }

    @Test
    fun everySizeTakesAShapeAndHasRoundedCornersWithoutOne() = tileScreenTest {
        forEachCase(Size.entries) { size ->
            val (rectangle, default) = whenever { listOf(ShapeSchema.Rectangle, null).map { looks(fab(size, shape = it, containerColor = red)).cornerOf(redColor) } }

            then {
                assertEquals(0, rectangle)
                assertTrue(default > 0, "$default")
            }
        }
    }

    @Test
    fun theContentColorContrastsWithTheContainerUnlessItIsSet() = tileScreenTest {
        val primary = given { ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY) }

        forEachCase(Size.entries) { size ->
            given {
                assertEquals(themeColor { primaryContainer }, looks(fab(size)).container(), "$size")
                assertEquals(themeColor { onPrimaryContainer }, label(LABEL).layoutInput.style.color, "$size")
                assertEquals(themeColor { this.primary }, looks(fab(size, containerColor = primary)).container(), "$size")
                assertEquals(themeColor { onPrimary }, label(LABEL).layoutInput.style.color, "$size")
            }

            whenever { show(fab(size, containerColor = primary, contentColor = blue)) }

            then { assertEquals(blueColor, label(LABEL).layoutInput.style.color, "$size") }
        }
    }

    @Test
    fun eachStateHasItsOwnElevationInEverySize() = tileScreenTest {
        forEachCase(Size.entries) { size ->
            eachInteractionHasItsOwnElevation {
                fab(size, expanded = false, elevation = FloatingActionButtonElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }

            then { assertTrue(shadowOf(fab(size, expanded = false)) > 0, "$size: it is raised by default") }
        }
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

package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.foundation.background
import androidx.compose.runtime.key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.Interaction
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.eachInteractionHasItsOwnElevation
import dev.catbit.mosaic.client.test.support.flipsAndTellsOnEachTap
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.labelStart
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.spaceAfterLabel
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ToggleButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ToggleButtonTileSchema.Type
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val LABEL = "Favorite places"

@OptIn(ExperimentalTestApi::class)
class ToggleButtonTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun toggle(
        type: Type = Type.DEFAULT,
        checked: Boolean = false,
        text: String? = LABEL,
        icon: IconSchema? = null,
        enabled: Boolean? = null,
        shapes: ToggleButtonShapesSchema? = null,
        colors: ToggleButtonColorsSchema? = null,
        elevation: ButtonElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        contentPadding: PaddingSchema? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = emptyList()
    ) = ToggleButtonTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        checked = checked,
        text = text,
        icon = icon,
        enabled = enabled,
        buttonType = type,
        shapes = shapes,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding
    )

    @Test
    fun eachVariantHasItsOwnColorsInEachState() = tileScreenTest {
        val expected = mapOf(
            (Type.DEFAULT to false) to (themeColor { surfaceContainer } to themeColor { onSurfaceVariant }),
            (Type.DEFAULT to true) to (themeColor { primary } to themeColor { onPrimary }),
            (Type.ELEVATED to false) to (themeColor { surfaceContainerLow } to themeColor { primary }),
            (Type.ELEVATED to true) to (themeColor { primary } to themeColor { onPrimary }),
            (Type.TONAL to false) to (themeColor { secondaryContainer } to themeColor { onSecondaryContainer }),
            (Type.TONAL to true) to (themeColor { secondary } to themeColor { onSecondary }),
            (Type.OUTLINED to false) to (themeColor { background } to themeColor { onSurfaceVariant }),
            (Type.OUTLINED to true) to (themeColor { inverseSurface } to themeColor { inverseOnSurface })
        )

        expected.forEach { (key, colors) ->
            assertEquals(colors.first, looks(toggle(key.first, key.second)).container(), "$key container")
            assertEquals(colors.second, label(LABEL).layoutInput.style.color, "$key content")
        }
    }

    @Test
    fun theColorsOfEachStateApplyOnlyToItInEveryVariant() = tileScreenTest {
        Type.entries.forEach { type ->
            suspend fun check(tile: TileSchema, applied: Boolean, name: String) {
                assertEquals(applied, looks(tile).container() == redColor, "$type, $name: container")
                assertEquals(applied, label(LABEL).layoutInput.style.color == blueColor, "$type, $name: content")
            }

            val unchecked = ToggleButtonColorsSchema(containerColor = red, contentColor = blue)
            check(toggle(type, colors = unchecked), true, "unchecked")
            check(toggle(type, colors = unchecked, checked = true), false, "unchecked colors while checked")

            val checked = ToggleButtonColorsSchema(checkedContainerColor = red, checkedContentColor = blue)
            check(toggle(type, colors = checked, checked = true), true, "checked")
            check(toggle(type, colors = checked), false, "checked colors while unchecked")

            val disabled = ToggleButtonColorsSchema(disabledContainerColor = red, disabledContentColor = blue)
            check(toggle(type, colors = disabled, enabled = false), true, "disabled")
            check(toggle(type, colors = disabled), false, "disabled colors while enabled")
        }
    }

    @Test
    fun theIconComesBeforeTheLabelEightDpAway() = tileScreenTest {
        show(toggle())
        val padding = labelStart(LABEL)

        listOf(null to 20, 30 to 30).forEach { (size, drawnAt) ->
            val drawn = looks(toggle(icon = IconSchema("star", red, size)))
            assertEquals(padding + drawnAt + 8, labelStart(LABEL), 1f, "size $size")
            assertTrue(assertNotNull(drawn.boundsOf(redColor))[2] < labelStart(LABEL))
        }
    }

    @Test
    fun withOnlyAnIconThereIsNoLabelNorItsSpacing() = tileScreenTest {
        val drawn = looks(toggle(text = null, icon = IconSchema("star", red, 40)))

        onAllNodesWithText(LABEL, useUnmergedTree = true).assertCountEquals(0)
        val icon = assertNotNull(drawn.boundsOf(redColor))
        assertEquals(icon[0].toFloat(), (drawn.width - 1 - icon[2]).toFloat(), 1f, "it is centered")
    }

    @Test
    fun eachStateHasItsOwnShapeInEveryVariant() = tileScreenTest {
        val colors = ToggleButtonColorsSchema(containerColor = red, checkedContainerColor = red)
        val square = ShapeSchema.Rectangle
        val cut = ShapeSchema.CutCornerRectangle(RadiusSchema(12, 12, 12, 12))
        val flat = ElevationSchema.Dp(0).let { ButtonElevationSchema(it, it, it, it, it) }
        val shapes = ToggleButtonShapesSchema(shape = square, pressedShape = cut, checkedShape = ShapeSchema.CutCornerRectangle(RadiusSchema(6, 6, 6, 6)))

        Type.entries.forEach { type ->
            assertEquals(0, looks(toggle(type, colors = colors, shapes = shapes, elevation = flat)).corner(), "$type resting")
            node().performTouchInput { down(center) }
            mainClock.advanceTimeBy(1000)
            waitForIdle()
            assertEquals(12f, pixels().corner().toFloat(), 2.5f, "$type pressed")
            node().performTouchInput { up() }
            assertEquals(6f, looks(toggle(type, colors = colors, shapes = shapes, elevation = flat, checked = true)).corner().toFloat(), 1.5f, "$type checked")
        }
    }

    @Test
    fun aShapeLeftOutKeepsTheDefaultOfItsState() = tileScreenTest {
        val onlyPressed = ToggleButtonShapesSchema(pressedShape = ShapeSchema.Rectangle)

        Type.entries.forEach { type ->
            val round = looks(toggle(type))
            val checked = looks(toggle(type, checked = true))
            assertTrue(checked.corner() < round.corner(), "$type: checking it squares it")
            assertTrue(round.sameAs(looks(toggle(type, shapes = onlyPressed))), "$type")
            assertTrue(checked.sameAs(looks(toggle(type, shapes = onlyPressed, checked = true))), "$type checked")
        }
    }

    @Test
    fun theBorderReplacesTheOutlineOnlyTheUncheckedOutlinedVariantHas() = tileScreenTest {
        val colors = ToggleButtonColorsSchema(containerColor = red, checkedContainerColor = red)
        val shapes = ToggleButtonShapesSchema(shape = ShapeSchema.Rectangle, checkedShape = ShapeSchema.Rectangle)

        Type.entries.forEach { type ->
            listOf(false, true).forEach { checked ->
                val custom = looks(toggle(type, checked, colors = colors, shapes = shapes, border = BorderStrokeSchema(blue, 3)))
                assertEquals(listOf(blueColor, redColor), listOf(custom.at(20, 2), custom.at(20, 4)), "$type, checked $checked")
                val default = looks(toggle(type, checked, colors = colors, shapes = shapes))
                assertEquals(type == Type.OUTLINED && !checked, default.at(20, 0) != redColor, "$type, checked $checked: default outline")
            }
        }
    }

    @Test
    fun theContentPaddingReplacesTheDefault() = tileScreenTest {
        Type.entries.forEach { type ->
            show(toggle(type, contentPadding = PaddingSchema(top = 30, end = 50, bottom = 40, start = 5)))

            assertEquals(5f, labelStart(LABEL), 1f, "$type")
            assertEquals(50f, spaceAfterLabel(LABEL), 1f, "$type")
            val label = onNodeWithText(LABEL, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val tile = node().fetchSemanticsNode().boundsInRoot
            assertEquals(listOf(30f, 40f), listOf(label.top - tile.top, tile.bottom - label.bottom), "$type")
        }
    }

    @Test
    fun eachStateHasItsOwnElevationInEveryVariant() = tileScreenTest {
        Type.entries.forEach { type ->
            eachInteractionHasItsOwnElevation {
                toggle(type, elevation = ButtonElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }
            assertEquals(type == Type.ELEVATED, shadowOf(toggle(type)) > 0, "$type: only the elevated one is raised by default")
        }
    }

    @Test
    fun aDisabledButtonIgnoresTaps() = tileScreenTest {
        Type.entries.forEach { isDisabledForReal(toggle(it, enabled = false, events = checkListeners)) }
    }

    @Test
    fun eachTapFlipsItAndFiresTheTriggers() = tileScreenTest {
        Type.entries.forEach { type -> flipsAndTellsOnEachTap({ (it as ToggleButtonTileSchema).checked }) { toggle(type, events = it) } }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { toggle(visibility = it) } }
}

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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        val expected = given {
            mapOf(
                (Type.DEFAULT to false) to (themeColor { surfaceContainer } to themeColor { onSurfaceVariant }),
                (Type.DEFAULT to true) to (themeColor { primary } to themeColor { onPrimary }),
                (Type.ELEVATED to false) to (themeColor { surfaceContainerLow } to themeColor { primary }),
                (Type.ELEVATED to true) to (themeColor { primary } to themeColor { onPrimary }),
                (Type.TONAL to false) to (themeColor { secondaryContainer } to themeColor { onSecondaryContainer }),
                (Type.TONAL to true) to (themeColor { secondary } to themeColor { onSecondary }),
                (Type.OUTLINED to false) to (themeColor { background } to themeColor { onSurfaceVariant }),
                (Type.OUTLINED to true) to (themeColor { inverseSurface } to themeColor { inverseOnSurface })
            )
        }

        forEachCase(expected) { (key, colors) ->
            val results = whenever {
                mapOf(
                    "$key container" to looks(toggle(key.first, key.second)).container(),
                    "$key content" to label(LABEL).layoutInput.style.color
                )
            }

            then {
                assertEquals(
                    mapOf(
                        "$key container" to colors.first,
                        "$key content" to colors.second
                    ),
                    results
                )
            }
        }
    }

    @Test
    fun theColorsOfEachStateApplyOnlyToItInEveryVariant() = tileScreenTest {
        class Applied(val name: String, val colors: ToggleButtonColorsSchema, val checked: Boolean, val enabled: Boolean, val applied: Boolean) {
            override fun toString() = name
        }

        val table = given {
            val unchecked = ToggleButtonColorsSchema(containerColor = red, contentColor = blue)
            val checked = ToggleButtonColorsSchema(checkedContainerColor = red, checkedContentColor = blue)
            val disabled = ToggleButtonColorsSchema(disabledContainerColor = red, disabledContentColor = blue)
            listOf(
                Applied("unchecked", unchecked, checked = false, enabled = true, applied = true),
                Applied("unchecked colors while checked", unchecked, checked = true, enabled = true, applied = false),
                Applied("checked", checked, checked = true, enabled = true, applied = true),
                Applied("checked colors while unchecked", checked, checked = false, enabled = true, applied = false),
                Applied("disabled", disabled, checked = false, enabled = false, applied = true),
                Applied("disabled colors while enabled", disabled, checked = false, enabled = true, applied = false)
            )
        }

        forEachCase(Type.entries) { type ->
            forEachCase(table) { row ->
                val drawn = whenever { looks(toggle(type, colors = row.colors, checked = row.checked, enabled = row.enabled)) }

                then {
                    assertEquals(row.applied, drawn.container() == redColor, "container")
                    assertEquals(row.applied, label(LABEL).layoutInput.style.color == blueColor, "content")
                }
            }
        }
    }

    @Test
    fun theIconComesBeforeTheLabelEightDpAway() = tileScreenTest {
        given { show(toggle()) }

        val padding = given { labelStart(LABEL) }

        forEachCase(listOf(null to 20, 30 to 30)) { (size, drawnAt) ->
            val drawn = whenever { looks(toggle(icon = IconSchema("star", red, size))) }

            then {
                assertEquals(padding + drawnAt + 8, labelStart(LABEL), 1f, "size $size")
                assertTrue(assertNotNull(drawn.boundsOf(redColor))[2] < labelStart(LABEL), "$size")
            }
        }
    }

    @Test
    fun withOnlyAnIconThereIsNoLabelNorItsSpacing() = tileScreenTest {
        val drawn = whenever { looks(toggle(text = null, icon = IconSchema("star", red, 40))) }

        then {
            onAllNodesWithText(LABEL, useUnmergedTree = true).assertCountEquals(0)
            val icon = assertNotNull(drawn.boundsOf(redColor))
            assertEquals(icon[0].toFloat(), (drawn.width - 1 - icon[2]).toFloat(), 1f, "it is centered")
        }
    }

    @Test
    fun eachStateHasItsOwnShapeInEveryVariant() = tileScreenTest {
        val colors = given { ToggleButtonColorsSchema(containerColor = red, checkedContainerColor = red) }

        val square = given { ShapeSchema.Rectangle }

        val cut = given { ShapeSchema.CutCornerRectangle(RadiusSchema(12, 12, 12, 12)) }

        val flat = given { ElevationSchema.Dp(0).let { ButtonElevationSchema(it, it, it, it, it) } }

        val shapes = given {
            ToggleButtonShapesSchema(shape = square, pressedShape = cut, checkedShape = ShapeSchema.CutCornerRectangle(RadiusSchema(6, 6, 6, 6)))
        }

        forEachCase(Type.entries) { type ->
            case("resting") {
                val drawn = whenever { looks(toggle(type, colors = colors, shapes = shapes, elevation = flat)) }

                then { assertEquals(0, drawn.corner()) }
            }

            case("pressed") {
                val drawn = whenever {
                    node().performTouchInput { down(center) }
                    mainClock.advanceTimeBy(1000)
                    waitForIdle()
                    pixels().also { node().performTouchInput { up() } }
                }

                then { assertEquals(12f, drawn.corner().toFloat(), 2.5f) }
            }

            case("checked") {
                val drawn = whenever { looks(toggle(type, colors = colors, shapes = shapes, elevation = flat, checked = true)) }

                then { assertEquals(6f, drawn.corner().toFloat(), 1.5f) }
            }
        }
    }

    @Test
    fun aShapeLeftOutKeepsTheDefaultOfItsState() = tileScreenTest {
        val onlyPressed = given { ToggleButtonShapesSchema(pressedShape = ShapeSchema.Rectangle) }

        forEachCase(Type.entries) { type ->
            val (round, checked) = given { looks(toggle(type)) to looks(toggle(type, checked = true)) }

            val (resting, restingChecked) = whenever {
                looks(toggle(type, shapes = onlyPressed)) to looks(toggle(type, shapes = onlyPressed, checked = true))
            }

            then {
                assertTrue(checked.corner() < round.corner(), "checking it squares it")
                assertTrue(round.sameAs(resting))
                assertTrue(checked.sameAs(restingChecked), "checked")
            }
        }
    }

    @Test
    fun theBorderReplacesTheOutlineOnlyTheUncheckedOutlinedVariantHas() = tileScreenTest {
        val colors = given { ToggleButtonColorsSchema(containerColor = red, checkedContainerColor = red) }

        val shapes = given { ToggleButtonShapesSchema(shape = ShapeSchema.Rectangle, checkedShape = ShapeSchema.Rectangle) }

        forEachCase(Type.entries) { type ->
            forEachCase(listOf(false, true)) { checked ->
                val custom = given { looks(toggle(type, checked, colors = colors, shapes = shapes, border = BorderStrokeSchema(blue, 3))) }

                given { assertEquals(listOf(blueColor, redColor), listOf(custom.at(20, 2), custom.at(20, 4)), "$type, checked $checked") }

                val default = whenever { looks(toggle(type, checked, colors = colors, shapes = shapes)) }

                then { assertEquals(type == Type.OUTLINED && !checked, default.at(20, 0) != redColor, "$type, checked $checked: default outline") }
            }
        }
    }

    @Test
    fun theContentPaddingReplacesTheDefault() = tileScreenTest {
        forEachCase(Type.entries) { type ->
            given {
                show(toggle(type, contentPadding = PaddingSchema(top = 30, end = 50, bottom = 40, start = 5)))
                assertEquals(5f, labelStart(LABEL), 1f, "$type")
                assertEquals(50f, spaceAfterLabel(LABEL), 1f, "$type")
            }

            val label = whenever { onNodeWithText(LABEL, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot }

            then {
                val tile = node().fetchSemanticsNode().boundsInRoot
                assertEquals(listOf(30f, 40f), listOf(label.top - tile.top, tile.bottom - label.bottom), "$type")
            }
        }
    }

    @Test
    fun eachStateHasItsOwnElevationInEveryVariant() = tileScreenTest {
        forEachCase(Type.entries) { type ->
            eachInteractionHasItsOwnElevation {
                toggle(type, elevation = ButtonElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }

            then { assertEquals(type == Type.ELEVATED, shadowOf(toggle(type)) > 0, "$type: only the elevated one is raised by default") }
        }
    }

    @Test
    fun aDisabledButtonIgnoresTaps() = tileScreenTest {
        forEachCase(Type.entries) { type ->
            isDisabledForReal(toggle(type, enabled = false, events = checkListeners))
        }
    }

    @Test
    fun eachTapFlipsItAndFiresTheTriggers() = tileScreenTest {
        forEachCase(Type.entries) { type ->
            flipsAndTellsOnEachTap({ (it as ToggleButtonTileSchema).checked }) { toggle(type, events = it) }
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { toggle(visibility = it) }
    }
}

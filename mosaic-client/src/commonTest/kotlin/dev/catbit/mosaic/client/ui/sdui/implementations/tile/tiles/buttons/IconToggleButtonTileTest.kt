package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.foundation.background
import androidx.compose.runtime.key
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.flipsAndTellsOnEachTap
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconToggleButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconToggleButtonTileSchema.Type
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class IconToggleButtonTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val redContainers = IconToggleButtonColorsSchema(containerColor = red, checkedContainerColor = red)

    private fun toggle(
        type: Type = Type.DEFAULT,
        checked: Boolean = false,
        icon: IconSchema = IconSchema(name = "star"),
        checkedIcon: IconSchema? = null,
        enabled: Boolean? = null,
        colors: IconToggleButtonColorsSchema? = null,
        shape: ShapeSchema? = null,
        border: BorderStrokeSchema? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = emptyList()
    ) = IconToggleButtonTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        icon = icon,
        checked = checked,
        checkedIcon = checkedIcon,
        enabled = enabled,
        buttonType = type,
        colors = colors,
        shape = shape,
        border = border
    )

    @Test
    fun eachVariantHasItsOwnColorsInEachState() = tileScreenTest {
        val expected = given {
            mapOf(
                (Type.DEFAULT to false) to (themeColor { background } to themeColor { onBackground }),
                (Type.DEFAULT to true) to (themeColor { background } to themeColor { primary }),
                (Type.FILLED to false) to (themeColor { surfaceContainer } to themeColor { onSurfaceVariant }),
                (Type.FILLED to true) to (themeColor { primary } to themeColor { onPrimary }),
                (Type.FILLED_TONAL to false) to (themeColor { secondaryContainer } to themeColor { onSecondaryContainer }),
                (Type.FILLED_TONAL to true) to (themeColor { secondary } to themeColor { onSecondary }),
                (Type.OUTLINED to false) to (themeColor { background } to themeColor { onBackground }),
                (Type.OUTLINED to true) to (themeColor { inverseSurface } to themeColor { inverseOnSurface })
            )
        }

        forEachCase(expected) { (key, colors) ->
            val drawn = whenever { looks(toggle(key.first, key.second)) }

            then {
                assertEquals(colors.first, drawn.container(), "$key container")
                assertNotNull(drawn.boundsOf(colors.second), "$key content")
            }
        }
    }

    @Test
    fun theColorsOfEachStateApplyOnlyToItInEveryVariant() = tileScreenTest {
        class Applied(val name: String, val colors: IconToggleButtonColorsSchema, val checked: Boolean, val enabled: Boolean, val applied: Boolean) {
            override fun toString() = name
        }

        val table = given {
            val unchecked = IconToggleButtonColorsSchema(containerColor = red, contentColor = blue)
            val checked = IconToggleButtonColorsSchema(checkedContainerColor = red, checkedContentColor = blue)
            val disabled = IconToggleButtonColorsSchema(disabledContainerColor = red, disabledContentColor = blue)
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
                    assertEquals(row.applied, drawn.boundsOf(blueColor) != null, "content")
                }
            }
        }
    }

    @Test
    fun theCheckedIconIsDrawnOnlyWhileChecked() = tileScreenTest {
        val star = given { IconSchema("star", red, 24) }
        val add = given { IconSchema("add", blue, 24) }
        val off = given { looks(toggle(icon = star, checkedIcon = add)) }

        val without = given { looks(toggle(icon = star, checked = true)) }

        given { assertTrue(off.boundsOf(redColor) != null && off.boundsOf(blueColor) == null) }

        val on = whenever { looks(toggle(icon = star, checkedIcon = add, checked = true)) }

        then {
            assertTrue(on.boundsOf(redColor) == null && on.boundsOf(blueColor) != null)
            assertNotNull(without.boundsOf(redColor), "without one, the icon stays")
        }
    }

    @Test
    fun anIconWithoutSizeIsTwentyFourDpAndOneWithSizeKeepsIt() = tileScreenTest {
        val (standard, larger) = given { listOf(24, 34).map { looks(toggle(icon = IconSchema("star", red, it))) } }

        val default = whenever { looks(toggle(icon = IconSchema("star", red))) }

        then {
            assertTrue(default.sameAs(standard))
            assertFalse(default.sameAs(larger))
        }
    }

    @Test
    fun everyVariantTakesAShapeAndIsRoundWithoutOne() = tileScreenTest {
        val colors = given { IconToggleButtonColorsSchema(containerColor = red) }

        forEachCase(Type.entries) { type ->
            val (default, rectangle) = whenever { listOf(null, ShapeSchema.Rectangle).map { looks(toggle(type, colors = colors, shape = it)).corner() } }

            then {
                assertTrue(default > 8, "$default")
                assertEquals(0, rectangle)
            }
        }
    }

    @Test
    fun theOutlinedVariantTakesABorderInBothStates() = tileScreenTest {
        forEachCase(listOf(false, true)) { checked ->
            val shown = whenever {
                looks(toggle(Type.OUTLINED, checked, colors = redContainers, shape = ShapeSchema.Rectangle, border = BorderStrokeSchema(blue, 3)))
            }

            then { assertEquals(blueColor, shown.at(20, 2), "checked $checked") }
        }
    }

    @Test
    fun theOutlinedVariantHasItsOwnOutlineOnlyWhileUnchecked() = tileScreenTest {
        val outlined = given { toggle(Type.OUTLINED, colors = redContainers, shape = ShapeSchema.Rectangle) }

        val (unchecked, checked) = whenever { listOf(false, true).map { looks(outlined.copy(checked = it)).at(20, 0) } }

        then {
            assertNotEquals(redColor, unchecked)
            assertEquals(redColor, checked)
        }
    }

    @Test
    fun theOtherVariantsHaveNoOutlineAndTakeNoBorder() = tileScreenTest {
        forEachCase((Type.entries - Type.OUTLINED)) { type ->
            forEachCase(listOf(false, true)) { checked ->
                forEachCase(listOf(null, BorderStrokeSchema(blue, 3))) { border ->
                    val shown = whenever { looks(toggle(type, checked, colors = redContainers, shape = ShapeSchema.Rectangle, border = border)) }

                    then { assertEquals(redColor, shown.at(20, 0), "$type, checked $checked, with $border") }
                }
            }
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
            flipsAndTellsOnEachTap({ (it as IconToggleButtonTileSchema).checked }) { toggle(type, events = it) }
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { toggle(visibility = it) }
    }
}

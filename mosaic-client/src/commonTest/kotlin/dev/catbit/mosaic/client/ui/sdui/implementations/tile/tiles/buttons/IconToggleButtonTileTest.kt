package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.foundation.background
import androidx.compose.runtime.key
import androidx.compose.ui.graphics.PixelMap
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
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class IconToggleButtonTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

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
        val expected = mapOf(
            (Type.DEFAULT to false) to (themeColor { background } to themeColor { onBackground }),
            (Type.DEFAULT to true) to (themeColor { background } to themeColor { primary }),
            (Type.FILLED to false) to (themeColor { surfaceContainer } to themeColor { onSurfaceVariant }),
            (Type.FILLED to true) to (themeColor { primary } to themeColor { onPrimary }),
            (Type.FILLED_TONAL to false) to (themeColor { secondaryContainer } to themeColor { onSecondaryContainer }),
            (Type.FILLED_TONAL to true) to (themeColor { secondary } to themeColor { onSecondary }),
            (Type.OUTLINED to false) to (themeColor { background } to themeColor { onBackground }),
            (Type.OUTLINED to true) to (themeColor { inverseSurface } to themeColor { inverseOnSurface })
        )

        expected.forEach { (key, colors) ->
            val drawn = looks(toggle(key.first, key.second))
            assertEquals(colors.first, drawn.container(), "$key container")
            assertNotNull(drawn.boundsOf(colors.second), "$key content")
        }
    }

    @Test
    fun theColorsOfEachStateApplyOnlyToItInEveryVariant() = tileScreenTest {
        Type.entries.forEach { type ->
            fun check(drawn: PixelMap, applied: Boolean, name: String) {
                assertEquals(applied, drawn.container() == redColor, "$type, $name: container")
                assertEquals(applied, drawn.boundsOf(blueColor) != null, "$type, $name: content")
            }

            val unchecked = IconToggleButtonColorsSchema(containerColor = red, contentColor = blue)
            check(looks(toggle(type, colors = unchecked)), true, "unchecked")
            check(looks(toggle(type, colors = unchecked, checked = true)), false, "unchecked colors while checked")

            val checked = IconToggleButtonColorsSchema(checkedContainerColor = red, checkedContentColor = blue)
            check(looks(toggle(type, colors = checked, checked = true)), true, "checked")
            check(looks(toggle(type, colors = checked)), false, "checked colors while unchecked")

            val disabled = IconToggleButtonColorsSchema(disabledContainerColor = red, disabledContentColor = blue)
            check(looks(toggle(type, colors = disabled, enabled = false)), true, "disabled")
            check(looks(toggle(type, colors = disabled)), false, "disabled colors while enabled")
        }
    }

    @Test
    fun theCheckedIconIsDrawnOnlyWhileChecked() = tileScreenTest {
        val star = IconSchema("star", red, 24)
        val add = IconSchema("add", blue, 24)

        val off = looks(toggle(icon = star, checkedIcon = add))
        assertTrue(off.boundsOf(redColor) != null && off.boundsOf(blueColor) == null)
        val on = looks(toggle(icon = star, checkedIcon = add, checked = true))
        assertTrue(on.boundsOf(redColor) == null && on.boundsOf(blueColor) != null)
        assertNotNull(looks(toggle(icon = star, checked = true)).boundsOf(redColor), "without one, the icon stays")
    }

    @Test
    fun anIconWithoutSizeIsTwentyFourDpAndOneWithSizeKeepsIt() = tileScreenTest {
        val default = looks(toggle(icon = IconSchema("star", red)))
        assertTrue(default.sameAs(looks(toggle(icon = IconSchema("star", red, 24)))))
        assertFalse(default.sameAs(looks(toggle(icon = IconSchema("star", red, 34)))))
    }

    @Test
    fun everyVariantTakesAShapeAndIsRoundWithoutOne() = tileScreenTest {
        val colors = IconToggleButtonColorsSchema(containerColor = red)

        Type.entries.forEach { type ->
            assertTrue(looks(toggle(type, colors = colors)).corner() > 8, "$type is round")
            assertEquals(0, looks(toggle(type, colors = colors, shape = ShapeSchema.Rectangle)).corner(), "$type")
        }
    }

    @Test
    fun onlyTheOutlinedVariantTakesABorderAndItLosesItsOwnWhileChecked() = tileScreenTest {
        val colors = IconToggleButtonColorsSchema(containerColor = red, checkedContainerColor = red)

        Type.entries.forEach { type ->
            listOf(false, true).forEach { checked ->
                val custom = looks(toggle(type, checked, colors = colors, shape = ShapeSchema.Rectangle, border = BorderStrokeSchema(blue, 3)))
                val default = looks(toggle(type, checked, colors = colors, shape = ShapeSchema.Rectangle))
                assertEquals(if (type == Type.OUTLINED) blueColor else redColor, custom.at(20, 2), "$type, checked $checked")
                assertEquals(type == Type.OUTLINED && !checked, default.at(20, 0) != redColor, "$type, checked $checked: default outline")
            }
        }
    }

    @Test
    fun aDisabledButtonIgnoresTaps() = tileScreenTest {
        Type.entries.forEach { isDisabledForReal(toggle(it, enabled = false, events = checkListeners)) }
    }

    @Test
    fun eachTapFlipsItAndFiresTheTriggers() = tileScreenTest {
        Type.entries.forEach { type -> flipsAndTellsOnEachTap({ (it as IconToggleButtonTileSchema).checked }) { toggle(type, events = it) } }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { toggle(visibility = it) } }
}

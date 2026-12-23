package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.foundation.background
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.IntSize
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.Interaction
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.aTapFiresOnClickOnce
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.eachInteractionHasItsOwnElevation
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.labelStart
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.spaceAfterLabel
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema.IconPosition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema.Type
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.toPersistentList
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ButtonTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun button(
        type: Type = Type.FILLED,
        icon: IconSchema? = null,
        iconPosition: IconPosition = IconPosition.START,
        shape: ShapeSchema? = null,
        colors: ButtonColorsSchema? = null,
        elevation: ButtonElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        contentPadding: PaddingSchema? = null,
        loading: Boolean = false,
        enabled: Boolean = true,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = listOf(listener("click", EventTriggers.onClick()))
    ) = ButtonTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        text = "Save changes",
        icon = icon,
        buttonType = type,
        shape = shape,
        loading = loading,
        enabled = enabled,
        iconPosition = iconPosition,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding
    )

    @Test
    fun eachVariantHasItsOwnContainerAndContentColors() = tileScreenTest {
        val expected = mapOf(
            Type.FILLED to (themeColor { primary } to themeColor { onPrimary }),
            Type.ELEVATED to (themeColor { surfaceContainerLow } to themeColor { primary }),
            Type.FILLED_TONAL to (themeColor { secondaryContainer } to themeColor { onSecondaryContainer }),
            Type.OUTLINED to (themeColor { background } to themeColor { onSurfaceVariant }),
            Type.TEXT to (themeColor { background } to themeColor { primary })
        )

        Type.entries.forEach { type ->
            val (container, content) = expected.getValue(type)
            assertEquals(container, looks(button(type)).container(), "$type container")
            assertEquals(content, label("Save changes").layoutInput.style.color, "$type content")
        }
    }

    @Test
    fun aColorThatIsSetReplacesOnlyItselfInEveryVariant() = tileScreenTest {
        Type.entries.forEach { type ->
            val container = looks(button(type)).container()
            val content = label("Save changes").layoutInput.style.color

            assertEquals(redColor, looks(button(type, colors = ButtonColorsSchema(containerColor = red))).container(), "$type")
            assertEquals(content, label("Save changes").layoutInput.style.color, "$type")

            assertEquals(container, looks(button(type, colors = ButtonColorsSchema(contentColor = blue))).container(), "$type")
            assertEquals(blueColor, label("Save changes").layoutInput.style.color, "$type")
        }
    }

    @Test
    fun theDisabledColorsApplyOnlyWhileDisabledInEveryVariant() = tileScreenTest {
        val colors = ButtonColorsSchema(disabledContainerColor = red, disabledContentColor = blue)

        Type.entries.forEach { type ->
            assertEquals(redColor, looks(button(type, colors = colors, enabled = false)).container(), "$type")
            assertEquals(blueColor, label("Save changes").layoutInput.style.color, "$type")

            assertNotEquals(redColor, looks(button(type, colors = colors)).container(), "$type")
            assertNotEquals(blueColor, label("Save changes").layoutInput.style.color, "$type")
        }
    }

    @Test
    fun theIconSitsOnItsSideEightDpFromTheLabel() = tileScreenTest {
        val icon = IconSchema(name = "star", color = red, size = 24)

        show(button())
        val padding = labelStart("Save changes")
        assertEquals(padding, spaceAfterLabel("Save changes"), 1f)

        val start = looks(button(icon = icon))
        assertEquals(padding + 24 + 8, labelStart("Save changes"), 1f)
        assertEquals(padding, spaceAfterLabel("Save changes"), 1f)
        assertTrue(assertNotNull(start.boundsOf(redColor))[2] < labelStart("Save changes"))

        val end = looks(button(icon = icon, iconPosition = IconPosition.END))
        assertEquals(padding, labelStart("Save changes"), 1f)
        assertEquals(padding + 24 + 8, spaceAfterLabel("Save changes"), 1f)
        assertTrue(assertNotNull(end.boundsOf(redColor))[0] > end.width - spaceAfterLabel("Save changes"))
    }

    @Test
    fun everyVariantTakesAShapeAndIsFullyRoundedWithoutOne() = tileScreenTest {
        val colors = ButtonColorsSchema(containerColor = red)

        Type.entries.forEach { type ->
            val default = looks(button(type, colors = colors))
            assertTrue(default.corner() > 8, "$type is fully rounded")
            assertEquals(0, looks(button(type, colors = colors, shape = ShapeSchema.Rectangle)).corner(), "$type")
            val medium = looks(button(type, colors = colors, shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM))).corner()
            assertTrue(medium in 1 until default.corner(), "$type: medium starts at $medium")
        }
    }

    @Test
    fun theBorderFollowsTheShapeInEveryVariantAndReplacesTheOutline() = tileScreenTest {
        val cut = ShapeSchema.CutCornerRectangle(RadiusSchema(12, 12, 12, 12))
        Type.entries.forEach { type ->
            val drawn = looks(button(type, shape = cut, colors = ButtonColorsSchema(containerColor = red), border = BorderStrokeSchema(blue, 2)))
            assertEquals(blueColor, drawn.at(drawn.width / 2, 0), "$type")
            assertEquals(blueColor, drawn.at(drawn.width / 2, 1), "$type")
            assertEquals(redColor, drawn.at(drawn.width / 2, 3), "$type")
            assertEquals(themeColor { background }, drawn.at(0, 0), "$type: the corner is cut off")
        }

        Type.entries.forEach { type ->
            val drawn = looks(button(type, shape = ShapeSchema.Rectangle, colors = ButtonColorsSchema(containerColor = red)))
            assertEquals(type == Type.OUTLINED, drawn.at(drawn.width / 2, 0) != redColor, "$type: only the outlined one has an outline")
        }
    }

    @Test
    fun theContentPaddingReplacesTheDefaultOfEveryVariant() = tileScreenTest {
        Type.entries.forEach { type ->
            show(button(type))
            assertEquals(if (type == Type.TEXT) 12f else 24f, labelStart("Save changes"), 1f, "$type")

            show(button(type, contentPadding = PaddingSchema(top = 30, end = 50, bottom = 40, start = 5)))
            assertEquals(5f, labelStart("Save changes"), 1f, "$type")
            assertEquals(50f, spaceAfterLabel("Save changes"), 1f, "$type")
            val label = onNodeWithText("Save changes", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val tile = node().fetchSemanticsNode().boundsInRoot
            assertEquals(30f, label.top - tile.top, 1f, "$type")
            assertEquals(40f, tile.bottom - label.bottom, 1f, "$type")
        }
    }

    @Test
    fun eachStateHasItsOwnElevationInEveryVariant() = tileScreenTest {
        Type.entries.forEach { type ->
            eachInteractionHasItsOwnElevation { button(type, elevation = ButtonElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED])) }

            val whenDisabled = ButtonElevationSchema(disabledElevation = ElevationSchema.Dp(12))
            assertTrue(shadowOf(button(type, elevation = whenDisabled, enabled = false)) > shadowOf(button(type, elevation = whenDisabled)), "$type")
        }
    }

    @Test
    fun anElevationLeftOutKeepsTheDefaultOfItsVariant() = tileScreenTest {
        val onlyDisabled = ButtonElevationSchema(disabledElevation = ElevationSchema.Dp(0))

        Type.entries.forEach { type ->
            Interaction.entries.forEach { interaction ->
                assertEquals(shadowOf(button(type), interaction), shadowOf(button(type, elevation = onlyDisabled), interaction), "$type, $interaction")
            }
        }
        assertTrue(shadowOf(button(Type.ELEVATED)) > 0)
        assertEquals(0, shadowOf(button(Type.FILLED)))
    }

    @Test
    fun whileLoadingItShowsOnlyTheSpinnerAndIsDisabled() = tileScreenTest {
        mainClock.autoAdvance = false
        Type.entries.forEach { type ->
            isDisabledForReal(button(type, loading = true, icon = IconSchema("star", red, 24), colors = ButtonColorsSchema(disabledContentColor = blue)))

            onAllNodesWithText("Save changes", useUnmergedTree = true).assertCountEquals(0)
            val spinner = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo), useUnmergedTree = true)
            assertEquals(IntSize(24, 24), spinner.fetchSemanticsNode().size, "$type")
            mainClock.advanceTimeBy(400)
            val drawn = pixels()
            assertNotNull(drawn.boundsOf(blueColor), "$type: the spinner takes the content color")
            assertNull(drawn.boundsOf(redColor), "$type: the icon is gone")
        }
    }

    @Test
    fun aDisabledButtonIgnoresTaps() = tileScreenTest {
        isDisabledForReal(button(enabled = false))
    }

    @Test
    fun updateTilesTakesItInAndOutOfLoading() = tileScreenTest {
        mainClock.autoAdvance = false
        show(button())
        update("loading" to true)
        mainClock.advanceTimeBy(100)
        node().assertIsNotEnabled()

        update("loading" to false, "text" to "Saved")
        mainClock.advanceTimeBy(100)
        node().assertIsEnabled()
        onNodeWithText("Saved", useUnmergedTree = true).assertExists()
    }

    @Test
    fun aTapFiresOnClick() = tileScreenTest { aTapFiresOnClickOnce { button(events = it) } }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAFilledButton() = tileScreenTest {
        val json = """{"type":"Button","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","text":"Save changes"}"""

        val decoded = MosaicSerializer().decodeFromString(PolymorphicSerializer(TileSchema::class), json)

        assertEquals(themeColor { primary }, looks(decoded).container())
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { button(visibility = it) } }
}

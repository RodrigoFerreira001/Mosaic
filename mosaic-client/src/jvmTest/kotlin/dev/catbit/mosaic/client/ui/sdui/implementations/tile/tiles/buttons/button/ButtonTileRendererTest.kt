package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.blueColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.clickablePixels
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.redColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.themeColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ButtonTileRendererTest {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun button(
        type: ButtonTileSchema.Type = ButtonTileSchema.Type.FILLED,
        shape: ShapeSchema? = null,
        colors: ButtonColorsSchema? = null,
        elevation: ButtonElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        contentPadding: PaddingSchema? = null,
        loading: Boolean = false,
        enabled: Boolean = true,
        events: List<EventSchema>? = null
    ) = ButtonTileSchema(
        id = "button",
        events = events?.let { persistentListOf(*it.toTypedArray()) },
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        text = "Go",
        buttonType = type,
        shape = shape,
        loading = loading,
        enabled = enabled,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding
    )

    private fun pixelsOf(tile: ButtonTileSchema): PixelMap {
        lateinit var pixels: PixelMap
        runComposeUiTest {
            renderTile(ButtonTileRenderer, tile)
            pixels = clickablePixels()
        }
        return pixels
    }

    @Test
    fun containerColorFromColorsAppliesToEveryVariant() {
        ButtonTileSchema.Type.entries.forEach { type ->
            val pixels = pixelsOf(button(type = type, colors = ButtonColorsSchema(containerColor = red)))

            assertEquals(redColor, pixels.at(6, pixels.height / 2), type.name)
        }
    }

    @Test
    fun aColorLeftOutKeepsTheVariantDefault() {
        val primary = themeColor { primary }
        val filled = pixelsOf(button(colors = ButtonColorsSchema(contentColor = red)))
        val outlined = pixelsOf(button(type = ButtonTileSchema.Type.OUTLINED, colors = ButtonColorsSchema(contentColor = red)))

        assertEquals(primary, filled.at(6, filled.height / 2))
        assertEquals(Color.White, outlined.at(6, outlined.height / 2))
    }

    @Test
    fun disabledContainerColorAppliesWhenDisabled() {
        val pixels = pixelsOf(button(enabled = false, colors = ButtonColorsSchema(disabledContainerColor = red)))

        assertEquals(redColor, pixels.at(6, pixels.height / 2))
    }

    @Test
    fun rectangleShapeFillsTheCornerWhileTheDefaultIsRounded() {
        val colors = ButtonColorsSchema(containerColor = red)
        val rectangle = pixelsOf(button(shape = ShapeSchema.Rectangle, colors = colors))
        val default = pixelsOf(button(colors = colors))

        assertEquals(redColor, rectangle.at(0, 0))
        assertNotEquals(redColor, default.at(0, 0))
    }

    @Test
    fun themeShapeTokenIsAppliedToTheContainer() {
        val colors = ButtonColorsSchema(containerColor = red)
        val medium = pixelsOf(button(shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM), colors = colors))
        val small = pixelsOf(button(shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_SMALL), colors = colors))

        assertNotEquals(redColor, medium.at(0, 0))
        assertNotEquals(redColor, small.at(0, 0))
        assertEquals(redColor, small.at(3, 3))
    }

    @Test
    fun aCutShapeWithABorderDrawsTheBorderAlongTheShape() {
        val pixels = pixelsOf(
            button(
                shape = ShapeSchema.CutCornerRectangle(RadiusSchema(12, 12, 12, 12)),
                colors = ButtonColorsSchema(containerColor = red),
                border = BorderStrokeSchema(blue, 2)
            )
        )

        assertEquals(Color.White, pixels.at(0, 0))
        assertEquals(blueColor, pixels.at(pixels.width / 2, 0))
        assertEquals(redColor, pixels.at(10, pixels.height / 2))
    }

    @Test
    fun outlinedBorderIsReplacedWhenSetAndKeptWhenAbsent() {
        val custom = pixelsOf(button(type = ButtonTileSchema.Type.OUTLINED, border = BorderStrokeSchema(blue, 2)))
        val default = pixelsOf(button(type = ButtonTileSchema.Type.OUTLINED))

        assertEquals(blueColor, custom.at(custom.width / 2, 0))
        assertNotEquals(Color.White, default.at(default.width / 2, 0))
        assertNotEquals(blueColor, default.at(default.width / 2, 0))
    }

    @Test
    fun contentPaddingChangesTheButtonSize() {
        val tight = widthOfNode(PaddingSchema(0, 0, 0, 0))
        val default = widthOfNode(null)
        val wide = widthOfNode(PaddingSchema(0, 48, 0, 48))

        assertTrue(tight < default, "tight=$tight default=$default")
        assertTrue(default < wide, "default=$default wide=$wide")
    }

    private fun widthOfNode(padding: PaddingSchema?): Float {
        var width = 0f
        runComposeUiTest {
            renderTile(ButtonTileRenderer, button(contentPadding = padding))
            val bounds = onNode(hasClickAction()).getUnclippedBoundsInRoot()
            width = (bounds.right - bounds.left).value
        }
        return width
    }

    @Test
    fun aTapFiresTheOnClickTrigger() {
        val received = mutableListOf<UIEvent>()
        val event = TriggerEventEventSchema("e", EventTriggers.onClick(), null, "target")

        runComposeUiTest {
            renderTile(ButtonTileRenderer, button(events = listOf(event)), onEvent = { received += it })
            onNodeWithText("Go").performClick()
        }

        val fired = received.single() as UIEvent.EventSchemaHolderUIEvent
        assertEquals(listOf<EventSchema>(event), fired.events.toList())
    }

    @Test
    fun aLoadingButtonIsDisabledAndShowsItsSpinner() {
        val received = mutableListOf<UIEvent>()

        runComposeUiTest {
            renderTile(ButtonTileRenderer, button(loading = true), onEvent = { received += it })
            onNode(hasClickAction()).assertIsNotEnabled()
            onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertExists()
            assertTrue(received.isEmpty())
        }
    }

    @Test
    fun aPayloadWithoutTheNewFieldsDecodesAndRenders() {
        val serializer = MosaicSerializer()
        val json = serializer.encodeToString<TileSchema>(button())

        val decoded = serializer.decodeFromString<TileSchema>(json) as ButtonTileSchema

        runComposeUiTest {
            renderTile(ButtonTileRenderer, decoded)
            onNodeWithText("Go").assertExists()
        }
    }
}

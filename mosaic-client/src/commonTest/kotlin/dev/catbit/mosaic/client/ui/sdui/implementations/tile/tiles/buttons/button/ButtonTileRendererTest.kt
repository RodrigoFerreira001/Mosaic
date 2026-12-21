package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button

import dev.catbit.mosaic.client.test.PlatformUiTest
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
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.clickablePixels
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.wrapStyle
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
import kotlinx.serialization.PolymorphicSerializer

@OptIn(ExperimentalTestApi::class)
class ButtonTileRendererTest : PlatformUiTest() {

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

    private fun pixelsOfEach(vararg tiles: ButtonTileSchema, verify: (List<PixelMap>) -> Unit) = runComposeUiTest {
        val show = renderTile(ButtonTileRenderer, tiles.first())
        verify(tiles.map { show(it); clickablePixels() })
    }

    @Test
    fun containerColorFromColorsAppliesToEveryVariant() = pixelsOfEach(
        *ButtonTileSchema.Type.entries.map { button(type = it, colors = ButtonColorsSchema(containerColor = red)) }.toTypedArray()
    ) { captures ->
        ButtonTileSchema.Type.entries.zip(captures).forEach { (type, pixels) ->
            assertEquals(redColor, pixels.at(6, pixels.height / 2), type.name)
        }
    }

    @Test
    fun aColorLeftOutKeepsTheVariantDefault() = pixelsOfEach(
        button(colors = ButtonColorsSchema(contentColor = red)),
        button(type = ButtonTileSchema.Type.OUTLINED, colors = ButtonColorsSchema(contentColor = red))
    ) { (filled, outlined) ->
        assertEquals(themeColor { primary }, filled.at(6, filled.height / 2))
        assertEquals(Color.White, outlined.at(6, outlined.height / 2))
    }

    @Test
    fun disabledContainerColorAppliesWhenDisabled() = pixelsOfEach(
        button(enabled = false, colors = ButtonColorsSchema(disabledContainerColor = red))
    ) { (pixels) ->
        assertEquals(redColor, pixels.at(6, pixels.height / 2))
    }

    @Test
    fun rectangleShapeFillsTheCornerWhileTheDefaultIsRounded() = pixelsOfEach(
        button(shape = ShapeSchema.Rectangle, colors = ButtonColorsSchema(containerColor = red)),
        button(colors = ButtonColorsSchema(containerColor = red))
    ) { (rectangle, default) ->
        assertEquals(redColor, rectangle.at(0, 0))
        assertNotEquals(redColor, default.at(0, 0))
    }

    @Test
    fun themeShapeTokenIsAppliedToTheContainer() = pixelsOfEach(
        button(shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM), colors = ButtonColorsSchema(containerColor = red)),
        button(shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_SMALL), colors = ButtonColorsSchema(containerColor = red))
    ) { (medium, small) ->
        assertNotEquals(redColor, medium.at(0, 0))
        assertNotEquals(redColor, small.at(0, 0))
        assertEquals(redColor, small.at(3, 3))
    }

    @Test
    fun aCutShapeWithABorderDrawsTheBorderAlongTheShape() = pixelsOfEach(
        button(
            shape = ShapeSchema.CutCornerRectangle(RadiusSchema(12, 12, 12, 12)),
            colors = ButtonColorsSchema(containerColor = red),
            border = BorderStrokeSchema(blue, 2)
        )
    ) { (pixels) ->
        assertEquals(Color.White, pixels.at(0, 0))
        assertEquals(blueColor, pixels.at(pixels.width / 2, 0))
        assertEquals(redColor, pixels.at(10, pixels.height / 2))
    }

    @Test
    fun outlinedBorderIsReplacedWhenSetAndKeptWhenAbsent() = pixelsOfEach(
        button(type = ButtonTileSchema.Type.OUTLINED, border = BorderStrokeSchema(blue, 2)),
        button(type = ButtonTileSchema.Type.OUTLINED)
    ) { (custom, default) ->
        assertEquals(blueColor, custom.at(custom.width / 2, 0))
        assertNotEquals(Color.White, default.at(default.width / 2, 0))
        assertNotEquals(blueColor, default.at(default.width / 2, 0))
    }

    @Test
    fun contentPaddingChangesTheButtonSize() = runComposeUiTest {
        val show = renderTile(ButtonTileRenderer, button())
        val (tight, default, wide) = listOf(PaddingSchema(0, 0, 0, 0), null, PaddingSchema(0, 48, 0, 48)).map { padding ->
            show(button(contentPadding = padding))
            val bounds = onNode(hasClickAction()).getUnclippedBoundsInRoot()
            (bounds.right - bounds.left).value
        }

        assertTrue(tight < default, "tight=$tight default=$default")
        assertTrue(default < wide, "default=$default wide=$wide")
    }

    @Test
    fun aTapFiresTheOnClickTrigger() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val event = TriggerEventEventSchema("e", EventTriggers.onClick(), null, "target")

        renderTile(ButtonTileRenderer, button(events = listOf(event)), onEvent = { received += it })
        onNodeWithText("Go").performClick()

        val fired = received.single() as UIEvent.EventSchemaHolderUIEvent
        assertEquals(listOf<EventSchema>(event), fired.events.toList())
    }

    @Test
    fun aLoadingButtonIsDisabledAndShowsItsSpinner() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()

        renderTile(ButtonTileRenderer, button(loading = true), onEvent = { received += it })
        onNode(hasClickAction()).assertIsNotEnabled()
        onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertExists()
        assertTrue(received.isEmpty())
    }

    @Test
    fun aPayloadWithoutTheNewFieldsDecodesAndRenders() = runComposeUiTest {
        val serializer = MosaicSerializer()
        val tileSerializer = PolymorphicSerializer(TileSchema::class)
        val json = serializer.encodeToString(tileSerializer, button())

        val decoded = serializer.decodeFromString(tileSerializer, json) as ButtonTileSchema

        renderTile(ButtonTileRenderer, decoded)
        onNodeWithText("Go").assertExists()
    }
}

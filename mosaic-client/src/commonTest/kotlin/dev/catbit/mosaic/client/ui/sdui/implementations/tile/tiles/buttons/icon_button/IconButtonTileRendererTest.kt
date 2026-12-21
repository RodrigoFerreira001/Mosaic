package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_button

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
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
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class IconButtonTileRendererTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun iconButton(
        type: IconButtonTileSchema.Type = IconButtonTileSchema.Type.FILLED,
        colors: IconButtonColorsSchema? = null,
        shape: ShapeSchema? = null,
        border: BorderStrokeSchema? = null,
        loading: Boolean = false,
        enabled: Boolean = true,
        events: List<EventSchema>? = null
    ) = IconButtonTileSchema(
        id = "icon_button",
        events = events?.let { persistentListOf(*it.toTypedArray()) },
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        icon = IconSchema(name = "star"),
        buttonType = type,
        loading = loading,
        enabled = enabled,
        colors = colors,
        shape = shape,
        border = border
    )

    private fun pixelsOfEach(vararg tiles: IconButtonTileSchema, verify: (List<PixelMap>) -> Unit) = runComposeUiTest {
        val show = renderTile(IconButtonTileRenderer, tiles.first())
        verify(tiles.map { show(it); clickablePixels() })
    }

    private val types = IconButtonTileSchema.Type.entries

    @Test
    fun containerColorFromColorsAppliesToEveryVariant() = pixelsOfEach(
        *types.map { iconButton(type = it, colors = IconButtonColorsSchema(containerColor = red)) }.toTypedArray()
    ) { captures ->
        types.zip(captures).forEach { (type, pixels) ->
            assertEquals(redColor, pixels.at(3, pixels.height / 2), type.name)
        }
    }

    @Test
    fun aColorLeftOutKeepsTheVariantDefault() = pixelsOfEach(
        iconButton(colors = IconButtonColorsSchema(contentColor = red)),
        iconButton(type = IconButtonTileSchema.Type.OUTLINED, colors = IconButtonColorsSchema(contentColor = red))
    ) { (filled, outlined) ->
        assertEquals(themeColor { primary }, filled.at(3, filled.height / 2))
        assertEquals(Color.White, outlined.at(3, outlined.height / 2))
    }

    @Test
    fun disabledContainerColorAppliesWhenDisabled() = pixelsOfEach(
        iconButton(enabled = false, colors = IconButtonColorsSchema(disabledContainerColor = red))
    ) { (pixels) ->
        assertEquals(redColor, pixels.at(3, pixels.height / 2))
    }

    @Test
    fun shapeAppliesToEveryVariant() = pixelsOfEach(
        *types.flatMap {
            val colors = IconButtonColorsSchema(containerColor = red)
            listOf(iconButton(type = it, colors = colors, shape = ShapeSchema.Rectangle), iconButton(type = it, colors = colors))
        }.toTypedArray()
    ) { captures ->
        types.zip(captures.chunked(2)).forEach { (type, pair) ->
            val (rectangle, default) = pair
            assertEquals(redColor, rectangle.at(3, 3), type.name)
            assertNotEquals(redColor, default.at(3, 3), type.name)
        }
    }

    @Test
    fun theOutlinedBorderIsReplacedWhenSetAndKeptWhenAbsent() = pixelsOfEach(
        iconButton(type = IconButtonTileSchema.Type.OUTLINED, shape = ShapeSchema.Rectangle, border = BorderStrokeSchema(blue, 3)),
        iconButton(type = IconButtonTileSchema.Type.OUTLINED, shape = ShapeSchema.Rectangle)
    ) { (custom, default) ->
        assertEquals(blueColor, custom.at(custom.width / 2, 0))
        assertNotEquals(Color.White, default.at(default.width / 2, 0))
        assertNotEquals(blueColor, default.at(default.width / 2, 0))
    }

    private val notOutlined = listOf(
        IconButtonTileSchema.Type.DEFAULT,
        IconButtonTileSchema.Type.FILLED,
        IconButtonTileSchema.Type.FILLED_TONAL
    )

    @Test
    fun aBorderHasNoEffectOutsideTheOutlinedVariant() = pixelsOfEach(
        *notOutlined.map {
            iconButton(
                type = it,
                colors = IconButtonColorsSchema(containerColor = red),
                shape = ShapeSchema.Rectangle,
                border = BorderStrokeSchema(blue, 3)
            )
        }.toTypedArray()
    ) { captures ->
        notOutlined.zip(captures).forEach { (type, pixels) ->
            assertEquals(redColor, pixels.at(pixels.width / 2, 0), type.name)
        }
    }

    @Test
    fun aTapFiresTheOnClickTrigger() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val event = TriggerEventEventSchema("e", EventTriggers.onClick(), null, "target")

        renderTile(IconButtonTileRenderer, iconButton(events = listOf(event)), onEvent = { received += it })
        onNode(hasClickAction()).performClick()

        val fired = received.single() as UIEvent.EventSchemaHolderUIEvent
        assertEquals(listOf<EventSchema>(event), fired.events.toList())
    }

    @Test
    fun aLoadingIconButtonIsDisabledAndShowsItsSpinner() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()

        renderTile(IconButtonTileRenderer, iconButton(loading = true), onEvent = { received += it })
        onNode(hasClickAction()).assertIsNotEnabled()
        onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertExists()
        assertTrue(received.isEmpty())
    }
}

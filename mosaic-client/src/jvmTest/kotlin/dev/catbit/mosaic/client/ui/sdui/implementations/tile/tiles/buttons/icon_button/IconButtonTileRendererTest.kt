package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_button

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
class IconButtonTileRendererTest {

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

    private fun pixelsOf(tile: IconButtonTileSchema): PixelMap {
        lateinit var pixels: PixelMap
        runComposeUiTest {
            renderTile(IconButtonTileRenderer, tile)
            pixels = clickablePixels()
        }
        return pixels
    }

    @Test
    fun containerColorFromColorsAppliesToEveryVariant() {
        IconButtonTileSchema.Type.entries.forEach { type ->
            val pixels = pixelsOf(iconButton(type = type, colors = IconButtonColorsSchema(containerColor = red)))

            assertEquals(redColor, pixels.at(3, pixels.height / 2), type.name)
        }
    }

    @Test
    fun aColorLeftOutKeepsTheVariantDefault() {
        val primary = themeColor { primary }
        val filled = pixelsOf(iconButton(colors = IconButtonColorsSchema(contentColor = red)))
        val outlined = pixelsOf(
            iconButton(type = IconButtonTileSchema.Type.OUTLINED, colors = IconButtonColorsSchema(contentColor = red))
        )

        assertEquals(primary, filled.at(3, filled.height / 2))
        assertEquals(Color.White, outlined.at(3, outlined.height / 2))
    }

    @Test
    fun disabledContainerColorAppliesWhenDisabled() {
        val pixels = pixelsOf(iconButton(enabled = false, colors = IconButtonColorsSchema(disabledContainerColor = red)))

        assertEquals(redColor, pixels.at(3, pixels.height / 2))
    }

    @Test
    fun shapeAppliesToEveryVariant() {
        IconButtonTileSchema.Type.entries.forEach { type ->
            val colors = IconButtonColorsSchema(containerColor = red)
            val rectangle = pixelsOf(iconButton(type = type, colors = colors, shape = ShapeSchema.Rectangle))
            val default = pixelsOf(iconButton(type = type, colors = colors))

            assertEquals(redColor, rectangle.at(3, 3), type.name)
            assertNotEquals(redColor, default.at(3, 3), type.name)
        }
    }

    @Test
    fun theOutlinedBorderIsReplacedWhenSetAndKeptWhenAbsent() {
        val custom = pixelsOf(
            iconButton(type = IconButtonTileSchema.Type.OUTLINED, shape = ShapeSchema.Rectangle, border = BorderStrokeSchema(blue, 3))
        )
        val default = pixelsOf(iconButton(type = IconButtonTileSchema.Type.OUTLINED, shape = ShapeSchema.Rectangle))

        assertEquals(blueColor, custom.at(custom.width / 2, 0))
        assertNotEquals(Color.White, default.at(default.width / 2, 0))
        assertNotEquals(blueColor, default.at(default.width / 2, 0))
    }

    @Test
    fun aBorderHasNoEffectOutsideTheOutlinedVariant() {
        listOf(
            IconButtonTileSchema.Type.DEFAULT,
            IconButtonTileSchema.Type.FILLED,
            IconButtonTileSchema.Type.FILLED_TONAL
        ).forEach { type ->
            val pixels = pixelsOf(
                iconButton(
                    type = type,
                    colors = IconButtonColorsSchema(containerColor = red),
                    shape = ShapeSchema.Rectangle,
                    border = BorderStrokeSchema(blue, 3)
                )
            )

            assertEquals(redColor, pixels.at(pixels.width / 2, 0), type.name)
        }
    }

    @Test
    fun aTapFiresTheOnClickTrigger() {
        val received = mutableListOf<UIEvent>()
        val event = TriggerEventEventSchema("e", EventTriggers.onClick(), null, "target")

        runComposeUiTest {
            renderTile(IconButtonTileRenderer, iconButton(events = listOf(event)), onEvent = { received += it })
            onNode(hasClickAction()).performClick()
        }

        val fired = received.single() as UIEvent.EventSchemaHolderUIEvent
        assertEquals(listOf<EventSchema>(event), fired.events.toList())
    }

    @Test
    fun aLoadingIconButtonIsDisabledAndShowsItsSpinner() {
        val received = mutableListOf<UIEvent>()

        runComposeUiTest {
            renderTile(IconButtonTileRenderer, iconButton(loading = true), onEvent = { received += it })
            onNode(hasClickAction()).assertIsNotEnabled()
            onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertExists()
            assertTrue(received.isEmpty())
        }
    }
}

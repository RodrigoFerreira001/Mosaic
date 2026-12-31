package dev.catbit.mosaic.core.data.schemas.tile.tiles.menu

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class MenuTileSchemaSerializationTest {

    private val json = MosaicSerializer().json

    private val style = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)
    )

    private fun menu(full: Boolean) = MenuTileSchema(
        id = "menu", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, tiles = persistentListOf(), expanded = true,
        items = persistentListOf(MenuTileSchema.MenuItem("a", "A", enabled = false.takeIf { full })),
        offsetX = 4.takeIf { full }, offsetY = 8.takeIf { full },
        focusable = false.takeIf { full }, dismissOnBackPress = false.takeIf { full }, dismissOnClickOutside = false.takeIf { full },
        shape = ShapeSchema.Rectangle.takeIf { full },
        containerColor = ColorSchema.Hex("#112233").takeIf { full },
        tonalElevation = ElevationSchema.Dp(2).takeIf { full },
        shadowElevation = ElevationSchema.Dp(6).takeIf { full },
        border = BorderStrokeSchema(ColorSchema.Hex("#445566"), 2).takeIf { full },
        colors = MenuItemColorsSchema(textColor = ColorSchema.Hex("#778899")).takeIf { full },
        contentPadding = PaddingSchema(top = 1, end = 2, bottom = 3, start = 4).takeIf { full }
    )

    private fun enc(t: MenuTileSchema) = json.encodeToString(MenuTileSchema.serializer(), t)

    @Test
    fun anUntouchedMenuEncodesNoneOfTheNewKeys() = testCase {
        forEachCase(listOf("offsetX", "offsetY", "focusable", "dismissOnBackPress", "dismissOnClickOutside", "shape", "containerColor", "tonalElevation", "shadowElevation", "border", "colors", "contentPadding", "enabled")
            ) { case ->
            val result = whenever { enc(menu(false)).contains("\"$case\"") }

            then { assertFalse(result, case) }
        }
    }

    @Test
    fun aMenuWithEveryNewFieldRoundTrips() = testCase {
        val result = whenever { json.decodeFromString(MenuTileSchema.serializer(), enc(menu(true))) }

        then { assertEquals(menu(true), result) }
    }

    @Test
    fun aMenuWithoutTheOptionalFieldsDecodes() = testCase {
        val before = given {
            """{"id":"m","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","tiles":[],"expanded":false,"items":[{"id":"a","label":"A"}]}"""
        }

        val m = whenever { json.decodeFromString(MenuTileSchema.serializer(), before) }

        then {
            val optional = listOf(
                m.offsetX, m.offsetY, m.focusable, m.dismissOnBackPress, m.dismissOnClickOutside, m.shape, m.containerColor,
                m.tonalElevation, m.shadowElevation, m.border, m.colors, m.contentPadding, m.items.single().enabled
            )
            assertEquals(List(13) { null }, optional)
        }
    }
}

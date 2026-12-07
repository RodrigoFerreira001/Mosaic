package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationBarItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationRailItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class NavigationBarAndRailSchemasSerializationTest {

    private val json = MosaicSerializer().json

    private val style = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)
    )

    private val home = IconSchema(name = "home")

    private fun bar(full: Boolean) = NavigationBarTileSchema(
        id = "bar", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, selectedItemId = "a",
        items = persistentListOf(
            if (full) NavigationBarTileSchema.NavigationBarItem("a", home, "Home", enabled = false, badgeText = "3", selectedIcon = IconSchema(name = "house"))
            else NavigationBarTileSchema.NavigationBarItem("a", home, "Home")
        ),
        containerColor = ColorSchema.Hex("#112233").takeIf { full },
        contentColor = ColorSchema.Hex("#445566").takeIf { full },
        tonalElevation = ElevationSchema.Dp(6).takeIf { full },
        containerInsets = WindowInsetsSchema.NavigationBar.takeIf { full },
        colors = NavigationBarItemColorsSchema(indicatorColor = ColorSchema.Hex("#778899")).takeIf { full },
        alwaysShowLabel = false.takeIf { full }
    )

    private fun rail(full: Boolean) = NavigationRailTileSchema(
        id = "rail", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, selectedItemId = "a",
        items = persistentListOf(
            if (full) NavigationRailTileSchema.NavigationRailItem("a", home, "Home", enabled = false, badgeText = "", selectedIcon = IconSchema(name = "house"))
            else NavigationRailTileSchema.NavigationRailItem("a", home, "Home")
        ),
        containerColor = ColorSchema.Hex("#112233").takeIf { full },
        contentColor = ColorSchema.Hex("#445566").takeIf { full },
        containerInsets = WindowInsetsSchema.StatusBar.takeIf { full },
        colors = NavigationRailItemColorsSchema(indicatorColor = ColorSchema.Hex("#778899")).takeIf { full },
        alwaysShowLabel = true.takeIf { full }
    )

    private fun encode(t: NavigationBarTileSchema) = json.encodeToString(NavigationBarTileSchema.serializer(), t)
    private fun encode(t: NavigationRailTileSchema) = json.encodeToString(NavigationRailTileSchema.serializer(), t)

    @Test
    fun untouchedTilesEncodeNoneOfTheNewKeys() {
        listOf("containerColor", "contentColor", "tonalElevation", "containerInsets", "colors", "alwaysShowLabel", "enabled", "badgeText", "selectedIcon")
            .forEach {
                assertFalse(encode(bar(false)).contains("\"$it\""), "bar $it")
                assertFalse(encode(rail(false)).contains("\"$it\""), "rail $it")
            }
    }

    @Test
    fun tilesWithEveryNewFieldRoundTrip() {
        assertEquals(bar(true), json.decodeFromString(NavigationBarTileSchema.serializer(), encode(bar(true))))
        assertEquals(rail(true), json.decodeFromString(NavigationRailTileSchema.serializer(), encode(rail(true))))
    }

    @Test
    fun anEmptyBadgeTextSurvivesAsTheDotAndIsNotNull() {
        val decoded = json.decodeFromString(NavigationRailTileSchema.serializer(), encode(rail(true)))

        assertEquals("", decoded.items.single().badgeText)
    }

    @Test
    fun tilesWrittenBeforeTheFieldsStillDecode() {
        val common = """"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","selectedItemId":"a","items":[{"id":"a","icon":{"name":"home"},"label":"Home"}]"""

        val b = json.decodeFromString(NavigationBarTileSchema.serializer(), """{"id":"b",$common}""")
        val r = json.decodeFromString(NavigationRailTileSchema.serializer(), """{"id":"r",$common}""")

        listOf(b.containerColor, b.contentColor, b.tonalElevation, b.containerInsets, b.colors, b.alwaysShowLabel,
            b.items.single().enabled, b.items.single().badgeText, b.items.single().selectedIcon,
            r.containerColor, r.contentColor, r.containerInsets, r.colors, r.alwaysShowLabel,
            r.items.single().enabled, r.items.single().badgeText, r.items.single().selectedIcon).forEach { assertNull(it) }
    }
}

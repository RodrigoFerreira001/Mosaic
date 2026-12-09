package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NavigationBoundItemSerializationTest {

    private val json = MosaicSerializer().json

    @Test
    fun aBarItemBoundToAScreenRoundTrips() {
        val item = NavigationBarTileSchema.NavigationBarItem(
            id = "home", icon = IconSchema(name = "home"), label = "Home", screenId = "home", navigatorId = "inner"
        )
        val decoded = json.decodeFromString(
            NavigationBarTileSchema.NavigationBarItem.serializer(),
            json.encodeToString(NavigationBarTileSchema.NavigationBarItem.serializer(), item)
        )
        assertEquals(item, decoded)
    }

    @Test
    fun anItemWrittenBeforeTheBindingStillDecodes() {
        val decoded = json.decodeFromString(
            NavigationRailTileSchema.NavigationRailItem.serializer(),
            """{"id":"a","icon":{"name":"home"},"label":"A"}"""
        )
        assertNull(decoded.screenId)
        assertNull(decoded.navigatorId)
    }

    @Test
    fun aTabBoundToAScreenRoundTrips() {
        val tab = TabsTileSchema.TabItem("t", "T", null, null, screenId = "s", navigatorId = "n")
        val decoded = json.decodeFromString(
            TabsTileSchema.TabItem.serializer(),
            json.encodeToString(TabsTileSchema.TabItem.serializer(), tab)
        )
        assertEquals(tab, decoded)
    }
}

package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NavigationBoundItemSerializationTest {

    private val json = MosaicSerializer().json

    @Test
    fun aBarItemBoundToAScreenRoundTrips() = testCase {
        val item = given {
            NavigationBarTileSchema.NavigationBarItem(
                id = "home", icon = IconSchema(name = "home"), label = "Home", screenId = "home", navigatorId = "inner"
            )
        }

        val decoded = whenever {
            json.decodeFromString(
                NavigationBarTileSchema.NavigationBarItem.serializer(),
                json.encodeToString(NavigationBarTileSchema.NavigationBarItem.serializer(), item)
            )
        }

        then { assertEquals(item, decoded) }
    }

    @Test
    fun anItemWrittenBeforeTheBindingStillDecodes() = testCase {
        val decoded = whenever {
            json.decodeFromString(
                NavigationRailTileSchema.NavigationRailItem.serializer(),
                """{"id":"a","icon":{"name":"home"},"label":"A"}"""
            )
        }

        then {
            assertNull(decoded.screenId)
            assertNull(decoded.navigatorId)
        }
    }

    @Test
    fun aTabBoundToAScreenRoundTrips() = testCase {
        val tab = given { TabsTileSchema.TabItem("t", "T", null, null, screenId = "s", navigatorId = "n") }

        val decoded = whenever {
            json.decodeFromString(
                TabsTileSchema.TabItem.serializer(),
                json.encodeToString(TabsTileSchema.TabItem.serializer(), tab)
            )
        }

        then { assertEquals(tab, decoded) }
    }
}

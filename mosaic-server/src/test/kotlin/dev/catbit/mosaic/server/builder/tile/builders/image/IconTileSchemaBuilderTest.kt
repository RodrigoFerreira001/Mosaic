package dev.catbit.mosaic.server.builder.tile.builders.image

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class IconTileSchemaBuilderTest {

    private val serializer = MosaicSerializer()

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as IconTileSchema

    @Test
    fun anIconWithoutADescriptionHasNone() = testCase {
        val tile = whenever { build { Icon(icon = IconSchema(name = "star")) } }

        then {
            assertNull(tile.contentDescription)
            val json = serializer.json.encodeToString(IconTileSchema.serializer(), tile)
            assertFalse(json.contains("contentDescription"), json)
        }
    }

    @Test
    fun theDescriptionReachesTheSchema() = testCase {
        val tile = whenever { build { Icon(icon = IconSchema(name = "star"), contentDescription = "Favorite") } }

        then { assertEquals("Favorite", tile.contentDescription) }
    }
}

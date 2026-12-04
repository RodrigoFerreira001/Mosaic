package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.floatingActionButtonElevation
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class FloatingActionButtonTileSchemaBuilderTest {

    private val serializer = MosaicSerializer()
    private val add = IconSchema(name = "add")

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as FloatingActionButtonTileSchema

    @Test
    fun aFabWithoutAppearanceHasNoneOfTheNewFields() {
        val tile = build { FloatingActionButton(icon = add) }

        assertNull(tile.shape)
        assertNull(tile.containerColor)
        assertNull(tile.contentColor)
        assertNull(tile.elevation)
        val json = serializer.json.encodeToString(FloatingActionButtonTileSchema.serializer(), tile)
        listOf("shape", "containerColor", "contentColor", "elevation").forEach { assertFalse(json.contains("\"$it\""), json) }
    }

    @Test
    fun everyNewParameterReachesTheSchema() {
        val tile = build {
            FloatingActionButton(
                icon = add,
                size = largeFloatingActionButon(),
                shape = cutCornerShape(all = 16),
                containerColor = color(themeColorTertiary()),
                contentColor = color(themeColorOnTertiary()),
                elevation = floatingActionButtonElevation(hoveredElevation = elevation(10))
            )
        }

        assertEquals(cutCornerShape(all = 16), tile.shape)
        assertEquals(color(themeColorTertiary()), tile.containerColor)
        assertEquals(color(themeColorOnTertiary()), tile.contentColor)
        assertEquals(floatingActionButtonElevation(hoveredElevation = elevation(10)), tile.elevation)
        assertEquals(FloatingActionButtonTileSchema.Size.LARGE, tile.size)
    }
}

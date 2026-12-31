package dev.catbit.mosaic.server.builder.tile.builders.badges

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.badges.BadgeTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BadgeAndBadgeSlotBuildersTest {

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun untouchedTilesHaveNoOptionalFields() = testCase {
        val b = given { build<BadgeTileSchema> { Badge(content = "3") } }
        val i = given { build<IconTileSchema> { Icon(icon = icon("mail")) } }

        val ib = whenever { build<IconButtonTileSchema> { IconButton(icon = icon("mail")) } }

        then { listOf(b.containerColor, b.contentColor, i.badge, ib.badge).forEach { assertNull(it) } }
    }

    @Test
    fun theBadgeColorsReachTheSchema() = testCase {
        val b = whenever {
            build<BadgeTileSchema> {
                Badge(content = "3", containerColor = color(themeColorPrimary()), contentColor = ColorSchema.Hex("#FFFFFF"))
            }
        }

        then {
            assertEquals(color(themeColorPrimary()), b.containerColor)
            assertEquals(ColorSchema.Hex("#FFFFFF"), b.contentColor)
        }
    }

    @Test
    fun theBadgeBlockOfAnIconAndAnIconButtonKeepsTheLastTile() = testCase {
        val i = given {
            build<IconTileSchema> {
                Icon(icon = icon("mail"), badge = { Badge(id = "first"); Badge(id = "last", content = "9") })
            }
        }

        val ib = whenever {
            build<IconButtonTileSchema> {
                IconButton(icon = icon("mail"), badge = { Badge(id = "dot") })
            }
        }

        then {
            assertEquals("last", i.badge?.id)
            assertEquals("dot", ib.badge?.id)
        }
    }
}

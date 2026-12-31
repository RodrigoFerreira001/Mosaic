package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pull_to_refresh

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileHolderBuilder
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PullToRefreshTileHolderTest {

    private val builderScope = BuilderScope(
        tileHolderBuilderManager = TileHolderBuilderManager(
            mapOf(
                PullToRefreshTileSchema::class to PullToRefreshTileHolderBuilder,
                IconTileSchema::class to IconTileHolderBuilder
            )
        ),
        eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
        serializer = MosaicSerializer(),
        koinScope = koinApplication { }.koin.createScope<Any>("pull-to-refresh-holder-test")
    )

    private fun icon(id: String) = IconTileSchema(
        id = id, events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = "refresh")
    )

    private fun tile(indicator: TileSchema?) = PullToRefreshTileSchema(
        id = "ptr", tiles = persistentListOf(icon("child")), events = null, style = wrapStyle,
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, indicator = indicator
    )

    private fun holderOf(tile: PullToRefreshTileSchema) =
        with(builderScope) { with(PullToRefreshTileHolderBuilder) { build(tile) } }

    @Test
    fun theSchemaReadBackKeepsTheIndicatorAndTheChildren() = testCase {
        val schema = whenever { holderOf(tile(icon("spinner"))).get() }

        then {
            assertEquals("spinner", schema.indicator?.id)
            assertEquals(listOf("child"), schema.tiles.map { it.id })
        }
    }

    @Test
    fun theIndicatorCanBeFoundByIdButIsNotListedAsAChild() = testCase {
        val holder = whenever { holderOf(tile(icon("spinner"))) }

        then {
            assertEquals("spinner", holder.getTileHolder("spinner")?.id)
            assertEquals("child", holder.getTileHolder("child")?.id)
            assertEquals(listOf("child"), holder.get().tiles.map { it.id })
        }
    }

    @Test
    fun aTileWithoutAnIndicatorReadsBackWithoutOne() = testCase {
        val holder = whenever { holderOf(tile(null)) }

        then {
            assertNull(holder.get().indicator)
            assertNull(holder.getTileHolder("spinner"))
        }
    }
}
